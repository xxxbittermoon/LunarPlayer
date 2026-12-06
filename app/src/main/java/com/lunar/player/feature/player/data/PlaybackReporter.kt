package com.lunar.player.feature.player.data

import com.lunar.player.core.database.dao.PendingReportDao
import com.lunar.player.core.database.entity.PendingReportEntity
import com.lunar.player.core.network.EmbyApi
import com.lunar.player.core.network.PlayingBody
import com.lunar.player.core.network.ProgressBody
import com.lunar.player.core.network.StoppedBody
import com.lunar.player.core.util.msToTicks
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 进度上报。
 *
 * 端点（PRD.md §7.4）：
 * - POST /Sessions/Playing          开始
 * - POST /Sessions/Playing/Progress 每 10s + 暂停/恢复
 * - POST /Sessions/Playing/Stopped  退出
 *
 * 关键约束（AGENT-PLAYER §7）：
 * - 退出时必须先上报 Stopped 再 release player
 * - 失败进本地队列，下次启动重试
 * - 必须带 PlaySessionId，否则服务器不认
 */
@Singleton
class PlaybackReporter @Inject constructor(
    private val api: EmbyApi,
    private val pendingDao: PendingReportDao,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var session: SessionContext? = null
    private var progressJob: Job? = null

    data class SessionContext(
        val serverId: String,
        val itemId: String,
        val playSessionId: String,
        val positionProvider: () -> Long,
        val isPausedProvider: () -> Boolean,
    )

    /** 开始播放。必须先调用，否则 Progress 会被服务器忽略 */
    fun start(
        serverId: String,
        itemId: String,
        playSessionId: String,
        mediaSourceId: String?,
        positionProvider: () -> Long,
        isPausedProvider: () -> Boolean,
    ) {
        session = SessionContext(serverId, itemId, playSessionId, positionProvider, isPausedProvider)

        scope.launch {
            postOrQueue(
                serverId = serverId,
                itemId = itemId,
                positionMs = positionProvider(),
                event = Event.PLAYING,
                playSessionId = playSessionId,
                mediaSourceId = mediaSourceId,
            )
        }

        startProgressLoop()
    }

    /** 暂停/恢复时立即上报（不等 10s） */
    fun reportNow() {
        val s = session ?: return
        scope.launch {
            postOrQueue(
                serverId = s.serverId,
                itemId = s.itemId,
                positionMs = s.positionProvider(),
                event = Event.PROGRESS,
                playSessionId = s.playSessionId,
            )
        }
    }

    /**
     * 停止播放。
     *
     * 必须在 player.release() 之前调用，且要等待完成。
     * 用 suspend 是为了让调用方能 await。
     */
    suspend fun stop(mediaSourceId: String? = null) {
        progressJob?.cancel()
        progressJob = null

        val s = session ?: return
        session = null

        postOrQueue(
            serverId = s.serverId,
            itemId = s.itemId,
            positionMs = s.positionProvider(),
            event = Event.STOPPED,
            playSessionId = s.playSessionId,
            mediaSourceId = mediaSourceId,
        )
    }

    /** 重试队列里的失败上报（App 启动时调用一次） */
    fun flushPending() {
        scope.launch {
            val pending = pendingDao.getAll()
            for (p in pending) {
                val ok = tryPost(
                    serverId = p.serverId,
                    itemId = p.itemId,
                    positionMs = p.positionMs,
                    event = Event.valueOf(p.event),
                    playSessionId = p.playSessionId,
                    mediaSourceId = p.mediaSourceId,
                )
                if (ok) {
                    pendingDao.deleteById(p.id)
                }
            }
        }
    }

    // ---------- 内部 ----------

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                delay(10_000)   // 每 10s
                val s = session ?: break
                postOrQueue(
                    serverId = s.serverId,
                    itemId = s.itemId,
                    positionMs = s.positionProvider(),
                    event = Event.PROGRESS,
                    playSessionId = s.playSessionId,
                )
            }
        }
    }

    private suspend fun postOrQueue(
        serverId: String,
        itemId: String,
        positionMs: Long,
        event: Event,
        playSessionId: String,
        mediaSourceId: String? = null,
    ) {
        val ok = tryPost(serverId, itemId, positionMs, event, playSessionId, mediaSourceId)
        if (!ok) {
            pendingDao.insert(
                PendingReportEntity(
                    id = "${itemId}_${event.name}_${System.currentTimeMillis()}",
                    serverId = serverId,
                    itemId = itemId,
                    positionMs = positionMs,
                    event = event.name,
                    playSessionId = playSessionId,
                    mediaSourceId = mediaSourceId,
                    createdAt = System.currentTimeMillis(),
                )
            )
        }
    }

    private suspend fun tryPost(
        serverId: String,
        itemId: String,
        positionMs: Long,
        event: Event,
        playSessionId: String,
        mediaSourceId: String?,
    ): Boolean = runCatching {
        when (event) {
            Event.PLAYING -> api.reportPlaying(
                serverId = serverId,
                body = PlayingBody(
                    itemId = itemId,
                    playSessionId = playSessionId,
                    mediaSourceId = mediaSourceId,
                    positionTicks = msToTicks(positionMs),
                ),
            )
            Event.PROGRESS -> api.reportProgress(
                serverId = serverId,
                body = ProgressBody(
                    itemId = itemId,
                    playSessionId = playSessionId,
                    mediaSourceId = mediaSourceId,
                    positionTicks = msToTicks(positionMs),
                    isPaused = false,
                ),
            )
            Event.STOPPED -> api.reportStopped(
                serverId = serverId,
                body = StoppedBody(
                    itemId = itemId,
                    playSessionId = playSessionId,
                    mediaSourceId = mediaSourceId,
                    positionTicks = msToTicks(positionMs),
                ),
            )
        }
        true
    }.getOrDefault(false)

    enum class Event { PLAYING, PROGRESS, STOPPED }
}
