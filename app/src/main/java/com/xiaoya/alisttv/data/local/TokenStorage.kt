package com.xiaoya.alisttv.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "alist_prefs")

/**
 * JWT Token 和服务器地址的持久化存储
 */
@Singleton
class TokenStorage @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val DEFAULT_SERVER_URL = "http://192.168.1.90:5678/"

        private val KEY_TOKEN = stringPreferencesKey("jwt_token")
        private val KEY_SERVER_URL = stringPreferencesKey("server_url")
        private val KEY_USERNAME = stringPreferencesKey("username")
        private val KEY_PASSWORD = stringPreferencesKey("password")
    }

    val tokenFlow: Flow<String?> = context.dataStore.data.map { it[KEY_TOKEN] }
    val serverUrlFlow: Flow<String?> = context.dataStore.data.map { it[KEY_SERVER_URL] }
    val usernameFlow: Flow<String?> = context.dataStore.data.map { it[KEY_USERNAME] }
    val passwordFlow: Flow<String?> = context.dataStore.data.map { it[KEY_PASSWORD] }

    suspend fun getToken(): String? = context.dataStore.data.map { it[KEY_TOKEN] }.first()

    suspend fun getServerUrl(): String? = context.dataStore.data.map { it[KEY_SERVER_URL] }.first()

    suspend fun getUsername(): String? = context.dataStore.data.map { it[KEY_USERNAME] }.first()

    suspend fun getPassword(): String? = context.dataStore.data.map { it[KEY_PASSWORD] }.first()

    suspend fun saveToken(token: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_TOKEN] = token
        }
    }

    suspend fun saveServerUrl(url: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_SERVER_URL] = url
        }
    }

    suspend fun saveCredentials(username: String, password: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_USERNAME] = username
            prefs[KEY_PASSWORD] = password
        }
    }

    suspend fun clearAll() {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_TOKEN)
        }
    }
}