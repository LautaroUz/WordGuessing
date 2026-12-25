package com.example.wordguessing.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.core.graphics.ColorUtils
import com.example.wordguessing.ui.theme.TopicColors.accent
import com.example.wordguessing.ui.theme.TopicColors.background
import com.example.wordguessing.ui.theme.TopicColors.text

/**
 * The fixed palette of the Turn intro screen. It doesn't depend on the theme: every topic has
 * its own pastel color, made from its name.
 *
 * The background is always light, so the dark [text] color has good contrast on every hue.
 * To make the colors stronger or softer, change the three constants below.
 */
object TopicColors {
    private const val SATURATION = 0.55f
    private const val BACKGROUND_LIGHTNESS = 0.80f
    private const val ACCENT_LIGHTNESS = 0.30f

    /** The text on top of [background]. */
    val text = Color(0xFF1C1B1F)

    /** The text on top of [accent]. */
    val onAccent = Color.White

    /** The exit icon on the Turn intro: a dark red that reads well on every pastel background. */
    val exitIcon = Color(0xFF9C2F27)

    /** The soft background for a topic. */
    fun background(topicName: String): Color = fromHue(hue(topicName), BACKGROUND_LIGHTNESS)

    /** A darker tone of the same hue, for the Start button. */
    fun accent(topicName: String): Color = fromHue(hue(topicName), ACCENT_LIGHTNESS)

    /** The same name always gives the same hue. The mixing keeps similar names apart. */
    private fun hue(topicName: String): Float {
        var h = topicName.trim().uppercase().hashCode()
        h = (h xor (h ushr 16)) * 0x45d9f3b
        h = h xor (h ushr 16)
        return h.mod(360).toFloat()
    }

    private fun fromHue(hue: Float, lightness: Float): Color =
        Color(ColorUtils.HSLToColor(floatArrayOf(hue, SATURATION, lightness)))
}