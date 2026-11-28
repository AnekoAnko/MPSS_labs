package com.example.lab7_autorotatemanager.data.device.actuator

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.CombinedVibration
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.lab7_autorotatemanager.domain.device.IActuator
import timber.log.Timber

/**
 * Drives phone hardware as actuators: siren (vibration + ToneGenerator on the ALARM stream)
 * and floodlight (CameraManager.setTorchMode, no CAMERA permission needed).
 * Hardware availability is checked before every call.
 */
class SmartActuator(context: Context) : IActuator {

    private val appContext = context.applicationContext
    private val cameraManager = appContext.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    private val vibratorManager: VibratorManager? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            appContext.getSystemService(VibratorManager::class.java)
        } else null
    private val vibrator: Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    private var toneGenerator: ToneGenerator? = null

    /** Id of the camera with a flash (usually the back camera "0"). */
    private val torchCameraId: String? = findTorchCamera()

    override val hasFlash: Boolean =
        appContext.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH) &&
            torchCameraId != null

    override val hasVibrator: Boolean = vibrator?.hasVibrator() == true

    override var onTorchChanged: ((Boolean) -> Unit)? = null

    /** System feedback: actual torch state. */
    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            if (cameraId == torchCameraId) onTorchChanged?.invoke(enabled)
        }
    }

    init {
        if (hasFlash) cameraManager?.registerTorchCallback(torchCallback, Handler(Looper.getMainLooper()))
        Timber.tag(TAG).i("Можливості: FEATURE_CAMERA_FLASH=$hasFlash (камера $torchCameraId), вібромотор=$hasVibrator")
    }

    override fun triggerAlarm() {
        // Vibration: repeat the siren pattern until stopAlarm()
        if (hasVibrator) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val effect = VibrationEffect.createWaveform(ALARM_PATTERN, 0)
                    vibratorManager?.vibrate(CombinedVibration.createParallel(effect))
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createWaveform(ALARM_PATTERN, 0))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(ALARM_PATTERN, 0)
                }
                Timber.tag(TAG).i("Вібрація: увімкнено (патерн ${ALARM_PATTERN.joinToString("/")} мс)")
            } catch (e: SecurityException) {
                Timber.tag(TAG).e(e, "Немає дозволу VIBRATE")
            }
        } else {
            Timber.tag(TAG).w("Вібромотор відсутній — вібрацію пропущено")
        }

        // Tone: ToneGenerator needs no audio resources
        try {
            if (toneGenerator == null) toneGenerator = ToneGenerator(AudioManager.STREAM_ALARM, TONE_VOLUME)
            toneGenerator?.startTone(ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK, SIREN_SOUND_MS)
        } catch (e: RuntimeException) {
            Timber.tag(TAG).w(e, "ToneGenerator недоступний")
        }
    }

    override fun stopAlarm() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) vibratorManager?.cancel() else vibrator?.cancel()
        toneGenerator?.stopTone()
        Timber.tag(TAG).i("Сирену вимкнено")
    }

    override fun vibratePulse(durationMs: Long) {
        if (!hasVibrator) {
            Timber.tag(TAG).w("Вібромотор відсутній — імпульс $durationMs мс пропущено")
            return
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
            Timber.tag(TAG).i("Вібро-імпульс $durationMs мс")
        } catch (e: SecurityException) {
            Timber.tag(TAG).e(e, "Немає дозволу VIBRATE")
        }
    }

    override fun toggleFlashlight(status: Boolean): Boolean {
        val id = torchCameraId
        // No flash (e.g. emulator): simulate in the UI
        if (!hasFlash || id == null) {
            Timber.tag(TAG).w("FEATURE_CAMERA_FLASH відсутній — ліхтарик імітується в UI (status=$status)")
            return false
        }
        return try {
            cameraManager?.setTorchMode(id, status)
            Timber.tag(TAG).i("setTorchMode(camera=$id, $status)")
            true
        } catch (e: CameraAccessException) {
            Timber.tag(TAG).e(e, "Камера зайнята або недоступна")
            false
        } catch (e: IllegalArgumentException) {
            Timber.tag(TAG).e(e, "Камера $id не підтримує ліхтарик")
            false
        }
    }

    override fun release() {
        stopAlarm()
        if (hasFlash) {
            toggleFlashlight(false)
            cameraManager?.unregisterTorchCallback(torchCallback)
        }
        toneGenerator?.release()
        toneGenerator = null
    }

    /** Finds a camera with FLASH_INFO_AVAILABLE. */
    private fun findTorchCamera(): String? = try {
        val cm = cameraManager
        cm?.cameraIdList?.firstOrNull { id ->
            cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        }
    } catch (e: Exception) {
        Timber.tag(TAG).w(e, "Не вдалося прочитати список камер")
        null
    }

    companion object {
        const val TAG = "Actuator"
        /** Vibrate 600 ms, pause 300 ms, repeat. */
        val ALARM_PATTERN = longArrayOf(0, 600, 300, 600, 300)
        const val SIREN_SOUND_MS = 3000
        const val TONE_VOLUME = 80
    }
}
