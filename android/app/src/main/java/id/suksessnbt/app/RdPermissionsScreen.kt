package id.suksessnbt.app

import android.Manifest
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun RdPermissionsScreen() {
    val context = LocalContext.current
    var refresh by remember { mutableIntStateOf(0) }
    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { refresh++ }

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) refresh++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val allFilesGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.R ||
        Environment.isExternalStorageManager()
    val notificationsRequired = Build.VERSION.SDK_INT >= 33
    val notificationsGranted = !notificationsRequired ||
        context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Izin aplikasi", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Aplikasi hanya meminta izin yang digunakan oleh fitur SNBT. Status diperbarui saat kembali dari Pengaturan Android.",
                style = MaterialTheme.typography.bodyMedium
            )
            Text("Pemeriksaan status: #$refresh", style = MaterialTheme.typography.labelSmall)
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Akses file dan folder Download", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "MANAGE_EXTERNAL_STORAGE diperlukan untuk pengelola file dan fitur berbagi PDF folder Download. Akses ini luas; aktifkan hanya jika Anda menggunakan fitur tersebut.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(if (allFilesGranted) "Status: Diizinkan" else "Status: Belum diizinkan")
                    OutlinedButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                val appSettings = Intent(
                                    Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                                    Uri.parse("package:${context.packageName}")
                                )
                                runCatching { context.startActivity(appSettings) }.onFailure {
                                    runCatching {
                                        context.startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
                                    }
                                }
                            }
                        },
                        enabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !allFilesGranted
                    ) {
                        Text(if (allFilesGranted) "Akses aktif" else "Buka pengaturan akses file")
                    }
                }
            }
        }
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Notifikasi pembaruan", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Izin notifikasi digunakan untuk memberi tahu saat pembaruan aplikasi tersedia.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(if (notificationsGranted) "Status: Diizinkan atau tidak diperlukan" else "Status: Belum diizinkan")
                    Button(
                        onClick = {
                            if (notificationsRequired && !notificationsGranted) {
                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                        enabled = notificationsRequired && !notificationsGranted
                    ) {
                        Text(if (notificationsGranted) "Sudah tersedia" else "Izinkan notifikasi")
                    }
                }
            }
        }
    }
}
