package com.xiaoya.alisttv.data.repository

interface AuthRepository {
    /**
     * 登录
     * @return Result.success(token) 或 Result.failure(异常)
     */
    suspend fun login(serverUrl: String, username: String, password: String): Result<String>

    suspend fun isLoggedIn(): Boolean

    suspend fun getToken(): String?

    suspend fun logout()

    suspend fun getServerUrl(): String?

    suspend fun getUsername(): String?

    suspend fun getPassword(): String?

    suspend fun saveServerUrl(url: String)

    suspend fun saveCredentials(username: String, password: String)
}