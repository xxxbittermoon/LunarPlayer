package com.lunar.player.feature.player.gesture

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * 三区手势识别。
 *
 * 区域：左 1/3 亮度，右 1/3 音量，中 1/3 进度
 * 判定：前 8dp 决定方向
 * 单双击：280ms 窗口，用 coroutine Job 标志（AGENT-PLAYER §3.3）
 *
 * 与上一版的区别：tapJob 提升为类字段，能跨手势保留，
 * 这样第二次点击才能被识别为双击。
 */
class PlayerGestureDetector(
    private val onBrightness: (Float) -> Unit,
    private val onVolume: (Float) -> Unit,
    private val onSeekPreview: (targetMs: Long, deltaMs: Long) -> Unit,
    private val onSeekCommit: (targetMs: Long) -> Unit,
    private val onSingleTap: () -> Unit,
    private val onDoubleTapCenter: () -> Unit,
    private val onDoubleTapSeek: (forward: Boolean) -> Unit,
    private val onLongPressStart: () -> Unit,
    private val onLongPressEnd: () -> Unit,
    private val onGestureStart: () -> Unit,
    private val onGestureEnd: () -> Unit,
) {

    companion object {
        private val DIRECTION_THRESHOLD = 8.dp
        private const val DOUBLE_TAP_TIMEOUT_MS = 280L
        private const val LONG_PRESS_TIMEOUT_MS = 420L
        private const val SEEK_RANGE_MS = 10 * 60 * 1000L
    }

    private enum class Zone { LEFT, MIDDLE, RIGHT }

    /** 单双击判定：这个 Job 必须跨手势存在 */
    private var tapJob: Job? = null

    /** 拖动中记录的 seek 目标（松手才提交） */
    private var seekTarget: Long = -1L

    suspend fun PointerInputScope.detect(
        getDurationMs: () -> Long,
        getPositionMs: () -> Long,
        getBrightness: () -> Float,
        getVolume: () -> Float,
        scope: CoroutineScope,
    ) = coroutineScope {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val startX = down.position.x
            val startY = down.position.y
            val width = size.width.toFloat()
            val height = size.height.toFloat()
            val zone = zoneOf(startX, width)

            var directionDecided = false
            var isHorizontal = false
            var longPressFired = false
            var moved = false
            seekTarget = -1L

            // 长按计时器
            val longPressJob = launch {
                delay(LONG_PRESS_TIMEOUT_MS)
                if (!directionDecided && !longPressFired) {
                    longPressFired = true
                    onLongPressStart()
                }
            }

            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Main)
                val change = event.changes.firstOrNull() ?: break

                if (!change.pressed) break   // 抬起

                val dx = change.position.x - startX
                val dy = change.position.y - startY

                if (!directionDecided) {
                    val threshold = DIRECTION_THRESHOLD.toPx()
                    if (abs(dx) < threshold && abs(dy) < threshold) {
                        change.consume()
                        continue
                    }
                    directionDecided = true
                    isHorizontal = abs(dx) > abs(dy)
                    moved = true
                    longPressJob.cancel()
                    onGestureStart()
                }

                if (!isHorizontal) {
                    when (zone) {
                        Zone.LEFT -> {
                            val target = (getBrightness() - dy / (height * 0.6f) * 0.5f)
                                .coerceIn(0f, 1f)
                            onBrightness(target)
                        }
                        Zone.RIGHT -> {
                            val target = (getVolume() - dy / (height * 0.6f) * 0.5f)
                                .coerceIn(0f, 1f)
                            onVolume(target)
                        }
                        Zone.MIDDLE -> Unit
                    }
                } else if (zone == Zone.MIDDLE) {
                    val duration = getDurationMs()
                    if (duration > 0) {
                        val deltaMs = (dx / width * SEEK_RANGE_MS).toLong()
                        val target = (getPositionMs() + deltaMs).coerceIn(0L, duration)
                        seekTarget = target
                        onSeekPreview(target, deltaMs)
                    }
                }

                change.consume()
            }

            longPressJob.cancel()

            when {
                // 长按结束
                longPressFired -> {
                    onLongPressEnd()
                    onGestureEnd()
                }

                // 没有移动 = 点击
                !moved -> {
                    if (tapJob != null) {
                        // 第二次点击 → 双击
                        tapJob?.cancel()
                        tapJob = null
                        when (zone) {
                            Zone.LEFT -> onDoubleTapSeek(false)
                            Zone.RIGHT -> onDoubleTapSeek(true)
                            Zone.MIDDLE -> onDoubleTapCenter()
                        }
                    } else {
                        // 第一次点击 → 等 280ms 看有没有第二次
                        tapJob = scope.launch {
                            delay(DOUBLE_TAP_TIMEOUT_MS)
                            tapJob = null
                            onSingleTap()
                        }
                    }
                }

                // 拖动结束 → 提交 seek
                else -> {
                    if (isHorizontal && zone == Zone.MIDDLE && seekTarget >= 0) {
                        onSeekCommit(seekTarget)
                        seekTarget = -1L
                    }
                    onGestureEnd()
                }
            }
        }
    }

    private fun zoneOf(x: Float, width: Float): Zone {
        val third = width / 3f
        return when {
            x < third -> Zone.LEFT
            x > third * 2 -> Zone.RIGHT
            else -> Zone.MIDDLE
        }
    }
}
