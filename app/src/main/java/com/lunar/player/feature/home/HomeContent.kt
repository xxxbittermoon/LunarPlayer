package com.lunar.player.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lunar.player.ui.theme.AccentPalette
import com.lunar.player.ui.theme.LunarTheme

/**
 * 首页。M0/M1 阶段用本地假数据验证视觉与组件，
 * M2 会接入 HomeViewModel + 真实 Emby 数据。
 */
@Composable
fun HomeContent(
    onAccentChange: (AccentPalette) -> Unit,
    onToggleDark: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        item { HeroSection() }
        item { ContinueWatchingSection() }
        item { MyMediaSection() }
        item { LibraryRailSection(title = "电影", count = "842 部") }
        item { LibraryRailSection(title = "剧集", count = "186 部") }
        item { ThemeSwitcherCard(onAccentChange, onToggleDark) }
    }
}

/* ---------------- 轮播 ---------------- */

private data class HeroItem(
    val title: String,
    val tag: String,
    val score: String,
    val year: String,
    val duration: String,
    val overview: String,
    val progress: Int,
    val colors: List<Color>,
)

private val demoHero = HeroItem(
    title = "沙丘 2",
    tag = "4K HDR",
    score = "8.5",
    year = "2024",
    duration = "2h 46m",
    overview = "保罗·厄崔迪与弗雷曼人并肩，向摧毁他家族的阴谋者复仇。命运将他推向一场无法回头的战争。",
    progress = 62,
    colors = listOf(Color(0xFF3B2416), Color(0xFF8C5A2B), Color(0xFF07080B)),
)

@Composable
private fun HeroSection(modifier: Modifier = Modifier) {
    val colors = LunarTheme.colors
    val hero = demoHero

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(LunarTheme.dimens.HeroHeight)
            .background(Brush.verticalGradient(hero.colors)),
    ) {
        // 底部渐变压暗，让文字可读
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to colors.bg.copy(alpha = 0.9f),
                        0.18f to Color.Transparent,
                        0.55f to Color.Transparent,
                        0.86f to colors.bg.copy(alpha = 0.92f),
                        1f to colors.bg,
                    )
                )
        )

        // 顶部胶囊 + 收藏
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CapsuleChip(text = "全部媒体库")
            CircleIconButton(icon = { Icon(Icons.Default.FavoriteBorder, "收藏", tint = colors.textPrimary) })
        }

        // 底部信息
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 20.dp)
                .padding(bottom = 44.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MetaTag(hero.tag)
                Spacer(Modifier.width(8.dp))
                Text(hero.score, style = MaterialTheme.typography.labelSmall, color = colors.accent)
                Text(" ★", style = MaterialTheme.typography.labelSmall, color = colors.accent)
                Spacer(Modifier.width(8.dp))
                Text(hero.year, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                Spacer(Modifier.width(8.dp))
                Text(hero.duration, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = hero.title,
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary,
                maxLines = 1,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = hero.overview,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                PrimaryButton(
                    text = if (hero.progress > 0) "继续播放 ${hero.progress}%" else "立即播放",
                    onClick = {},
                )
                Spacer(Modifier.width(10.dp))
                GhostButton(text = "详情", onClick = {})
            }
        }

        // 指示条
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 20.dp, bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            repeat(4) { i ->
                Box(
                    Modifier
                        .height(3.dp)
                        .width(if (i == 0) 18.dp else 6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (i == 0) colors.accent else colors.lineStrong)
                )
            }
        }
    }
}

/* ---------------- 继续观看 ---------------- */

private data class ResumeItem(val title: String, val subtitle: String, val progress: Int)

private val demoResume = listOf(
    ResumeItem("沙丘 2", "剩 1h 04m", 62),
    ResumeItem("人生切割术", "S02E07 · 剩 21m", 64),
    ResumeItem("蝙蝠侠", "剩 46m", 71),
    ResumeItem("蜘蛛侠：纵横宇宙", "剩 32m", 78),
)

@Composable
private fun ContinueWatchingSection(modifier: Modifier = Modifier) {
    val colors = LunarTheme.colors

    Column(modifier) {
        SectionHeader(title = "继续观看", action = "全部")
        LazyRow(
            contentPadding = PaddingValues(horizontal = LunarTheme.dimens.ScreenPadding),
            horizontalArrangement = Arrangement.spacedBy(LunarTheme.dimens.CardGap),
        ) {
            items(demoResume) { item ->
                Column(Modifier.width(LunarTheme.dimens.ContinueCardWidth)) {
                    Box(
                        Modifier
                            .width(LunarTheme.dimens.ContinueCardWidth)
                            .height(LunarTheme.dimens.ContinueCardHeight)
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.cardHigh)
                    ) {
                        // 进度条贴底
                        Box(
                            Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth(item.progress.coerceIn(0,100) / 100f)
                                .height(3.dp)
                                .background(colors.accent)
                        )
                        Icon(
                            Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = colors.textPrimary.copy(alpha = 0.9f),
                            modifier = Modifier.align(Alignment.Center).size(28.dp),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        item.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textTertiary,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/* ---------------- 我的媒体 ---------------- */

private data class LibraryItem(val name: String, val count: String)

private val demoLibraries = listOf(
    LibraryItem("电影", "842 部"),
    LibraryItem("剧集", "186 部"),
    LibraryItem("动画", "312 部"),
    LibraryItem("纪录片", "130 部"),
)

@Composable
private fun MyMediaSection(modifier: Modifier = Modifier) {
    val colors = LunarTheme.colors

    Column(modifier) {
        SectionHeader(title = "我的媒体", action = null)
        // 2 列网格：用 Row 手写，避免 LazyVerticalGrid 嵌套滚动问题
        demoLibraries.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = LunarTheme.dimens.ScreenPadding),
                horizontalArrangement = Arrangement.spacedBy(LunarTheme.dimens.RowGap),
            ) {
                rowItems.forEach { lib ->
                    Box(
                        Modifier
                            .weight(1f)
                            .height(86.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.card),
                    ) {
                        // 左侧渐变压暗，右侧露出 backdrop（M2 接图）
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            colors.bg.copy(alpha = 0.94f),
                                            colors.bg.copy(alpha = 0.35f),
                                        )
                                    )
                                )
                        )
                        Column(
                            Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp)
                        ) {
                            Text(lib.name, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                            Text(lib.count, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                        }
                        // 右上角小圆点
                        Box(
                            Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .size(7.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(colors.accent)
                        )
                    }
                }
                if (rowItems.size == 1) Spacer(Modifier.weight(1f))
            }
            Spacer(Modifier.height(LunarTheme.dimens.RowGap))
        }
    }
}

/* ---------------- 各库海报栏 ---------------- */

@Composable
private fun LibraryRailSection(title: String, count: String, modifier: Modifier = Modifier) {
    val colors = LunarTheme.colors

    Column(modifier) {
        SectionHeader(title = title, action = "全部", badge = count)
        LazyRow(
            contentPadding = PaddingValues(horizontal = LunarTheme.dimens.ScreenPadding),
            horizontalArrangement = Arrangement.spacedBy(LunarTheme.dimens.CardGap),
        ) {
            items((1..8).toList()) { index ->
                Column(Modifier.width(LunarTheme.dimens.PosterWidth)) {
                    Box(
                        Modifier
                            .width(LunarTheme.dimens.PosterWidth)
                            .height(LunarTheme.dimens.PosterHeight)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.cardHigh)
                    )
                    Spacer(Modifier.height(7.dp))
                    Text(
                        "占位海报 $index",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/* ---------------- 主题切换（M0 验收用） ---------------- */

@Composable
private fun ThemeSwitcherCard(
    onAccentChange: (AccentPalette) -> Unit,
    onToggleDark: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LunarTheme.colors

    Column(
        modifier
            .fillMaxWidth()
            .padding(horizontal = LunarTheme.dimens.ScreenPadding, vertical = 20.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(colors.card)
            .padding(16.dp),
    ) {
        Text("M0 验收 · 强调色", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AccentPalette.entries.forEach { palette ->
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(palette.accent)
                        .clickable { onAccentChange(palette) },
                    contentAlignment = Alignment.Center,
                ) {
                    if (colors.accent == palette.accent) {
                        Box(
                            Modifier
                                .size(12.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(colors.onAccent)
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Surface(
            onClick = onToggleDark,
            shape = RoundedCornerShape(12.dp),
            color = colors.cardHigh,
        ) {
            Text(
                if (colors.isDark) "切换到浅色" else "切换到深色",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            )
        }
    }
}

/* ---------------- 基础组件 ---------------- */

@Composable
private fun CapsuleChip(text: String, modifier: Modifier = Modifier) {
    val colors = LunarTheme.colors
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(colors.bgElevated.copy(alpha = 0.9f))
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("☰", style = MaterialTheme.typography.bodySmall, color = colors.accent)
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
        Spacer(Modifier.width(6.dp))
        Text("⌄", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
    }
}

@Composable
private fun CircleIconButton(icon: @Composable () -> Unit, modifier: Modifier = Modifier) {
    val colors = LunarTheme.colors
    Box(
        modifier = modifier
            .size(LunarTheme.dimens.IconButtonSize)
            .clip(RoundedCornerShape(999.dp))
            .background(colors.bgElevated.copy(alpha = 0.9f)),
        contentAlignment = Alignment.Center,
    ) { icon() }
}

@Composable
private fun MetaTag(text: String, modifier: Modifier = Modifier) {
    val colors = LunarTheme.colors
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(colors.lineStrong)
            .padding(horizontal = 7.dp, vertical = 3.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
    }
}

@Composable
private fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = LunarTheme.colors
    Surface(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(999.dp),
        color = colors.accent,
    ) {
        Row(
            Modifier.padding(horizontal = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Default.PlayArrow, null, tint = colors.onAccent, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(6.dp))
            Text(text, style = MaterialTheme.typography.titleMedium, color = colors.onAccent)
        }
    }
}

@Composable
private fun GhostButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = LunarTheme.colors
    Surface(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(999.dp),
        color = colors.lineStrong,
    ) {
        Box(Modifier.padding(horizontal = 18.dp), contentAlignment = Alignment.Center) {
            Text(text, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    action: String?,
    modifier: Modifier = Modifier,
    badge: String? = null,
) {
    val colors = LunarTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = LunarTheme.dimens.ScreenPadding,
                end = LunarTheme.dimens.ScreenPadding,
                top = 22.dp,
                bottom = 12.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (badge != null) {
            Box(
                Modifier
                    .width(3.dp)
                    .height(15.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(colors.accent)
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(title, style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
        if (badge != null) {
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(colors.card)
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(badge, style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
            }
        }
        Spacer(Modifier.weight(1f))
        if (action != null) {
            Text(action, style = MaterialTheme.typography.bodySmall, color = colors.textTertiary)
        }
    }
}
