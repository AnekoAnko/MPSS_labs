package com.example.lab7_autorotatemanager.domain.model

/**
 * User-editable settings. Only values that are safe to change are exposed;
 * each one has a range (see [SettingField]) checked before saving.
 */
data class AppSettings(
    /** Tilt above which the siren and floodlight turn on, degrees. */
    val tiltThreshold: Int = 60,
    /** The alarm turns off below threshold − hysteresis, degrees. */
    val tiltHysteresis: Int = 10,
    /** How long the tilt must stay above the threshold before the alarm, ms. */
    val tiltHoldMs: Int = 300,
    /** Minimum model confidence for a prediction to count, %. */
    val aiMinConfidencePct: Int = 60,
    /** How many predictions in a row confirm a new activity. */
    val aiConfirmations: Int = 2,
    /** How long the AI alarm stays on after the anomaly ends, s. */
    val aiAlarmHoldSec: Int = 5,
    /** How long sensor records are kept in the database, hours. */
    val retentionHours: Int = 24,
    /** Light / dark theme or follow the system. */
    val themeMode: ThemeMode = ThemeMode.SYSTEM
) {
    fun valueOf(field: SettingField): Int = when (field) {
        SettingField.TILT_THRESHOLD -> tiltThreshold
        SettingField.TILT_HYSTERESIS -> tiltHysteresis
        SettingField.TILT_HOLD_MS -> tiltHoldMs
        SettingField.AI_MIN_CONFIDENCE -> aiMinConfidencePct
        SettingField.AI_CONFIRMATIONS -> aiConfirmations
        SettingField.AI_ALARM_HOLD -> aiAlarmHoldSec
        SettingField.RETENTION_HOURS -> retentionHours
    }

    fun with(field: SettingField, value: Int): AppSettings = when (field) {
        SettingField.TILT_THRESHOLD -> copy(tiltThreshold = value)
        SettingField.TILT_HYSTERESIS -> copy(tiltHysteresis = value)
        SettingField.TILT_HOLD_MS -> copy(tiltHoldMs = value)
        SettingField.AI_MIN_CONFIDENCE -> copy(aiMinConfidencePct = value)
        SettingField.AI_CONFIRMATIONS -> copy(aiConfirmations = value)
        SettingField.AI_ALARM_HOLD -> copy(aiAlarmHoldSec = value)
        SettingField.RETENTION_HOURS -> copy(retentionHours = value)
    }

    /** Every value clamped to its range (used when reading possibly corrupted storage). */
    fun coerced(): AppSettings =
        SettingField.entries.fold(this) { s, f -> s.with(f, s.valueOf(f).coerceIn(f.min, f.max)) }

    val retentionMs: Long get() = retentionHours * 60L * 60L * 1000L
    val aiAlarmHoldMs: Long get() = aiAlarmHoldSec * 1000L
    val aiMinConfidence: Float get() = aiMinConfidencePct / 100f
}

/** Editable fields with their limits. All values are whole numbers. */
enum class SettingField(
    val label: String,
    val unit: String,
    val min: Int,
    val max: Int,
    val group: SettingGroup
) {
    TILT_THRESHOLD("Поріг тривоги за нахилом", "°", 15, 170, SettingGroup.ALARM),
    TILT_HYSTERESIS("Гістерезис вимкнення", "°", 1, 30, SettingGroup.ALARM),
    TILT_HOLD_MS("Витримка перед тривогою", "мс", 0, 2_000, SettingGroup.ALARM),
    AI_MIN_CONFIDENCE("Мінімальна впевненість моделі", "%", 50, 99, SettingGroup.AI),
    AI_CONFIRMATIONS("Підтверджень поспіль", "раз", 1, 5, SettingGroup.AI),
    AI_ALARM_HOLD("Утримання тривоги після аномалії", "с", 1, 60, SettingGroup.AI),
    RETENTION_HOURS("Зберігати історію", "год", 1, 168, SettingGroup.STORAGE);

    val rangeText: String get() = "$min–$max $unit"
}

/** App color theme. */
enum class ThemeMode(val label: String) {
    SYSTEM("Як у системі"),
    LIGHT("Світла"),
    DARK("Темна")
}

enum class SettingGroup(val title: String) {
    ALARM("Тривога за нахилом"),
    AI("Розпізнавання активності (ШІ)"),
    STORAGE("Локальна база даних")
}
