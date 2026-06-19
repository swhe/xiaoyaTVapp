package com.xiaoya.alisttv.data.model

import kotlinx.serialization.Serializable

@Serializable
data class AuthData(
    val token: String
)