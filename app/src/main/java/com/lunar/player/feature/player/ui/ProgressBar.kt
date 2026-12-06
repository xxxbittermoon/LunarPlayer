package com.lunar.player.feature.player.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.lunar.player.ui.theme.LunarTheme

/**
 * 播放进度条。
 *
 * 特性：
 * - 3px 高，knob 11px
 * - 缓冲层（半透明白）
 * - 拖动时显示气泡，松手才 seek
 * - 支持片头片尾色块（P4 接入）
 *
 * 约束：拖动中只预览不 seek（AGENT-PLAYER §10.3）
 */
@Composable
fun ProgressBar(
    positionMs: Long,
    durationMs: Long,
    bufferedMs: Long,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
    segments: List<ProgressSegment> = emptyList(),
) {
    val colors = LunarTheme.colors
    var widthPx by remember { mutableStateOf(0) }
    var dragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }

    val positionFraction = if (durationMs > 0) {
        positionMs.toFloat() / durationMs
    } else 0f
    val bufferedFraction = if (durationMs > 0) {
        bufferedMs.toFloat() / durationMs
    } else 0f

    // 拖动时用 dragFraction，否则用实际进度
    val displayFraction = if (dragging) dragFraction else positionFraction
    val displayMs = if (dragging) (dragFraction * durationMs).toLong() else positionMs

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp)
            .onSizeChanged { widthPx = it.width }
            .pointerInput(durationMs) {
                if (durationMs <= 0) return@pointerInput
                detectTapGestures { offset ->
                    val f = (offset.x / size.width).coerceIn(0f, 1f)
                    onSeek((f * durationMs).toLong())
                }
            }
            .pointerInput(durationMs) {
                if (durationMs <= 0) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        dragging = true
                        dragFraction = (offset.x / size.width).coerceIn(0f, 1f)
                    },
                    onDragEnd = {
                        dragging = false
                        onSeek((dragFraction * durationMs).toLong())
                    },
                    onDragCancel = { dragging = false },
                ) { change, _ ->
                    dragFraction = (change.position.x / size.width).coerceIn(0f, 1f)
                }
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        // 轨道
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(Color.White.copy(alpha = 0.22f), RoundedCornerShape(3.dp)),
        )

        // 片头片尾色块
        segments.forEach { seg ->
            val startF = (seg.startMs.toFloat() / durationMs).coerceIn(0f, 1f)
            val endF = (seg.endMs.toFloat() / durationMs).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth(endF - startF)
                    .fillMaxHeight()
                    .offset(x = with(LocalDensity.current) { (startF * widthPx).toDp() })
                    .background(seg.color.copy(alpha = 0.75f), RoundedCornerShape(3.dp)),
            )
        }

        // 缓冲
        Box(
            modifier = Modifier
                .fillMaxWidth(bufferedFraction)
                .height(3.dp)
                .background(Color.White.copy(alpha = 0.34f), RoundedCornerShape(3.dp)),
        )

        // 已播放
        Box(
            modifier = Modifier
                .fillMaxWidth(displayFraction)
                .height(3.dp)
                .background(colors.accent, RoundedCornerShape(3.dp)),
        )

        // Knob
        Box(
            modifier = Modifier
                .fillMaxWidth(displayFraction)
                .height(28.dp),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Box(
                modifier = Modifier
                    .size(if (dragging) 14.dp else 11.dp)
                    .background(colors.accent, CircleShape),
            )
        }

        // 拖动气泡
        if (dragging && durationMs > 0) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(displayFraction)
                    .height(28.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Text(
                    text = formatTime(displayMs),
                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                    color = colors.accent,
                    modifier = Modifier
                        .offset(y = (-22).dp)
                        .background(
                            Color.Black.copy(alpha = 0.8f),
                            RoundedCornerShape(6.dp),
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
        }
    }
}

/** 进度条上的区间标记（片头/片尾） */
data class ProgressSegment(
    val startMs: Long,
    val endMs: Long,
    val color: Color,
)

/** 毫秒 → mm:ss 或 h:mm:ss */
fun formatTime(ms: Long): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return if (h > 0) {
        "%d:%02d:%02d".format(h, m, s)
    } else {
        "%02d:%02d".format(m, s)
    }
}

