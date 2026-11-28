@file:OptIn(ExperimentalCoroutinesApi::class)

package com.example.lab7_autorotatemanager.domain.logic

import com.example.lab7_autorotatemanager.domain.model.ActivityClass
import com.example.lab7_autorotatemanager.domain.model.DeviceOrientation
import com.example.lab7_autorotatemanager.domain.model.Prediction
import com.example.lab7_autorotatemanager.domain.model.SensorSample
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** Median filter, record policy, orientation detector, sensor hub, prediction smoother. */
class FiltersAndPoliciesTest {

    @Test
    fun medianFilter_removesSingleSpike() {
        val f = MedianNoiseFilter(window = 3)
        f.apply(1f, 1f, 1f)
        f.apply(1f, 1f, 1f)
        val (x, _, _) = f.apply(50f, 1f, 1f)   // spike
        assertEquals(1f, x, 0f)
    }

    @Test
    fun medianFilter_window1PassesThroughAndEvenWindowAverages() {
        val f = MedianNoiseFilter(window = 1)
        assertEquals(Triple(7f, 8f, 9f), f.apply(7f, 8f, 9f))
        f.window = 2
        f.apply(2f, 2f, 2f)
        assertEquals(3f, f.apply(4f, 4f, 4f).first, 0f)
        f.window = 0                              // coerced to 1
        assertEquals(1, f.window)
    }

    @Test
    fun recordPolicy_reasons() {
        val p = RecordPolicy(minDelta = 3f, minIntervalMs = 250, heartbeatMs = 5_000)
        assertEquals(RecordReason.FIRST, p.check(10f, 0))
        assertNull(p.check(20f, 100))                         // too soon
        assertEquals(RecordReason.CHANGE, p.check(20f, 300))
        assertNull(p.check(21f, 600))                         // small change
        assertEquals(RecordReason.TIMER, p.check(21f, 5_400))
        assertEquals(RecordReason.EVENT, p.check(21f, 5_401, force = true))
        p.fastMode = true
        assertEquals(RecordReason.FAST, p.check(21f, 5_700))
        p.reset()
        assertEquals(RecordReason.FIRST, p.check(0f, 0))
    }

    @Test
    fun orientation_classifyAndHold() {
        assertEquals(DeviceOrientation.FLAT, OrientationDetector.classify(0f, 0f, 9.8f))
        assertEquals(DeviceOrientation.PORTRAIT, OrientationDetector.classify(0f, 9.8f, 0f))
        assertEquals(DeviceOrientation.UPSIDE_DOWN, OrientationDetector.classify(0f, -9.8f, 0f))
        assertEquals(DeviceOrientation.LANDSCAPE_LEFT, OrientationDetector.classify(9.8f, 0f, 0f))
        assertEquals(DeviceOrientation.LANDSCAPE_RIGHT, OrientationDetector.classify(-9.8f, 0f, 0f))
        assertNull(OrientationDetector.classify(5f, 5f, 5f))       // in between
        assertNull(OrientationDetector.classify(6f, 1f, 0f))

        val d = OrientationDetector(holdTimeMs = 400)
        assertNull(d.update(9.8f, 0f, 0f, 0))
        assertNull(d.update(9.8f, 0f, 0f, 200))
        assertEquals(DeviceOrientation.LANDSCAPE_LEFT, d.update(9.8f, 0f, 0f, 400))
        assertNull(d.update(9.8f, 0f, 0f, 500))                    // same as current
        assertEquals(DeviceOrientation.LANDSCAPE_LEFT, d.current)
    }

    @Test
    fun sensorHub_publishesRawAndFiltered() = runTest(UnconfinedTestDispatcher()) {
        val hub = SensorHub()
        var raw: SensorSample? = null
        var filtered: SensorSample? = null
        val j1 = launch { raw = hub.raw.first() }
        val j2 = launch { filtered = hub.filtered.first() }
        val smooth = hub.publish(SensorSample(10f, 0f, 0f, 1))
        j1.join(); j2.join()
        assertEquals(10f, raw!!.x, 0f)
        assertEquals(smooth, filtered)
        assertEquals(2f, smooth.x, 0.01f)      // 0.8·0 + 0.2·10
        assertNotNull(LowPassFilter(0.5f).apply(SensorSample(2f, 2f, 2f, 0)))
    }

    @Test
    fun smoother_needsConfidenceAndConfirmations() {
        val s = PredictionSmoother(minConfidence = 0.6f, confirmations = 2)
        val walking = Prediction(floatArrayOf(0.1f, 0.8f, 0.05f, 0.05f), 0f, 0)
        val unsure = Prediction(floatArrayOf(0.3f, 0.4f, 0.2f, 0.1f), 0f, 0)
        assertNull(s.update(walking))
        assertNull(s.update(unsure))           // breaks the streak
        assertNull(s.update(walking))
        assertEquals(ActivityClass.WALKING, s.update(walking))
        assertNull(s.update(walking))          // already stable
        s.reset()
        assertEquals(ActivityClass.STILL, s.stable)
    }
}
