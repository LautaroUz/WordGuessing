package com.example.wordguessing.data

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/** A language the app can be switched to. [name] is written in that language itself. */
data class AppLanguage(val tag: String, val name: String)

/** Every language with a matching res/values-xx/strings.xml file. */
val appLanguages = listOf(
    AppLanguage("en", "English"),
    AppLanguage("es", "Español")
)

/** Saves the chosen language on the phone. An empty tag means "follow the phone's language". */
class LanguageSettings(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("settings", Context.MODE_PRIVATE)

    fun load(): String = prefs.getString("language", "") ?: ""

    fun save(tag: String) {
        prefs.edit().putString("language", tag).apply()
    }

    companion object {
        /** Returns [base] with the saved language applied, or [base] itself if none is chosen. */
        fun wrap(base: Context): Context {
            val tag = LanguageSettings(base).load()
            if (appLanguages.none { it.tag == tag }) return base
            val locale = Locale.forLanguageTag(tag)
            Locale.setDefault(locale)
            val config = Configuration(base.resources.configuration)
            config.setLocale(locale)
            return base.createConfigurationContext(config)
        }
    }
}