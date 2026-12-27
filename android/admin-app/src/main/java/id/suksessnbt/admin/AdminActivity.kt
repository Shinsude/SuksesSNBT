package id.suksessnbt.admin

import android.os.Bundle
import android.net.Uri
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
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
    AUDIT("Audit", "audit-logs"),
    DEVICE_FILES("File", "admin-list-participants")
}

@Composable
private fun AdminApp(repository: AdminRepository) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var exportContent by remember { mutableStateOf("") }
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
    var editor by remember { mutableStateOf<AdminContentDraft?>(null) }
    var deleteTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    var selectedBankId by remember { mutableStateOf("") }
    var selectedQuestions by remember { mutableStateOf(JSONArray()) }
    var selectedUserDetail by remember { mutableStateOf<JSONObject?>(null) }
    var deviceParticipants by remember { mutableStateOf(JSONArray()) }
    var deviceFiles by remember { mutableStateOf(JSONArray()) }
    var selectedDeviceUserId by remember { mutableStateOf("") }
    var deviceRequestId by remember { mutableStateOf("") }
    var deviceRequestStatus by remember { mutableStateOf("") }
    var deviceRequestName by remember { mutableStateOf("") }
    var devicePollJob by remember { mutableStateOf<Job?>(null) }
    val importQuestionsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null && selectedBankId.isNotBlank()) {
            scope.launch {
                busy = true
                runCatching {
                    val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: throw IllegalStateException("File tidak dapat dibaca.")
                    val questions = JSONArray(raw)
                    if (questions.length() !in 1..200) throw IllegalArgumentException("File harus berisi 1–200 soal.")
                    val parsed = (0 until questions.length()).map { index ->
                        val item = questions.optJSONObject(index) ?: throw IllegalArgumentException("Soal ke-${index + 1} harus berupa objek JSON.")
                        val prompt = item.optString("prompt").trim()
                        val options = item.optJSONArray("options") ?: throw IllegalArgumentException("Opsi soal ke-${index + 1} tidak valid.")
                        val answer = item.optString("correct_answer").trim()
                        if (prompt.isBlank() || options.length() !in 2..8 || answer.isBlank()) {
                            throw IllegalArgumentException("Soal ke-${index + 1} belum lengkap.")
                        }
                        item
                    }
                    var saved = 0
                    parsed.forEachIndexed { index, item ->
                        try {
                            val payload = JSONObject(item.toString()).put("bank_id", selectedBankId)
                            payload.remove("id")
                            repository.callAdmin("question-save", extra = JSONObject().put("item", payload))
                            saved++
                        } catch (error: Exception) {
                            throw IllegalStateException("$saved soal tersimpan; impor berhenti pada soal ke-${index + 1}: ${error.message}")
                        }
                    }
                    saved
                }.onSuccess { count ->
                    notice = "$count soal berhasil diimpor."
                    val result = repository.callAdmin("questions-list", extra = JSONObject().put("bank_id", selectedBankId))
                    selectedQuestions = result.optJSONArray("questions") ?: JSONArray()
                }.onFailure { notice = it.message ?: "Impor soal gagal." }
                busy = false
            }
        }
    }
    val exportQuestionsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { it.write(exportContent.toByteArray(Charsets.UTF_8)) }
                    ?: throw IllegalStateException("File tujuan tidak dapat ditulis.")
            }.onSuccess { notice = "Ekspor soal berhasil disimpan." }
                .onFailure { notice = it.message ?: "Ekspor soal gagal." }
        }
    }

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
            runCatching {
                if (tab == AdminTab.DEVICE_FILES) repository.callDeviceFiles("admin-list-participants")
                else repository.callAdmin(tab.action, page)
            }
                .onSuccess {
                    data = it
                    if (tab == AdminTab.DEVICE_FILES) {
                        deviceParticipants = it.optJSONArray("participants") ?: JSONArray()
                        val exists = (0 until deviceParticipants.length()).any {
                            deviceParticipants.optJSONObject(it)?.optString("user_id") == selectedDeviceUserId
                        }
                        if (!exists) selectedDeviceUserId = deviceParticipants.optJSONObject(0)?.optString("user_id").orEmpty()
                    }
                    notice = ""
                }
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
                            onEdit = { id, name -> editingUserId = id; editingName = name },
                            onDetail = { id ->
                                scope.launch {
                                    busy = true
                                    runCatching { repository.callAdmin("user-detail", extra = JSONObject().put("user_id", id)) }
                                        .onSuccess { selectedUserDetail = it.put("_user_id", id) }
                                        .onFailure { notice = it.message ?: "Detail pengguna gagal dimuat." }
                                    busy = false
                                }
                            }
                        )
                        AdminTab.PROGRESS -> ProgressContent(data)
                        AdminTab.CONTENT -> ContentContent(
                            data = data,
                            selectedBankId = selectedBankId,
                            selectedQuestions = selectedQuestions,
                            onAdd = { type, bankId -> editor = AdminContentDraft(type = type, bankId = bankId) },
                            onEdit = { type, item -> editor = AdminContentDraft.from(type, item) },
                            onDelete = { type, id -> deleteTarget = type to id },
                            onImportQuestions = { if (selectedBankId.isNotBlank()) importQuestionsLauncher.launch(arrayOf("application/json")) },
                            onExportQuestions = {
                                if (selectedQuestions.length() == 0) notice = "Pilih bank soal yang sudah berisi soal."
                                else {
                                    val exported = JSONArray()
                                    for (index in 0 until selectedQuestions.length()) {
                                        val item = selectedQuestions.optJSONObject(index) ?: continue
                                        val copy = JSONObject()
                                        listOf("prompt", "options", "correct_answer", "explanation", "difficulty", "sort_order").forEach { key ->
                                            if (item.has(key)) copy.put(key, item.get(key))
                                        }
                                        exported.put(copy)
                                    }
                                    exportContent = exported.toString(2)
                                    exportQuestionsLauncher.launch("soal-snbt.json")
                                }
                            },
                            onLoadQuestions = { bankId ->
                                scope.launch {
                                    busy = true
                                    runCatching { repository.callAdmin("questions-list", extra = JSONObject().put("bank_id", bankId)) }
                                        .onSuccess { result -> selectedBankId = bankId; selectedQuestions = result.optJSONArray("questions") ?: JSONArray() }
                                        .onFailure { notice = it.message ?: "Daftar soal gagal dimuat." }
                                    busy = false
                                }
                            }
                        )
                        AdminTab.AUDIT -> AuditContent(data)
                        AdminTab.DEVICE_FILES -> DeviceFilesContent(
                            participants = deviceParticipants,
                            files = deviceFiles,
                            selectedUserId = selectedDeviceUserId,
                            requestStatus = deviceRequestStatus,
                            requestName = deviceRequestName,
                            onSelectUser = { id ->
                                selectedDeviceUserId = id
                                deviceFiles = JSONArray()
                                deviceRequestStatus = ""
                                deviceRequestId = ""
                                reload++
                            },
                            onRefresh = { reload++ },
                            onLoadFiles = {
                                scope.launch {
                                    busy = true
                                    runCatching { repository.callDeviceFiles("admin-list-pdfs", JSONObject().put("user_id", selectedDeviceUserId)) }
                                        .onSuccess { deviceFiles = it.optJSONArray("files") ?: JSONArray() }
                                        .onFailure { notice = it.message ?: "Daftar PDF gagal dimuat." }
                                    busy = false
                                }
                            },
                            onRequestPreview = { path ->
                                scope.launch {
                                    busy = true
                                    devicePollJob?.cancel()
                                    runCatching {
                                        repository.callDeviceFiles("admin-request-preview", JSONObject()
                                            .put("user_id", selectedDeviceUserId).put("relative_path", path))
                                    }.onSuccess { result ->
                                        val request = result.optJSONObject("request")
                                        deviceRequestId = request?.optString("id").orEmpty()
                                        deviceRequestName = path.substringAfterLast("/")
                                        deviceRequestStatus = request?.optString("status") ?: "pending"
                                        notice = "Permintaan dikirim. Perangkat peserta harus online dan menjalankan sinkronisasi."
                                        if (deviceRequestId.isNotBlank()) {
                                            devicePollJob = scope.launch {
                                                repeat(360) {
                                                    delay(5000)
                                                    val statusResult = runCatching {
                                                        repository.callDeviceFiles("admin-request-status", JSONObject().put("request_id", deviceRequestId))
                                                    }.getOrNull() ?: return@repeat
                                                    val requestStatus = statusResult.optJSONObject("request")?.optString("status").orEmpty()
                                                    deviceRequestStatus = requestStatus
                                                    if (requestStatus in listOf("ready", "failed", "cancelled", "expired")) return@launch
                                                }
                                                deviceRequestStatus = "expired"
                                            }
                                        }
                                    }.onFailure { notice = it.message ?: "Permintaan pratinjau gagal." }
                                    busy = false
                                }
                            },
                            onOpenPreview = {
                                scope.launch {
                                    runCatching {
                                        val result = repository.callDeviceFiles("admin-preview-url", JSONObject().put("request_id", deviceRequestId))
                                        val url = result.optString("signed_url")
                                        if (url.isBlank()) throw IllegalStateException("Tautan pratinjau tidak tersedia.")
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    }.onFailure { notice = it.message ?: "PDF tidak dapat dibuka." }
                                }
                            }
                        )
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

    if (editor != null) {
        AdminContentEditor(
            draft = editor!!,
            onDismiss = { editor = null },
            onSave = { draft ->
                scope.launch {
                    busy = true
                    runCatching {
                        val item = draft.toJson()
                        repository.callAdmin(
                            when (draft.type) {
                                "material" -> "material-save"
                                "bank" -> "bank-save"
                                "question" -> "question-save"
                                else -> "setting-save"
                            },
                            extra = JSONObject().put("item", item)
                        )
                    }.onSuccess {
                        if (draft.type == "question") {
                            runCatching { repository.callAdmin("questions-list", extra = JSONObject().put("bank_id", draft.bankId)) }
                                .onSuccess { selectedQuestions = it.optJSONArray("questions") ?: JSONArray() }
                        }
                        editor = null
                        notice = "Data berhasil disimpan."
                        reload++
                    }.onFailure { notice = it.message ?: "Data gagal disimpan." }
                    busy = false
                }
            }
        )
    }

    if (deleteTarget != null) {
        val (type, id) = deleteTarget!!
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Hapus data?") },
            text = { Text("Penghapusan dilakukan melalui server dan dicatat pada audit log.") },
            confirmButton = {
                TextButton(enabled = !busy, onClick = {
                    scope.launch {
                        busy = true
                        runCatching {
                            val key = if (type == "setting") "key" else "id"
                            repository.callAdmin(
                                when (type) {
                                    "material" -> "material-delete"
                                    "bank" -> "bank-delete"
                                    "question" -> "question-delete"
                                    else -> "setting-delete"
                                },
                                extra = JSONObject().put(key, id)
                            )
                        }.onSuccess {
                            notice = "Data berhasil dihapus."
                            if (type == "question" && selectedBankId.isNotBlank()) {
                                runCatching { repository.callAdmin("questions-list", extra = JSONObject().put("bank_id", selectedBankId)) }
                                    .onSuccess { selectedQuestions = it.optJSONArray("questions") ?: JSONArray() }
                            }
                            deleteTarget = null
                            reload++
                        }.onFailure { notice = it.message ?: "Data gagal dihapus." }
                        busy = false
                    }
                }) { Text("Hapus", color = Color(0xFFB42318)) }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Batal") } }
        )
    }

    if (selectedUserDetail != null) {
        AdminUserDetailDialog(
            data = selectedUserDetail!!,
            onDismiss = { selectedUserDetail = null }
        )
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
private fun UsersContent(
    data: JSONObject,
    onToggle: (String, Boolean) -> Unit,
    onEdit: (String, String) -> Unit,
    onDetail: (String) -> Unit
) {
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
                    TextButton(onClick = { onDetail(id) }) { Text("Detail") }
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
private fun AdminUserDetailDialog(data: JSONObject, onDismiss: () -> Unit) {
    val profile = data.optJSONObject("profile") ?: JSONObject()
    val activities = data.optJSONArray("activities") ?: JSONArray()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(profile.optString("display_name").ifBlank { "Detail peserta" }) },
        text = {
            Column(Modifier.heightIn(max = 500.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Email: ${data.optString("email")}", fontSize = 12.sp)
                Text("Aktivitas tersimpan: ${data.optInt("activityCount")}", fontSize = 12.sp)
                Text("Rata-rata nilai: ${if (data.isNull("averageScore")) "—" else data.optDouble("averageScore").toInt()}", fontSize = 12.sp)
                Text("Aktivitas terbaru", fontWeight = FontWeight.Bold)
                for (i in 0 until activities.length()) {
                    val item = activities.optJSONObject(i) ?: continue
                    DataCard(
                        item.optString("label").ifBlank { "Aktivitas SNBT" },
                        item.optString("activity_type"),
                        "Nilai ${item.opt("score") ?: "—"} · Benar ${item.optInt("correct_count")} · Salah ${item.optInt("wrong_count")} · Kosong ${item.optInt("blank_count")}"
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Tutup") } }
    )
}

@Composable
private fun DeviceFilesContent(
    participants: JSONArray,
    files: JSONArray,
    selectedUserId: String,
    requestStatus: String,
    requestName: String,
    onSelectUser: (String) -> Unit,
    onRefresh: () -> Unit,
    onLoadFiles: () -> Unit,
    onRequestPreview: (String) -> Unit,
    onOpenPreview: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Peserta yang menyetujui berbagi PDF", fontWeight = FontWeight.Bold)
            TextButton(onClick = onRefresh) { Text("Muat ulang") }
        }
        if (participants.length() == 0) {
            DataCard("Belum ada peserta", "Persetujuan folder Download", "Peserta harus mengaktifkan berbagi file dari aplikasi mereka.")
        }
        for (i in 0 until participants.length()) {
            val item = participants.optJSONObject(i) ?: continue
            val id = item.optString("user_id")
            val device = item.optJSONObject("device")
            Column(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp)).padding(10.dp)) {
                Text(item.optString("display_name").ifBlank { "Peserta" }, fontWeight = FontWeight.SemiBold)
                Text("ID: ${id.take(8)} · Perangkat: ${device?.optString("device_label") ?: "Menunggu sinkronisasi"}", color = AdminMuted, fontSize = 11.sp)
                TextButton(onClick = { onSelectUser(id) }) { Text(if (selectedUserId == id) "Dipilih" else "Pilih peserta") }
            }
        }
        if (selectedUserId.isNotBlank()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("PDF folder Download", fontWeight = FontWeight.Bold)
                TextButton(onClick = onLoadFiles) { Text("Muat PDF") }
            }
            for (i in 0 until files.length()) {
                val file = files.optJSONObject(i) ?: continue
                Column(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp)).padding(10.dp)) {
                    Text(file.optString("display_name"), fontWeight = FontWeight.SemiBold)
                    Text(file.optString("relative_path"), color = AdminMuted, fontSize = 11.sp)
                    Text("${(file.optLong("size_bytes") / 1024)} KB", color = AdminMuted, fontSize = 11.sp)
                    TextButton(onClick = { onRequestPreview(file.optString("relative_path")) }) { Text("Minta pratinjau") }
                }
            }
        }
        if (requestStatus.isNotBlank()) {
            DataCard("Permintaan: $requestName", "Status: $requestStatus", "Permintaan hanya dapat dipenuhi jika peserta online dan persetujuan berbagi masih aktif.")
            if (requestStatus == "ready") Button(onClick = onOpenPreview, modifier = Modifier.fillMaxWidth()) { Text("Buka PDF") }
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
private fun ContentContent(
    data: JSONObject,
    selectedBankId: String,
    selectedQuestions: JSONArray,
    onAdd: (String, String) -> Unit,
    onEdit: (String, JSONObject) -> Unit,
    onDelete: (String, String) -> Unit,
    onImportQuestions: () -> Unit,
    onExportQuestions: () -> Unit,
    onLoadQuestions: (String) -> Unit
) {
    val materials = data.optJSONArray("materials") ?: JSONArray()
    val banks = data.optJSONArray("banks") ?: JSONArray()
    val settings = data.optJSONArray("settings") ?: JSONArray()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Materi (${materials.length()})", fontWeight = FontWeight.Bold)
            TextButton(onClick = { onAdd("material", "") }) { Text("Tambah") }
        }
        for (i in 0 until materials.length()) {
            val item = materials.optJSONObject(i) ?: continue
            DataCard(item.optString("title"), item.optString("category"), "Status: ${item.optString("status")}")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { onEdit("material", item) }) { Text("Edit") }
                TextButton(onClick = { onDelete("material", item.optString("id")) }) { Text("Hapus", color = Color(0xFFB42318)) }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Bank soal (${banks.length()})", fontWeight = FontWeight.Bold)
            TextButton(onClick = { onAdd("bank", "") }) { Text("Tambah") }
        }
        for (i in 0 until banks.length()) {
            val item = banks.optJSONObject(i) ?: continue
            val count = item.optJSONArray("questions")?.optJSONObject(0)?.optInt("count") ?: 0
            DataCard(item.optString("title"), item.optString("subject"), "Status: ${item.optString("status")} · $count soal")
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = { onEdit("bank", item) }) { Text("Edit") }
                TextButton(onClick = { onAdd("question", item.optString("id")) }) { Text("Tambah soal") }
                TextButton(onClick = { onLoadQuestions(item.optString("id")) }) { Text("Lihat soal") }
                TextButton(onClick = { onDelete("bank", item.optString("id")) }) { Text("Hapus", color = Color(0xFFB42318)) }
            }
        }
        if (selectedBankId.isNotBlank()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Daftar soal", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = onImportQuestions) { Text("Impor JSON") }
                    TextButton(onClick = onExportQuestions) { Text("Ekspor JSON") }
                }
            }
            for (i in 0 until selectedQuestions.length()) {
                val item = selectedQuestions.optJSONObject(i) ?: continue
                DataCard(item.optString("prompt"), item.optString("difficulty"), "Kunci: ${item.optString("correct_answer")}")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { onEdit("question", item) }) { Text("Edit") }
                    TextButton(onClick = { onDelete("question", item.optString("id")) }) { Text("Hapus", color = Color(0xFFB42318)) }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Pengaturan (${settings.length()})", fontWeight = FontWeight.Bold)
            TextButton(onClick = { onAdd("setting", "") }) { Text("Tambah") }
        }
        for (i in 0 until settings.length()) {
            val item = settings.optJSONObject(i) ?: continue
            DataCard(item.optString("key"), item.optString("description"), item.opt("value")?.toString().orEmpty())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { onEdit("setting", item) }) { Text("Edit") }
                TextButton(onClick = { onDelete("setting", item.optString("key")) }) { Text("Hapus", color = Color(0xFFB42318)) }
            }
        }
    }
}

private data class AdminContentDraft(
    val type: String,
    val id: String = "",
    val bankId: String = "",
    val title: String = "",
    val subject: String = "PU",
    val description: String = "",
    val category: String = "Umum",
    val content: String = "",
    val status: String = "draft",
    val sortOrder: String = "0",
    val prompt: String = "",
    val options: String = "",
    val correctAnswer: String = "A",
    val explanation: String = "",
    val difficulty: String = "medium",
    val key: String = "",
    val value: String = "{}"
) {
    fun toJson(): JSONObject {
        val item = JSONObject()
        when (type) {
            "material" -> {
                if (id.isNotBlank()) item.put("id", id)
                item.put("title", title.trim()).put("description", description.trim())
                    .put("category", category.trim()).put("content", content)
                    .put("status", status.trim()).put("sort_order", sortOrder.toIntOrNull() ?: 0)
            }
            "bank" -> {
                if (id.isNotBlank()) item.put("id", id)
                item.put("title", title.trim()).put("subject", subject.trim().uppercase())
                    .put("description", description.trim()).put("status", status.trim())
            }
            "question" -> {
                if (id.isNotBlank()) item.put("id", id)
                val choices = JSONArray()
                options.lineSequence().map { it.trim() }.filter { it.isNotBlank() }.forEach { choices.put(it) }
                item.put("bank_id", bankId).put("prompt", prompt.trim()).put("options", choices)
                    .put("correct_answer", correctAnswer.trim().uppercase())
                    .put("explanation", explanation.trim()).put("difficulty", difficulty.trim())
                    .put("sort_order", sortOrder.toIntOrNull() ?: 0)
            }
            else -> {
                if (id.isNotBlank()) item.put("original_key", id)
                item.put("key", key.trim()).put("description", description.trim()).put("value", JSONObject(value))
            }
        }
        return item
    }

    companion object {
        fun from(type: String, item: JSONObject): AdminContentDraft {
            val options = item.optJSONArray("options") ?: JSONArray()
            val optionLines = (0 until options.length()).map { options.optString(it) }.joinToString("\\n")
            return AdminContentDraft(
                type = type,
                id = if (type == "setting") item.optString("key") else item.optString("id"),
                bankId = item.optString("bank_id"),
                title = item.optString("title"),
                subject = item.optString("subject", "PU"),
                description = item.optString("description"),
                category = item.optString("category", "Umum"),
                content = item.optString("content"),
                status = item.optString("status", "draft"),
                sortOrder = item.optInt("sort_order").toString(),
                prompt = item.optString("prompt"),
                options = optionLines,
                correctAnswer = item.optString("correct_answer", "A"),
                explanation = item.optString("explanation"),
                difficulty = item.optString("difficulty", "medium"),
                key = item.optString("key"),
                value = item.opt("value")?.toString() ?: "{}"
            )
        }
    }
}

@Composable
private fun AdminContentEditor(
    draft: AdminContentDraft,
    onDismiss: () -> Unit,
    onSave: (AdminContentDraft) -> Unit
) {
    var title by remember(draft) { mutableStateOf(draft.title) }
    var subject by remember(draft) { mutableStateOf(draft.subject) }
    var description by remember(draft) { mutableStateOf(draft.description) }
    var category by remember(draft) { mutableStateOf(draft.category) }
    var content by remember(draft) { mutableStateOf(draft.content) }
    var status by remember(draft) { mutableStateOf(draft.status) }
    var sortOrder by remember(draft) { mutableStateOf(draft.sortOrder) }
    var prompt by remember(draft) { mutableStateOf(draft.prompt) }
    var options by remember(draft) { mutableStateOf(draft.options) }
    var answer by remember(draft) { mutableStateOf(draft.correctAnswer) }
    var explanation by remember(draft) { mutableStateOf(draft.explanation) }
    var difficulty by remember(draft) { mutableStateOf(draft.difficulty) }
    var key by remember(draft) { mutableStateOf(draft.key) }
    var value by remember(draft) { mutableStateOf(draft.value) }
    var validationError by remember(draft) { mutableStateOf("") }
    val heading = when (draft.type) {
        "material" -> "Materi"
        "bank" -> "Bank soal"
        "question" -> "Soal"
        else -> "Pengaturan"
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text((if (draft.id.isBlank()) "Tambah " else "Edit ") + heading) },
        text = {
            Column(Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                when (draft.type) {
                    "material" -> {
                        OutlinedTextField(title, { title = it }, label = { Text("Judul") })
                        OutlinedTextField(category, { category = it }, label = { Text("Kategori") })
                        OutlinedTextField(description, { description = it }, label = { Text("Deskripsi") })
                        OutlinedTextField(content, { content = it }, label = { Text("Konten") }, minLines = 4)
                        OutlinedTextField(status, { status = it }, label = { Text("Status (draft/published/archived)") })
                        OutlinedTextField(sortOrder, { sortOrder = it }, label = { Text("Urutan") })
                    }
                    "bank" -> {
                        OutlinedTextField(title, { title = it }, label = { Text("Judul bank") })
                        OutlinedTextField(subject, { subject = it }, label = { Text("Subtes: PU, PPU, PBM, PK, PM, LI, LE") })
                        OutlinedTextField(description, { description = it }, label = { Text("Deskripsi") })
                        OutlinedTextField(status, { status = it }, label = { Text("Status (draft/published/archived)") })
                    }
                    "question" -> {
                        Text("Bank ID: ${draft.bankId}", fontSize = 10.sp, color = AdminMuted)
                        OutlinedTextField(prompt, { prompt = it }, label = { Text("Pertanyaan") }, minLines = 3)
                        OutlinedTextField(options, { options = it }, label = { Text("Opsi, satu per baris") }, minLines = 4)
                        OutlinedTextField(answer, { answer = it }, label = { Text("Kunci jawaban (A-H)") })
                        OutlinedTextField(explanation, { explanation = it }, label = { Text("Pembahasan") }, minLines = 3)
                        OutlinedTextField(difficulty, { difficulty = it }, label = { Text("Kesulitan (easy/medium/hard)") })
                        OutlinedTextField(sortOrder, { sortOrder = it }, label = { Text("Urutan") })
                    }
                    else -> {
                        OutlinedTextField(key, { key = it }, label = { Text("Kunci pengaturan") })
                        OutlinedTextField(description, { description = it }, label = { Text("Deskripsi") })
                        OutlinedTextField(value, { value = it; validationError = "" }, label = { Text("Nilai JSON") }, minLines = 4)
                    }
                }
                if (validationError.isNotBlank()) {
                    Text(validationError, color = Color(0xFFB42318), fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val updated = draft.copy(
                        title = title, subject = subject, description = description, category = category,
                        content = content, status = status, sortOrder = sortOrder, prompt = prompt,
                        options = options, correctAnswer = answer, explanation = explanation,
                        difficulty = difficulty, key = key, value = value
                    )
                    runCatching { updated.toJson() }
                        .onSuccess { validationError = ""; onSave(updated) }
                        .onFailure { validationError = "Nilai pengaturan harus berupa JSON yang valid." }
                },
                enabled = when (draft.type) {
                    "material", "bank" -> title.isNotBlank()
                    "question" -> prompt.isNotBlank() && options.lineSequence().count { it.isNotBlank() } in 2..8 && answer.isNotBlank() && draft.bankId.isNotBlank()
                    else -> key.isNotBlank() && value.isNotBlank()
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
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
