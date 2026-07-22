package com.example.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class MonitoredApp(
    val id: Int = 0,
    val friendlyName: String,
    val packageName: String,
    val storeRegion: String = "VN",
    val status: AppStatus = AppStatus.DRAFT,
    val lastCheckedTime: Long = System.currentTimeMillis(),
    val submittedTime: Long = System.currentTimeMillis() - 7200000, // default 2h ago
    val reviewDurationMinutes: Long = 255, // e.g., 4h 15m
    val currentVersion: String = "1.0.0",
    val submitVersion: String = "1.1.0",
    val telegramBotChatId: String = "",
    val telegramEnabled: Boolean = false,
    val slackWebhookUrl: String = "",
    val slackEnabled: Boolean = false,
    val usePlayConsoleApi: Boolean = false,
    val serviceAccountKeyJson: String = "",
    val autoMonitor: Boolean = true,
    
    // Track versions
    val internalTrackVersion: String = "1.1.1",
    val internalTrackStatus: String = "LIVE",
    val alphaTrackVersion: String = "1.1.0",
    val alphaTrackStatus: String = "LIVE",
    val productionTrackVersion: String = "1.0.0",
    val productionTrackStatus: String = "LIVE"
)

enum class AppStatus(val displayName: String, val emoji: String) {
    DRAFT("Draft", "⚪"),
    IN_REVIEW("In Review", "🟡"),
    APPROVED("Approved", "🔵"),
    LIVE("Live", "🟢"),
    REJECTED("Rejected", "🔴")
}
