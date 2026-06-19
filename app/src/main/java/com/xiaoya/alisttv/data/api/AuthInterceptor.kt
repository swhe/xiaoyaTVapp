package com.xiaoya.alisttv.data.api

import com.xiaoya.alisttv.data.local.TokenStorage
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 自动注入 JWT Token 到 Authorization header
 *
 * 注意：AList 使用纯 token 字符串，没有 "Bearer " 前缀
 */
@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenStorage: TokenStorage
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        // 跳过登录接口的 token 注入
        val isLoginRequest = request.url.encodedPath.endsWith("/api/auth/login")
        val isPublicRequest = request.url.encodedPath.endsWith("/api/public/settings")

        if (isLoginRequest || isPublicRequest) {
            return chain.proceed(request)
        }

        val token = runBlocking { tokenStorage.getToken() }
        val newRequest = if (token.isNullOrEmpty()) {
            request
        } else {
            request.newBuilder()
                .header("Authorization", token)
                .build()
        }
        return chain.proceed(newRequest)
    }
}