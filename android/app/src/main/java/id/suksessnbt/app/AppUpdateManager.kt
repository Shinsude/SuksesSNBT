package id.suksessnbt.app

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.TimeUnit

data class AppUpdate(
    val version: String,
    val releaseUrl: String,
    val notes: String
)

object AppUpdateChecker {
    private const val RELEASE_API =
        "https://api.github.com/repos/Shinsude/SuksesSNBT/releases/latest"

    fun check(context: Context): AppUpdate? {
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL(RELEASE_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
                setRequestProperty("User-Agent", "SNBT-Learning-Center-Android")
            }
            if (connection.responseCode != HttpURLConnection.HTTP_OK) return null
            val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            if (json.optBoolean("draft", false) || json.optBoolean("prerelease", false)) return null
            val assets = json.optJSONArray("assets") ?: return null
            val hasApk = (0 until assets.length()).any { index ->
                assets.optJSONObject(index)?.optString("name")?.let { name ->
                name.startsWith("SuksesSNBT-v", ignoreCase = true) &&
                    name.endsWith(".apk", ignoreCase = true)
            } == true
            }
            if (!hasApk) return null
            val latest = json.optString("tag_name").removePrefix("v").removePrefix("V")
            val current = context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
            if (latest.isBlank() || compareVersions(latest, current) <= 0) return null
            AppUpdate(
                version = latest,
                releaseUrl = json.optString("html_url").ifBlank {
                    "https://github.com/Shinsude/SuksesSNBT/releases/latest"
                },
                notes = json.optString("body").take(1200)
            )
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    private fun compareVersions(first: String, second: String): Int {
        fun parts(value: String) = value.substringBefore('-').split('.')
            .map { it.toIntOrNull() ?: 0 }
        val a = parts(first)
        val b = parts(second)
        for (index in 0 until maxOf(a.size, b.size)) {
            val comparison = (a.getOrElse(index) { 0 }).compareTo(b.getOrElse(index) { 0 })
            if (comparison != 0) return comparison
        }
        return 0
    }
}

object UpdateNotifier {
    private const val CHANNEL_ID = "app_updates"
    private const val NOTIFICATION_ID = 4102
    private const val PREFS = "snbt_update_notifications"
    private const val LAST_NOTIFIED = "last_notified_version"

    fun schedule(context: Context) {
        val request = PeriodicWorkRequestBuilder<AppUpdateWorker>(12, TimeUnit.HOURS).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "snbt_periodic_update_check",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun show(context: Context, update: AppUpdate) {
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getString(LAST_NOTIFIED, null) == update.version) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Pembaruan aplikasi", NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = "Pemberitahuan saat versi baru SNBT Learning Center tersedia"
                }
            )
        }
        val openRelease = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            Intent(Intent.ACTION_VIEW, Uri.parse(update.releaseUrl)),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(context)
        })
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle("Pembaruan SNBT tersedia")
            .setContentText("Versi ${update.version} sudah tersedia. Ketuk untuk melihat pembaruan.")
            .setStyle(Notification.BigTextStyle().bigText("Versi ${update.version} sudah tersedia. Buka halaman rilis resmi untuk mengunduh APK terbaru."))
            .setContentIntent(openRelease)
            .setAutoCancel(true)
            .build()
        manager.notify(NOTIFICATION_ID, notification)
        prefs.edit().putString(LAST_NOTIFIED, update.version).apply()
    }
}

class AppUpdateWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val update = AppUpdateChecker.check(applicationContext)
        if (update != null) UpdateNotifier.show(applicationContext, update)
        Result.success()
    }
}
