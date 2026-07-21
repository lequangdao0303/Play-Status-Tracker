package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.AppTimelineEvent

@Entity(tableName = "timeline_events")
data class TimelineEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val appPackageName: String,
    val timestamp: Long,
    val eventType: String,
    val message: String,
    val version: String
) {
    fun toDomain(): AppTimelineEvent {
        return AppTimelineEvent(
            id = id,
            appPackageName = appPackageName,
            timestamp = timestamp,
            eventType = eventType,
            message = message,
            version = version
        )
    }

    companion object {
        fun fromDomain(event: AppTimelineEvent): TimelineEventEntity {
            return TimelineEventEntity(
                id = event.id,
                appPackageName = event.appPackageName,
                timestamp = event.timestamp,
                eventType = event.eventType,
                message = event.message,
                version = event.version
            )
        }
    }
}
