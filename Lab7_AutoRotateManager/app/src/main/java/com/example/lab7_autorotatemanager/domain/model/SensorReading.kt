package com.example.lab7_autorotatemanager.domain.model

import kotlin.math.sqrt

/**
 * One sample as used by ViewModels and use cases.
 * SensorPayload (cloud JSON) and SensorRecord (Room row) are data-layer models;
 * mappers live in the data layer, so changing one format doesn't break the others.
 */
data class SensorReading(
    /** Filtered accelerometer values, m/s². */
    val x: Float,
    val y: Float,
    val z: Float,
    /** Tilt from vertical, degrees. */
    val tilt: Float,
    /** Device orientation (PORTRAIT, FLAT, …). */
    val orientation: String,
    /** Whether the alarm fired at this moment. */
    val actionTriggered: Boolean = false,
    /** Confirmed ML state (STILL, WALKING, RUNNING, ANOMALY). */
    val activity: String = "STILL",
    /** Sample time, epoch ms. */
    val timestamp: Long = System.currentTimeMillis()
) {
    /** Magnitude |a|, m/s². */
    val magnitude: Float get() = sqrt(x * x + y * y + z * z)
}

/** Stored record as seen by the UI (history, chart, dashboard). */
data class HistoryRecord(
    val id: Long,
    /** Sample time, epoch ms. */
    val timestamp: Long,
    /** Tilt from vertical, degrees. */
    val tilt: Float,
    val orientation: String,
    val activity: String,
    /** Whether the alarm fired at this moment. */
    val actionTriggered: Boolean,
    /** Whether the record is already in the cloud. */
    val synced: Boolean
)
