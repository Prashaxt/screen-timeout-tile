package com.timeout

import org.junit.Assert.assertEquals
import org.junit.Test

class NextTimeoutTest {
    private val all = selectedTimeouts(-1)

    @Test
    fun cyclesThroughPresets() {
        assertEquals(30_000, nextTimeout(15_000, all))
        assertEquals(15_000, nextTimeout(600_000, all))
        assertEquals(300_000, nextTimeout(180_000, all))     // custom value: next longer preset
        assertEquals(15_000, nextTimeout(Int.MAX_VALUE, all)) // longer than all presets
    }

    @Test
    fun skipsUnselectedPresets() {
        val some = selectedTimeouts(0b010010) // 30 sec and 5 min
        assertEquals(listOf(30_000, 300_000), some)
        assertEquals(300_000, nextTimeout(30_000, some))
        assertEquals(30_000, nextTimeout(300_000, some))
        assertEquals(300_000, nextTimeout(60_000, some))     // current value was unticked
    }
}
