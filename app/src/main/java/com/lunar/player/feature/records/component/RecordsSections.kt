package com.lunar.player.feature.records.component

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
import androidx.compose.foundation.shape.CircleShape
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
import com.lunar.player.feature.records.model.CalendarUpdate
import com.lunar.player.feature.records.model.FavoriteEntry
import com.lunar.player.feature.records.model.HistoryEntry
import com.lunar.player.ui.icon.LunarIcons
import com.lunar.player.ui.theme.LunarRadius
import com.lunar.player.ui.theme.LunarTheme

/**
 * 观影记录列表。
 *
 * 每行：缩略图 92×52 + 标题/副标题 + 右侧百分比。
 * 未看完的缩略图底部有 2dp 进度条。
 */
@Composable
fun HistoryList(
    entries: List<HistoryEntry>,
    onClick: (HistoryEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LunarTheme.colors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
    ) {
        entries.forEach { entry ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onClick(entry) },
                    )
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // 缩略图
                Box(
                    modifier = Modifier
                        .width(92.dp)
                        .height(52.dp)
                        .clip(RoundedCornerShape(LunarRadius.sm))
                        .background(entry.thumbColor)
                        .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(LunarRadius.sm)),
                ) {
                    if (entry.progress in 1..99) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(2.dp)
                                .background(Color.White.copy(alpha = 0.14f)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(entry.progress / 100f)
                                    .height(2.dp)
                                    .background(colors.accent),
                            )
                        }
                    }
                }

                Spacer(Modifier.width(12.dp))

                // 标题 + 副标题
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.title,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.W650,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = entry.subtitle,
                        fontSize = 10.sp,
                        color = colors.textTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(Modifier.width(10.dp))

                // 右侧：百分比或已看完
                Text(
                    text = if (entry.progress >= 100) "已看完" else "${entry.progress}%",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.W700,
                    color = if (entry.progress >= 100) colors.textTertiary else colors.accent,
                )
            }
        }
    }
}

/**
 * 追剧日历。
 *
 * 7 列网格，有更新的日期淡底 + 底部小圆点，今天雾蓝实心。
 */
@Composable
fun CalendarView(
    year: Int,
    month: Int,
    airingDays: Set<Int>,
    today: Int,
    leadingBlanks: Int,
    modifier: Modifier = Modifier,
) {
    val colors = LunarTheme.colors
    val weekdays = listOf("一", "二", "三", "四", "五", "六", "日")

    Column(modifier.padding(horizontal = 20.dp)) {
        // 月份标题
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = "$year 年 $month 月",
                fontSize = 15.sp,
                fontWeight = FontWeight.W750,
                color = colors.textPrimary,
            )
            Text(
                text = "${airingDays.size} 部待更新",
                fontSize = 10.5.sp,
                color = colors.textTertiary,
            )
        }

        // 星期表头
        Row(modifier = Modifier.fillMaxWidth()) {
            weekdays.forEach { w ->
                Text(
                    text = w,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.W650,
                    color = colors.textTertiary,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier
                        .weight(1f)
                        .padding(bottom = 8.dp),
                )
            }
        }

        // 日期网格
        val totalCells = leadingBlanks + 31
        val rows = (totalCells + 6) / 7
        for (r in 0 until rows) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 1.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                for (c in 0 until 7) {
                    val cellIndex = r * 7 + c
                    val day = cellIndex - leadingBlanks + 1
                    Box(modifier = Modifier.weight(1f)) {
                        if (day in 1..31) {
                            CalendarDay(
                                day = day,
                                hasUpdate = day in airingDays,
                                isToday = day == today,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDay(
    day: Int,
    hasUpdate: Boolean,
    isToday: Boolean,
) {
    val colors = LunarTheme.colors

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(LunarRadius.sm))
            .background(
                when {
                    isToday -> colors.accent
                    hasUpdate -> Color.White.copy(alpha = 0.05f)
                    else -> Color.Transparent
                }
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = day.toString(),
            fontSize = 12.sp,
            fontWeight = if (isToday) FontWeight.W800 else FontWeight.W600,
            color = when {
                isToday -> Color(0xFF0A0E14)
                hasUpdate -> colors.textPrimary
                else -> colors.textSecondary
            },
        )

        // 有更新：底部小圆点
        if (hasUpdate && !isToday) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 5.dp)
                    .size(3.5.dp)
                    .clip(CircleShape)
                    .background(colors.accent),
            )
        }
    }
}

/**
 * 本周更新列表。
 */
@Composable
fun CalendarUpdateList(
    updates: List<CalendarUpdate>,
    onClick: (CalendarUpdate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LunarTheme.colors

    Column(modifier.padding(horizontal = 20.dp)) {
        updates.forEach { update ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onClick(update) },
                    )
                    .padding(vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // 竖版小海报
                Box(
                    modifier = Modifier
                        .width(44.dp)
                        .height(62.dp)
                        .clip(RoundedCornerShape(LunarRadius.xs))
                        .background(update.thumbColor)
                        .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(LunarRadius.xs)),
                )

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = update.title,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.W650,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = update.episodeLabel,
                        fontSize = 10.sp,
                        color = colors.textTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // 标签（今晚/明天）
                if (update.tag.isNotEmpty()) {
                    Text(
                        text = update.tag,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.W700,
                        color = colors.accent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(LunarRadius.xs))
                            .background(colors.accentSoft)
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
        }
    }
}

/**
 * 收藏网格（3 列，2:3 海报）。
 *
 * 每张右上角有星星标记。
 */
@Composable
fun FavoriteGrid(
    favorites: List<FavoriteEntry>,
    onClick: (FavoriteEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LunarTheme.colors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        favorites.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { fav ->
                    FavoriteCell(
                        entry = fav,
                        onClick = { onClick(fav) },
                        modifier = Modifier.weight(1f),
                    )
                }
                // 补空位
                repeat(3 - row.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun FavoriteCell(
    entry: FavoriteEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LunarTheme.colors

    Box(
        modifier = modifier
            .height(160.dp)
            .clip(RoundedCornerShape(LunarRadius.md))
            .background(entry.posterColor)
            .border(1.dp, Color.White.copy(alpha = 0.07f), RoundedCornerShape(LunarRadius.md))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    ) {
        // 右上角星星
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .size(18.dp)
                .clip(CircleShape)
                .background(Color(0xB30A0E14)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = LunarIcons.StarFilled,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(10.dp),
            )
        }
    }
}
