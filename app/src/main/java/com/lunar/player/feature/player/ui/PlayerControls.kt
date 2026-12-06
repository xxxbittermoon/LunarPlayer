package com.lunar.player.feature.player.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lunar.player.feature.player.PlayerUiState
import com.lunar.player.ui.theme.LunarTheme

/**
 * 播放器控制栏。
 *
 * 布局（PRD-PLAYER §3.1）：
 * - 顶部：返回 / 标题 / 更多
 * - 底部：进度条 / 控制按钮 / 工具栏
 *
 * 自动隐藏：3s 无操作（AGENT-PLAYER §3.3）
 */
@Composable
fun PlayerControls(
    state: PlayerUiState,
    onBack: () -> Unit,
    onPlayPause: () -> Unit,
    onSeek: (Long) -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onSpeedClick: () -> Unit,
    onSubtitleClick: () -> Unit,
    onAudioClick: () -> Unit,
    onFullscreenClick: () -> Unit,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
) {
    if (!visible) return

    val colors = LunarTheme.colors

    Box(modifier.fillMaxSize()) {
        // ---------- 顶部 ----------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.72f), Color.Transparent)
                    )
                )
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButtonSmall(onClick = onBack) {
                Icon(Icons.Rounded.ArrowBack, "返回", tint = Color.White)
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = state.title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            IconButtonSmall(onClick = { }) {
                Icon(Icons.Rounded.MoreVert, "更多", tint = Color.White)
            }
        }

        // ---------- 底部 ----------
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.86f))
                    )
                )
                .navigationBarsPadding()
                .padding(horizontal = 14.dp)
                .padding(bottom = 14.dp),
        ) {
            // 进度条
            ProgressBar(
                positionMs = state.positionMs,
                durationMs = state.durationMs,
                bufferedMs = state.bufferedMs,
                onSeek = onSeek,
            )

            Spacer(Modifier.height(6.dp))

            // 控制按钮
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButtonLarge(onClick = onPrev) {
                    Icon(Icons.Rounded.SkipPrevious, "上一集", tint = Color.White)
                }
                IconButtonLarge(onClick = { onSeek((state.positionMs - 10_000L).coerceAtLeast(0L)) }) {
                    Text("«10", color = Color.White, style = MaterialTheme.typography.labelSmall)
                }
                // 播放/暂停（主按钮，更大）
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(999.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    IconButtonLarge(onClick = onPlayPause) {
                        Icon(
                            if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            if (state.isPlaying) "暂停" else "播放",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
                IconButtonLarge(onClick = { onSeek((state.positionMs + 10_000L).coerceAtMost(state.durationMs)) }) {
                    Text("10»", color = Color.White, style = MaterialTheme.typography.labelSmall)
                }
                IconButtonLarge(onClick = onNext) {
                    Icon(Icons.Rounded.SkipNext, "下一集", tint = Color.White)
                }
            }

            Spacer(Modifier.height(4.dp))

            // 工具栏
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                ToolButton(
                    label = "${state.speed}×",
                    onClick = onSpeedClick,
                    active = state.speed != 1.0f,
                )
                ToolButton(label = "字幕", onClick = onSubtitleClick)
                ToolButton(label = "音轨", onClick = onAudioClick)
                ToolButton(label = "弹幕", onClick = { })
                IconButtonLarge(onClick = onFullscreenClick) {
                    Icon(Icons.Rounded.Fullscreen, "全屏", tint = Color(0xFFC9D1DE))
                }
            }
        }
    }
}

@Composable
private fun IconButtonSmall(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(999.dp)),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.material3.IconButton(onClick = onClick) { content() }
    }
}

@Composable
private fun IconButtonLarge(onClick: () -> Unit, content: @Composable () -> Unit) {
    androidx.compose.material3.IconButton(onClick = onClick, modifier = Modifier.size(44.dp)) {
        content()
    }
}

@Composable
private fun ToolButton(
    label: String,
    onClick: () -> Unit,
    active: Boolean = false,
) {
    androidx.compose.material3.TextButton(onClick = onClick) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) LunarTheme.colors.accent else Color(0xFFC9D1DE),
        )
    }
}
