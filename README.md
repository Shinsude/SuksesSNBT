# Sukses SNBT — Learning Center

Platform belajar mandiri UTBK-SNBT berbasis HTML, CSS, dan JavaScript statis, dengan Progressive Web App (PWA), dashboard administrasi, backend Supabase, dan aplikasi Android native.

## Komponen utama

- **Website User:** beranda, materi, latihan, simulasi, progres, dan akun peserta.
- **Website Admin:** pengelolaan peserta, materi, bank soal, soal, pengaturan, dan audit.
- **Android native User:** Kotlin + Jetpack Compose, package `id.suksessnbt.app`.
- **Android native Admin:** Kotlin + Jetpack Compose, package `id.suksessnbt.admin`.
- **Backend:** Supabase Auth, Postgres, RLS, Storage, dan Edge Functions.

Aplikasi Android bukan TWA, bukan WebView wrapper, dan bukan PWA yang dibungkus.

## Fitur website

- Materi: katalog tujuh subtes dan rangkaian pertemuan pembelajaran.
- Latihan: 105 soal latihan orisinal, masing-masing 15 soal untuk PU, PPU, PBM, PK, Penalaran Matematika, Literasi Bahasa Indonesia, dan Literasi Bahasa Inggris.
- Paket latihan: paket dasar dan pendalaman untuk setiap subtes.
- Tryout website: simulasi komprehensif 70 soal dengan timer 105 menit. Ini latihan buatan platform, bukan ujian resmi atau prediksi nilai resmi SNBT.
- Progres: riwayat hasil lokal dan sinkronisasi ke akun.
- Akun: login Google, registrasi email/password, logout, dan pemulihan kata sandi Supabase. Seluruh alur autentikasi tetap memerlukan QA end-to-end.

## Android native

Dua modul Gradle tersedia pada folder `android/`:

- `:app` — aplikasi peserta, debug ID `id.suksessnbt.app.debug`.
- `:admin-app` — aplikasi administrasi, debug ID `id.suksessnbt.admin.debug`.
- Versi kandidat: **1.2.0**, versionCode **3**.
- Java 17, Kotlin 2.0.21, Android Gradle Plugin 8.6.1, compile/target SDK 35.

Aplikasi peserta menyediakan autentikasi email, dashboard, materi, latihan tujuh subtes, simulasi mini, progres, pengelola file dan berbagi PDF berbasis persetujuan peserta. Aplikasi Admin menyediakan dashboard, manajemen peserta, materi, bank soal, soal, pengaturan, audit, dan pratinjau PDF dengan persetujuan aktif peserta.

Izin `MANAGE_EXTERNAL_STORAGE` dipertahankan khusus untuk pengelola file dan fitur berbagi folder Download. Izin ini harus diaktifkan manual oleh pengguna pada Pengaturan Android dan tidak diminta otomatis. Manifest peserta tidak meminta kamera, mikrofon, lokasi, kontak, SMS/log panggilan, Bluetooth, NFC, overlay, atau izin instalasi aplikasi. APK Admin tidak meminta akses semua file.

Build dan pengujian dari direktori `android/`:

```sh
gradle --no-daemon :app:lintDebug :app:testDebugUnitTest :admin-app:lintDebug :admin-app:testDebugUnitTest
gradle --no-daemon :app:assembleDebug :admin-app:assembleDebug
```

CI native pada kandidat integrasi menjalankan lint, unit test, build dua APK, pemeriksaan package identity, merged permissions, signature, dan upload artifact. Kandidat saat ini sudah lulus workflow Android; artifact debug bukan release-signed.

**Belum siap dinyatakan sebagai rilis produksi:** pengujian perangkat fisik, OAuth callback native, pemulihan sesi, QA Admin terautentikasi end-to-end, signing release, dan pengujian upgrade belum diverifikasi. Lihat `android/README.md` dan `android/RELEASE.md`.

## Jalankan website lokal

Jalankan server statis dari root repositori:

```sh
python3 -m http.server 8080
```

Buka `http://localhost:8080`. Service worker dan instalasi PWA memerlukan HTTPS pada deployment; localhost juga dianggap secure context oleh browser.

## Supabase

- Project ref: `yogtbxautvovqazmthwn`.
- Supabase Auth mengelola sesi pengguna.
- Tabel progres, materi, bank soal, dan data perangkat memakai RLS sesuai model akses.
- Hanya URL dan publishable key yang boleh masuk ke klien publik. Jangan pernah mengekspos service-role/secret key atau kredensial database ke browser maupun APK.
- Bucket `snbt-device-files` bersifat private, hanya menerima PDF, dan memiliki batas 25 MiB.
- Security Advisor masih mencatat leaked-password protection yang belum aktif serta dua fungsi SECURITY DEFINER yang sudah ditinjau; jangan menganggap semua peringatan keamanan telah selesai.

## Verifikasi

Pemeriksaan repository:

```sh
python3 scripts/verify_site.py
python3 scripts/verify_android_config.py
find js data scripts -type f -name '*.js' -print0 | xargs -0 -r -n1 node --check
node scripts/verify_content.js
node scripts/verify_interactions.js
node scripts/verify_auth.js
node scripts/verify_admin.js
node scripts/verify_device_files.js
```

GitHub Actions menjalankan pemeriksaan statis, kontrak backend, keamanan device-file, migrasi, SEO, dan build Android. Pemeriksaan statis/kontrak tidak menggantikan browser E2E, uji akun terautentikasi, atau uji perangkat fisik.

## Branch dan rilis

- `main` adalah sumber website produksi.
- `integrasi-snbt-learning-center-2026-11` adalah baseline pengembangan.
- `integrate/native-android-reconcile-2027-01-01` adalah kandidat rekonsiliasi Android yang diajukan melalui PR #65.
- Jangan merge ke `main`, mempromosikan deployment, menerbitkan APK, atau mengubah konfigurasi/data Supabase Production sebelum QA dan persetujuan pemilik proyek.
- Jangan menaruh keystore, private key, password, atau service-role key di repository atau percakapan.
