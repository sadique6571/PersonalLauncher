package com.sadique.launcher

import org.junit.Assert.assertEquals
import org.junit.Test

class LunarPhaseTest {
    @Test fun eightPhasesWrapAcrossTheReferenceDate() {
        for (step in -16..16) {
            val time = 1_767_438_000_000L + Math.round(step * 29.53059 * 86400000 / 8)
            assertEquals(step and 7, LunarPhase.index(time))
        }
    }
}
