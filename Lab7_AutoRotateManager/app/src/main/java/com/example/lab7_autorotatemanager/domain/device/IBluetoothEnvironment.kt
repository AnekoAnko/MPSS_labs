package com.example.lab7_autorotatemanager.domain.device

/** Bluetooth adapter check and the runtime permissions the screen must request. */
interface IBluetoothEnvironment {
    val requiredPermissions: Array<String>
    fun isAdapterAvailable(): Boolean
}
