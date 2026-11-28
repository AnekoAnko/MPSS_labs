package com.example.lab7_autorotatemanager.domain.model

/** Firebase node the app reads commands from. */
const val CONTROL_PATH = "control"

/** How cloud commands are received. */
enum class RemoteMode(val label: String) {
    SDK("Firebase SDK · ValueEventListener"),
    SSE("REST Streaming (SSE) · OkHttp"),
    NONE("не налаштовано")
}

/** Cloud-to-device channel state. */
enum class RemoteConnection(val label: String) {
    DISCONNECTED("відключено"),
    CONNECTING("підключення…"),
    CONNECTED("підключено"),
    ERROR("помилка")
}

/**
 * Contents of control/ in Firebase: led_status (virtual lamp), flashlight, siren, threshold.
 * null means the field is missing and the actuator is left unchanged.
 */
data class ControlCommand(
    val ledStatus: Boolean? = null,
    val flashlight: Boolean? = null,
    val siren: Boolean? = null,
    val threshold: Float? = null
)
