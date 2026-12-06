package com.lunar.player.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lunar.player.feature.detail.DetailContent
import com.lunar.player.feature.detail.DetailMockData
import com.lunar.player.feature.home.HomeContent
import com.lunar.player.feature.records.RecordsContent
import com.lunar.player.ui.component.FloatingDock
import com.lunar.player.ui.component.NavTab
import com.lunar.player.ui.theme.LunarTheme

/**
 * 主屏：首页 + 悬浮底栏。
 *
 * 布局：
 * - 内容层（可滚动）
 * - 悬浮底栏（fixed，覆盖在内容上）
 *
 * 底栏用 Box + Alignment.BottomCenter 实现「悬浮」，
 * 不占用内容空间，内容自己加 padding(bottom=116.dp)。
 */
@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
) {
    var currentTab by remember { mutableStateOf(NavTab.HOME) }
    // null 表示不显示详情页；非 null 表示正在看某部影片
    var detailKey by remember { mutableStateOf<String?>(null) }

    LunarTheme(darkTheme = true) {
        val colors = LunarTheme.colors

        Box(
            modifier = modifier
                .fillMaxSize()
                .background(colors.bg),
        ) {
            // ---------- 内容层 ----------
            val dk = detailKey
            if (dk != null) {
                // 详情页（全屏，无底栏）
                DetailContent(
                    item = DetailMockData.byKey(dk),
                    onBack = { detailKey = null },
                    onPlay = { },
                )
            } else {
                when (currentTab) {
                    NavTab.HOME -> HomeContent(
                        onHeroClick = { detailKey = it.key },
                        onContinueClick = { detailKey = it.key },
                        onPosterClick = { detailKey = it.key },
                    )
                    NavTab.SERVERS -> PlaceholderScreen("服务器")
                    NavTab.RECORDS -> RecordsContent()
                    NavTab.SETTINGS -> PlaceholderScreen("设置")
                }

                // ---------- 悬浮底栏（详情页不显示） ----------
                FloatingDock(
                    current = currentTab,
                    onTabSelected = { currentTab = it },
                    onSearchClick = { },
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }
    }
}

/** 占位页面（M3/M5 会替换为真实页面） */
@Composable
private fun PlaceholderScreen(title: String) {
    val colors = LunarTheme.colors
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 116.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.W600,
            color = colors.textTertiary,
        )
    }
}

@Preview(name = "主屏 · 深色", showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun MainScreenPreview() {
    MainScreen()
}
