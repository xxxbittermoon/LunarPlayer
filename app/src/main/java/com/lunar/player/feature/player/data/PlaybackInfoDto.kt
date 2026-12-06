package com.lunar.player.feature.player.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Emby PlaybackInfo 响应。
 *
 * 端点：POST /Items/{itemId}/PlaybackInfo?UserId={userId}
 * 文档：PRD.md §7.2
 */
@Serializable
data class PlaybackInfoResponse(
    @SerialName("MediaSources") val mediaSources: List<MediaSourceDto> = emptyList(),
    @SerialName("PlaySessionId") val playSessionId: String? = null,
)

@Serializable
data class MediaSourceDto(
    @SerialName("Id") val id: String,
    @SerialName("Name") val name: String? = null,
    @SerialName("Path") val path: String? = null,
    @SerialName("Container") val container: String? = null,
    @SerialName("RunTimeTicks") val runTimeTicks: Long? = null,
    @SerialName("Bitrate") val bitrate: Int? = null,

    /** 直连播放地址（相对或绝对） */
    @SerialName("DirectStreamUrl") val directStreamUrl: String? = null,
    /** 转码地址（只有需要转码时才有） */
    @SerialName("TranscodingUrl") val transcodingUrl: String? = null,
    @SerialName("TranscodingSubProtocol") val transcodingSubProtocol: String? = null,
    @SerialName("TranscodingContainer") val transcodingContainer: String? = null,

    @SerialName("SupportsDirectPlay") val supportsDirectPlay: Boolean = false,
    @SerialName("SupportsDirectStream") val supportsDirectStream: Boolean = false,
    @SerialName("SupportsTranscoding") val supportsTranscoding: Boolean = false,

    @SerialName("MediaStreams") val mediaStreams: List<MediaStreamDto> = emptyList(),
)

@Serializable
data class MediaStreamDto(
    @SerialName("Index") val index: Int,
    @SerialName("Type") val type: String,        // Video / Audio / Subtitle
    @SerialName("Codec") val codec: String? = null,
    @SerialName("Language") val language: String? = null,
    @SerialName("DisplayTitle") val displayTitle: String? = null,
    @SerialName("Title") val title: String? = null,
    @SerialName("IsDefault") val isDefault: Boolean = false,
    @SerialName("IsForced") val isForced: Boolean = false,
    @SerialName("IsExternal") val isExternal: Boolean = false,
    @SerialName("DeliveryUrl") val deliveryUrl: String? = null,

    // 视频专用
    @SerialName("Width") val width: Int? = null,
    @SerialName("Height") val height: Int? = null,
    @SerialName("BitRate") val bitRate: Int? = null,
    @SerialName("VideoRange") val videoRange: String? = null,   // SDR / HDR / DOVI
    @SerialName("Profile") val profile: String? = null,

    // 音频专用
    @SerialName("Channels") val channels: Int? = null,
    @SerialName("ChannelLayout") val channelLayout: String? = null,
) {
    val isHdr: Boolean
        get() = videoRange?.uppercase() in setOf("HDR", "HDR10", "HDR10PLUS", "HLG", "DOVI")

    val resolutionLabel: String?
        get() {
            val h = height ?: return null
            return when {
                h >= 2000 -> "4K"
                h >= 1000 -> "1080P"
                h >= 700 -> "720P"
                else -> "${h}P"
            }
        }
}

/**
 * 播放地址选择结果。
 */
data class ResolvedSource(
    val url: String,
    val isTranscoding: Boolean,
    val container: String?,
    val playSessionId: String?,
    /** 视频流信息，用于判断 HDR / 硬解支持 */
    val videoStream: MediaStreamDto?,
    val audioStreams: List<MediaStreamDto>,
    val subtitleStreams: List<MediaStreamDto>,
)
