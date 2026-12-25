---
name: android-native-tryout
description: Gunakan setiap kali mengembangkan aplikasi Android Sukses SNBT (Kotlin, Compose), terutama layar tryout, penyimpanan lokal, atau autentikasi Supabase.
---

# Android Native Tryout

## Offline-first
- Room (SQLite) adalah sumber kebenaran selama tryout: simpan tiap jawaban, sisa waktu, dan subtes aktif saat berubah.
- Tryout harus pulih setelah aplikasi ditutup paksa atau HP mati.
- Timer berbasis waktu selesai dengan `SystemClock.elapsedRealtime()`; tangani reboot.
- Sinkronisasi lewat WorkManager, idempoten dengan `client_id`. Skor final dari RPC server; offline tampilkan "menunggu sinkronisasi".
- Migrasi Room wajib eksplisit, tanpa `fallbackToDestructiveMigration`.

## Anti-screenshot
- Pasang `WindowManager.LayoutParams.FLAG_SECURE` di layar tryout dan pembahasan, lepas saat keluar.
- Ini pencegah, bukan jaminan keamanan.

## Supabase Auth
- Token di `EncryptedSharedPreferences`; jangan di-log.
- Refresh sebelum kedaluwarsa, satu refresh pada satu waktu, simpan refresh token baru.
- Jika refresh ditolak, minta login ulang tanpa menghapus jawaban lokal.
- APK hanya memakai publishable/anon key.

## Izin
- Minta izin seminimal mungkin untuk fitur belajar. Dilarang menambah izin SMS, log panggilan, kontak, lokasi latar belakang, kamera, atau mikrofon tanpa fitur belajar yang jelas dan persetujuan pemilik proyek.

## Status saat skill dibuat (24 Des 2026)
Room dan FLAG_SECURE belum diterapkan.
