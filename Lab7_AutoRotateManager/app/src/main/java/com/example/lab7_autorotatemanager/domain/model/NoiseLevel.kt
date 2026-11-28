package com.example.lab7_autorotatemanager.domain.model

/** Noise reduction level for smart scenarios; [window] = median filter size in samples. */
enum class NoiseLevel(val label: String, val window: Int) {
    OFF("вимкнено", 1),
    LOW("слабке (3)", 3),
    MEDIUM("середнє (5)", 5),
    HIGH("сильне (9)", 9)
}
