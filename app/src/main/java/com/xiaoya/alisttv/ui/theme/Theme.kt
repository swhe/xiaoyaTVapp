package com.xiaoya.alisttv.ui.theme

import androidx.compose.material3.MaterialTheme as Material3Theme
import androidx.compose.material3.darkColorScheme as material3DarkColorScheme
import androidx.compose.runtime.Composable
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme

private val TVDarkColorScheme = darkColorScheme(
    primary = TVPrimary,
    onPrimary = TVOnPrimary,
    secondary = TVSecondary,
    onSecondary = TVBackground,
    background = TVBackground,
    onBackground = TVTextPrimary,
    surface = TVSurface,
    onSurface = TVTextPrimary,
    surfaceVariant = TVSurfaceVariant,
    onSurfaceVariant = TVTextSecondary,
    error = TVError,
    onError = TVTextPrimary,
)

// 为 mobile material3 组件（如 OutlinedTextField、Slider）提供匹配的深色配色
private val MobileDarkColorScheme = material3DarkColorScheme(
    primary = TVPrimary,
    onPrimary = TVOnPrimary,
    secondary = TVSecondary,
    onSecondary = TVBackground,
    background = TVBackground,
    onBackground = TVTextPrimary,
    surface = TVSurface,
    onSurface = TVTextPrimary,
    surfaceVariant = TVSurfaceVariant,
    onSurfaceVariant = TVTextSecondary,
    error = TVError,
    onError = TVTextPrimary,
)

@Composable
fun AListTVTheme(content: @Composable () -> Unit) {
    // 外层 tv-material3 给 TV 组件用
    MaterialTheme(
        colorScheme = TVDarkColorScheme,
        typography = TVTypography,
        content = {
            // 内层 mobile material3 给 OutlinedTextField/Slider 等用
            Material3Theme(
                colorScheme = MobileDarkColorScheme,
                content = content
            )
        }
    )
}
