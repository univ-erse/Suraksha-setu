package com.setu.app.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.content.getSystemService

/**
 * Foreground service that listens for the shake gesture even when the app
 * is in the background or the screen is off. Satisfies success criterion #1:
 *   "The 'Shake' gesture must trigger the alert even if the app is in the background."
 */
class ShakeDetectorService : Service() {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var detector: ShakeDetector? = null

    override fun onCreate() {
        super.onCreate()
        AlertNotifications.ensureChannels(this)
        sensorManager = getSystemService<SensorManager>()
            ?: error("SensorManager unavailable on this device")
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        promoteToForeground()
        startListening()
        return START_STICKY
    }

    private fun promoteToForeground() {
        val notif = AlertNotifications.protectionNotification(this).build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                AlertNotifications.NOTIF_PROTECTION,
                notif,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            startForeground(AlertNotifications.NOTIF_PROTECTION, notif)
        }
    }

    private fun startListening() {
        if (detector != null || accelerometer == null) return
        detector = ShakeDetector(onShake = ::handleShake).also {
            sensorManager.registerListener(it, accelerometer, SensorManager.SENSOR_DELAY_GAME)
        }
        Log.i(TAG, "Listening for shake gesture")
    }

    private fun stopListening() {
        detector?.let { sensorManager.unregisterListener(it) }
        detector = null
    }

    private fun handleShake() {
        Log.i(TAG, "Shake detected — raising alarm")
        EmergencyManager.get(this).raise(EmergencyManager.TriggerSource.SHAKE)
    }

    override fun onDestroy() {
        stopListening()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val TAG = "ShakeDetectorService"

        fun start(context: Context) {
            val intent = Intent(context, ShakeDetectorService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, ShakeDetectorService::class.java))
        }
    }
}
