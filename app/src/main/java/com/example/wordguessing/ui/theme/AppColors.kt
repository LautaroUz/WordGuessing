package com.example.wordguessing.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp


/** How much of the accent is mixed into the Welcome and Results backgrounds in Dark (0 to 1). */
private const val DARK_BACKGROUND_TINT = 0.25f

/**
 * Every color the themes control that isn't part of the standard Material scheme.
 * The standard scheme (buttons, switches, chips, headers, cards, dialogs, text boxes...) is
 * defined in Theme.kt.
 *
 * The Turn intro (TopicColors.kt) and the Game and Pause screens (GamePalette.kt) have their own
 * fixed palettes and ignore the theme, apart from the exit buttons, which use [danger].
 */
data class AppColors(
    // ----- Selection (cards and list rows) -----
    /** The round badge with the check on selected cards. */
    val selectionBadge: Color,
    val onSelectionBadge: Color,
    /** The background of a selected card or list item, and its text. */
    val selectedCard: Color,
    val onSelectedCard: Color,
    /** The background of a name another team is already using (team name picker), and its text. */
    val usedByOtherTeam: Color,
    val onUsedByOtherTeam: Color,

    // ----- Search -----
    /** The magnifier on the closed search button. */
    val searchIcon: Color,

    /** The outline of secondary buttons (every Cancel, and the other outlined buttons). */
    val buttonBorder: Color,

    // ----- Actions that throw something away -----
    /** The exit buttons and "Main menu" in the leave-game dialog, and the text on top. */
    val danger: Color,
    val onDanger: Color,

    // ----- Floating buttons -----
    /** The highlighted one (Add), and its icon. */
    val fabMain: Color,
    val onFabMain: Color,
    /** The others (Import, Share), and their icon. */
    val fabSecondary: Color,
    val onFabSecondary: Color,

    // ----- Topic selection (before a game) -----
    /** The cards that aren't selected, and their text. */
    val topicCard: Color,
    val onTopicCard: Color,

    // ----- Word list -----
    /** The "Description" toggle. */
    val descriptionToggle: Color,

    // ----- Welcome -----
    val welcomeBackground: Color,
    val onWelcomeBackground: Color,

    // ----- Results -----
    val resultsBackground: Color,
    val onResultsBackground: Color,
    /** The ranking cards: the winner(s), the rest, and the ones not revealed yet. */
    val rankingWinner: Color,
    val onRankingWinner: Color,
    val rankingOther: Color,
    val onRankingOther: Color,
    val rankingHidden: Color,
    val onRankingHidden: Color,

    // ----- Match details -----
    /** Guessed and skipped words. */
    val correctWord: Color,
    val skippedWord: Color
)

/** Set by [WordGuessingTheme]. Every screen reads it through [appColors]. */
val LocalAppColors = staticCompositionLocalOf<AppColors> {
    error("AppColors not provided. The content must be inside WordGuessingTheme.")
}

@Composable
fun appColors(): AppColors = LocalAppColors.current

/** In Dark, the normal background with a touch of the accent, so it doesn't clash with the rest. */
private fun accentBackground(scheme: ColorScheme, dark: Boolean): Color =
    if (dark) lerp(scheme.background, scheme.primaryContainer, DARK_BACKGROUND_TINT)
    else scheme.primaryContainer

/**
 * The extra colors, taken from the palette's Material scheme so they always match it.
 * The danger red is a muted red, darker in Light and softer in Dark.
 * To give one palette different values, add a `when` on the palette here.
 */
fun appColorsFor(scheme: ColorScheme, dark: Boolean): AppColors = AppColors(
    selectionBadge = scheme.primary,
    onSelectionBadge = scheme.onPrimary,
    selectedCard = scheme.primaryContainer,
    onSelectedCard = scheme.onPrimaryContainer,
    usedByOtherTeam = scheme.secondaryContainer,
    onUsedByOtherTeam = scheme.onSecondaryContainer,

    searchIcon = scheme.onSurface,

    buttonBorder = scheme.primary,

    danger = if (dark) Color(0xFFD9766E) else Color(0xFFA8372F),
    onDanger = if (dark) Color(0xFF2B0A08) else Color.White,

    fabMain = scheme.primary,
    onFabMain = scheme.onPrimary,
    fabSecondary = scheme.surfaceContainerHighest,
    onFabSecondary = scheme.primary,

    topicCard = scheme.surfaceContainerHigh,
    onTopicCard = scheme.onSurface,

    descriptionToggle = scheme.primary,

    welcomeBackground = accentBackground(scheme, dark),
    onWelcomeBackground = if (dark) scheme.onBackground else scheme.onPrimaryContainer,

    resultsBackground = accentBackground(scheme, dark),
    onResultsBackground = if (dark) scheme.onBackground else scheme.onPrimaryContainer,
    rankingWinner = scheme.primary,
    onRankingWinner = scheme.onPrimary,
    rankingOther = scheme.surface,
    onRankingOther = scheme.onSurface,
    rankingHidden = scheme.surfaceVariant,
    onRankingHidden = scheme.onSurfaceVariant,

    correctWord = if (dark) Color(0xFF81C784) else Color(0xFF2E7D32),
    skippedWord = if (dark) Color(0xFFE57373) else Color(0xFFC62828)
)