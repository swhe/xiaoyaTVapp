package com.xiaoya.alisttv.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

private val Context.progressDataStore by preferencesDataStore(name = "alist_progress")

/**
 * 按视频路径持久化播放进度（毫秒）
 *
 * 使用 path 路径作为 key（带 `/` 前缀，如 "/电影/xxx.mp4"）
 * 使用 JSON 简单序列化：直接每个 path 一条独立的 stringSetPreferencesKey 不行，
 * 因为 DataStore 没有 map 类型。采用每个文件单独 key（hash）或者字符串拼接。
 *
 * 这里采用字符串拼接方式：把所有 (path|position) 对用换行符连接。
 * 对于个人 TV 设备使用场景，进度项数量通常 < 100，足够。
 */
@Singleton
class PlayerProgressStorage @Inject constructor(
    @ApplicationContext private val context: Context
) {

    /**
     * 读取视频的上次播放位置（毫秒），不存在返回 0
     */
    suspend fun getPosition(path: String): Long {
        val map = readAll()
        return map[path] ?: 0L
    }

    /**
     * 保存进度（仅当 > 0 时）
     */
    suspend fun savePosition(path: String, positionMs: Long) {
        if (positionMs <= 0L) return
        val map = readAll().toMutableMap()
        map[path] = positionMs
        writeAll(map)
    }

    /**
     * 清除指定路径的进度
     */
    suspend fun clearPosition(path: String) {
        val map = readAll().toMutableMap()
        if (map.remove(path) != null) {
            writeAll(map)
        }
    }

    private suspend fun readAll(): Map<String, Long> {
        val prefs = context.progressDataStore.data.first()
        val raw = prefs[KEY_PROGRESS_MAP] ?: return emptyMap()
        if (raw.isBlank()) return emptyMap()
        val result = mutableMapOf<String, Long>()
        raw.split(SEPARATOR_RECORD).forEach { record ->
            val parts = record.split(SEPARATOR_FIELD)
            if (parts.size == 2) {
                val path = parts[0]
                val pos = parts[1].toLongOrNull()
                if (path.isNotEmpty() && pos != null) {
                    result[path] = pos
                }
            }
        }
        return result
    }

    private suspend fun writeAll(map: Map<String, Long>) {
        val encoded = map.entries.joinToString(SEPARATOR_RECORD) { (path, pos) ->
            "${path.encode()}${SEPARATOR_FIELD}${pos}"
        }
        context.progressDataStore.edit { prefs ->
            prefs[KEY_PROGRESS_MAP] = encoded
        }
    }

    private fun String.encode(): String =
        this.replace(SEPARATOR_RECORD, "%7C")
            .replace(SEPARATOR_FIELD, "%1F")

    companion object {
        private val KEY_PROGRESS_MAP = stringPreferencesKey("progress_map")

        // 字段分隔符：使用 ASCII 控制字符避免与正常文件名冲突
        private const val SEPARATOR_RECORD = "\u001E"  // Record Separator
        private const val SEPARATOR_FIELD = "\u001F"   // Unit Separator
    }
}