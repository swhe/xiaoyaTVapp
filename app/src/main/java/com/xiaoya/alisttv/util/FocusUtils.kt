package com.xiaoya.alisttv.util

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * TV 焦点修饰符
 * - 聚焦时放大 1.05x
 * - 聚焦时显示紫色边框
 *
 * 任何可点击的 Card / Button 都应使用此 Modifier 增强焦点可见性
 */
fun Modifier.tvFocusable(
    focusedBorderColor: Color = Color(0xFF6B5BFF),
    focusedScale: Float = 1.05f,
    borderWidth: Int = 3
): Modifier = composed {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) focusedScale else 1f,
        animationSpec = tween(durationMillis = 200),
        label = "tvFocusScale"
    )

    this
        .scale(scale)
        .onFocusChanged { state: FocusState ->
            isFocused = state.isFocused
        }
        .border(
            width = if (isFocused) borderWidth.dp else 0.dp,
            color = focusedBorderColor,
            shape = RoundedCornerShape(12.dp)
        )
        .focusable()
}