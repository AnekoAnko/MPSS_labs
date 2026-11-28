package com.example.lab7_autorotatemanager.data.device.ble

import android.Manifest
import android.bluetooth.BluetoothManager
import android.content.Context
import com.example.lab7_autorotatemanager.domain.device.IBluetoothEnvironment

/** Checks the Bluetooth adapter and lists runtime permissions. */
class BluetoothEnvironment(private val context: Context) : IBluetoothEnvironment {

    override fun isAdapterAvailable(): Boolean =
        context.getSystemService(BluetoothManager::class.java)?.adapter != null

    /** Bluetooth runtime permissions (Android 12+). */
    override val requiredPermissions = arrayOf(
        Manifest.permission.BLUETOOTH_SCAN,
        Manifest.permission.BLUETOOTH_CONNECT,
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )
}
