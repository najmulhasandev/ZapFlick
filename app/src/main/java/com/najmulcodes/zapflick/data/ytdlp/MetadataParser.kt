package com.najmulcodes.zapflick.data.ytdlp

import com.najmulcodes.zapflick.domain.model.VideoMetadata
import org.json.JSONObject

/** Reads the title, thumbnail and so on from `yt-dlp --dump-single-json`. */
object MetadataParser {

    fun parse(sourceUrl: String, json: String): VideoMetadata {
        val root = JSONObject(json)
        return VideoMetadata(
            sourceUrl = sourceUrl,
            title = root.text("title") ?: sourceUrl,
            thumbnailUrl = root.text("thumbnail"),
            durationSeconds = root.optDouble("duration").takeIf { it >= 1 }?.toLong(),
            uploader = root.text("uploader"),
        )
    }

    private fun JSONObject.text(key: String): String? =
        if (isNull(key)) null else optString(key).takeIf { it.isNotBlank() }
}
