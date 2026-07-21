package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Query("SELECT * FROM monitored_apps ORDER BY friendlyName ASC")
    fun getAllApps(): Flow<List<AppEntity>>

    @Query("SELECT * FROM monitored_apps WHERE packageName = :packageName LIMIT 1")
    fun getAppByPackageName(packageName: String): Flow<AppEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApp(app: AppEntity): Long

    @Update
    suspend fun updateApp(app: AppEntity)

    @Delete
    suspend fun deleteApp(app: AppEntity)

    @Query("SELECT * FROM timeline_events ORDER BY timestamp DESC")
    fun getAllTimelineEvents(): Flow<List<TimelineEventEntity>>

    @Query("SELECT * FROM timeline_events WHERE appPackageName = :packageName ORDER BY timestamp DESC")
    fun getTimelineEventsForApp(packageName: String): Flow<List<TimelineEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimelineEvent(event: TimelineEventEntity)
}
