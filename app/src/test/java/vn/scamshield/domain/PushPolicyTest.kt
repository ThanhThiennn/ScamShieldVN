package vn.scamshield.domain

import org.junit.Assert.*
import org.junit.Test

class PushPolicyTest {
    private val event = "a".repeat(20)
    private val message = mapOf("kind" to "family", "device" to "device1", "event" to event)
    @Test fun onlyBoundDeviceAndFreshEvent() {
        assertTrue(PushPolicy.accept(message, "device1", emptySet()))
        assertFalse(PushPolicy.accept(message, "other", emptySet()))
        assertFalse(PushPolicy.accept(message, null, emptySet()))
        assertFalse(PushPolicy.accept(message, "device1", setOf(event)))
        assertFalse(PushPolicy.accept(message + ("text" to "test"), "device1", emptySet()))
        assertFalse(PushPolicy.accept(message + ("event" to "invalid/id"), "device1", emptySet()))
    }
    @Test fun linkMustStillBeValid() {
        val members = listOf("a", "b")
        fun active(state: String, start: Long, sender: String = "b") =
            PushPolicy.active("a", sender, "a~b", members, state, start, 20)
        assertTrue(active("active", 10))
        assertFalse(active("pending", 10))
        assertFalse(active("active", 30))
        assertFalse(active("active", 10, "c"))
        assertFalse(active("active", 10, "a"))
    }
}
