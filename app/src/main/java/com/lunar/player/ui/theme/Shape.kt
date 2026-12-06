package com.lunar.player.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * 圆角 Token。与 PRD §9.3 一致。
 */
object LunarRadius {
    val Sheet = 26.dp
    val Card = 18.dp
    val Small = 12.dp
    val Chip = 999.dp
}

val LunarShapes = Shapes(
    extraSmall = RoundedCornerShape(LunarRadius.Small),
    small = RoundedCornerShape(LunarRadius.Small),
    medium = RoundedCornerShape(LunarRadius.Card),
    large = RoundedCornerShape(LunarRadius.Card),
    extraLarge = RoundedCornerShape(LunarRadius.Sheet),
)

