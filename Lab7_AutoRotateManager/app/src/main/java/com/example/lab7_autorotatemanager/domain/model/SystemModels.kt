package com.example.lab7_autorotatemanager.domain.model

/** Actuators controllable from the dashboard and scenarios. */
enum class ActuatorType(val label: String) {
    FLASHLIGHT("Прожектор"),
    SIREN("Сирена"),
    LAMP("Лампа (реле)"),
    VIBRATION("Вібрація"),
    HUB_RELAY("Реле BLE-хаба")
}

/** Who requested an actuator change. */
enum class RequestSource(val label: String) {
    DASHBOARD("Dashboard"),
    SCENARIO("Smart-сценарій")
}

/**
 * Actuator change request. Dashboard and scenarios don't touch hardware; they post a request
 * to the shared bus and the owner executes it (ControlViewModel or BleViewModel for the hub relay).
 */
data class ActuatorRequest(
    val type: ActuatorType,
    val on: Boolean,
    val source: RequestSource,
    /** Reason shown in the log, e.g. the rule text. */
    val reason: String = ""
)

/** Actual actuator state (published by ControlViewModel). */
data class ActuatorSnapshot(
    val flashlight: Boolean = false,
    val siren: Boolean = false,
    val lamp: Boolean = false,
    val hubRelay: Boolean = false
)

/** Cloud status for the dashboard (published by CloudViewModel). */
data class CloudLink(
    val configured: Boolean = true,
    val online: Boolean = true,
    val status: String = "—",
    val pending: Int = 0,
    val lastSync: String? = null
)

/** BLE status for the dashboard (published by BleViewModel). */
data class BleLink(
    val state: String = "Disconnected",
    val linkUp: Boolean = false,
    val device: String? = null,
    val lastStatus: String? = null,
    val lastCommand: String? = null
)

/** Latest prediction for the dashboard (published by AiViewModel). */
data class AiSnapshot(
    val enabled: Boolean = true,
    val stable: ActivityClass = ActivityClass.STILL,
    val current: ActivityClass? = null,
    val confidence: Float = 0f
)

/** Actual actuator state reported to the cloud (status/{deviceId}). */
data class ActuatorReport(
    val flashlight: Boolean,
    val flashlightHardware: Boolean,
    val siren: Boolean,
    val lamp: Boolean,
    val alarm: Boolean,
    val tilt: Float,
    val threshold: Float,
    val lastSource: String,
    /** Confirmed ML state and critical flag. */
    val activity: String = "STILL",
    val critical: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
