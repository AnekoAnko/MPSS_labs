package com.example.lab7_autorotatemanager.domain.device

/** Actuator abstraction: ViewModels don't know if hardware is real or simulated. */
interface IActuator {
    /** Device has a camera flash. */
    val hasFlash: Boolean
    /** Device has a vibrator. */
    val hasVibrator: Boolean
    /** Called when the torch changes outside the app (e.g. quick settings). */
    var onTorchChanged: ((Boolean) -> Unit)?

    /** Starts the siren: repeating vibration + alarm tone. */
    fun triggerAlarm()
    fun stopAlarm()

    /** Short vibration pulse (scenario action). */
    fun vibratePulse(durationMs: Long = PULSE_MS)

    /** Torch control. Returns true if done in hardware, false if only simulated. */
    fun toggleFlashlight(status: Boolean): Boolean

    /** Turns everything off and releases resources. */
    fun release()

    companion object {
        const val PULSE_MS = 400L
    }
}
