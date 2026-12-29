package com.nova.ioslauncher.services

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.wifi.WifiManager
import android.os.Build
import android.provider.Settings
import android.bluetooth.BluetoothManager
import android.widget.Toast

/**
 * Real Android system controller for Control Center shortcuts and toggles.
 * Uses supported public APIs and gracefully opens Android Settings panels
 * where direct programmatic toggling is restricted on newer Android releases.
 */
class SystemControlHelper(private val context: Context) {

    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager

    private var torchCameraId: String? = findTorchCameraId()

    private fun findTorchCameraId(): String? {
        return runCatching {
            cameraManager?.cameraIdList?.firstOrNull { id ->
                val chars = cameraManager.getCameraCharacteristics(id)
                chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true &&
                    chars.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
            }
        }.getOrNull()
    }

    fun hasFlashlight(): Boolean = torchCameraId != null

    fun setFlashlight(enabled: Boolean): Boolean {
        val id = torchCameraId ?: findTorchCameraId().also { torchCameraId = it } ?: return false
        return runCatching {
            cameraManager?.setTorchMode(id, enabled)
            true
        }.getOrDefault(false)
    }

    fun isWifiEnabled(): Boolean {
        return runCatching { wifiManager?.isWifiEnabled == true }.getOrDefault(false)
    }

    fun openWifiSettings() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
        } else {
            Intent(Settings.ACTION_WIFI_SETTINGS)
        }
        startSafely(intent, Settings.ACTION_WIFI_SETTINGS)
    }

    fun isBluetoothEnabled(): Boolean {
        return runCatching { bluetoothManager?.adapter?.isEnabled == true }.getOrDefault(false)
    }

    fun openBluetoothSettings() {
        startSafely(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
    }

    fun openVolumePanel() {
        val handled = runCatching {
            audioManager?.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                AudioManager.ADJUST_SAME,
                AudioManager.FLAG_SHOW_UI
            )
            true
        }.getOrDefault(false)
        if (!handled) {
            startSafely(Intent(Settings.ACTION_SOUND_SETTINGS))
        }
    }

    fun getMusicVolumeFraction(): Float {
        return runCatching {
            val max = audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: return 0.5f
            val cur = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
            if (max > 0) cur.toFloat() / max.toFloat() else 0.5f
        }.getOrDefault(0.5f)
    }

    fun setMusicVolumeFraction(fraction: Float) {
        runCatching {
            val max = audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: return
            val target = (fraction.coerceIn(0f, 1f) * max).toInt()
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        }
    }

    fun canWriteSystemSettings(): Boolean = Settings.System.canWrite(context)

    fun openWriteSettingsPermission() {
        val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
            data = android.net.Uri.parse("package:${context.packageName}")
        }
        startSafely(intent)
    }

    fun getBrightnessFraction(): Float {
        return runCatching {
            val raw = Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 140)
            (raw / 255f).coerceIn(0.05f, 1f)
        }.getOrDefault(0.55f)
    }

    fun setBrightnessFraction(fraction: Float): Boolean {
        if (!canWriteSystemSettings()) return false
        return runCatching {
            val value = (fraction.coerceIn(0.05f, 1f) * 255).toInt().coerceIn(10, 255)
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
            )
            Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, value)
            true
        }.getOrDefault(false)
    }

    fun isAutoRotateEnabled(): Boolean {
        return runCatching {
            Settings.System.getInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 0) == 1
        }.getOrDefault(false)
    }

    fun toggleAutoRotate(): Boolean {
        if (!canWriteSystemSettings()) {
            startSafely(Intent(Settings.ACTION_DISPLAY_SETTINGS))
            return false
        }
        return runCatching {
            val next = if (isAutoRotateEnabled()) 0 else 1
            Settings.System.putInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, next)
            true
        }.getOrDefault(false)
    }

    fun openDisplaySettings() = startSafely(Intent(Settings.ACTION_DISPLAY_SETTINGS))

    fun openBatterySettings() = startSafely(Intent(Intent.ACTION_POWER_USAGE_SUMMARY))

    fun openAirplaneSettings() = startSafely(Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS))

    fun openDoNotDisturbSettings() = startSafely(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))

    fun openNotificationAccessSettings() = startSafely(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))

    fun openAccessibilitySettings() = startSafely(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))

    fun expandNotificationShade() {
        runCatching {
            val statusBarService = context.getSystemService("statusbar")
            val statusBarManager = Class.forName("android.app.StatusBarManager")
            val method = statusBarManager.getMethod("expandNotificationsPanel")
            method.invoke(statusBarService)
        }.onFailure {
            Toast.makeText(context, "Swipe down from top edge to view notifications", Toast.LENGTH_SHORT).show()
        }
    }

    fun sendMediaKey(keyCode: Int) {
        runCatching {
            audioManager?.let { am ->
                val down = android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, keyCode)
                val up = android.view.KeyEvent(android.view.KeyEvent.ACTION_UP, keyCode)
                am.dispatchMediaKeyEvent(down)
                am.dispatchMediaKeyEvent(up)
            }
        }
    }

    fun isMusicActive(): Boolean = runCatching { audioManager?.isMusicActive == true }.getOrDefault(false)

    private fun startSafely(intent: Intent, fallbackAction: String? = null) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            if (fallbackAction != null) {
                runCatching {
                    context.startActivity(Intent(fallbackAction).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
        }
    }
}
