package com.xiaoya.alisttv.data.model

import kotlinx.serialization.Serializable

/**
 * /api/fs/get 返回的文件详情
 *
 * 关键字段：
 * - raw_url: 阿里云 OSS 签名直链，用于播放
 * - thumb: 缩略图 URL
 * - related: 同目录相关文件（用于查找字幕等）
 */
@Serializable
data class FileDetail(
    val name: String,
    val size: Long = 0,
    val is_dir: Boolean = false,
    val modified: String = "",
    val sign: String = "",
    val thumb: String = "",
    val type: Int = 0,
    val raw_url: String = "",
    val provider: String = "",
    val related: List<FileInfo>? = emptyList()
)
