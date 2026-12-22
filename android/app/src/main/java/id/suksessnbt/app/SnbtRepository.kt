package id.suksessnbt.app

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import java.util.concurrent.TimeUnit

private const val SUPABASE_URL = "https://yogtbxautvovqazmthwn.supabase.co"
private const val SUPABASE_PUBLISHABLE_KEY = "sb_publishable_zhQSwrhr7a0giRluqobR_Q_pFs-dbk7"

data class NativeSession(val accessToken: String, val refreshToken: String, val userId: String, val email: String)
data class PublishedMaterial(val id: String, val title: String, val description: String, val category: String, val content: String)
data class ProgressEntry(
    val clientId: String, val type: String, val label: String, val score: Int,
    val correct: Int, val wrong: Int, val blank: Int, val total: Int, val completedAt: Long
)

class SnbtRepository(context: Context) {
    private val appContext = context.applicationContext

    fun loadQuestionBank(): List<Question> = QuestionBank.load(appContext)
    private val preferences = EncryptedSharedPreferences.create(
        context,
        "snbt_native_session",
        MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS).readTimeout(20, TimeUnit.SECONDS).build()
    private val jsonType = "application/json; charset=utf-8".toMediaType()

    fun currentSession(): NativeSession? {
        val token = preferences.getString("access_token", null) ?: return null
        val refresh = preferences.getString("refresh_token", null) ?: return null
        val user = preferences.getString("user_id", null) ?: return null
        return NativeSession(token, refresh, user, preferences.getString("email", "") ?: "")
    }

    private fun storeSession(payload: JSONObject): NativeSession? {
        val user = payload.optJSONObject("user") ?: return null
        val token = payload.optString("access_token")
        val refresh = payload.optString("refresh_token")
        if (token.isBlank() || refresh.isBlank()) return null
        val email = user.optString("email")
        preferences.edit().putString("access_token", token).putString("refresh_token", refresh)
            .putString("user_id", user.optString("id")).putString("email", email).apply()
        return NativeSession(token, refresh, user.optString("id"), email)
    }

    private suspend fun request(
        path: String,
        method: String = "GET",
        body: String? = null,
        token: String? = currentSession()?.accessToken,
        extraHeaders: Map<String, String> = emptyMap()
    ): String = withContext(Dispatchers.IO) {
        val builder = Request.Builder().url("$SUPABASE_URL/$path")
            .header("apikey", SUPABASE_PUBLISHABLE_KEY)
            .header("Accept", "application/json")
        if (token != null) builder.header("Authorization", "Bearer $token")
        extraHeaders.forEach { (key, value) -> builder.header(key, value) }
        val requestBody = body?.toRequestBody(jsonType)
        when (method) {
            "POST" -> builder.post(requestBody ?: "{}".toRequestBody(jsonType))
            "PATCH" -> builder.patch(requestBody ?: "{}".toRequestBody(jsonType))
            "DELETE" -> builder.delete(requestBody)
            else -> builder.get()
        }
        client.newCall(builder.build()).execute().use { response ->
            val text = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val message = runCatching {
                    val error = JSONObject(text)
                    error.optString("msg").ifBlank { error.optString("message").ifBlank { error.optString("error_description") } }
                }.getOrNull()
                throw IOException(message?.takeIf { it.isNotBlank() } ?: "Layanan mengembalikan HTTP " + response.code + ".")
            }
            text
        }
    }

    suspend fun signIn(email: String, password: String): NativeSession {
        val payload = JSONObject().put("email", email).put("password", password)
        return storeSession(JSONObject(request("auth/v1/token?grant_type=password", "POST", payload.toString(), token = null)))
            ?: throw IOException("Respons login tidak memuat sesi yang valid.")
    }

    suspend fun signUp(name: String, email: String, password: String): NativeSession? {
        val payload = JSONObject().put("email", email).put("password", password)
            .put("data", JSONObject().put("display_name", name))
        return storeSession(JSONObject(request("auth/v1/signup", "POST", payload.toString(), token = null)))
    }

    suspend fun signOut() {
        val token = currentSession()?.accessToken
        if (token != null) runCatching { request("auth/v1/logout", "POST", "{}", token) }
        preferences.edit().clear().apply()
    }

    suspend fun fetchMaterials(): List<PublishedMaterial> {
        val path = "rest/v1/learning_materials?select=id,title,description,category,content&status=eq.published&order=sort_order.asc,updated_at.desc"
        val array = JSONArray(request(path))
        return (0 until array.length()).map { i ->
            val row = array.getJSONObject(i)
            PublishedMaterial(row.optString("id"), row.optString("title"), row.optString("description"), row.optString("category"), row.optString("content"))
        }
    }

    suspend fun fetchProgress(): List<ProgressEntry> {
        val path = "rest/v1/progress_entries?select=client_id,activity_type,label,score,correct_count,wrong_count,blank_count,total_count,completed_at&order=completed_at.desc&limit=50"
        val array = JSONArray(request(path))
        return (0 until array.length()).map { i ->
            val row = array.getJSONObject(i)
            ProgressEntry(row.optString("client_id"), row.optString("activity_type"), row.optString("label"),
                row.optInt("score"), row.optInt("correct_count"), row.optInt("wrong_count"),
                row.optInt("blank_count"), row.optInt("total_count"), 0L)
        }
    }

    suspend fun saveProgress(entry: ProgressEntry) {
        val session = currentSession() ?: throw IOException("Masuk diperlukan untuk menyimpan progres.")
        val timestamp = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date())
        val payload = JSONObject()
            .put("user_id", session.userId)
            .put("client_id", UUID.randomUUID().toString())
            .put("activity_type", entry.type)
            .put("label", entry.label)
            .put("score", entry.score)
            .put("correct_count", entry.correct)
            .put("wrong_count", entry.wrong)
            .put("blank_count", entry.blank)
            .put("total_count", entry.total)
            .put("completed_at", timestamp)
            .put("details", JSONObject())
        val rows = JSONArray().put(payload)
        request(
            "rest/v1/progress_entries?on_conflict=user_id,client_id",
            "POST",
            rows.toString(),
            extraHeaders = mapOf("Prefer" to "resolution=merge-duplicates,return=minimal")
        )
    }
}
