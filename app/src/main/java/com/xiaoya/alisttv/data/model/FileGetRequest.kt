package com.xiaoya.alisttv.data.model

import kotlinx.serialization.Serializable

@Serializable
data class FileGetRequest(
    val path: String,
    val password: String = ""
)