package com.lunar.player.core.database.di

import android.content.Context
import androidx.room.Room
import com.lunar.player.core.database.LunarDatabase
import com.lunar.player.core.database.dao.PendingReportDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): LunarDatabase = Room.databaseBuilder(
        context,
        LunarDatabase::class.java,
        "lunar_player.db",
    )
        // 约束（AGENT.md §2.3）：不用 destructive migration
        // 版本升级时必须写 Migration
        .build()

    @Provides
    fun providePendingReportDao(db: LunarDatabase): PendingReportDao =
        db.pendingReportDao()
}
