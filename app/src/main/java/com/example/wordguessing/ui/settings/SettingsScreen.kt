package com.example.wordguessing.ui.settings

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.wordguessing.R
import com.example.wordguessing.data.ColorTheme
import com.example.wordguessing.data.GameSettings
import com.example.wordguessing.data.TeamNamesRepository
import com.example.wordguessing.data.ThemeMode
import com.example.wordguessing.data.WordRepository
import com.example.wordguessing.data.appLanguages
import com.example.wordguessing.ui.components.ConfirmDialog
import com.example.wordguessing.ui.components.FormDialog
import com.example.wordguessing.ui.components.OptionPickerDialog
import com.example.wordguessing.ui.components.PickerOption
import com.example.wordguessing.ui.components.PrimaryButton
import com.example.wordguessing.ui.components.ScreenHeader
import com.example.wordguessing.ui.components.SecondaryButton
import com.example.wordguessing.ui.theme.WordGuessingTheme

@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    colorTheme: ColorTheme,
    languageTag: String,
    gameSettings: GameSettings,
    onGameSettingsChange: (GameSettings) -> Unit,
    onThemeSelected: (ThemeMode) -> Unit,
    onColorThemeSelected: (ColorTheme) -> Unit,
    onLanguageSelected: (String) -> Unit,
    onTopicsClick: () -> Unit,
    onTeamNamesClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val wordRepository = remember { WordRepository(context) }
    val teamNamesRepository = remember { TeamNamesRepository(context) }
    var showRestoreTopics by remember { mutableStateOf(false) }
    var showRestoreTeams by remember { mutableStateOf(false) }
    var showDurationDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showColorThemeDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }

    val correctLabel = stringResource(R.string.settings_option_correct)
    val skipLabel = stringResource(R.string.settings_option_skip)
    val systemLanguageLabel = stringResource(R.string.language_system)
    val topicsRestored = stringResource(R.string.edit_restore_done)
    val topicsAlready = stringResource(R.string.edit_restore_already)
    val teamsRestored = stringResource(R.string.teams_restore_done)
    val teamsAlready = stringResource(R.string.teams_restore_already)
    val saveError = stringResource(R.string.edit_save_error)

    val currentLanguageName = appLanguages.firstOrNull { it.tag == languageTag }?.name
        ?: systemLanguageLabel

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            // The header stays in place; only the content below it scrolls.
            ScreenHeader(
                title = stringResource(R.string.settings_title),
                onBackClick = onBackClick
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 400.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // ---------- 1. Topics ----------
                    PrimaryButton(
                        text = stringResource(R.string.settings_section_topics),
                        onClick = onTopicsClick,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // ---------- 2. Team names ----------
                    PrimaryButton(
                        text = stringResource(R.string.settings_team_names),
                        onClick = onTeamNamesClick,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // ---------- 3. Sound and vibration ----------
                    Spacer(Modifier.height(12.dp))
                    SectionTitle(stringResource(R.string.settings_section_sound))
                    SwitchRow(
                        label = stringResource(R.string.settings_sound),
                        checked = gameSettings.soundEnabled,
                        onChange = { onGameSettingsChange(gameSettings.copy(soundEnabled = it)) }
                    )
                    SwitchRow(
                        label = stringResource(R.string.settings_vibration),
                        checked = gameSettings.vibrationEnabled,
                        onChange = { onGameSettingsChange(gameSettings.copy(vibrationEnabled = it)) }
                    )

                    // ---------- 4. Controls ----------
                    Spacer(Modifier.height(12.dp))
                    SectionTitle(stringResource(R.string.settings_section_controls))
                    SecondaryButton(
                        text = stringResource(
                            R.string.settings_turn_duration_button,
                            stringResource(R.string.settings_seconds, gameSettings.turnSeconds)
                        ),
                        onClick = { showDurationDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                    SwitchRow(
                        label = stringResource(R.string.settings_tilt_enabled),
                        checked = gameSettings.tiltEnabled,
                        onChange = { on ->
                            // At least one way of answering must stay on.
                            onGameSettingsChange(
                                gameSettings.copy(
                                    tiltEnabled = on,
                                    tapEnabled = gameSettings.tapEnabled || !on
                                )
                            )
                        }
                    )
                    if (gameSettings.tiltEnabled) {
                        ChoiceRow(
                            title = stringResource(R.string.settings_tilt_up_means),
                            options = listOf(correctLabel, skipLabel),
                            selectedIndex = if (gameSettings.tiltUpIsCorrect) 0 else 1,
                            onSelect = {
                                onGameSettingsChange(gameSettings.copy(tiltUpIsCorrect = it == 0))
                            }
                        )
                        Text(
                            text = stringResource(
                                R.string.settings_tilt_down_means,
                                if (gameSettings.tiltUpIsCorrect) skipLabel else correctLabel
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    SwitchRow(
                        label = stringResource(R.string.settings_tap_enabled),
                        checked = gameSettings.tapEnabled,
                        onChange = { on ->
                            onGameSettingsChange(
                                gameSettings.copy(
                                    tapEnabled = on,
                                    tiltEnabled = gameSettings.tiltEnabled || !on
                                )
                            )
                        }
                    )
                    if (gameSettings.tapEnabled) {
                        ChoiceRow(
                            title = stringResource(R.string.settings_correct_side),
                            options = listOf(
                                stringResource(R.string.settings_left),
                                stringResource(R.string.settings_right)
                            ),
                            selectedIndex = if (gameSettings.correctOnRight) 1 else 0,
                            onSelect = {
                                onGameSettingsChange(gameSettings.copy(correctOnRight = it == 1))
                            }
                        )
                    }
                    Text(
                        text = stringResource(R.string.settings_controls_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // ---------- 5. Appearance and language ----------
                    Spacer(Modifier.height(12.dp))
                    SectionTitle(stringResource(R.string.settings_section_look))
                    SecondaryButton(
                        text = stringResource(
                            R.string.welcome_theme,
                            stringResource(themeMode.labelRes)
                        ),
                        onClick = { showThemeDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                    SecondaryButton(
                        text = stringResource(
                            R.string.settings_color_theme_button,
                            stringResource(colorTheme.labelRes)
                        ),
                        onClick = { showColorThemeDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                    SecondaryButton(
                        text = stringResource(R.string.welcome_language, currentLanguageName),
                        onClick = { showLanguageDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // ---------- Restore defaults ----------
                    Spacer(Modifier.height(12.dp))
                    SectionTitle(stringResource(R.string.settings_section_restore))
                    SecondaryButton(
                        text = stringResource(R.string.settings_restore_topics),
                        onClick = {
                            if (wordRepository.hasSavedTopics()) {
                                showRestoreTopics = true
                            } else {
                                Toast.makeText(context, topicsAlready, Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    SecondaryButton(
                        text = stringResource(R.string.settings_restore_teams),
                        onClick = {
                            if (teamNamesRepository.hasSavedNames()) {
                                showRestoreTeams = true
                            } else {
                                Toast.makeText(context, teamsAlready, Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }

    // ---------- Dialogs ----------

    if (showDurationDialog) {
        DurationDialog(
            initialSeconds = gameSettings.turnSeconds,
            onSave = { seconds ->
                onGameSettingsChange(gameSettings.copy(turnSeconds = seconds))
                showDurationDialog = false
            },
            onDismiss = { showDurationDialog = false }
        )
    }

    if (showThemeDialog) {
        // Every theme in the ThemeMode list shows up here by itself.
        OptionPickerDialog(
            title = stringResource(R.string.settings_theme_title),
            options = ThemeMode.entries.map { PickerOption(it, stringResource(it.labelRes)) },
            selected = themeMode,
            applyOnSelect = true,
            onSave = { mode ->
                showThemeDialog = false
                if (mode != themeMode) onThemeSelected(mode)
            },
            onDismiss = { showThemeDialog = false }
        )
    }

    if (showColorThemeDialog) {
        // Only the palettes this phone supports are listed.
        OptionPickerDialog(
            title = stringResource(R.string.settings_color_theme_title),
            options = ColorTheme.entries
                .filter { it.isAvailable }
                .map { PickerOption(it, stringResource(it.labelRes)) },
            selected = colorTheme,
            applyOnSelect = true,
            onSave = { chosen ->
                showColorThemeDialog = false
                if (chosen != colorTheme) onColorThemeSelected(chosen)
            },
            onDismiss = { showColorThemeDialog = false }
        )
    }

    if (showLanguageDialog) {
        // "Phone setting" (empty tag) plus every language in appLanguages.
        OptionPickerDialog(
            title = stringResource(R.string.settings_language_title),
            options = listOf(PickerOption("", systemLanguageLabel)) +
                    appLanguages.map { PickerOption(it.tag, it.name) },
            selected = if (appLanguages.any { it.tag == languageTag }) languageTag else "",
            onSave = { tag ->
                showLanguageDialog = false
                if (tag != languageTag) onLanguageSelected(tag)
            },
            onDismiss = { showLanguageDialog = false }
        )
    }

    if (showRestoreTopics) {
        ConfirmDialog(
            title = stringResource(R.string.edit_restore_confirm_title),
            message = stringResource(R.string.edit_restore_confirm_message),
            confirmLabel = stringResource(R.string.edit_restore_confirm_button),
            destructive = true,
            onConfirm = {
                val restored = wordRepository.restoreDefaults()
                showRestoreTopics = false
                Toast.makeText(
                    context,
                    if (restored) topicsRestored else saveError,
                    Toast.LENGTH_SHORT
                ).show()
            },
            onDismiss = { showRestoreTopics = false }
        )
    }

    if (showRestoreTeams) {
        ConfirmDialog(
            title = stringResource(R.string.teams_restore_title),
            message = stringResource(R.string.teams_restore_message),
            confirmLabel = stringResource(R.string.teams_restore_button),
            destructive = true,
            onConfirm = {
                val restored = teamNamesRepository.restoreDefaults()
                showRestoreTeams = false
                Toast.makeText(
                    context,
                    if (restored) teamsRestored else saveError,
                    Toast.LENGTH_SHORT
                ).show()
            },
            onDismiss = { showRestoreTeams = false }
        )
    }
}

/** The wheel in a pop-up. Save applies the choice and Cancel discards it. */
@Composable
private fun DurationDialog(
    initialSeconds: Int,
    onSave: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selected by remember { mutableIntStateOf(initialSeconds) }

    FormDialog(
        title = stringResource(R.string.settings_turn_duration),
        confirmLabel = stringResource(R.string.common_save),
        onConfirm = { onSave(selected) },
        onDismiss = onDismiss
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            TurnDurationWheel(
                seconds = selected,
                onChange = { selected = it }
            )
        }
    }
}

@Composable
private fun SwitchRow(
    label: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

/** A title and a row of choices that share the full width equally. */
@Composable
private fun ChoiceRow(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(text = title, style = MaterialTheme.typography.bodyLarge)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEachIndexed { index, option ->
                FilterChip(
                    selected = index == selectedIndex,
                    onClick = { onSelect(index) },
                    label = {
                        Text(
                            text = option,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
}

@Preview(showBackground = true, widthDp = 400, heightDp = 1200)
@Composable
private fun SettingsScreenPreview() {
    WordGuessingTheme {
        SettingsScreen(
            themeMode = ThemeMode.SYSTEM,
            colorTheme = ColorTheme.DEFAULT,
            languageTag = "",
            gameSettings = GameSettings(),
            onGameSettingsChange = {},
            onThemeSelected = {},
            onColorThemeSelected = {},
            onLanguageSelected = {},
            onTopicsClick = {},
            onTeamNamesClick = {},
            onBackClick = {}
        )
    }
}