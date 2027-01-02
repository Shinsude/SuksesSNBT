package id.suksessnbt.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Subtest(val code: String, val name: String, val icon: String, val description: String, val topics: List<String>) {
    companion object {
        val all = listOf(
            Subtest("PU", "Penalaran Umum", "🧠", "Silogisme, analisis argumen, kesimpulan logis, dan pola hubungan.", listOf("Penalaran deduktif", "Analisis pernyataan", "Pola dan hubungan", "Interpretasi data")),
            Subtest("PPU", "Pengetahuan dan Pemahaman Umum", "📖", "Relasi antarpengetahuan, ide pokok, konsep umum, dan pengetahuan sosial.", listOf("Makna kata", "Relasi konsep", "Ide pokok", "Pengetahuan umum")),
            Subtest("PBM", "Pemahaman Bacaan dan Menulis", "✍️", "Memahami isi teks, makna kata, struktur, dan kebahasaan.", listOf("Ide pokok", "Kalimat efektif", "Ejaan", "Kepaduan paragraf")),
            Subtest("PK", "Pengetahuan Kuantitatif", "🔢", "Aljabar, aritmetika sosial, geometri, dan statistika dasar.", listOf("Aritmetika", "Aljabar", "Geometri", "Statistika")),
            Subtest("PM", "Penalaran Matematika", "🧮", "Pemodelan matematika dari data, grafik, tabel, dan soal cerita.", listOf("Pemodelan", "Interpretasi data", "Peluang", "Laju perubahan")),
            Subtest("LI", "Literasi Bahasa Indonesia", "🇮🇩", "Menganalisis teks, gagasan utama, simpulan, dan argumen.", listOf("Gagasan utama", "Inferensi", "Evaluasi argumen", "Informasi tersurat")),
            Subtest("LE", "Literasi Bahasa Inggris", "🇬🇧", "Vocabulary, main idea, inference, dan detail bacaan bahasa Inggris.", listOf("Main idea", "Vocabulary", "Inference", "Author's purpose"))
        )
    }
}

data class Question(
    val id: String, val subtest: String, val topic: String, val difficulty: String,
    val question: String, val options: List<String>, val answer: String, val explanation: String
)

object QuestionBank {
    fun load(context: Context): List<Question> {
        val raw = context.assets.open("snbt_questions.json").bufferedReader().use { it.readText() }
        val array = JSONArray(raw)
        return (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            val options = item.getJSONArray("options")
            val explanation = item.optJSONObject("explanation") ?: JSONObject()
            Question(
                id = item.optString("id"),
                subtest = item.optString("subtest"),
                topic = item.optString("topic"),
                difficulty = item.optString("difficulty"),
                question = item.optString("question"),
                options = (0 until options.length()).map { options.getString(it) },
                answer = item.optString("answer"),
                explanation = explanation.optString("correct").ifBlank { explanation.optString("summary") }
            )
        }
    }

    fun select(all: List<Question>, perSubtest: Int): List<Question> {
        val balanced = Subtest.all.flatMap { subtest ->
            val legacyAliases = when (subtest.code) {
                "PM" -> listOf("PenMat")
                "LE" -> listOf("Literasi Inggris")
                else -> emptyList()
            }
            all.filter {
                it.subtest.equals(subtest.code, ignoreCase = true) ||
                    it.subtest.equals(subtest.name, ignoreCase = true) ||
                    legacyAliases.any { alias -> it.subtest.equals(alias, ignoreCase = true) }
            }.shuffled().take(perSubtest)
        }
        return balanced
    }
}

object QuizScoring {
    fun score(correct: Int, total: Int): Int = if (total <= 0) 0 else Math.round(correct.coerceIn(0, total) * 100f / total)
}
