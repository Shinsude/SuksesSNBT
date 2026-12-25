---
name: supabase-guard
description: Gunakan setiap kali menulis atau mengubah kueri Supabase, migrasi, kebijakan RLS, Edge Function, bank soal, kunci jawaban, atau perhitungan skor Sukses SNBT.
---

# Supabase Guard

## Sebelum menulis kueri
1. Periksa skema dan kebijakan RLS yang aktif di Supabase, jangan menebak dari kode.
2. Setiap tabel di `public` wajib `enable row level security` dengan kebijakan eksplisit per operasi.
3. Data milik pengguna dibatasi `(select auth.uid()) = user_id`. Hak admin hanya dibaca dari `app_metadata`, bukan `user_metadata`.
4. `service_role` hanya boleh ada di Edge Function atau server, tidak di web, APK, atau repositori.

## Kunci jawaban
- `questions.correct_answer` dan `questions.explanation` tidak boleh dikirim ke klien sebelum jawaban dikumpulkan.
- Jangan `select *` pada `questions`. Jangan menaruh kunci di berkas JS, aset APK, atau repositori.
- Pembahasan hanya dikembalikan oleh server setelah pengumpulan.

## Skor
- Semua perhitungan skor lewat satu Supabase RPC (misal `submit_attempt`) yang dipakai Web dan Android. Klien mengirim jawaban, bukan skor.
- RPC bersifat idempoten berdasarkan `client_id`, memakai `set search_path = ''`, memeriksa `auth.uid()`, dan `execute` di-revoke dari `public`.
- Rumus skor dan timer tidak diubah kecuali diminta pemilik proyek.

## Subtes dan JSONB
- Kode subtes resmi: `PU, PPU, PBM, PK, PM, LI, LE`.
- Saring lewat kolom biasa sebelum membuka JSONB; ambil hanya kunci yang dipakai.
- Tambah indeks (GIN atau indeks ekspresi) hanya jika `explain (analyze, buffers)` membuktikan perlu.

## Status saat skill dibuat (24 Des 2026)
RPC skor belum ada. Kunci jawaban masih ada di `data/` dan aset APK. Jangan menambah yang baru; migrasikan bertahap.
