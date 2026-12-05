# Audit & QA Website User — SNBT Learning Center

Tanggal audit: 4 Desember 2026  
Branch: `feature/student-learning-center`  
Baseline pembanding: `main`  
Target: Preview Vercel saja. Tidak ada perubahan ke Production, schema Supabase, migration, RLS, Auth settings, atau Edge Function production.

## Ringkasan

Audit repository dan konfigurasi Supabase dilakukan secara statis melalui GitHub/Supabase MCP. Branch pengembangan memuat 60 halaman HTML (termasuk 45 halaman pertemuan materi) dan aset PWA. Hasil deployment preview terakhir yang terpantau: `READY`. Status deployment bukan bukti uji browser atau perangkat.

### Status utama

| Area | Status | Bukti / catatan |
|---|---|---|
| Struktur halaman | LULUS (inventaris) | Tree GitHub branch mencatat 60 file HTML. |
| Materi tujuh subtes | LULUS (keberadaan halaman) | PU 9 pertemuan; PPU, PBM, PK, PenMat, Literasi Indonesia, Literasi Inggris masing-masing 6 pertemuan. |
| Navigasi APK | DIPERBAIKI di branch | Tidak ada file `suksessnbt.apk` di tree; tautan unduh pada `index.html` dan `materi.html` diganti ke materi website. |
| Login email/password, daftar, reset | BELUM DIUJI E2E | UI dan alur client sudah ada; belum ada uji akun nyata/email callback di browser. |
| Google OAuth | BELUM DIUJI E2E | Implementasi dipertahankan; konfigurasi redirect dan provider belum diuji di preview. |
| Logout | BELUM DIUJI E2E | Handler signOut ada pada dashboard; belum diuji dengan sesi browser. |
| Dashboard | SEBAGIAN | getUser, upsert profile, dan baca 20 progres terakhir tersedia; belum uji akun nyata. |
| Riwayat | SEBAGIAN | Pagination, filter, ringkasan tersedia; belum uji multi-akun/pagination browser. |
| Latihan lokal 7 subtes | GAGAL (keamanan kunci) | 28 soal dan kunci jawaban berada di `js/latihan.js`, sehingga dapat dibaca dari browser. |
| Latihan server-side | GAGAL (keamanan endpoint) | Edge Function `student-practice-preview` terdaftar `verify_jwt=false`, memakai service-role/secret, CORS wildcard, dan menyediakan `check-answer` tanpa autentikasi. Panggilan berulang untuk setiap opsi memungkinkan enumerasi kunci. Tidak diubah karena target larangan perubahan keamanan production. |
| Tryout penuh | GAGAL / BELUM TERSEDIA | Tidak ada halaman `tryout.html` pada tree; tidak ada alur simulasi lengkap yang dapat diverifikasi. |
| Penyimpanan progres | SEBAGIAN | Latihan berusaha insert ke `progress_entries`; belum uji persistence end-to-end. Skor dihitung di client dan tidak boleh dianggap tervalidasi server. |
| Isolasi data peserta | LULUS (inspeksi policy), BELUM DIUJI E2E | RLS profiles/progress memakai `auth.uid() = id/user_id`; perlu tes dua akun terpisah untuk bukti perilaku runtime. |
| Jawaban benar tidak bocor | GAGAL | Kunci soal lokal terbuka di JS; endpoint practice juga dapat dipakai tanpa JWT untuk enumerasi jawaban. |
| PWA manifest | LULUS (statis) | Manifest, ikon 192/512, maskable, scope dan start_url tersedia. |
| Offline cache | SEBAGIAN | Service worker network-first untuk navigasi, stale-while-revalidate aset, halaman privat dikecualikan. Belum uji offline di browser. |
| Responsive desktop/tablet/mobile | BELUM DIUJI | Ada media queries, tetapi tidak ada screenshot/visual regression atau uji perangkat aktual. |
| SEO/sitemap/robots | SEBAGIAN | Metadata SEO ditemukan di halaman publik; sitemap/robots belum diverifikasi secara menyeluruh. |

## Kontrak Supabase yang diverifikasi (read-only)

Project: `yogtbxautvovqazmthwn`.

Tabel yang teramati:
- `profiles`: id, display_name, created_at, updated_at.
- `progress_entries`: id, user_id, client_id, activity_type, label, score, correct_count, wrong_count, blank_count, total_count, completed_at, details, created_at.
- `learning_materials`: id, title, description, category, content, status, sort_order, created_by, created_at, updated_at.
- `question_banks`: id, title, subject, description, status, created_by, created_at, updated_at.
- `questions`: id, bank_id, prompt, options, correct_answer, explanation, difficulty, sort_order, created_at, updated_at.
- `app_settings` dan `admin_audit_logs`.

Jumlah data saat audit: profiles 2; progress_entries 2; learning_materials 0; question_banks 0; questions 0. Karena tabel bank soal dan materi kosong, website tidak dapat menganggap konten database sudah menjadi sumber aktif. Jangan membuat schema/policy baru untuk menutup gap ini tanpa persetujuan dan kontrak resmi.

Kebijakan RLS yang diperiksa:
- profiles SELECT/INSERT/UPDATE dibatasi ke id pengguna aktif.
- progress_entries SELECT/INSERT/UPDATE/DELETE dibatasi ke user_id pengguna aktif.
- question_banks/questions pengelolaan dibatasi role admin melalui app_metadata; publik hanya dapat membaca bank published. Tidak ada policy peserta untuk membaca tabel questions secara langsung, sesuai pendekatan answer key private.
- Tidak ada perubahan policy yang dilakukan.

Temuan advisor yang dicatat:
- Leaked password protection nonaktif (perlu keputusan pemilik project; tidak diubah).
- Index duplikat di questions.
- Beberapa policy SELECT permissive overlap untuk materi/bank.
- admin_audit_logs RLS aktif tanpa policy.
Semua temuan database dibiarkan apa adanya sesuai batas kewenangan perintah ini.

## Perubahan kode pada branch ini

1. Service Worker memasukkan `/riwayat.html` ke daftar halaman privat dan menaikkan versi cache ke v3 agar cache lama dibersihkan.
2. UI login ditambah mode daftar, masuk email/password, lupa kata sandi, dan form kata sandi baru; Google OAuth tetap tersedia.
3. Redirect signup/OAuth disetel ke origin agar callback mengikuti konfigurasi site URL Supabase.
4. Tautan unduh APK yang file-nya tidak tersedia diganti menjadi tautan belajar melalui website.

## QA yang wajib dilakukan sebelum merge

| ID | Alur | Langkah bukti | Status |
|---|---|---|---|
| AUTH-01 | Daftar email | Daftar akun baru; periksa email verifikasi; pastikan sesi sesuai konfigurasi | Belum diuji |
| AUTH-02 | Login email | Login akun valid dan invalid; cek pesan dan redirect | Belum diuji |
| AUTH-03 | Google OAuth | Uji redirect dari preview dan kembali ke dashboard | Belum diuji |
| AUTH-04 | Reset password | Minta email reset, buka link, simpan password baru, login ulang | Belum diuji |
| AUTH-05 | Logout | Logout, lalu akses dashboard/riwayat dengan URL langsung | Belum diuji |
| DATA-01 | Isolasi akun | Dua akun A/B; A buat progres, B tidak boleh membaca/mengubah/menghapus progres A | Belum diuji |
| DASH-01 | Dashboard | Profil, statistik, empty/error state, dan riwayat | Belum diuji |
| PRACTICE-01 | Latihan | Semua 7 subtes, timer, jawaban, hasil, pembahasan, retry | Belum diuji browser |
| PRACTICE-02 | Kunci jawaban | Periksa source JS dan endpoint; tidak boleh dapat enumerasi tanpa otorisasi | Gagal saat audit |
| TRYOUT-01 | Tryout penuh | Timer, navigasi, tandai soal, simpan jawaban, submit, evaluasi, riwayat | Gagal: implementasi belum ditemukan |
| HISTORY-01 | Riwayat | Filter, pagination, tanggal null, skor null, akun kosong | Belum diuji browser |
| PWA-01 | Install/offline | Install PWA; buka materi offline; pastikan login/dashboard/riwayat tidak di-cache | Belum diuji browser |
| RESP-01 | Responsive | Uji 360px, 768px, 1280px; cek overflow, menu, tombol, form | Belum diuji |
| NAV-01 | Link | Klik seluruh navigasi dan tautan internal, termasuk lesson-to-lesson | Sebagian inspeksi statis; belum full crawl |
| SEO-01 | SEO | Periksa robots.txt, sitemap.xml, canonical, noindex halaman privat | Belum diuji |

## Batasan dan keputusan keamanan

- Jangan menggunakan Edge Function `student-practice-preview` untuk fitur peserta sampai autentikasi JWT, otorisasi, rate limit, dan mekanisme pemeriksaan jawaban disetujui serta diamankan oleh pemilik backend.
- Jangan mengirim correct_answer, skor yang belum diverifikasi, atau answer details ke client sebagai sumber kebenaran.
- Jangan mengubah Supabase production, Auth settings, schema, migration, RLS, ataupun Edge Function pada rangkaian audit ini.
- Tryout dan bank soal aman memerlukan kontrak backend resmi. Tidak dibuat dengan menebak tabel/kolom baru.
- PR harus tetap draft sampai semua tes E2E, dua-akun isolation test, security review, dan responsive browser test lulus.

## Bukti audit

- Repository: https://github.com/Shinsude/SuksesSNBT
- Branch: `feature/student-learning-center`
- Preview: https://suksessnbt-1jkdfj2xd-ai-ced3.vercel.app
- Supabase project ref: `yogtbxautvovqazmthwn`
- Bukti struktur: Git tree pada commit audit.
- Bukti database: read-only list_tables, list_migrations, get_issues, pg_policies, dan source Edge Function.
- Bukti deploy: Vercel deployment target preview berstatus READY; bukan bukti E2E.

## Tindak lanjut audit kode — 5 Desember 2026

Pemeriksaan ulang terhadap implementasi dashboard dan riwayat menemukan dua masalah akurasi metrik yang dapat diperbaiki tanpa menyentuh backend:

1. **Skor kosong terbaca sebagai 0.** JavaScript `Number(null)` menghasilkan 0, sehingga aktivitas tanpa skor dapat ditampilkan sebagai 0/100 dan ikut menurunkan rata-rata. Diperbaiki di `js/riwayat.js`: nilai null/kosong sekarang ditampilkan sebagai “—” dan dikeluarkan dari agregasi skor.
2. **Cakupan ringkasan tidak dinyatakan.** Dashboard hanya mengambil 20 aktivitas terbaru; halaman riwayat menghitung ringkasan dari halaman data yang sudah dimuat, bukan seluruh histori tanpa batas. Label diperjelas menjadi “Aktivitas terbaru (maks. 20)” di dashboard dan “aktivitas termuat” pada ringkasan riwayat agar tidak menyiratkan total seluruh histori.
3. **Tanggal tidak valid.** Formatter riwayat kini memeriksa validitas tanggal sebelum memformat agar data timestamp yang rusak tidak menyebabkan `RangeError` saat render.

Status validasi perubahan: **kode diperbarui pada branch**; belum ada runtime/browser test. Belum ada test runner atau direktori test pada repository saat audit ulang (tree branch berisi 85 entri dan tidak memuat `package.json`, Playwright, Vitest, Jest, atau workflow test). Karena itu perubahan belum boleh diberi status lulus pengujian otomatis.

### Temuan yang tetap memblokir rilis

- Kunci jawaban masih disertakan di `js/latihan.js`; ini bukan sekadar risiko teoretis, karena file dikirim ke browser peserta.
- Fungsi `student-practice-preview` masih tercatat tanpa verifikasi JWT dan menyediakan pemeriksaan jawaban publik; perlu penanganan backend oleh pemilik project dengan kontrak yang disetujui.
- Belum ada halaman/alur tryout penuh dan data tabel materi/bank soal/soal masih kosong pada pemeriksaan sebelumnya.
- Login/OAuth/reset, isolasi dua akun, PWA offline, serta responsive desktop/tablet/mobile belum diuji melalui browser nyata.

Tidak ada perubahan production, schema, RLS, Auth setting, atau Edge Function pada tindak lanjut ini.
