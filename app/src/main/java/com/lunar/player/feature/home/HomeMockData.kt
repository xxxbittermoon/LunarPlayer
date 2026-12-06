package com.lunar.player.feature.home

import androidx.compose.ui.graphics.Color
import com.lunar.player.feature.home.model.ContinueItem
import com.lunar.player.feature.home.model.HeroItem
import com.lunar.player.feature.home.model.LibraryItem
import com.lunar.player.feature.home.model.LibraryRail
import com.lunar.player.feature.home.model.PosterBadge
import com.lunar.player.feature.home.model.PosterItem

/**
 * 首页假数据（M2 接 Emby 前用于验证视觉）。
 *
 * 数据内容与 HTML 原型 design/app.html 一致，
 * 方便对照检查 Compose 实现是否还原。
 */
object HomeMockData {

    // 占位色：模拟海报主色调，图片加载前显示
    private val cDune = Color(0xFF3B2A1E)
    private val cOppen = Color(0xFF1E1A14)
    private val cTlou = Color(0xFF2A3226)
    private val cSev = Color(0xFF1A2228)
    private val cBat = Color(0xFF14181E)
    private val cSpi = Color(0xFF2E1A2A)
    private val cBlade = Color(0xFF2A1E1A)

    val heroes = listOf(
        HeroItem(
            key = "dune",
            title = "沙丘 2",
            subtitle = "DUNE: PART TWO",
            overview = "保罗·厄崔迪与弗雷曼人并肩，向摧毁他家族的阴谋者复仇。" +
                "当他在爱与命运之间做出抉择，一场无法回头的战争即将席卷整个宇宙。",
            year = "2024",
            duration = "2h 46m",
            genres = "科幻 / 冒险",
            score = "8.5",
            imageUrl = "",
            placeholderColor = cDune,
        ),
        HeroItem(
            key = "oppenheimer",
            title = "奥本海默",
            subtitle = "OPPENHEIMER",
            overview = "一个天才如何在改变世界的同时，也被世界改变。" +
                "原子弹之父的荣耀与审判，在听证室的方寸之间展开。",
            year = "2023",
            duration = "3h 0m",
            genres = "传记 / 剧情",
            score = "8.9",
            imageUrl = "",
            placeholderColor = cOppen,
        ),
        HeroItem(
            key = "tlou",
            title = "最后生还者",
            subtitle = "THE LAST OF US",
            overview = "末世二十年，乔尔与艾莉穿过废墟般的美国。" +
                "一个为了生存变得冷酷的男人，一个可能拯救世界的女孩，彼此成为对方活下去的理由。",
            year = "2023",
            duration = "S02E04",
            genres = "剧情 / 冒险",
            score = "8.7",
            imageUrl = "",
            placeholderColor = cTlou,
        ),
        HeroItem(
            key = "severance",
            title = "人生切割术",
            subtitle = "SEVERANCE",
            overview = "把工作记忆和私人记忆彻底分离，你愿意吗？" +
                "卢蒙公司的员工，正在为这个选择付出代价。",
            year = "2022",
            duration = "S02E07",
            genres = "剧情 / 科幻",
            score = "8.7",
            imageUrl = "",
            placeholderColor = cSev,
        ),
    )

    val continueWatching = listOf(
        ContinueItem(
            key = "severance",
            title = "人生切割术",
            subtitle = "Apple TV+ · 2022",
            episodeLabel = "S02E07",
            remaining = "剩 21m",
            progress = 0.64f,
            imageUrl = "",
            placeholderColor = cSev,
        ),
        ContinueItem(
            key = "tlou",
            title = "最后生还者",
            subtitle = "HBO · 2023",
            episodeLabel = "S02E04",
            remaining = "剩 32m",
            progress = 0.45f,
            imageUrl = "",
            placeholderColor = cTlou,
        ),
        ContinueItem(
            key = "batman",
            title = "蝙蝠侠",
            subtitle = "Warner · 2022",
            episodeLabel = "2022",
            remaining = "剩 46m",
            progress = 0.71f,
            imageUrl = "",
            placeholderColor = cBat,
        ),
    )

    val libraries = listOf(
        LibraryItem("movies", "电影", "842 部", "", true, cOppen),
        LibraryItem("anime", "动画", "312 部", "", false, cSpi),
        LibraryItem("tv", "剧集", "186 部", "", false, cTlou),
        LibraryItem("doc", "纪录片", "130 部", "", false, cBat),
    )

    val rails = listOf(
        LibraryRail(
            key = "movies",
            name = "电影",
            countLabel = "842 部",
            posters = listOf(
                PosterItem("dune", "沙丘 2", "", PosterBadge.Score("8.5"), cDune),
                PosterItem("oppenheimer", "奥本海默", "", PosterBadge.Score("8.9"), cOppen),
                PosterItem("interstellar", "星际穿越", "", PosterBadge.Score("9.4"), cBlade),
                PosterItem("batman", "蝙蝠侠", "", PosterBadge.Score("7.8"), cBat),
                PosterItem("spiderverse", "蜘蛛侠：纵横宇宙", "", PosterBadge.Score("8.5"), cSpi),
                PosterItem("blade", "银翼杀手 2049", "", PosterBadge.Score("8.3"), cBlade),
                PosterItem("eeaa", "瞬息全宇宙", "", PosterBadge.Score("8.0"), cSpi),
            ),
        ),
        LibraryRail(
            key = "tv",
            name = "剧集",
            countLabel = "186 部",
            posters = listOf(
                PosterItem("breakingbad", "绝命毒师", "", PosterBadge.Unwatched(12), cOppen),
                PosterItem("dark", "暗黑", "", PosterBadge.Unwatched(3), cSev),
                PosterItem("tlou", "最后生还者", "", PosterBadge.Unwatched(2), cTlou),
                PosterItem("severance", "人生切割术", "", PosterBadge.Unwatched(5), cSev),
                PosterItem("batman", "蝙蝠侠", "", PosterBadge.Unwatched(1), cBat),
            ),
        ),
        LibraryRail(
            key = "anime",
            name = "动画",
            countLabel = "312 部",
            posters = listOf(
                PosterItem("spiderverse", "蜘蛛侠：纵横宇宙", "", PosterBadge.Score("8.5"), cSpi),
                PosterItem("interstellar", "星际穿越", "", PosterBadge.Score("9.4"), cBlade),
                PosterItem("oppenheimer", "奥本海默", "", PosterBadge.Score("8.9"), cOppen),
                PosterItem("dune", "沙丘 2", "", PosterBadge.Score("8.5"), cDune),
            ),
        ),
    )
}
