package com.example.wordguessing

import android.content.Context
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.wordguessing.data.GameSettingsStore
import com.example.wordguessing.data.LanguageSettings
import com.example.wordguessing.data.ThemeMode
import com.example.wordguessing.data.ThemeSettings
import com.example.wordguessing.data.WordRepository
import com.example.wordguessing.game.GameViewModel
import com.example.wordguessing.game.TIME_UP_MS
import com.example.wordguessing.game.TurnStatus
import com.example.wordguessing.ui.details.MatchDetailsScreen
import com.example.wordguessing.ui.edit.DeletedTopic
import com.example.wordguessing.ui.edit.TopicListScreen
import com.example.wordguessing.ui.edit.WordListScreen
import com.example.wordguessing.ui.results.ResultsScreen
import com.example.wordguessing.ui.settings.SettingsScreen
import com.example.wordguessing.ui.settings.TeamNamesScreen
import com.example.wordguessing.ui.setup.TeamSetupScreen
import com.example.wordguessing.ui.theme.WordGuessingTheme
import com.example.wordguessing.ui.topics.TopicSelectionScreen
import com.example.wordguessing.ui.turn.GameScreen
import com.example.wordguessing.ui.turn.TurnIntroScreen
import com.example.wordguessing.ui.welcome.WelcomeScreen
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LanguageSettings.wrap(newBase))
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        setContent {
            val context = LocalContext.current
            val themeSettings = remember { ThemeSettings(context) }
            val languageSettings = remember { LanguageSettings(context) }
            val languageTag = remember { languageSettings.load() }
            val gameSettingsStore = remember { GameSettingsStore(context) }
            var gameSettings by remember { mutableStateOf(gameSettingsStore.load()) }
            var themeMode by remember { mutableStateOf(themeSettings.load()) }
            var colorTheme by remember { mutableStateOf(themeSettings.loadColorTheme()) }
            // A topic just deleted from its word list, waiting for the topic list to offer the undo.
            var deletedTopic by remember { mutableStateOf<DeletedTopic?>(null) }
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            // Makes the status and navigation bar icons readable in the chosen mode.
            DisposableEffect(darkTheme) {
                this@MainActivity.enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    ) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    ) { darkTheme }
                )
                onDispose { }
            }

            WordGuessingTheme(darkTheme = darkTheme, colorTheme = colorTheme) {
                val navController = rememberNavController()
                // Status bar and navigation bar icons: dark on light backgrounds, light on dark ones.
                // The Turn intro is always light and the Game screen is always dark, whatever the theme is.
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route
                DisposableEffect(currentRoute, darkTheme) {
                    val window = this@MainActivity.window
                    val controller = WindowCompat.getInsetsController(window, window.decorView)
                    val darkIcons = when (currentRoute) {
                        "turn_intro" -> true
                        "game" -> false
                        else -> !darkTheme
                    }
                    controller.isAppearanceLightStatusBars = darkIcons
                    controller.isAppearanceLightNavigationBars = darkIcons
                    onDispose { }
                }
                // Created here (outside the NavHost), so every screen shares the same instance.
                val gameViewModel: GameViewModel = viewModel()
                val gameState by gameViewModel.state.collectAsStateWithLifecycle()
                val play by gameViewModel.play.collectAsStateWithLifecycle()

                NavHost(
                    navController = navController,
                    startDestination = "welcome",
                    // Going forward: the new screen slides in a little while fading, the old one slides out.
                    enterTransition = { slideInHorizontally(tween(300)) { it / 4 } + fadeIn(tween(300)) },
                    exitTransition = { slideOutHorizontally(tween(300)) { -it / 4 } + fadeOut(tween(300)) },
                    // Going back: the same in the opposite direction.
                    popEnterTransition = { slideInHorizontally(tween(300)) { -it / 4 } + fadeIn(tween(300)) },
                    popExitTransition = { slideOutHorizontally(tween(300)) { it / 4 } + fadeOut(tween(300)) }
                ) {
                    composable("welcome") {
                        WelcomeScreen(
                            onPlayClick = { navController.navigate("setup") },
                            onSettingsClick = { navController.navigate("settings") },
                            onExitClick = { this@MainActivity.finish() }
                        )
                    }
                    composable("settings") {
                        SettingsScreen(
                            themeMode = themeMode,
                            languageTag = languageTag,
                            gameSettings = gameSettings,
                            onGameSettingsChange = { new ->
                                gameSettings = new
                                gameSettingsStore.save(new)
                            },
                            onThemeSelected = { mode ->
                                themeMode = mode
                                themeSettings.save(mode)
                            },
                            colorTheme = colorTheme,
                            onColorThemeSelected = { chosen ->
                                colorTheme = chosen
                                themeSettings.saveColorTheme(chosen)
                            },
                            onLanguageSelected = { tag ->
                                if (tag != languageTag) {
                                    languageSettings.save(tag)
                                    // Restarts the activity so every text is reloaded in the new language.
                                    this@MainActivity.recreate()
                                }
                            },
                            onTopicsClick = { navController.navigate("edit_topics") },
                            onTeamNamesClick = { navController.navigate("team_names") },
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                    composable("team_names") {
                        TeamNamesScreen(onBackClick = { navController.popBackStack() })
                    }
                    composable("edit_topics") {
                        TopicListScreen(
                            onTopicClick = { index -> navController.navigate("edit_words/$index") },
                            onBackClick = { navController.popBackStack() },
                            pendingUndo = deletedTopic,
                            onUndoShown = { deletedTopic = null }
                        )
                    }
                    composable(
                        route = "edit_words/{index}",
                        arguments = listOf(navArgument("index") { type = NavType.IntType })
                    ) { entry ->
                        WordListScreen(
                            topicIndex = entry.arguments?.getInt("index") ?: -1,
                            onBackClick = { navController.popBackStack() },
                            onTopicDeleted = { index, topic ->
                                deletedTopic = DeletedTopic(index, topic)
                                navController.popBackStack()
                            }
                        )
                    }
                    composable("setup") {
                        TeamSetupScreen(
                            onContinueClick = { teamNames ->
                                gameViewModel.setTeams(teamNames)
                                navController.navigate("topics")
                            },
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                    composable("topics") {
                        val topics = remember { WordRepository(context).loadTopics() }
                        TopicSelectionScreen(
                            topics = topics,
                            onContinueClick = { selectedTopics, rounds ->
                                gameViewModel.startGame(selectedTopics, rounds)
                                navController.navigate("turn_intro")
                            },
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                    composable("turn_intro") {
                        gameState.currentTurn?.let { turn ->
                            TurnIntroScreen(
                                turn = turn,
                                onStartClick = { navController.navigate("game") },
                                onChangeTopicsClick = {
                                    navController.popBackStack("topics", inclusive = false)
                                },
                                onMainMenuClick = {
                                    navController.popBackStack("welcome", inclusive = false)
                                }
                            )
                        }
                    }
                    composable(
                        route = "game",
                        // The game screen rotates the phone to landscape, so it only fades.
                        enterTransition = { fadeIn(tween(200)) },
                        exitTransition = { fadeOut(tween(200)) },
                        popEnterTransition = { fadeIn(tween(200)) },
                        popExitTransition = { fadeOut(tween(200)) }
                    ) {
                        // Starts the turn once the screen has finished rotating to landscape (or after a short wait,
                        // in case it never does), so the countdown doesn't run during the rotation.
                        // startTurn does nothing if the turn already started.
                        val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
                        LaunchedEffect(isLandscape) {
                            if (!isLandscape) delay(1500)
                            gameViewModel.startTurn(gameSettings.turnSeconds)
                        }
                        // When time is up, show "Time's up!" for a moment, then go to the next team (or the results).
                        LaunchedEffect(play.status) {
                            if (play.status == TurnStatus.TIME_UP) {
                                delay(TIME_UP_MS)
                                gameViewModel.finishTurn()
                                if (gameViewModel.state.value.isFinished) {
                                    navController.navigate("results") {
                                        popUpTo("topics")
                                    }
                                } else {
                                    navController.navigate("turn_intro") {
                                        popUpTo("turn_intro") { inclusive = true }
                                    }
                                }
                            }
                        }
                        GameScreen(
                            play = play,
                            settings = gameSettings,
                            onSkip = gameViewModel::onSkip,
                            onCorrect = gameViewModel::onCorrect,
                            onTiltCorrect = gameViewModel::onTiltCorrect,
                            onTiltSkip = gameViewModel::onTiltSkip,
                            onPause = gameViewModel::pause,
                            onResume = gameViewModel::resume,
                            onUprightChange = gameViewModel::setUpright,
                            onChangeTopicsClick = {
                                navController.popBackStack("topics", inclusive = false)
                                gameViewModel.cancelTurn()
                            },
                            onMainMenuClick = {
                                navController.popBackStack("welcome", inclusive = false)
                                gameViewModel.cancelTurn()
                            }
                        )
                    }
                    composable("results") {
                        // Snapshot of the final scores, so the screen doesn't change while a rematch resets them.
                        val finalTeams = remember { gameState.teams }
                        ResultsScreen(
                            teams = finalTeams,
                            onRematchClick = {
                                gameViewModel.rematch()
                                navController.navigate("turn_intro") {
                                    popUpTo("topics")
                                }
                            },
                            onDetailsClick = { navController.navigate("match_details") },
                            onMainMenuClick = {
                                navController.popBackStack("welcome", inclusive = false)
                            }
                        )
                    }
                    composable("match_details") {
                        MatchDetailsScreen(
                            teams = gameState.teams,
                            history = gameState.history,
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}