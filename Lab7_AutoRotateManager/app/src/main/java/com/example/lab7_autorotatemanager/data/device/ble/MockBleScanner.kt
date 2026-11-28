package com.example.lab7_autorotatemanager.data.device.ble

import com.example.lab7_autorotatemanager.domain.ble.BleDevice
import com.example.lab7_autorotatemanager.domain.ble.BleLogger
import com.example.lab7_autorotatemanager.domain.ble.BleProfile
import com.example.lab7_autorotatemanager.domain.ble.IBleScanner
import com.example.lab7_autorotatemanager.domain.ble.LogType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onCompletion
import kotlin.random.Random

/** Simulated BluetoothLeScanner: finds the AR-Hub after 2 s, then a non-connectable beacon. */
class MockBleScanner(
    private val logger: BleLogger,
    private val discoveryDelayMs: Long = 2_000
) : IBleScanner {

    override fun scan(durationMs: Long): Flow<BleDevice> = flow {
        logger.log(LogType.INFO, "startScan(): SCAN_MODE_LOW_LATENCY, тривалість ${durationMs / 1000} с")

        delay(discoveryDelayMs)
        val hub = BleDevice(
            name = BleProfile.DEVICE_NAME,
            address = BleProfile.DEVICE_ADDRESS,
            rssi = Random.nextInt(-66, -52),
            connectable = true,
            serviceUuids = listOf(BleProfile.SERVICE_AR_HUB)
        )
        logger.log(
            LogType.INFO,
            "onScanResult: ${hub.name} [${hub.address}] RSSI=${hub.rssi} dBm, service=${BleProfile.SERVICE_AR_HUB}"
        )
        emit(hub)

        delay(700)
        val beacon = BleDevice(
            name = "BLE-Beacon-07",
            address = "D4:36:39:0A:17:5E",
            rssi = Random.nextInt(-90, -78),
            connectable = false
        )
        logger.log(LogType.INFO, "onScanResult: ${beacon.name} [${beacon.address}] RSSI=${beacon.rssi} dBm (non-connectable)")
        emit(beacon)

        delay((durationMs - discoveryDelayMs - 700).coerceAtLeast(0))
    }.onCompletion { cause ->
        // runs on both timeout and cancellation
        val reason = if (cause == null) "таймаут сканування" else "зупинено"
        logger.log(LogType.INFO, "stopScan(): $reason")
    }
}
