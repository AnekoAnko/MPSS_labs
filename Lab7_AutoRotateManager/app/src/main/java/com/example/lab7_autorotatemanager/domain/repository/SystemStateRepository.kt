package com.example.lab7_autorotatemanager.domain.repository

import com.example.lab7_autorotatemanager.domain.model.ActivityClass
import com.example.lab7_autorotatemanager.domain.model.ActuatorRequest
import com.example.lab7_autorotatemanager.domain.model.ActuatorSnapshot
import com.example.lab7_autorotatemanager.domain.model.AiSnapshot
import com.example.lab7_autorotatemanager.domain.model.BleLink
import com.example.lab7_autorotatemanager.domain.model.CloudLink
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Shared in-memory state between features. ViewModels never call each other:
 * one writes a value here, others observe it as a Flow.
 */
interface SystemStateRepository {
    /** Device orientation (PORTRAIT, LANDSCAPE_LEFT, …). */
    val orientation: StateFlow<String>
    /** Current DecisionEngine threshold, degrees. */
    val threshold: StateFlow<Float>
    /** Critical state: tilt alarm or anomaly. */
    val alarmActive: StateFlow<Boolean>
    /** Confirmed activity from the ML model. */
    val aiActivity: StateFlow<ActivityClass>
    val ai: StateFlow<AiSnapshot>
    val actuators: StateFlow<ActuatorSnapshot>
    val cloud: StateFlow<CloudLink>
    val ble: StateFlow<BleLink>
    /** Actuator request bus (no replay, so old requests aren't repeated after rotation). */
    val requests: SharedFlow<ActuatorRequest>

    fun setOrientation(value: String)
    fun setThreshold(value: Float)
    fun setAlarmActive(value: Boolean)
    fun setAiActivity(value: ActivityClass)
    fun setAi(value: AiSnapshot)
    fun updateActuators(change: (ActuatorSnapshot) -> ActuatorSnapshot)
    fun setCloud(value: CloudLink)
    fun setBle(value: BleLink)

    /** Returns false if the bus buffer is full and the request was dropped. */
    fun request(request: ActuatorRequest): Boolean

    companion object {
        const val DEFAULT_THRESHOLD = 60f
    }
}
