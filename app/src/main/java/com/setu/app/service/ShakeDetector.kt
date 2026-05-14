package com.setu.app.service

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import kotlin.math.sqrt

/**
 * Counts strong "shake" peaks within a sliding time window.
 * Tunable thresholds — defaults tuned for a deliberate shake, not a step or pocket bump.
 *
 *   peakG       : minimum acceleration (in g) to count a peak  — default 2.7 g
 *   peakGapMs   : minimum gap between two peaks                — default 120 ms
 *   peaks       : peaks needed inside the window               — default 3
 *   windowMs    : sliding window length                        — default 1500 ms
 */
class ShakeDetector(
    private val peakG: Float = 2.7f,
    private val peakGapMs: Long = 120,
    private val peaks: Int = 3,
    private val windowMs: Long = 1500,
    private val onShake: () -> Unit,
) : SensorEventListener {

    private val timestamps = ArrayDeque<Long>(8)
    private var lastPeakAt = 0L

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
        val (x, y, z) = Triple(event.values[0], event.values[1], event.values[2])

        val gForce = sqrt(x * x + y * y + z * z) / SensorGravity
        val now = System.currentTimeMillis()

        if (gForce >= peakG && now - lastPeakAt >= peakGapMs) {
            lastPeakAt = now
            timestamps.addLast(now)
            while (timestamps.isNotEmpty() && now - timestamps.first() > windowMs) {
                timestamps.removeFirst()
            }
            if (timestamps.size >= peaks) {
                timestamps.clear()
                onShake()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private companion object {
        const val SensorGravity = 9.80665f
    }
}
