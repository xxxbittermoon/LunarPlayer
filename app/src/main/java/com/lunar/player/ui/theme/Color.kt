package com.lunar.player.ui.theme

import androidx.compose.ui.graphics.Color

// ============ 深色（默认） ============
val BgDark = Color(0xFF07080B)
val BgElevatedDark = Color(0xFF0C0E13)
val CardDark = Color(0xFF14171E)
val CardHighDark = Color(0xFF1B1F28)
val LineDark = Color(0x14FFFFFF)      // white 8%
val LineStrongDark = Color(0x24FFFFFF) // white 14%
val TextPriDark = Color(0xFFF2F4F8)
val TextSecDark = Color(0xFF9AA3B2)
val TextTerDark = Color(0xFF6A7385)

// ============ 浅色 ============
val BgLight = Color(0xFFF4F5F8)
val BgElevatedLight = Color(0xFFFFFFFF)
val CardLight = Color(0xFFFFFFFF)
val CardHighLight = Color(0xFFEEF0F5)
val LineLight = Color(0x140C1018)
val LineStrongLight = Color(0x240C1018)
val TextPriLight = Color(0xFF12151C)
val TextSecLight = Color(0xFF5B6474)
val TextTerLight = Color(0xFF8A93A3)

// ============ 语义色（两套通用） ============
val Danger = Color(0xFFFF5F57)
val Success = Color(0xFF41D68A)

/**
 * 强调色（5 选 1）。
 * [accent] 用于主按钮背景、进度条、选中态、关键数字。
 * [onAccent] 是压在强调色上的文字颜色。
 */
enum class AccentPalette(
    val key: String,
    val label: String,
    val accent: Color,
    val onAccent: Color,
    val soft: Color,
) {
    Amber(
        key = "amber",
        label = "琥珀金",
        accent = Color(0xFFFFB648),
        onAccent = Color(0xFF20160A),
        soft = Color(0x29FFB648),
    ),
    Sky(
        key = "sky",
        label = "天青蓝",
        accent = Color(0xFF5EB8FF),
        onAccent = Color(0xFF0A1A26),
        soft = Color(0x295EB8FF),
    ),
    Mint(
        key = "mint",
        label = "薄荷绿",
        accent = Color(0xFF4FE0A8),
        onAccent = Color(0xFF08201A),
        soft = Color(0x294FE0A8),
    ),
    Rose(
        key = "rose",
        label = "玫瑰粉",
        accent = Color(0xFFFF7A90),
        onAccent = Color(0xFF26090E),
        soft = Color(0x29FF7A90),
    ),
    Violet(
        key = "violet",
        label = "紫罗兰",
        accent = Color(0xFFA992FF),
        onAccent = Color(0xFF150A26),
        soft = Color(0x29A992FF),
    ),
    ;

    companion object {
        fun fromKey(key: String?): AccentPalette =
            entries.firstOrNull { it.key == key } ?: Amber
    }
}
