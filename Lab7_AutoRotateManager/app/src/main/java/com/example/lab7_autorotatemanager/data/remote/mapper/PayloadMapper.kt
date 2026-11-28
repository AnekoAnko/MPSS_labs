package com.example.lab7_autorotatemanager.data.remote.mapper

import com.example.lab7_autorotatemanager.data.local.mapper.round1
import com.example.lab7_autorotatemanager.data.local.mapper.round2
import com.example.lab7_autorotatemanager.data.remote.dto.ActuatorReportDto
import com.example.lab7_autorotatemanager.data.remote.dto.SensorPayload
import com.example.lab7_autorotatemanager.domain.model.ActuatorReport
import com.example.lab7_autorotatemanager.domain.model.SensorReading

/** SensorReading → cloud JSON. */
fun SensorReading.toPayload(deviceId: String) = SensorPayload(
    deviceId = deviceId,
    type = SensorPayload.TYPE_ACCELEROMETER,
    x = x.round2(),
    y = y.round2(),
    z = z.round2(),
    value = magnitude.round2(),
    tilt = tilt.round1(),
    orientation = orientation,
    actionTriggered = actionTriggered,
    activity = activity,
    timestamp = timestamp
)

/** Domain report → status/{deviceId} JSON. */
fun ActuatorReport.toDto() = ActuatorReportDto(
    flashlight = flashlight,
    flashlightHardware = flashlightHardware,
    siren = siren,
    lamp = lamp,
    alarm = alarm,
    tilt = tilt,
    threshold = threshold,
    lastSource = lastSource,
    activity = activity,
    critical = critical,
    timestamp = timestamp
)
