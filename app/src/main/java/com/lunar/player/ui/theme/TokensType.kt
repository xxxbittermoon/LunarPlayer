package com.lunar.player.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/**
 * 自动生成，请勿手改。源文件：design/tokens.json
 */
val LunarTypography = Typography(
    // 页面大标题
    headlineLarge = TextStyle(
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.W800,
        letterSpacing = (-0.03).em,
    ),

    // 轮播主标题
    headlineMedium = TextStyle(
        fontSize = 30.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.W800,
        letterSpacing = (-0.025).em,
    ),

    // 栏目标题
    titleLarge = TextStyle(
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.W600,  // 设计值 650
        letterSpacing = (-0.02).em,
    ),

    // 卡片标题/按钮
    titleMedium = TextStyle(
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.W600,  // 设计值 650
        letterSpacing = (0).em,
    ),

    // 正文
    bodyMedium = TextStyle(
        fontSize = 13.sp,
        lineHeight = 19.sp,
        fontWeight = FontWeight.W400,
        letterSpacing = (0).em,
    ),

    // 辅助文字
    bodySmall = TextStyle(
        fontSize = 11.5.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.W400,
        letterSpacing = (0).em,
    ),

    // 标签/角标
    labelSmall = TextStyle(
        fontSize = 10.5.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.W700,
        letterSpacing = (0.04).em,
    ),

)
/**
 * ⚠️ 字重映射约束（AGENT-PLAYER §2.3）
 *
 * 设计稿用 650 / 750（CSS 支持 1-1000 连续值），
 * 但 Compose 的 FontWeight 只有 W100~W900 九档。
 *
 * 映射规则：
 *   650 -> W600
 *   750 -> W700
 *
 * 写代码时直接用 W600 / W700，不要写 W650（编译不过）。
 */
