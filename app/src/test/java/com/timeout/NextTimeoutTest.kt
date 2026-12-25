package com.timeout

import org.junit.Assert.assertEquals
import org.junit.Test

class NextTimeoutTest {
    @Test
    fun cyclesThroughPresets() {
        assertEquals(30_000, nextTimeout(15_000))
        assertEquals(15_000, nextTimeout(600_000))
        assertEquals(300_000, nextTimeout(180_000))     // custom value: next longer preset
        assertEquals(15_000, nextTimeout(Int.MAX_VALUE)) // longer than all presets
    }
}
