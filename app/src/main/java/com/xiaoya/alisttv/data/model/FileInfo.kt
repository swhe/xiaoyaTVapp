package com.xiaoya.alisttv.data.model

import kotlinx.serialization.Serializable

/**
 * 文件/目录条目
 *
 * type: 1 = 目录, 2 = 视频, 3 = 音频, 4 = 文本, 5 = 图片, 6 = 其他
 */
@Serializable
data class FileInfo(
    val name: String,
    val size: Long = 0,
    val is_dir: Boolean = false,
    val modified: String = "",
    val sign: String = "",
    val thumb: String = "",
    val type: Int = 0,
    val created: String? = null,
    val path: String? = null
) {
    val isDirectory: Boolean get() = is_dir || type == 1
    val isVideo: Boolean get() = type == 2
}