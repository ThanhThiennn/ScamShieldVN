package vn.scamshield.feature.practice

import org.junit.Assert.*
import org.junit.Test

class PracticeTest {
    @Test fun answerOnceReviewRestoreAndFinish() {
        var state = PracticeState()
        assertTrue(scenarios.size >= 8)
        for ((index, item) in scenarios.withIndex()) {
            assertEquals(index, state.index)
            assertSame(state, state.next())
            assertTrue(item.feedback.isNotBlank() && item.correct in item.choices.indices)
            val review = state.choose(index, item.correct)
            assertEquals(index + 1, review.score)
            assertSame(review, review.choose(index, item.correct))
            assertEquals(item.correct, review.answer)
            assertEquals(review, PracticeState.restore(review.save()))
            state = review.next()
            assertSame(state, state.choose(index, item.correct))
        }
        assertTrue(PracticeState.restore(state.save()).finished)
        assertSame(state, state.choose(state.index, 0))
    }

    @Test fun wrongInvalidAndCorruptState() {
        val start = PracticeState()
        assertSame(start, start.choose(0, -1))
        assertEquals(0, start.choose(0, (scenarios[0].correct + 1) % 3).score)
        assertEquals(start, PracticeState.restore(intArrayOf(99, 1)))
        assertEquals(start, PracticeState.restore(intArrayOf(1)))
    }
}
