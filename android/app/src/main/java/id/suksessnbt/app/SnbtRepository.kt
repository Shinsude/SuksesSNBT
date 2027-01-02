package id.suksessnbt.app

import android.content.Context
import android.os.Environment
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import androidx.room.Room
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.io.File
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
data class AttemptResult(val score: Int, val correct: Int, val wrong: Int, val blank: Int, val total: Int)
data class ProgressEntry(
    val clientId: String, val type: String, val label: String, val score: Int,
    val correct: Int, val wrong: Int, val blank: Int, val total: Int, val completedAt: Long
)

class SnbtRepository(context: Context) {
    private val appContext = context.applicationContext
    private val database = SnbtDatabase.get(appContext)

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
        if (isDownloadSharingEnabled()) runCatching { setDownloadSharing(false) }
        DeviceFileSyncWorker.cancel(appContext)
        val token = currentSession()?.accessToken
        if (token != null) runCatching { request("auth/v1/logout", "POST", "{}", token) }
        preferences.edit().remove("access_token").remove("refresh_token").remove("user_id").remove("email").apply()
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
        val ownerKey = currentSession()?.userId ?: "guest"
        if (ownerKey == "guest") {
            return database.progressRecords().latest(ownerKey).map { it.toProgressEntry() }
        }
        return runCatching {
            refreshNativeSession()
            val path = "rest/v1/progress_entries?select=client_id,activity_type,label,score,correct_count,wrong_count,blank_count,total_count,completed_at&order=completed_at.desc&limit=50"
            val array = JSONArray(request(path))
            val entries = (0 until array.length()).map { i ->
                val row = array.getJSONObject(i)
                ProgressEntry(row.optString("client_id"), row.optString("activity_type"), row.optString("label"),
                    row.optInt("score"), row.optInt("correct_count"), row.optInt("wrong_count"),
                    row.optInt("blank_count"), row.optInt("total_count"), parseTimestamp(row.optString("completed_at")))
            }
            database.progressRecords().replaceOwner(
                ownerKey,
                entries.map { it.toEntity(ownerKey) }
            )
            entries
        }.getOrElse {
            database.progressRecords().latest(ownerKey).map { it.toProgressEntry() }
        }
    }

    suspend fun cacheLocalProgress(entry: ProgressEntry) {
        val ownerKey = currentSession()?.userId ?: "guest"
        database.progressRecords().upsert(entry.toEntity(ownerKey))
    }

    private fun parseTimestamp(value: String): Long {
        val patterns = listOf("yyyy-MM-dd'T'HH:mm:ss.SSSX", "yyyy-MM-dd'T'HH:mm:ssX")
        for (pattern in patterns) {
            val parsed = runCatching {
                SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }.parse(value)?.time
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return System.currentTimeMillis()
    }

    fun isDownloadSharingEnabled(): Boolean = preferences.getBoolean("download_pdf_sharing_enabled", false)

    private suspend fun refreshNativeSession() {
        val refresh = preferences.getString("refresh_token", null) ?: throw IOException("Silakan masuk kembali.")
        val payload = JSONObject().put("refresh_token", refresh)
        val refreshed = storeSession(JSONObject(request("auth/v1/token?grant_type=refresh_token", "POST", payload.toString(), token = null)))
        if (refreshed == null) throw IOException("Sesi login kedaluwarsa. Silakan masuk kembali.")
    }

    suspend fun setDownloadSharing(enabled: Boolean) {
        refreshNativeSession()
        val payload = JSONObject().put("action", "consent-update").put("enabled", enabled)
        JSONObject(request("functions/v1/device-files", "POST", payload.toString()))
        preferences.edit().putBoolean("download_pdf_sharing_enabled", enabled).apply()
    }

    suspend fun syncDownloadFolder(): Int {
        if (!isDownloadSharingEnabled()) throw IOException("Aktifkan berbagi folder Download terlebih dahulu.")
        refreshNativeSession()
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R && !Environment.isExternalStorageManager()) {
            throw IOException("Aktifkan izin Akses semua file di Pengaturan Android.")
        }
        val root = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val rootCanonical = root.canonicalFile
        val found = mutableListOf<File>()
        fun scan(folder: File, depth: Int) {
            if (depth > 6 || found.size >= 500) return
            folder.listFiles()?.forEach { child ->
                if (found.size >= 500) return
                val canonical = runCatching { child.canonicalFile }.getOrNull() ?: return@forEach
                if (canonical.path != rootCanonical.path && !canonical.path.startsWith(rootCanonical.path + File.separator)) return@forEach
                if (child.isDirectory) scan(child, depth + 1)
                else if (child.isFile && child.extension.equals("pdf", true) && child.length() <= 25L * 1024 * 1024) found.add(child)
            }
        }
        if (root.exists() && root.isDirectory) scan(root, 0)
        val deviceId = preferences.getString("device_file_device_id", null) ?: UUID.randomUUID().toString().also {
            preferences.edit().putString("device_file_device_id", it).apply()
        }
        val files = JSONArray()
        found.forEach { file ->
            val relative = "Download/" + file.canonicalFile.relativeTo(rootCanonical).path.replace(File.separatorChar, '/')
            files.put(JSONObject()
                .put("relative_path", relative)
                .put("display_name", file.name)
                .put("size_bytes", file.length())
                .put("modified_at", SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }.format(Date(file.lastModified()))))
        }
        val stat = android.os.StatFs(Environment.getExternalStorageDirectory().absolutePath)
        val version = runCatching {
            appContext.packageManager.getPackageInfo(appContext.packageName, 0).versionName ?: ""
        }.getOrDefault("")
        val indexPayload = JSONObject()
            .put("action", "device-sync")
            .put("device_id", deviceId)
            .put("device_label", android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL)
            .put("app_version", version)
            .put("total_bytes", stat.totalBytes)
            .put("free_bytes", stat.availableBytes)
            .put("files", files)
        val indexResult = JSONObject(request("functions/v1/device-files", "POST", indexPayload.toString()))
        val indexed = indexResult.optInt("indexed", 0)

        val pendingResult = JSONObject(request(
            "functions/v1/device-files", "POST",
            JSONObject().put("action", "pending-requests").toString()
        ))
        val requests = pendingResult.optJSONArray("requests") ?: JSONArray()
        for (i in 0 until requests.length()) {
            val item = requests.getJSONObject(i)
            val requestId = item.optString("id")
            val relative = item.optString("relative_path")
            if (!relative.startsWith("Download/") || relative.split('/').any { it == "." || it == ".." }) continue
            val file = File(rootCanonical, relative.removePrefix("Download/"))
            val canonical = runCatching { file.canonicalFile }.getOrNull() ?: continue
            if (!canonical.path.startsWith(rootCanonical.path + File.separator) || !canonical.isFile ||
                !canonical.extension.equals("pdf", true) || canonical.length() > 25L * 1024 * 1024) continue
            val accessToken = currentSession()?.accessToken ?: throw IOException("Sesi login berakhir.")
            val uploadRequest = Request.Builder().url("$SUPABASE_URL/functions/v1/device-files")
                .header("apikey", SUPABASE_PUBLISHABLE_KEY)
                .header("Authorization", "Bearer " + accessToken)
                .header("x-snbt-action", "upload-pdf")
                .header("x-snbt-request-id", requestId)
                .post(canonical.asRequestBody("application/pdf".toMediaType()))
                .build()
            client.newCall(uploadRequest).execute().use { response ->
                if (!response.isSuccessful) throw IOException("Pengiriman PDF gagal (HTTP " + response.code + ").")
            }
        }
        return indexed
    }

    suspend fun fetchPublishedQuestions(): List<Question> {
        val array = JSONArray(request("rest/v1/rpc/get_published_questions", "POST", "{}"))
        return (0 until array.length()).map { index ->
            val row = array.getJSONObject(index)
            val options = row.optJSONArray("options") ?: JSONArray()
            Question(
                id = row.optString("id"),
                subtest = row.optString("subject"),
                topic = row.optString("bank_title").ifBlank { row.optString("difficulty") },
                difficulty = row.optString("difficulty"),
                question = row.optString("prompt"),
                options = (0 until options.length()).map { options.getString(it).replace(Regex("^[A-E]\\.\\s*"), "") },
                answer = "",
                explanation = ""
            )
        }
    }

    suspend fun submitAttempt(
        clientId: String,
        activityType: String,
        questions: List<Question>,
        answers: Map<String, String>,
        label: String
    ): AttemptResult {
        refreshNativeSession()
        val questionIds = JSONArray()
        questions.forEach { question -> questionIds.put(question.id) }
        val answerPayload = JSONObject()
        answers.forEach { (questionId, answer) -> answerPayload.put(questionId, answer) }
        val payload = JSONObject()
            .put("p_client_id", clientId)
            .put("p_activity_type", activityType)
            .put("p_question_ids", questionIds)
            .put("p_answers", answerPayload)
            .put("p_label", label)
        val result = JSONObject(request("rest/v1/rpc/submit_attempt", "POST", payload.toString()))
        return AttemptResult(
            score = result.optInt("score"),
            correct = result.optInt("correct"),
            wrong = result.optInt("wrong"),
            blank = result.optInt("blank"),
            total = result.optInt("total")
        )
    }

}
