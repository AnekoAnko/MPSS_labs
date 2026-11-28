package com.example.lab7_autorotatemanager.data.remote.dto

/** JSON shape of one sample in sensor_data/{deviceId}. Built only via SensorReading.toPayload() (data/remote/mapper). */
data class SensorPayload(
    /** Device id. */
    val deviceId: String,
    /** Sensor type: ACCELEROMETER. */
    val type: String,
    /** Acceleration per axis, m/s². */
    val x: Float,
    val y: Float,
    val z: Float,
    /** Magnitude |a|, m/s². */
    val value: Float,
    /** Tilt from vertical, degrees. */
    val tilt: Float,
    /** Device orientation (PORTRAIT, FLAT, …). */
    val orientation: String,
    /** Whether the alarm fired at this moment. */
    val actionTriggered: Boolean,
    /** Confirmed ML state (STILL, WALKING, RUNNING, ANOMALY). */
    val activity: String,
    /** Sample time, epoch ms. */
    val timestamp: Long
) {
    companion object {
        const val TYPE_ACCELEROMETER = "ACCELEROMETER"
    }
}

/** Firebase reply to POST: key of the created record. */
data class PushResponse(val name: String?)

/** JSON written to status/{deviceId}, so the console shows that a command was executed. */
data class ActuatorReportDto(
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
    val timestamp: Long
)
