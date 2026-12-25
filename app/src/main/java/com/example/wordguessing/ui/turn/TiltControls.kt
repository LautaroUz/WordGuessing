package com.example.wordguessing.ui.turn

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import kotlin.math.abs

// The accelerometer's z axis points out of the screen. With the phone held vertically on the
// forehead, z is about 0. Screen facing the floor gives about -9.8, facing the ceiling +9.8.
private const val TRIGGER = 6f             // about 37 degrees past vertical
private const val UPRIGHT_ENTER = 4.5f   // within about 27 degrees of vertical counts as upright
private const val UPRIGHT_LEAVE = 5.5f   // it stops counting past about 34 degrees
private const val COOLDOWN_MS = 700L       // minimum time between two detections
private const val SMOOTHING = 0.3f         // lower = smoother but slower to react
private const val UPRIGHT_HOLD_MS = 500L   // how long the phone must stay upright to count

/**
 * Tilt up (screen toward the ceiling) = correct.
 * Tilt down (screen toward the floor) = skip.
 * Only detects tilts while [enabled] is true.
 *
 * While [waitForUpright] is true, it also reports through [onUprightChange] whether the phone
 * is being held upright (true only after it stayed upright for a short moment).
 * If the phone has no accelerometer, it reports upright right away.
 */
@Composable
fun TiltControls(
    enabled: Boolean,
    waitForUpright: Boolean,
    onUprightChange: (Boolean) -> Unit,
    onCorrect: () -> Unit,
    onSkip: () -> Unit
) {
    val context = LocalContext.current
    val currentOnCorrect by rememberUpdatedState(onCorrect)
    val currentOnSkip by rememberUpdatedState(onSkip)
    val currentOnUprightChange by rememberUpdatedState(onUprightChange)

    DisposableEffect(enabled, waitForUpright) {
        if (!enabled && !waitForUpright) {
            return@DisposableEffect onDispose { }
        }

        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (sensor == null) {
            // No accelerometer: don't make the player wait for something that can't happen.
            if (waitForUpright) currentOnUprightChange(true)
            return@DisposableEffect onDispose { }
        }

        val listener = object : SensorEventListener {
            private var z = 0f
            private var initialized = false
            private var armed = false           // only true after the phone has been seen upright
            private var lastTrigger = 0L
            private var uprightSince = 0L       // 0 = not upright right now
            private var lastReported: Boolean? = null
            private var wasUpright = false

            override fun onSensorChanged(event: SensorEvent) {
                val raw = event.values[2]
                if (!initialized) {
                    z = raw
                    initialized = true
                } else {
                    z += SMOOTHING * (raw - z)
                }

                val now = SystemClock.elapsedRealtime()
                val limit = if (wasUpright) UPRIGHT_LEAVE else UPRIGHT_ENTER
                val isUpright = abs(z) < limit
                wasUpright = isUpright

                if (isUpright) {
                    armed = true
                    if (uprightSince == 0L) uprightSince = now
                } else {
                    uprightSince = 0L
                }

                if (waitForUpright) {
                    val stable = isUpright && now - uprightSince >= UPRIGHT_HOLD_MS
                    if (stable != lastReported) {
                        lastReported = stable
                        currentOnUprightChange(stable)
                    }
                }

                if (!enabled || isUpright || !armed) return
                if (now - lastTrigger < COOLDOWN_MS) return

                when {
                    z >= TRIGGER -> {
                        armed = false
                        lastTrigger = now
                        currentOnCorrect()
                    }
                    z <= -TRIGGER -> {
                        armed = false
                        lastTrigger = now
                        currentOnSkip()
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
        onDispose { sensorManager.unregisterListener(listener) }
    }
}