package com.example.lab7_autorotatemanager.domain.device

import com.example.lab7_autorotatemanager.domain.model.SensorSample
import kotlinx.coroutines.flow.Flow

/** Accelerometer as a Flow: the listener is registered on collect and removed on cancel. */
interface ISensorReader {
    /** Whether the device has an accelerometer. */
    val isAvailable: Boolean

    fun readings(samplingPeriodUs: Int = PERIOD_20_HZ_US): Flow<SensorSample>

    companion object {
        /** 20 Hz (50,000 µs), the rate the ML model was trained on. */
        const val PERIOD_20_HZ_US = 50_000
    }
}
