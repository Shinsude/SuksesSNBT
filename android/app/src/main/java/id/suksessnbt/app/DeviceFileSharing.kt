package id.suksessnbt.app

import android.content.Context
import android.os.Build
import android.os.Environment
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.UUID
import java.util.concurrent.TimeUnit

@Composable
fun DeviceFileSharingScreen(repository: SnbtRepository) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val signedIn = repository.currentSession() != null
    var enabled by remember { mutableStateOf(repository.isDownloadSharingEnabled()) }
    var confirmEnable by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf(if (enabled) "Berbagi folder Download aktif." else "Berbagi file belum diaktifkan.") }
    var count by remember { mutableIntStateOf(0) }

    if (confirmEnable) {
        AlertDialog(
            onDismissRequest = { confirmEnable = false },
            title = { Text("Aktifkan berbagi PDF?") },
            text = { Text("Admin SNBT yang berwenang dapat melihat daftar nama dan informasi PDF di folder Download. Isi PDF hanya dikirim ketika Admin meminta pratinjau. File selain PDF dan folder lain tidak dibagikan. Anda dapat menonaktifkan fitur ini kapan saja.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmEnable = false
                    busy = true
                    scope.launch {
                        runCatching {
                            repository.setDownloadSharing(true)
                            DeviceFileSyncWorker.schedule(context)
                            count = repository.syncDownloadFolder()
                        }.onSuccess { message = "Berbagi aktif. $count PDF terdeteksi; sinkronisasi selesai." }
                            .onFailure { message = it.message ?: "Pengaturan berbagi gagal." }
                        busy = false
                        enabled = repository.isDownloadSharingEnabled()
                    }
                }) { Text("Setuju dan aktifkan") }
            },
            dismissButton = { TextButton(onClick = { confirmEnable = false }) { Text("Batal") } }
        )
    }

    LazyColumn(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text("Berbagi File Perangkat", style = MaterialTheme.typography.headlineSmall)
            Text("Bagikan hanya file PDF dari folder Download agar dapat diminta untuk dibaca melalui Dashboard Admin.", style = MaterialTheme.typography.bodyMedium)
        }
        item {
            Card {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text("Bagikan folder Download", style = MaterialTheme.typography.titleMedium)
                            Text(if (enabled) "Aktif — hanya daftar PDF dan PDF yang diminta" else "Nonaktif", style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(
                            checked = enabled,
                            onCheckedChange = { value ->
                                if (value) confirmEnable = true
                                else {
                                    busy = true
                                    scope.launch {
                                        runCatching {
                                            repository.setDownloadSharing(false)
                                            DeviceFileSyncWorker.cancel(context)
                                        }.onSuccess { message = "Berbagi file dinonaktifkan." }
                                            .onFailure { message = it.message ?: "Tidak dapat menonaktifkan berbagi." }
                                        enabled = repository.isDownloadSharingEnabled()
                                        busy = false
                                    }
                                }
                            },
                            enabled = !busy && signedIn
                        )
                    }
                    Text("Saat Admin meminta PDF, aplikasi mengirimkan salinan sementara ke server untuk ditampilkan. File tidak dibagikan ke publik.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item {
            Button(
                onClick = {
                    busy = true
                    scope.launch {
                        runCatching { count = repository.syncDownloadFolder() }
                            .onSuccess { message = "Sinkronisasi selesai. $count PDF terdaftar." }
                            .onFailure { message = it.message ?: "Sinkronisasi gagal." }
                        busy = false
                    }
                },
                enabled = enabled && !busy && signedIn,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                else Text("Sinkronkan folder Download sekarang")
            }
        }
        item {
            if (!signedIn) Text("Masuk ke akun peserta terlebih dahulu untuk mengaktifkan berbagi file.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
            Text("Batas PDF: 25 MB per file. Sinkronisasi otomatis berjalan saat perangkat online dan aplikasi memiliki sesi login yang valid.", style = MaterialTheme.typography.bodySmall)
        }
    }
}

class DeviceFileSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        return try {
            val repository = SnbtRepository(applicationContext)
            if (repository.isDownloadSharingEnabled()) repository.syncDownloadFolder()
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    companion object {
        private const val UNIQUE_NAME = "snbt-device-download-pdf-sync"
        fun schedule(context: Context) {
            val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            val work = PeriodicWorkRequestBuilder<DeviceFileSyncWorker>(15, TimeUnit.MINUTES)
                .setConstraints(constraints).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_NAME, ExistingPeriodicWorkPolicy.UPDATE, work
            )
        }
        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_NAME)
        }
    }
}
