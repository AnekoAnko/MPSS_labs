package com.example.lab7_autorotatemanager.data.repository

import com.example.lab7_autorotatemanager.domain.model.ActivityClass
import com.example.lab7_autorotatemanager.domain.model.ActuatorRequest
import com.example.lab7_autorotatemanager.domain.model.ActuatorSnapshot
import com.example.lab7_autorotatemanager.domain.model.AiSnapshot
import com.example.lab7_autorotatemanager.domain.model.BleLink
import com.example.lab7_autorotatemanager.domain.model.CloudLink
import com.example.lab7_autorotatemanager.domain.repository.SystemStateRepository
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

/** In-memory implementation of [SystemStateRepository]; a single instance per process. */
class SystemStateRepositoryImpl : SystemStateRepository {

    private val _orientation = MutableStateFlow("PORTRAIT")
    override val orientation: StateFlow<String> = _orientation.asStateFlow()

    private val _threshold = MutableStateFlow(SystemStateRepository.DEFAULT_THRESHOLD)
    override val threshold: StateFlow<Float> = _threshold.asStateFlow()

    private val _alarmActive = MutableStateFlow(false)
    override val alarmActive: StateFlow<Boolean> = _alarmActive.asStateFlow()

    private val _aiActivity = MutableStateFlow(ActivityClass.STILL)
    override val aiActivity: StateFlow<ActivityClass> = _aiActivity.asStateFlow()

    private val _ai = MutableStateFlow(AiSnapshot())
    override val ai: StateFlow<AiSnapshot> = _ai.asStateFlow()

    private val _actuators = MutableStateFlow(ActuatorSnapshot())
    override val actuators: StateFlow<ActuatorSnapshot> = _actuators.asStateFlow()

    private val _cloud = MutableStateFlow(CloudLink())
    override val cloud: StateFlow<CloudLink> = _cloud.asStateFlow()

    private val _ble = MutableStateFlow(BleLink())
    override val ble: StateFlow<BleLink> = _ble.asStateFlow()

    private val _requests = MutableSharedFlow<ActuatorRequest>(
        extraBufferCapacity = 32, onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    override val requests: SharedFlow<ActuatorRequest> = _requests.asSharedFlow()

    override fun setOrientation(value: String) { _orientation.value = value }
    override fun setThreshold(value: Float) { _threshold.value = value }
    override fun setAlarmActive(value: Boolean) { _alarmActive.value = value }
    override fun setAiActivity(value: ActivityClass) { _aiActivity.value = value }
    override fun setAi(value: AiSnapshot) { _ai.value = value }
    override fun updateActuators(change: (ActuatorSnapshot) -> ActuatorSnapshot) { _actuators.value = change(_actuators.value) }
    override fun setCloud(value: CloudLink) { _cloud.value = value }
    override fun setBle(value: BleLink) { _ble.value = value }

    /** Returns false if the bus buffer is full and the request was dropped. */
    override fun request(request: ActuatorRequest): Boolean = _requests.tryEmit(request)
}
