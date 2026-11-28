package com.example.lab7_autorotatemanager.domain.model

/** One accelerometer sample, m/s²; timestampNs = SensorEvent.timestamp. */
data class SensorSample(val x: Float, val y: Float, val z: Float, val timestampNs: Long)
