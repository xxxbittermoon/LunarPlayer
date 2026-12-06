package com.lunar.player.feature.player

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.ViewGroup
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import com.lunar.player.feature.player.gesture.PlayerGestureDetector
import com.lunar.player.feature.player.ui.PlayerControls
import kotlinx.coroutines.delay

/**
 * 播放器主界面。
 *
 * 职责：
 * - 沉浸式全屏
 * - 渲染视频（AndroidView + PlayerView）
 * - 手势层
 * - 控制栏
 *
 * 约束：
 * - 不持有 Player 实例（ViewModel 持有）
 * - 退出时必须先 stop 再 release（ViewModel.onCleared）
 */
@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    serverId: String,
    itemId: String,
    userId: String,
    title: String,
    startPositionMs: Long,
    onBack: () -> Unit,
    viewModel: PlayerViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? Activity

    // 绑定窗口（亮度控制用）
    DisposableEffect(Unit) {
        activity?.window?.let { viewModel.attachWindow(it) }
        onDispose { }
    }

    // 沉浸式全屏
    DisposableEffect(Unit) {
        val window = activity?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        controller?.apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            // 恢复竖屏
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    // 加载
    LaunchedEffect(itemId) {
        viewModel.load(
            serverId = serverId,
            itemId = itemId,
            userId = userId,
            title = title,
            startPositionMs = startPositionMs,
        )
    }

    // 控制栏自动隐藏
    var controlsVisible by remember { mutableStateOf(true) }
    LaunchedEffect(state.isPlaying, controlsVisible) {
        if (state.isPlaying && controlsVisible) {
            delay(3_000)
            controlsVisible = false
        }
    }

    BackHandler { onBack() }

    val gestureDetector = remember {
        PlayerGestureDetector(
            onBrightness = { viewModel.setBrightness(it) },
            onVolume = { viewModel.setVolume(it) },
            onSeekPreview = { _, _ -> },
            onSeekCommit = { viewModel.seekTo(it) },
            onSingleTap = { controlsVisible = !controlsVisible },
            onDoubleTapCenter = { viewModel.playOrPause() },
            onDoubleTapSeek = { forward ->
                viewModel.seekBy(if (forward) 15_000 else -15_000)
            },
            onLongPressStart = { viewModel.setSpeed(2.0f) },
            onLongPressEnd = { viewModel.setSpeed(1.0f) },
            onGestureStart = { controlsVisible = true },
            onGestureEnd = { },
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        // 视频层
        VideoSurface(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    // detect 是 PointerInputScope 的扩展函数，
                    // 必须用 with(gestureDetector) 进入它的作用域
                    with(gestureDetector) {
                        detect(
                            getDurationMs = { viewModel.uiState.value.durationMs },
                            getPositionMs = { viewModel.uiState.value.positionMs },
                            getBrightness = { viewModel.currentBrightness() },
                            getVolume = { viewModel.currentVolume() },
                            scope = this@pointerInput,
                        )
                    }
                },
            viewModel = viewModel,
        )

        // 加载中
        if (state.loading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = Color.White)
            }
        }

        // 错误
        state.error?.let { err ->
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = err,
                    color = Color.White,
                    modifier = Modifier.padding(32.dp),
                )
            }
        }

        // 控制栏
        PlayerControls(
            state = state.copy(controlsVisible = controlsVisible),
            visible = controlsVisible,
            onBack = onBack,
            onPlayPause = { viewModel.playOrPause() },
            onSeek = { viewModel.seekTo(it) },
            onNext = { },
            onPrev = { },
            onSpeedClick = { },
            onSubtitleClick = { },
            onAudioClick = { },
            onFullscreenClick = {
                activity?.requestedOrientation =
                    if (activity.requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE) {
                        ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    } else {
                        ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                    }
            },
        )
    }
}

/**
 * 视频渲染层。
 *
 * 用 AndroidView + PlayerView 而不是 Compose 的 PlayerSurface，
 * 因为 PlayerView 自带字幕渲染和 resize 模式。
 */
@OptIn(UnstableApi::class)
@Composable
private fun VideoSurface(
    viewModel: PlayerViewModel,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var playerView by remember { mutableStateOf<PlayerView?>(null) }

    AndroidView(
        modifier = modifier,
        factory = {
            PlayerView(it).apply {
                useController = false          // 用我们自己的控制栏
                setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                )
                playerView = this
            }
        },
        update = { view ->
            // engine 准备好后绑定
            viewModel.attachView(view)
        },
    )

    DisposableEffect(Unit) {
        onDispose {
            viewModel.attachView(null)
        }
    }
}
