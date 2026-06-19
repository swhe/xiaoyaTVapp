package com.xiaoya.alisttv.data.model

import kotlinx.serialization.Serializable

/**
 * AList 通用 API 响应包装
 * code = 200 表示成功；其他值失败
 */
@Serializable
data class AListResult<T>(
    val code: Int,
    val message: String = "",
    val data: T? = null
) {
    val isSuccess: Boolean get() = code == 200
}