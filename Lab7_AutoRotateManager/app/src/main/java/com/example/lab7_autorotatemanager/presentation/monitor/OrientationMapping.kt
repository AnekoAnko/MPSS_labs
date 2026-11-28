package com.example.lab7_autorotatemanager.presentation.monitor

import android.content.pm.ActivityInfo
import com.example.lab7_autorotatemanager.domain.model.DeviceOrientation

/** Value for Activity.requestedOrientation; null orientation or FLAT = let the system decide. */
fun DeviceOrientation?.toRequestedOrientation(): Int = when (this) {
    DeviceOrientation.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    DeviceOrientation.LANDSCAPE_LEFT -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
    DeviceOrientation.LANDSCAPE_RIGHT -> ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE
    DeviceOrientation.UPSIDE_DOWN -> ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT
    DeviceOrientation.FLAT, null -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
}
