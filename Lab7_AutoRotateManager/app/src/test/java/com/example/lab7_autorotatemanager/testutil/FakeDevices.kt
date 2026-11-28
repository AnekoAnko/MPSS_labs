package com.example.lab7_autorotatemanager.testutil

import com.example.lab7_autorotatemanager.domain.device.IActivityClassifier
import com.example.lab7_autorotatemanager.domain.device.IActuator
import com.example.lab7_autorotatemanager.domain.device.IBluetoothEnvironment
import com.example.lab7_autorotatemanager.domain.device.INetworkMonitor
import com.example.lab7_autorotatemanager.domain.device.ISensorReader
import com.example.lab7_autorotatemanager.domain.device.RemoteCommandSource
import com.example.lab7_autorotatemanager.domain.model.ActivityClass
import com.example.lab7_autorotatemanager.domain.model.ControlCommand
import com.example.lab7_autorotatemanager.domain.model.ModelInfo
import com.example.lab7_autorotatemanager.domain.model.Prediction
import com.example.lab7_autorotatemanager.domain.model.RemoteConnection
import com.example.lab7_autorotatemanager.domain.model.RemoteMode
import com.example.lab7_autorotatemanager.domain.model.SensorSample
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

/** Accelerometer driven by the test: emit() pushes a sample to the collector. */
class FakeSensorReader(override val isAvailable: Boolean = true) : ISensorReader {
    val samples = MutableSharedFlow<SensorSample>(extraBufferCapacity = 64)
    var lastPeriodUs = 0

    override fun readings(samplingPeriodUs: Int): Flow<SensorSample> {
        lastPeriodUs = samplingPeriodUs
        return samples
    }

    fun emit(x: Float, y: Float, z: Float, tNs: Long = 0L) = samples.tryEmit(SensorSample(x, y, z, tNs))
}

/** Network state set by the test. */
class FakeNetworkMonitor(online: Boolean = true) : INetworkMonitor {
    override val isOnline = MutableStateFlow(online)
    var started = 0
    var stopped = 0
    override fun start() { started++ }
    override fun stop() { stopped++ }
}

/** Records every actuator call; hardware availability is configurable. */
class FakeActuator(
    override val hasFlash: Boolean = true,
    override val hasVibrator: Boolean = true
) : IActuator {
    override var onTorchChanged: ((Boolean) -> Unit)? = null
    val calls = mutableListOf<String>()
    var released = false

    override fun triggerAlarm() { calls += "alarm:on" }
    override fun stopAlarm() { calls += "alarm:off" }
    override fun vibratePulse(durationMs: Long) { calls += "pulse" }
    override fun toggleFlashlight(status: Boolean): Boolean {
        calls += "torch:$status"
        return hasFlash
    }
    override fun release() { released = true }
}

/** Model stand-in: always predicts [next]. */
class FakeClassifier(var next: FloatArray = floatArrayOf(0.9f, 0.05f, 0.03f, 0.02f)) : IActivityClassifier {
    var closed = false
    var failOnClassify = false
    override val info = ModelInfo("fake.tflite", 1024, listOf(1, 20, 3), "FLOAT32", listOf(1, 4), "FLOAT32", ActivityClass.entries.map { it.english })
    override fun classify(sensorWindow: FloatArray): Prediction {
        if (failOnClassify) throw IllegalStateException("tflite")
        return Prediction(next.copyOf(), 0.1f, 0L)
    }
    override fun close() { closed = true }
}

/** Cloud command channel: the test calls [send] and [connection] to simulate Firebase. */
class FakeRemoteSource : RemoteCommandSource {
    override val mode = RemoteMode.SSE
    var onCommand: ((ControlCommand, String) -> Unit)? = null
    var onConnection: ((RemoteConnection, String?) -> Unit)? = null
    var starts = 0
    var stops = 0

    override fun start(
        onCommand: (command: ControlCommand, raw: String) -> Unit,
        onConnection: (state: RemoteConnection, details: String?) -> Unit
    ) {
        starts++
        this.onCommand = onCommand
        this.onConnection = onConnection
    }

    override fun stop() { stops++ }

    fun send(command: ControlCommand, raw: String = command.toString()) = onCommand?.invoke(command, raw)
    fun connection(state: RemoteConnection, details: String? = null) = onConnection?.invoke(state, details)
}

class FakeBluetoothEnvironment(private val adapter: Boolean = true) : IBluetoothEnvironment {
    override val requiredPermissions = arrayOf("BLUETOOTH_SCAN", "BLUETOOTH_CONNECT")
    override fun isAdapterAvailable() = adapter
}
