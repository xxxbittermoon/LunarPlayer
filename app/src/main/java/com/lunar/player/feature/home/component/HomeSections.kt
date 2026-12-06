package com.lunar.player.feature.home.component

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.lunar.player.feature.home.model.ContinueItem
import com.lunar.player.feature.home.model.LibraryItem
import com.lunar.player.ui.theme.LunarRadius
import com.lunar.player.ui.theme.LunarTheme

/**
 * 继续观看横滑列表（v7）。
 *
 * 卡片 186×105，圆角 18，底部 2dp 进度条，
 * 图上左下角显示集号 + 剩余时长。
 */
@Composable
fun ContinueWatchingRow(
    items: List<ContinueItem>,
    onItemClick: (ContinueItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(items, key = { it.key }) { item ->
            ContinueCard(item = item, onClick = { onItemClick(item) })
        }
    }
}

@Composable
private fun ContinueCard(
    item: ContinueItem,
    onClick: () -> Unit,
) {
    val colors = LunarTheme.colors

    Column(
        modifier = Modifier
            .width(186.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    ) {
        // 图片区
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(105.dp)
                .clip(RoundedCornerShape(LunarRadius.lg))
                .background(item.placeholderColor),
        ) {
            // 底部渐变（让文字可读）
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.54f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.45f),
                        )
                    ),
            )

            // 左下：集号 + 剩余
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 11.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = item.episodeLabel,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.W600,
                    color = Color.White.copy(alpha = 0.82f),
                )
                Text(
                    text = item.remaining,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.W600,
                    color = Color.White.copy(alpha = 0.82f),
                )
            }

            // 底部进度条
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(Color.White.copy(alpha = 0.14f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(item.progress)
                        .height(2.dp)
                        .background(colors.accent),
                )
            }
        }

        Spacer(Modifier.height(9.dp))

        Text(
            text = item.title,
            fontSize = 12.sp,
            fontWeight = FontWeight.W600,
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = item.subtitle,
            fontSize = 10.sp,
            color = colors.textTertiary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * 我的媒体（2 列横版卡片）。
 *
 * 卡片高 78，圆角 18，backdrop + 左侧渐变，
 * 右上角有更新时显示小圆点。
 */
@Composable
fun MyMediaGrid(
    items: List<LibraryItem>,
    onItemClick: (LibraryItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { item ->
                    LibraryTile(
                        item = item,
                        onClick = { onItemClick(item) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun LibraryTile(
    item: LibraryItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LunarTheme.colors

    Box(
        modifier = modifier
            .height(78.dp)
            .clip(RoundedCornerShape(LunarRadius.lg))
            .background(item.placeholderColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    ) {
        // 左侧渐变（让文字可读）
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to Color.Black.copy(alpha = 0.82f),
                        0.62f to Color.Black.copy(alpha = 0.28f),
                        1f to Color.Black.copy(alpha = 0.50f),
                    )
                ),
        )

        // 左下：名称 + 数量
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 14.dp, bottom = 13.dp),
        ) {
            Text(
                text = item.name,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.W700,
                color = Color.White,
                maxLines = 1,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = item.count,
                fontSize = 9.5.sp,
                color = Color.White.copy(alpha = 0.56f),
            )
        }

        // 右上：更新圆点
        if (item.hasUpdate) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 12.dp, end = 12.dp)
                    .width(5.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(colors.accent),
            )
        }
    }
}
