package com.example.media

import android.content.Context
import android.net.Uri

data class SubtitleCue(
    val startMs: Long,
    val endMs: Long,
    val text: String,
)

/**
 * Parses .srt, .vtt, .ass/.ssa, .sub (SubViewer/MicroDVD), .smi, .mpl, and timecoded .txt files
 * into normalized [SubtitleCue] lists for real-time rendering and subtitle-based seeking.
 */
object SubtitleParser {
    private val srtTimeRegex = Regex(
        """(\d{1,2}):(\d{2}):(\d{2})[,.](\d{1,3})\s*-->\s*(\d{1,2}):(\d{2}):(\d{2})[,.](\d{1,3})""",
    )
    private val vttShortTimeRegex = Regex(
        """(\d{2}):(\d{2})\.(\d{3})\s*-->\s*(\d{2}):(\d{2})\.(\d{3})""",
    )
    private val assDialogueRegex = Regex(
        """^Dialogue:\s*[^,]*,(\d+:\d{2}:\d{2}\.\d{2}),(\d+:\d{2}:\d{2}\.\d{2}),[^,]*,[^,]*,[^,]*,[^,]*,[^,]*,[^,]*,(.*)$""",
        RegexOption.IGNORE_CASE,
    )
    private val microDvdRegex = Regex("""^\{(\d+)\}\{(\d+)\}(.+)$""")
    private val mpl2Regex = Regex("""^\[(\d+)]\[(\d+)](.+)$""")
    private val tagStripRegex = Regex("""<[^>]+>|\{[^}]+\}""")

    fun loadFromUri(context: Context, uri: Uri, hintName: String = ""): List<SubtitleCue> {
        val raw = runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
        }.getOrNull().orEmpty()
        if (raw.isBlank()) return emptyList()
        return parse(raw, hintName.ifBlank { uri.lastPathSegment.orEmpty() })
    }

    fun parse(rawInput: String, fileName: String = ""): List<SubtitleCue> {
        val normalized = rawInput.removePrefix("\uFEFF").replace("\r\n", "\n").replace("\r", "\n")
        val lower = fileName.lowercase()
        val cues = when {
            lower.endsWith(".ass") || lower.endsWith(".ssa") || normalized.contains("[Events]") -> parseAss(normalized)
            lower.endsWith(".smi") || normalized.contains("<SAMI>", ignoreCase = true) -> parseSami(normalized)
            lower.endsWith(".mpl") -> parseMpl2(normalized)
            else -> {
                val srt = parseSrtOrVtt(normalized)
                if (srt.isNotEmpty()) srt
                else {
                    val mdvd = parseMicroDvd(normalized)
                    if (mdvd.isNotEmpty()) mdvd else parseMpl2(normalized)
                }
            }
        }
        return cues.sortedBy { it.startMs }
    }

    fun findActiveCue(cues: List<SubtitleCue>, positionMs: Long): SubtitleCue? {
        if (cues.isEmpty()) return null
        var low = 0
        var high = cues.lastIndex
        while (low <= high) {
            val mid = (low + high) ushr 1
            val cue = cues[mid]
            when {
                positionMs < cue.startMs -> high = mid - 1
                positionMs > cue.endMs -> low = mid + 1
                else -> return cue
            }
        }
        return null
    }

    fun findNextCueStart(cues: List<SubtitleCue>, currentMs: Long): Long? =
        cues.firstOrNull { it.startMs > currentMs + 250L }?.startMs

    fun findPrevCueStart(cues: List<SubtitleCue>, currentMs: Long): Long? =
        cues.lastOrNull { it.startMs < currentMs - 500L }?.startMs

    private fun parseSrtOrVtt(text: String): List<SubtitleCue> {
        val blocks = text.split(Regex("""\n{2,}"""))
        val result = mutableListOf<SubtitleCue>()
        for (block in blocks) {
            val lines = block.lines().map { it.trim() }.filter { it.isNotEmpty() }
            if (lines.isEmpty()) continue
            val timeLineIndex = lines.indexOfFirst { it.contains("-->") }
            if (timeLineIndex == -1) continue
            val timeLine = lines[timeLineIndex]
            val longMatch = srtTimeRegex.find(timeLine)
            val shortMatch = if (longMatch == null) vttShortTimeRegex.find(timeLine) else null

            val (startMs, endMs) = when {
                longMatch != null -> {
                    val g = longMatch.groupValues
                    toMs(g[1], g[2], g[3], g[4]) to toMs(g[5], g[6], g[7], g[8])
                }
                shortMatch != null -> {
                    val g = shortMatch.groupValues
                    toMs("0", g[1], g[2], g[3]) to toMs("0", g[4], g[5], g[6])
                }
                else -> continue
            }

            val body = lines.drop(timeLineIndex + 1)
                .joinToString("\n")
                .replace(tagStripRegex, "")
                .trim()
            if (body.isNotEmpty()) {
                result.add(SubtitleCue(startMs, endMs, body))
            }
        }
        return result
    }

    private fun parseAss(text: String): List<SubtitleCue> {
        val result = mutableListOf<SubtitleCue>()
        text.lineSequence().forEach { line ->
            val match = assDialogueRegex.find(line.trim()) ?: return@forEach
            val start = parseAssTime(match.groupValues[1])
            val end = parseAssTime(match.groupValues[2])
            val cleaned = match.groupValues[3]
                .replace("\\N", "\n")
                .replace("\\n", "\n")
                .replace(tagStripRegex, "")
                .trim()
            if (cleaned.isNotEmpty() && end > start) {
                result.add(SubtitleCue(start, end, cleaned))
            }
        }
        return result
    }

    private fun parseMicroDvd(text: String, fps: Double = 25.0): List<SubtitleCue> {
        val result = mutableListOf<SubtitleCue>()
        text.lineSequence().forEach { line ->
            val match = microDvdRegex.find(line.trim()) ?: return@forEach
            val start = ((match.groupValues[1].toLongOrNull() ?: return@forEach) * 1000.0 / fps).toLong()
            val end = ((match.groupValues[2].toLongOrNull() ?: return@forEach) * 1000.0 / fps).toLong()
            val cleaned = match.groupValues[3].replace("|", "\n").replace(tagStripRegex, "").trim()
            if (cleaned.isNotEmpty() && end > start) result.add(SubtitleCue(start, end, cleaned))
        }
        return result
    }

    private fun parseMpl2(text: String): List<SubtitleCue> {
        val result = mutableListOf<SubtitleCue>()
        text.lineSequence().forEach { line ->
            val match = mpl2Regex.find(line.trim()) ?: return@forEach
            val start = (match.groupValues[1].toLongOrNull() ?: return@forEach) * 100L
            val end = (match.groupValues[2].toLongOrNull() ?: return@forEach) * 100L
            val cleaned = match.groupValues[3].replace("|", "\n").replace(tagStripRegex, "").trim()
            if (cleaned.isNotEmpty() && end > start) result.add(SubtitleCue(start, end, cleaned))
        }
        return result
    }

    private fun parseSami(text: String): List<SubtitleCue> {
        val syncRegex = Regex("""<SYNC\s+Start=(\d+)>([^<]*(?:<(?!SYNC)[^>]*>[^<]*)*)""", RegexOption.IGNORE_CASE)
        val matches = syncRegex.findAll(text).toList()
        val result = mutableListOf<SubtitleCue>()
        matches.forEachIndexed { idx, m ->
            val start = m.groupValues[1].toLongOrNull() ?: return@forEachIndexed
            val end = matches.getOrNull(idx + 1)?.groupValues?.get(1)?.toLongOrNull() ?: (start + 3500L)
            val cleaned = m.groupValues[2]
                .replace(Regex("""<br\s*/?>""", RegexOption.IGNORE_CASE), "\n")
                .replace(tagStripRegex, "")
                .replace("&nbsp;", " ")
                .trim()
            if (cleaned.isNotEmpty() && end > start) result.add(SubtitleCue(start, end, cleaned))
        }
        return result
    }

    private fun parseAssTime(value: String): Long {
        val parts = value.split(":", ".")
        if (parts.size < 4) return 0L
        val h = parts[0].toLongOrNull() ?: 0L
        val m = parts[1].toLongOrNull() ?: 0L
        val s = parts[2].toLongOrNull() ?: 0L
        val cs = parts[3].toLongOrNull() ?: 0L
        return ((h * 3600 + m * 60 + s) * 1000) + (cs * 10)
    }

    private fun toMs(h: String, m: String, s: String, ms: String): Long {
        val hours = h.toLongOrNull() ?: 0L
        val minutes = m.toLongOrNull() ?: 0L
        val seconds = s.toLongOrNull() ?: 0L
        val millis = ms.padEnd(3, '0').take(3).toLongOrNull() ?: 0L
        return ((hours * 3600 + minutes * 60 + seconds) * 1000) + millis
    }
}
