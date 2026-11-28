package com.example.lab7_autorotatemanager.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Domain models: metrics, rules, settings, predictions. */
class ModelsTest {

    @Test
    fun metricValues() {
        assertEquals(1f, Metric.X.of(1f, 2f, 3f), 0f)
        assertEquals(2f, Metric.Y.of(1f, 2f, 3f), 0f)
        assertEquals(3f, Metric.Z.of(1f, 2f, 3f), 0f)
        assertEquals(5f, Metric.MAGNITUDE.of(3f, 4f, 0f), 0.001f)
        assertEquals(0f, Metric.DYNAMIC.of(0f, Metric.GRAVITY, 0f), 0.001f)
        assertEquals(90f, Metric.TILT.of(0f, 0f, 9.81f), 0.5f)
    }

    @Test
    fun comparisonAndDescribe() {
        assertTrue(Comparison.GREATER.test(11f, 10f))
        assertFalse(Comparison.GREATER.test(10f, 10f))
        assertTrue(Comparison.LESS.test(9f, 10f))
        val rule = ScenarioRule(metric = Metric.X, comparison = Comparison.GREATER, threshold = 10f, action = ActuatorType.VIBRATION)
        assertTrue(rule.describe().contains("X > 10"))
        assertEquals(3, ScenarioRule.DEFAULTS.size)
    }

    @Test
    fun settingsAccessors() {
        val s = AppSettings()
        SettingField.entries.forEach { f -> assertEquals(7, s.with(f, 7).valueOf(f)) }
        val broken = AppSettings(tiltThreshold = 999, aiConfirmations = -5)
        val fixed = broken.coerced()
        assertEquals(170, fixed.tiltThreshold)
        assertEquals(1, fixed.aiConfirmations)
        assertEquals(24 * 3_600_000L, s.retentionMs)
        assertEquals(5_000L, s.aiAlarmHoldMs)
        assertEquals(0.6f, s.aiMinConfidence, 0.0001f)
        assertEquals("15–170 °", SettingField.TILT_THRESHOLD.rangeText)
        assertEquals(SettingGroup.ALARM, SettingField.TILT_HOLD_MS.group)
    }

    @Test
    fun predictionAndActivity() {
        val p = Prediction(floatArrayOf(0.1f, 0.2f, 0.6f, 0.1f), 1f, 5)
        assertEquals(ActivityClass.RUNNING, p.best)
        assertEquals(0.6f, p.confidence, 0f)
        assertEquals("Running (60%)", p.format())
        assertEquals(p, Prediction(floatArrayOf(0.1f, 0.2f, 0.6f, 0.1f), 1f, 5))
        assertNotEquals(p, Prediction(floatArrayOf(1f, 0f, 0f, 0f), 1f, 5))
        assertEquals(p.hashCode(), p.copy().hashCode())
        assertEquals(ActivityClass.ANOMALY, ActivityClass.fromIndex(3))
        assertEquals(ActivityClass.STILL, Prediction(FloatArray(0), 0f, 0).best)
    }

    @Test
    fun readingAndModelInfo() {
        assertEquals(5f, SensorReading(3f, 4f, 0f, 0f, "FLAT").magnitude, 0.001f)
        val info = ModelInfo("m.tflite", 10, listOf(1, 20, 3), "FLOAT32", listOf(1, 4), "FLOAT32", emptyList())
        assertEquals("in [1, 20, 3] FLOAT32 → out [1, 4] FLOAT32", info.describe())
        assertEquals("Хмару не налаштовано: додайте FIREBASE_DB_URL у local.properties", CloudNotConfiguredException().message)
    }
}
