---
name: cross-platform-sync
description: Gunakan setiap kali skema database, RLS, RPC, Edge Function, atau bentuk JSON respons Supabase berubah, agar APK lama tidak crash.
---

# Cross-Platform Sync

APK yang sudah terpasang tidak ikut ter-update. Server harus tetap melayaninya.

## Pemeriksaan "what could break" (tulis hasilnya di deskripsi PR)
1. Cari nama tabel, kolom, RPC yang diubah di `js/`, `android/`, `supabase/functions/`, `tests/`.
2. Periksa juga kode pada tag rilis APK yang masih dipakai, bukan hanya `main`.
3. Untuk tiap perubahan jawab: APK lama crash, data hilang, atau fitur mati?

## Aturan migrasi
- Aditif dulu: kolom baru nullable atau punya default.
- Dilarang langsung rename, drop, ganti tipe, atau menambah `not null` tanpa default.
- RPC yang berubah tanda tangan atau bentuk respons dibuat versi baru (`_v2`); versi lama tetap hidup.
- Hapus yang lama hanya setelah semua APK pemakainya di bawah versi minimum.

## Versi minimum APK
- Periksa `versionCode` di `android/app/build.gradle`.
- Versi minimum disimpan di server dan bisa dibaca tanpa login (RPC khusus, karena `app_settings` hanya untuk admin). APK di bawahnya menampilkan layar wajib update, bukan crash.
- Parser Android harus mengabaikan field tak dikenal dan menangani null.

## Status saat skill dibuat (24 Des 2026)
Pemeriksaan versi minimum belum dipastikan ada; `AppUpdateManager.kt` menangani notifikasi update. Verifikasi sebelum membuat perubahan yang memutus kompatibilitas.
