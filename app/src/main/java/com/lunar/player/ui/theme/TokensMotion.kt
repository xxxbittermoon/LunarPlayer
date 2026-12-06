package com.lunar.player.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing

/**
 * 自动生成，请勿手改。源文件：design/tokens.json
 */
object LunarMotion {

    // ============ 时长（毫秒）============
    const val durInstant = 100
    const val durPress = 180
    const val durPage = 280
    const val durSheet = 340
    const val durSegment = 320
    const val durCarousel = 700
    const val durDanmaku = 7000

    // ============ 缓动 ============
    val standard: Easing = CubicBezierEasing(0.22f, 0.61f, 0.36f, 1f)
    val enter: Easing = CubicBezierEasing(0f, 0f, 0.2f, 1f)
    val exit: Easing = CubicBezierEasing(0.4f, 0f, 1f, 1f)
    val linear: Easing = LinearEasing

    // ============ 禁用清单（见设计规范）============
    // ✗ 列表项入场动画（滚动时掉帧）
    // ✗ 持续 transform:scale 循环（拖死合成器）
    // ✗ backdrop-filter 大面积模糊（部分 WebView 丢图层）

}