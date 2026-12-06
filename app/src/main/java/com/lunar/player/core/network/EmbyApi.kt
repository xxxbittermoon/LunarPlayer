package com.lunar.player.core.network

import com.lunar.player.feature.player.data.PlaybackInfoResponse
import kotlinx.serialization.Serializable

/**
 * Emby API 接口。
 *
 * 注意：这是接口定义，实际实现由 Retrofit + 动态 baseUrl 生成。
 * 多服务器场景下 baseUrl 会变，所以每个方法都带 serverId。
 *
 * 端点清单见 PRD.md §7.2
 */
interface EmbyApi {

    // ---------- 服务器信息 ----------

    suspend fun getPublicSystemInfo(serverId: String): PublicSystemInfo

    // ---------- 认证 ----------

    suspend fun authenticateByName(
        serverId: String,
        body: AuthRequest,
    ): AuthResponse

    // ---------- 媒体库 ----------

    suspend fun getViews(serverId: String, userId: String): ItemsResponse

    suspend fun getItems(
        serverId: String,
        userId: String,
        parentId: String?,
        includeItemTypes: String?,
        sortBy: String?,
        sortOrder: String?,
        startIndex: Int,
        limit: Int,
    ): ItemsResponse

    suspend fun getItemDetail(serverId: String, userId: String, itemId: String): ItemDto

    suspend fun getEpisodes(
        serverId: String,
        userId: String,
        seriesId: String,
        seasonId: String?,
    ): ItemsResponse

    // ---------- 首页 ----------

    suspend fun getResumeItems(serverId: String, userId: String, limit: Int): ItemsResponse

    suspend fun getNextUp(serverId: String, userId: String, limit: Int): ItemsResponse

    suspend fun getLatest(serverId: String, userId: String, parentId: String?, limit: Int): List<ItemDto>

    suspend fun getItemCounts(serverId: String, userId: String): ItemCounts

    // ---------- 播放 ----------

    /** 获取播放信息（含直连/转码地址、音轨、字幕轨） */
    suspend fun getPlaybackInfo(
        serverId: String,
        itemId: String,
        userId: String,
    ): PlaybackInfoResponse

    /** 片头片尾（Emby 4.8+） */
    suspend fun getMediaSegments(serverId: String, itemId: String): MediaSegmentsResponse

    // ---------- 进度上报 ----------

    suspend fun reportPlaying(serverId: String, body: PlayingBody)

    suspend fun reportProgress(serverId: String, body: ProgressBody)

    suspend fun reportStopped(serverId: String, body: StoppedBody)

    // ---------- 用户数据 ----------

    suspend fun setFavorite(serverId: String, userId: String, itemId: String, favorite: Boolean)

    suspend fun setPlayed(serverId: String, userId: String, itemId: String, played: Boolean)

    // ---------- 动态 baseUrl / token ----------

    fun baseUrlOf(serverId: String): String

    fun tokenOf(serverId: String): String
}

// ---------- 请求 / 响应体 ----------

@Serializable
data class AuthRequest(
    val Username: String,
    val Pw: String,
)

@Serializable
data class AuthResponse(
    val AccessToken: String,
    val User: UserDto,
    val ServerId: String? = null,
)

@Serializable
data class UserDto(
    val Id: String,
    val Name: String,
)

@Serializable
data class PublicSystemInfo(
    val ServerName: String? = null,
    val Version: String? = null,
    val Id: String? = null,
)

@Serializable
data class ItemsResponse(
    val Items: List<ItemDto> = emptyList(),
    val TotalRecordCount: Int = 0,
)

@Serializable
data class ItemDto(
    val Id: String,
    val Name: String,
    val Type: String? = null,
    val Overview: String? = null,
    val ProductionYear: Int? = null,
    val RunTimeTicks: Long? = null,
    val CommunityRating: Float? = null,
    val OfficialRating: String? = null,
    val SeriesId: String? = null,
    val SeasonId: String? = null,
    val IndexNumber: Int? = null,
    val ParentIndexNumber: Int? = null,
    val ImageTags: Map<String, String>? = null,
    val BackdropImageTags: List<String>? = null,
    val UserData: UserItemData? = null,
    val Genres: List<String>? = null,
    val MediaSources: List<com.lunar.player.feature.player.data.MediaSourceDto>? = null,
)

@Serializable
data class UserItemData(
    val PlayedPercentage: Float? = null,
    val PlaybackPositionTicks: Long? = null,
    val PlayCount: Int? = null,
    val IsFavorite: Boolean = false,
    val Played: Boolean = false,
)

@Serializable
data class ItemCounts(
    val MovieCount: Int = 0,
    val SeriesCount: Int = 0,
    val EpisodeCount: Int = 0,
)

@Serializable
data class MediaSegmentsResponse(
    val Items: List<MediaSegmentDto> = emptyList(),
)

@Serializable
data class MediaSegmentDto(
    val Type: String,          // Intro / Outro / Recap / Preview
    val StartTicks: Long,
    val EndTicks: Long,
)

// ---------- 进度上报请求体 ----------

@Serializable
data class PlayingBody(
    val ItemId: String,
    val PlaySessionId: String,
    val MediaSourceId: String? = null,
    val PositionTicks: Long,
    val CanSeek: Boolean = true,
    val IsPaused: Boolean = false,
    val IsMuted: Boolean = false,
    val PlayMethod: String = "DirectPlay",
)

@Serializable
data class ProgressBody(
    val ItemId: String,
    val PlaySessionId: String,
    val MediaSourceId: String? = null,
    val PositionTicks: Long,
    val IsPaused: Boolean,
    val IsMuted: Boolean = false,
    val PlayMethod: String = "DirectPlay",
)

@Serializable
data class StoppedBody(
    val ItemId: String,
    val PlaySessionId: String,
    val MediaSourceId: String? = null,
    val PositionTicks: Long,
)
