package com.lunar.player.feature.detail

import androidx.compose.ui.graphics.Color
import com.lunar.player.feature.detail.model.CastMember
import com.lunar.player.feature.detail.model.DetailItem
import com.lunar.player.feature.detail.model.Episode
import com.lunar.player.feature.detail.model.Season
import com.lunar.player.feature.detail.model.SpecItem

/**
 * 详情页假数据（对齐 HTML 原型）。
 */
object DetailMockData {

    private val cDune = Color(0xFF3B2A1E)
    private val cOppen = Color(0xFF1E1A14)
    private val cTlou = Color(0xFF2A3226)
    private val cSev = Color(0xFF1A2228)
    private val cBat = Color(0xFF14181E)
    private val cSpi = Color(0xFF2E1A2A)
    private val cBlade = Color(0xFF2A1E1A)

    private val castDune = listOf(
        CastMember("提莫西·查拉梅", "保罗·厄崔迪", cDune),
        CastMember("赞达亚", "契妮", cOppen),
        CastMember("丽贝卡·弗格森", "杰西卡夫人", cBat),
        CastMember("奥斯汀·巴特勒", "菲德-罗萨", cBlade),
        CastMember("哈维尔·巴登", "斯第尔格", cSev),
    )

    val dune = DetailItem(
        key = "dune",
        title = "沙丘 2",
        subtitle = "DUNE: PART TWO",
        overview = "保罗·厄崔迪与弗雷曼人并肩，向摧毁他家族的阴谋者复仇。" +
            "当他在爱与命运之间做出抉择，一场无法回头的战争即将席卷整个宇宙。" +
            "他必须阻止一场只有他能预见的可怕未来。",
        year = "2024",
        duration = "2h 46m",
        genres = "科幻 / 冒险 / 剧情",
        score = "8.5",
        progress = 0.62f,
        backdropColor = cDune,
        specs = listOf(
            SpecItem("画质", "4K HDR"),
            SpecItem("音频", "Dolby Atmos"),
            SpecItem("字幕", "简体中文"),
        ),
        techTags = listOf("4K", "Dolby Vision", "Dolby Atmos", "HEVC", "68.2 Mbps", "MKV", "64.8 GB", "内封字幕 3 条"),
        seasons = emptyList(),
        cast = castDune,
        isSeries = false,
    )

    val tlou = DetailItem(
        key = "tlou",
        title = "最后生还者",
        subtitle = "THE LAST OF US",
        overview = "末世二十年，乔尔与艾莉穿过废墟般的美国。" +
            "一个为了生存变得冷酷的男人，一个可能拯救世界的女孩，彼此成为对方活下去的理由。",
        year = "2023",
        duration = "2 季 15 集",
        genres = "剧情 / 冒险",
        score = "8.7",
        progress = 0.34f,
        backdropColor = cTlou,
        specs = listOf(
            SpecItem("画质", "1080P"),
            SpecItem("音频", "AAC 5.1"),
            SpecItem("字幕", "双语"),
        ),
        techTags = emptyList(),
        seasons = listOf(
            Season("第 2 季", listOf(
                Episode(1, "新的开始", "58m", 100, cTlou),
                Episode(2, "漫长的一夜", "54m", 100, cSev),
                Episode(3, "回声", "61m", 100, cBat),
                Episode(4, "破碎的城", "57m", 34, cSpi),
                Episode(5, "归途", "62m", 0, cBlade),
                Episode(6, "深冬", "55m", 0, cOppen),
            )),
            Season("第 1 季", listOf(
                Episode(1, "当你迷失在黑暗中", "81m", 100, cTlou),
                Episode(2, "虫草", "53m", 100, cSev),
                Episode(3, "漫长时光", "76m", 100, cBat),
            )),
        ),
        cast = castDune,
        isSeries = true,
    )

    /** 按 key 取详情 */
    fun byKey(key: String): DetailItem = when (key) {
        "tlou" -> tlou
        else -> dune
    }
}
