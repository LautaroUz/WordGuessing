package com.example.wordguessing.data

import android.content.Context

/** The player's choices about sound, vibration and controls. */
data class GameSettings(
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    // Answering by tilting the phone.
    val tiltEnabled: Boolean = true,
    // True: tilting the phone up is Correct and tilting down is Skip. False: the opposite.
    val tiltUpIsCorrect: Boolean = true,
    // Answering by tapping the sides of the screen.
    val tapEnabled: Boolean = true,
    // Only used when tapping is enabled.
    val correctOnRight: Boolean = true,
    // Length of a turn, in seconds. Chosen with the wheel in Settings.
    val turnSeconds: Int = 60
)

/** Saves the game settings on the phone. */
class GameSettingsStore(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("settings", Context.MODE_PRIVATE)

    fun load(): GameSettings {
        val tilt = prefs.getBoolean("tilt_enabled", true)
        val tap = prefs.getBoolean("tap_enabled", true)
        return GameSettings(
            soundEnabled = prefs.getBoolean("sound_enabled", true),
            vibrationEnabled = prefs.getBoolean("vibration_enabled", true),
            tiltEnabled = tilt,
            tiltUpIsCorrect = prefs.getBoolean("tilt_up_is_correct", true),
            // Safety net: if both were somehow saved as off, tapping comes back on.
            tapEnabled = tap || !tilt,
            correctOnRight = prefs.getBoolean("correct_on_right", true),
            turnSeconds = prefs.getInt("turn_seconds", 60)
        )
    }

    fun save(settings: GameSettings) {
        prefs.edit()
            .putBoolean("sound_enabled", settings.soundEnabled)
            .putBoolean("vibration_enabled", settings.vibrationEnabled)
            .putBoolean("tilt_enabled", settings.tiltEnabled)
            .putBoolean("tilt_up_is_correct", settings.tiltUpIsCorrect)
            .putBoolean("tap_enabled", settings.tapEnabled)
            .putBoolean("correct_on_right", settings.correctOnRight)
            .putInt("turn_seconds", settings.turnSeconds)
            .apply()
    }
}