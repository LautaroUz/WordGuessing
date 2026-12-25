package com.example.wordguessing.ui.turn

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/** Plays the sounds and vibrations of the game screen. Each one can be switched off. */
class GameFeedback(context: Context) {

    var soundOn = true
    var vibrationOn = true

    private val vibrator: Vibrator? =
        context.applicationContext.getSystemService(Vibrator::class.java)

    // Null if the phone refuses to create it; the game then simply has no sound.
    private val tone: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_MUSIC, 100)
    } catch (e: RuntimeException) {
        null
    }

    private val handler = Handler(Looper.getMainLooper())

    fun correct() {
        buzz(150)
        beep(ToneGenerator.TONE_PROP_ACK, 250)
    }

    fun skipped() {
        buzzPattern(longArrayOf(0, 80, 80, 80))
        beep(ToneGenerator.TONE_PROP_NACK, 300)
    }

    /** One per second during the last seconds of the turn. */
    fun tick() {
        buzz(40)
        beep(ToneGenerator.TONE_PROP_BEEP, 120)
    }

    /** The turn begins (after the "Get ready!" phase). */
    fun start() {
        buzz(100)
        beep(ToneGenerator.TONE_PROP_BEEP, 200)
    }

    fun timeUp() {
        buzz(700)
        beep(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 800)
    }

    /** Frees the sound resources, after a short delay so a tone that just started isn't cut. */
    fun release() {
        handler.postDelayed({ tone?.release() }, 1500)
    }

    private fun beep(toneType: Int, durationMs: Int) {
        if (!soundOn) return
        tone?.startTone(toneType, durationMs)
    }

    private fun buzz(ms: Long) {
        if (!vibrationOn) return
        val v = vibrator ?: return
        if (v.hasVibrator()) {
            v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }

    private fun buzzPattern(pattern: LongArray) {
        if (!vibrationOn) return
        val v = vibrator ?: return
        if (v.hasVibrator()) {
            v.vibrate(VibrationEffect.createWaveform(pattern, -1))
        }
    }
}

@Composable
fun rememberGameFeedback(soundOn: Boolean, vibrationOn: Boolean): GameFeedback {
    val context = LocalContext.current
    val feedback = remember { GameFeedback(context) }
    SideEffect {
        feedback.soundOn = soundOn
        feedback.vibrationOn = vibrationOn
    }
    DisposableEffect(feedback) { onDispose { feedback.release() } }
    return feedback
}