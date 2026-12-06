package com.lunar.player.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * 圆角 Token（v7 六档）。
 *
 * 与 HTML 原型一致：
 * - xs 7dp    标签、角标
 * - sm 11dp   规格按钮、季触发器
 * - md 14dp   操作按钮、集缩略图、海报
 * - lg 18dp   大卡片
 * - xl 32dp   底栏
 * - pill 999  胶囊
 */
object LunarRadius {
    val xs = 7.dp
    val sm = 11.dp
    val md = 14.dp
    val lg = 18.dp
    val xl = 32.dp
    val pill = 999.dp
}

val LunarShapes = Shapes(
    extraSmall = RoundedCornerShape(LunarRadius.xs),
    small = RoundedCornerShape(LunarRadius.sm),
    medium = RoundedCornerShape(LunarRadius.md),
    large = RoundedCornerShape(LunarRadius.lg),
    extraLarge = RoundedCornerShape(LunarRadius.xl),
)
