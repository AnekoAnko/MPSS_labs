package com.example.lab7_autorotatemanager.domain.ble

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import timber.log.Timber
import java.time.LocalTime
import java.time.format.DateTimeFormatter

enum class LogType(val tag: String) {
    INFO("INFO"),
    TX("TX →"),
    RX("RX ←"),
    WARN("WARN"),
    ERROR("ERR ")
}

data class BleLogEntry(val time: String, val type: LogType, val message: String) {
    override fun toString() = "$time [${type.tag}] $message"
}

/** Exchange log: every entry goes to Logcat (tag BLE_MOCK) and to the in-app terminal. */
class BleLogger(private val maxEntries: Int = 300) {

    private val _entries = MutableStateFlow<List<BleLogEntry>>(emptyList())
    val entries: StateFlow<List<BleLogEntry>> = _entries.asStateFlow()

    fun log(type: LogType, message: String) {
        val entry = BleLogEntry(LocalTime.now().format(TIME_FORMAT), type, message)
        val line = "[${type.tag}] $message"
        when (type) {
            LogType.ERROR -> Timber.tag(TAG).e(line)
            LogType.WARN -> Timber.tag(TAG).w(line)
            LogType.TX, LogType.RX -> Timber.tag(TAG).i(line)
            LogType.INFO -> Timber.tag(TAG).d(line)
        }
        _entries.update { (it + entry).takeLast(maxEntries) }
    }

    fun clear() = _entries.update { emptyList() }

    companion object {
        const val TAG = "BLE_MOCK"
        private val TIME_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss.SSS")
    }
}

/** Bytes as a hex string, e.g. "50 49 4E 47". */
fun ByteArray.toHex(): String = joinToString(" ") { "%02X".format(it) }
