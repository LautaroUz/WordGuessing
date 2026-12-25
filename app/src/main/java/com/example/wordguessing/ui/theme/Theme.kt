package com.example.wordguessing.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.wordguessing.data.ColorTheme

/**
 * Wraps the whole app. [darkTheme] picks the Light or Dark version, and [colorTheme] picks the
 * palette. The Material colors and the extra [AppColors] always come from the same palette.
 */
@Composable
fun WordGuessingTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    colorTheme: ColorTheme = ColorTheme.DEFAULT,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = remember(colorTheme, darkTheme) {
        colorSchemeFor(colorTheme, darkTheme, context)
    }
    val extraColors = remember(colorScheme, darkTheme) {
        appColorsFor(colorScheme, darkTheme)
    }

    CompositionLocalProvider(LocalAppColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}