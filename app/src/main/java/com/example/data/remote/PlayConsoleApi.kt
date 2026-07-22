package com.example.data.remote

import com.squareup.moshi.JsonClass
import retrofit2.Response
import retrofit2.http.*

interface PlayConsoleApi {

    /**
     * BẮT BUỘC POST — Google Android Publisher API yêu cầu POST để tạo edit session.
     */
    @POST("androidpublisher/v3/applications/{packageName}/edits")
    suspend fun createEdit(
        @Header("Authorization") token: String,
        @Path("packageName") packageName: String
    ): Response<AppEditResponse>

    @GET("androidpublisher/v3/applications/{packageName}/edits/{editId}/tracks/{track}")
    suspend fun getTrackInfo(
        @Header("Authorization") token: String,
        @Path("packageName") packageName: String,
        @Path("editId") editId: String,
        @Path("track") track: String
    ): Response<TrackResponse>

    // Dọn edit sau khi đọc xong (read-only check)
    @DELETE("androidpublisher/v3/applications/{packageName}/edits/{editId}")
    suspend fun deleteEdit(
        @Header("Authorization") token: String,
        @Path("packageName") packageName: String,
        @Path("editId") editId: String
    ): Response<Unit>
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
    val name: String = "",
    val versionCodes: List<String> = emptyList(),
    val status: String = ""
)
