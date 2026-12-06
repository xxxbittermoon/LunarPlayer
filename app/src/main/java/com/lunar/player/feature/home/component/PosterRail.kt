package com.lunar.player.feature.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lunar.player.feature.home.model.LibraryRail
import com.lunar.player.feature.home.model.PosterBadge
import com.lunar.player.feature.home.model.PosterItem
import com.lunar.player.ui.icon.LunarIcons
import com.lunar.player.ui.theme.LunarRadius
import com.lunar.player.ui.theme.LunarTheme

/**
 * 媒体库海报栏（v7）。
 *
 * 海报 94×141（2:3），圆角 14。
 * 右上角有角标：
 * - 电影：评分（冷灰底）
 * - 剧集：未看集数（雾蓝底）
 *
 * 末尾有「查看全部」卡。
 */
@Composable
fun LibraryRailSection(
    rail: LibraryRail,
    onPosterClick: (PosterItem) -> Unit,
    onSeeAllClick: (LibraryRail) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LunarTheme.colors

    Column(modifier) {
        // 栏目标题
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = rail.name,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.W700,
                letterSpacing = (-0.01).sp,
                color = colors.textPrimary,
            )
            Text(
                text = "${rail.countLabel} · 全部",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.W600,
                color = colors.textTertiary,
            )
        }

        // 海报横滑
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(rail.posters, key = { it.key }) { poster ->
                PosterCard(
                    item = poster,
                    onClick = { onPosterClick(poster) },
                )
            }
            // 查看全部
            item {
                SeeAllCard(onClick = { onSeeAllClick(rail) })
            }
        }
    }
}

@Composable
private fun PosterCard(
    item: PosterItem,
    onClick: () -> Unit,
) {
    val colors = LunarTheme.colors

    Box(
        modifier = Modifier
            .width(94.dp)
            .height(141.dp)
            .clip(RoundedCornerShape(LunarRadius.md))
            .background(item.placeholderColor)
            // 暗色海报在纯黑背景上需要边界（v7 的做法）
            .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(LunarRadius.md))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    ) {
        // 角标
        when (val badge = item.badge) {
            is PosterBadge.Score -> PosterBadgeView(
                text = badge.value,
                background = Color(0xD9141820),   // 深灰 82%
                contentColor = Color(0xFFC8CDD6),
                borderColor = Color(0x38C8CDD6),
                modifier = Modifier.align(Alignment.TopEnd).padding(6.dp),
            )
            is PosterBadge.Unwatched -> PosterBadgeView(
                text = badge.count.toString(),
                background = Color(0xE68FA3BF),   // 雾蓝 90%
                contentColor = Color(0xFF0A0E14),
                borderColor = Color(0x808FA3BF),
                modifier = Modifier.align(Alignment.TopEnd).padding(6.dp),
            )
            is PosterBadge.New -> PosterBadgeView(
                text = "NEW",
                background = colors.accent,
                contentColor = Color(0xFF0A0E14),
                borderColor = Color.Transparent,
                modifier = Modifier.align(Alignment.TopStart).padding(6.dp),
            )
            PosterBadge.None -> Unit
        }
    }
}

@Composable
private fun PosterBadgeView(
    text: String,
    background: Color,
    contentColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(18.dp)
            .clip(RoundedCornerShape(LunarRadius.xs))
            .background(background)
            .border(1.dp, borderColor, RoundedCornerShape(LunarRadius.xs))
            .padding(horizontal = 5.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.W800,
            letterSpacing = (-0.01).sp,
            color = contentColor,
        )
    }
}

@Composable
private fun SeeAllCard(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(94.dp)
            .height(141.dp)
            .clip(RoundedCornerShape(LunarRadius.md))
            .background(Color.White.copy(alpha = 0.04f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(LunarRadius.md))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = LunarIcons.ChevronRight,
            contentDescription = "查看全部",
            tint = LunarTheme.colors.textTertiary,
            modifier = Modifier.size(20.dp),
        )
    }
}

/** 栏目标题（继续观看 / 我的媒体 用） */
@Composable
fun SectionHeader(
    title: String,
    action: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = LunarTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(
            text = title,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.W700,
            letterSpacing = (-0.01).sp,
            color = colors.textPrimary,
        )
        if (action != null) {
            Text(
                text = action,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.W600,
                color = colors.textTertiary,
                modifier = if (onActionClick != null) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onActionClick,
                    )
                } else Modifier,
            )
        }
    }
}
