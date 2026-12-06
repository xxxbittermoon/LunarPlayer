package com.lunar.player.feature.records

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lunar.player.feature.records.component.CalendarUpdateList
import com.lunar.player.feature.records.component.CalendarView
import com.lunar.player.feature.records.component.FavoriteGrid
import com.lunar.player.feature.records.component.HistoryList
import com.lunar.player.ui.icon.LunarIcons
import com.lunar.player.ui.theme.LunarRadius
import com.lunar.player.ui.theme.LunarTheme

/**
 * 记录页（v7 设计）。
 *
 * 三个子页：
 * 1. 观影记录
 * 2. 追剧日历
 * 3. 收藏
 *
 * 顶部：大标题 + 分段控件（滑块跟随）
 */
@Composable
fun RecordsContent(
    modifier: Modifier = Modifier,
) {
    val colors = LunarTheme.colors
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf("观影记录", "追剧日历", "收藏")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 116.dp),
    ) {
        // ---------- 页头 ----------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 20.dp, bottom = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "记录",
                fontSize = 26.sp,
                fontWeight = FontWeight.W800,
                letterSpacing = (-0.03).sp,
                color = colors.textPrimary,
            )
            // 筛选按钮
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.White.copy(alpha = 0.06f))
                    .border(1.dp, colors.lineStrong, RoundedCornerShape(999.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = LunarIcons.Danmaku,
                    contentDescription = "筛选",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(17.dp),
                )
            }
        }

        // ---------- 分段控件 ----------
        SegmentedControl(
            items = tabs,
            selected = tab,
            onSelect = { tab = it },
            modifier = Modifier.padding(horizontal = 20.dp),
        )

        Spacer(Modifier.height(20.dp))

        // ---------- 子页内容 ----------
        when (tab) {
            0 -> {
                SectionLabel("最近观看")
                HistoryList(
                    entries = RecordsMockData.history,
                    onClick = { },
                )
            }
            1 -> {
                CalendarView(
                    year = 2026,
                    month = 12,
                    airingDays = RecordsMockData.airingDays,
                    today = RecordsMockData.TODAY,
                    leadingBlanks = RecordsMockData.LEADING_BLANKS,
                )
                Spacer(Modifier.height(20.dp))
                SectionLabel("本周更新")
                CalendarUpdateList(
                    updates = RecordsMockData.calendarUpdates,
                    onClick = { },
                )
            }
            else -> {
                SectionLabel("共 ${RecordsMockData.favorites.size} 个收藏")
                FavoriteGrid(
                    favorites = RecordsMockData.favorites,
                    onClick = { },
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.W700,
        letterSpacing = 0.06.sp,
        color = LunarTheme.colors.textTertiary,
        modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 10.dp),
    )
}

/**
 * 分段控件：3 等分，滑块跟随选中项。
 *
 * 滑块用 animateDpAsState 做 300ms 位移，
 * 与 HTML 原型的 cubic-bezier(.22,.61,.36,1) 对应。
 */
@Composable
private fun SegmentedControl(
    items: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LunarTheme.colors
    val screenWidth = LocalConfiguration.current.screenWidthDp
    val density = LocalDensity.current

    // 总宽 - 左右边距 - 内边距
    val totalWidthDp = screenWidth - 40
    val innerWidthDp = totalWidthDp - 8    // 左右各 4dp 内边距
    val itemWidthDp = innerWidthDp / items.size

    val targetOffset = (selected * itemWidthDp + 4).dp
    val animatedOffset by animateDpAsState(
        targetValue = targetOffset,
        animationSpec = tween(durationMillis = 300),
        label = "segPill",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(RoundedCornerShape(LunarRadius.md))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, colors.line, RoundedCornerShape(LunarRadius.md))
            .padding(4.dp),
    ) {
        // 滑块
        Box(
            modifier = Modifier
                .offset(x = animatedOffset - 4.dp)
                .width(itemWidthDp.dp)
                .height(34.dp)
                .clip(RoundedCornerShape(LunarRadius.sm))
                .background(Color.White.copy(alpha = 0.09f))
                .border(1.dp, colors.lineStrong, RoundedCornerShape(LunarRadius.sm)),
        )

        // 文字层
        Row(modifier = Modifier.fillMaxWidth()) {
            items.forEachIndexed { i, label ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onSelect(i) },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.W600,
                        color = if (i == selected) colors.textPrimary else colors.textTertiary,
                    )
                }
            }
        }
    }
}

@Preview(name = "记录页", showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun RecordsPreview() {
    LunarTheme(darkTheme = true) {
        RecordsContent()
    }
}
