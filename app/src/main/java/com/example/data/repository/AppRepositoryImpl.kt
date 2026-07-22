package com.example.data.repository

import android.util.Log
import com.example.data.local.AppDao
import com.example.data.local.AppEntity
import com.example.data.local.TimelineEventEntity
import com.example.data.remote.PlayConsoleApi
import com.example.data.remote.TrackResponse
import com.example.data.remote.auth.GoogleAuthManager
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
import retrofit2.Response

class AppRepositoryImpl(
    private val appDao: AppDao,
    private val playConsoleApi: PlayConsoleApi,
    private val okHttpClient: OkHttpClient
) : AppRepository {

    private val googleAuthManager by lazy { GoogleAuthManager(okHttpClient) }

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
            Log.e("AppRepository", "[Step 0] App with package $packageName not found in database")
            throw IllegalArgumentException("App with package $packageName not found in portfolio")
        }

        val app = currentEntity.toDomain()
        var updatedApp = app.copy(lastCheckedTime = System.currentTimeMillis())
        Log.d("AppRepository", "[Step 1] Initiating refreshAppStatus for package: '$packageName', current status: ${app.status}, useApi: ${app.usePlayConsoleApi}")

        if (app.usePlayConsoleApi) {
            // ==========================================
            // METHOD 2: Play Console API (Advanced)
            // ==========================================
            try {
                Log.d("AppRepository", "[Method 2 - Step 2] Checking Google Play Developer API for $packageName")
                
                val jsonStr = app.serviceAccountKeyJson.trim()
                if (jsonStr.isBlank()) {
                    Log.w("AppRepository", "[Method 2 - Step 2a] Service account JSON is empty for $packageName. Will attempt fallback check.")
                } else {
                    val authResult = googleAuthManager.getAccessToken(jsonStr)
                    val apiResponse: Response<TrackResponse>? = if (authResult.isFailure) {
                        Log.e("AppRepository", "[Method 2 - Step 3b] Không lấy được access_token thật: ${authResult.exceptionOrNull()?.message}")
                        null
                    } else {
                        val accessToken = authResult.getOrThrow()
                        val authHeader = "Bearer $accessToken"
                        try {
                            Log.d("AppRepository", "[Method 2 - Step 4] createEdit cho $packageName")
                            val editResp = playConsoleApi.createEdit(authHeader, packageName)
                            Log.d("AppRepository", "[Method 2 - Step 4b] createEdit HTTP ${editResp.code()}, body=${editResp.body()}")

                            if (!editResp.isSuccessful || editResp.body() == null) {
                                when (editResp.code()) {
                                    403 -> Log.e("AppRepository", "403 — Service Account CHƯA được mời vào Play Console (Users and permissions), hoặc API chưa bật trong Cloud Console")
                                    404 -> Log.e("AppRepository", "404 — packageName không tồn tại hoặc SA không có quyền trên app này")
                                    else -> Log.e("AppRepository", "createEdit lỗi HTTP ${editResp.code()}, error=${editResp.errorBody()?.string()}")
                                }
                                null
                            } else {
                                val editId = editResp.body()!!.id
                                Log.d("AppRepository", "[Method 2 - Step 4c] editId=$editId")
                                val trackResp = playConsoleApi.getTrackInfo(authHeader, packageName, editId, "production")
                                Log.d("AppRepository", "[Method 2 - Step 4d] getTrackInfo HTTP ${trackResp.code()}")

                                // Dọn edit ngay sau khi đọc xong, vì đây là read-only check
                                runCatching { playConsoleApi.deleteEdit(authHeader, packageName, editId) }
                                    .onFailure { Log.w("AppRepository", "Không xóa được edit $editId (không nghiêm trọng)", it) }

                                trackResp
                            }
                        } catch (e: Exception) {
                            Log.e("AppRepository", "[Method 2 - Step 4 Error] Exception khi gọi Publisher API", e)
                            null
                        }
                    }

                    val newStatus: AppStatus
                    val newTrackStatus: String
                    var extractedVersion = app.submitVersion

                    if (apiResponse != null) {
                        Log.d("AppRepository", "[Method 2 - Step 5] API HTTP Code: ${apiResponse.code()}, isSuccessful: ${apiResponse.isSuccessful}")
                    } else {
                        Log.w("AppRepository", "[Method 2 - Step 5] API response was NULL")
                    }

                        if (apiResponse != null && apiResponse.isSuccessful) {
                            val trackData = apiResponse.body()
                            val release = trackData?.releases?.firstOrNull()
                            val releaseStatus = release?.status?.lowercase() ?: "completed"
                            val rawReleaseName = release?.name ?: ""
                            val rawVersionCodes = release?.versionCodes ?: emptyList()

                            Log.d("AppRepository", "[Method 2 - Step 6] Track Data Parsed -> trackId: ${trackData?.track}, releaseStatus: '$releaseStatus', releaseName: '$rawReleaseName', versionCodes: $rawVersionCodes")

                            extractedVersion = when {
                                rawReleaseName.isNotBlank() -> rawReleaseName
                                rawVersionCodes.isNotEmpty() -> rawVersionCodes.first().toString()
                                else -> app.submitVersion
                            }
                            Log.d("AppRepository", "[Method 2 - Step 7] Final Extracted Version: $extractedVersion")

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
                            Log.d("AppRepository", "[Method 2 - Step 6] API 404 -> App/Release not found in Console yet.")
                            newStatus = if (app.status == AppStatus.DRAFT) AppStatus.DRAFT else AppStatus.IN_REVIEW
                            newTrackStatus = "IN_REVIEW"
                        } else if (apiResponse != null && apiResponse.code() == 403) {
                            Log.w("AppRepository", "[Method 2 - Step 6] API 403 -> Permission denied or Service Account missing access.")
                            newStatus = AppStatus.REJECTED
                            newTrackStatus = "REJECTED_PERMISSION"
                        } else {
                            Log.d("AppRepository", "[Method 2 - Step 6] Fallback to Play Store Web Page check for $packageName")
                            val storeUrl = "https://play.google.com/store/apps/details?id=$packageName&hl=en&gl=${app.storeRegion.lowercase()}"
                            val request = Request.Builder()
                                .url(storeUrl)
                                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                                .build()

                            var isLiveOnStore = false
                            try {
                                okHttpClient.newCall(request).execute().use { resp ->
                                    Log.d("AppRepository", "[Method 2 - Web Fallback] HTTP ${resp.code} for $storeUrl")
                                    if (resp.code == 200) {
                                        val bodyStr = resp.body?.string() ?: ""
                                        isLiveOnStore = !bodyStr.contains("We're sorry, the requested URL was not found")
                                        
                                        // Attempt to parse actual app name from web page title
                                        val extractedName = parseAppNameFromHtml(bodyStr)
                                        if (extractedName != null && !extractedName.isNullByValue()) {
                                            Log.d("AppRepository", "[Method 2 - Web Fallback] Found Real App Name from Google Play: '$extractedName'")
                                            updatedApp = updatedApp.copy(friendlyName = extractedName)
                                        }

                                        val webVersion = parseVersionFromHtml(bodyStr)
                                        if (webVersion.isNotBlank()) {
                                            Log.d("AppRepository", "[Method 2 - Web Fallback] Found Version from Google Play: '$webVersion'")
                                            extractedVersion = webVersion
                                        }
                                    }
                                }
                            } catch (e: Exception) {
                                Log.e("AppRepository", "[Method 2 - Web Fallback Error]", e)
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

                        if (statusChanged || versionChanged || updatedApp.friendlyName != app.friendlyName) {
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
                                "Updated details via Google Play: ${updatedApp.friendlyName} (Version $extractedVersion)"
                            }
                            Log.d("AppRepository", "[Method 2 - Step 8] Recording timeline event: $message")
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
                }
            } catch (e: Exception) {
                Log.e("AppRepository", "[Method 2 - Exception] Play Console API check failed", e)
            }
        } else {
            // ==========================================
            // METHOD 1: Web Scraping (Basic)
            // ==========================================
            try {
                Log.d("AppRepository", "[Method 1 - Step 2] Scraping store URL for $packageName")
                val url = "https://play.google.com/store/apps/details?id=$packageName&hl=en&gl=${app.storeRegion.lowercase()}"
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .build()

                var isLiveOnStore = false
                var networkSuccess = false
                var extractedVersion = app.submitVersion

                try {
                    okHttpClient.newCall(request).execute().use { response ->
                        Log.d("AppRepository", "[Method 1 - Step 3] HTTP Code: ${response.code} for $packageName")
                        networkSuccess = true
                        if (response.code == 200) {
                            val bodyText = response.body?.string() ?: ""
                            isLiveOnStore = !bodyText.contains("We're sorry, the requested URL was not found")
                            Log.d("AppRepository", "[Method 1 - Step 4] isLiveOnStore = $isLiveOnStore")

                            // Parse official app title from HTML
                            val extractedName = parseAppNameFromHtml(bodyText)
                            if (extractedName != null && !extractedName.isNullByValue()) {
                                Log.d("AppRepository", "[Method 1 - Step 5] Extracted real Google Play App Title: '$extractedName'")
                                updatedApp = updatedApp.copy(friendlyName = extractedName)
                            }

                            val webVer = parseVersionFromHtml(bodyText)
                            if (webVer.isNotBlank()) {
                                Log.d("AppRepository", "[Method 1 - Step 6] Extracted Google Play Version: '$webVer'")
                                extractedVersion = webVer
                            }
                        } else {
                            isLiveOnStore = false
                        }
                    }
                } catch (e: Exception) {
                    Log.e("AppRepository", "[Method 1 - Error] Network error during scraping for $packageName", e)
                    networkSuccess = false
                }

                if (networkSuccess) {
                    if (isLiveOnStore) {
                        val oldStatus = app.status
                        val newStatus = AppStatus.LIVE
                        
                        updatedApp = updatedApp.copy(
                            status = newStatus,
                            currentVersion = extractedVersion,
                            productionTrackStatus = "LIVE",
                            productionTrackVersion = extractedVersion,
                            submitVersion = extractedVersion
                        )

                        val statusChanged = oldStatus != newStatus
                        val nameChanged = updatedApp.friendlyName != app.friendlyName

                        if (statusChanged || nameChanged) {
                            val message = if (statusChanged) {
                                "Status changed: ${oldStatus.displayName} ➔ LIVE (Detected via Google Play)"
                            } else {
                                "Updated App Name to '${updatedApp.friendlyName}' from Google Play Store"
                            }
                            Log.d("AppRepository", "[Method 1 - Step 7] Recording timeline event: $message")
                            insertTimelineEvent(
                                AppTimelineEvent(
                                    appPackageName = packageName,
                                    timestamp = System.currentTimeMillis(),
                                    eventType = "LIVE",
                                    message = message,
                                    version = extractedVersion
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
                            Log.d("AppRepository", "[Method 1 - Step 7] Recording status change: $message")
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
                Log.e("AppRepository", "[Method 1 - Exception] Web scraping check failed", e)
            }
        }

        Log.d("AppRepository", "[Step Final] Saving updated app details for $packageName: name='${updatedApp.friendlyName}', status=${updatedApp.status}, ver=${updatedApp.currentVersion}")
        appDao.insertApp(AppEntity.fromDomain(updatedApp))
        updatedApp
    }

    private fun parseAppNameFromHtml(html: String): String? {
        return try {
            val titleRegex = Regex("""<title>(.*?)\s*-\s*(Apps on Google Play|Các ứng dụng trên Google Play|Google Play)</title>""", RegexOption.IGNORE_CASE)
            val match = titleRegex.find(html)
            if (match != null && match.groupValues.size > 1) {
                match.groupValues[1].trim()
            } else {
                val h1Regex = Regex("""<h1[^>]*><span[^>]*>(.*?)</span></h1>""", RegexOption.IGNORE_CASE)
                h1Regex.find(html)?.groupValues?.get(1)?.trim()
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun parseVersionFromHtml(html: String): String {
        return try {
            val versionMatch = Regex("""["']softwareVersion["']:\s*["']([^"']+)["']""").find(html)
                ?: Regex("""Current Version</div><div><span[^>]*>([^<]+)</span>""").find(html)
            versionMatch?.groupValues?.get(1)?.trim() ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    private fun String?.isNullByValue(): Boolean {
        return this == null || this.isBlank() || this.contains("Google Play", ignoreCase = true)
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
