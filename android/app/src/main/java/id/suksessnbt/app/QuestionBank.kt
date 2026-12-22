package id.suksessnbt.app

data class Subtest(val code: String, val name: String, val icon: String, val description: String, val topics: List<String>) {
    companion object {
        val all = listOf(
            Subtest("PU", "Penalaran Umum", "🧠", "Silogisme, analisis argumen, kesimpulan logis, dan pola hubungan.", listOf("Penalaran deduktif", "Analisis pernyataan", "Pola dan hubungan", "Interpretasi data")),
            Subtest("PPU", "Pengetahuan dan Pemahaman Umum", "📖", "Relasi antarpengetahuan, ide pokok, konsep umum, dan pengetahuan sosial.", listOf("Makna kata", "Relasi konsep", "Ide pokok", "Pengetahuan umum")),
            Subtest("PBM", "Pemahaman Bacaan dan Menulis", "✍️", "Memahami isi teks, makna kata, struktur, dan kebahasaan.", listOf("Ide pokok", "Kalimat efektif", "Ejaan", "Kepaduan paragraf")),
            Subtest("PK", "Pengetahuan Kuantitatif", "🔢", "Aljabar, aritmetika sosial, geometri, dan statistika dasar.", listOf("Aritmetika", "Aljabar", "Geometri", "Statistika")),
            Subtest("PenMat", "Penalaran Matematika", "🧮", "Pemodelan matematika dari data, grafik, tabel, dan soal cerita.", listOf("Pemodelan", "Interpretasi data", "Peluang", "Laju perubahan")),
            Subtest("LI", "Literasi Bahasa Indonesia", "🇮🇩", "Menganalisis teks, gagasan utama, simpulan, dan argumen.", listOf("Gagasan utama", "Inferensi", "Evaluasi argumen", "Informasi tersurat")),
            Subtest("Literasi Inggris", "Literasi Bahasa Inggris", "🇬🇧", "Vocabulary, main idea, inference, dan detail bacaan bahasa Inggris.", listOf("Main idea", "Vocabulary", "Inference", "Author's purpose"))
        )
    }
}

data class Question(
    val id: String, val subtest: String, val topic: String, val question: String,
    val options: List<String>, val answer: String, val explanation: String
)

object QuestionBank {
    val questions = listOf(
        Question("pu-01", "Penalaran Umum", "Kesimpulan logis", "Semua peserta klub membaca buku. Sebagian pembaca buku mengikuti lomba. Pernyataan yang pasti benar adalah …", listOf("Semua anggota klub mengikuti lomba", "Sebagian peserta lomba anggota klub", "Semua anggota klub membaca buku", "Tidak ada anggota klub membaca buku"), "C", "Premis pertama menyatakan secara langsung bahwa semua peserta klub membaca buku."),
        Question("ppu-01", "PPU", "Makna kata", "Dalam kalimat “Kebijakan itu mendapat respons positif”, makna kata respons adalah …", listOf("Tanggapan", "Peraturan", "Penolakan", "Keputusan"), "A", "Respons berarti reaksi atau tanggapan terhadap sesuatu."),
        Question("pbm-01", "PBM", "Kalimat efektif", "Pilih kalimat yang paling efektif.", listOf("Para siswa-siswa mengikuti ujian.", "Para siswa mengikuti ujian.", "Para siswa semuanya mengikuti ujian bersama-sama.", "Semua para siswa mengikuti ujian."), "B", "Kalimat efektif menghindari penanda jamak yang berlebihan."),
        Question("pk-01", "PK", "Persentase", "Nilai 25% dari 240 adalah …", listOf("40", "50", "60", "80"), "C", "25/100 × 240 = 60."),
        Question("pm-01", "Penalaran Matematika", "Pemodelan", "Sebuah taksi mengenakan biaya awal Rp7.000 dan Rp3.000 per kilometer. Model biaya untuk x kilometer adalah …", listOf("7.000x + 3.000", "3.000x + 7.000", "10.000x", "7.000 + x"), "B", "Biaya total adalah biaya awal ditambah biaya berdasarkan jarak."),
        Question("li-01", "Literasi Bahasa Indonesia", "Gagasan utama", "Perpustakaan digital memungkinkan siswa mengakses bacaan tanpa datang ke gedung perpustakaan. Gagasan utama teks adalah …", listOf("Harga gawai semakin mahal", "Akses bahan bacaan melalui perpustakaan digital lebih fleksibel", "Semua buku harus dicetak", "Jaringan internet tidak diperlukan"), "B", "Kalimat tersebut menekankan kemudahan akses bahan bacaan digital."),
        Question("le-01", "Literasi Bahasa Inggris", "Main idea", "Urban trees provide shade, absorb carbon dioxide, and create habitats for birds. What is the main idea?", listOf("Trees are harmful to cities", "Urban trees provide important environmental benefits", "Birds cannot live in cities", "Cities should remove old trees"), "B", "The sentences list several benefits of urban trees.")
    )
}

object QuizScoring {
    fun score(correct: Int, total: Int): Int = if (total <= 0) 0 else (correct.coerceIn(0, total) * 100f / total).toInt()
}
