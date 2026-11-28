package com.example.lab7_autorotatemanager.domain.logic

import com.example.lab7_autorotatemanager.domain.model.AppSettings
import com.example.lab7_autorotatemanager.domain.model.Comparison
import com.example.lab7_autorotatemanager.domain.model.Metric
import com.example.lab7_autorotatemanager.domain.model.SettingField
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Edge cases of user input: nothing a user types may crash the app or break the logic. */
class InputValidatorTest {

    private fun invalid(c: FieldCheck<*>) = (c as FieldCheck.Invalid).message

    @Test
    fun setting_acceptsValueInRange() {
        assertEquals(FieldCheck.Valid(60), InputValidator.checkSetting(SettingField.TILT_THRESHOLD, " 60 "))
        assertEquals(FieldCheck.Valid(15), InputValidator.checkSetting(SettingField.TILT_THRESHOLD, "15"))
        assertEquals(FieldCheck.Valid(170), InputValidator.checkSetting(SettingField.TILT_THRESHOLD, "170"))
    }

    @Test
    fun setting_rejectsBadInput() {
        val f = SettingField.TILT_THRESHOLD
        assertTrue(invalid(InputValidator.checkSetting(f, "")).contains("порожнім"))
        assertTrue(invalid(InputValidator.checkSetting(f, "12345678")).contains("символів"))
        assertTrue(invalid(InputValidator.checkSetting(f, "abc")).contains("ціле"))
        assertTrue(invalid(InputValidator.checkSetting(f, "6.5")).contains("ціле"))
        assertTrue(invalid(InputValidator.checkSetting(f, "14")).contains("15–170"))
        assertTrue(invalid(InputValidator.checkSetting(f, "-1")).contains("15–170"))
        assertTrue(invalid(InputValidator.checkSetting(f, "9999999")).contains("15–170"))
    }

    @Test
    fun crossCheck_hysteresisMustLeaveRoom() {
        assertTrue(InputValidator.crossCheck(AppSettings()).isEmpty())
        val errors = InputValidator.crossCheck(AppSettings(tiltThreshold = 20, tiltHysteresis = 18))
        assertNotNull(errors[SettingField.TILT_HYSTERESIS])
    }

    @Test
    fun checkAll_returnsSettingsOrErrors() {
        val base = AppSettings()
        val (ok, noErrors) = InputValidator.checkAll(mapOf(SettingField.RETENTION_HOURS to "48"), base)
        assertEquals(48, ok!!.retentionHours)
        assertTrue(noErrors.isEmpty())

        val (bad, errors) = InputValidator.checkAll(mapOf(SettingField.AI_CONFIRMATIONS to "0"), base)
        assertNull(bad)
        assertNotNull(errors[SettingField.AI_CONFIRMATIONS])

        val (cross, crossErrors) = InputValidator.checkAll(
            mapOf(SettingField.TILT_THRESHOLD to "20", SettingField.TILT_HYSTERESIS to "30"), base
        )
        assertNull(cross)
        assertNotNull(crossErrors[SettingField.TILT_HYSTERESIS])
    }

    @Test
    fun ruleThreshold_rangeFormatAndReachability() {
        assertEquals(FieldCheck.Valid(7.5f), InputValidator.checkRuleThreshold(Metric.X, Comparison.GREATER, "7,5"))
        assertEquals(FieldCheck.Valid(-3f), InputValidator.checkRuleThreshold(Metric.Z, Comparison.LESS, "-3"))
        assertTrue(invalid(InputValidator.checkRuleThreshold(Metric.X, Comparison.GREATER, "1e5")).contains("числом"))
        assertTrue(invalid(InputValidator.checkRuleThreshold(Metric.X, Comparison.GREATER, "")).contains("порожнім"))
        assertTrue(invalid(InputValidator.checkRuleThreshold(Metric.X, Comparison.GREATER, "50")).contains("-40"))
        assertTrue(invalid(InputValidator.checkRuleThreshold(Metric.TILT, Comparison.GREATER, "180")).contains("ніколи"))
        assertTrue(invalid(InputValidator.checkRuleThreshold(Metric.MAGNITUDE, Comparison.LESS, "0")).contains("ніколи"))
        assertTrue(invalid(InputValidator.checkRuleThreshold(Metric.DYNAMIC, Comparison.LESS, "0,5,5")).contains("числом"))
    }
}
