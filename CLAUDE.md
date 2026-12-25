# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## The game

A party game for 2–4 teams sharing one phone. On a team's turn, one player holds the phone to their forehead showing a word, and teammates give clues or act it out until the player guesses it. The player answers by tilting the phone (or by tapping a side of the screen) for Correct or Skip. Each team plays one topic per round.

Single-module Android app (`:app`), Kotlin and Jetpack Compose with Material 3, minSdk 26. Built in Android Studio.

## Commands

```bash
./gradlew assembleDebug          # build the debug APK
./gradlew installDebug           # install on a connected device or emulator
./gradlew testDebugUnitTest      # JVM unit tests
./gradlew testDebugUnitTest --tests 'com.example.wordguessing.ExampleUnitTest.addition_isCorrect'   # one test
./gradlew connectedDebugAndroidTest   # instrumented tests (needs a device)
./gradlew connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.wordguessing.ExampleInstrumentedTest
./gradlew lintDebug
```

- `lintDebug` currently fails on one existing error (`app_name` has no Spanish translation), plus warnings.
- `adb` is not on `PATH`; the SDK location is `sdk.dir` in `local.properties`.
- Only the Android Studio template tests exist so far.

## Architecture

All paths below are under `app/src/main/java/com/example/wordguessing/`.

**Navigation and app state.** `MainActivity.kt` holds the whole `NavHost` (string routes), the theme and `GameSettings` state, and the turn-to-turn flow: it starts the turn once the screen is landscape, and after "Time's up!" calls `finishTurn()` and picks `turn_intro` or `results`. Screens receive state and callbacks. There is no DI, and only the game has a ViewModel: the setup, topic, and team-name screens construct their repositories directly.

**Game logic.** `game/GameViewModel.kt` is created outside the `NavHost`, so every screen shares one instance. It exposes two flows:
- `state` (`GameUiState`): the match. Teams, each team's shuffled topic order, turn number, history. `currentTurn` is derived from `turnNumber`.
- `play` (`PlayState`): the turn in progress. The timer loop covers a "Get ready!" countdown that also waits for the phone to be upright, pause/resume, and a feedback message after each answer; the turn clock only runs outside all of these. A tilt answer also waits for the phone to return upright before the next word.

Turn length comes from `GameSettings.turnSeconds` (set in Settings, default 60). The `TURN_SECONDS` constant is only a fallback default, so changing it does not shorten turns in the app.

**Orientation.** Every screen is portrait except the game screen, which forces landscape and restores portrait on dispose. The manifest's `configChanges` keeps the activity from being recreated on rotation. Changing language does call `recreate()`.

**Tilt input.** `ui/turn/TiltControls.kt` reads the accelerometer z axis. On an emulator or without a working sensor, tapping a side of the screen during an upright wait continues the game.

**Persistence.** No database.
- Preferences: `data/GameSettings.kt`, `LanguageSettings.kt`, and `ThemeSettings.kt` all write to the same `SharedPreferences` file, `settings`.
- Topics: bundled in `assets/words-<lang>.json` as `[{topic, description, words}]`. Once the user edits or imports anything, `filesDir/topics.json` replaces the bundled set entirely, so asset changes and language switches no longer affect topics until defaults are restored.
- Team names: same override pattern, with the `team_names` string array as the default and `filesDir/team_names.json` as the saved list.
- Parsing uppercases topic names and words, and merges topics with the same name.
- Export goes through a `FileProvider` limited to `cacheDir/shared/`.

**Colors.** Screens use `MaterialTheme.colorScheme` for standard roles and `appColors()` (`ui/theme/AppColors.kt`) for the extra ones. Palettes are in `ui/theme/Palettes.kt`; adding one also means adding a `ColorTheme` entry and its label string. The game/pause screens (`GamePalette.kt`) and turn intro (`TopicColors.kt`) use fixed colors that ignore the theme.

## Localization

English and Spanish. A user-facing string goes in both `res/values/strings.xml` and `res/values-es/strings.xml`. Topic content lives in both `words-en.json` and `words-es.json`. A new language also needs an entry in `appLanguages` (`data/LanguageSettings.kt`).
