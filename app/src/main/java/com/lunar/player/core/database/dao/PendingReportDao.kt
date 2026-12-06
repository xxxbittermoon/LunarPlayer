package com.lunar.player.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.lunar.player.core.database.entity.PendingReportEntity

@Dao
interface PendingReportDao {

    @Query("SELECT * FROM pending_reports ORDER BY createdAt ASC")
    suspend fun getAll(): List<PendingReportEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(report: PendingReportEntity)

    @Delete
    suspend fun delete(report: PendingReportEntity)

    @Query("DELETE FROM pending_reports WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM pending_reports WHERE createdAt < :before")
    suspend fun deleteOlderThan(before: Long)

    @Query("SELECT COUNT(*) FROM pending_reports")
    suspend fun count(): Int
}
