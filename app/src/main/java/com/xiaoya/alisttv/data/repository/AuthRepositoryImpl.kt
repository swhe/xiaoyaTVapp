package com.xiaoya.alisttv.data.repository

import com.xiaoya.alisttv.data.api.AListApi
import com.xiaoya.alisttv.data.local.TokenStorage
import com.xiaoya.alisttv.data.model.AuthRequest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: AListApi,
    private val tokenStorage: TokenStorage
) : AuthRepository {

    override suspend fun login(
        serverUrl: String,
        username: String,
        password: String
    ): Result<String> {
        return try {
            // 规范化 URL
            val normalizedUrl = normalizeServerUrl(serverUrl)
            tokenStorage.saveServerUrl(normalizedUrl)
            tokenStorage.saveCredentials(username, password)

            val response = api.login(AuthRequest(username = username, password = password))
            if (!response.isSuccess) {
                return Result.failure(RuntimeException(response.message.ifBlank { "登录失败" }))
            }
            val token = response.data?.token
                ?: return Result.failure(RuntimeException("登录响应缺少 token"))

            tokenStorage.saveToken(token)
            Result.success(token)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun isLoggedIn(): Boolean = !tokenStorage.getToken().isNullOrEmpty()

    override suspend fun getToken(): String? = tokenStorage.getToken()

    override suspend fun logout() {
        tokenStorage.clearAll()
    }

    override suspend fun getServerUrl(): String? = tokenStorage.getServerUrl()

    override suspend fun getUsername(): String? = tokenStorage.getUsername()

    override suspend fun getPassword(): String? = tokenStorage.getPassword()

    override suspend fun saveServerUrl(url: String) = tokenStorage.saveServerUrl(url)

    override suspend fun saveCredentials(username: String, password: String) =
        tokenStorage.saveCredentials(username, password)

    /**
     * URL 必须以 / 结尾，否则 Retrofit 会报错
     */
    private fun normalizeServerUrl(url: String): String {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return ""
        var normalized = trimmed
        if (!normalized.startsWith("http://") && !normalized.startsWith("https://")) {
            normalized = "http://$normalized"
        }
        if (!normalized.endsWith("/")) {
            normalized = "$normalized/"
        }
        return normalized
    }
}