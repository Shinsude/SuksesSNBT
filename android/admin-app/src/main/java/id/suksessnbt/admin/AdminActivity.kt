package id.suksessnbt.admin

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

private val AdminBlue = Color(0xFF2563EB)
private val AdminInk = Color(0xFF14213D)
private val AdminMuted = Color(0xFF64748B)
private val AdminPage = Color(0xFFF4F7FC)

class AdminActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        setContent { AdminApp(AdminRepository(applicationContext)) }
    }
}

private enum class AdminTab(val title: String, val action: String) {
    OVERVIEW("Ringkasan", "overview"),
    USERS("Pengguna", "users"),
    PROGRESS("Hasil", "progress"),
    CONTENT("Konten", "content-list"),
    AUDIT("Audit", "audit-logs")
}

@Composable
private fun AdminApp(repository: AdminRepository) {
    val scope = rememberCoroutineScope()
    var session by remember { mutableStateOf<AdminSession?>(null) }
    var sessionChecked by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf(AdminTab.OVERVIEW) }
    var page by remember { mutableIntStateOf(1) }
    var reload by remember { mutableIntStateOf(0) }
    var data by remember { mutableStateOf(JSONObject()) }
    var editingUserId by remember { mutableStateOf<String?>(null) }
    var editingName by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val existing = repository.currentSession()
        if (existing != null) {
            busy = true
            runCatching { repository.verifyAdmin() }
                .onSuccess { session = existing; data = it }
                .onFailure { error ->
                    repository.clearSession()
                    session = null
                    notice = error.message ?: "Sesi admin tidak dapat diverifikasi."
                }
            busy = false
        }
        sessionChecked = true
    }

    LaunchedEffect(session, tab, page, reload) {
        if (session != null) {
            busy = true
            runCatching { repository.callAdmin(tab.action, page) }
                .onSuccess { data = it; notice = "" }
                .onFailure { error ->
                    notice = error.message ?: "Data admin gagal dimuat."
                    if (error is AdminApiException && error.status == 403) {
                        repository.clearSession()
                        session = null
                        notice = "Akun ini tidak memiliki hak administrator."
                    }
                }
            busy = false
        }
    }

    MaterialTheme(colorScheme = lightColorScheme(
        primary = AdminBlue,
        background = AdminPage,
        surface = Color.White,
        onBackground = AdminInk,
        onSurface = AdminInk
    )) {
        if (session == null && !sessionChecked) {
            Box(Modifier.fillMaxSize().background(AdminPage), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (session == null) {
            AdminLoginScreen(
                email = email, onEmail = { email = it },
                password = password, onPassword = { password = it },
                busy = busy, notice = notice,
                onSignIn = {
                    if (email.isBlank() || password.isBlank()) {
                        notice = "Email dan kata sandi wajib diisi."
                    } else {
                        busy = true
                        notice = ""
                        scope.launch {
                            runCatching {
                                repository.signIn(email, password)
                                repository.verifyAdmin()
                            }.onSuccess { overview ->
                                session = repository.currentSession()
                                data = overview
                                tab = AdminTab.OVERVIEW
                                page = 1
                            }.onFailure { error ->
                                repository.clearSession()
                                session = null
                                notice = if (error is AdminApiException && error.status == 403) {
                                    "Akun berhasil dikenali, tetapi tidak memiliki peran administrator."
                                } else error.message ?: "Login admin gagal."
                            }
                            busy = false
                        }
                    }
                }
            )
        } else {
            Scaffold(
                containerColor = AdminPage,
                topBar = {
                    Column(Modifier.background(AdminInk).fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
                        Text("Sukses SNBT", color = Color.White.copy(alpha = .75f), fontSize = 12.sp)
                        Text("Admin Center", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text(session?.email.orEmpty(), color = Color.White.copy(alpha = .8f), fontSize = 12.sp)
                    }
                },
                bottomBar = {
                    NavigationBar(containerColor = Color.White) {
                        AdminTab.entries.forEach { item ->
                            NavigationBarItem(
                                selected = tab == item,
                                onClick = { tab = item; page = 1 },
                                icon = { Text(item.title.take(1), fontWeight = FontWeight.Bold) },
                                label = { Text(item.title, fontSize = 10.sp) }
                            )
                        }
                    }
                }
            ) { padding ->
                Column(
                    Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(tab.title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = AdminInk)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { reload++ }) { Text("Muat ulang") }
                            TextButton(onClick = {
                                scope.launch {
                                    repository.signOut()
                                    session = null
                                    password = ""
                                    notice = "Anda telah keluar."
                                }
                            }) { Text("Keluar", color = Color(0xFFB42318)) }
                        }
                    }
                    if (notice.isNotBlank()) {
                        Text(notice, color = Color(0xFFB42318), fontSize = 12.sp, modifier = Modifier.padding(vertical = 6.dp))
                    }
                    if (busy) {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                    }
                    when (tab) {
                        AdminTab.OVERVIEW -> OverviewContent(data)
                        AdminTab.USERS -> UsersContent(
                            data = data,
                            onToggle = { id, enabled ->
                                scope.launch {
                                    busy = true
                                    runCatching { repository.callAdmin("user-access-set", extra = JSONObject().put("user_id", id).put("enabled", enabled)) }
                                        .onSuccess { notice = if (enabled) "Akun diaktifkan." else "Akun dinonaktifkan."; reload++ }
                                        .onFailure { notice = it.message ?: "Perubahan akses gagal." }
                                    busy = false
                                }
                            },
                            onEdit = { id, name -> editingUserId = id; editingName = name }
                        )
                        AdminTab.PROGRESS -> ProgressContent(data)
                        AdminTab.CONTENT -> ContentContent(data)
                        AdminTab.AUDIT -> AuditContent(data)
                    }
                    if (tab == AdminTab.USERS || tab == AdminTab.PROGRESS || tab == AdminTab.AUDIT) {
                        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            TextButton(enabled = page > 1 && !busy, onClick = { page-- }) { Text("Sebelumnya") }
                            Text("Halaman $page", color = AdminMuted, fontSize = 12.sp)
                            TextButton(enabled = data.optBoolean("hasMore") && !busy, onClick = { page++ }) { Text("Berikutnya") }
                        }
                    }
                }
            }
        }
    }

    if (editingUserId != null) {
        AlertDialog(
            onDismissRequest = { editingUserId = null },
            title = { Text("Ubah nama peserta") },
            text = {
                OutlinedTextField(
                    value = editingName, onValueChange = { editingName = it },
                    label = { Text("Nama tampilan") }, singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val id = editingUserId ?: return@TextButton
                    scope.launch {
                        busy = true
                        runCatching {
                            repository.callAdmin("user-profile-save", extra = JSONObject()
                                .put("user_id", id).put("display_name", editingName.trim()))
                        }.onSuccess { notice = "Profil peserta diperbarui."; editingUserId = null; reload++ }
                            .onFailure { notice = it.message ?: "Profil gagal diperbarui." }
                        busy = false
                    }
                }, enabled = editingName.isNotBlank() && !busy) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { editingUserId = null }) { Text("Batal") } }
        )
    }
}

@Composable
private fun AdminLoginScreen(
    email: String, onEmail: (String) -> Unit,
    password: String, onPassword: (String) -> Unit,
    busy: Boolean, notice: String, onSignIn: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().background(AdminPage).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Sukses SNBT", color = AdminBlue, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Text("Admin Center", color = AdminInk, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Text("Masuk menggunakan akun administrator.", color = AdminMuted, fontSize = 13.sp)
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(email, onEmail, label = { Text("Email admin") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(password, onPassword, label = { Text("Kata sandi") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        if (notice.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(notice, color = Color(0xFFB42318), fontSize = 12.sp)
        }
        Spacer(Modifier.height(18.dp))
        Button(onClick = onSignIn, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
            Text(if (busy) "Memeriksa akses…" else "Masuk sebagai Admin")
        }
        Text("Hak administrator diverifikasi server melalui app_metadata.", color = AdminMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 16.dp))
    }
}

@Composable
private fun OverviewContent(data: JSONObject) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MetricCard("Akun terdaftar", data.optInt("userCount"))
        MetricCard("Aktivitas belajar", data.optInt("progressCount"))
        MetricCard("Rata-rata nilai", data.optDouble("averageScore", Double.NaN).let { if (it.isNaN()) "—" else it.toInt().toString() })
        MetricCard("Aktif 30 hari", data.optInt("activeLast30Days"))
        Text("Aktivitas terbaru", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        val recent = data.optJSONArray("recent") ?: JSONArray()
        for (index in 0 until recent.length()) {
            val row = recent.optJSONObject(index) ?: continue
            DataCard(
                row.optString("display_name").ifBlank { "Peserta" },
                row.optString("label"),
                "Nilai ${row.opt("score") ?: "—"} · ${row.optString("activity_type")}"
            )
        }
    }
}

@Composable
private fun UsersContent(data: JSONObject, onToggle: (String, Boolean) -> Unit, onEdit: (String, String) -> Unit) {
    val users = data.optJSONArray("users") ?: JSONArray()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("${users.length()} akun pada halaman ini", color = AdminMuted, fontSize = 12.sp)
        for (index in 0 until users.length()) {
            val user = users.optJSONObject(index) ?: continue
            val id = user.optString("id")
            val disabled = !user.isNull("banned_until") && user.optString("banned_until").isNotBlank()
            Column(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(14.dp)).padding(14.dp)) {
                Text(user.optString("display_name").ifBlank { "Tanpa nama" }, fontWeight = FontWeight.Bold)
                Text(user.optString("email"), color = AdminMuted, fontSize = 12.sp)
                Text(if (disabled) "Akses dinonaktifkan" else "Akses aktif", color = if (disabled) Color(0xFFB42318) else Color(0xFF15803D), fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { onEdit(id, user.optString("display_name")) }) { Text("Ubah nama") }
                    TextButton(enabled = !user.optBoolean("is_owner"), onClick = { onToggle(id, disabled) }) {
                        Text(if (disabled) "Aktifkan" else "Nonaktifkan")
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressContent(data: JSONObject) {
    val rows = data.optJSONArray("entries") ?: JSONArray()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Total ${data.optInt("total")} catatan hasil belajar", color = AdminMuted, fontSize = 12.sp)
        for (index in 0 until rows.length()) {
            val row = rows.optJSONObject(index) ?: continue
            DataCard(
                row.optString("display_name").ifBlank { "Peserta" },
                row.optString("label"),
                "Nilai ${row.opt("score") ?: "—"} · ${row.optInt("correct_count")}/${row.optInt("total_count")} benar · ${row.optString("activity_type")}"
            )
        }
    }
}

@Composable
private fun ContentContent(data: JSONObject) {
    val materials = data.optJSONArray("materials") ?: JSONArray()
    val banks = data.optJSONArray("banks") ?: JSONArray()
    val settings = data.optJSONArray("settings") ?: JSONArray()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Materi (${materials.length()})", fontWeight = FontWeight.Bold)
        for (i in 0 until materials.length()) {
            val item = materials.optJSONObject(i) ?: continue
            DataCard(item.optString("title"), item.optString("category"), "Status: ${item.optString("status")}")
        }
        Text("Bank soal (${banks.length()})", fontWeight = FontWeight.Bold)
        for (i in 0 until banks.length()) {
            val item = banks.optJSONObject(i) ?: continue
            val count = item.optJSONArray("questions")?.optJSONObject(0)?.optInt("count") ?: 0
            DataCard(item.optString("title"), item.optString("subject"), "Status: ${item.optString("status")} · $count soal")
        }
        Text("Pengaturan (${settings.length()})", fontWeight = FontWeight.Bold)
        for (i in 0 until settings.length()) {
            val item = settings.optJSONObject(i) ?: continue
            DataCard(item.optString("key"), item.optString("description"), item.opt("value")?.toString().orEmpty())
        }
        Text("Pengelolaan tulis lengkap tersedia di Website Admin.", color = AdminMuted, fontSize = 11.sp)
    }
}

@Composable
private fun AuditContent(data: JSONObject) {
    val logs = data.optJSONArray("logs") ?: JSONArray()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Total ${data.optInt("total")} catatan audit", color = AdminMuted, fontSize = 12.sp)
        for (index in 0 until logs.length()) {
            val row = logs.optJSONObject(index) ?: continue
            DataCard(
                row.optString("action"),
                row.optString("resource_type"),
                "${row.optString("created_at")} · ${row.optString("resource_id")}"
            )
        }
    }
}

@Composable
private fun MetricCard(label: String, value: Any) {
    Column(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(14.dp)).padding(16.dp)) {
        Text(label, color = AdminMuted, fontSize = 12.sp)
        Text(value.toString(), color = AdminInk, fontSize = 26.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DataCard(title: String, subtitle: String, detail: String) {
    Column(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(14.dp)).padding(14.dp)) {
        Text(title, fontWeight = FontWeight.SemiBold, color = AdminInk)
        if (subtitle.isNotBlank()) Text(subtitle, color = AdminMuted, fontSize = 12.sp)
        if (detail.isNotBlank()) Text(detail, color = AdminMuted, fontSize = 11.sp)
    }
}
