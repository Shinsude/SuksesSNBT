# P0 Final Execution Report — SNBT Learning Center

**Tanggal audit:** 1 Desember 2026  
**Repository:** `Shinsude/SuksesSNBT`  
**Branch integrasi:** `integrasi-snbt-learning-center-2026-11`  
**Branch laporan:** `docs/p0-final-execution-report-2026-12-01`  
**Keputusan:** **P0 OPEN — NO-GO untuk penutupan P0 dan belum aman menyatakan siap P1.**

## 1. Ringkasan eksekutif

Audit dilakukan melalui koneksi GitHub, Supabase, dan Floot yang tersedia. Tidak ada perubahan ke `main`, schema/data produksi, Supabase Auth, maupun Edge Function produksi. Tidak ada PR yang di-merge.

Pekerjaan yang selesai pada rangkaian ini:
- Memeriksa ulang branch, perbandingan commit, 23 commit yang hanya ada di `main`, daftar file yang berubah, serta 16 file yang berubah di kedua sisi.
- Memeriksa PR #9 dan workflow CI-nya: job `verify` selesai dengan **success**, seluruh 9 pemeriksaan proyek berhasil.
- Mengambil daftar migration aktual dari Supabase, schema tabel, policy RLS, grant tabel, index, dan Security Advisor.
- Membandingkan metadata/source Edge Function produksi dan preview.
- Menginventarisasi proyek Floot yang dapat diakses.
- Menyiapkan laporan final ini melalui branch dan PR tersendiri.

Belum ada perbaikan runtime atau database yang aman untuk diterapkan tanpa menyelesaikan migration drift dan/atau memperoleh otorisasi pemilik. Tidak dibuat patch rate limiter semu berbasis memory karena tidak terdistribusi dan tidak melindungi endpoint lintas instance.

## 2. Inventaris platform

| Platform | Identitas / status yang diperiksa |
|---|---|
| GitHub | `Shinsude/SuksesSNBT`, default branch `main`; izin koneksi repository admin/maintain/push tersedia |
| Integrasi | `integrasi-snbt-learning-center-2026-11`, HEAD `09f44f2d7b7c32755d54970e0d10eec19062082e` |
| Produksi Git | `main`, HEAD `e457737d8f9a946b63b6172516f6b675bb7e2a67` |
| Supabase | project `yogtbxautvovqazmthwn`, region Singapore, status sebelumnya `ACTIVE_HEALTHY` |
| Vercel | project `suksessnbt`; Preview integrasi terakhir yang dicatat READY; production tetap berasal dari `main` |
| Floot | proyek `SNBT Learning Center` (ID `c046b596-40b8-4741-85a7-afe2b91f721f`) dan `Fajrin Agency Sales Dashboard`; tidak ditemukan proyek terpisah bernama APK Admin |

## 3. Baseline GitHub dan peta branch

Branch yang terlihat pada pencarian:
- `main`
- `integrasi-snbt-learning-center-2026-11`
- `baseline/p0-architecture-2026-11-30`
- `chore/p0-ci-reconciliation`
- `docs/branch-protection-p0`
- `docs/p0-audit-findings-2026-11-30`
- `docs/p0-status-refresh-2026-12-01`
- `docs/p0-verification-2026-12-01`
- `docs/p0-final-execution-report-2026-12-01` (branch laporan ini)
- `feat/remote-learning-history`
- `feature/student-learning-center`
- `pengembangan-snbt-learning-center`

Status compare `main...integrasi-snbt-learning-center-2026-11`:
- Integration ahead **297** commit.
- Integration behind **23** commit.
- Status **diverged**.
- Merge base `afc079e4433c3c5e76525b9607cf269f89badf45`.

### 3.1 Dua puluh tiga commit yang hanya ada di main

| # | SHA pendek | Subjek commit |
|---:|---|---|
| 1 | `da9d771c16` | feat: add Supabase browser client with publishable key |
| 2 | `5bb3b63688` | feat: add Google sign-in flow for students |
| 3 | `d1f6f442e4` | feat: add student dashboard and progress history |
| 4 | `16dbb270af` | feat: add student login page |
| 5 | `e2c0d06533` | feat: add student dashboard page |
| 6 | `2120145c29` | feat: add student login link to homepage |
| 7 | `7d8fb63297` | feat: add student login link to materials page |
| 8 | `ed03325cdf` | fix: exclude unscored activities from dashboard average |
| 9 | `f60cfd6661` | feat: route signed-in visitors to their dashboard |
| 10 | `4d37f4ea4b` | fix: return OAuth to the configured site URL |
| 11 | `3483299752` | feat: redirect signed-in homepage visitors to dashboard |
| 12 | `72c6042e6a` | feat: add interactive SNBT practice page |
| 13 | `42661efb43` | feat: add 10-question PU practice with scoring and progress saving |
| 14 | `bffc2da51d` | feat: link interactive practice from materials page |
| 15 | `e2b7343695` | feat: add service worker and offline page for PWA offline support |
| 16 | `8658fd0177` | chore: integrate auth pages with PWA (noindex, skip-link, manifest, SW privacy) |
| 17 | `c306833025` | seo: add canonical, Open Graph, twitter-card and meta descriptions across all public pages |
| 18 | `708998bf3f` | seo: add BreadcrumbList and LearningResource structured data to all public pages |
| 19 | `7d52f07171` | perf: defer non-module scripts to avoid render blocking |
| 20 | `b65226bb79` | SEO: optimasi judul, breadcrumb, FAQ, dan konten materi UTBK-SNBT |
| 21 | `3a3c8fbf4c` | SEO: tambah pillar content panduan SNBT dan kumpulan contoh soal |
| 22 | `6baae069fc` | SEO: optimasi halaman latihan dan perbarui lastmod sitemap |
| 23 | `e457737d8f` | SEO: tambah kamus istilah dan latihan interaktif 7 subtes |

### 3.2 Peta file dan rencana rekonsiliasi

Compare file menunjukkan 71 path berubah pada sisi `main`, 78 path berubah pada sisi integration, dengan 16 path overlap:
`css/materi.css`, `index.html`, `js/latihan.js`, `js/main.js`, `js/supabase-client.js`, `latihan.html`, `materi.html`, `materi/literasi-indonesia.html`, `materi/literasi-inggris.html`, `materi/pbm.html`, `materi/penalaran-matematika.html`, `materi/penalaran-umum.html`, `materi/pk.html`, `materi/ppu-pertemuan-1.html`, `materi/ppu.html`, dan `offline.html`.

Main juga memiliki halaman/fitur yang tidak boleh hilang saat rekonsiliasi: `contoh-soal-snbt.html`, `kamus-istilah-snbt.html`, `panduan-snbt.html`, `dashboard.html`, `login.html`, `js/dashboard.js`, `js/login.js`, `js/auth-redirect.js`, `css/pillar.css`, `sitemap.xml`, dan `sw.js`, serta penambahan SEO/structured data di banyak halaman materi.

**Rencana aman (belum dieksekusi):**
1. Buat branch rekonsiliasi dari integration terbaru, bukan dari `main`.
2. Bawa halaman SEO/konten baru yang tidak berkonflik sebagai commit terisolasi; verifikasi canonical, structured data, sitemap, internal links, dan asset PWA.
3. Untuk 16 file overlap, lakukan review konten dan fungsi per file; jangan salin file utuh. Pertahankan alur autentikasi, client Supabase, progress, dan tryout integration sambil mengadaptasi metadata/konten SEO dari main.
4. Uji seluruh halaman materi dan tujuh subtes latihan setelah setiap kelompok adaptasi.
5. Ajukan PR menuju integration; jangan merge otomatis. Keputusan merge ke `main` adalah release terpisah setelah seluruh P0 selesai.

### 3.2.1 Hasil inspeksi konten pada 16 file overlap

Konten kedua sisi diambil untuk seluruh 16 path overlap (16 pasangan file) dan dibandingkan berdasarkan baris. Ringkasan temuan:
- `index.html`: kedua sisi berbeda pada title, description, dan theme color; metadata SEO dari main perlu digabung dengan layout/brand integration, bukan mengganti file.
- `js/latihan.js` dan `latihan.html`: perbedaan arsitektur paling besar. Main memiliki implementasi latihan interaktif tujuh subtes dan integrasi Supabase; integration memakai shell latihan ringkas yang terhubung ke desain dan alur yang sudah ada. Port fitur perlu adaptasi, bukan overwrite.
- `js/supabase-client.js`: main memakai ES module dan inisialisasi client langsung; integration memakai konfigurasi global `window.SNBT_SUPABASE_CONFIG`/SDK global. Mengganti file dengan versi main dapat memutus seluruh halaman yang bergantung pada global client.
- `js/main.js`: fungsi navigasi serupa tetapi format/struktur berbeda; integrasi perlu mempertahankan binding elemen dan handler yang dipakai semua halaman.
- `materi.html` dan enam halaman kategori materi yang dibandingkan: main membawa canonical dan metadata SEO yang lebih lengkap; integration membawa CSS design-system/UX yang tidak boleh hilang.
- `css/materi.css`: main menambahkan gaya breadcrumb; integration memiliki aturan visual yang perlu dipertahankan.
- `materi/ppu-pertemuan-1.html`: main 216 baris vs integration 60 baris; indikasi kuat konten materi main jauh lebih lengkap, sehingga konten substantif harus dipertahankan saat menyesuaikan kerangka integration.
- `offline.html`: main membawa metadata robots/noindex dan title/brand; integration memiliki wiring manifest/PWA yang harus tetap berjalan.
- Halaman `materi/literasi-indonesia.html`, `materi/literasi-inggris.html`, `materi/pbm.html`, `materi/penalaran-matematika.html`, `materi/penalaran-umum.html`, `materi/pk.html`, dan `materi/ppu.html` memiliki metadata SEO/canonical lebih kaya di main, sementara integration memiliki CSS/UX lokal yang harus dipertahankan.

Kesimpulan inspeksi: jangan cherry-pick commit yang mengganti file overlap secara utuh. Bawa metadata SEO secara terarah, port fitur latihan dalam adapter yang sesuai dengan client integration, dan gabungkan isi materi per section. Pemeriksaan ini membandingkan isi file/baris dan mengidentifikasi area konflik; belum merupakan review editorial setiap paragraf atau browser QA.

### 3.3 PR #9 dan workflow

PR #9 — [docs: refresh P0 status after latest audit](https://github.com/Shinsude/SuksesSNBT/pull/9)
- Status: OPEN, belum merged.
- Base: integration.
- Head: `docs/p0-status-refresh-2026-12-01`.
- Perubahan: satu dokumen audit, 101 baris tambahan.
- Workflow run #305 (ID `46651953810`): **success**.
- Job `verify`: seluruh langkah selesai sukses, termasuk tautan/PWA, Android TWA, JS syntax, question bank, tryout, keamanan bank soal, progress ownership/offline retention, auth wiring, dan Admin authorization/CRUD/audit contract.

PR #9 tidak diubah. PR #8 sebelumnya telah merged ke integration dengan CI sukses; PR #9 tetap menunggu review/keputusan pemilik.

### 3.4 Branch protection

- Endpoint rulesets repository mengembalikan array kosong.
- Pembacaan legacy branch protection ditolak koneksi GitHub dengan HTTP 403 (permission integration tidak mencakup endpoint administrasi tersebut). Audit sebelumnya mencatat `protected: false` untuk `main` dan integration.
- Tidak ada aturan perlindungan yang dapat dipastikan aktif saat ini.

**Tindakan pemilik:** di GitHub Settings, aktifkan PR wajib untuk `main` dan integration; wajibkan status check `verify`; blokir force-push dan penghapusan branch; wajibkan review independen bila reviewer tersedia. Jangan jadikan status CI saja sebagai pengganti review keamanan.

## 4. Supabase migration drift

Database mencatat delapan migration berikut:

| Version database | Nama |
|---|---|
| `20261114100705` | `snbt_user_progress` |
| `20261115181922` | `harden_snbt_table_permissions` |
| `20261124014412` | `create_admin_content_management` |
| `20261124014622` | `lock_content_tables_to_admin_and_index_owners` |
| `20261124014643` | `optimize_content_admin_rls_policies` |
| `20261124020338` | `publish_learning_content_read_access` |
| `20261124020432` | `keep_answer_keys_private` |
| `20261124021643` | `admin_audit_trail_and_content_indexes` |

Branch integration hanya melacak dua file:
- `supabase/migrations/202611140001_snbt_user_progress.sql`
- `supabase/migrations/20261116000000_harden_snbt_table_permissions.sql`

Nama migration cocok secara semantik untuk dua entri pertama, tetapi versi file repository berbeda dari versi yang tercatat pada database. Enam migration terakhir belum memiliki SQL historis yang dapat dibuktikan dari dua file yang tersedia. Pemeriksaan commit search tidak menemukan sumber historis sah untuk enam SQL tersebut. Tidak dibuat migration palsu dan tidak diterapkan DDL.

Schema aktual yang dibaca menunjukkan tabel `profiles`, `progress_entries`, `learning_materials`, `question_banks`, `questions`, `app_settings`, dan `admin_audit_logs`. Migration drift harus diselesaikan dengan dump schema aktual dan rekonstruksi terverifikasi sebelum file migration baru diberi urutan yang dapat dieksekusi.

**Status:** OPEN — tidak ada migration produksi dijalankan.

## 5. Audit RLS, ownership, grants, dan Advisor

### 5.1 Ownership dan RLS

Policy aktual yang dibaca:
- `profiles`: SELECT/INSERT/UPDATE dibatasi `auth.uid() = id`.
- `progress_entries`: SELECT/INSERT/UPDATE/DELETE dibatasi `auth.uid() = user_id`.
- `learning_materials`: admin manage memakai `app_metadata.role=admin` atau `app_metadata.admin=true`; publik dapat SELECT hanya row berstatus `published`.
- `question_banks`: pola serupa, dengan SELECT publik hanya untuk bank `published`.
- `questions`: policy admin manage; akses soal publik disediakan oleh Edge Function practice menggunakan service role, bukan pembacaan tabel langsung dari browser.

Ini mendukung isolasi progress per pemilik dan memisahkan kunci jawaban dari akses langsung siswa. Namun pengujian policy menggunakan dua akun nyata (siswa A/siswa B/admin) belum dijalankan pada rangkaian ini.

### 5.2 Admin audit logs

- `admin_audit_logs` memiliki RLS aktif dan tidak memiliki policy.
- Grant yang terlihat hanya untuk `postgres` dan `service_role`; tidak terlihat grant untuk `anon` atau `authenticated`.
- Jumlah baris saat pemeriksaan: 0.
- Karena akses API pengguna biasa tidak diberikan dan Edge Function admin memakai service role, temuan Advisor `rls_enabled_no_policy` diklasifikasikan sebagai **informational / intentional isolation**, bukan bukti kebocoran langsung.
- Tetapi log masih kosong; end-to-end write/read audit log belum dibuktikan melalui tindakan admin nyata.

### 5.3 Temuan Security Advisor

| Temuan | Penilaian | Status |
|---|---|---|
| Leaked password protection disabled | Hardening autentikasi; perlu dinilai dampak UX/reset dan diaktifkan pemilik | OPEN |
| Duplicate index `questions_bank_order_idx` dan `questions_bank_sort_idx` | Definisi keduanya identik: btree `(bank_id, sort_order)`; redundan, menambah biaya storage/write | OPEN |
| Multiple permissive SELECT pada `learning_materials` dan `question_banks` | Terjadi karena policy admin `ALL` dan policy publik `SELECT published`; OR policy memang memungkinkan akses sesuai maksud. Ini lebih tepat diperlakukan sebagai optimasi/kejelasan policy, bukan bukti bypass admin | REVIEW |
| RLS aktif tanpa policy pada `admin_audit_logs` | Informasional; grants hanya postgres/service_role, tidak ada akses langsung authenticated/anon | REVIEWED — intentional |

Tidak ada policy, index, grant, atau Auth setting yang diubah. Penghapusan salah satu index dan penyederhanaan policy baru boleh dibuat sebagai migration setelah baseline migration dipulihkan dan diverifikasi.

## 6. Edge Functions dan endpoint practice

### 6.1 `admin-api`

- Production: version **9**, `verify_jwt=true`.
- `admin-api-preview`: version **4**, `verify_jwt=true`.
- Source preview cocok dengan source repository integration pada pemeriksaan sebelumnya.
- Source production berbeda dari repository/preview (audit sebelumnya menemukan sekitar 94 baris berbeda). Production memiliki implementasi yang tidak boleh ditimpa tanpa review kompatibilitas.
- Source admin memvalidasi bearer token melalui `auth.getUser`, lalu memakai service-role client untuk operasi admin. Peran admin bersumber dari `app_metadata`, bukan `user_metadata`.

**Hasil inspeksi source lanjutan (1 Desember 2026):**
- Source `admin-api-preview` v4 memiliki ukuran 18.391 byte dan hash deployment `35df73b8e0530be46ef32634997b5aa27a60882e80487dd5418ac29054746efd`. Isinya **identik** dengan file repository integration `supabase/functions/admin-api/index.ts` (blob `d68b7ea736d89a386b66c6fb0946ab2df5246d81`).
- Source production `admin-api` v9 berukuran 16.181 byte dan hash `a2cf6cd1cb3c41b34c4141bf612b44577fd38fcab685be3503d071214c962069`; source ini **tidak identik** dengan source integration/preview.
- Pada jalur simpan dan hapus konten, source production mengabaikan hasil kegagalan penulisan audit log setelah mutasi data berhasil. Source integration/preview memeriksa hasil audit; jika gagal, ia mencoba rollback dan mengembalikan error. Ini adalah perbedaan integritas audit yang material.
- Source integration/preview juga memvalidasi opsi soal sebagai teks tidak kosong, memastikan opsi unik, dan memastikan `correct_answer` cocok dengan salah satu opsi. Validasi ini tidak ada selengkap itu pada source production.
- Keduanya memiliki action admin yang sama secara umum, tetapi tidak boleh dianggap setara. **Source production v9 tertinggal dari source integration/preview pada jaminan audit dan validasi data.**
- Rekomendasi rilis: pertahankan source integration/preview sebagai kandidat, lakukan regression test CRUD, audit-failure/rollback, dan bootstrap owner pada Preview; setelah pemilik menyetujui serta reviewer memeriksa diff, promosikan melalui deployment terencana dengan rollback plan. Tidak ada deployment dilakukan dalam audit ini.

**Status:** OPEN — source production v9 perlu direkonsiliasi; jangan deploy otomatis atau menganggap preview sudah menjadi produksi.

### 6.2 `student-practice-preview`

- Deployed version **6**, `verify_jwt=false`.
- Endpoint menerima request POST publik.
- Aksi `check-answer` membaca `correct_answer` di server dan mengembalikan `is_correct` serta pembahasan; huruf kunci tidak dikirim secara eksplisit.
- Tidak ditemukan rate limiting terdistribusi, kuota per identitas, atau mekanisme anti-automation di source.
- Karena respons benar/salah menjadi oracle, percobaan jawaban berulang dapat digunakan untuk enumerasi kunci.

**Keputusan implementasi:** belum membuat patch rate limiter berbasis in-memory karena tidak terdistribusi dan mudah dilewati ketika ada beberapa instance. Solusi yang benar memerlukan penyimpanan counter atomik (mis. tabel/RPC Postgres atau layanan rate-limit eksternal), sumber identitas/IP tepercaya, batas per identitas dan per bank/soal, TTL, respons 429, serta logging tanpa menyimpan jawaban sensitif. Penambahan schema baru harus menunggu rekonsiliasi migration; autentikasi wajib juga tidak boleh dipaksakan sebelum dipastikan kompatibel dengan peserta yang belum login.

**Status:** OPEN — belum ada solusi abuse control yang terpasang dan belum ada deploy.

## 7. Floot dan APK Admin

Daftar Floot yang tersedia menampilkan:
1. `SNBT Learning Center` — project ID `c046b596-40b8-4741-85a7-afe2b91f721f`.
2. `Fajrin Agency Sales Dashboard` — project ID `c92cbe3d-b69c-4a8e-90f2-8ddba02ced40`.

File proyek SNBT Learning Center berisi UI pembelajaran peserta, auth, curriculum, quiz runner, dashboard, dan endpoint learning. Tidak ada bukti proyek terpisah APK Admin pada daftar yang tersedia. Karena itu proyek SNBT Learning Center tidak boleh diperlakukan sebagai APK Admin dan tidak diubah untuk menjadi panel admin.

**Status APK Admin pada baseline audit 1 Desember:** belum ada proyek terpisah yang terinventarisasi saat itu. Lihat update pembuatan proyek pada paragraf berikutnya; blocker pembuatan proyek sudah ditutup, sedangkan backend dan build APK masih terbuka.

**Update eksekusi 1 Desember 2026:** proyek Floot terpisah berhasil dibuat: `SNBT Learning Center — Admin APK`, project ID `b448b39c-e40b-4c6c-86a3-cb90bb6e74a9`. UI dashboard admin awal dibangun dalam mode DEMO (tanpa data produksi), mencakup ringkasan, materi, bank soal, peserta, audit log, dan pengaturan. Design system dan metadata native Android disiapkan (`com.suksessnbt.admin`, nama ikon `SNBT Admin`, bahasa `id-ID`). Typecheck halaman bersih; smoke test browser membuka daftar materi, membuka modal tambah materi, dan menyimpan entri demo berhasil. Preview visual diuji pada desktop 1280×800 dan iPhone 393×852. Preview: https://floot.com/mcp-preview/b448b39c-e40b-4c6c-86a3-cb90bb6e74a9?ptoken=v4.b448b39c-e40b-4c6c-86a3-cb90bb6e74a9.2dc2aa81-c15d-49a6-85ba-2b71a4eb6ec9.omcp_client_d444fd78-8c5e-4081-bbcd-3da27aff838a.1796140123.1796744923.DQT3EJ4-7qlPj4wXoySHCx76j1Facfwiq0fiyJ0VvbM

**Batas yang belum selesai:** ini belum APK yang dapat dipasang. Belum ada login admin yang terhubung ke backend, integrasi API/CRUD persisten, akun uji/role admin, atau native Android build/publish. Tidak dibuat kredensial, tidak diberikan role admin, dan tidak dipublish. Integrasi ditahan sampai admin-api production v9 direkonsiliasi dan disetujui owner.

## 8. Pengujian integrasi P0

### 8.1 Otomatis — lulus

Workflow PR #9, run #305:
- Internal links, manifest, PWA assets.
- Android TWA configuration.
- JavaScript syntax.
- SNBT question bank/packages.
- Tryout/subtest interaction smoke test.
- Student question-bank security contract.
- Progress ownership/offline retention contract.
- Auth/redirect wiring contract.
- Admin authorization/CRUD/audit contract.

Semua langkah workflow tersebut selesai dengan conclusion **success**. Ini adalah pemeriksaan otomatis kode/kontrak, bukan bukti setiap alur UI telah berhasil pada akun nyata.

### 8.2 HTTP smoke test — lulus pada pemeriksaan sebelumnya

Preview Vercel terakhir yang tercatat READY:
`https://suksessnbt-7vjeqdauu-ai-ced3.vercel.app`

GET 200 untuk 10 rute/resource utama:
`/`, `/materi.html`, `/latihan.html`, `/tryout.html`, `/progres.html`, `/riwayat.html`, `/akun.html`, `/admin.html`, `/manifest.webmanifest`, dan `/service-worker.js`.

Pemeriksaan ini hanya membuktikan HTTP resource tersedia, bukan interaksi browser.

### 8.3 Belum diuji manual / memerlukan akun atau perangkat nyata

- Google OAuth login, callback, dan redirect end-to-end pada preview.
- Siswa A tidak dapat membaca/mengubah progress siswa B.
- Admin nyata dapat membuat, mengubah, menghapus, dan mempublikasikan materi/bank soal.
- Audit log terisi dan hanya dapat diakses service role/admin yang sah.
- Sinkronisasi progress lintas perangkat dan pemulihan offline.
- Answer-key privacy dengan inspeksi network/browser dan abuse testing.
- Rate limit 429 dan ketahanan terhadap multi-instance.
- PWA install, offline launch, cache invalidation, dan service-worker update pada perangkat.
- Responsivitas pada Android/iOS nyata dan berbagai ukuran layar.
- Uji regresi visual serta seluruh navigasi/tautan pada semua halaman materi.

## 9. Daftar PR

| PR | Tujuan | Status |
|---|---|---|
| [#3](https://github.com/Shinsude/SuksesSNBT/pull/3) | CI workflow reconciliation | Merged sebelumnya |
| [#5](https://github.com/Shinsude/SuksesSNBT/pull/5) | Riwayat belajar online | Merged sebelumnya; CI lulus |
| [#6](https://github.com/Shinsude/SuksesSNBT/pull/6) | Dokumentasi temuan P0 | Merged sebelumnya |
| [#7](https://github.com/Shinsude/SuksesSNBT/pull/7) | Dokumentasi branch protection | Merged sebelumnya |
| [#8](https://github.com/Shinsude/SuksesSNBT/pull/8) | Verifikasi P0 1 Desember | Merged sebelumnya; CI lulus |
| [#9](https://github.com/Shinsude/SuksesSNBT/pull/9) | Refresh status P0 | OPEN; CI sukses |
| [#10](https://github.com/Shinsude/SuksesSNBT/pull/10) | Dokumen laporan final ini | OPEN; CI run #311 success |
| [#11](https://github.com/Shinsude/SuksesSNBT/pull/11) | Rate limit practice terdistribusi (draft) | OPEN DRAFT; CI run #312 gagal pada assertion lama, lalu assertion diperbarui; CI untuk HEAD terbaru masih perlu diverifikasi |

PR #11 sekarang menyiapkan kandidat perbaikan runtime practice: migration counter atomik, RPC berizin service_role saja, rate limit per IP/bank/soal, 429, dan tes kontrak. PR masih draft karena migration drift menghalangi uji runtime DB dan belum ada uji concurrency/header gateway. Tidak ada migration diterapkan atau Edge Function dideploy.

**Verifikasi setelah pembaruan laporan:** commit `b9991556c23617f49edf1390293009156666ad17` memicu GitHub Actions run #309 (`verify`); seluruh 9 langkah validasi dan job selesai **success**. Vercel membuat Preview deployment READY dari branch laporan dengan URL `https://suksessnbt-mt13c7tc7-ai-ced3.vercel.app`. Deployment ini hanya preview dokumentasi, bukan rilis production aplikasi.

## 10. Blocker yang membutuhkan tindakan pemilik

1. **GitHub branch protection:** aktifkan protection untuk `main` dan integration, wajib PR + required check `verify`, blokir force-push/deletion.
2. **Baseline rekonsiliasi:** putuskan strategi merge konten SEO dari 23 commit main-only; review 16 file overlap per file. Jangan merge PR #9 atau PR final tanpa review.
3. **Supabase migration source:** sediakan SQL historis yang sah untuk enam migration yang hilang (backup/commit/artefak deployment), atau setujui proses baseline schema aktual yang ditinjau DBA. Jangan menjalankan migration baru sebelum ini selesai.
4. **Supabase Auth:** pemilik meninjau dan mengaktifkan leaked-password protection setelah menilai dampak pada login/reset password.
5. **Rate limit practice:** pemilik menyetujui pilihan storage atomik/layanan eksternal dan kebijakan peserta guest vs authenticated; setelah desain, implementasikan dan uji di preview.
6. **Production admin-api:** pemilik/reviewer membandingkan production v9 dengan preview v4/repository, menetapkan source of truth, dan menyetujui release terpisah bila perlu.
7. **Akun uji:** sediakan dua akun siswa dan satu akun admin untuk pengujian ownership, CRUD, audit, OAuth, dan progress sync.
8. **APK Admin:** berikan ID proyek Floot APK Admin jika telah dibuat; bila belum, buat proyek terpisah.

## 11. Langkah penutupan P0

1. Aktifkan branch protection.
2. Rekonsiliasi migration history dengan schema aktual dan commit SQL historis yang terbukti.
3. Buat PR migration cleanup terpisah (duplicate index, review policy) setelah baseline valid.
4. Implementasikan distributed rate limit pada practice endpoint dan uji abuse/429.
5. Review perbedaan `admin-api` production v9 vs preview/repo; tetapkan release source.
6. Jalankan Google OAuth, siswa A/B, admin CRUD, audit log, progress sync, answer-key privacy, PWA/offline, dan mobile QA manual.
7. Rekonsiliasi SEO/content main ke integration melalui PR bertahap dan regression test.
8. Pastikan seluruh PR perbaikan memiliki CI sukses, review, rollback plan, dan persetujuan owner.
9. Lakukan keputusan release ke `main` hanya melalui PR terpisah setelah semua gate P0 lulus.

## 12. Keputusan GO / NO-GO

**P0: OPEN. NO-GO untuk menyatakan P0 selesai.**

CI otomatis dan smoke test HTTP memberi sinyal baik untuk baseline integration, tetapi masih ada blocker keamanan (practice endpoint tanpa distributed rate limit), migration drift, branch protection, perbedaan Edge Function production, serta QA autentikasi/otorisasi dan perangkat nyata yang belum dijalankan.

**P1: belum aman dimulai sebagai pekerjaan release yang bergantung pada baseline stabil.** Pekerjaan P1 yang terisolasi dan tidak mengubah baseline/produksi boleh dipersiapkan paralel, tetapi tidak boleh dianggap sebagai izin untuk merge/deploy.

---

## Catatan keselamatan

Pada rangkaian ini tidak dilakukan:
- commit atau merge ke `main`;
- merge PR #9 atau PR lain;
- perubahan schema, data, RLS, grants, atau index Supabase;
- perubahan konfigurasi Auth;
- deploy atau penggantian Edge Function produksi;
- perubahan kredensial, penghapusan branch, atau penghapusan data.


## 13. Refresh audit dan eksekusi 2 Desember 2026

### 13.1 Baseline repository terkini

- Branches yang terinventarisasi: `baseline/p0-architecture-2026-11-30`, `chore/p0-ci-reconciliation`, `docs/branch-protection-p0`, `docs/p0-audit-findings-2026-11-30`, `docs/p0-final-execution-report-2026-12-01`, `docs/p0-status-refresh-2026-12-01`, `docs/p0-verification-2026-12-01`, `feat/remote-learning-history`, `feature/student-learning-center`, `integrasi-snbt-learning-center-2026-11`, `main`, `pengembangan-snbt-learning-center`. Search pagination returned no further branch names.
- Compare main/integration tetap diverged: main HEAD `e457737d8f9a946b63b6172516f6b675bb7e2a67`, merge-base `afc079e4433c3c5e76525b9607cf269f89badf45`, integration ahead 297 dan behind 23.
- Tidak ada commit atau merge ke main. Tidak ditemukan sumber SQL migration historis enam entri yang hilang pada pencarian commit GitHub.

### 13.2 CI terbaru

- Dokumentasi PR #10 HEAD commit `8fdccc15724aede701c8a392c0468d9c0ba4d831`, run #311: **success**, job `verify` dan semua pemeriksaan yang tercatat selesai.
- PR #11 run #312 pada snapshot merge awal gagal pada assertion lama. Assertion diperbarui dan run #315 pada HEAD `a6826ae3bb77480fe17522b2a9954cb12ed94187` **success (12/12)**. Setelah itu bucket hash diperkuat menjadi HMAC-SHA256 dengan secret server-side dan Retry-After diekspos untuk browser. HEAD terkini `862888798cdeb9d3981095d285bbe7e2bdeb5141`; workflow run #319 masih queued saat refresh terakhir ini; job `verify` belum mulai. Karena perubahan HMAC terakhir belum mendapat hasil CI dan migration drift menghalangi runtime DB/concurrency test, PR tetap draft.

### 13.3 Detail migration dan RLS yang diperiksa ulang

- SQL read-only mengonfirmasi dua index identik pada `public.questions`: `questions_bank_order_idx` dan `questions_bank_sort_idx`, keduanya btree `(bank_id, sort_order)`. Belum ada index dihapus.
- Policy `profiles` dan `progress_entries` membatasi operasi berdasarkan `auth.uid() = id/user_id`, termasuk WITH CHECK untuk insert/update. Policy admin pada `learning_materials`, `question_banks`, dan `questions` menggunakan `auth.jwt()->app_metadata`; tidak ditemukan penggunaan user_metadata sebagai sumber role di policy.
- Policy publik hanya membaca materi/bank berstatus published. `admin_audit_logs` tidak muncul di daftar policy dan grants publik/authenticated tidak ditemukan pada audit sebelumnya; statusnya tetap informational/intentional isolation, bukan akses publik yang terbukti.
- Leaked Password Protection masih dinilai disabled oleh Security Advisor. Tidak ada akses tool yang aman untuk mengubah Auth config dari rangkaian ini; pemilik harus mengaktifkannya melalui dashboard setelah menilai dampak login/reset.

### 13.4 PR #11 — kandidat rate limiting

Branch `feat/p0-practice-rate-limit`, PR [#11](https://github.com/Shinsude/SuksesSNBT/pull/11), draft menuju integration. File berubah:
- `.github/workflows/verify.yml`
- `scripts/verify_practice_rate_limit.js`
- `scripts/verify_student_practice.js`
- `supabase/functions/student-practice-preview/index.ts`
- `supabase/migrations/20261202100000_practice_rate_limit.sql`

Migration menambah tabel counter dengan RLS aktif, revoke untuk PUBLIC/anon/authenticated, grant hanya service_role, serta RPC atomic UPSERT untuk fixed window 5 menit. Function memakai hash SHA-256 untuk bucket per client IP + bank/soal; 15 check-answer per soal dan 80 per bank per 5 menit; melewati ambang menghasilkan HTTP 429 + Retry-After. Ketika layanan limiter gagal, endpoint mengembalikan 503 (fail closed). Raw IP tidak disimpan.

Header identitas memakai `cf-connecting-ip`, tidak menggunakan `x-forwarded-for`. Cloudflare mendokumentasikan CF-Connecting-IP sebagai alamat client yang dikirim dari edge ke origin; caveat Worker subrequests dan konfigurasi header tetap harus diuji di jalur request Supabase proyek ini. Rujukan: https://developers.cloudflare.com/fundamentals/reference/http-headers/ dan https://supabase.com/docs/guides/observability/log-field-reference.

**Belum boleh dianggap siap deploy:** CI awal gagal pada assertion lama, assertion sudah diperbarui tetapi CI HEAD terbaru belum diverifikasi; belum ada runtime SQL test, concurrent load test, request probe untuk memastikan header yang diterima, dan migration drift masih belum selesai. PR tetap DRAFT.

### 13.5 Rekonsiliasi metadata SEO — PR #12

Branch `feat/p0-seo-metadata-reconciliation`, PR [#12](https://github.com/Shinsude/SuksesSNBT/pull/12), draft menuju integration. Metadata dari main (title, description, canonical, Open Graph, Twitter Card) dipindahkan secara selektif ke 11 halaman publik yang juga ada di integration: homepage, materi index, latihan, dan delapan halaman materi. `offline.html` tetap noindex. Body, CSS, JS, Supabase client, autentikasi, dan wiring PWA integration tidak diganti. Ditambahkan `scripts/verify_seo_metadata.js` dan step CI.

- Branch head saat refresh: `0ec830565823631d8404ebe70d79ca85bcf9ccb4`.
- Vercel Preview READY: `https://suksessnbt-git-feat-p0-seo-metadata-reconciliation-ai-ced3.vercel.app`.
- GitHub Actions run #328 **success**, seluruh 12 pemeriksaan workflow lulus, termasuk step baru canonical/social metadata.
- PR #12 sudah diubah dari draft menjadi ready-for-review. Manual editorial review dan Search Console validation tetap belum dilakukan.
- Structured data, konten artikel utama yang hanya ada di main, dan sitemap tidak di-port pada PR ini. Itu tetap bagian rekonsiliasi terpisah; tidak dilakukan blind copy.

### 13.6 Status penutupan

- APK Admin terpisah sudah dibuat sebagai proyek Floot demo; pembuatan proyek bukan lagi blocker. Build APK installable, auth/backend dan CRUD persisten masih belum dikerjakan.
- PR #11 adalah satu-satunya PR runtime kandidat yang dibuat pada rangkaian 2 Desember. Tidak ada merge, deployment Supabase, migration apply, perubahan Auth, atau perubahan production.
- P0 tetap **OPEN / NO-GO**. P1 hanya boleh berjalan pada task terisolasi yang tidak membutuhkan baseline stabil atau perubahan production.


**Refresh tambahan 2 Desember 2026:** PR #11 latest CI run #319 masih pending; PR #12 CI #328 success dan ready-for-review; manual editorial review/Search Console validation masih terbuka. Kedua PR tetap draft. PR #10 report branch terakhir mendapat Vercel Preview success; GitHub Actions pada commit dokumen paling baru belum terkonfirmasi.

## 14. Refresh verifikasi lanjutan — 2 Desember 2026, 18:55 WIB

Pemeriksaan ini memperbarui status CI dan Floot setelah catatan pada §13. Beberapa kalimat di §13 menggambarkan snapshot sebelum CI selesai; gunakan bagian ini sebagai status yang lebih baru.

### 14.1 GitHub Actions dan Vercel

| PR | Branch head | GitHub Actions | Vercel Preview | Status pemeriksaan |
|---|---|---|---|---|
| #10 laporan P0 | `0edb4dabf2573317c9d94c700f73f3ac779019ec` | Run #331 — **success**; job `verify` selesai | Preview terdahulu tercatat READY | CI dokumentasi berhasil |
| #11 rate limiter | `862888798cdeb9d3981095d285bbe7e2bdeb5141` | Run #319 — **success**; job `verify` selesai, seluruh 12 langkah pemeriksaan berhasil | READY: https://suksessnbt-git-feat-p0-practice-rate-limit-ai-ced3.vercel.app | Kontrak statis lulus; runtime DB/gateway/concurrency masih belum diuji |
| #12 SEO metadata | `0ec830565823631d8404ebe70d79ca85bcf9ccb4` | Run #328 — **success**; job `verify` selesai, seluruh 12 langkah pemeriksaan berhasil | READY: https://suksessnbt-git-feat-p0-seo-metadata-reconciliation-ai-ced3.vercel.app | Canonical/social metadata CI lulus; editorial review/Search Console belum dilakukan |

Run #319 PR #11 mencakup langkah baru `Verify distributed practice rate-limit contract`, yang berhasil. Run #328 PR #12 mencakup `Verify canonical and social metadata`, yang berhasil. Status CI tidak membuktikan migrasi telah diterapkan atau endpoint telah diuji melalui gateway Supabase. Kedua PR belum di-merge.

PR #10 tetap OPEN pada pemeriksaan issue terakhir. PR #11 dan #12 juga tercatat OPEN; tidak ada merge yang dilakukan pada refresh ini. Status draft/ready-for-review PR #12 harus mengikuti label/status aktual yang terlihat pada halaman GitHub; laporan snapshot sebelumnya memiliki catatan yang tidak konsisten tentang status draft-nya.

### 14.2 Floot Admin APK — pengujian proyek langsung

Proyek terpisah `SNBT Learning Center — Admin APK`, ID `b448b39c-e40b-4c6c-86a3-cb90bb6e74a9`, diperiksa langsung:

- Typecheck aplikasi shipping: **clean**.
- Spec awal `helpers/themeMode.spec.tsx`: **PASS**.
- Dua hook spec `helpers/useDebounce.spec.tsx` dan `helpers/useMediaQuery.spec.tsx`: **PASS**.
- Total seluruh spec yang tersedia dan dijalankan: **3 PASS, 0 FAIL**.
- Typecheck tambahan untuk kedua hook spec: **clean**.
- Preview berhasil ditangkap pada desktop 1280×800 dan iPhone 393×852; kedua tangkapan menampilkan halaman dashboard awal.
- Metadata proyek memuat Android application ID `com.suksessnbt.admin`, bahasa `id-ID`, dan nama home screen `SNBT Admin`.
- Icon dan splash screen belum disetel.
- Proyek masih belum dipublish; belum ada bukti APK installable berhasil dibangun.
- UI masih demo dan belum terhubung ke backend admin/API produksi. Tidak ada akun admin, role, secret, atau kredensial yang dibuat.

Pengujian spec dan typecheck adalah validasi kode proyek, bukan uji autentikasi nyata, persistensi CRUD, API authorization, atau instalasi APK.

### 14.3 Keputusan setelah refresh

Status P0 tetap **OPEN — NO-GO**. Dua PR kandidat sekarang telah memiliki CI sukses, dan proyek Floot Admin APK memiliki typecheck/spec yang lulus. Namun rate limiter belum diuji pada database/gateway nyata, migration drift tetap terbuka, source production `admin-api` belum direkonsiliasi, branch protection dan hardening Auth belum dikonfirmasi, serta uji akun/perangkat nyata belum lengkap.

Tidak ada merge, migration apply, perubahan Supabase Auth, deployment Edge Function, publish Floot, atau perubahan produksi pada refresh ini.


### 14.4 Hasil CI laporan setelah refresh

Pembaruan §14 dikomit sebagai `b3c465638bc85b227d6986b95408b3c41986a276`. GitHub Actions run #332 (ID `46876346080`) selesai dengan **success**; seluruh langkah job `verify` lulus. Vercel Preview status juga **success/READY**: https://vercel.com/ai-ced3/suksessnbt/7YevBrLA29w1TGdCzRvF9XupeSts.

Dengan demikian laporan P0 terbaru sudah melewati CI dan Preview build. Ini hanya validasi dokumentasi dan tidak mengubah status gate P0.


## 15. Refresh verifikasi CI — 2 Desember 2026, 19:55 WIB

Bagian ini adalah snapshot terbaru dan mengoreksi status CI pada §13–§14 yang kini sudah lebih lama.

| PR | HEAD terverifikasi | GitHub Actions terbaru | Hasil job |
|---|---|---|---|
| #10 laporan P0 | `8c810da820213061124605d511e694a258b18f5e` | Run #333 — **success** | `verify` sukses |
| #11 rate limiter | `862888798cdeb9d3981095d285bbe7e2bdeb5141` | Run #319 — **success** | `verify` sukses; seluruh 12 langkah termasuk distributed rate-limit contract berhasil |
| #12 SEO metadata | `0ec830565823631d8404ebe70d79ca85bcf9ccb4` | Run #328 — **success** | `verify` sukses; seluruh 12 langkah termasuk canonical/social metadata berhasil |

Rincian run #319 PR #11: internal links/PWA, Android TWA, JavaScript syntax, question bank, tryout interactions, question-bank security, progress/offline retention, distributed rate-limit contract, auth redirect, dan admin authorization/CRUD/audit contract seluruhnya sukses.

Rincian run #328 PR #12: seluruh pemeriksaan yang sama sukses, termasuk pemeriksaan canonical dan social metadata.

### 15.1 Review kode rate limiter PR #11

Source branch telah diperiksa ulang:
- Counter tersimpan di tabel Postgres dengan primary key bucket hash dan upsert atomik.
- Tabel memakai RLS; akses tabel dan RPC dicabut untuk `public`, `anon`, dan `authenticated`, lalu diberikan hanya kepada `service_role`.
- Identitas bucket di-HMAC-SHA256; raw IP tidak ditulis ke tabel.
- Batas 15 request per soal dan 80 request per bank per 5 menit; respons melewati ambang adalah 429 dengan `Retry-After`.
- Kegagalan RPC limiter mengembalikan 503 (fail closed).
- Endpoint membaca `cf-connecting-ip` dan tidak mempercayai `x-forwarded-for`.

**Batas yang tetap menghalangi rilis:** migration `20261202100000_practice_rate_limit.sql` belum diterapkan pada database uji; belum ada uji concurrency terhadap Postgres aktual; belum dibuktikan bahwa request melalui gateway Supabase proyek ini benar-benar membawa header `cf-connecting-ip` yang tepercaya; belum ada abuse/load test. Karena itu PR #11 tetap DRAFT dan tidak boleh dideploy. CI yang sukses hanya memverifikasi kontrak statis, bukan runtime DB/gateway.

### 15.2 Status PR dan keputusan

- PR #10: OPEN, laporan dokumentasi; CI terbaru success.
- PR #11: OPEN dan DRAFT; CI terbaru success, tetapi runtime gate belum terpenuhi.
- PR #12: OPEN, kandidat metadata SEO; CI terbaru success. Editorial review dan validasi Search Console tetap belum dilakukan.
- Tidak ada PR yang di-merge. Tidak ada migration yang dijalankan, Edge Function yang dideploy, Auth setting yang diubah, atau perubahan produksi.

**Keputusan:** P0 tetap **OPEN — NO-GO**. Lulusnya CI memperkuat kesiapan review dua kandidat perubahan, tetapi tidak menyelesaikan migration drift, pemeriksaan runtime limiter, rekonsiliasi production `admin-api`, hardening Auth, branch protection, maupun QA akun/perangkat nyata.


## 16. Audit komprehensif P0 — 4 Desember 2026, 13:03 WIB

Snapshot ini memperbarui temuan migration, database security, Edge Functions, GitHub, Auth, dan Vercel. Hasil yang lebih baru pada bagian ini mengungguli snapshot lama di §4–§15 bila berbeda.

### 16.1 Temuan baru: SQL historis delapan migration berhasil dipulihkan dari ledger Supabase

Pemeriksaan langsung terhadap `supabase_migrations.schema_migrations` menemukan bahwa tabel ledger memiliki kolom `statements`, dan **seluruh delapan versi** memiliki SQL historis lengkap. Ini adalah sumber sah dari database yang sama, bukan hasil rekonstruksi asumtif.

Delapan versi yang dibaca:
- `20261114100705_snbt_user_progress`
- `20261115181922_harden_snbt_table_permissions`
- `20261124014412_create_admin_content_management`
- `20261124014622_lock_content_tables_to_admin_and_index_owners`
- `20261124014643_optimize_content_admin_rls_policies`
- `20261124020338_publish_learning_content_read_access`
- `20261124020432_keep_answer_keys_private`
- `20261124021643_admin_audit_trail_and_content_indexes`

Tindakan repository:
- Branch `fix/p0-restore-supabase-migration-history-2026-12-04` dibuat dari integration HEAD `396b7d39fd0b995481b5b21f93c7cdf591321cb5`.
- Delapan file SQL dipulihkan memakai isi kolom historis `statements` dan nama file memakai version ledger persis.
- Dua file lama dengan timestamp berbeda dari ledger diganti namanya melalui penghapusan file lama + penambahan file dengan versi historis yang tepat.
- Ditambahkan `scripts/verify_migration_history.js` dan step CI untuk memeriksa delapan filename/version, trigger profil, ownership check, empat admin policies, pembatasan public question read, serta audit-log grants/RLS.
- PR [#13 — restore exact Supabase migration history](https://github.com/Shinsude/SuksesSNBT/pull/13) dibuat OPEN/DRAFT menuju integration.

**Penting:** belum ada migration dijalankan atau DDL dilakukan. PR #13 memulihkan source history di Git. Belum ada `supabase migration list` atau dry-run pada database branch terisolasi. CI untuk PR #13 belum muncul saat snapshot ini dibuat. File historis tidak boleh diaplikasikan ke database yang sudah memiliki versi tersebut; setelah merge, CLI harus mengenali versi sebagai sudah diterapkan dan hanya melaporkan status sinkron.

### 16.2 Database: schema, RLS, grants, trigger, function, index, constraints

Project Supabase `yogtbxautvovqazmthwn` diperiksa dalam status `ACTIVE_HEALTHY`, Postgres 17.11.

Tabel public yang diperiksa (semuanya RLS enabled):
- `profiles`
- `progress_entries`
- `learning_materials`
- `question_banks`
- `questions`
- `app_settings`
- `admin_audit_logs`

Kebijakan dan grants aktual:
- `profiles`: authenticated mendapat SELECT/INSERT/UPDATE; policy membatasi `auth.uid() = id`. Tidak ada DELETE grant untuk authenticated.
- `progress_entries`: authenticated mendapat SELECT/INSERT/UPDATE; policy SELECT/INSERT/UPDATE/DELETE dibatasi `auth.uid() = user_id`, tetapi DELETE grant tidak diberikan. Ini adalah pembatasan tambahan, bukan kegagalan policy.
- `learning_materials`, `question_banks`, `questions`, `app_settings`: authenticated mempunyai table-level SELECT/INSERT/UPDATE/DELETE, tetapi policy tulis/baca privat memakai klaim `app_metadata.role=admin` atau `app_metadata.admin=true`. Kebijakan SELECT published juga ada pada materi dan bank soal.
- `anon`: tidak memiliki table privilege langsung pada tujuh tabel public yang diperiksa. Karena itu policy SELECT untuk anon saja tidak membuat REST table dapat dibaca tanpa GRANT. Endpoint practice saat ini membaca konten menggunakan service role.
- `admin_audit_logs`: anon dan authenticated tidak memiliki privilege SELECT/INSERT/UPDATE/DELETE; service_role memiliki privilege. RLS aktif dan tidak ada policy, sesuai isolasi akses service role. Advisor no-policy pada tabel ini bersifat informational dengan grant aktual tersebut.

Trigger dan function:
- Trigger aplikasi `auth.on_snbt_auth_user_created` benar-benar terpasang AFTER INSERT pada `auth.users`.
- Trigger menjalankan `public.handle_new_snbt_user()`; function SECURITY DEFINER memakai `search_path=pg_catalog, public`, mengisi profil dari metadata display name, dan EXECUTE dicabut untuk public/anon/authenticated. Trigger ini adalah satu-satunya trigger aplikasi di luar trigger bawaan Supabase yang teridentifikasi pada query.
- Tidak ada trigger pada tabel public SNBT yang ditemukan.
- Tidak ditemukan function bisnis lain di schema public selain `handle_new_snbt_user`.

Constraints:
- PK/FK pada ketujuh tabel sesuai relasi user, bank soal, dan audit actor yang diharapkan.
- Check constraints mengunci activity type, score 0–100, status konten, difficulty, bentuk array options, serta panjang title/action/resource.
- Belum dilakukan regression test mutasi dengan tiga identitas nyata (anon, student A/B, admin). Audit catalog dan grants bukan pengganti pengujian JWT/RLS runtime.

Index:
- `questions_bank_order_idx` dan `questions_bank_sort_idx` benar-benar identik: btree `(bank_id, sort_order)`. Pertahankan salah satu dan hapus duplikat melalui migration baru setelah tes query dan persetujuan.
- Advisor mencatat tujuh index belum digunakan; data workload masih sangat kecil, jadi belum cukup untuk menghapusnya.
- Dua policy SELECT permissive pada `learning_materials` dan `question_banks` terjadi karena admin ALL dan published SELECT. Ini menambah evaluasi policy, bukan bukti bypass: ekspresi admin tetap memerlukan klaim app_metadata.
- Tidak ada perubahan policy, grants, trigger, function, index, atau constraint pada database.

### 16.3 Edge Functions: perbedaan produksi vs preview yang terkonfirmasi

Status deployment aktual:
- `admin-api`: version 9, `verify_jwt=true`, hash `a2cf6cd1...`.
- `admin-api-preview`: version 4, `verify_jwt=true`, hash `35df73b8...`.
- `student-practice-preview`: version 6, `verify_jwt=false`, hash `f2f03993...`.

Temuan `admin-api`:
- Kedua source memvalidasi Bearer token melalui `auth.getUser` dan mengecek role dari `app_metadata`, bukan `user_metadata`.
- Preview version 4 melakukan validasi opsi soal: array 2–8 string nonkosong, pilihan unik, dan jawaban benar cocok dengan salah satu opsi.
- Production version 9 hanya memeriksa array opsi 2–8 pada jalur simpan soal; tidak memastikan setiap opsi string/nonkosong, tidak memeriksa duplikasi, dan tidak memvalidasi jawaban benar terhadap pilihan.
- Production version 9 mengabaikan hasil kegagalan audit insert pada jalur content create/update dan delete. Perubahan konten dapat sukses walau audit log gagal.
- Preview version 4 memeriksa hasil audit. Untuk save, ia mencoba rollback update/insert; untuk delete, ia mencoba insert ulang row lama. Kegagalan rollback tetap perlu alarm dan rekonsiliasi manual.
- Jalur perubahan akses pengguna pada kedua source sudah mencoba mengembalikan status ban ketika audit gagal.
- Bootstrap owner tersedia pada kedua source; identitas owner ditetapkan secara tetap di source dan klaim disimpan pada app_metadata. Jangan mengubah atau mengulang bootstrap tanpa prosedur owner.

**Keputusan:** preview v4 adalah kandidat source yang lebih ketat daripada production v9, tetapi belum boleh dipromosikan otomatis. Dibutuhkan tes CRUD, audit failure, rollback failure, duplicate option, invalid answer, akses non-admin, dan bootstrap pada environment terisolasi.

Temuan `student-practice-preview`:
- Version 6 menerima endpoint publik (`verify_jwt=false`) dan memakai service-role client.
- Belum memiliki rate limiter; check-answer memberikan oracle benar/salah yang dapat diotomasi.
- PR #11 menyediakan kandidat rate limiter Postgres atomik, HMAC bucket, 15 request/question dan 80 request/bank per lima menit, 429 + Retry-After, serta fail-closed 503. CI #319 success.
- Migration rate-limit belum diterapkan pada database test; belum ada concurrent DB test, trusted header gateway test, atau abuse/load test. Jangan deploy PR #11.

### 16.4 Auth dan privilege escalation

Review source code:
- Integration `js/auth.js` memiliki Google OAuth, email/password sign-in, email signup, password recovery, dan update password.
- `next` redirect dibatasi ke `admin.html` atau `riwayat.html`; Google OAuth diarahkan ke `/akun.html`, signup confirmation ke `/akun.html?verified=1`, dan recovery ke `/akun.html?mode=update-password`.
- Main memiliki jalur login Google tersendiri melalui `login.html` + `js/login.js`; ini berbeda dari alur akun integration yang lebih lengkap. Rekonsiliasi frontend jangan menghapus salah satu kemampuan.
- Supabase Auth settings tidak dapat dibaca melalui tool yang tersedia pada audit ini. Security Advisor masih melaporkan leaked password protection disabled.
- Admin authorization di Edge Function dan policy RLS membaca `app_metadata`; tidak ada bukti penggunaan `user_metadata` untuk grant admin.
- Source client main menggunakan publishable key. Pemeriksaan source ini tidak membuktikan tidak ada secret di seluruh history/build artifact.
- Vercel menyimpan environment variable sebagai encrypted dan tidak ada nilai yang didekripsi dalam audit. Namun Vercel menandai beberapa secret/DB credential sebagai `readable-secret`; beberapa key sensitif (termasuk service-role/JWT/DB credentials) ditargetkan ke development, preview, dan production. Ini memerlukan review akses project/team dan pemisahan secret per environment. Jangan rotasi otomatis sebelum inventory consumer dan jadwal rotasi disetujui owner.

Belum ada login OAuth/email/recovery live test, token refresh/revocation test, role escalation test, atau pemeriksaan konfigurasi provider/redirect allowlist melalui Auth settings.

### 16.5 GitHub: branches, divergence, PR, rulesets

Branch listing mengembalikan 13 branch; seluruhnya dilaporkan `protected=false`. Rulesets API mengembalikan array kosong. Pembacaan legacy protection endpoint ditolak HTTP 403, sehingga detail required reviews/status checks tidak dapat diverifikasi lewat koneksi ini.

Branch utama:
- `main`: `e457737d8f9a946b63b6172516f6b675bb7e2a67`.
- `integrasi-snbt-learning-center-2026-11`: `396b7d39fd0b995481b5b21f93c7cdf591321cb5`.
- Compare saat audit: integration ahead **298**, behind **23**, merge base `afc079e4433c3c5e76525b9607cf269f89badf45`, status diverged.
- 23 commit main-only yang diaudit sebelumnya tetap merupakan kandidat kehilangan fitur jika main diganti/ditimpa: Google OAuth/student auth/dashboard/progress, latihan interaktif tujuh subtes, PWA/offline, SEO/structured data, pillar content, glossary, dan sitemap. 16 path overlap memerlukan adaptasi per file; jangan merge massal.
- Matriks rekonsiliasi sebelumnya di §3 tetap berlaku; PR #12 hanya menyelaraskan metadata head pada 11 halaman, bukan seluruh konten/fitur main.

Status PR per snapshot:
| PR | Status | CI | Catatan |
|---|---|---|---|
| #2 | OPEN / DRAFT, base main | belum ada Actions run pada HEAD; Vercel status success | baseline arsitektur, belum layak merge |
| #9 | OPEN, base integration | run #305 success; Vercel success | refresh dokumentasi |
| #10 | OPEN, base integration | run #334 success; Vercel success | laporan P0 |
| #11 | OPEN / DRAFT, base integration | run #319 success; Vercel success | runtime rate-limit belum diuji |
| #12 | OPEN, base integration | run #328 success; Vercel success | metadata SEO; editorial review belum selesai |
| #13 | OPEN / DRAFT, base integration | belum ada run saat dibuat; menunggu CI | restore delapan migration historis |

Tidak ada PR yang merged pada rangkaian ini. Tidak ada reviewer yang diminta pada PR #2/#9/#10/#11/#12 saat snapshot; review independen tetap diperlukan.

Persyaratan owner: aktifkan ruleset untuk `main` dan integration; wajibkan PR, status check `verify`, blokir force push dan deletion, dan minta minimal satu review independen jika tersedia. Koneksi saat ini tidak memiliki akses administrasi yang cukup untuk membuat aturan tersebut.

### 16.6 Vercel: deployment dan environment inventory

- Latest integration deployment yang terdaftar: **READY**, commit `396b7d39fd0b995481b5b21f93c7cdf591321cb5`, preview URL `https://suksessnbt-36sa59jje-ai-ced3.vercel.app`.
- Latest production deployment yang terdaftar: **READY**, branch `main`, commit `e457737d8f9a946b63b6172516f6b675bb7e2a67`.
- Deployment integration memiliki target null pada record Vercel dan branch metadata integration; jangan menyebutnya production.
- Environment inventory diperiksa dengan decrypt=false. Semua nilai tetap encrypted/tidak dibuka. Beberapa credential rahasia mendapat flag `readable-secret`; review hak akses project/team dan pemisahan preview/prod diperlukan.
- Belum dilakukan audit lengkap redirect/routing domain, browser smoke test interaktif, atau verifikasi environment binding per deployment. HTTP smoke test historis hanya membuktikan GET 200, bukan fungsi login/CRUD.

Deployment checklist:
1. Pastikan source commit dan branch sesuai release candidate.
2. Pastikan preview environment memakai database dan secrets non-production yang terpisah.
3. Jalankan CI, browser/device smoke, Auth, CRUD, RLS, dan Edge Function runtime tests.
4. Review migration list dan schema diff; jangan jalankan DDL ke production dari branch preview.
5. Owner menyetujui deployment dan reviewer menyetujui PR.
6. Simpan deployment ID/commit production terakhir sebagai rollback candidate; siapkan revert PR, redeploy deployment terakhir yang READY, dan rollback database hanya jika migration memang reversible dan rencana sudah diuji.

### 16.7 Database branch terisolasi — kebutuhan dan biaya

Tes berikut memerlukan database terisolasi: migration CLI/list validation, policy regression dengan anon/student A/student B/admin, admin-api CRUD/audit-failure rollback, serta concurrency/load test rate limiter.

Belum dibuat Supabase development branch. Pembuatan branch dapat menambah biaya compute per jam dan penggunaan resource. Sebelum dibuat, owner harus menyetujui estimasi biaya aktual yang dikembalikan Supabase untuk organisasi yang benar dan menyetujui organisasi tempat branch dibuat. Tidak ada biaya baru yang dipicu pada audit ini.

### 16.8 Keputusan P0 per 4 Desember

**P0 tetap OPEN — NO-GO.**

Yang sudah dikerjakan:
- SQL historis delapan migration ditemukan dari ledger Supabase dan dipulihkan ke branch PR #13.
- Audit schema, RLS, grants, trigger, function, indexes, constraints, Advisor, dan Edge Function production/preview diperbarui.
- Review source Auth, branch protection, PR, deployment Vercel, serta inventory environment dilakukan tanpa membuka nilai secret.
- Tidak ada perubahan production.

Gate yang masih terbuka:
1. CI PR #13 harus lulus dan file history harus diverifikasi dengan Supabase CLI pada database branch terisolasi.
2. Regression RLS anon/student A/student B/admin harus lulus dengan akun uji nyata.
3. Uji rate limiter concurrent, batas, 429/Retry-After, dan gateway client-IP harus lulus.
4. Admin API v9 harus direkonsiliasi melalui kandidat preview dan audit/rollback failure tests.
5. Owner harus memeriksa leaked password protection, provider OAuth/redirect allowlist, dan Vercel secret exposure/access scope.
6. Branch rulesets harus diaktifkan; reviewer independen diperlukan.
7. Vercel preview-vs-production routing/environment serta browser/device QA harus dibuktikan.

Tidak ada migration apply, Auth mutation, Edge Function deploy, Vercel production deploy, force push, atau merge ke `main` dilakukan.


### 16.9 Hasil CI setelah audit dan pemulihan migration

- PR #13 HEAD `b9c96f4cca9e4863134d40552e12425df6499ba6`: GitHub Actions run **#336 success**. Job `verify` menyelesaikan seluruh 12 langkah, termasuk `Verify restored Supabase migration history`. Vercel status: success.
- Laporan audit ini pada HEAD `99ebf7bb5861f164459b27818442cf9c4d2de018`: GitHub Actions run **#337 success**. Seluruh langkah job `verify` selesai success. Vercel status: success.
- Run #336 membuktikan pemeriksaan statis repository lulus. Ia tidak membuktikan migration list/dry-run terhadap database, runtime RLS, SQL execution, atau deployment.

Status PR #13 tetap OPEN/DRAFT. P0 tetap OPEN/NO-GO.


### 16.10 Verifikasi ulang baca-saja — 5 Desember 2026

Snapshot ulang dilakukan setelah audit 4 Desember, tanpa mutasi database atau deployment:

- Supabase migration ledger saat ini tetap berisi tepat delapan versi: `20261114100705`, `20261115181922`, `20261124014412`, `20261124014622`, `20261124014643`, `20261124020338`, `20261124020432`, dan `20261124021643`. Nama migrasi cocok dengan delapan file historis yang dipulihkan pada PR #13.
- Supabase development branch listing mengembalikan **kosong**. Dengan demikian, belum ada database branch terisolasi dan tidak ada runtime DB regression test yang dapat diklaim.
- Edge Functions aktif yang terdaftar: `admin-api` v9 (`verify_jwt=true`, SHA-256 `a2cf6cd1cb3c41b34c4141bf612b44577fd38fcab685be3503d071214c962069`); `admin-api-preview` v4 (`verify_jwt=true`, SHA-256 `35df73b8e0530be46ef32634997b5aa27a60882e80487dd5418ac29054746efd`); `student-practice-preview` v6 (`verify_jwt=false`, SHA-256 `f2f03993660ad6dfb93e9598526d7a26e0ec1538d8b1c90e787c69dc95b1ea45`). Hash mengidentifikasi source yang terdaftar, bukan bukti runtime test.
- Verifikasi ulang source menegaskan perbedaan penting: production `admin-api` v9 tidak memeriksa hasil audit insert pada operasi simpan/hapus konten; preview v4 memeriksa error audit dan mencoba rollback. Preview belum otomatis aman untuk promosi karena rollback-failure, authorization, CRUD, dan concurrency tests masih belum dilakukan.

**Batas audit:** tidak ada branch DB dibuat, tidak ada SQL/DDL dijalankan, tidak ada perubahan Auth, tidak ada Edge Function yang di-deploy, dan tidak ada perubahan production. P0 tetap **OPEN / NO-GO**.
