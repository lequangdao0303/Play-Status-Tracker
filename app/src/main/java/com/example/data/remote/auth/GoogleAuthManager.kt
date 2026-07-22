package com.example.data.remote.auth

import android.util.Base64
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.security.KeyFactory
import java.security.PrivateKey
import java.security.Signature
import java.security.spec.PKCS8EncodedKeySpec

class GoogleAuthManager(
    private val okHttpClient: OkHttpClient
) {
    companion object {
        private const val TAG = "GoogleAuthManager"
        private const val SCOPE = "https://www.googleapis.com/auth/androidpublisher"
        private const val TOKEN_URI = "https://oauth2.googleapis.com/token"
    }

    @Volatile private var cachedToken: String? = null
    @Volatile private var cachedForEmail: String? = null
    @Volatile private var tokenExpiryAtMillis: Long = 0L

    /**
     * @param serviceAccountJson raw JSON string stored in app.serviceAccountKeyJson
     */
    suspend fun getAccessToken(serviceAccountJson: String): Result<String> = withContext(Dispatchers.IO) {
        val json = try {
            JSONObject(serviceAccountJson)
        } catch (e: Exception) {
            Log.e(TAG, "Service Account JSON không hợp lệ", e)
            return@withContext Result.failure(e)
        }

        val clientEmail = json.optString("client_email", "")
        val privateKeyPem = json.optString("private_key", "")

        if (clientEmail.isBlank() || privateKeyPem.isBlank()) {
            val e = Exception("Service Account JSON thiếu client_email hoặc private_key")
            Log.e(TAG, e.message ?: "")
            return@withContext Result.failure(e)
        }

        val now = System.currentTimeMillis()
        if (cachedToken != null && cachedForEmail == clientEmail && now < tokenExpiryAtMillis - 60_000) {
            Log.d(TAG, "Dùng lại access_token cached, còn hạn ${(tokenExpiryAtMillis - now) / 1000}s")
            return@withContext Result.success(cachedToken!!)
        }

        try {
            val jwt = buildSignedJwt(clientEmail, privateKeyPem)
            Log.d(TAG, "Đã tạo JWT assertion cho iss=$clientEmail")

            val formBody = FormBody.Builder()
                .add("grant_type", "urn:ietf:params:oauth:grant-type:jwt-bearer")
                .add("assertion", jwt)
                .build()

            val request = Request.Builder().url(TOKEN_URI).post(formBody).build()

            okHttpClient.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                Log.d(TAG, "Token exchange HTTP ${response.code}, body=$bodyStr")

                if (!response.isSuccessful) {
                    val errJson = runCatching { JSONObject(bodyStr) }.getOrNull()
                    val error = errJson?.optString("error") ?: "unknown_error"
                    val desc = errJson?.optString("error_description") ?: bodyStr
                    Log.e(TAG, "Đổi access_token thất bại: error=$error, desc=$desc")
                    return@withContext Result.failure(Exception("OAuth2 error [$error]: $desc"))
                }

                val respJson = JSONObject(bodyStr)
                val accessToken = respJson.getString("access_token")
                val expiresIn = respJson.optLong("expires_in", 3600L)

                cachedToken = accessToken
                cachedForEmail = clientEmail
                tokenExpiryAtMillis = System.currentTimeMillis() + expiresIn * 1000

                Log.d(TAG, "Lấy access_token thành công, hết hạn sau ${expiresIn}s")
                Result.success(accessToken)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception khi tạo JWT / đổi token", e)
            Result.failure(e)
        }
    }

    private fun buildSignedJwt(clientEmail: String, privateKeyPem: String): String {
        val nowSec = System.currentTimeMillis() / 1000
        val expSec = nowSec + 3600

        val header = JSONObject().apply {
            put("alg", "RS256"); put("typ", "JWT")
        }
        val claims = JSONObject().apply {
            put("iss", clientEmail)
            put("scope", SCOPE)
            put("aud", TOKEN_URI)
            put("iat", nowSec)
            put("exp", expSec)
        }

        val encHeader = b64Url(header.toString().toByteArray(Charsets.UTF_8))
        val encClaims = b64Url(claims.toString().toByteArray(Charsets.UTF_8))
        val signingInput = "$encHeader.$encClaims"

        val privateKey = parsePrivateKey(privateKeyPem)
        val sig = Signature.getInstance("SHA256withRSA").apply {
            initSign(privateKey)
            update(signingInput.toByteArray(Charsets.UTF_8))
        }.sign()

        return "$signingInput.${b64Url(sig)}"
    }

    private fun parsePrivateKey(pem: String): PrivateKey {
        val cleaned = pem
            .replace("-----BEGIN PRIVATE KEY-----", "")
            .replace("-----END PRIVATE KEY-----", "")
            .replace("\\n", "")
            .replace("\n", "")
            .replace("\r", "")
            .trim()
        val keyBytes = Base64.decode(cleaned, Base64.DEFAULT)
        return KeyFactory.getInstance("RSA").generatePrivate(PKCS8EncodedKeySpec(keyBytes))
    }

    private fun b64Url(bytes: ByteArray): String =
        Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
}
