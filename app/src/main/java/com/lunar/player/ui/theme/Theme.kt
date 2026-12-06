package com.lunar.player.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * LunarPlayer 色板（v7 设计语言）。
 *
 * 与 HTML 原型 design/app.html 完全一致：
 * - 纯黑底 #000000
 * - 雾蓝强调 #8FA3BF
 * - 三级文字 FAFAFA / 8A8A90 / 5A5A62
 * - 发丝线 6% / 10%
 */
@Immutable
data class LunarColors(
    val bg: Color,
    val bgElevated: Color,
    val card: Color,
    val cardHigh: Color,
    val line: Color,
    val lineStrong: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val textDisabled: Color,
    val accent: Color,
    val onAccent: Color,
    val accentSoft: Color,
    val danger: Color,
    val success: Color,
    val isDark: Boolean,
)

private val DarkColors = LunarColors(
    bg = Color(0xFF000000),
    bgElevated = Color(0xFF0C0E13),
    card = Color(0xFF0A0A0C),
    cardHigh = Color(0xFF121216),
    line = Color(0x0FFFFFFF),
    lineStrong = Color(0x1AFFFFFF),
    textPrimary = Color(0xFFFAFAFA),
    textSecondary = Color(0xFF8A8A90),
    textTertiary = Color(0xFF5A5A62),
    textDisabled = Color(0xFF4A5262),
    accent = Color(0xFF8FA3BF),
    onAccent = Color(0xFF0A0E14),
    accentSoft = Color(0x298FA3BF),
    danger = Color(0xFFFF5F57),
    success = Color(0xFF41D68A),
    isDark = true,
)

private val LightColors = LunarColors(
    bg = Color(0xFFF4F5F8),
    bgElevated = Color(0xFFFFFFFF),
    card = Color(0xFFFFFFFF),
    cardHigh = Color(0xFFEEF0F5),
    line = Color(0x140C1018),
    lineStrong = Color(0x240C1018),
    textPrimary = Color(0xFF12151C),
    textSecondary = Color(0xFF5B6474),
    textTertiary = Color(0xFF8A93A3),
    textDisabled = Color(0xFFB8BFC9),
    accent = Color(0xFF5E7A99),
    onAccent = Color(0xFFFFFFFF),
    accentSoft = Color(0x1A5E7A99),
    danger = Color(0xFFE5484D),
    success = Color(0xFF30A46C),
    isDark = false,
)

val LocalLunarColors = staticCompositionLocalOf { DarkColors }

/** 便捷访问 */
object LunarTheme {
    val colors: LunarColors
        @Composable get() = LocalLunarColors.current
    val dimens get() = LunarDimens
    val radius get() = LunarRadius
}

@Composable
fun LunarTheme(
    darkTheme: Boolean = true,   // v7 默认纯黑，跟随系统留到 M5
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors

    val m3Scheme = if (darkTheme) {
        darkColorScheme(
            primary = colors.accent,
            onPrimary = colors.onAccent,
            background = colors.bg,
            onBackground = colors.textPrimary,
            surface = colors.card,
            onSurface = colors.textPrimary,
            surfaceVariant = colors.cardHigh,
            onSurfaceVariant = colors.textSecondary,
            outline = colors.lineStrong,
            error = colors.danger,
        )
    } else {
        lightColorScheme(
            primary = colors.accent,
            onPrimary = colors.onAccent,
            background = colors.bg,
            onBackground = colors.textPrimary,
            surface = colors.card,
            onSurface = colors.textPrimary,
            surfaceVariant = colors.cardHigh,
            onSurfaceVariant = colors.textSecondary,
            outline = colors.lineStrong,
            error = colors.danger,
        )
    }

    CompositionLocalProvider(LocalLunarColors provides colors) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = LunarTypography,
            shapes = LunarShapes,
            content = content,
        )
    }
}
