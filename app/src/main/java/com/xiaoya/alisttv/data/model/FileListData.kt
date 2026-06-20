package com.xiaoya.alisttv.data.model

import kotlinx.serialization.Serializable

/**
 * /api/fs/list 返回的目录列表数据
 */
@Serializable
data class FileListData(
    val content: List<FileInfo>? = emptyList(),
    val total: Int = 0,
    val readme: String = "",
    val write: Boolean = false,
    val provider: String = ""
)