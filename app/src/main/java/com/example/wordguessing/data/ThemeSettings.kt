package com.example.wordguessing.data

import android.content.Context
import android.os.Build
import androidx.annotation.StringRes
import com.example.wordguessing.R

/** Light, dark, or follow the phone. */
enum class ThemeMode(@param:StringRes val labelRes: Int) {
    SYSTEM(R.string.theme_system),
    LIGHT(R.string.theme_light),
    DARK(R.string.theme_dark)
}

/**
 * The color palette. Every one has a Light and a Dark version, which are defined in
 * ui/theme/Palettes.kt. To add a palette, add it here (with its label string) and there.
 */
enum class ColorTheme(@param:StringRes val labelRes: Int) {
    DEFAULT(R.string.color_theme_default),
    GREEN(R.string.color_theme_green),
    LAVENDER(R.string.color_theme_lavender),
    STRAWBERRY(R.string.color_theme_strawberry),
    DYNAMIC(R.string.color_theme_dynamic);

    /** The wallpaper colors need Android 12 or newer. */
    val isAvailable: Boolean
        get() = this != DYNAMIC || Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
}

/** Saves the chosen theme mode and color palette on the phone. */
class ThemeSettings(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("settings", Context.MODE_PRIVATE)

    fun load(): ThemeMode =
        ThemeMode.entries.firstOrNull { it.name == prefs.getString("theme_mode", null) }
            ?: ThemeMode.SYSTEM

    fun save(mode: ThemeMode) {
        prefs.edit().putString("theme_mode", mode.name).apply()
    }

    fun loadColorTheme(): ColorTheme =
        ColorTheme.entries.firstOrNull {
            it.name == prefs.getString("color_theme", null) && it.isAvailable
        } ?: ColorTheme.DEFAULT

    fun saveColorTheme(theme: ColorTheme) {
        prefs.edit().putString("color_theme", theme.name).apply()
    }
}