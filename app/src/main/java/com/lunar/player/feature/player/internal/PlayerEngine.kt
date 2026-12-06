package com.lunar.player.feature.player.internal

import kotlinx.coroutines.flow.StateFlow

/**
 * 播放内核抽象。
 *
 * 为什么要有这一层：
 * - M4-10 要接 libmpv，如果代码里散落 ExoPlayer API，替换成本极高
 * - 所有播放能力必须通过此接口，禁止直接调用 ExoPlayer / MPV
 *
 * 约束见 AGENT-PLAYER.md §1.2
 */
interface PlayerEngine {

    /** 准备播放。source 可能是直连 URL 或转码 URL */
    fun prepare(source: MediaSource, startPositionMs: Long)

    fun play()
    fun pause()

    /** 释放所有资源。只能在 ViewModel.onCleared() 调用 */
    fun release()

    // ---------- 状态（只读） ----------

    val state: StateFlow<PlaybackState>
    val positionMs: StateFlow<Long>
    val durationMs: StateFlow<Long>
    val bufferedMs: StateFlow<Long>

    // ---------- 控制 ----------

    fun seekTo(ms: Long)
    fun setSpeed(rate: Float)

    // ---------- 轨道 ----------

    fun audioTracks(): List<TrackInfo>
    fun subtitleTracks(): List<TrackInfo>
    fun selectAudioTrack(id: String)
    /** null 表示关闭字幕 */
    fun selectSubtitleTrack(id: String?)

    // ---------- 能力查询 ----------

    fun supportsHdr(): Boolean

    // ---------- 视图绑定 ----------

    /**
     * 把渲染视图交给引擎。
     * ExoPlayer 需要 PlayerView.setPlayer()；MPV 需要 attach Surface。
     * 传 null 表示解绑。
     */
    fun attachView(view: Any?)
}

/** 播放源 */
data class MediaSource(
    val url: String,
    /** 是否为转码流（影响 seek 精度和缓冲策略） */
    val isTranscoding: Boolean = false,
    /** 直连时的容器格式，用于判断能否硬解 */
    val container: String? = null,
)

/** 播放状态 */
sealed interface PlaybackState {
    data object Idle : PlaybackState
    data object Preparing : PlaybackState
    data object Ready : PlaybackState
    data object Playing : PlaybackState
    data object Paused : PlaybackState
    data object Buffering : PlaybackState
    data object Ended : PlaybackState
    data class Error(
        val code: Int,
        val message: String,
        val retryable: Boolean = true,
    ) : PlaybackState
}

/** 音轨 / 字幕轨 */
data class TrackInfo(
    val id: String,
    val label: String,
    val language: String?,
    val isDefault: Boolean,
    val isForced: Boolean = false,
    /** 字幕专用：格式（srt/ass/pgs/vtt） */
    val format: String? = null,
)

/** 解码模式 */
enum class DecoderMode {
    /** 自动：优先硬解，失败降级软解 */
    AUTO,
    /** 强制硬解 */
    HARDWARE,
    /** 强制软解 */
    SOFTWARE,
}
