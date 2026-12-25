package com.example.wordguessing.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.example.wordguessing.data.ColorTheme

/**
 * The colors that give a palette its character. Surfaces, text and errors come from the shared
 * neutral values in [buildLight] and [buildDark], so every palette has the same flat gray base.
 */
class Accent(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiary: Color,
    val onTertiary: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    val inversePrimary: Color
)

// ---------------------------------------------------------------------------------------------
// Blue (default)
// ---------------------------------------------------------------------------------------------
private val BlueLight = Accent(
    primary = Color(0xFF006494),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCBE6FF),
    onPrimaryContainer = Color(0xFF001E30),
    secondary = Color(0xFF50606E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD3E5F5),
    onSecondaryContainer = Color(0xFF0C1D29),
    tertiary = Color(0xFF63597C),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE9DDFF),
    onTertiaryContainer = Color(0xFF1F1635),
    inversePrimary = Color(0xFF8DCDFF)
)

private val BlueDark = Accent(
    primary = Color(0xFF8DCDFF),
    onPrimary = Color(0xFF00344F),
    primaryContainer = Color(0xFF004B70),
    onPrimaryContainer = Color(0xFFCBE6FF),
    secondary = Color(0xFFB7C9D9),
    onSecondary = Color(0xFF22323F),
    secondaryContainer = Color(0xFF384956),
    onSecondaryContainer = Color(0xFFD3E5F5),
    tertiary = Color(0xFFCDC0E9),
    onTertiary = Color(0xFF342B4B),
    tertiaryContainer = Color(0xFF4B4263),
    onTertiaryContainer = Color(0xFFE9DDFF),
    inversePrimary = Color(0xFF006494)
)

// ---------------------------------------------------------------------------------------------
// Green
// ---------------------------------------------------------------------------------------------
private val GreenLight = Accent(
    primary = Color(0xFF006E1C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF94F990),
    onPrimaryContainer = Color(0xFF002204),
    secondary = Color(0xFF53634F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD6E8CE),
    onSecondaryContainer = Color(0xFF111F0F),
    tertiary = Color(0xFF39656B),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFBCEBF2),
    onTertiaryContainer = Color(0xFF001F23),
    inversePrimary = Color(0xFF78DC77)
)

private val GreenDark = Accent(
    primary = Color(0xFF78DC77),
    onPrimary = Color(0xFF003909),
    primaryContainer = Color(0xFF005313),
    onPrimaryContainer = Color(0xFF94F990),
    secondary = Color(0xFFBACCB3),
    onSecondary = Color(0xFF253423),
    secondaryContainer = Color(0xFF3B4B38),
    onSecondaryContainer = Color(0xFFD6E8CE),
    tertiary = Color(0xFFA1CED5),
    onTertiary = Color(0xFF00363C),
    tertiaryContainer = Color(0xFF1F4D53),
    onTertiaryContainer = Color(0xFFBCEBF2),
    inversePrimary = Color(0xFF006E1C)
)

// ---------------------------------------------------------------------------------------------
// Lavender
// ---------------------------------------------------------------------------------------------
private val LavenderLight = Accent(
    primary = Color(0xFF6750A4),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEADDFF),
    onPrimaryContainer = Color(0xFF21005D),
    secondary = Color(0xFF625B71),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE8DEF8),
    onSecondaryContainer = Color(0xFF1D192B),
    tertiary = Color(0xFF7D5260),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD8E4),
    onTertiaryContainer = Color(0xFF31111D),
    inversePrimary = Color(0xFFD0BCFF)
)

private val LavenderDark = Accent(
    primary = Color(0xFFD0BCFF),
    onPrimary = Color(0xFF381E72),
    primaryContainer = Color(0xFF4F378B),
    onPrimaryContainer = Color(0xFFEADDFF),
    secondary = Color(0xFFCCC2DC),
    onSecondary = Color(0xFF332D41),
    secondaryContainer = Color(0xFF4A4458),
    onSecondaryContainer = Color(0xFFE8DEF8),
    tertiary = Color(0xFFEFB8C8),
    onTertiary = Color(0xFF492532),
    tertiaryContainer = Color(0xFF633B48),
    onTertiaryContainer = Color(0xFFFFD8E4),
    inversePrimary = Color(0xFF6750A4)
)

// ---------------------------------------------------------------------------------------------
// Strawberry
// ---------------------------------------------------------------------------------------------
private val StrawberryLight = Accent(
    primary = Color(0xFFBC0049),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFD9DE),
    onPrimaryContainer = Color(0xFF400014),
    secondary = Color(0xFF75565C),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF9DCE0),
    onSecondaryContainer = Color(0xFF2B1519),
    tertiary = Color(0xFF7A5831),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDDB8),
    onTertiaryContainer = Color(0xFF2B1700),
    inversePrimary = Color(0xFFFFB2C0)
)

private val StrawberryDark = Accent(
    primary = Color(0xFFFFB2C0),
    onPrimary = Color(0xFF650024),
    primaryContainer = Color(0xFF8F0036),
    onPrimaryContainer = Color(0xFFFFD9DE),
    secondary = Color(0xFFE3BDC3),
    onSecondary = Color(0xFF43292E),
    secondaryContainer = Color(0xFF5B3F44),
    onSecondaryContainer = Color(0xFFF9DCE0),
    tertiary = Color(0xFFEBBD8D),
    onTertiary = Color(0xFF442B0B),
    tertiaryContainer = Color(0xFF5E4119),
    onTertiaryContainer = Color(0xFFFFDDB8),
    inversePrimary = Color(0xFFBC0049)
)

// ---------------------------------------------------------------------------------------------
// The shared flat gray base
// ---------------------------------------------------------------------------------------------
private fun buildLight(a: Accent): ColorScheme = lightColorScheme(
    primary = a.primary,
    onPrimary = a.onPrimary,
    primaryContainer = a.primaryContainer,
    onPrimaryContainer = a.onPrimaryContainer,
    inversePrimary = a.inversePrimary,
    secondary = a.secondary,
    onSecondary = a.onSecondary,
    secondaryContainer = a.secondaryContainer,
    onSecondaryContainer = a.onSecondaryContainer,
    tertiary = a.tertiary,
    onTertiary = a.onTertiary,
    tertiaryContainer = a.tertiaryContainer,
    onTertiaryContainer = a.onTertiaryContainer,
    background = Color(0xFFFCFCFC),
    onBackground = Color(0xFF1B1B1D),
    surface = Color(0xFFFCFCFC),
    onSurface = Color(0xFF1B1B1D),
    surfaceVariant = Color(0xFFE1E2E5),
    onSurfaceVariant = Color(0xFF44474A),
    surfaceTint = a.primary,
    inverseSurface = Color(0xFF303032),
    inverseOnSurface = Color(0xFFF2F0F2),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    outline = Color(0xFF74777A),
    outlineVariant = Color(0xFFC4C6CA),
    scrim = Color(0xFF000000),
    surfaceDim = Color(0xFFDCDCDD),
    surfaceBright = Color(0xFFFCFCFC),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6F6F7),
    surfaceContainer = Color(0xFFF0F0F1),
    surfaceContainerHigh = Color(0xFFEAEAEB),
    surfaceContainerHighest = Color(0xFFE4E4E5)
)

private fun buildDark(a: Accent): ColorScheme = darkColorScheme(
    primary = a.primary,
    onPrimary = a.onPrimary,
    primaryContainer = a.primaryContainer,
    onPrimaryContainer = a.onPrimaryContainer,
    inversePrimary = a.inversePrimary,
    secondary = a.secondary,
    onSecondary = a.onSecondary,
    secondaryContainer = a.secondaryContainer,
    onSecondaryContainer = a.onSecondaryContainer,
    tertiary = a.tertiary,
    onTertiary = a.onTertiary,
    tertiaryContainer = a.tertiaryContainer,
    onTertiaryContainer = a.onTertiaryContainer,
    background = Color(0xFF161618),
    onBackground = Color(0xFFE4E2E4),
    surface = Color(0xFF161618),
    onSurface = Color(0xFFE4E2E4),
    surfaceVariant = Color(0xFF444649),
    onSurfaceVariant = Color(0xFFC5C7CA),
    surfaceTint = a.primary,
    inverseSurface = Color(0xFFE4E2E4),
    inverseOnSurface = Color(0xFF303032),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF8F9194),
    outlineVariant = Color(0xFF444649),
    scrim = Color(0xFF000000),
    surfaceDim = Color(0xFF161618),
    surfaceBright = Color(0xFF3C3C3E),
    surfaceContainerLowest = Color(0xFF101012),
    surfaceContainerLow = Color(0xFF1B1B1D),
    surfaceContainer = Color(0xFF1F1F21),
    surfaceContainerHigh = Color(0xFF2A2A2C),
    surfaceContainerHighest = Color(0xFF353537)
)

/** The Material color scheme for a palette, in its Light or Dark version. */
fun colorSchemeFor(theme: ColorTheme, dark: Boolean, context: Context): ColorScheme {
    if (theme == ColorTheme.DYNAMIC && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        return if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }
    val accent = when (theme) {
        ColorTheme.GREEN -> if (dark) GreenDark else GreenLight
        ColorTheme.LAVENDER -> if (dark) LavenderDark else LavenderLight
        ColorTheme.STRAWBERRY -> if (dark) StrawberryDark else StrawberryLight
        else -> if (dark) BlueDark else BlueLight
    }
    return if (dark) buildDark(accent) else buildLight(accent)
}