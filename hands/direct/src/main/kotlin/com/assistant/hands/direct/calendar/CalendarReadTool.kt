package com.assistant.hands.direct.calendar

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import com.assistant.core.model.AdditionalValue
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
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import javax.inject.Inject

/**
 * Reads calendar instances for a time window.
 * Splits output into USER/PRIVATE (time slots) and EXTERNAL/PRIVATE (invite titles/descriptions/locations)
 * to prevent calendar-invite prompt injection from reaching trusted planning.
 */
class CalendarReadTool @Inject constructor(
    @ApplicationContext private val context: Context,
) : Tool {
    private val json = Json { ignoreUnknownKeys = true }

    override val spec = ToolSpec(
        name = "calendar.read",
        description = "Reads calendar events between startMs and endMs (epoch milliseconds).",
        inputSchemaJson = """{"type":"object","properties":{"startMs":{"type":"integer"},"endMs":{"type":"integer"}},"required":["startMs","endMs"]}""",
        outputSchemaJson = """{"type":"object","properties":{"count":{"type":"integer"},"slots":{"type":"array"}}}""",
        risk = RiskTier.READ,
        maxSensitivityRead = Sensitivity.PRIVATE,
        outputTrust = Trust.USER,
        egress = Egress.NONE,
        idempotency = Idempotency.PURE,
        timeoutMs = 5_000L,
        requiredPermissions = listOf(Manifest.permission.READ_CALENDAR),
    )

    override suspend fun execute(call: ResolvedCall, ctx: ToolContext): ToolOutcome {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) != PackageManager.PERMISSION_GRANTED) {
            return ToolOutcome.NeedsPermission(Manifest.permission.READ_CALENDAR)
        }
        val args = runCatching { json.parseToJsonElement(call.argsJson).jsonObject }.getOrNull()
            ?: return ToolOutcome.Failure(FailureCode.INVALID_ARGS, retryable = false, trustedDetail = "Invalid JSON args")
        val startMs = args["startMs"]?.jsonPrimitive?.longOrNull
        val endMs = args["endMs"]?.jsonPrimitive?.longOrNull
        if (startMs == null || endMs == null || endMs <= startMs) {
            return ToolOutcome.Failure(FailureCode.INVALID_ARGS, retryable = false, trustedDetail = "Invalid startMs/endMs")
        }

        return withContext(Dispatchers.IO) {
            val builder = CalendarContract.Instances.CONTENT_URI.buildUpon()
            ContentUris.appendId(builder, startMs)
            ContentUris.appendId(builder, endMs)
            val projection = arrayOf(
                CalendarContract.Instances.EVENT_ID,
                CalendarContract.Instances.BEGIN,
                CalendarContract.Instances.END,
                CalendarContract.Instances.TITLE,
                CalendarContract.Instances.EVENT_LOCATION,
            )

            val slots = mutableListOf<Pair<Long, Long>>()
            val untrustedDetails = mutableListOf<Triple<String, String, String>>()

            context.contentResolver.query(builder.build(), projection, null, null, "${CalendarContract.Instances.BEGIN} ASC")?.use { cursor ->
                val idxBegin = cursor.getColumnIndexOrThrow(CalendarContract.Instances.BEGIN)
                val idxEnd = cursor.getColumnIndexOrThrow(CalendarContract.Instances.END)
                val idxTitle = cursor.getColumnIndexOrThrow(CalendarContract.Instances.TITLE)
                val idxLoc = cursor.getColumnIndexOrThrow(CalendarContract.Instances.EVENT_LOCATION)
                while (cursor.moveToNext()) {
                    val b = cursor.getLong(idxBegin)
                    val e = cursor.getLong(idxEnd)
                    val t = cursor.getString(idxTitle).orEmpty()
                    val l = cursor.getString(idxLoc).orEmpty()
                    slots.add(b to e)
                    untrustedDetails.add(Triple(t, l, "$b-$e"))
                }
            }

            val slotsJson = buildJsonObject {
                put("count", slots.size)
                put(
                    "slots",
                    buildJsonArray {
                        slots.forEach { (b, e) ->
                            add(buildJsonObject { put("beginMs", b); put("endMs", e) })
                        }
                    },
                )
            }.toString()

            val detailsJson = buildJsonObject {
                put(
                    "events",
                    buildJsonArray {
                        untrustedDetails.forEach { (title, loc, span) ->
                            add(buildJsonObject { put("title", title); put("location", loc); put("span", span) })
                        }
                    },
                )
            }.toString()

            ToolOutcome.Success(
                json = slotsJson,
                label = Label(Trust.USER, Sensitivity.PRIVATE, setOf("calendar.slots")),
                type = "CalendarSlots",
                additionalValues = listOf(
                    AdditionalValue(
                        suffix = "details",
                        type = "CalendarEventDetails",
                        json = detailsJson,
                        label = Label(Trust.EXTERNAL, Sensitivity.PRIVATE, setOf("calendar.invites")),
                    ),
                ),
            )
        }
    }

    override suspend fun verify(call: ResolvedCall, out: ToolOutcome.Success, ctx: ToolContext): Verification =
        Verification(passed = true, evidenceJson = """{"tool":"calendar.read","ok":true}""")
}
