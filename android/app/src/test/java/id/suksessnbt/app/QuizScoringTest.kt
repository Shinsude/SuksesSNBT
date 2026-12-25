package id.suksessnbt.app

import org.junit.Assert.assertEquals
import org.junit.Test

class QuizScoringTest {
    @Test fun computesPercentage() {
        assertEquals(100, QuizScoring.score(7, 7))
        assertEquals(50, QuizScoring.score(1, 2))
        assertEquals(67, QuizScoring.score(2, 3))
        assertEquals(33, QuizScoring.score(1, 3))
        assertEquals(0, QuizScoring.score(0, 7))
    }

    @Test fun keepsLegacyOfflineSubjectAliases() {
        val localQuestions = listOf(
            Question("pm-local", "PenMat", "Aljabar", "medium", "Soal matematika", listOf("1", "2"), "A", ""),
            Question("le-local", "Literasi Inggris", "Reading", "medium", "English question", listOf("A", "B"), "B", "")
        )
        val selected = QuestionBank.select(localQuestions, 1)
        assertEquals(setOf("pm-local", "le-local"), selected.map { it.id }.toSet())
    }

    @Test fun roundTripsProgressThroughRoomEntity() {
        val original = ProgressEntry("attempt-1", "latihan", "Latihan PU", 67, 2, 1, 0, 3, 123456L)
        val restored = original.toEntity("guest").toProgressEntry()
        assertEquals(original, restored)
    }

    @Test fun handlesInvalidTotalsAndClampsCorrectAnswers() {
        assertEquals(0, QuizScoring.score(1, 0))
        assertEquals(100, QuizScoring.score(10, 4))
        assertEquals(0, QuizScoring.score(-1, 4))
    }
}
