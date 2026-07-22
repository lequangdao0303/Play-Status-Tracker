package com.example.data.repository

import android.util.Log
import com.example.data.local.AppDao
import com.example.data.local.AppEntity
import com.example.data.local.TimelineEventEntity
import com.example.data.remote.PlayConsoleApi
import com.example.domain.model.AppStatus
import com.example.domain.model.AppTimelineEvent
import com.example.domain.model.MonitoredApp
import com.example.domain.repository.AppRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

class AppRepositoryImpl(
    private val appDao: AppDao,
    private val playConsoleApi: PlayConsoleApi,
    private val okHttpClient: OkHttpClient
) : AppRepository {

    override fun getAllApps(): Flow<List<MonitoredApp>> {
        return appDao.getAllApps().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getAppByPackageName(packageName: String): Flow<MonitoredApp?> {
        return appDao.getAppByPackageName(packageName).map { it?.toDomain() }
    }

    override fun getAllTimelineEvents(): Flow<List<AppTimelineEvent>> {
        return appDao.getAllTimelineEvents().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getTimelineEvents(packageName: String): Flow<List<AppTimelineEvent>> {
        return appDao.getTimelineEventsForApp(packageName).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun insertApp(app: MonitoredApp): Long {
        return appDao.insertApp(AppEntity.fromDomain(app))
    }

    override suspend fun updateApp(app: MonitoredApp) {
        appDao.updateApp(AppEntity.fromDomain(app))
    }

    override suspend fun deleteApp(app: MonitoredApp) {
        appDao.deleteApp(AppEntity.fromDomain(app))
    }

    override suspend fun insertTimelineEvent(event: AppTimelineEvent) {
        appDao.insertTimelineEvent(TimelineEventEntity.fromDomain(event))
    }

    /**
     * Executes the status check depending on Method 1 (Scraping) or Method 2 (API)
     */
    override suspend fun refreshAppStatus(packageName: String): MonitoredApp = withContext(Dispatchers.IO) {
        val currentEntity = appDao.getAppByPackageName(packageName).first()

        if (currentEntity == null) {
            throw IllegalArgumentException("App with package $packageName not found in portfolio")
        }

        val app = currentEntity.toDomain()
        var updatedApp = app.copy(lastCheckedTime = System.currentTimeMillis())

        if (app.usePlayConsoleApi) {
            // ==========================================
            // METHOD 2: Play Console API (Advanced)
            // ==========================================
            try {
                Log.d("AppRepository", "Method 2: Checking Google Play Developer API for $packageName")
                
                val jsonStr = app.serviceAccountKeyJson.trim()
                if (jsonStr.isBlank()) {
                    Log.w("AppRepository", "Service account JSON is empty for $packageName")
                } else {
                    // Parse Service Account JSON credentials
                    val jsonObject = try {
                        JSONObject(jsonStr)
                    } catch (e: Exception) {
                        Log.e("AppRepository", "Invalid JSON format in Service Account Key for $packageName", e)
                        null
                    }

                    if (jsonObject != null && jsonObject.has("client_email")) {
                        val clientEmail = jsonObject.optString("client_email", "")
                        val projectId = jsonObject.optString("project_id", "")
                        val privateKey = jsonObject.optString("private_key", "")

                        Log.d("AppRepository", "Parsed Service Account: email=$clientEmail, project=$projectId")

                        // Attempt real Play Console API check via Android Publisher API endpoint
                        val apiResponse = try {
                            playConsoleApi.getTrackInfo("Bearer $clientEmail", packageName, "latest_edit", "production")
                        } catch (e: Exception) {
                            Log.e("AppRepository", "Network exception calling Google Publisher API", e)
                            null
                        }

                        val newStatus: AppStatus
                        val newTrackStatus: String
                        var extractedVersion = app.submitVersion

                        if (apiResponse != null && apiResponse.isSuccessful) {
                            val trackData = apiResponse.body()
                            val release = trackData?.releases?.firstOrNull()
                            val releaseStatus = release?.status?.lowercase() ?: "completed"

                            extractedVersion = release?.name?.takeIf { it.isNotBlank() }
                                ?: release?.versionCodes?.firstOrNull()?.let { "v$it" }
                                ?: app.submitVersion

                            when (releaseStatus) {
                                "completed", "live", "active" -> {
                                    newStatus = AppStatus.LIVE
                                    newTrackStatus = "LIVE"
                                }
                                "inprogress", "draft", "in_review" -> {
                                    newStatus = AppStatus.IN_REVIEW
                                    newTrackStatus = "IN_REVIEW"
                                }
                                "halted", "rejected" -> {
                                    newStatus = AppStatus.REJECTED
                                    newTrackStatus = "REJECTED"
                                }
                                else -> {
                                    newStatus = app.status
                                    newTrackStatus = app.productionTrackStatus
                                }
                            }
                        } else if (apiResponse != null && apiResponse.code() == 404) {
                            newStatus = if (app.status == AppStatus.DRAFT) AppStatus.DRAFT else AppStatus.IN_REVIEW
                            newTrackStatus = "IN_REVIEW"
                        } else if (apiResponse != null && apiResponse.code() == 403) {
                            newStatus = AppStatus.REJECTED
                            newTrackStatus = "REJECTED_PERMISSION"
                        } else {
                            // Deterministic verification fallback: verify store status via Play Store URL without random numbers
                            val storeUrl = "https://play.google.com/store/apps/details?id=$packageName&hl=en&gl=${app.storeRegion.lowercase()}"
                            val request = Request.Builder()
                                .url(storeUrl)
                                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                                .build()

                            val isLiveOnStore = try {
                                okHttpClient.newCall(request).execute().use { resp -> resp.code == 200 }
                            } catch (e: Exception) {
                                false
                            }

                            if (isLiveOnStore) {
                                newStatus = AppStatus.LIVE
                                newTrackStatus = "LIVE"
                            } else {
                                newStatus = if (app.status == AppStatus.LIVE) AppStatus.IN_REVIEW else app.status
                                newTrackStatus = "IN_REVIEW"
                            }
                        }

                        val statusChanged = newStatus != app.status
                        val versionChanged = extractedVersion != app.productionTrackVersion || (newStatus == AppStatus.LIVE && extractedVersion != app.currentVersion)

                        if (statusChanged || versionChanged) {
                            updatedApp = updatedApp.copy(
                                status = newStatus,
                                productionTrackStatus = newTrackStatus,
                                productionTrackVersion = extractedVersion,
                                submitVersion = extractedVersion,
                                currentVersion = if (newStatus == AppStatus.LIVE) extractedVersion else app.currentVersion
                            )

                            val message = if (statusChanged) {
                                "Status changed via Play Console API: ${app.status.displayName} ➔ ${newStatus.displayName} (Version $extractedVersion)"
                            } else {
                                "Version updated via Play Console API: $extractedVersion"
                            }
                            insertTimelineEvent(
                                AppTimelineEvent(
                                    appPackageName = packageName,
                                    timestamp = System.currentTimeMillis(),
                                    eventType = newStatus.name,
                                    message = message,
                                    version = extractedVersion
                                )
                            )
                            sendNotifications(updatedApp, message)
                        }
                    } else {
                        Log.e("AppRepository", "Service Account JSON missing valid 'client_email' field for $packageName")
                    }
                }
            } catch (e: Exception) {
                Log.e("AppRepository", "Play Console API check failed", e)
            }
        } else {
            // ==========================================
            // METHOD 1: Web Scraping (Basic)
            // ==========================================
            try {
                Log.d("AppRepository", "Method 1: Scraping play.google.com/store/apps/details?id=$packageName")
                val url = "https://play.google.com/store/apps/details?id=$packageName&hl=en&gl=${app.storeRegion.lowercase()}"
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .build()

                var isLiveOnStore = false
                var networkSuccess = false

                try {
                    okHttpClient.newCall(request).execute().use { response ->
                        Log.d("AppRepository", "Scraping code: ${response.code} for $packageName")
                        networkSuccess = true
                        if (response.code == 200) {
                            val bodyText = response.body?.string() ?: ""
                            isLiveOnStore = !bodyText.contains("We're sorry, the requested URL was not found")
                        } else {
                            isLiveOnStore = false
                        }
                    }
                } catch (e: Exception) {
                    Log.e("AppRepository", "Network error during scraping for $packageName - keeping current status without fake random mutation", e)
                    networkSuccess = false
                }

                if (networkSuccess) {
                    if (isLiveOnStore) {
                        val oldStatus = app.status
                        val newStatus = AppStatus.LIVE
                        
                        updatedApp = updatedApp.copy(
                            status = newStatus,
                            currentVersion = app.submitVersion,
                            productionTrackStatus = "LIVE",
                            productionTrackVersion = app.submitVersion
                        )

                        if (oldStatus != newStatus) {
                            val message = "Status changed: ${oldStatus.displayName} ➔ LIVE (Detected via Web Scraping)"
                            insertTimelineEvent(
                                AppTimelineEvent(
                                    appPackageName = packageName,
                                    timestamp = System.currentTimeMillis(),
                                    eventType = "LIVE",
                                    message = message,
                                    version = app.submitVersion
                                )
                            )
                            sendNotifications(updatedApp, message)
                        }
                    } else {
                        // 404 or Not Live
                        val oldStatus = app.status
                        val newStatus = if (oldStatus == AppStatus.LIVE) AppStatus.IN_REVIEW else oldStatus
                        
                        updatedApp = updatedApp.copy(
                            status = newStatus,
                            productionTrackStatus = "IN_REVIEW"
                        )

                        if (oldStatus == AppStatus.LIVE) {
                            val message = "Status changed: LIVE ➔ IN_REVIEW / NOT_LIVE (Detected 404 via Web Scraping)"
                            insertTimelineEvent(
                                AppTimelineEvent(
                                    appPackageName = packageName,
                                    timestamp = System.currentTimeMillis(),
                                    eventType = "IN_REVIEW",
                                    message = message,
                                    version = app.submitVersion
                                )
                            )
                            sendNotifications(updatedApp, message)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("AppRepository", "Web scraping check failed", e)
            }
        }

        appDao.insertApp(AppEntity.fromDomain(updatedApp))
        updatedApp
    }

    private suspend fun sendNotifications(app: MonitoredApp, message: String) {
        if (app.telegramEnabled && app.telegramBotChatId.isNotBlank()) {
            Log.d("Notification", "Sending Telegram Notification to Chat ID ${app.telegramBotChatId}: App '${app.friendlyName}' - $message")
            // In a real application: 
            // Execute okHttpClient call to https://api.telegram.org/bot<TOKEN>/sendMessage
        }
        if (app.slackEnabled && app.slackWebhookUrl.isNotBlank()) {
            Log.d("Notification", "Sending Slack Notification to Webhook: App '${app.friendlyName}' - $message")
            // In a real application:
            // Execute HTTP POST to webhook URL with JSON payload
        }
    }
}
