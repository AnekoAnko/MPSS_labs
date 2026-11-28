package com.example.lab7_autorotatemanager.data.remote.command

import com.example.lab7_autorotatemanager.domain.model.ControlCommand

/** Converts raw Firebase values (Boolean, Number, String, Map) into a command. */
object CommandParser {

    fun fromValue(value: Any?): ControlCommand {
        val map = value as? Map<*, *> ?: return ControlCommand()
        return ControlCommand(
            ledStatus = toBool(map["led_status"]),
            flashlight = toBool(map["flashlight"]),
            siren = toBool(map["siren"]),
            threshold = toFloat(map["threshold"])
        )
    }

    fun toBool(value: Any?): Boolean? = when (value) {
        is Boolean -> value
        is Number -> value.toDouble() != 0.0
        is String -> when (value.trim().lowercase()) {
            "true", "on", "1", "yes", "увімк", "вкл" -> true
            "false", "off", "0", "no", "вимк", "викл" -> false
            else -> null
        }
        else -> null
    }

    fun toFloat(value: Any?): Float? = when (value) {
        is Number -> value.toFloat()
        is String -> value.trim().replace(',', '.').toFloatOrNull()
        else -> null
    }
}

/**
 * Local copy of control/ for REST streaming.
 * Applies put (replace at path) and patch (update child keys) events.
 */
class SnapshotTree {

    var root: Any? = null
        private set

    fun put(path: String, data: Any?) {
        val keys = path.split('/').filter { it.isNotEmpty() }
        if (keys.isEmpty()) {
            root = data
            return
        }
        // Copy every map on the path: the parsed JSON may be read-only
        var node = mutableCopy(root).also { root = it }
        for (key in keys.dropLast(1)) {
            val child = mutableCopy(node[key])
            node[key] = child
            node = child
        }
        if (data == null) node.remove(keys.last()) else node[keys.last()] = data
    }

    fun patch(path: String, data: Map<*, *>) {
        val base = path.trimEnd('/')
        data.forEach { (key, value) -> put("$base/$key", value) }
    }

    private fun mutableCopy(value: Any?): MutableMap<String, Any?> =
        (value as? Map<*, *>)?.entries?.associateTo(LinkedHashMap()) { (k, v) -> k.toString() to v } ?: LinkedHashMap()
}

/** Parses a Server-Sent Events stream line by line (event:, data:, blank line ends an event). */
class SseEventParser(private val onEvent: (event: String, data: String) -> Unit) {
    private var event: String? = null
    private val data = StringBuilder()

    fun feed(line: String) {
        when {
            line.isEmpty() -> dispatch()
            line.startsWith("event:") -> event = line.substringAfter(':').trim()
            line.startsWith("data:") -> {
                if (data.isNotEmpty()) data.append('\n')
                data.append(line.substringAfter(':').trim())
            }
            // comment lines (":") and unknown fields are ignored
        }
    }

    private fun dispatch() {
        val name = event
        if (name != null) onEvent(name, data.toString())
        event = null
        data.setLength(0)
    }
}
