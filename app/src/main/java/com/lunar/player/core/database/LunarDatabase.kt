package com.lunar.player.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.lunar.player.core.database.dao.PendingReportDao
import com.lunar.player.core.database.entity.PendingReportEntity

/**
 * 应用数据库。
 *
 * 当前只有待上报队列表。后续会加：
 * - ServerEntity / ServerLineEntity（多服务器）
 * - HistoryEntity（观影记录）
 * - SegmentEntity（片头片尾标记）
 * - TrackPrefEntity（音轨字幕记忆）
 *
 * 迁移策略：版本号 +1 时必须写 Migration，禁止 destructive migration。
 */
@Database(
    entities = [
        PendingReportEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class LunarDatabase : RoomDatabase() {
    abstract fun pendingReportDao(): PendingReportDao
}
