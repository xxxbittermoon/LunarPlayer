package com.lunar.player.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 待上报的播放进度。
 *
 * 为什么需要：网络失败时进度不能丢，否则「继续观看」位置不对。
 * 约束见 AGENT-PLAYER.md §7.2
 */
@Entity(tableName = "pending_reports")
data class PendingReportEntity(
    @PrimaryKey val id: String,
    val serverId: String,
    val itemId: String,
    val positionMs: Long,
    /** PLAYING / PROGRESS / STOPPED */
    val event: String,
    val playSessionId: String,
    val mediaSourceId: String?,
    val createdAt: Long,
)
