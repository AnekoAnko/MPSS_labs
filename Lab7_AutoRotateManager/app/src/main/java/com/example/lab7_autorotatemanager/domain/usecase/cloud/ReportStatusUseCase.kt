package com.example.lab7_autorotatemanager.domain.usecase.cloud

import com.example.lab7_autorotatemanager.domain.model.ActuatorReport
import com.example.lab7_autorotatemanager.domain.repository.SensorRepository

/** Writes the actual actuator state to status/{deviceId}. Does nothing if the cloud isn't configured. */
class ReportStatusUseCase(private val repository: SensorRepository) {
    val isConfigured: Boolean get() = repository.isCloudConfigured

    suspend operator fun invoke(deviceId: String, report: ActuatorReport): Result<Unit> =
        repository.reportStatus(deviceId, report)
}
