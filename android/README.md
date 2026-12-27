# Sukses SNBT Android — native Kotlin

Aplikasi Android ini dibangun sebagai aplikasi native Kotlin + Jetpack Compose. Tidak memakai Trusted Web Activity (TWA), Android Browser Helper, atau WebView sebagai UI aplikasi. Halaman utama, autentikasi email, daftar materi, latihan, simulasi mini, dan progres dirender oleh komponen Android native.

## Identitas
- Nama aplikasi: Sukses SNBT
- Release application ID: id.suksessnbt.app
- Debug application ID: id.suksessnbt.app.debug
- Versi: 1.1.0 (versionCode 2)
- minSdk 24; target/compile SDK 35
- Java 17, Kotlin 2.0.21, Android Gradle Plugin 8.6.1
- UI: Jetpack Compose + Material 3

## Integrasi backend
Aplikasi menggunakan Supabase Auth REST API dan PostgREST secara langsung melalui OkHttp:
- Login email/kata sandi dan pendaftaran akun.
- Materi tambahan berstatus published dari learning_materials.
- Riwayat dan penyimpanan aktivitas pada progress_entries.
- Kunci yang dipakai hanya Supabase publishable key; service-role/secret key tidak ditanam di aplikasi.
- Access/refresh token disimpan memakai Android EncryptedSharedPreferences.

Google OAuth native belum diaktifkan: Supabase perlu mengizinkan callback URI aplikasi Android pada Redirect URL allow-list dan konfigurasi provider Google perlu diverifikasi. Jangan menganggap tombol login Google tersedia sebelum konfigurasi tersebut selesai. Reset password dan refresh-session recovery masih menjadi pekerjaan lanjutan.

## Fitur native pada baseline ini
- Login dan pendaftaran email.
- Dashboard peserta dan ringkasan progres.
- Daftar tujuh subtes dan ringkasan topik native.
- Daftar materi tambahan terbit dari Supabase.
- Latihan native pilihan ganda tujuh subtes, skor, dan pembahasan.
- Simulasi mini lintas tujuh subtes.
- Penyimpanan hasil ke tabel progres Supabase untuk akun yang masuk.

Bank soal native memuat 105 soal orisinal yang disalin dari bank latihan repository (termasuk tingkat mudah, sedang, dan sulit). Mode latihan memilih 14 soal seimbang lintas tujuh subtes; mode tryout memilih 28 soal seimbang dengan timer 105 menit dan menyimpan hasil ke progres akun. Ini tetap perlu diuji terhadap seluruh variasi data dan hasil website sebelum dinyatakan setara penuh. Sinkronisasi progres memakai kebijakan RLS yang sudah ada; aplikasi tidak mengubah skema, RLS, Auth, atau database.

## Akses penyimpanan Android
Manifest mendeklarasikan `android.permission.MANAGE_EXTERNAL_STORAGE`. Pada Android 11 (API 30) ke atas, izin ini merupakan akses khusus: pengguna harus mengaktifkannya secara manual melalui Pengaturan > Akses semua file. Tombol **Izinkan akses file** di bilah atas aplikasi membuka halaman pengaturan aplikasi dan status diperbarui saat kembali. Pada Android di bawah API 30, pemeriksaan akses khusus ini tidak berlaku. Izin ini memberi akses luas ke penyimpanan bersama; gunakan hanya untuk fitur inti pengelolaan file dan jangan menganggap deklarasi manifest sebagai persetujuan otomatis.

## Build dan pengujian
Jalankan dari direktori android:
gradle --no-daemon :app:lintDebug :app:testDebugUnitTest
gradle --no-daemon :app:assembleDebug

APK debug: app/build/outputs/apk/debug/app-debug.apk.

CI memeriksa lint, unit test, package ID, versi, dan tanda tangan APK. Debug APK memakai debug keystore otomatis dan bukan artefak rilis Play Store. Release signing memerlukan signing identity milik owner melalui secret store yang aman; jangan kirim private key atau password melalui chat/Git.

## Belum boleh dinyatakan siap rilis
- Google OAuth callback allow-list dan flow native belum terverifikasi.
- Refresh token otomatis, pemulihan kata sandi, dan pengujian sesi kadaluarsa belum ditutup.
- Bank soal penuh, timer tryout 105 menit, review lengkap, serta sinkronisasi offline belum setara website.
- Belum ada uji emulator/perangkat fisik, aksesibilitas, dan matriks Android.
- Signing release/AAB dan pengujian upgrade belum dilakukan.

Jangan menerbitkan release, mengubah konfigurasi Supabase Production, atau mengubah backend/RLS/database tanpa persetujuan owner.


## Separate native Admin APK

The Android project now contains two native Kotlin/Jetpack Compose applications:

- Participant: :app, package id.suksessnbt.app.
- Admin: :admin-app, package id.suksessnbt.admin.

The Admin application authenticates with Supabase Auth, then calls the production admin-api Edge Function. The server verifies the bearer token and trusted app_metadata admin role before returning data. The app stores refresh/access tokens in EncryptedSharedPreferences, prevents screenshots with FLAG_SECURE, and does not include a service-role key or WebView.

The native Admin APK includes dashboard metrics, participant list/detail and access/profile controls, progress history, audit-log views, server-backed create/edit/delete for learning materials, question banks, questions and app settings, JSON bulk question import/export (1–200 items), and consent-based PDF preview from participant Download folders through the private device-files service. Preview requests are time-limited, audited and require active participant consent. Native tryout scheduling remains on the Website Admin.

Debug artifacts are separate from production-signed releases. The release workflow builds both packages with the same original release keystore. The participant updater only recognizes assets named SuksesSNBT-vMAJOR.MINOR.PATCH.apk and ignores the Admin APK.
