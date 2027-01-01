# Berbagi PDF Folder Download — SNBT Learning Center

## Tujuan
Fitur ini memungkinkan peserta memberi persetujuan agar Admin SNBT dapat melihat metadata PDF di folder `Download` dan meminta pratinjau PDF dari Dashboard Admin.

## Alur peserta
1. Masuk ke aplikasi Android native SNBT.
2. Buka tab **Berbagi file**.
3. Aktifkan **Bagikan folder Download** setelah membaca penjelasan persetujuan.
4. Pastikan izin Android **Akses semua file** aktif.
5. Tekan **Sinkronkan folder Download sekarang** untuk sinkronisasi pertama.
6. Aplikasi menjalankan sinkronisasi berkala setiap 15 menit saat perangkat online.

Yang disinkronkan otomatis hanyalah metadata PDF (nama, lokasi relatif, ukuran, waktu perubahan) dari folder Download. Jenis file selain PDF tidak diindeks. Batas ukuran PDF adalah 25 MB dan indeks dibatasi 500 file per perangkat.

## Alur Admin
1. Masuk ke `admin.html` dengan akun berperan admin.
2. Buka menu **File perangkat**.
3. Pilih peserta yang mengaktifkan berbagi folder Download.
4. Pilih PDF lalu tekan **Minta pratinjau**.
5. Tunggu perangkat online dan menjalankan sinkronisasi (maksimum interval normal 15 menit).
6. Periksa status permintaan. Jika siap, tekan **Buka PDF** untuk membaca PDF di panel pratinjau.

Pratinjau menggunakan signed URL privat yang berlaku 90 detik. Admin tidak perlu mengunduh file secara manual. File tetap dikirim melalui jaringan ke penyimpanan privat agar browser dapat menampilkannya.

## Batasan dan keamanan
- Peserta harus login, memberikan persetujuan, dan memiliki izin `MANAGE_EXTERNAL_STORAGE`.
- Hanya file PDF dari folder Download yang diproses.
- Isi PDF tidak diunggah massal. File dikirim hanya setelah Admin berwenang meminta pratinjau.
- Upload diperiksa ulang di Edge Function: pemilik sesi, status persetujuan, permintaan yang masih aktif, ukuran yang sama dengan indeks, batas 25 MB, dan signature `%PDF-`.
- Metadata dan request tables memakai RLS serta kebijakan `false` untuk akses langsung `anon`/ `authenticated`; akses data dilakukan melalui Edge Function.
- Storage bucket `snbt-device-files` bersifat privat.
- Admin harus memiliki `app_metadata.role=admin` atau `app_metadata.admin=true`. Setiap permintaan dan pembukaan pratinjau dicatat di `admin_audit_logs`.
- Peserta dapat mematikan fitur kapan saja. Saat dicabut, request aktif dibatalkan, indeks file dihapus, dan objek pratinjau yang tersimpan dihapus.
- Request pratinjau kedaluwarsa setelah 30 menit. Objek kedaluwarsa dibersihkan saat Edge Function berikutnya dipanggil; penghapusan saat pencabutan tetap dilakukan langsung.
- Perangkat harus online untuk menerima permintaan dan mengirim file. Jika peserta keluar dari akun, sinkronisasi latar belakang dihentikan.

## Aktivasi produksi Android
Build CI menghasilkan APK debug untuk pengujian. Untuk memperbarui instalasi produksi `id.suksessnbt.app`, buat rilis bertanda `v1.2.0` setelah empat GitHub Actions secrets penandatanganan Android tersedia:
- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

Keystore harus merupakan keystore rilis asli aplikasi yang sama agar APK baru dapat memperbarui instalasi yang sudah ada. Jangan gunakan debug keystore untuk rilis produksi.
