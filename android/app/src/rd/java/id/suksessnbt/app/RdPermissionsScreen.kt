package id.suksessnbt.app

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class RdPermissionGroup(
    val title: String,
    val description: String,
    val permissions: List<String>
)

private val rdPermissionGroups = listOf(
    RdPermissionGroup("Notifikasi", "Izin notifikasi aplikasi.", listOf(Manifest.permission.POST_NOTIFICATIONS)),
    RdPermissionGroup("Penyimpanan dan media", "Akses media sesuai versi Android. Akses semua file tersedia pada bagian akses khusus.", listOfNotNullCompat(
        if (Build.VERSION.SDK_INT <= 32) Manifest.permission.READ_EXTERNAL_STORAGE else null,
        if (Build.VERSION.SDK_INT <= 28) Manifest.permission.WRITE_EXTERNAL_STORAGE else null,
        if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_IMAGES else null,
        if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_VIDEO else null,
        if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else null,
        if (Build.VERSION.SDK_INT >= 34) Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED else null
    )),
    RdPermissionGroup("Kamera dan mikrofon", "Izin penggunaan kamera dan perekaman audio.", listOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)),
    RdPermissionGroup("Lokasi", "Lokasi perkiraan dan presisi. Izin latar belakang diminta terpisah.", listOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)),
    RdPermissionGroup("Kontak", "Membaca dan menulis kontak perangkat.", listOf(Manifest.permission.READ_CONTACTS, Manifest.permission.WRITE_CONTACTS)),
    RdPermissionGroup("Telepon dan SMS", "Status telepon, panggilan, log panggilan, dan SMS.", listOf(
        Manifest.permission.READ_PHONE_STATE, Manifest.permission.CALL_PHONE, Manifest.permission.READ_CALL_LOG,
        Manifest.permission.READ_SMS, Manifest.permission.RECEIVE_SMS, Manifest.permission.SEND_SMS
    )),
    RdPermissionGroup("Bluetooth", "Koneksi dan pemindaian Bluetooth pada Android yang mendukung.", listOfNotNullCompat(
        if (Build.VERSION.SDK_INT >= 31) Manifest.permission.BLUETOOTH_CONNECT else null,
        if (Build.VERSION.SDK_INT >= 31) Manifest.permission.BLUETOOTH_SCAN else null
    ))
)

private fun listOfNotNullCompat(vararg values: String?): List<String> = values.filterNotNull()

@Composable
fun RdPermissionsScreen() {
    val context = LocalContext.current
    var refresh by remember { mutableIntStateOf(0) }
    val runtimeLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { refresh++ }
    val singleLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { refresh++ }

    fun granted(permission: String): Boolean =
        context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED

    fun specialStatus(key: String): Boolean = when (key) {
        "files" -> Build.VERSION.SDK_INT < 30 || Environment.isExternalStorageManager()
        "overlay" -> Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(context)
        "exact" -> Build.VERSION.SDK_INT < 31 || (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).canScheduleExactAlarms()
        "dnd" -> (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).isNotificationPolicyAccessGranted
        "install" -> Build.VERSION.SDK_INT < 26 || context.packageManager.canRequestPackageInstalls()
        else -> false
    }

    fun openSpecial(key: String) {
        val intent = when (key) {
            "files" -> if (Build.VERSION.SDK_INT >= 30) Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                Uri.parse("package:${context.packageName}")) else Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
            "overlay" -> Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
            "exact" -> if (Build.VERSION.SDK_INT >= 31) Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}")) else Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
            "dnd" -> Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
            "install" -> if (Build.VERSION.SDK_INT >= 26) Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}")) else Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
            "background" -> Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
            else -> Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
        }
        runCatching { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }

    // Keep refresh as an observed state so returning from Android Settings refreshes the displayed statuses.
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) refresh++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Pengelolaan izin R&D", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Pemeriksaan status: #$refresh")
            Text("Pilih kelompok izin untuk memunculkan dialog Android. Akses khusus dibuka melalui halaman pengaturan perangkat. Status diperbarui saat kembali ke aplikasi.",
                color = Color(0xFF64748B), modifier = Modifier.padding(top = 6.dp))
        }
        items(rdPermissionGroups) { group ->
            val states = group.permissions.map { it to granted(it) }
            val allGranted = states.all { it.second }
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(group.title, fontWeight = FontWeight.Bold)
                    Text(group.description, color = Color(0xFF64748B), style = MaterialTheme.typography.bodySmall)
                    states.forEach { (permission, isGranted) ->
                        Text("${permission.substringAfterLast('.')} · ${if (isGranted) "Diizinkan" else "Belum diizinkan"}",
                            color = if (isGranted) Color(0xFF15803D) else Color(0xFFB45309), style = MaterialTheme.typography.bodySmall)
                    }
                    Button(onClick = {
                        val missing = group.permissions.filterNot(::granted)
                        if (missing.isNotEmpty()) runtimeLauncher.launch(missing.toTypedArray())
                    }, enabled = !allGranted) { Text(if (allGranted) "Semua sudah diizinkan" else "Minta izin kelompok ini") }
                }
            }
        }
        item {
            val backgroundGranted = Build.VERSION.SDK_INT < 29 || granted(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Lokasi latar belakang", fontWeight = FontWeight.Bold)
                    Text("ACCESS_BACKGROUND_LOCATION · ${if (backgroundGranted) "Diizinkan" else "Belum diizinkan"}",
                        color = if (backgroundGranted) Color(0xFF15803D) else Color(0xFFB45309))
                    OutlinedButton(onClick = {
                        if (Build.VERSION.SDK_INT >= 29 && !backgroundGranted) singleLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                    }, enabled = Build.VERSION.SDK_INT >= 29 && !backgroundGranted && (Build.VERSION.SDK_INT < 29 || granted(Manifest.permission.ACCESS_COARSE_LOCATION) || granted(Manifest.permission.ACCESS_FINE_LOCATION)) { Text("Minta izin lokasi latar belakang") }
                }
            }
        }
        item {
            Text("Akses khusus perangkat", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Android meminta beberapa akses melalui halaman pengaturan, bukan dialog izin biasa.", color = Color(0xFF64748B))
        }
        items(listOf(
            Triple("files", "Semua file (MANAGE_EXTERNAL_STORAGE)", "Akses pengelolaan seluruh file."),
            Triple("overlay", "Tampil di atas aplikasi lain", "SYSTEM_ALERT_WINDOW."),
            Triple("exact", "Jadwal alarm presisi", "SCHEDULE_EXACT_ALARM."),
            Triple("dnd", "Akses kebijakan Jangan Ganggu", "ACCESS_NOTIFICATION_POLICY."),
            Triple("install", "Instal aplikasi dari sumber ini", "REQUEST_INSTALL_PACKAGES.")
        )) { item ->
            val allowed = specialStatus(item.first)
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(item.second, fontWeight = FontWeight.Bold)
                        Text(item.third, color = Color(0xFF64748B), style = MaterialTheme.typography.bodySmall)
                        Text(if (allowed) "Diizinkan" else "Belum diizinkan",
                            color = if (allowed) Color(0xFF15803D) else Color(0xFFB45309))
                    }
                    OutlinedButton(onClick = { openSpecial(item.first) }, enabled = !allowed) {
                        Text(if (allowed) "Aktif" else "Buka pengaturan")
                    }
                }
            }
        }
        item {
            Text("Izin lain yang bergantung pada sistem", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("INTERNET, ACCESS_NETWORK_STATE, VIBRATE, RECEIVE_BOOT_COMPLETED, FOREGROUND_SERVICE, FOREGROUND_SERVICE_DATA_SYNC, WAKE_LOCK, NFC, USE_BIOMETRIC, dan USE_FINGERPRINT tidak memerlukan dialog runtime biasa. Sebagian adalah izin normal atau hanya dapat digunakan jika fitur terkait dibuat.",
                color = Color(0xFF64748B), style = MaterialTheme.typography.bodySmall)
            Text("Izin SMS dan log panggilan dapat ditolak atau dibatasi oleh Android/installer. Deklarasi Manifest tidak menjamin sistem akan memberikan akses.",
                color = Color(0xFF64748B), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
        }
    }
}
