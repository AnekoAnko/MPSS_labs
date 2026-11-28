package com.example.lab7_autorotatemanager.domain.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tilt alarm: threshold, hold time, hysteresis and clamping. */
class DecisionEngineTest {

    // Gravity along Y = upright (0°), along Z = flat (90°), along −Y = upside down (180°)
    private val upright = Triple(0f, 9.81f, 0f)
    private val flat = Triple(0f, 0f, 9.81f)

    private fun DecisionEngine.feed(v: Triple<Float, Float, Float>, t: Long) = evaluate(v.first, v.second, v.third, t)

    @Test
    fun tiltDegrees_matchesGeometry() {
        assertEquals(0f, DecisionEngine.tiltDegrees(0f, 9.81f, 0f), 0.5f)
        assertEquals(90f, DecisionEngine.tiltDegrees(0f, 0f, 9.81f), 0.5f)
        assertEquals(180f, DecisionEngine.tiltDegrees(0f, -9.81f, 0f), 0.5f)
        assertEquals(0f, DecisionEngine.tiltDegrees(0f, 0f, 0.1f), 0f)   // no data / free fall
    }

    @Test
    fun activatesOnlyAfterHoldTime() {
        val e = DecisionEngine(threshold = 60f, holdMs = 300)
        assertEquals(Decision.NO_CHANGE, e.feed(flat, 0).decision)
        assertEquals(Decision.NO_CHANGE, e.feed(flat, 200).decision)
        val r = e.feed(flat, 300)
        assertEquals(Decision.ACTIVATE, r.decision)
        assertTrue(r.alarmActive)
    }

    @Test
    fun shortSpikeIsIgnored() {
        val e = DecisionEngine(threshold = 60f, holdMs = 300)
        e.feed(flat, 0)
        e.feed(upright, 100)                // condition broken → timer reset
        assertEquals(Decision.NO_CHANGE, e.feed(flat, 350).decision)
        assertFalse(e.alarmActive)
    }

    @Test
    fun deactivatesBelowThresholdMinusHysteresis() {
        val e = DecisionEngine(threshold = 60f, hysteresis = 10f, holdMs = 0)
        e.feed(flat, 0)
        assertTrue(e.alarmActive)
        // 55° is below the threshold but inside the hysteresis band: stays on
        val y55 = 9.81f * kotlin.math.cos(Math.toRadians(55.0)).toFloat()
        val z55 = 9.81f * kotlin.math.sin(Math.toRadians(55.0)).toFloat()
        assertEquals(Decision.NO_CHANGE, e.evaluate(0f, y55, z55, 10).decision)
        assertEquals(Decision.DEACTIVATE, e.feed(upright, 20).decision)
        assertFalse(e.alarmActive)
    }

    @Test
    fun thresholdIsClampedAndResetClearsState() {
        val e = DecisionEngine(threshold = 500f)
        assertEquals(DecisionEngine.MAX_THRESHOLD, e.threshold, 0f)
        e.threshold = 1f
        assertEquals(DecisionEngine.MIN_THRESHOLD, e.threshold, 0f)
        e.holdMs = 0
        e.feed(flat, 0)
        assertTrue(e.alarmActive)
        e.reset()
        assertFalse(e.alarmActive)
    }
}
