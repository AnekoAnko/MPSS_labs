package com.example.lab7_autorotatemanager.data

import com.example.lab7_autorotatemanager.data.local.mapper.toHistory
import com.example.lab7_autorotatemanager.data.local.mapper.toReading
import com.example.lab7_autorotatemanager.data.local.mapper.toRecord
import com.example.lab7_autorotatemanager.data.local.mapper.toRule
import com.example.lab7_autorotatemanager.data.remote.command.CommandParser
import com.example.lab7_autorotatemanager.data.remote.command.SnapshotTree
import com.example.lab7_autorotatemanager.data.remote.command.SseEventParser
import com.example.lab7_autorotatemanager.data.remote.dto.SensorPayload
import com.example.lab7_autorotatemanager.data.remote.mapper.toDto
import com.example.lab7_autorotatemanager.data.remote.mapper.toPayload
import com.example.lab7_autorotatemanager.domain.model.ActuatorReport
import com.example.lab7_autorotatemanager.domain.model.ActuatorType
import com.example.lab7_autorotatemanager.domain.model.Comparison
import com.example.lab7_autorotatemanager.domain.model.ControlCommand
import com.example.lab7_autorotatemanager.domain.model.Metric
import com.example.lab7_autorotatemanager.domain.model.ScenarioRule
import com.example.lab7_autorotatemanager.domain.model.SensorReading
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Conversions between domain, Room and JSON models; Firebase command parsing. */
class MappersAndParsersTest {

    private val reading = SensorReading(1.234f, 9.876f, -0.555f, 45.67f, "FLAT", actionTriggered = true, activity = "RUNNING", timestamp = 42)

    @Test
    fun readingToRecordAndBack() {
        val record = reading.toRecord()
        assertEquals(45.7f, record.sensorValue, 0f)
        assertEquals(1.23f, record.x, 0f)
        val back = record.toReading()
        assertEquals(42L, back.timestamp)
        assertEquals("RUNNING", back.activity)
        val history = record.copy(id = 7, synced = true).toHistory()
        assertEquals(7L, history.id)
        assertTrue(history.synced && history.actionTriggered)
    }

    @Test
    fun readingToPayloadAndReportToDto() {
        val p = reading.toPayload("AR-1")
        assertEquals(SensorPayload.TYPE_ACCELEROMETER, p.type)
        assertEquals(9.98f, p.value, 0.01f)
        assertEquals("AR-1", p.deviceId)
        val dto = ActuatorReport(true, false, true, false, true, 10f, 60f, "REMOTE", "ANOMALY", true, 99).toDto()
        assertEquals("ANOMALY", dto.activity)
        assertEquals(99L, dto.timestamp)
        assertTrue(dto.critical)
    }

    @Test
    fun ruleToRecordAndBack() {
        val rule = ScenarioRule(5, Metric.DYNAMIC, Comparison.LESS, 2.5f, ActuatorType.HUB_RELAY, enabled = false, holdMs = 700)
        assertEquals(rule, rule.toRecord().toRule())
        assertNull(rule.toRecord().copy(action = "UNKNOWN").toRule())
    }

    @Test
    fun commandParser_acceptsManyFormats() {
        val cmd = CommandParser.fromValue(mapOf("led_status" to "on", "flashlight" to 0, "siren" to true, "threshold" to "45,5"))
        assertEquals(ControlCommand(ledStatus = true, flashlight = false, siren = true, threshold = 45.5f), cmd)
        assertEquals(ControlCommand(), CommandParser.fromValue("not a map"))
        assertNull(CommandParser.toBool("maybe"))
        assertNull(CommandParser.toBool(listOf(1)))
        assertEquals(false, CommandParser.toBool("вимк"))
        assertEquals(3f, CommandParser.toFloat(3.0))
        assertNull(CommandParser.toFloat("abc"))
        assertNull(CommandParser.toFloat(null))
    }

    @Test
    fun snapshotTree_putAndPatch() {
        val tree = SnapshotTree()
        tree.put("/", mapOf("siren" to false))
        tree.put("/flashlight", true)
        tree.patch("/", mapOf("siren" to true))
        tree.put("/nested/a", 1)
        tree.put("/flashlight", null)                 // null removes the key
        val root = tree.root as Map<*, *>
        assertEquals(true, root["siren"])
        assertEquals(null, root["flashlight"])
        assertEquals(1, (root["nested"] as Map<*, *>)["a"])
    }

    @Test
    fun sseParser_buildsEvents() {
        val events = mutableListOf<Pair<String, String>>()
        val parser = SseEventParser { e, d -> events += e to d }
        listOf("event: put", "data: {\"path\":\"/\",", "data: \"data\":1}", "", ": comment", "event: keep-alive", "data: null", "", "")
            .forEach(parser::feed)
        assertEquals("put", events[0].first)
        assertEquals("{\"path\":\"/\",\n\"data\":1}", events[0].second)
        assertEquals("keep-alive", events[1].first)
        assertEquals(2, events.size)
    }
}
