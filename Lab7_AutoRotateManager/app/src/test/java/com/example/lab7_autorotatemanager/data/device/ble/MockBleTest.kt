@file:OptIn(ExperimentalCoroutinesApi::class)

package com.example.lab7_autorotatemanager.data.device.ble

import com.example.lab7_autorotatemanager.domain.ble.BleConnectionState
import com.example.lab7_autorotatemanager.domain.ble.BleDevice
import com.example.lab7_autorotatemanager.domain.ble.BleLogger
import com.example.lab7_autorotatemanager.domain.ble.BleNotification
import com.example.lab7_autorotatemanager.domain.ble.BleProfile
import com.example.lab7_autorotatemanager.domain.ble.LogType
import com.example.lab7_autorotatemanager.domain.ble.toHex
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Virtual AR-Hub-46: scan, connect, write with response, notifications, heartbeat. */
class MockBleTest {

    private val logger = BleLogger()
    private val hub = BleDevice(BleProfile.DEVICE_NAME, BleProfile.DEVICE_ADDRESS, -55, true, listOf(BleProfile.SERVICE_AR_HUB))

    @Test
    fun scanner_findsHubAndBeacon() = runTest {
        val found = MockBleScanner(logger).scan(6_000).toList()
        assertTrue(found.any { it.name == BleProfile.DEVICE_NAME && it.connectable })
        assertTrue(found.any { !it.connectable })
    }

    @Test
    fun connectSendReadAndDisconnect() = runTest {
        val connector = MockBleConnector(logger, backgroundScope)
        val notes = mutableListOf<BleNotification>()
        backgroundScope.launch { connector.notifications.collect { notes += it } }

        assertTrue(connector.connect(hub))
        assertEquals(BleConnectionState.CONNECTED, connector.connectionState.value)
        assertFalse(connector.connect(hub))                       // already connected

        assertTrue(connector.sendData("RELAY:ON"))
        assertTrue(connector.sendData("ORIENT:FLAT", BleProfile.CHAR_ORIENTATION))
        assertTrue(connector.sendData("X".repeat(BleProfile.MAX_PAYLOAD * 2 + 1)))   // split into packets
        advanceTimeBy(1_000)
        assertTrue(notes.any { it.value == "OK:RELAY=ON" })

        assertTrue(connector.readCharacteristic(BleProfile.CHAR_DEVICE_STATUS)!!.contains("relay=ON"))
        advanceTimeBy(MockBleConnector.HEARTBEAT_INTERVAL_MS + 100)   // heartbeat status
        assertTrue(notes.any { it.value.startsWith("relay=ON;alarm=OFF") })

        listOf("PING", "RELAY:OFF", "ALARM:ON", "ALARM:OFF", "GET_STATUS", "???").forEach { connector.sendData(it) }
        advanceTimeBy(1_000)
        assertTrue(notes.any { it.value == "PONG" })

        connector.setInterference(true)
        connector.setInterference(false)
        connector.disconnect()
        connector.disconnect()                                     // idempotent
        assertEquals(BleConnectionState.DISCONNECTED, connector.connectionState.value)
        assertFalse(connector.sendData("PING"))
        assertNull(connector.readCharacteristic(BleProfile.CHAR_DEVICE_STATUS))
    }

    @Test
    fun nonConnectableDeviceIsRejected() = runTest {
        val connector = MockBleConnector(logger, backgroundScope)
        assertFalse(connector.connect(hub.copy(connectable = false)))
        assertTrue(logger.entries.value.any { it.type == LogType.ERROR })
    }

    @Test
    fun loggerKeepsLastEntriesAndClears() {
        val small = BleLogger(maxEntries = 2)
        LogType.entries.forEach { small.log(it, "msg $it") }
        assertEquals(2, small.entries.value.size)
        assertTrue(small.entries.value.last().toString().contains("[ERR ] msg ERROR"))
        small.clear()
        assertTrue(small.entries.value.isEmpty())
        assertEquals("50 49", "PI".toByteArray().toHex())
        assertEquals("STATUS", BleProfile.nameOf(BleProfile.CHAR_DEVICE_STATUS))
    }
}
