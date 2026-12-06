package com.lunar.player.feature.player

import android.content.Context
import android.media.AudioManager
import android.view.Window
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lunar.player.feature.player.data.PlaybackInfoRepository
import com.lunar.player.feature.player.data.PlaybackReporter
import com.lunar.player.feature.player.internal.DecoderMode
import com.lunar.player.feature.player.internal.ExoPlayerEngine
import com.lunar.player.feature.player.internal.MediaSource
import com.lunar.player.feature.player.internal.PlaybackState
import com.lunar.player.feature.player.internal.PlayerEngine
import com.lunar.player.feature.player.internal.TrackInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 播放器 ViewModel。
 *
 * 职责：
 * - 持有 PlayerEngine（唯一持有者，onCleared 释放）
 * - 解析播放源
 * - 协调进度上报
 * - 暴露 UiState
 *
 * 约束：不持有 Activity/Context（用 ApplicationContext）
 */
@HiltViewModel
class PlayerViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val playbackInfoRepo: PlaybackInfoRepository,
    private val reporter: PlaybackReporter,
) : ViewModel() {

    /** 唯一持有 PlayerEngine 的地方 */
    private var engine: PlayerEngine? = null

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    private val audioManager =
        appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private var window: Window? = null

    /** 必须在 Activity onCreate 里调用，用于控制亮度和窗口 */
    fun attachWindow(w: Window) {
        window = w
    }

    fun load(
        serverId: String,
        itemId: String,
        userId: String,
        title: String,
        startPositionMs: Long = 0L,
        decoderMode: DecoderMode = DecoderMode.AUTO,
    ) {
        _uiState.value = _uiState.value.copy(
            title = title,
            loading = true,
        )

        viewModelScope.launch {
            val result = playbackInfoRepo.resolve(serverId, itemId, userId)
            result.onSuccess { source ->
                _uiState.value = _uiState.value.copy(
                    loading = false,
                    isTranscoding = source.isTranscoding,
                )

                // 创建 engine（如果还没有）
                val e = engine ?: ExoPlayerEngine(appContext, decoderMode).also { engine = it }
                bindEngine(e)

                e.prepare(
                    MediaSource(
                        url = source.url,
                        isTranscoding = source.isTranscoding,
                        container = source.container,
                    ),
                    startPositionMs,
                )

                // 进度上报
                reporter.start(
                    serverId = serverId,
                    itemId = itemId,
                    playSessionId = source.playSessionId ?: "",
                    mediaSourceId = null,
                    positionProvider = { e.positionMs.value },
                    isPausedProvider = { e.state.value == PlaybackState.Paused },
                )
            }.onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    loading = false,
                    error = err.message ?: "无法获取播放地址",
                )
            }
        }
    }

    private fun bindEngine(e: PlayerEngine) {
        viewModelScope.launch {
            e.state.collect { state ->
                _uiState.value = _uiState.value.copy(
                    state = state,
                    isPlaying = state == PlaybackState.Playing,
                    isBuffering = state == PlaybackState.Buffering,
                    error = (state as? PlaybackState.Error)?.message,
                )
            }
        }
        viewModelScope.launch {
            combine(e.positionMs, e.durationMs, e.bufferedMs) { pos, dur, buf ->
                Triple(pos, dur, buf)
            }.collect { (pos, dur, buf) ->
                _uiState.value = _uiState.value.copy(
                    positionMs = pos,
                    durationMs = dur,
                    bufferedMs = buf,
                )
            }
        }
    }

    // ---------- 播放控制 ----------

    fun playOrPause() {
        val e = engine ?: return
        if (_uiState.value.isPlaying) {
            e.pause()
            reporter.reportNow()
        } else {
            e.play()
        }
    }

    fun seekTo(ms: Long) {
        engine?.seekTo(ms)
        _uiState.value = _uiState.value.copy(positionMs = ms)
    }

    fun seekBy(deltaMs: Long) {
        val e = engine ?: return
        val target = (e.positionMs.value + deltaMs)
            .coerceIn(0L, e.durationMs.value.coerceAtLeast(0))
        e.seekTo(target)
    }

    fun setSpeed(rate: Float) {
        engine?.setSpeed(rate)
        _uiState.value = _uiState.value.copy(speed = rate)
    }

    // ---------- 亮度 / 音量 ----------

    fun setBrightness(value: Float) {
        window?.let { w ->
            w.attributes = w.attributes.apply {
                screenBrightness = value.coerceIn(0.01f, 1f)
            }
        }
        _uiState.value = _uiState.value.copy(brightness = value)
    }

    fun setVolume(value: Float) {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        audioManager.setStreamVolume(
            AudioManager.STREAM_MUSIC,
            (value * max).toInt().coerceIn(0, max),
            0,
        )
        _uiState.value = _uiState.value.copy(volume = value)
    }

    fun currentVolume(): Float {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        if (max == 0) return 0f
        return audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / max
    }

    fun currentBrightness(): Float {
        return window?.attributes?.screenBrightness?.takeIf { it >= 0 } ?: 0.5f
    }

    /** 把 PlayerView 绑到引擎 */
    fun attachView(view: Any?) {
        engine?.attachView(view)
    }

    // ---------- 轨道 ----------

    fun audioTracks(): List<TrackInfo> = engine?.audioTracks() ?: emptyList()

    fun subtitleTracks(): List<TrackInfo> = engine?.subtitleTracks() ?: emptyList()

    fun selectAudio(id: String) = engine?.selectAudioTrack(id) ?: Unit

    fun selectSubtitle(id: String?) = engine?.selectSubtitleTrack(id) ?: Unit

    // ---------- 生命周期 ----------

    override fun onCleared() {
        super.onCleared()
        // 关键：viewModelScope 在 onCleared 时已被取消，
        // 所以不能在里面 launch。用独立 scope + runBlocking 兜底。
        //
        // 约束（AGENT-PLAYER §7.1）：退出时必须先上报 Stopped 再 release。
        val e = engine
        engine = null

        // 用非阻塞方式上报，然后立刻 release
        // 注意：这里是 best-effort，如果网络慢可能丢失，但有 pending 队列兜底
        runCatching {
            kotlinx.coroutines.runBlocking {
                kotlinx.coroutines.withTimeoutOrNull(2_000) {
                    reporter.stop()
                }
            }
        }
        e?.release()
    }
}

/**
 * 播放器 UI 状态。
 * 单一数据源，Composable 只读。
 */
data class PlayerUiState(
    val title: String = "",
    val loading: Boolean = false,
    val state: PlaybackState = PlaybackState.Idle,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isTranscoding: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val bufferedMs: Long = 0L,
    val speed: Float = 1.0f,
    val brightness: Float = 0.5f,
    val volume: Float = 1.0f,
    val error: String? = null,
    val controlsVisible: Boolean = true,
) {
    val progress: Float
        get() = if (durationMs > 0) positionMs.toFloat() / durationMs else 0f

    val bufferedProgress: Float
        get() = if (durationMs > 0) bufferedMs.toFloat() / durationMs else 0f
}
