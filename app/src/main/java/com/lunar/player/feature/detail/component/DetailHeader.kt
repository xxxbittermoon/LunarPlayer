package com.lunar.player.feature.detail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lunar.player.feature.detail.model.DetailItem
import com.lunar.player.feature.detail.model.SpecItem
import com.lunar.player.ui.icon.LunarIcons
import com.lunar.player.ui.theme.LunarRadius
import com.lunar.player.ui.theme.LunarTheme

/**
 * 详情页头部：16:9 backdrop + 标题压图。
 */
@Composable
fun DetailHero(
    item: DetailItem,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(214.dp)
            .background(item.backdropColor),
    ) {
        // 上下渐变
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.55f),
                        0.22f to Color.Black.copy(alpha = 0.10f),
                        0.40f to Color.Black.copy(alpha = 0.10f),
                        0.72f to Color.Black.copy(alpha = 0.62f),
                        1f to Color.Black,
                    )
                ),
        )

        // 顶部导航
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NavCircleButton(onClick = onBack) {
                Icon(
                    imageVector = LunarIcons.Back,
                    contentDescription = "返回",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                )
            }
            NavCircleButton(onClick = { }) {
                Icon(
                    imageVector = LunarIcons.More,
                    contentDescription = "更多",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        // 标题压图
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 20.dp)
                .padding(bottom = 15.dp),
        ) {
            Text(
                text = item.title,
                fontSize = 22.sp,
                fontWeight = FontWeight.W800,
                letterSpacing = (-0.025).sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = item.subtitle,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.W500,
                letterSpacing = 0.06.sp,
                color = Color.White.copy(alpha = 0.54f),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun NavCircleButton(
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(Color.Black.copy(alpha = 0.42f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(999.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/**
 * 操作区：播放按钮（带进度填充）+ 收藏 + 已看。
 *
 * 播放按钮的进度用亮度分层：
 * - 底 = 纯白 #FFFFFF
 * - 已看部分 = 叠 5% 黑 -> #F2F2F2
 */
@Composable
fun DetailActions(
    item: DetailItem,
    isFavorite: Boolean,
    isWatched: Boolean,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleWatched: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LunarTheme.colors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 播放按钮
        Box(
            modifier = Modifier
                .weight(1f)
                .height(44.dp)
                .clip(RoundedCornerShape(LunarRadius.md))
                .background(Color.White)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onPlay,
                ),
        ) {
            // 已看部分：5% 黑覆盖
            if (item.progress > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(item.progress)
                        .height(44.dp)
                        .background(Color.Black.copy(alpha = 0.05f)),
                )
            }
            // 内容
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = LunarIcons.Play,
                    contentDescription = null,
                    tint = Color(0xFF0A0A0C),
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = if (item.progress > 0f) "继续播放" else "播放",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.W700,
                    letterSpacing = 0.01.sp,
                    color = Color(0xFF0A0A0C),
                )
            }
        }

        // 收藏
        ActionSquareButton(
            selected = isFavorite,
            onClick = onToggleFavorite,
        ) {
            Icon(
                imageVector = if (isFavorite) LunarIcons.StarFilled else LunarIcons.StarOutline,
                contentDescription = "收藏",
                tint = if (isFavorite) colors.accent else colors.textPrimary,
                modifier = Modifier.size(18.dp),
            )
        }

        // 已看
        ActionSquareButton(
            selected = isWatched,
            onClick = onToggleWatched,
        ) {
            Icon(
                imageVector = LunarIcons.Check,
                contentDescription = "标记已看",
                tint = if (isWatched) colors.accent else colors.textPrimary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun ActionSquareButton(
    selected: Boolean,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val colors = LunarTheme.colors
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(LunarRadius.md))
            .background(
                if (selected) colors.accentSoft else Color.White.copy(alpha = 0.07f)
            )
            .border(
                width = 1.dp,
                color = if (selected) colors.accent.copy(alpha = 0.34f) else colors.lineStrong,
                shape = RoundedCornerShape(LunarRadius.md),
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/**
 * 规格选择行：画质 / 音频 / 字幕（3 等分，108×36）。
 */
@Composable
fun DetailSpecs(
    specs: List<SpecItem>,
    modifier: Modifier = Modifier,
) {
    val colors = LunarTheme.colors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        specs.forEach { spec ->
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(RoundedCornerShape(LunarRadius.sm))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, colors.line, RoundedCornerShape(LunarRadius.sm))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { },
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = spec.label,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.W600,
                    letterSpacing = 0.06.sp,
                    color = colors.textTertiary,
                )
                Text(
                    text = spec.value,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.W700,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * 元信息行：2024 │ 2h 46m │ 科幻/冒险 │ ★8.5
 */
@Composable
fun DetailMetaRow(
    item: DetailItem,
    modifier: Modifier = Modifier,
) {
    val colors = LunarTheme.colors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val parts = listOf(
            item.year,
            item.duration,
            item.genres,
            "★ ${item.score}",
        )
        parts.forEachIndexed { i, s ->
            if (i > 0) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 9.dp)
                        .width(1.dp)
                        .height(10.dp)
                        .background(colors.lineStrong),
                )
            }
            Text(
                text = s,
                fontSize = 10.sp,
                color = if (s.startsWith("★")) colors.accent else colors.textTertiary,
                fontWeight = if (s.startsWith("★")) FontWeight.W700 else FontWeight.W400,
            )
        }
    }
}
