package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.AppStatus
import com.example.domain.model.MonitoredApp

@Entity(tableName = "monitored_apps")
data class AppEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val friendlyName: String,
    val packageName: String,
    val storeRegion: String,
    val status: String,
    val lastCheckedTime: Long,
    val submittedTime: Long,
    val reviewDurationMinutes: Long,
    val currentVersion: String,
    val submitVersion: String,
    val telegramBotChatId: String,
    val telegramEnabled: Boolean,
    val slackWebhookUrl: String,
    val slackEnabled: Boolean,
    val usePlayConsoleApi: Boolean,
    val serviceAccountKeyJson: String,
    val autoMonitor: Boolean,
    
    // Tracks
    val internalTrackVersion: String,
    val internalTrackStatus: String,
    val alphaTrackVersion: String,
    val alphaTrackStatus: String,
    val productionTrackVersion: String,
    val productionTrackStatus: String
) {
    fun toDomain(): MonitoredApp {
        return MonitoredApp(
            id = id,
            friendlyName = friendlyName,
            packageName = packageName,
            storeRegion = storeRegion,
            status = try { AppStatus.valueOf(status) } catch (e: Exception) { AppStatus.DRAFT },
            lastCheckedTime = lastCheckedTime,
            submittedTime = submittedTime,
            reviewDurationMinutes = reviewDurationMinutes,
            currentVersion = currentVersion,
            submitVersion = submitVersion,
            telegramBotChatId = telegramBotChatId,
            telegramEnabled = telegramEnabled,
            slackWebhookUrl = slackWebhookUrl,
            slackEnabled = slackEnabled,
            usePlayConsoleApi = usePlayConsoleApi,
            serviceAccountKeyJson = serviceAccountKeyJson,
            autoMonitor = autoMonitor,
            internalTrackVersion = internalTrackVersion,
            internalTrackStatus = internalTrackStatus,
            alphaTrackVersion = alphaTrackVersion,
            alphaTrackStatus = alphaTrackStatus,
            productionTrackVersion = productionTrackVersion,
            productionTrackStatus = productionTrackStatus
        )
    }

    companion object {
        fun fromDomain(app: MonitoredApp): AppEntity {
            return AppEntity(
                id = app.id,
                friendlyName = app.friendlyName,
                packageName = app.packageName,
                storeRegion = app.storeRegion,
                status = app.status.name,
                lastCheckedTime = app.lastCheckedTime,
                submittedTime = app.submittedTime,
                reviewDurationMinutes = app.reviewDurationMinutes,
                currentVersion = app.currentVersion,
                submitVersion = app.submitVersion,
                telegramBotChatId = app.telegramBotChatId,
                telegramEnabled = app.telegramEnabled,
                slackWebhookUrl = app.slackWebhookUrl,
                slackEnabled = app.slackEnabled,
                usePlayConsoleApi = app.usePlayConsoleApi,
                serviceAccountKeyJson = app.serviceAccountKeyJson,
                autoMonitor = app.autoMonitor,
                internalTrackVersion = app.internalTrackVersion,
                internalTrackStatus = app.internalTrackStatus,
                alphaTrackVersion = app.alphaTrackVersion,
                alphaTrackStatus = app.alphaTrackStatus,
                productionTrackVersion = app.productionTrackVersion,
                productionTrackStatus = app.productionTrackStatus
            )
        }
    }
}
