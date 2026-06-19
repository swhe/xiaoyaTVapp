package com.xiaoya.alisttv.data.model

import kotlinx.serialization.Serializable

@Serializable
data class UserInfo(
    val id: Int = 0,
    val username: String = "",
    val role: Int = 0,
    val permission: Int = 0,
    val base_path: String = "/",
    val disabled: Boolean = false
)