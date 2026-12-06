package com.lunar.player.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lunar.player.feature.home.component.ContinueWatchingRow
import com.lunar.player.feature.home.component.HeroCarousel
import com.lunar.player.feature.home.component.LibraryRailSection
import com.lunar.player.feature.home.component.MyMediaGrid
import com.lunar.player.feature.home.component.SectionHeader
import com.lunar.player.feature.home.model.ContinueItem
import com.lunar.player.feature.home.model.HeroItem
import com.lunar.player.feature.home.model.LibraryItem
import com.lunar.player.feature.home.model.LibraryRail
import com.lunar.player.feature.home.model.PosterItem
import com.lunar.player.ui.theme.LunarTheme

/**
 * 首页内容（v7 设计）。
 *
 * 结构：
 * 1. 轮播（16:9 满宽，标题压图）
 * 2. 继续观看（横图 186×105）
 * 3. 我的媒体（2 列横版）
 * 4. 各媒体库海报栏（竖版 94×141 + 角标）
 *
 * 底部留白给悬浮导航栏（70dp 高 + 16dp 边距 + 30dp 呼吸）
 */
@Composable
fun HomeContent(
    heroes: List<HeroItem> = HomeMockData.heroes,
    continueItems: List<ContinueItem> = HomeMockData.continueWatching,
    libraries: List<LibraryItem> = HomeMockData.libraries,
    rails: List<LibraryRail> = HomeMockData.rails,
    onHeroClick: (HeroItem) -> Unit = {},
    onContinueClick: (ContinueItem) -> Unit = {},
    onLibraryClick: (LibraryItem) -> Unit = {},
    onPosterClick: (PosterItem) -> Unit = {},
    onSeeAllClick: (LibraryRail) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = LunarTheme.colors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 116.dp),   // 给悬浮底栏留空间
    ) {
        // 1. 轮播
        HeroCarousel(
            items = heroes,
            onHeroClick = onHeroClick,
        )

        // 2. 继续观看
        Spacer(Modifier.height(26.dp))
        SectionHeader(title = "继续观看", action = "全部")
        ContinueWatchingRow(
            items = continueItems,
            onItemClick = onContinueClick,
        )

        // 3. 我的媒体
        Spacer(Modifier.height(26.dp))
        SectionHeader(title = "我的媒体", action = "1,500 个项目")
        MyMediaGrid(
            items = libraries,
            onItemClick = onLibraryClick,
        )

        // 4. 各媒体库海报栏
        rails.forEach { rail ->
            Spacer(Modifier.height(26.dp))
            LibraryRailSection(
                rail = rail,
                onPosterClick = onPosterClick,
                onSeeAllClick = onSeeAllClick,
            )
        }
    }
}

@Preview(name = "首页 · 深色", showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun HomeContentPreview() {
    LunarTheme(darkTheme = true) {
        HomeContent()
    }
}
