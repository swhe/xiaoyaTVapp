package com.xiaoya.alisttv.util

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.ArrayDeque

/**
 * 内存日志缓冲，供开发者模式页面展示最近 N 条日志。
 *
 * 注意：仅用于调试，不替代 Logcat；App 进程死掉就清空。
 */
object DevLog {
    private const val MAX_LINES = 200

    private val lines = ArrayDeque<String>(MAX_LINES)
    private val _flow = MutableStateFlow<List<String>>(emptyList())
    val flow: StateFlow<List<String>> = _flow.asStateFlow()

    @Synchronized
    fun add(tag: String, message: String) {
        val entry = "[${System.currentTimeMillis() % 100000}] $tag: $message"
        if (lines.size >= MAX_LINES) lines.removeFirst()
        lines.addLast(entry)
        _flow.value = lines.toList()
    }

    @Synchronized
    fun clear() {
        lines.clear()
        _flow.value = emptyList()
    }
}
