package com.sadique.launcher

/** Nearest eighth of a synodic month from the 3 Jan 2026 11:00 UTC full Moon. */
internal object LunarPhase {
    fun index(utcMillis: Long): Int {
        val cycles = (utcMillis - 1_767_438_000_000.0) / (29.53059 * 86_400_000)
        return (Math.round(8 * cycles) and 7L).toInt()
    }
}
