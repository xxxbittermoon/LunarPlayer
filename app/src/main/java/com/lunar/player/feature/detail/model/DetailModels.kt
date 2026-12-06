package com.lunar.player.feature.detail.model

import androidx.compose.ui.graphics.Color

/**
 * 详情页数据模型。
 *
 * 对齐 HTML 原型 design/app.html 的详情页结构。
 * M3 接 Emby 后由 ItemDto + MediaSources 映射。
 */

/** 详情页顶层数据 */
data class DetailItem(
    val key: String,
    val title: String,
    val subtitle: String,          // 英文原名
    val overview: String,
    val year: String,
    val duration: String,          // "2h 46m" 或 "2 季 15 集"
    val genres: String,
    val score: String,
    /** 播放进度 0..1，0 表示未看 */
    val progress: Float,
    val backdropColor: Color,
    /** 规格（画质/音频/字幕） */
    val specs: List<SpecItem>,
    /** 电影专用：技术规格标签 */
    val techTags: List<String>,
    /** 剧集专用：季列表 */
    val seasons: List<Season>,
    val cast: List<CastMember>,
    val isSeries: Boolean,
)

/** 规格按钮 */
data class SpecItem(
    val label: String,   // 画质 / 音频 / 字幕
    val value: String,   // 4K HDR / Dolby Atmos / 简体中文
)

/** 季 */
data class Season(
    val name: String,    // "第 2 季"
    val episodes: List<Episode>,
)

/** 集 */
data class Episode(
    val number: Int,
    val title: String,
    val duration: String,   // "58m"
    /** 已看进度 0..100 */
    val progress: Int,
    val thumbColor: Color,
)

/** 演职人员 */
data class CastMember(
    val name: String,
    val role: String,
    val avatarColor: Color,
)
