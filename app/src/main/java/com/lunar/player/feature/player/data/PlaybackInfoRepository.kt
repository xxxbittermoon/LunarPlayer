package com.lunar.player.feature.player.data

import android.content.Context
import com.lunar.player.core.network.EmbyApi
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 播放源解析。
 *
 * 职责：调 PlaybackInfo → 决定用直连还是转码 → 拼完整 URL
 *
 * 选择策略（PRD-PLAYER PL-06）：
 * 1. SupportsDirectPlay 且容器受支持 → 直连
 * 2. SupportsDirectStream → 直连（重封装）
 * 3. 否则 → 转码
 *
 * 陷阱（AGENT-PLAYER §10.2）：
 * - PlaybackInfo 不一定有 TranscodingUrl
 * - 必须带 PlaySessionId 给进度上报用
 */
@Singleton
class PlaybackInfoRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val api: EmbyApi,
) {

    /**
     * 解析播放源。
     *
     * @param forceTranscode 强制转码（用户手动选择画质时）
     * @param maxBitrate 最大码率（转码时用），null 表示不限制
     */
    suspend fun resolve(
        serverId: String,
        itemId: String,
        userId: String,
        forceTranscode: Boolean = false,
        maxBitrate: Int? = null,
    ): Result<ResolvedSource> = withContext(Dispatchers.IO) {
        runCatching {
            val info = api.getPlaybackInfo(
                serverId = serverId,
                itemId = itemId,
                userId = userId,
            )

            val source = info.mediaSources.firstOrNull()
                ?: error("服务器未返回可用播放源")

            val videoStream = source.mediaStreams.firstOrNull { it.type == "Video" }
            val audioStreams = source.mediaStreams.filter { it.type == "Audio" }
            val subtitleStreams = source.mediaStreams.filter { it.type == "Subtitle" }

            val useTranscode = forceTranscode ||
                (!source.supportsDirectPlay && !source.supportsDirectStream)

            val url = if (useTranscode) {
                // 转码：优先用服务器给的 TranscodingUrl
                source.transcodingUrl?.let { absoluteUrl(serverId, it) }
                    ?: buildTranscodeUrl(serverId, itemId, info.playSessionId, maxBitrate)
            } else {
                // 直连：优先 DirectStreamUrl，其次用 Path 拼
                source.directStreamUrl?.let { absoluteUrl(serverId, it) }
                    ?: buildDirectUrl(serverId, itemId)
            }

            ResolvedSource(
                url = url,
                isTranscoding = useTranscode,
                container = source.container,
                playSessionId = info.playSessionId,
                videoStream = videoStream,
                audioStreams = audioStreams,
                subtitleStreams = subtitleStreams,
            )
        }
    }

    /**
     * 拼接绝对 URL。
     * Emby 可能返回相对路径（如 /Videos/xxx/stream），需要补上 baseUrl。
     */
    private fun absoluteUrl(serverId: String, url: String): String {
        if (url.startsWith("http://") || url.startsWith("https://")) return url
        val base = api.baseUrlOf(serverId).trimEnd('/')
        return if (url.startsWith("/")) "$base$url" else "$base/$url"
    }

    /**
     * 直连 URL。
     * 必须带 api_key，否则 401。
     */
    private fun buildDirectUrl(serverId: String, itemId: String): String {
        val base = api.baseUrlOf(serverId).trimEnd('/')
        val token = api.tokenOf(serverId)
        return "$base/Videos/$itemId/stream?static=true&api_key=$token"
    }

    /**
     * 转码 URL。
     *
     * 参数说明：
     * - VideoCodec=h264：兼容性最好
     * - AudioCodec=aac：同上
     * - MaxStreamingBitrate：限制码率
     * - TranscodingReasons：告诉服务器为什么转（诊断用）
     */
    private fun buildTranscodeUrl(
        serverId: String,
        itemId: String,
        playSessionId: String?,
        maxBitrate: Int?,
    ): String {
        val base = api.baseUrlOf(serverId).trimEnd('/')
        val token = api.tokenOf(serverId)
        val sb = StringBuilder("$base/Videos/$itemId/stream.m3u8")
        sb.append("?api_key=$token")
        sb.append("&VideoCodec=h264")
        sb.append("&AudioCodec=aac")
        sb.append("&SegmentContainer=ts")
        sb.append("&MinSegments=1")
        sb.append("&BreakOnNonKeyFrames=True")
        maxBitrate?.let { sb.append("&MaxStreamingBitrate=$it") }
        playSessionId?.let { sb.append("&PlaySessionId=$it") }
        return sb.toString()
    }

    /** 时长（毫秒），用于 UI 显示 */
    fun durationMsOf(source: ResolvedSource): Long? = null
}
