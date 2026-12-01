package com.akari.reader.data.media

import com.akari.reader.domain.AnimeStreamResolver
import com.akari.reader.domain.ResolvedStream

class DefaultAnimeStreamResolver : AnimeStreamResolver {

    override fun resolveStream(rawUrlOrUri: String): ResolvedStream {
        val clean = rawUrlOrUri.trim()
        if (clean.isEmpty()) {
            return ResolvedStream.Invalid("No video stream URL or local URI provided.")
        }

        val lowered = clean.lowercase()
        val isSafeLocalContent = lowered.startsWith("content://") || lowered.startsWith("file://")
        val isHttps = lowered.startsWith("https://")
        val isLoopbackHttp = lowered.startsWith("http://localhost") ||
            lowered.startsWith("http://127.0.0.1") ||
            lowered.startsWith("http://10.0.2.2")

        if (!isSafeLocalContent && !isHttps && !isLoopbackHttp) {
            return ResolvedStream.Invalid(
                "Stream URL must use https://, content://, or localhost/127.0.0.1 companion server HTTP.",
            )
        }

        val formatHint = when {
            lowered.contains(".m3u8") -> "HLS"
            lowered.contains(".mpd") -> "DASH"
            lowered.contains(".mkv") -> "MKV"
            lowered.contains(".webm") -> "WEBM"
            lowered.contains(".mp4") || lowered.contains(".m4v") -> "MP4"
            isSafeLocalContent -> "LOCAL_MEDIA"
            else -> "AUTO"
        }

        return ResolvedStream.Ready(
            uriString = clean,
            isLocal = isSafeLocalContent,
            formatHint = formatHint,
        )
    }
}
