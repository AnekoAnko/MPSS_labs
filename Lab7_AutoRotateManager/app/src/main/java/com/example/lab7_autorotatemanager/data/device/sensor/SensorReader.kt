package com.example.lab7_autorotatemanager.data.device.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.example.lab7_autorotatemanager.domain.device.ISensorReader
import com.example.lab7_autorotatemanager.domain.model.SensorSample
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Wraps SensorEventListener as a Flow. The listener is registered on collect
 * and removed on cancel, so the sensor never runs in the background.
 */
class SensorReader(context: Context) : ISensorReader {

    private val manager = context.getSystemService(SensorManager::class.java)
    private val sensor: Sensor? = manager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    override val isAvailable: Boolean get() = sensor != null

    override fun readings(samplingPeriodUs: Int): Flow<SensorSample> = callbackFlow {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(e: SensorEvent) {
                trySend(SensorSample(e.values[0], e.values[1], e.values[2], e.timestamp))
            }

            override fun onAccuracyChanged(s: Sensor?, accuracy: Int) = Unit
        }
        if (sensor != null) manager?.registerListener(listener, sensor, samplingPeriodUs)
        awaitClose { manager?.unregisterListener(listener) }   // called on cancel()
    }
}
