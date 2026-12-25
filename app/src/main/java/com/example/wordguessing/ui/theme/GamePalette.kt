package com.example.wordguessing.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.wordguessing.ui.theme.GamePalette.ready

/**
 * The fixed colors of the Game and Pause screens. They never change with the theme.
 * (The Turn intro has its own fixed palette in TopicColors.kt.)
 */
object GamePalette {
    /** Neutral background while a word is being guessed. */
    val playing = Color(0xFF37474F)

    /** Background of the "Get ready!" phase. */
    val ready = Color(0xFF263238)

    /** Background of the pause screen. Separate from [ready] so it can be changed on its own. */
    val pause = Color(0xFF263238)

    /** Background of the "Time's up!" screen. */
    val timeUp = Color(0xFFEF6C00)

    /** The text on these screens: timer, word, messages and half-disc labels. */
    val text = Color.White

    /** The Skip and Correct half discs. */
    val skip = Color(0xFFC62828)
    val correct = Color(0xFF2E7D32)

    /** Full-screen feedback after an answer. */
    val skipFlash = Color(0xFFEF5350)
    val correctFlash = Color(0xFF66BB6A)

    /** The timer in the last seconds. */
    val lowTime = Color(0xFFFFEB3B)

    /** The Resume button on the pause screen, and its text. */
    val resumeButton = Color.White
    val onResumeButton = Color(0xFF263238)

    /** The exit icon on the pause screen: a light red that reads well on the dark background. */
    val exitIcon = Color(0xFFFF8A80)
}