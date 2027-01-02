# Sukses SNBT Android — native Kotlin

Aplikasi Android dibangun sebagai dua aplikasi native Kotlin + Jetpack Compose. Tidak memakai Trusted Web Activity (TWA), Android Browser Helper, atau WebView sebagai UI aplikasi.

## Identitas

- Nama aplikasi peserta: Sukses SNBT
- Release application ID: `id.suksessnbt.app`
- Debug application ID: `id.suksessnbt.app.debug`
- Nama aplikasi Admin: Sukses SNBT Admin
- Release Admin application ID: `id.suksessnbt.admin`
- Debug Admin application ID: `id.suksessnbt.admin.debug`
- Versi kandidat: **1.2.0** (versionCode **3**)
- minSdk 24; target/compile SDK 35
- Java 17, Kotlin 2.0.21, Android Gradle Plugin 8.6.1
- UI: Jetpack Compose + Material 3

## Integrasi backend

Aplikasi menggunakan Supabase Auth REST API dan PostgREST melalui OkHttp:

- Login email/kata sandi dan pendaftaran akun.
- Materi tambahan berstatus published dari `learning_materials`.
- Riwayat dan penyimpanan aktivitas pada `progress_entries`.
- Kunci yang dipakai hanya Supabase publishable key; service-role/secret key tidak ditanam di aplikasi.
- Access/refresh token disimpan memakai Android EncryptedSharedPreferences.

Google OAuth native belum diaktifkan: Supabase perlu mengizinkan callback URI aplikasi Android pada Redirect URL allow-list dan konfigurasi provider Google perlu diverifikasi. Jangan menganggap tombol login Google tersedia sebelum konfigurasi tersebut selesai. Reset password dan refresh-session recovery masih menjadi pekerjaan lanjutan.

## Fitur aplikasi peserta

- Login dan pendaftaran email.
- Dashboard peserta dan ringkasan progres.
- Daftar tujuh subtes dan ringkasan topik native.
- Daftar materi tambahan terbit dari Supabase.
- Latihan native pilihan ganda tujuh subtes, skor, dan pembahasan.
- Simulasi mini lintas tujuh subtes.
- Penyimpanan hasil ke tabel progres Supabase untuk akun yang masuk.
- Pengelola file dan berbagi PDF dari folder Download setelah persetujuan peserta.

Bank soal native memuat 105 soal orisinal yang disalin dari bank latihan repository. Mode latihan memilih 14 soal seimbang lintas tujuh subtes; mode tryout memilih 28 soal seimbang dengan timer 105 menit dan menyimpan hasil ke progres akun. Ini belum setara penuh dengan tryout website 70 soal. Sinkronisasi progres memakai kebijakan RLS yang sudah ada; aplikasi tidak mengubah skema, RLS, Auth, atau database.

## Aplikasi Admin native

Modul `:admin-app` menggunakan Supabase Auth dan Edge Function `admin-api`. Server memverifikasi bearer token dan trusted `app_metadata` admin role. Aplikasi menyimpan token menggunakan EncryptedSharedPreferences dan mencegah screenshot data dengan `FLAG_SECURE`.

Fitur mencakup dashboard, daftar/detail peserta, kontrol akses/profil, riwayat progres, audit log, CRUD materi/bank soal/soal/pengaturan, impor/ekspor JSON soal, dan pratinjau PDF yang memerlukan persetujuan aktif peserta melalui layanan `device-files`. Penjadwalan tryout native tetap berada di Website Admin.

## Akses penyimpanan Android

Manifest aplikasi peserta mendeklarasikan `android.permission.MANAGE_EXTERNAL_STORAGE`. Pada Android 11 (API 30) ke atas, izin ini merupakan akses khusus yang harus diaktifkan manual oleh pengguna melalui Pengaturan Android. Akses ini luas; gunakan hanya untuk pengelola file dan berbagi PDF folder Download. Aplikasi Admin tidak meminta izin ini.

Izin lain yang dipertahankan hanya untuk fungsi yang dipakai, seperti jaringan, notifikasi pembaruan, kompatibilitas storage lama, dan background work. Aplikasi peserta tidak meminta kamera, mikrofon, lokasi, kontak, telepon/SMS, Bluetooth, NFC, overlay, akses DND, atau izin memasang aplikasi.

## Build dan pengujian

Jalankan dari direktori `android/`:

```sh
gradle --no-daemon :app:lintDebug :app:testDebugUnitTest :admin-app:lintDebug :admin-app:testDebugUnitTest
gradle --no-daemon :app:assembleDebug :admin-app:assembleDebug
```

APK debug:

- Peserta: `app/build/outputs/apk/debug/app-debug.apk`
- Admin: `admin-app/build/outputs/apk/debug/admin-app-debug.apk`

CI memeriksa lint, unit test, package ID, versi, merged permissions, dan tanda tangan APK. Debug APK memakai debug keystore otomatis dan bukan artefak rilis. Release signing memerlukan signing identity milik owner melalui secret store yang aman; jangan kirim private key atau password melalui chat/Git.

## Belum boleh dinyatakan siap rilis

- Google OAuth callback allow-list dan flow native belum terverifikasi.
- Refresh token otomatis, pemulihan kata sandi, dan pengujian sesi kadaluarsa belum ditutup.
- Bank soal penuh, timer tryout 105 menit, review lengkap, serta sinkronisasi offline belum setara website.
- Belum ada uji emulator/perangkat fisik, aksesibilitas, dan matriks Android.
- Signing release/AAB dan pengujian upgrade belum dilakukan.
- Pengujian autentikasi Admin, CRUD langsung, serta alur PDF end-to-end di perangkat belum selesai.

Jangan menerbitkan release, mengubah konfigurasi Supabase Production, atau mengubah backend/RLS/database tanpa persetujuan owner.
