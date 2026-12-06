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
 * 项目自定义色板。Material3 的 ColorScheme 装不下我们的语义，
 * 所以额外提供一层 LunarColors，通过 CompositionLocal 注入。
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
    val accent: Color,
    val onAccent: Color,
    val accentSoft: Color,
    val danger: Color,
    val success: Color,
    val isDark: Boolean,
)

private val DarkColors = LunarColors(
    bg = BgDark,
    bgElevated = BgElevatedDark,
    card = CardDark,
    cardHigh = CardHighDark,
    line = LineDark,
    lineStrong = LineStrongDark,
    textPrimary = TextPriDark,
    textSecondary = TextSecDark,
    textTertiary = TextTerDark,
    accent = AccentPalette.Amber.accent,
    onAccent = AccentPalette.Amber.onAccent,
    accentSoft = AccentPalette.Amber.soft,
    danger = Danger,
    success = Success,
    isDark = true,
)

private val LightColors = LunarColors(
    bg = BgLight,
    bgElevated = BgElevatedLight,
    card = CardLight,
    cardHigh = CardHighLight,
    line = LineLight,
    lineStrong = LineStrongLight,
    textPrimary = TextPriLight,
    textSecondary = TextSecLight,
    textTertiary = TextTerLight,
    accent = AccentPalette.Amber.accent,
    onAccent = AccentPalette.Amber.onAccent,
    accentSoft = AccentPalette.Amber.soft,
    danger = Danger,
    success = Success,
    isDark = false,
)

val LocalLunarColors = staticCompositionLocalOf { DarkColors }

/** 便捷访问：LunarTheme.colors.textPrimary */
object LunarTheme {
    val colors: LunarColors
        @Composable get() = LocalLunarColors.current
    val dimens get() = LunarDimens
    val radius get() = LunarRadius
}

@Composable
fun LunarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    accent: AccentPalette = AccentPalette.Amber,
    content: @Composable () -> Unit,
) {
    val base = if (darkTheme) DarkColors else LightColors
    val colors = base.copy(
        accent = accent.accent,
        onAccent = accent.onAccent,
        accentSoft = accent.soft,
    )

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
