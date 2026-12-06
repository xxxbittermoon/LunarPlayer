package com.lunar.player.feature.home.model

import androidx.compose.ui.graphics.Color

/**
 * 首页数据模型。
 *
 * M2 阶段先用假数据，M2-01 接 Emby API 后替换为真实数据。
 * 字段设计参考 design/app.html 的 DATA 结构。
 */

/** 轮播项 */
data class HeroItem(
    val key: String,
    val title: String,
    val subtitle: String,        // 英文原名
    val overview: String,
    val year: String,
    val duration: String,
    val genres: String,
    val score: String,
    val imageUrl: String,        // 真实场景是 Emby 图片 URL
    val placeholderColor: Color, // 图片加载前的占位色
)

/** 继续观看 */
data class ContinueItem(
    val key: String,
    val title: String,
    val subtitle: String,        // "Apple TV+ · 2022"
    val episodeLabel: String,    // "S02E07"
    val remaining: String,       // "剩 21m"
    val progress: Float,         // 0..1
    val imageUrl: String,
    val placeholderColor: Color,
)

/** 媒体库（我的媒体） */
data class LibraryItem(
    val key: String,
    val name: String,
    val count: String,
    val imageUrl: String,
    val hasUpdate: Boolean,
    val placeholderColor: Color,
)

/** 海报卡 */
data class PosterItem(
    val key: String,
    val title: String,
    val imageUrl: String,
    /** 角标类型 */
    val badge: PosterBadge,
    val placeholderColor: Color,
)

/** 海报角标 */
sealed interface PosterBadge {
    /** 无角标 */
    data object None : PosterBadge
    /** 电影评分 */
    data class Score(val value: String) : PosterBadge
    /** 剧集未看集数 */
    data class Unwatched(val count: Int) : PosterBadge
    /** NEW 标记 */
    data object New : PosterBadge
}

/** 媒体库栏目（含海报列表） */
data class LibraryRail(
    val key: String,
    val name: String,
    val countLabel: String,
    val posters: List<PosterItem>,
)
