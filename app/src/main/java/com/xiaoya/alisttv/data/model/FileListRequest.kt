package com.xiaoya.alisttv.data.model

import kotlinx.serialization.Serializable

@Serializable
data class FileListRequest(
    val path: String,
    val page: Int = 1,
    val per_page: Int = 40,
    val password: String = "",
    val refresh: Boolean = false
)