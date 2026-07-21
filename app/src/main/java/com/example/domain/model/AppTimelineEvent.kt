package com.example.domain.model

data class AppTimelineEvent(
    val id: Int = 0,
    val appPackageName: String,
    val timestamp: Long = System.currentTimeMillis(),
    val eventType: String, // e.g. "SUBMITTED", "IN_REVIEW", "APPROVED", "LIVE", "REJECTED", "INFO"
    val message: String,
    val version: String
)
