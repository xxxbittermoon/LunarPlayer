package com.lunar.player.feature.detail.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lunar.player.feature.detail.model.Episode
import com.lunar.player.feature.detail.model.Season
import com.lunar.player.ui.icon.LunarIcons
import com.lunar.player.ui.theme.LunarRadius
import com.lunar.player.ui.theme.LunarTheme

/**
 * 剧集区：季选择器（浮层）+ 横排集卡片。
 *
 * 关键行为（对齐原型）：
 * - 进入时自动定位到「正在观看」的那一集并居中
 * - 季浮层宽度 = 触发器宽度
 * - 集卡片 160×90（16:9），可横滑
 */
@Composable
fun EpisodeSection(
    seasons: List<Season>,
    initialSeasonIndex: Int = 0,
    onEpisodeClick: (seasonIdx: Int, ep: Episode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LunarTheme.colors
    var seasonIdx by remember { mutableIntStateOf(initialSeasonIndex) }
    var menuOpen by remember { androidx.compose.runtime.mutableStateOf(false) }

    val currentSeason = seasons.getOrNull(seasonIdx) ?: return

    // 找「正在观看」的集（有进度但不是 100%）
    val currentEpIndex = remember(currentSeason) {
        currentSeason.episodes.indexOfFirst { it.progress in 1..99 }
            .takeIf { it >= 0 }
            ?: currentSeason.episodes.indexOfFirst { it.progress == 0 }.takeIf { it >= 0 }
            ?: 0
    }

    Column(modifier) {
        // ---------- 标题行 + 季选择器 ----------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = "剧集",
                fontSize = 14.5.sp,
                fontWeight = FontWeight.W700,
                letterSpacing = (-0.01).sp,
                color = colors.textPrimary,
            )

            // 季选择器（浮层锚点）
            Box {
                Row(
                    modifier = Modifier
                        .height(26.dp)
                        .clip(RoundedCornerShape(LunarRadius.sm))
                        .background(Color.White.copy(alpha = 0.06f))
                        .border(1.dp, colors.lineStrong, RoundedCornerShape(LunarRadius.sm))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { menuOpen = !menuOpen },
                        )
                        .padding(horizontal = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = currentSeason.name,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.W650,
                        color = colors.textPrimary,
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "共 ${seasons.size} 季",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.W600,
                        color = colors.textTertiary,
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = LunarIcons.ChevronDown,
                        contentDescription = null,
                        tint = colors.textTertiary,
                        modifier = Modifier.size(11.dp),
                    )
                }

                // 浮层（绝对定位在触发器下方，不推开内容）
                if (menuOpen) {
                    SeasonMenu(
                        seasons = seasons,
                        currentIndex = seasonIdx,
                        onSelect = {
                            seasonIdx = it
                            menuOpen = false
                        },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 32.dp),
                    )
                }
            }
        }

        // ---------- 横排集卡片 ----------
        val listState = rememberLazyListState()
        val density = LocalDensity.current
        val screenWidth = LocalConfiguration.current.screenWidthDp

        // 自动居中到当前集
        LaunchedEffect(currentEpIndex, seasonIdx) {
            val cardWidthPx = with(density) { 160.dp.toPx() }
            val gapPx = with(density) { 11.dp.toPx() }
            val screenPx = with(density) { screenWidth.dp.toPx() }
            val paddingPx = with(density) { 20.dp.toPx() }

            val targetCenter = paddingPx + currentEpIndex * (cardWidthPx + gapPx) + cardWidthPx / 2
            val scroll = (targetCenter - screenPx / 2).toInt().coerceAtLeast(0)
            listState.scrollToItem(0, -scroll)
        }

        LazyRow(
            state = listState,
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(11.dp),
        ) {
            itemsIndexed(currentSeason.episodes) { _, ep ->
                EpisodeCard(
                    episode = ep,
                    onClick = { onEpisodeClick(seasonIdx, ep) },
                )
            }
        }
    }
}

@Composable
private fun SeasonMenu(
    seasons: List<Season>,
    currentIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LunarTheme.colors

    Column(
        modifier = modifier
            .width(110.dp)
            .clip(RoundedCornerShape(LunarRadius.sm))
            .background(Color(0xFF1C1C1E))
            .border(1.dp, colors.lineStrong, RoundedCornerShape(LunarRadius.sm))
            .padding(5.dp),
    ) {
        seasons.forEachIndexed { i, s ->
            val on = i == currentIndex
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (on) colors.accentSoft else Color.Transparent)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onSelect(i) },
                    )
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = s.name,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.W650,
                    color = if (on) colors.accent else colors.textSecondary,
                )
                Text(
                    text = "共 ${s.episodes.size} 集",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.W600,
                    color = if (on) colors.accent.copy(alpha = 0.72f) else colors.textTertiary,
                )
            }
        }
    }
}

@Composable
private fun EpisodeCard(
    episode: Episode,
    onClick: () -> Unit,
) {
    val colors = LunarTheme.colors

    Column(
        modifier = Modifier
            .width(160.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    ) {
        // 缩略图
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp)
                .clip(RoundedCornerShape(LunarRadius.md))
                .background(episode.thumbColor),
        ) {
            // 底部渐变
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.54f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.62f),
                        )
                    ),
            )

            // 未观看：加暗遮罩
            if (episode.progress == 0) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.34f)),
                )
            }

            // 已看完：右上角金勾
            if (episode.progress >= 100) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(colors.accent),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = LunarIcons.Check,
                        contentDescription = "已看完",
                        tint = Color(0xFF0A0E14),
                        modifier = Modifier.size(9.dp),
                    )
                }
            }

            // 左下：E01 + 时长
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 9.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "E%02d".format(episode.number),
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.W700,
                    letterSpacing = 0.03.sp,
                    color = Color.White,
                )
                Text(
                    text = episode.duration,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.W700,
                    color = Color.White.copy(alpha = 0.90f),
                )
            }

            // 底部进度条
            if (episode.progress in 1..99) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(Color.White.copy(alpha = 0.16f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(episode.progress / 100f)
                            .height(2.dp)
                            .background(colors.accent),
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = episode.title,
            fontSize = 11.sp,
            fontWeight = FontWeight.W600,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = when {
                episode.progress >= 100 -> "已看完"
                episode.progress > 0 -> "已看 ${episode.progress}%"
                else -> "未观看"
            },
            fontSize = 9.5.sp,
            color = if (episode.progress > 0) colors.accent else colors.textTertiary,
        )
    }
}

/**
 * 技术规格标签（电影专用）。
 */
@Composable
fun TechTags(
    tags: List<String>,
    modifier: Modifier = Modifier,
) {
    val colors = LunarTheme.colors

    androidx.compose.foundation.layout.FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        tags.forEach { tag ->
            Text(
                text = tag,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.W600,
                letterSpacing = 0.02.sp,
                color = colors.textSecondary,
                modifier = Modifier
                    .clip(RoundedCornerShape(LunarRadius.xs))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, colors.line, RoundedCornerShape(LunarRadius.xs))
                    .padding(horizontal = 9.dp, vertical = 5.dp),
            )
        }
    }
}
