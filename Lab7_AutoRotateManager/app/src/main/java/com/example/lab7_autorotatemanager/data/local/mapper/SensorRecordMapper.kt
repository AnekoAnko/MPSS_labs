package com.example.lab7_autorotatemanager.data.local.mapper

import com.example.lab7_autorotatemanager.data.local.entity.SensorRecord
import com.example.lab7_autorotatemanager.domain.model.HistoryRecord
import com.example.lab7_autorotatemanager.domain.model.SensorReading

/** SensorReading → Room row (synced = false until uploaded). */
fun SensorReading.toRecord() = SensorRecord(
    timestamp = timestamp,
    sensorValue = tilt.round1(),
    actionTriggered = actionTriggered,
    orientation = orientation,
    x = x.round2(),
    y = y.round2(),
    z = z.round2(),
    activity = activity,
    synced = false
)

/** Room row → SensorReading (to upload pending records). */
fun SensorRecord.toReading() = SensorReading(
    x = x,
    y = y,
    z = z,
    tilt = sensorValue,
    orientation = orientation,
    actionTriggered = actionTriggered,
    activity = activity,
    timestamp = timestamp
)

/** Room row → domain history record. */
fun SensorRecord.toHistory() = HistoryRecord(
    id = id,
    timestamp = timestamp,
    tilt = sensorValue,
    orientation = orientation,
    activity = activity,
    actionTriggered = actionTriggered,
    synced = synced
)

internal fun Float.round2(): Float = Math.round(this * 100f) / 100f

internal fun Float.round1(): Float = Math.round(this * 10f) / 10f
