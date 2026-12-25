package vn.scamshield.feature.family

import org.junit.Assert.*
import org.junit.Test
import vn.scamshield.domain.FamilyLink

class FamilyCursorTest {
    @Test fun highRiskCannotReuseASecondPageAsTheFirstPage() {
        val live = FeedState<FamilyLink>(loading = false)
        assertTrue(live.isFirstServerPage())
        assertFalse(live.copy(cursor = "lastRow").isFirstServerPage())
        assertFalse(live.copy(offline = true).isFirstServerPage())
        assertFalse(live.copy(loading = true).isFirstServerPage())
        assertFalse(live.copy(error = "offline").isFirstServerPage())
    }
}
