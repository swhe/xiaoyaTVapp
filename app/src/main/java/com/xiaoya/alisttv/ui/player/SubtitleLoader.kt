package com.xiaoya.alisttv.ui.player

import android.net.Uri
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import com.xiaoya.alisttv.data.model.FileDetail

/**
 * 字幕自动加载工具
 *
 * 从 FileDetail.related 中查找与视频同主名的字幕文件（.srt / .ass / .ssa / .vtt），
 * 拼接完整路径后获取 raw_url，构建 MediaItem.SubtitleConfiguration 列表。
 */
object SubtitleLoader {

    private val SUBTITLE_EXTENSIONS = setOf(".srt", ".ass", ".ssa", ".vtt")

    /**
     * 构建字幕配置列表
     *
     * @param detail 视频文件详情
     * @param videoPath 视频的完整路径（用于拼接字幕完整路径），如 "/电影/4K/movie.mp4"
     * @param getUrl 给定文件路径，返回其 raw_url（应在 IO 协程内调用）
     */
    suspend fun buildSubtitleConfigs(
        detail: FileDetail,
        videoPath: String,
        getUrl: suspend (String) -> String?
    ): List<MediaItem.SubtitleConfiguration> {
        if (detail.related.isNullOrEmpty()) return emptyList()

        val videoBaseName = stripExtension(fileNameOf(videoPath))
        val videoDir = directoryOf(videoPath)
        if (videoBaseName.isEmpty() || videoDir.isEmpty()) return emptyList()

        val subtitles = mutableListOf<MediaItem.SubtitleConfiguration>()

        for (related in detail.related ?: emptyList()) {
            if (related.isDirectory) continue

            val relatedBaseName = stripExtension(related.name)
            if (!relatedBaseName.equals(videoBaseName, ignoreCase = true)) continue

            val ext = extensionOf(related.name).lowercase()
            if (ext !in SUBTITLE_EXTENSIONS) continue

            val subtitlePath = "$videoDir/${related.name}"
            val subtitleUrl = getUrl(subtitlePath) ?: continue

            val mimeType = when (ext) {
                ".srt" -> "application/x-subrip"
                ".ass", ".ssa" -> "text/x-ssa"
                ".vtt" -> "text/vtt"
                else -> "application/x-subrip"
            }

            // 尝试从文件名推断语言：xxx.zh.srt / xxx.eng.srt
            val lang = parseLanguageTag(related.name) ?: "und"

            subtitles += MediaItem.SubtitleConfiguration.Builder(Uri.parse(subtitleUrl))
                .setMimeType(mimeType)
                .setLanguage(lang)
                .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                .build()
        }

        return subtitles
    }

    /**
     * "/电影/4K/movie.mp4" -> "movie.mp4"
     */
    private fun fileNameOf(path: String): String {
        val idx = path.lastIndexOf('/')
        return if (idx >= 0) path.substring(idx + 1) else path
    }

    /**
     * "/电影/4K/movie.mp4" -> "/电影/4K"
     */
    private fun directoryOf(path: String): String {
        val idx = path.lastIndexOf('/')
        return if (idx > 0) path.substring(0, idx) else ""
    }

    private fun stripExtension(name: String): String {
        val dot = name.lastIndexOf('.')
        return if (dot > 0) name.substring(0, dot) else name
    }

    private fun extensionOf(name: String): String {
        val dot = name.lastIndexOf('.')
        return if (dot >= 0) name.substring(dot) else ""
    }

    /**
     * 解析文件名中的语言标签，例如 "movie.zh.srt" -> "zh", "movie.eng.srt" -> "eng"
     */
    private fun parseLanguageTag(filename: String): String? {
        val name = stripExtension(filename)
        val parts = name.split('.')
        if (parts.size < 2) return null
        val langCode = parts.last().lowercase()
        return if (langCode.length in 2..3 && langCode.all { it.isLetter() }) {
            langCode
        } else {
            null
        }
    }
}