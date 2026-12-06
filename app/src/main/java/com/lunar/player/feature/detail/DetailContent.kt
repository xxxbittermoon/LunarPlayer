package com.lunar.player.feature.detail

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lunar.player.feature.detail.component.DetailActions
import com.lunar.player.feature.detail.component.DetailHero
import com.lunar.player.feature.detail.component.DetailMetaRow
import com.lunar.player.feature.detail.component.DetailSpecs
import com.lunar.player.feature.detail.component.EpisodeSection
import com.lunar.player.feature.detail.component.TechTags
import com.lunar.player.feature.detail.model.CastMember
import com.lunar.player.feature.detail.model.DetailItem
import com.lunar.player.feature.detail.model.Episode
import com.lunar.player.ui.theme.LunarTheme

/**
 * 详情页（v7 设计）。
 *
 * 结构：
 * 1. backdrop 16:9 + 标题压图
 * 2. 操作区（播放带进度 + 收藏 + 已看）
 * 3. 规格选择（画质/音频/字幕）
 * 4. 元信息行
 * 5. 简介（可展开）
 * 6. 电影 → 技术规格标签；剧集 → 季选择 + 横排集卡片
 * 7. 演职人员
 */
@Composable
fun DetailContent(
    item: DetailItem,
    onBack: () -> Unit,
    onPlay: () -> Unit,
    onEpisodeClick: (Int, Episode) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val colors = LunarTheme.colors

    var isFavorite by remember { mutableStateOf(false) }
    var isWatched by remember { mutableStateOf(false) }
    var leadExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 40.dp),
    ) {
        // 1. 头部
        DetailHero(item = item, onBack = onBack)

        // 2. 操作区
        DetailActions(
            item = item,
            isFavorite = isFavorite,
            isWatched = isWatched,
            onPlay = onPlay,
            onToggleFavorite = { isFavorite = !isFavorite },
            onToggleWatched = { isWatched = !isWatched },
        )

        // 3. 规格选择
        DetailSpecs(specs = item.specs)

        // 4. 元信息
        DetailMetaRow(item = item)

        // 5. 简介
        Spacer(Modifier.height(14.dp))
        Text(
            text = item.overview,
            fontSize = 12.5.sp,
            lineHeight = 20.75.sp,
            color = colors.textSecondary,
            maxLines = if (leadExpanded) Int.MAX_VALUE else 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { leadExpanded = !leadExpanded },
                ),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = if (leadExpanded) "收起" else "展开",
            fontSize = 11.sp,
            fontWeight = FontWeight.W600,
            color = colors.accent,
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { leadExpanded = !leadExpanded },
                ),
        )

        // 6. 电影 → 技术规格；剧集 → 剧集列表
        if (item.isSeries) {
            Spacer(Modifier.height(26.dp))
            EpisodeSection(
                seasons = item.seasons,
                onEpisodeClick = onEpisodeClick,
            )
        } else if (item.techTags.isNotEmpty()) {
            Spacer(Modifier.height(26.dp))
            SectionTitle("技术规格")
            TechTags(tags = item.techTags)
        }

        // 7. 演职人员
        Spacer(Modifier.height(26.dp))
        SectionTitle("演职人员", action = "全部")
        Spacer(Modifier.height(12.dp))
        CastRow(cast = item.cast)
    }
}

@Composable
private fun SectionTitle(
    title: String,
    action: String? = null,
) {
    val colors = LunarTheme.colors
    Row(
        modifier = Modifier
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
            )
        }
    }
}

@Composable
private fun CastRow(cast: List<CastMember>) {
    val colors = LunarTheme.colors

    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        items(cast) { member ->
            Column(
                modifier = Modifier.width(66.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .clip(CircleShape)
                        .background(member.avatarColor),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = member.name,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.W650,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = member.role,
                    fontSize = 9.5.sp,
                    color = colors.textTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

// ---------- 预览 ----------

@Preview(name = "详情 · 电影", showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun DetailMoviePreview() {
    LunarTheme(darkTheme = true) {
        DetailContent(
            item = DetailMockData.dune,
            onBack = {},
            onPlay = {},
        )
    }
}

@Preview(name = "详情 · 剧集", showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun DetailSeriesPreview() {
    LunarTheme(darkTheme = true) {
        DetailContent(
            item = DetailMockData.tlou,
            onBack = {},
            onPlay = {},
        )
    }
}
