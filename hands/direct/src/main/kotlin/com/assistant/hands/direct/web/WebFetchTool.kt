package com.assistant.hands.direct.web

import com.assistant.core.model.Egress
import com.assistant.core.model.FailureCode
import com.assistant.core.model.Idempotency
import com.assistant.core.model.Label
import com.assistant.core.model.ResolvedCall
import com.assistant.core.model.RiskTier
import com.assistant.core.model.Sensitivity
import com.assistant.core.model.Tool
import com.assistant.core.model.ToolContext
import com.assistant.core.model.ToolOutcome
import com.assistant.core.model.ToolSpec
import com.assistant.core.model.Trust
import com.assistant.core.model.Verification
import com.assistant.core.security.Redactor
import com.assistant.core.security.UntrustedWrapper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.jsoup.Jsoup
import java.io.IOException
import java.net.InetAddress
import java.net.URI
import javax.inject.Inject
import kotlin.coroutines.resume

/**
 * Fetches public HTTPS pages with SSRF protection (blocks private/loopback/link-local/metadata IPs
 * on initial request and every redirect up to 5), 512 KB size cap, and Jsoup sanitization.
 */
class WebFetchTool @Inject constructor(
    private val okHttpClient: OkHttpClient,
) : Tool {
    private val json = Json { ignoreUnknownKeys = true }

    override val spec = ToolSpec(
        name = "web.fetch",
        description = "Fetches an HTTPS web page and extracts readable text.",
        inputSchemaJson = """{"type":"object","properties":{"url":{"type":"string"}},"required":["url"]}""",
        outputSchemaJson = """{"type":"object","properties":{"finalUrl":{"type":"string"},"status":{"type":"integer"},"title":{"type":"string"},"text":{"type":"string"},"contentHash":{"type":"string"}}}""",
        risk = RiskTier.READ,
        maxSensitivityRead = Sensitivity.PUBLIC,
        outputTrust = Trust.EXTERNAL,
        egress = Egress.NETWORK,
        idempotency = Idempotency.PURE,
        timeoutMs = 15_000L,
    )

    override suspend fun execute(call: ResolvedCall, ctx: ToolContext): ToolOutcome {
        val args = runCatching { json.parseToJsonElement(call.argsJson).jsonObject }.getOrNull()
            ?: return ToolOutcome.Failure(FailureCode.INVALID_ARGS, retryable = false, trustedDetail = "Invalid JSON args")
        val rawUrl = args["url"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
        if (rawUrl.isEmpty() || rawUrl.length > MAX_URL_LENGTH) {
            return ToolOutcome.Failure(FailureCode.INVALID_ARGS, retryable = false, trustedDetail = "URL missing or > 2KB")
        }

        return fetchWithSafeRedirects(rawUrl)
    }

    private suspend fun fetchWithSafeRedirects(startUrl: String): ToolOutcome {
        var currentUrl = startUrl
        val noRedirectClient = okHttpClient.newBuilder()
            .followRedirects(false)
            .followSslRedirects(false)
            .build()

        repeat(MAX_REDIRECTS + 1) {
            val uri = runCatching { URI(currentUrl) }.getOrNull()
                ?: return ToolOutcome.Failure(FailureCode.INVALID_ARGS, false, "Malformed URL")
            if (!uri.scheme.equals("https", ignoreCase = true)) {
                return ToolOutcome.Failure(FailureCode.SSRF_BLOCKED, false, "Only HTTPS URLs are allowed")
            }
            val host = uri.host ?: return ToolOutcome.Failure(FailureCode.INVALID_ARGS, false, "Missing host")
            val safe = withContext(Dispatchers.IO) { isPublicHost(host) }
            if (!safe) {
                return ToolOutcome.Failure(FailureCode.SSRF_BLOCKED, false, "Blocked non-public address")
            }

            val req = Request.Builder().url(currentUrl).get().build()
            val response = try {
                executeCancellable(noRedirectClient.newCall(req))
            } catch (e: IOException) {
                return ToolOutcome.Failure(FailureCode.NETWORK_ERROR, true, e.message)
            }

            response.use { resp ->
                if (resp.isRedirect) {
                    val loc = resp.header("Location")
                        ?: return ToolOutcome.Failure(FailureCode.NETWORK_ERROR, false, "Redirect missing Location")
                    currentUrl = URI(currentUrl).resolve(loc).toString()
                    return@repeat
                }

                val ctype = resp.header("Content-Type")?.lowercase().orEmpty()
                if (ctype.isNotEmpty() && !ctype.startsWith("text/") && !ctype.contains("html") && !ctype.contains("json")) {
                    return ToolOutcome.Failure(FailureCode.INVALID_ARGS, false, "Disallowed content-type: $ctype")
                }

                val bodyBytes = withContext(Dispatchers.IO) {
                    resp.body?.byteStream()?.use { stream ->
                        val buffer = ByteArray(MAX_BODY_BYTES)
                        var total = 0
                        while (total < MAX_BODY_BYTES) {
                            val read = stream.read(buffer, total, MAX_BODY_BYTES - total)
                            if (read <= 0) break
                            total += read
                        }
                        buffer.copyOf(total)
                    } ?: ByteArray(0)
                }

                val rawHtml = String(bodyBytes, Charsets.UTF_8)
                val doc = Jsoup.parse(rawHtml, currentUrl)
                doc.select("script, style, noscript, [aria-hidden=true], [hidden]").remove()
                val title = UntrustedWrapper.sanitizeText(doc.title()).take(200)
                val text = UntrustedWrapper.sanitizeText(doc.body()?.text().orEmpty()).take(12_000)
                val contentHash = Redactor.sha256Hex(text)

                val outJson = buildJsonObject {
                    put("finalUrl", currentUrl)
                    put("status", resp.code)
                    put("title", title)
                    put("text", text)
                    put("contentHash", contentHash)
                }.toString()

                return ToolOutcome.Success(
                    json = outJson,
                    label = Label(Trust.EXTERNAL, Sensitivity.PUBLIC, setOf("web:$host")),
                    type = "WebPage",
                )
            }
        }
        return ToolOutcome.Failure(FailureCode.NETWORK_ERROR, false, "Too many redirects")
    }

    private suspend fun executeCancellable(httpCall: Call): Response =
        suspendCancellableCoroutine { cont ->
            cont.invokeOnCancellation { httpCall.cancel() }
            httpCall.enqueue(
                object : Callback {
                    override fun onFailure(call: Call, e: IOException) {
                        if (cont.isActive) cont.resumeWith(Result.failure(e))
                    }

                    override fun onResponse(call: Call, response: Response) {
                        if (cont.isActive) cont.resume(response) else response.close()
                    }
                },
            )
        }

    internal fun isPublicHost(host: String): Boolean {
        val addrs = runCatching { InetAddress.getAllByName(host) }.getOrNull() ?: return false
        if (addrs.isEmpty()) return false
        return addrs.all { addr ->
            !addr.isAnyLocalAddress &&
                !addr.isLoopbackAddress &&
                !addr.isLinkLocalAddress &&
                !addr.isSiteLocalAddress &&
                !addr.isMulticastAddress &&
                !isCarrierGradeNatOrMetadata(addr)
        }
    }

    private fun isCarrierGradeNatOrMetadata(addr: InetAddress): Boolean {
        val b = addr.address
        if (b.size == 4) {
            val b0 = b[0].toInt() and 0xFF
            val b1 = b[1].toInt() and 0xFF
            // 100.64.0.0/10 (CGNAT) or 169.254.0.0/16 (link-local / cloud metadata)
            if (b0 == 100 && b1 in 64..127) return true
            if (b0 == 169 && b1 == 254) return true
            if (b0 == 0) return true
        }
        return false
    }

    override suspend fun verify(call: ResolvedCall, out: ToolOutcome.Success, ctx: ToolContext): Verification =
        Verification(passed = out.json.contains("contentHash"), evidenceJson = """{"tool":"web.fetch","ok":true}""")

    companion object {
        private const val MAX_URL_LENGTH = 2048
        private const val MAX_REDIRECTS = 5
        private const val MAX_BODY_BYTES = 512 * 1024
    }
}
