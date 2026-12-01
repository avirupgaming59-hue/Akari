package com.akari.reader.core.media

import java.nio.charset.Charset

data class SubtitleCue(
    val startMs: Long,
    val endMs: Long,
    val text: String,
)

object SubtitleParser {

    val SUPPORTED_CHARSETS = listOf("UTF-8", "ISO-8859-1", "Windows-1252", "Shift_JIS")

    fun decodeBytes(bytes: ByteArray, charsetName: String = "UTF-8"): String {
        val charset = runCatching { Charset.forName(charsetName) }.getOrDefault(Charsets.UTF_8)
        return String(bytes, charset)
    }

    fun parseBytes(bytes: ByteArray, charsetName: String = "UTF-8"): List<SubtitleCue> {
        return parse(decodeBytes(bytes, charsetName))
    }

    fun parse(rawContent: String): List<SubtitleCue> {
        val normalized = rawContent
            .replace("\uFEFF", "")
            .replace("\r\n", "\n")
            .trim()
        if (normalized.isEmpty()) return emptyList()

        return when {
            normalized.contains("[Events]", ignoreCase = true) ||
                normalized.lines().any { it.startsWith("Dialogue:", ignoreCase = true) } -> parseAss(normalized)
            else -> parseSrtOrVtt(normalized)
        }
    }

    fun findActiveCueText(
        cues: List<SubtitleCue>,
        positionMs: Long,
        offsetMs: Long = 0L,
    ): String {
        if (cues.isEmpty()) return ""
        val effectivePos = positionMs - offsetMs
        return cues
            .filter { effectivePos in it.startMs..it.endMs }
            .joinToString("\n") { it.text }
    }

    private fun parseSrtOrVtt(content: String): List<SubtitleCue> {
        val blocks = content.split(Regex("\n{2,}"))
        val cues = mutableListOf<SubtitleCue>()
        val timeRegex = Regex("""(\d{1,2}:)?\d{2}:\d{2}[.,]\d{3}\s*-->\s*(\d{1,2}:)?\d{2}:\d{2}[.,]\d{3}""")

        for (block in blocks) {
            val lines = block.lines().map { it.trim() }.filter { it.isNotEmpty() }
            if (lines.isEmpty()) continue
            if (lines.first().startsWith("WEBVTT", ignoreCase = true) ||
                lines.first().startsWith("NOTE", ignoreCase = true) ||
                lines.first().startsWith("STYLE", ignoreCase = true)
            ) {
                continue
            }

            val timeIdx = lines.indexOfFirst { timeRegex.containsMatchIn(it) }
            if (timeIdx < 0) continue

            val parts = lines[timeIdx].split("-->")
            if (parts.size < 2) continue
            val startMs = parseTimestampMs(parts[0].trim()) ?: continue
            val endMs = parseTimestampMs(parts[1].trim().substringBefore(" ")) ?: continue
            val text = lines.drop(timeIdx + 1)
                .joinToString("\n")
                .replace(Regex("<[^>]+>"), "")
                .trim()
            if (text.isNotEmpty()) {
                cues.add(SubtitleCue(startMs, endMs, text))
            }
        }
        return cues.sortedBy { it.startMs }
    }

    private fun parseAss(content: String): List<SubtitleCue> {
        val cues = mutableListOf<SubtitleCue>()
        var formatFields: List<String> = listOf(
            "Layer", "Start", "End", "Style", "Name", "MarginL", "MarginR", "MarginV", "Effect", "Text",
        )
        for (rawLine in content.lines()) {
            val line = rawLine.trim()
            if (line.startsWith("Format:", ignoreCase = true)) {
                val defs = line.substringAfter(":").split(",").map { it.trim() }
                if (defs.size >= 4) formatFields = defs
            } else if (line.startsWith("Dialogue:", ignoreCase = true)) {
                val payload = line.substringAfter(":")
                val parts = payload.split(",", limit = formatFields.size)
                val startIdx =
                    formatFields.indexOfFirst { it.equals("Start", ignoreCase = true) }.takeIf { it >= 0 } ?: 1
                val endIdx = formatFields.indexOfFirst { it.equals("End", ignoreCase = true) }.takeIf { it >= 0 } ?: 2
                val textIdx =
                    formatFields.indexOfFirst { it.equals("Text", ignoreCase = true) }.takeIf { it >= 0 }
                        ?: (parts.size - 1)
                if (parts.size > maxOf(startIdx, endIdx, textIdx)) {
                    val startMs = parseAssTimestampMs(parts[startIdx].trim()) ?: continue
                    val endMs = parseAssTimestampMs(parts[endIdx].trim()) ?: continue
                    val cleaned = parts[textIdx]
                        .replace(Regex("""\{[^}]*}"""), "")
                        .replace("\\N", "\n")
                        .replace("\\n", "\n")
                        .trim()
                    if (cleaned.isNotEmpty()) {
                        cues.add(SubtitleCue(startMs, endMs, cleaned))
                    }
                }
            }
        }
        return cues.sortedBy { it.startMs }
    }

    fun parseTimestampMs(raw: String): Long? {
        val clean = raw.replace(',', '.').trim()
        val segments = clean.split(":")
        return runCatching {
            when (segments.size) {
                3 -> {
                    val h = segments[0].toLong()
                    val m = segments[1].toLong()
                    val secParts = segments[2].split(".")
                    val s = secParts[0].toLong()
                    val ms = secParts.getOrElse(1) { "0" }.padEnd(3, '0').take(3).toLong()
                    ((h * 3600) + (m * 60) + s) * 1000L + ms
                }
                2 -> {
                    val m = segments[0].toLong()
                    val secParts = segments[1].split(".")
                    val s = secParts[0].toLong()
                    val ms = secParts.getOrElse(1) { "0" }.padEnd(3, '0').take(3).toLong()
                    ((m * 60) + s) * 1000L + ms
                }
                else -> return null
            }
        }.getOrNull()
    }

    private fun parseAssTimestampMs(raw: String): Long? {
        val segments = raw.trim().split(":")
        if (segments.size != 3) return null
        return runCatching {
            val h = segments[0].toLong()
            val m = segments[1].toLong()
            val secParts = segments[2].split(".")
            val s = secParts[0].toLong()
            val cs = secParts.getOrElse(1) { "0" }.padEnd(2, '0').take(2).toLong()
            ((h * 3600) + (m * 60) + s) * 1000L + (cs * 10L)
        }.getOrNull()
    }
}
