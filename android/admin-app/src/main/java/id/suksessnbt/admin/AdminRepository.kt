package id.suksessnbt.admin

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

private const val SUPABASE_URL = "https://yogtbxautvovqazmthwn.supabase.co"
private const val SUPABASE_PUBLISHABLE_KEY = "sb_publishable_zhQSwrhr7a0giRluqobR_Q_pFs-dbk7"

data class AdminSession(val accessToken: String, val refreshToken: String, val userId: String, val email: String)
class AdminApiException(val status: Int, message: String) : IOException(message)

class AdminRepository(context: Context) {
    private val preferences = EncryptedSharedPreferences.create(
        context.applicationContext,
        "snbt_admin_session",
        MasterKey.Builder(context.applicationContext).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()
    private val jsonType = "application/json; charset=utf-8".toMediaType()

    fun currentSession(): AdminSession? {
        val access = preferences.getString("access_token", null) ?: return null
        val refresh = preferences.getString("refresh_token", null) ?: return null
        val id = preferences.getString("user_id", null) ?: return null
        return AdminSession(access, refresh, id, preferences.getString("email", "") ?: "")
    }

    private fun saveSession(json: JSONObject): AdminSession? {
        val user = json.optJSONObject("user") ?: return null
        val access = json.optString("access_token")
        val refresh = json.optString("refresh_token")
        val id = user.optString("id")
        if (access.isBlank() || refresh.isBlank() || id.isBlank()) return null
        val session = AdminSession(access, refresh, id, user.optString("email"))
        preferences.edit()
            .putString("access_token", session.accessToken)
            .putString("refresh_token", session.refreshToken)
            .putString("user_id", session.userId)
            .putString("email", session.email)
            .apply()
        return session
    }

    private suspend fun request(path: String, method: String = "GET", body: JSONObject? = null, token: String? = currentSession()?.accessToken): String =
        withContext(Dispatchers.IO) {
            val builder = Request.Builder()
                .url("$SUPABASE_URL/$path")
                .header("apikey", SUPABASE_PUBLISHABLE_KEY)
                .header("Accept", "application/json")
            if (token != null) builder.header("Authorization", "Bearer $token")
            val requestBody = body?.toString()?.toRequestBody(jsonType)
            when (method) {
                "POST" -> builder.post(requestBody ?: "{}".toRequestBody(jsonType))
                "PATCH" -> builder.patch(requestBody ?: "{}".toRequestBody(jsonType))
                else -> builder.get()
            }
            client.newCall(builder.build()).execute().use { response ->
                val text = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val message = runCatching {
                        val error = JSONObject(text)
                        error.optString("msg").ifBlank {
                            error.optString("message").ifBlank { error.optString("error_description") }
                        }
                    }.getOrNull().orEmpty().ifBlank { "Layanan mengembalikan HTTP ${response.code}." }
                    throw AdminApiException(response.code, message)
                }
                text
            }
        }

    suspend fun signIn(email: String, password: String): AdminSession {
        val body = JSONObject().put("email", email.trim()).put("password", password)
        return saveSession(JSONObject(request("auth/v1/token?grant_type=password", "POST", body, token = null)))
            ?: throw IOException("Respons login tidak memuat sesi yang valid.")
    }

    private suspend fun refreshSession(): AdminSession {
        val refresh = preferences.getString("refresh_token", null) ?: throw IOException("Sesi admin berakhir. Silakan masuk kembali.")
        val body = JSONObject().put("refresh_token", refresh)
        return saveSession(JSONObject(request("auth/v1/token?grant_type=refresh_token", "POST", body, token = null)))
            ?: throw IOException("Sesi admin tidak dapat diperbarui.")
    }

    suspend fun callAdmin(action: String, page: Int = 1, extra: JSONObject = JSONObject()): JSONObject {
        fun payload(): JSONObject {
            val body = JSONObject().put("action", action).put("page", page)
            val keys = extra.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                body.put(key, extra.get(key))
            }
            return body
        }
        return try {
            JSONObject(request("functions/v1/admin-api", "POST", payload()))
        } catch (error: AdminApiException) {
            if (error.status != 401) throw error
            refreshSession()
            JSONObject(request("functions/v1/admin-api", "POST", payload()))
        }
    }

    suspend fun callDeviceFiles(action: String, extra: JSONObject = JSONObject()): JSONObject {
        fun payload(): JSONObject {
            val body = JSONObject().put("action", action)
            val keys = extra.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                body.put(key, extra.get(key))
            }
            return body
        }
        return try {
            JSONObject(request("functions/v1/device-files", "POST", payload()))
        } catch (error: AdminApiException) {
            if (error.status != 401) throw error
            refreshSession()
            JSONObject(request("functions/v1/device-files", "POST", payload()))
        }
    }

    suspend fun verifyAdmin(): JSONObject {
        val response = callAdmin("overview")
        if (response.has("error")) throw IOException(response.optString("error"))
        return response
    }

    suspend fun signOut() {
        val token = currentSession()?.accessToken
        if (token != null) runCatching { request("auth/v1/logout", "POST", JSONObject(), token) }
        clearSession()
    }

    fun clearSession() {
        preferences.edit().clear().apply()
    }

}
