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

/**
 * 尺寸 Token。与 PRD §9.3 一致。
 */
object LunarDimens {
    val TabBarHeight = 64.dp
    val HeroHeight = 520.dp
    val PosterWidth = 112.dp
    val PosterHeight = 168.dp
    val ContinueCardWidth = 196.dp
    val ContinueCardHeight = 110.dp
    val ScreenPadding = 20.dp
    val CardGap = 12.dp
    val RowGap = 10.dp

    val IconButtonSize = 38.dp
    val IconSmall = 16.dp
    val IconNormal = 22.dp
}
