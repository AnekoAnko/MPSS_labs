package com.example.lab7_autorotatemanager.domain.model

/** Device orientations detected from the accelerometer (screen rotation mapping lives in the UI layer). */
enum class DeviceOrientation(val label: String) {
    PORTRAIT("Портрет"),
    LANDSCAPE_LEFT("Альбом (ліворуч)"),
    LANDSCAPE_RIGHT("Альбом (праворуч)"),
    UPSIDE_DOWN("Перевернутий портрет"),
    FLAT("Лежить горизонтально")
}
