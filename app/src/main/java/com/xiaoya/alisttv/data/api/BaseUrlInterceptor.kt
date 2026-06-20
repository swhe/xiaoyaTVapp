package com.xiaoya.alisttv.data.api

import com.xiaoya.alisttv.data.local.TokenStorage
import kotlinx.coroutines.runBlocking
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 在每次请求前用 DataStore 里的最新 serverUrl 重写 host / port / scheme / base path。
 *
 * 背景：NetworkModule 提供的 Retrofit 是 @Singleton，启动时就冻结了 baseUrl。
 * 用户在登录页改 serverUrl 不会重建 Retrofit，导致请求仍打到旧地址。
 * 这个拦截器在 OkHttp 链上兜底：每次请求都从 TokenStorage 读最新 serverUrl，
 * 替换原 URL 的 scheme/host/port 及前缀路径前缀。
 */
@Singleton
class BaseUrlInterceptor @Inject constructor(
    private val tokenStorage: TokenStorage
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val savedUrl = runBlocking { tokenStorage.getServerUrl() }
        if (savedUrl.isNullOrBlank()) {
            return chain.proceed(request)
        }
        val newBase = savedUrl.toHttpUrlOrNull()
        if (newBase == null) {
            return chain.proceed(request)
        }
        val original = request.url
        val rewritten = original.newBuilder()
            .scheme(newBase.scheme)
            .host(newBase.host)
            .port(newBase.port)
            .encodedPath(original.encodedPath)
            .build()
        return chain.proceed(request.newBuilder().url(rewritten).build())
    }
}
