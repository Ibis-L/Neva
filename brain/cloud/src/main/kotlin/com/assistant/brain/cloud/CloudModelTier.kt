package com.assistant.brain.cloud

import com.assistant.brain.cloud.provider.AnthropicAdapter
import com.assistant.brain.cloud.provider.CloudProviderKind
import com.assistant.brain.cloud.provider.GeminiAdapter
import com.assistant.brain.cloud.provider.LlmProviderAdapter
import com.assistant.brain.cloud.provider.OpenAiAdapter
import com.assistant.core.model.LlmEvent
import com.assistant.core.model.LlmRequest
import com.assistant.core.model.LlmResponse
import com.assistant.core.model.ModelCaps
import com.assistant.core.model.ModelRole
import com.assistant.core.model.ModelRouter
import com.assistant.core.model.ModelTier
import com.assistant.core.security.KillSwitch
import com.assistant.core.security.KilledCancellationException
import com.assistant.core.security.TinkVault
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.client.request.preparePost
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsChannel
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import okhttp3.OkHttpClient
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

class CloudModelTier(
    override val id: String,
    private val modelId: String,
    override val capabilities: ModelCaps,
    private val httpClient: HttpClient,
    private val vault: TinkVault,
    private val killSwitch: KillSwitch,
    private val budgetTracker: BudgetTracker,
    private val adapterProvider: () -> LlmProviderAdapter,
) : ModelTier {

    override suspend fun complete(req: LlmRequest): LlmResponse {
        budgetTracker.enforceCloudPrivacy(req)
        val apiKey = vault.getSecret(TinkVault.KEY_PROVIDER_API_KEY)
            ?: throw IllegalStateException("Cloud API key not configured in Settings.")
        val adapter = adapterProvider()
        val body = adapter.buildRequestBody(modelId, req, streaming = false)

        var lastError: Throwable? = null
        repeat(MAX_RETRIES) { attempt ->
            if (killSwitch.isKilled) throw KilledCancellationException("Kill switch active")
            val start = System.currentTimeMillis()
            try {
                val response = httpClient.post(adapter.endpoint(modelId, streaming = false, apiKey = apiKey)) {
                    headers { adapter.headers(apiKey).forEach { (k, v) -> append(k, v) } }
                    setBody(body)
                }
                val text = response.bodyAsText()
                if (response.status.isSuccess()) {
                    val parsed = adapter.parseCompleteResponse(modelId, text, System.currentTimeMillis() - start)
                    budgetTracker.recordUsage(req.taskId, req.role.name, parsed.usage)
                    return parsed
                }
                val status = response.status.value
                if (status != 429 && status !in 500..599) {
                    throw IllegalStateException("LLM HTTP $status: ${text.take(240)}")
                }
                val retryAfterSec = response.headers["Retry-After"]?.toLongOrNull()
                delay(backoffMs(attempt, retryAfterSec))
            } catch (e: IOException) {
                lastError = e
                delay(backoffMs(attempt, null))
            }
        }
        throw lastError ?: IllegalStateException("LLM request failed after $MAX_RETRIES attempts")
    }

    override fun stream(req: LlmRequest): Flow<LlmEvent> = flow {
        budgetTracker.enforceCloudPrivacy(req)
        val apiKey = vault.getSecret(TinkVault.KEY_PROVIDER_API_KEY)
        if (apiKey.isNullOrBlank()) {
            emit(LlmEvent.Error("Cloud API key not configured in Settings.", retryable = false))
            return@flow
        }
        val adapter = adapterProvider()
        val body = adapter.buildRequestBody(modelId, req, streaming = true)
        httpClient.preparePost(adapter.endpoint(modelId, streaming = true, apiKey = apiKey)) {
            headers { adapter.headers(apiKey).forEach { (k, v) -> append(k, v) } }
            setBody(body)
        }.execute { response ->
            if (!response.status.isSuccess()) {
                val err = response.bodyAsText().take(240)
                emit(LlmEvent.Error("LLM HTTP ${response.status.value}: $err", retryable = response.status.value in 500..599))
                return@execute
            }
            val channel = response.bodyAsChannel()
            SseParser.parse(channel).collect { frame ->
                if (killSwitch.isKilled) throw KilledCancellationException("Kill switch active")
                adapter.parseStreamDelta(frame)?.let { delta ->
                    emit(LlmEvent.TextDelta(delta))
                }
            }
            emit(LlmEvent.Done)
        }
    }

    private fun backoffMs(attempt: Int, retryAfterSec: Long?): Long {
        if (retryAfterSec != null) return retryAfterSec * 1000L
        val base = 500L shl attempt
        return base + Random.nextLong(0, 250L)
    }

    companion object {
        private const val MAX_RETRIES = 3
    }
}

@Singleton
class CloudModelRouter @Inject constructor(
    private val httpClient: HttpClient,
    private val vault: TinkVault,
    private val killSwitch: KillSwitch,
    private val budgetTracker: BudgetTracker,
) : ModelRouter {

    private fun activeKind(): CloudProviderKind {
        val raw = vault.getSecret(TinkVault.KEY_PROVIDER_NAME) ?: CloudProviderKind.GEMINI.name
        return runCatching { CloudProviderKind.valueOf(raw.uppercase()) }.getOrDefault(CloudProviderKind.GEMINI)
    }

    private fun adapterFor(kind: CloudProviderKind): LlmProviderAdapter = when (kind) {
        CloudProviderKind.GEMINI -> GeminiAdapter()
        CloudProviderKind.OPENAI -> OpenAiAdapter()
        CloudProviderKind.ANTHROPIC -> AnthropicAdapter()
    }

    private fun modelIdFor(kind: CloudProviderKind, role: ModelRole): String = when (kind) {
        CloudProviderKind.GEMINI -> when (role) {
            ModelRole.PLANNER -> "gemini-2.5-pro"
            ModelRole.READER -> "gemini-2.5-flash-lite"
            ModelRole.RENDERER -> "gemini-2.5-flash"
        }
        CloudProviderKind.OPENAI -> when (role) {
            ModelRole.PLANNER -> "gpt-4.1"
            ModelRole.READER -> "gpt-4.1-mini"
            ModelRole.RENDERER -> "gpt-4.1-mini"
        }
        CloudProviderKind.ANTHROPIC -> when (role) {
            ModelRole.PLANNER -> "claude-sonnet-4-5"
            ModelRole.READER -> "claude-haiku-4-5"
            ModelRole.RENDERER -> "claude-sonnet-4-5"
        }
    }

    override fun tierFor(role: ModelRole): ModelTier {
        val kind = activeKind()
        val modelId = modelIdFor(kind, role)
        return CloudModelTier(
            id = "${kind.name.lowercase()}:$modelId",
            modelId = modelId,
            capabilities = ModelCaps(
                maxContextTokens = 128_000,
                supportsSchemaOutput = true,
                supportsToolCalls = role == ModelRole.PLANNER,
                supportsCaching = true,
            ),
            httpClient = httpClient,
            vault = vault,
            killSwitch = killSwitch,
            budgetTracker = budgetTracker,
            adapterProvider = { adapterFor(activeKind()) },
        )
    }
}

@Module
@InstallIn(SingletonComponent::class)
object CloudNetworkModule {
    @Provides
    @Singleton
    fun provideOkHttpClient(killSwitch: KillSwitch): OkHttpClient {
        val client = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
        killSwitch.registerCancelHook { client.dispatcher.cancelAll() }
        return client
    }

    @Provides
    @Singleton
    fun provideKtorClient(okHttpClient: OkHttpClient): HttpClient = HttpClient(OkHttp) {
        engine { preconfigured = okHttpClient }
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class CloudBindingsModule {
    @Binds
    @Singleton
    abstract fun bindModelRouter(impl: CloudModelRouter): ModelRouter
}
