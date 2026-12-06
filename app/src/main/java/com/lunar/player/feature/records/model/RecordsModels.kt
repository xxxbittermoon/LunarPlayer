package com.lunar.player.feature.records.model

import androidx.compose.ui.graphics.Color

/**
 * 记录页数据模型（对齐 HTML 原型）。
 */

/** 观影记录条目 */
data class HistoryEntry(
    val key: String,
    val title: String,
    val subtitle: String,      // "今天 21:40 · 客厅 NAS"
    val progress: Int,         // 0..100
    val thumbColor: Color,
)

/** 追剧日历：某天的更新 */
data class CalendarUpdate(
    val key: String,
    val title: String,
    val episodeLabel: String,  // "S02E05 · 今晚 21:00"
    val thumbColor: Color,
    val tag: String,           // "今晚" / "明天" / ""
)

/** 收藏条目 */
data class FavoriteEntry(
    val key: String,
    val title: String,
    val posterColor: Color,
)
