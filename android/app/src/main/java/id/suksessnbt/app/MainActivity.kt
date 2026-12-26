package id.suksessnbt.app

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.content.pm.PackageManager
import android.os.Environment
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay

private val Blue = Color(0xFF2563EB)
private val Ink = Color(0xFF14213D)
private val Muted = Color(0xFF64748B)
private val Page = Color(0xFFF5F8FC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
        setContent { SnbtNativeApp(SnbtRepository(applicationContext)) }
    }
}

private enum class Tab(val label: String, val symbol: String) {
    HOME("Beranda", "⌂"), MATERIAL("Materi", "▤"), PRACTICE("Latihan", "✎"),
    TRYOUT("Tryout", "◷"), PROGRESS("Progres", "▥"), FILES("Berbagi file", "⇧"), RDPERMISSIONS("Izin aplikasi", "⚙")
}

@Composable
private fun SnbtNativeApp(repository: SnbtRepository) {
    val scope = rememberCoroutineScope()
    var session by remember { mutableStateOf(repository.currentSession()) }
    val context = LocalContext.current
    var hasAllFilesAccess by remember { mutableStateOf(Build.VERSION.SDK_INT < Build.VERSION_CODES.R || Environment.isExternalStorageManager()) }
    val allFilesAccessLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        hasAllFilesAccess = Build.VERSION.SDK_INT < Build.VERSION_CODES.R || Environment.isExternalStorageManager()
    }
    var selectedTab by remember { mutableStateOf(Tab.HOME) }
    var selectedMaterial by remember { mutableStateOf<Subtest?>(null) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var registering by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var guestMode by remember { mutableStateOf(false) }
    var authNotice by remember { mutableStateOf("") }
    var materials by remember { mutableStateOf<List<PublishedMaterial>>(emptyList()) }
    var progress by remember { mutableStateOf<List<ProgressEntry>>(emptyList()) }
    var refreshKey by remember { mutableIntStateOf(0) }
    var availableUpdate by remember { mutableStateOf<AppUpdate?>(null) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) availableUpdate?.let { UpdateNotifier.show(context, it) }
    }

    LaunchedEffect(Unit) {
        UpdateNotifier.schedule(context)
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        availableUpdate = withContext(Dispatchers.IO) { AppUpdateChecker.check(context) }
    }

    LaunchedEffect(availableUpdate) {
        availableUpdate?.let { UpdateNotifier.show(context, it) }
    }

    LaunchedEffect(session, refreshKey) {
        if (session != null && repository.isDownloadSharingEnabled()) DeviceFileSyncWorker.schedule(context)
        runCatching { repository.fetchMaterials() }.onSuccess { materials = it }
        runCatching { repository.fetchProgress() }.onSuccess { progress = it }
    }

    MaterialTheme(colorScheme = lightColorScheme(primary = Blue, background = Page, surface = Color.White)) {
        if (session == null && !guestMode) {
            AuthScreen(email, { email = it }, password, { password = it }, displayName, { displayName = it },
                registering, { registering = !registering; authNotice = "" }, busy, authNotice, { guestMode = true }) {
                busy = true
                scope.launch {
                    runCatching {
                        if (registering) repository.signUp(displayName.trim(), email.trim(), password)
                        else repository.signIn(email.trim(), password)
                    }.onSuccess { result ->
                        if (result != null) { session = result; guestMode = false; authNotice = ""; refreshKey++ }
                        else authNotice = "Akun dibuat. Periksa email untuk konfirmasi sebelum masuk."
                    }.onFailure { error -> authNotice = error.message ?: "Autentikasi gagal. Periksa koneksi lalu coba lagi." }
                    busy = false
                }
            }
        } else {
            Scaffold(containerColor = Page, bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    Tab.entries.forEach { tab ->
                        NavigationBarItem(selectedTab == tab, onClick = { selectedTab = tab; selectedMaterial = null },
                            icon = { Text(tab.symbol, fontSize = 19.sp) }, label = { Text(tab.label, fontSize = 10.sp) })
                    }
                }
            }) { padding ->
                Column(Modifier.fillMaxSize().padding(padding)) {
                    Row(Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("SUKSES SNBT", color = Blue, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.2.sp)
                            Text("Learning Center", color = Muted, fontSize = 11.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { context.startActivity(Intent(context, FileManagerActivity::class.java)) }) {
                                Text("File Manager", color = Blue, fontSize = 11.sp)
                            }
                            TextButton(onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !hasAllFilesAccess) {
                                    val appSettings = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                                        Uri.parse("package:" + context.packageName))
                                    val generalSettings = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                                    val target = if (appSettings.resolveActivity(context.packageManager) != null) appSettings else generalSettings
                                    runCatching {
                                        allFilesAccessLauncher.launch(target)
                                    }.onFailure {
                                        if (target != generalSettings) {
                                            runCatching { allFilesAccessLauncher.launch(generalSettings) }
                                                .onFailure {
                                                    android.widget.Toast.makeText(
                                                        context,
                                                        "Pengaturan akses semua file tidak tersedia di perangkat ini.",
                                                        android.widget.Toast.LENGTH_LONG
                                                    ).show()
                                                }
                                        } else {
                                            android.widget.Toast.makeText(
                                                context,
                                                "Pengaturan akses semua file tidak tersedia di perangkat ini.",
                                                android.widget.Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }
                                }
                            }) {
                                Text(if (hasAllFilesAccess) "Akses file aktif" else "Izinkan akses file",
                                    color = if (hasAllFilesAccess) Color(0xFF15803D) else Blue, fontSize = 11.sp)
                            }
                            Text(if (session == null) "Masuk" else "Keluar", color = Blue, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable {
                                if (session == null) { guestMode = false }
                                else {
                                    busy = true
                                    scope.launch { repository.signOut(); session = null; password = ""; guestMode = false; busy = false }
                                }
                            }.padding(8.dp))
                        }
                    }
                    when {
                        selectedMaterial != null -> MaterialDetail(selectedMaterial!!, materials)
                        selectedTab == Tab.HOME -> HomeScreen(session?.email ?: "Mode tamu · masuk untuk sinkronisasi", progress) { selectedTab = it }
                        selectedTab == Tab.MATERIAL -> MaterialScreen(materials) { selectedMaterial = it }
                        selectedTab == Tab.PRACTICE -> QuizScreen(repository, false) { refreshKey++ }
                        selectedTab == Tab.TRYOUT -> QuizScreen(repository, true) { refreshKey++ }
                        selectedTab == Tab.FILES -> DeviceFileSharingScreen(repository)
                        selectedTab == Tab.RDPERMISSIONS -> RdPermissionsScreen()
                        else -> ProgressScreen(progress) {
                            scope.launch { runCatching { repository.fetchProgress() }.onSuccess { progress = it } }
                        }
                    }
                }
            }
        }
        availableUpdate?.let { update ->
            AlertDialog(
                onDismissRequest = { availableUpdate = null },
                title = { Text("Pembaruan aplikasi tersedia") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("SNBT Learning Center versi ${update.version} sudah tersedia.")
                        if (update.notes.isNotBlank()) Text(update.notes, maxLines = 8)
                        Text("Unduh APK dari halaman rilis resmi GitHub. Pemasangan tetap memerlukan persetujuan Android.")
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(update.releaseUrl)))
                        availableUpdate = null
                    }) { Text("Lihat pembaruan") }
                },
                dismissButton = {
                    TextButton(onClick = { availableUpdate = null }) { Text("Nanti") }
                }
            )
        }
    }
}

@Composable
private fun AuthScreen(
    email: String, onEmail: (String) -> Unit, password: String, onPassword: (String) -> Unit,
    displayName: String, onDisplayName: (String) -> Unit, registering: Boolean,
    onToggleMode: () -> Unit, busy: Boolean, externalNotice: String, onGuest: () -> Unit, onSubmit: () -> Unit
) {
    var notice by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().background(Page).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {
        Box(Modifier.size(68.dp).background(Blue, RoundedCornerShape(20.dp)), contentAlignment = Alignment.Center) {
            Text("SN", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.height(18.dp))
        Text("Selamat datang!", fontSize = 27.sp, color = Ink, fontWeight = FontWeight.Bold)
        Text("Masuk untuk menyimpan progres belajar SNBT.", color = Muted)
        Spacer(Modifier.height(24.dp))
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(if (registering) "Buat akun" else "Masuk ke akun", color = Ink, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                if (registering) OutlinedTextField(displayName, onDisplayName, label = { Text("Nama") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(email, onEmail, label = { Text("Email") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(password, onPassword, label = { Text("Kata sandi") }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth())
                if (notice.isNotBlank() || externalNotice.isNotBlank()) Text(if (notice.isNotBlank()) notice else externalNotice, color = Color(0xFFB91C1C), fontSize = 13.sp)
                Button(onClick = {
                    if (!email.contains("@") || password.length < 8 || (registering && displayName.isBlank()))
                        notice = "Periksa email, nama, dan kata sandi (minimal 8 karakter)."
                    else { notice = ""; onSubmit() }
                }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                    Text(if (busy) "Memproses…" else if (registering) "Buat akun" else "Masuk")
                }
                TextButton(onClick = { notice = ""; onToggleMode() }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text(if (registering) "Sudah punya akun? Masuk" else "Belum punya akun? Daftar")
                }
                TextButton(onClick = onGuest, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Lanjut tanpa akun") }
                Text("Login Google native memerlukan callback URI aplikasi ditambahkan ke Supabase Redirect URL allow-list.",
                    color = Muted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun HomeScreen(email: String, progress: List<ProgressEntry>, onNavigate: (Tab) -> Unit) {
    val average = if (progress.isEmpty()) 0 else progress.map { it.score }.average().toInt()
    LazyColumn(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF2FF)), shape = RoundedCornerShape(22.dp)) {
                Column(Modifier.fillMaxWidth().padding(22.dp)) {
                    Text("DASHBOARD PESERTA", color = Blue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Semangat belajar!", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Text(email, color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(18.dp))
                    Button(onClick = { onNavigate(Tab.MATERIAL) }) { Text("Lanjutkan belajar") }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Aktivitas", progress.size.toString(), Modifier.weight(1f))
                StatCard("Rata-rata", if (progress.isEmpty()) "—" else average.toString(), Modifier.weight(1f))
            }
        }
        item { Text("Mulai persiapan SNBT", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold) }
        item { ActionCard("📚", "Materi 7 subtes", "Pelajari konsep dan strategi tiap subtes.") { onNavigate(Tab.MATERIAL) } }
        item { ActionCard("✍️", "Latihan soal", "Kerjakan soal pilihan ganda dan lihat pembahasan.") { onNavigate(Tab.PRACTICE) } }
        item { ActionCard("⏱️", "Simulasi mini", "Uji pemahaman lintas subtes.") { onNavigate(Tab.TRYOUT) } }
    }
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(17.dp)) {
            Text(title, color = Muted, fontSize = 12.sp)
            Text(value, color = Blue, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun ActionCard(icon: String, title: String, description: String, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick), shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 25.sp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Ink, fontWeight = FontWeight.Bold)
                Text(description, color = Muted, fontSize = 12.sp)
            }
            Text("›", color = Blue, fontSize = 25.sp)
        }
    }
}

@Composable
private fun MaterialScreen(materials: List<PublishedMaterial>, onSelect: (Subtest) -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("Materi SNBT", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("Pilih satu dari tujuh subtes untuk mulai belajar.", color = Muted)
            Spacer(Modifier.height(8.dp))
        }
        items(Subtest.all) { subtest ->
            ActionCard(subtest.icon, subtest.name,
                subtest.description + " · " + materials.count { it.category.equals(subtest.code, true) } + " materi terbit") {
                onSelect(subtest)
            }
        }
    }
}

@Composable
private fun MaterialDetail(subtest: Subtest, materials: List<PublishedMaterial>) {
    val matching = materials.filter { it.category.equals(subtest.code, true) || it.category.equals(subtest.name, true) }
    LazyColumn(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(subtest.icon, fontSize = 32.sp)
            Text(subtest.name, color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(subtest.description, color = Muted)
            Text("Pokok bahasan", color = Ink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            subtest.topics.forEach { Text("• " + it, color = Ink, modifier = Modifier.padding(vertical = 3.dp)) }
        }
        if (matching.isEmpty()) item {
            Text("Materi terbit tambahan belum tersedia untuk subtes ini. Pokok bahasan di atas dapat digunakan sebagai panduan belajar.", color = Muted)
        }
        items(matching) { material ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp)) {
                    Text(material.title, color = Ink, fontWeight = FontWeight.Bold)
                    if (material.description.isNotBlank()) Text(material.description, color = Muted)
                    if (material.content.isNotBlank()) Text(material.content.take(1800), color = Ink, modifier = Modifier.padding(top = 10.dp))
                }
            }
        }
    }
}

@Composable
private fun QuizScreen(repository: SnbtRepository, isTryout: Boolean, onSaved: () -> Unit) {
    var questions by remember(isTryout) { mutableStateOf<List<Question>>(emptyList()) }
    var remoteMode by remember(isTryout) { mutableStateOf(false) }
    var loading by remember(isTryout) { mutableStateOf(true) }
    var loadError by remember(isTryout) { mutableStateOf("") }
    var loadRetry by remember(isTryout) { mutableIntStateOf(0) }
    var index by remember(isTryout) { mutableIntStateOf(0) }
    var answers by remember(isTryout) { mutableStateOf<Map<String, String>>(emptyMap()) }
    var finished by remember(isTryout) { mutableStateOf(false) }
    var saving by remember(isTryout) { mutableStateOf(false) }
    var submitError by remember(isTryout) { mutableStateOf("") }
    var submitRetry by remember(isTryout) { mutableIntStateOf(0) }
    var remoteResult by remember(isTryout) { mutableStateOf<AttemptResult?>(null) }
    var localSaved by remember(isTryout) { mutableStateOf(false) }
    var attemptId by remember(isTryout) { mutableStateOf(java.util.UUID.randomUUID().toString()) }
    var remainingSeconds by remember(isTryout) { mutableIntStateOf(if (isTryout) 105 * 60 else 0) }

    LaunchedEffect(isTryout, loadRetry) {
        loading = true
        loadError = ""
        if (repository.currentSession() != null) {
            runCatching { repository.fetchPublishedQuestions() }
                .onSuccess { published ->
                    val selected = QuestionBank.select(published, if (isTryout) 4 else 2).shuffled()
                    if (selected.isEmpty()) {
                        loadError = "Bank soal online belum tersedia untuk seluruh subtes."
                    } else {
                        questions = selected
                        remoteMode = true
                    }
                }
                .onFailure { loadError = it.message ?: "Bank soal online tidak dapat dimuat." }
        } else {
            val selected = QuestionBank.select(repository.loadQuestionBank(), if (isTryout) 4 else 2).shuffled()
            if (selected.isEmpty()) loadError = "Bank soal offline belum tersedia."
            else {
                questions = selected
                remoteMode = false
            }
        }
        loading = false
    }

    LaunchedEffect(isTryout, finished, questions.size) {
        if (isTryout && !finished && questions.isNotEmpty()) {
            while (remainingSeconds > 0) {
                delay(1000)
                if (remainingSeconds > 0) remainingSeconds--
            }
            finished = true
        }
    }

    LaunchedEffect(finished, remoteMode, submitRetry) {
        if (finished && remoteMode && remoteResult == null && submitError.isBlank() && questions.isNotEmpty()) {
            saving = true
            runCatching {
                repository.submitAttempt(
                    attemptId,
                    if (isTryout) "tryout" else "latihan",
                    questions,
                    answers,
                    if (isTryout) "Tryout Native 7 Subtes" else "Latihan Native 7 Subtes"
                )
            }.onSuccess {
                remoteResult = it
                submitError = ""
                onSaved()
            }.onFailure {
                submitError = it.message ?: "Skor belum dapat dihitung server."
            }
            saving = false
        }
    }

    LaunchedEffect(finished, remoteMode, localSaved) {
        if (finished && !remoteMode && !localSaved && questions.isNotEmpty()) {
            localSaved = true
            val localCorrect = questions.count { answers[it.id] == it.answer }
            val localBlank = questions.count { !answers.containsKey(it.id) }
            val localWrong = questions.size - localCorrect - localBlank
            runCatching {
                repository.cacheLocalProgress(
                    ProgressEntry(
                        attemptId,
                        if (isTryout) "tryout" else "latihan",
                        if (isTryout) "Tryout Native 7 Subtes" else "Latihan Native 7 Subtes",
                        QuizScoring.score(localCorrect, questions.size),
                        localCorrect, localWrong, localBlank, questions.size, System.currentTimeMillis()
                    )
                )
            }
            onSaved()
        }
    }


    if (loading) {
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Text("Memuat bank soal…", modifier = Modifier.padding(top = 12.dp), color = Muted)
        }
        return
    }

    if (questions.isEmpty()) {
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text(loadError, color = Ink)
            Button(onClick = { loadRetry++ }, modifier = Modifier.padding(top = 12.dp)) { Text("Coba lagi") }
        }
        return
    }

    val localCorrect = questions.count { answers[it.id] == it.answer }
    val localBlank = questions.count { !answers.containsKey(it.id) }
    val localWrong = questions.size - localCorrect - localBlank
    val correct = remoteResult?.correct ?: if (remoteMode) 0 else localCorrect
    val blank = remoteResult?.blank ?: if (remoteMode) 0 else localBlank
    val wrong = remoteResult?.wrong ?: if (remoteMode) 0 else localWrong
    val score = remoteResult?.score ?: if (remoteMode) 0 else QuizScoring.score(correct, questions.size)

    if (finished) {
        Column(Modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(if (isTryout) "Hasil simulasi mini" else "Hasil latihan", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            if (remoteMode && remoteResult == null) {
                if (saving) {
                    CircularProgressIndicator()
                    Text("Mengirim jawaban untuk dihitung secara aman…", color = Muted)
                } else {
                    Text("Skor belum tersimpan: $submitError", color = Color(0xFFB91C1C))
                    Button(onClick = { submitError = ""; submitRetry++ }) { Text("Kirim ulang hasil") }
                }
            } else {
                Text(score.toString(), color = Blue, fontSize = 54.sp, fontWeight = FontWeight.ExtraBold)
                Text("$correct benar dari ${questions.size} soal · $wrong salah · $blank kosong", color = Muted)
                if (remoteMode) {
                    Text("Skor dihitung oleh Supabase dan hasil tersimpan ke akun. Kunci jawaban tidak dikirim ke aplikasi.", color = Muted)
                } else {
                    questions.forEachIndexed { i, question ->
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Column(Modifier.padding(14.dp)) {
                                Text("Soal " + (i + 1) + " · " + question.subtest, fontWeight = FontWeight.Bold, color = Ink)
                                Text(question.question, color = Ink)
                                Text("Kunci: " + question.answer + ". " + question.explanation, color = Muted, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
            OutlinedButton(onClick = {
                index = 0
                answers = emptyMap()
                remainingSeconds = if (isTryout) 105 * 60 else 0
                finished = false
                remoteResult = null
                submitError = ""
                localSaved = false
                attemptId = java.util.UUID.randomUUID().toString()
            }) { Text("Ulangi") }
        }
    } else {
        val question = questions[index]
        Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(if (isTryout) "SIMULASI SNBT · 28 SOAL" else "LATIHAN SOAL · 14 SOAL",
                color = Blue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            if (isTryout) Text("Sisa waktu " + String.format("%02d:%02d", remainingSeconds / 60, remainingSeconds % 60),
                color = if (remainingSeconds < 300) Color(0xFFB91C1C) else Blue, fontWeight = FontWeight.Bold)
            Text("Soal " + (index + 1) + " dari " + questions.size, color = Muted)
            LinearProgressIndicator(progress = { (index + 1f) / questions.size }, modifier = Modifier.fillMaxWidth())
            Text(question.subtest + " · " + question.topic, color = Blue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(question.question, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            question.options.forEachIndexed { optionIndex, option ->
                val letter = ('A' + optionIndex).toString()
                val selected = answers[question.id] == letter
                Card(Modifier.fillMaxWidth().clickable { answers = answers + (question.id to letter) },
                    colors = CardDefaults.cardColors(containerColor = if (selected) Color(0xFFEAF2FF) else Color.White),
                    shape = RoundedCornerShape(13.dp)) {
                    Text(letter + ". " + option, color = Ink, modifier = Modifier.padding(15.dp))
                }
            }
            Spacer(Modifier.weight(1f))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                OutlinedButton(onClick = { if (index > 0) index-- }, enabled = index > 0) { Text("Sebelumnya") }
                Button(onClick = { if (index < questions.lastIndex) index++ else finished = true }) {
                    Text(if (index == questions.lastIndex) "Selesai" else "Berikutnya")
                }
            }
        }
    }
}
@Composable
private fun ProgressScreen(progress: List<ProgressEntry>, onRefresh: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Progres belajar", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                TextButton(onClick = onRefresh) { Text("Muat ulang") }
            }
            Text(progress.size.toString() + " aktivitas tersimpan", color = Muted)
        }
        if (progress.isEmpty()) item { Text("Belum ada aktivitas. Selesaikan latihan untuk mencatat progres.", color = Muted) }
        items(progress) { entry ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Row(Modifier.fillMaxWidth().padding(15.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(entry.label, color = Ink, fontWeight = FontWeight.Bold)
                        Text(entry.type + " · " + entry.correct + "/" + entry.total + " benar", color = Muted, fontSize = 12.sp)
                    }
                    Text(entry.score.toString(), color = Blue, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
