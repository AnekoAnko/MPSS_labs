package com.example.lab7_autorotatemanager.domain.logic

import com.example.lab7_autorotatemanager.domain.model.AppSettings
import com.example.lab7_autorotatemanager.domain.model.Comparison
import com.example.lab7_autorotatemanager.domain.model.Metric
import com.example.lab7_autorotatemanager.domain.model.SettingField

/** Result of checking one text field. */
sealed interface FieldCheck<out T> {
    data class Valid<T>(val value: T) : FieldCheck<T>
    data class Invalid(val message: String) : FieldCheck<Nothing>
}

/**
 * Checks user input before it reaches the logic, so no text can crash the app or break it:
 * empty, too long, not a number, NaN/∞, out of range, or contradicting another field.
 */
object InputValidator {

    /** Longest accepted input; longer text is rejected before parsing. */
    const val MAX_LENGTH = 7

    /** Minimum gap between the tilt threshold and the off level, degrees. */
    const val MIN_OFF_LEVEL = 5

    private val INTEGER = Regex("""^-?\d+$""")
    private val DECIMAL = Regex("""^-?\d+([.,]\d+)?$""")

    /** Whole number in [field]'s range. */
    fun checkSetting(field: SettingField, text: String): FieldCheck<Int> {
        val t = text.trim()
        basicError(t)?.let { return FieldCheck.Invalid(it) }
        if (!INTEGER.matches(t)) return FieldCheck.Invalid("Введіть ціле число")
        val value = t.toIntOrNull() ?: return FieldCheck.Invalid("Завелике число")
        if (value !in field.min..field.max) return FieldCheck.Invalid("Допустимо ${field.rangeText}")
        return FieldCheck.Valid(value)
    }

    /** Rules that involve several fields; returns field → message. */
    fun crossCheck(s: AppSettings): Map<SettingField, String> = buildMap {
        if (s.tiltThreshold - s.tiltHysteresis < MIN_OFF_LEVEL) {
            put(SettingField.TILT_HYSTERESIS, "Має бути менше за поріг щонайменше на $MIN_OFF_LEVEL°")
        }
    }

    /** Validates a full form; returns either settings or per-field errors. */
    fun checkAll(texts: Map<SettingField, String>, base: AppSettings): Pair<AppSettings?, Map<SettingField, String>> {
        val errors = LinkedHashMap<SettingField, String>()
        var result = base
        for (field in SettingField.entries) {
            when (val c = checkSetting(field, texts[field] ?: base.valueOf(field).toString())) {
                is FieldCheck.Valid -> result = result.with(field, c.value)
                is FieldCheck.Invalid -> errors[field] = c.message
            }
        }
        if (errors.isEmpty()) errors.putAll(crossCheck(result))
        return (if (errors.isEmpty()) result else null) to errors
    }

    /**
     * Threshold of a smart rule: decimal within the physical range of the metric
     * and reachable by the comparison (e.g. "|a| < 0" can never fire).
     */
    fun checkRuleThreshold(metric: Metric, comparison: Comparison, text: String): FieldCheck<Float> {
        val t = text.trim()
        basicError(t)?.let { return FieldCheck.Invalid(it) }
        if (!DECIMAL.matches(t)) return FieldCheck.Invalid("Поріг має бути числом, напр. 10 або 7,5")
        val value = t.replace(',', '.').toFloatOrNull()
        if (value == null || value.isNaN() || value.isInfinite()) return FieldCheck.Invalid("Некоректне число")
        if (value < metric.min || value > metric.max) {
            return FieldCheck.Invalid("Для ${metric.label} допустимо ${fmt(metric.min)}…${fmt(metric.max)} ${metric.unit}")
        }
        val unreachable = when (comparison) {
            Comparison.GREATER -> value >= metric.max
            Comparison.LESS -> value <= metric.min
        }
        if (unreachable) return FieldCheck.Invalid("Умова «${metric.label} ${comparison.symbol} ${fmt(value)}» ніколи не виконається")
        return FieldCheck.Valid(value)
    }

    private fun basicError(t: String): String? = when {
        t.isEmpty() -> "Поле не може бути порожнім"
        t.length > MAX_LENGTH -> "Не більше $MAX_LENGTH символів"
        else -> null
    }

    private fun fmt(v: Float): String = if (v == v.toInt().toFloat()) v.toInt().toString() else "%.1f".format(v)
}
