package com.lunar.player.feature.records

import androidx.compose.ui.graphics.Color
import com.lunar.player.feature.records.model.CalendarUpdate
import com.lunar.player.feature.records.model.FavoriteEntry
import com.lunar.player.feature.records.model.HistoryEntry

/**
 * 记录页假数据（对齐 HTML 原型）。
 */
object RecordsMockData {

    private val cDune = Color(0xFF3B2A1E)
    private val cOppen = Color(0xFF1E1A14)
    private val cTlou = Color(0xFF2A3226)
    private val cSev = Color(0xFF1A2228)
    private val cBat = Color(0xFF14181E)
    private val cSpi = Color(0xFF2E1A2A)
    private val cBlade = Color(0xFF2A1E1A)

    val history = listOf(
        HistoryEntry("dune", "沙丘 2", "今天 21:40 · 客厅 NAS", 62, cDune),
        HistoryEntry("severance", "人生切割术", "今天 20:12 · S02E07", 64, cSev),
        HistoryEntry("tlou", "最后生还者", "昨天 22:05 · S02E04", 100, cTlou),
        HistoryEntry("batman", "蝙蝠侠", "昨天 19:30 · 客厅 NAS", 71, cBat),
        HistoryEntry("spiderverse", "蜘蛛侠：纵横宇宙", "12月3日 · 云上小机", 78, cSpi),
        HistoryEntry("blade", "银翼杀手 2049", "12月2日 · 客厅 NAS", 55, cBlade),
    )

    val calendarUpdates = listOf(
        CalendarUpdate("tlou", "最后生还者", "S02E05 · 今晚 21:00", cTlou, "今晚"),
        CalendarUpdate("severance", "人生切割术", "S02E08 · 明天 20:00", cSev, "明天"),
        CalendarUpdate("dark", "暗黑", "S03E06 · 12月8日", cBat, ""),
        CalendarUpdate("breakingbad", "绝命毒师", "S05E14 · 12月11日", cOppen, ""),
    )

    /** 12 月有更新的日期（1 号周二，所以前面空 1 格） */
    val airingDays = setOf(2, 4, 5, 8, 11, 12, 15, 18, 19, 22, 25, 26, 29)
    const val TODAY = 5
    const val LEADING_BLANKS = 1

    val favorites = listOf(
        FavoriteEntry("dune", "沙丘 2", cDune),
        FavoriteEntry("oppenheimer", "奥本海默", cOppen),
        FavoriteEntry("interstellar", "星际穿越", cBlade),
        FavoriteEntry("batman", "蝙蝠侠", cBat),
        FavoriteEntry("blade", "银翼杀手 2049", cBlade),
        FavoriteEntry("tlou", "最后生还者", cTlou),
        FavoriteEntry("severance", "人生切割术", cSev),
        FavoriteEntry("spiderverse", "蜘蛛侠：纵横宇宙", cSpi),
        FavoriteEntry("breakingbad", "绝命毒师", cOppen),
    )
}
