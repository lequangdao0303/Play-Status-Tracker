package com.example.data.remote

import com.squareup.moshi.JsonClass
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path

interface PlayConsoleApi {
    /**
     * Creates an edit session for the app in Google Play Console (Method 2 - Advanced)
     */
    @GET("androidpublisher/v3/applications/{packageName}/edits")
    suspend fun createEdit(
        @Header("Authorization") token: String,
        @Path("packageName") packageName: String
    ): Response<AppEditResponse>

    /**
     * Retrieves track information (e.g., 'production', 'alpha', 'internal')
     */
    @GET("androidpublisher/v3/applications/{packageName}/edits/{editId}/tracks/{track}")
    suspend fun getTrackInfo(
        @Header("Authorization") token: String,
        @Path("packageName") packageName: String,
        @Path("editId") editId: String,
        @Path("track") track: String
    ): Response<TrackResponse>
}

@JsonClass(generateAdapter = true)
data class AppEditResponse(
    val id: String = "",
    val expiryTimeSeconds: String = ""
)

@JsonClass(generateAdapter = true)
data class TrackResponse(
    val track: String = "",
    val releases: List<ReleaseResponse> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ReleaseResponse(
    val name: String = "", // e.g. "v2.1.0"
    val versionCodes: List<String> = emptyList(),
    val status: String = "" // e.g., "completed" (Live), "inProgress", "halted", "draft" (In Review/Draft)
)
