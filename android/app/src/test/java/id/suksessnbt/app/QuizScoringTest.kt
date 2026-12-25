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

    @Test fun handlesInvalidTotalsAndClampsCorrectAnswers() {
        assertEquals(0, QuizScoring.score(1, 0))
        assertEquals(100, QuizScoring.score(10, 4))
        assertEquals(0, QuizScoring.score(-1, 4))
    }
}
