package com.lunar.player.feature.player.internal

import android.content.Context
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.TrackGroup
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * ExoPlayer 实现。
 *
 * 关键设计：
 * - position 用轮询而不是监听器（ExoPlayer 没有 position 的 Flow）
 * - 轮询间隔 200ms，足够 UI 流畅且不耗电
 * - 所有资源在 release() 里清理
 *
 * 陷阱见 AGENT-PLAYER.md §10.3
 */
@UnstableApi
class ExoPlayerEngine(
    private val context: Context,
    private val decoderMode: DecoderMode = DecoderMode.AUTO,
) : PlayerEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val trackSelector = DefaultTrackSelector(context).apply {
        setParameters(
            buildUponParameters()
                .setPreferredAudioLanguage(null)
                .setForceHighestSupportedBitrate(false)
        )
    }

    private val loadControl = DefaultLoadControl.Builder()
        // 起播缓冲 2s（AGENT-PLAYER §4.1 默认值）
        .setBufferDurationsMs(
            /* minBufferMs = */ 2_000,
            /* maxBufferMs = */ 60_000,
            /* bufferForPlaybackMs = */ 1_500,
            /* bufferForPlaybackAfterRebufferMs = */ 3_000,
        )
        .build()

    private val httpDataSource = DefaultHttpDataSource.Factory()
        .setUserAgent("LunarPlayer/1.0")
        .setConnectTimeoutMs(15_000)
        .setReadTimeoutMs(15_000)
        // 允许重定向（Emby 转码会 302）
        .setAllowCrossProtocolRedirects(true)

    private val player: ExoPlayer = ExoPlayer.Builder(context)
        .setTrackSelector(trackSelector)
        .setLoadControl(loadControl)
        .setMediaSourceFactory(
            DefaultMediaSourceFactory(httpDataSource)
        )
        .build()
        .apply {
            playWhenReady = false
            addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    updateState(playbackState)
                }

                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    if (isPlaying) {
                        _state.value = PlaybackState.Playing
                    } else if (_state.value == PlaybackState.Playing) {
                        _state.value = PlaybackState.Paused
                    }
                }

                override fun onPlayerError(error: PlaybackException) {
                    _state.value = PlaybackState.Error(
                        code = error.errorCode,
                        message = error.errorCodeName,
                        retryable = isRetryable(error.errorCode),
                    )
                }

                override fun onTracksChanged(tracks: Tracks) {
                    _audioTracks.value = parseAudioTracks(tracks)
                    _subtitleTracks.value = parseSubtitleTracks(tracks)
                }
            })
        }

    private val _state = MutableStateFlow<PlaybackState>(PlaybackState.Idle)
    override val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private val _positionMs = MutableStateFlow(0L)
    override val positionMs: StateFlow<Long> = _positionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(0L)
    override val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    private val _bufferedMs = MutableStateFlow(0L)
    override val bufferedMs: StateFlow<Long> = _bufferedMs.asStateFlow()

    private val _audioTracks = MutableStateFlow<List<TrackInfo>>(emptyList())
    private val _subtitleTracks = MutableStateFlow<List<TrackInfo>>(emptyList())

    private var positionJob: Job? = null

    override fun prepare(source: MediaSource, startPositionMs: Long) {
        _state.value = PlaybackState.Preparing

        val item = MediaItem.Builder()
            .setUri(source.url)
            .build()

        player.setMediaItem(item, startPositionMs)
        player.prepare()
        startPositionPolling()
    }

    override fun play() {
        player.playWhenReady = true
    }

    override fun pause() {
        player.playWhenReady = false
    }

    override fun release() {
        positionJob?.cancel()
        positionJob = null
        player.release()
        scope.cancel()
    }

    override fun seekTo(ms: Long) {
        player.seekTo(ms.coerceAtLeast(0))
        _positionMs.value = ms.coerceAtLeast(0)
    }

    override fun setSpeed(rate: Float) {
        player.playbackParameters = PlaybackParameters(rate)
    }

    override fun audioTracks(): List<TrackInfo> = _audioTracks.value

    override fun subtitleTracks(): List<TrackInfo> = _subtitleTracks.value

    override fun selectAudioTrack(id: String) {
        val group = findGroup(C.TRACK_TYPE_AUDIO, id) ?: return
        trackSelector.parameters = trackSelector.buildUponParameters()
            .setOverrideForType(TrackSelectionOverride(group, 0))
            .build()
    }

    override fun selectSubtitleTrack(id: String?) {
        trackSelector.parameters = if (id == null) {
            trackSelector.buildUponParameters()
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                .build()
        } else {
            val group = findGroup(C.TRACK_TYPE_TEXT, id)
            if (group != null) {
                trackSelector.buildUponParameters()
                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                    .setOverrideForType(TrackSelectionOverride(group, 0))
                    .build()
            } else {
                trackSelector.buildUponParameters().build()
            }
        }
    }

    override fun supportsHdr(): Boolean {
        // TODO(P-CORE-02): 接入 Display.HdrCapabilities 判断
        return false
    }

    override fun attachView(view: Any?) {
        if (view is androidx.media3.ui.PlayerView) {
            view.player = player
        }
    }

    // ---------- 内部 ----------

    private fun startPositionPolling() {
        positionJob?.cancel()
        positionJob = scope.launch {
            while (isActive) {
                if (player.isPlaying || player.playbackState == Player.STATE_READY) {
                    _positionMs.value = player.currentPosition.coerceAtLeast(0)
                    _durationMs.value = player.duration.let {
                        if (it == C.TIME_UNSET) 0L else it
                    }
                    _bufferedMs.value = player.bufferedPosition.coerceAtLeast(0)
                }
                delay(200)
            }
        }
    }

    private fun updateState(playbackState: Int) {
        _state.value = when (playbackState) {
            Player.STATE_IDLE -> PlaybackState.Idle
            Player.STATE_BUFFERING -> PlaybackState.Buffering
            Player.STATE_READY -> {
                if (player.isPlaying) PlaybackState.Playing else PlaybackState.Ready
            }
            Player.STATE_ENDED -> PlaybackState.Ended
            else -> _state.value
        }
    }

    private fun isRetryable(errorCode: Int): Boolean = when (errorCode) {
        PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
        PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT,
        PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS,
        -> true
        // 解码器错误通常不可重试（重试也还是那个解码器）
        PlaybackException.ERROR_CODE_DECODER_INIT_FAILED,
        PlaybackException.ERROR_CODE_DECODING_FAILED,
        -> false
        else -> true
    }

    private fun findGroup(trackType: Int, id: String): TrackGroup? {
        val tracks = player.currentTracks
        for (group in tracks.groups) {
            if (group.type != trackType) continue
            for (i in 0 until group.length) {
                val format = group.getTrackFormat(i)
                val trackId = format.id ?: "${format.language}-${format.label}"
                if (trackId == id) return group.mediaTrackGroup
            }
        }
        return null
    }

    private fun parseAudioTracks(tracks: Tracks): List<TrackInfo> {
        val result = mutableListOf<TrackInfo>()
        for (group in tracks.groups) {
            if (group.type != C.TRACK_TYPE_AUDIO) continue
            for (i in 0 until group.length) {
                val format = group.getTrackFormat(i)
                result += TrackInfo(
                    id = format.id ?: "${format.language}-${format.label}-$i",
                    label = buildTrackLabel(format.label, format.language, format.channelCount),
                    language = format.language,
                    isDefault = group.isTrackSelected(i),
                )
            }
        }
        return result
    }

    private fun parseSubtitleTracks(tracks: Tracks): List<TrackInfo> {
        val result = mutableListOf<TrackInfo>()
        for (group in tracks.groups) {
            if (group.type != C.TRACK_TYPE_TEXT) continue
            for (i in 0 until group.length) {
                val format = group.getTrackFormat(i)
                result += TrackInfo(
                    id = format.id ?: "${format.language}-${format.label}-$i",
                    label = buildTrackLabel(format.label, format.language, null),
                    language = format.language,
                    isDefault = group.isTrackSelected(i),
                    isForced = (format.selectionFlags and C.SELECTION_FLAG_FORCED) != 0,
                    format = format.sampleMimeType?.substringAfterLast('/'),
                )
            }
        }
        return result
    }

    private fun buildTrackLabel(label: String?, language: String?, channels: Int?): String {
        val parts = mutableListOf<String>()
        label?.let { parts += it }
        language?.let { parts += languageName(it) }
        channels?.let { parts += channelName(it) }
        return if (parts.isEmpty()) "未知轨道" else parts.joinToString(" · ")
    }

    private fun languageName(code: String): String = when (code.lowercase()) {
        "zh", "chi", "zho" -> "中文"
        "zh-cn" -> "简体中文"
        "zh-tw" -> "繁體中文"
        "en", "eng" -> "英语"
        "ja", "jpn" -> "日语"
        "ko", "kor" -> "韩语"
        "fr", "fra" -> "法语"
        "de", "deu" -> "德语"
        "es", "spa" -> "西班牙语"
        else -> code
    }

    private fun channelName(count: Int): String = when (count) {
        1 -> "单声道"
        2 -> "立体声"
        6 -> "5.1"
        8 -> "7.1"
        else -> "${count}声道"
    }
}
