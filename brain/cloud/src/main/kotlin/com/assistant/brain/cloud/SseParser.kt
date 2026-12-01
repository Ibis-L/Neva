package com.assistant.brain.cloud

import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.readUTF8Line
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

data class SseFrame(
    val event: String?,
    val data: String,
)

/**
 * Manual line-by-line SSE parser over a Ktor ByteReadChannel.
 * Supports POST streaming endpoints and honours coroutine cancellation between lines.
 */
object SseParser {
    fun parse(channel: ByteReadChannel): Flow<SseFrame> = flow {
        var currentEvent: String? = null
        val dataLines = mutableListOf<String>()

        while (!channel.isClosedForRead) {
            currentCoroutineContext().ensureActive()
            val line = channel.readUTF8Line(64 * 1024) ?: break
            when {
                line.isEmpty() -> {
                    if (dataLines.isNotEmpty()) {
                        emit(SseFrame(currentEvent, dataLines.joinToString("\n")))
                        dataLines.clear()
                    }
                    currentEvent = null
                }
                line.startsWith(":") -> Unit // SSE comment / keepalive
                line.startsWith("event:") -> currentEvent = line.removePrefix("event:").trim()
                line.startsWith("data:") -> {
                    val payload = line.removePrefix("data:").trimStart()
                    if (payload == "[DONE]") return@flow
                    dataLines.add(payload)
                }
            }
        }
        if (dataLines.isNotEmpty()) {
            emit(SseFrame(currentEvent, dataLines.joinToString("\n")))
        }
    }
}
