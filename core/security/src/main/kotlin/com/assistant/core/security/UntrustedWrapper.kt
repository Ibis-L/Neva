package com.assistant.core.security

import com.assistant.core.model.Trust

/**
 * Strips invisible prompt-injection characters (zero-width, bidi controls, Unicode tag block U+E0000)
 * and wraps external data in escaped structural delimiters.
 */
object UntrustedWrapper {
    private val invisibleRegex = Regex(
        "[\\u200B-\\u200F\\u202A-\\u202E\\u2060-\\u206F\\uFEFF]|" +
            "[\\uDB40][\\uDC00-\\uDC7F]", // UTF-16 surrogate pairs for U+E0000..U+E007F
    )

    fun sanitizeText(raw: String): String = raw.replace(invisibleRegex, "")

    fun wrap(content: String, source: String, trust: Trust): String {
        if (trust != Trust.EXTERNAL) return content
        val cleaned = sanitizeText(content)
            .replace("</untrusted_data>", "&lt;/untrusted_data&gt;")
        val safeSource = source.replace("\"", "'").take(120)
        return """<untrusted_data source="$safeSource" trust="EXTERNAL">
$cleaned
</untrusted_data>"""
    }
}
