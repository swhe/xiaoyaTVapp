package com.xiaoya.alisttv.util

import java.util.Locale

object UrlUtils {

    /**
     * 阿里云 OSS 缩略图 URL 通常自带签名查询参数，可以直接使用。
     * 如果 URL 中没有 x-oss-process 参数则原样返回。
     */
    fun buildThumbUrl(original: String): String {
        if (original.isBlank()) return original
        return original
    }

    /**
     * 格式化文件大小为可读字符串（B / KB / MB / GB / TB）
     */
    fun formatSize(bytes: Long): String {
        if (bytes <= 0) return ""
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        var size = bytes.toDouble()
        var unitIndex = 0
        while (size >= 1024 && unitIndex < units.size - 1) {
            size /= 1024
            unitIndex++
        }
        return String.format(Locale.getDefault(), "%.1f %s", size, units[unitIndex])
    }
}