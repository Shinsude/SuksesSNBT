# Sukses SNBT Android — debug build

Aplikasi Android saat ini adalah pembungkus Trusted Web Activity (TWA) berbasis Android Browser Helper yang membuka PWA melalui HTTPS. Website tetap menjadi sumber UI dan fitur peserta; proyek Android tidak menggandakan alur autentikasi, materi, latihan, atau penyimpanan.

## Identitas dan versi
- Nama launcher: Sukses SNBT
- Release application ID: `id.suksessnbt.app`
- Debug application ID: `id.suksessnbt.app.debug` (suffix agar dapat dipasang berdampingan)
- Versi dasar: `1.0.0`, versionCode `1`; versi debug: `1.0.0-debug`
- Host: `https://suksessnbt.vercel.app/`
- minSdk 24; target/compile SDK 35
- Java 17; Android Gradle Plugin 8.6.1; Gradle 8.7
- Android Browser Helper 2.5.0

## Build lokal
Prasyarat: JDK 17, Android SDK platform 35 dan build-tools 35.0.0, Gradle 8.7.
```sh
cd android
gradle --no-daemon :app:lintDebug :app:testDebugUnitTest
gradle --no-daemon :app:assembleDebug
```
APK: `android/app/build/outputs/apk/debug/app-debug.apk`

Debug build ditandatangani otomatis dengan debug keystore lokal Gradle. Sertifikat debug tidak boleh digunakan sebagai identitas rilis.

## CI
Workflow: `.github/workflows/build-apk.yml`
- Memeriksa identitas Android dan keberadaan ikon PWA.
- Menjalankan Android lint dan unit-test task.
- Membangun debug APK.
- Memverifikasi application ID, versionName, dan tanda tangan APK.
- Menghitung SHA-256 APK dan mengunggah APK + checksum sebagai artifact selama 14 hari.

Belum ada release keystore atau secret signing di repository. Karena signing configuration milik owner belum tersedia, release APK/AAB bertanda tangan belum dapat diterbitkan.

## Branding dan permission
Launcher menggunakan ikon PWA 512px di resource mipmap; splash memakai ikon tersebut dengan latar `#F3F8FC`; warna tema/status bar mengikuti PWA `#2563eb`; font native sans-serif. Manifest Android hanya meminta permission INTERNET. Notifikasi dinonaktifkan dan tidak ada runtime permission notifikasi.

## Batasan yang belum ditutup
1. **Digital Asset Links belum tersedia/terverifikasi** di `/.well-known/assetlinks.json`. Jangan menganggap TWA fullscreen/domain verification aktif; Android Browser Helper dapat jatuh kembali ke Custom Tab.
2. Belum ada bukti pengujian instalasi, upgrade, login Google OAuth/callback, logout, alur latihan/tryout, atau pemulihan koneksi pada emulator/perangkat fisik.
3. TWA mengandalkan perilaku PWA/website dan browser Chrome; wrapper ini tidak menggunakan native WebView bridge.
4. Belum ada bukti audit menyeluruh endpoint/RLS/token/session backend dari APK. Keberhasilan build bukan sertifikasi keamanan autentikasi.
5. Modul Android belum memiliki test source khusus; `testDebugUnitTest` adalah gate Gradle, bukan bukti cakupan end-to-end.
6. Release signing key belum tersedia. Jangan meminta owner mengirim private key/password melalui chat atau memasukkannya ke Git.

## Prosedur instalasi debug
1. Unduh artifact `suksessnbt-android-debug-<run>` dari GitHub Actions.
2. Ekstrak ZIP, lalu verifikasi SHA-256 APK dengan `SHA256SUMS.txt` (Windows PowerShell: `Get-FileHash .\\app-debug.apk -Algorithm SHA256`).
3. Pindahkan APK ke Android, buka file, dan izinkan pemasangan dari sumber tersebut bila Android meminta.
4. Instal dan jalankan **Sukses SNBT**. Build debug memakai package `id.suksessnbt.app.debug`.
5. Uji login, navigasi, materi, latihan/tryout, simpan progres, logout, dan kondisi offline/online. Catat versi Android/browser dan screenshot tanpa token atau data pribadi.

## Syarat rilis
Owner perlu menyediakan signing identity melalui penyimpanan secret yang aman, menetapkan fingerprint SHA-256, menyiapkan Digital Asset Links pada domain produksi dengan persetujuan owner, memvalidasi OAuth redirect/callback, menjalankan tes perangkat, dan menyetujui publikasi. Jangan mengubah backend/database atau production untuk menyelesaikan build debug.
