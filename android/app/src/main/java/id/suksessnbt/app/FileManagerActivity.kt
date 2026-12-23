package id.suksessnbt.app

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.io.File
import java.text.DateFormat
import java.util.Date
import java.util.Locale

class FileManagerActivity : ComponentActivity() {
    private var access by mutableStateOf(false)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        access = allowed()
        setContent { MaterialTheme { StorageBrowser(access, { openAccessSettings() }, { finish() }) } }
    }
    override fun onResume() { super.onResume(); access = allowed() }
    private fun allowed() = Build.VERSION.SDK_INT < 30 || Environment.isExternalStorageManager()
    private fun openAccessSettings() {
        if (Build.VERSION.SDK_INT < 30) return
        val app = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:$packageName"))
        val all = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
        try { startActivity(if (app.resolveActivity(packageManager) != null) app else all) }
        catch (_: Exception) { try { startActivity(all) } catch (_: Exception) {
            Toast.makeText(this, "Pengaturan akses file tidak tersedia.", Toast.LENGTH_LONG).show()
        } }
    }
}

@Composable
private fun StorageBrowser(access: Boolean, requestAccess: () -> Unit, back: () -> Unit) {
    val context = LocalContext.current
    val root = remember { Environment.getExternalStorageDirectory().canonicalFile }
    var folder by remember { mutableStateOf(root) }
    var files by remember { mutableStateOf<List<File>>(emptyList()) }
    var search by remember { mutableStateOf("") }
    var revision by remember { mutableIntStateOf(0) }
    var dialog by remember { mutableStateOf("") }
    var chosen by remember { mutableStateOf<File?>(null) }
    var name by remember { mutableStateOf("") }
    var preview by remember { mutableStateOf<String?>(null) }
    var previewName by remember { mutableStateOf("") }

    fun inside(file: File) = runCatching {
        val path = file.canonicalPath
        path == root.path || path.startsWith(root.path + File.separator)
    }.getOrDefault(false)

    LaunchedEffect(folder, revision, access) {
        files = if (!access) emptyList() else runCatching {
            folder.listFiles()?.filter { it.canRead() }?.sortedWith(
                compareBy<File> { !it.isDirectory }.thenBy { it.name.lowercase(Locale.ROOT) }
            ) ?: emptyList()
        }.getOrDefault(emptyList())
    }

    Scaffold(topBar = {
        Column(Modifier.fillMaxWidth().padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = back) { Text("Kembali") }
                Text("Penyimpanan internal", fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { revision++ }) { Text("Refresh") }
            }
            if (access) {
                Text(folder.absolutePath, style = MaterialTheme.typography.labelSmall)
                OutlinedTextField(search, { search = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("Cari dalam folder") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { folder = folder.parentFile ?: root }, enabled = folder != root) { Text("Ke atas") }
                    Button(onClick = { name = ""; dialog = "create" }) { Text("Buat folder") }
                }
            }
        }
    }) { padding ->
        if (!access) {
            Column(Modifier.fillMaxSize().padding(padding).padding(24.dp), verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Akses semua file belum aktif", fontWeight = FontWeight.Bold)
                Text("Aktifkan MANAGE_EXTERNAL_STORAGE di Pengaturan Android untuk melihat isi penyimpanan.")
                Button(onClick = requestAccess) { Text("Buka pengaturan") }
            }
        } else {
            val visible = files.filter { it.name.contains(search, true) }
            LazyColumn(Modifier.fillMaxSize().padding(padding)) {
                item { Text(visible.size.toString() + " item", Modifier.padding(12.dp), style = MaterialTheme.typography.labelMedium) }
                items(visible, key = { it.absolutePath }) { file ->
                    Row(Modifier.fillMaxWidth().clickable {
                        if (file.isDirectory && inside(file)) {
                            folder = file.canonicalFile
                        } else if (file.isFile && inside(file) &&
                            file.extension.lowercase() in setOf("txt", "md", "json", "csv", "xml", "log")
                        ) {
                            previewName = file.name
                            preview = runCatching {
                                file.inputStream().bufferedReader().use { it.readText().take(100000) }
                            }.getOrElse { "Gagal membaca file: " + it.message }
                        } else {
                            Toast.makeText(context, "Akses file di luar penyimpanan utama dibatasi.", Toast.LENGTH_LONG).show()
                        }
                    }.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(if (file.isDirectory) "📁" else "📄")
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(file.name, fontWeight = FontWeight.Medium, maxLines = 1)
                            Text(if (file.isDirectory) "Folder" else bytes(file.length()) + " · " +
                                DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(file.lastModified())),
                                style = MaterialTheme.typography.labelSmall)
                        }
                        TextButton(onClick = { chosen = file; name = file.name; dialog = "rename" }) { Text("Nama") }
                        TextButton(onClick = { chosen = file; dialog = "delete" }) { Text("Hapus") }
                    }
                    HorizontalDivider()
                }
            }
        }
    }

    if (dialog == "create" || dialog == "rename") AlertDialog(
        onDismissRequest = { dialog = "" },
        title = { Text(if (dialog == "create") "Buat folder" else "Ganti nama") },
        text = { OutlinedTextField(name, { name = it }, singleLine = true, label = { Text("Nama") }) },
        confirmButton = { TextButton(onClick = {
            val clean = name.trim()
            if (clean.isNotBlank() && clean != "." && clean != ".." && !clean.contains("/") && !clean.contains("\\")) {
                if (dialog == "create") {
                    val target = File(folder, clean)
                    if (!target.exists() && target.mkdir()) revision++ else Toast.makeText(context, "Gagal membuat folder.", Toast.LENGTH_SHORT).show()
                } else chosen?.let { old ->
                    if (inside(old) && !File(old.parentFile, clean).exists() && old.renameTo(File(old.parentFile, clean))) revision++
                    else Toast.makeText(context, "Gagal mengganti nama.", Toast.LENGTH_SHORT).show()
                }
            }
            dialog = ""
        }) { Text("Simpan") } },
        dismissButton = { TextButton(onClick = { dialog = "" }) { Text("Batal") } }
    )
    if (dialog == "delete") AlertDialog(
        onDismissRequest = { dialog = "" },
        title = { Text("Hapus item?") },
        text = { Text("Folder hanya dapat dihapus jika kosong. Tindakan ini tidak dapat dibatalkan.") },
        confirmButton = { TextButton(onClick = {
            chosen?.let { if (inside(it) && it.delete()) revision++ else Toast.makeText(context, "Gagal menghapus file/folder.", Toast.LENGTH_LONG).show() }
            dialog = ""
        }) { Text("Hapus") } },
        dismissButton = { TextButton(onClick = { dialog = "" }) { Text("Batal") } }
    )
    if (preview != null) AlertDialog(
        onDismissRequest = { preview = null },
        title = { Text(previewName) },
        text = { Text(preview ?: "", style = MaterialTheme.typography.bodySmall) },
        confirmButton = { TextButton(onClick = { preview = null }) { Text("Tutup") } }
    )
}

private fun bytes(size: Long): String {
    if (size < 1024) return "$size B"
    val units = listOf("KB", "MB", "GB", "TB")
    var amount = size.toDouble()
    var index = -1
    do { amount /= 1024.0; index++ } while (amount >= 1024 && index < units.lastIndex)
    return String.format(Locale.ROOT, "%.1f %s", amount, units[index])
}
