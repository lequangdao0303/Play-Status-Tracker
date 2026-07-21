package com.example.domain.repository

import com.example.domain.model.AppTimelineEvent
import com.example.domain.model.MonitoredApp
import kotlinx.coroutines.flow.Flow

interface AppRepository {
    fun getAllApps(): Flow<List<MonitoredApp>>
    fun getAppByPackageName(packageName: String): Flow<MonitoredApp?>
    suspend fun insertApp(app: MonitoredApp): Long
    suspend fun updateApp(app: MonitoredApp)
    suspend fun deleteApp(app: MonitoredApp)
    
    // Timeline events
    fun getAllTimelineEvents(): Flow<List<AppTimelineEvent>>
    fun getTimelineEvents(packageName: String): Flow<List<AppTimelineEvent>>
    suspend fun insertTimelineEvent(event: AppTimelineEvent)
    
    // Status fetching and manual/auto checks
    suspend fun refreshAppStatus(packageName: String): MonitoredApp
}
