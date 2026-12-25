package com.example.wordguessing.ui.turn

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.wordguessing.R
import com.example.wordguessing.data.GameSettings
import com.example.wordguessing.game.Feedback
import com.example.wordguessing.game.PlayState
import com.example.wordguessing.game.TurnStatus
import com.example.wordguessing.ui.components.ExitButton
import com.example.wordguessing.ui.components.LeaveGameDialog
import com.example.wordguessing.ui.components.PrimaryButton
import com.example.wordguessing.ui.theme.GamePalette
import com.example.wordguessing.ui.theme.WordGuessingTheme
import com.example.wordguessing.ui.components.splitsAWord

// The Game and Pause screens have their own fixed colors, in GamePalette.kt.
// They don't change with the theme. The only exception is the exit button, which uses the
// theme's danger color.
private val SkipColor = GamePalette.skip
private val CorrectColor = GamePalette.correct
private val LowTimeColor = GamePalette.lowTime
private val PlayingColor = GamePalette.playing
private val SkipFlashColor = GamePalette.skipFlash
private val CorrectFlashColor = GamePalette.correctFlash
private val ReadyColor = GamePalette.ready
private val PauseColor = GamePalette.pause
private val TimeUpColor = GamePalette.timeUp
private val TextColor = GamePalette.text
/** Seconds left at which the beeps start. */
private const val TICK_FROM_SECONDS = 5

/** One of the two answer buttons: its label, color and what it does. */
private class ControlSide(
    val label: String,
    val color: Color,
    val onClick: () -> Unit
)

@Composable
fun GameScreen(
    play: PlayState,
    settings: GameSettings,
    onSkip: () -> Unit,
    onCorrect: () -> Unit,
    onTiltCorrect: () -> Unit,
    onTiltSkip: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onUprightChange: (Boolean) -> Unit,
    onChangeTopicsClick: () -> Unit,
    onMainMenuClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GameWindowSettings()
    PauseWhenLeaving(onPause)
    // The phone's back button pauses the game. Once paused, it does nothing more.
    BackHandler { onPause() }

    var showLeaveDialog by rememberSaveable { mutableStateOf(false) }

    val inReady = play.ready
    val playing = play.status == TurnStatus.RUNNING && !play.paused
    val timeUp = play.status == TurnStatus.TIME_UP
    // Before the turn starts (while the screen is still rotating), it shows the "Get ready" color.
    val notStarted = play.status == TurnStatus.NOT_STARTED

    // Sounds and vibrations.
    val cues = rememberGameFeedback(settings.soundEnabled, settings.vibrationEnabled)
    LaunchedEffect(play.feedback) {
        when (play.feedback) {
            Feedback.CORRECT -> cues.correct()
            Feedback.SKIPPED -> cues.skipped()
            null -> {}
        }
    }
    LaunchedEffect(play.secondsLeft) {
        if (playing && !inReady && play.feedback == null &&
            play.secondsLeft in 1..TICK_FROM_SECONDS
        ) {
            cues.tick()
        }
    }
    LaunchedEffect(inReady) {
        // The "Get ready!" phase just ended: the turn begins.
        if (!inReady && playing) cues.start()
    }
    LaunchedEffect(play.status) {
        if (play.status == TurnStatus.TIME_UP) cues.timeUp()
    }

    // Tilting up is Correct or Skip depending on the settings; tilting down is the opposite.
    val tiltUpAction = if (settings.tiltUpIsCorrect) onTiltCorrect else onTiltSkip
    val tiltDownAction = if (settings.tiltUpIsCorrect) onTiltSkip else onTiltCorrect

    // Tilt: detects correct/skip while playing. It also reports "phone is upright" while getting
    // ready, and while a tilt answer waits for the phone to come back to the upright position.
    TiltControls(
        enabled = settings.tiltEnabled && playing && !inReady && play.feedback == null,
        waitForUpright = settings.tiltEnabled && playing && (inReady || play.feedback != null),
        onUprightChange = onUprightChange,
        onCorrect = tiltUpAction,
        onSkip = tiltDownAction
    )

    // Without tilt controls there's nothing to wait for: the turn starts when the countdown ends.
    LaunchedEffect(play.waitingForUpright, settings.tiltEnabled) {
        if (!settings.tiltEnabled && play.waitingForUpright) onUprightChange(true)
    }

    // Tapping a side while the game waits for the phone to be upright (at the start, or after
    // a tilt) continues right away. This is the fallback for emulators or a broken sensor.
    // In every other situation it's a normal Skip/Correct.
    val handleSkip: () -> Unit = {
        if (play.waitingForUpright || play.waitingForReset) onUprightChange(true) else onSkip()
    }
    val handleCorrect: () -> Unit = {
        if (play.waitingForUpright || play.waitingForReset) onUprightChange(true) else onCorrect()
    }

    val shownText = when {
        timeUp -> stringResource(R.string.game_time_up)
        inReady -> play.readyLeft.toString()
        play.feedback == Feedback.CORRECT -> stringResource(R.string.game_correct_msg)
        play.feedback == Feedback.SKIPPED -> stringResource(R.string.game_skipped_msg)
        else -> play.word
    }

    val backgroundColor = when {
        timeUp -> TimeUpColor
        notStarted -> ReadyColor
        inReady -> ReadyColor
        play.feedback == Feedback.CORRECT -> CorrectFlashColor
        play.feedback == Feedback.SKIPPED -> SkipFlashColor
        else -> PlayingColor
    }

    val skipSide = ControlSide(stringResource(R.string.game_skip_short), SkipColor, handleSkip)
    val correctSide =
        ControlSide(stringResource(R.string.game_correct_short), CorrectColor, handleCorrect)
    val leftSide = if (settings.correctOnRight) skipSide else correctSide
    val rightSide = if (settings.correctOnRight) correctSide else skipSide

    // The half discs only show while a word is being guessed and tapping is enabled.
    val showHalfDiscs = settings.tapEnabled && playing && !inReady && play.feedback == null
    val zonesClickable = settings.tapEnabled || play.waitingForUpright || play.waitingForReset

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        // The diameter of the half discs: 2/3 of the screen's shorter side (its height, in
        // landscape). Their center sits exactly on the left and right edges of the screen.
        val diameter = minOf(maxWidth, maxHeight) * 2f / 3f
        // Keeps long words away from the half discs.
        val wordSidePadding = if (settings.tapEnabled) diameter / 2f + 16.dp else 24.dp

        // Touch zones: the left and right thirds respond, the center does nothing.
        Row(modifier = Modifier.fillMaxSize()) {
            TouchZone(
                side = leftSide,
                onLeftEdge = true,
                diameter = diameter,
                showHalfDisc = showHalfDiscs,
                clickable = zonesClickable,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.weight(1f))
            TouchZone(
                side = rightSide,
                onLeftEdge = false,
                diameter = diameter,
                showHalfDisc = showHalfDiscs,
                clickable = zonesClickable,
                modifier = Modifier.weight(1f)
            )
        }

        // Timer and word (or countdown / feedback message), drawn on top.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (notStarted) " " else play.secondsLeft.toString(),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = if (playing &&
                    play.feedback == null &&
                    !inReady &&
                    play.secondsLeft <= 10
                ) {
                    LowTimeColor
                } else {
                    TextColor
                }
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = wordSidePadding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (inReady) {
                        Text(
                            text = stringResource(R.string.game_get_ready),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextColor
                        )
                    }
                    FitText(
                        text = shownText,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (play.waitingForUpright && settings.tiltEnabled) {
                        Text(
                            text = stringResource(R.string.game_hold_upright),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextColor,
                            textAlign = TextAlign.Center
                        )
                    }
                    if (play.waitingForReset) {
                        Text(
                            text = stringResource(R.string.game_return_upright),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextColor,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Pause screen, on top of everything. It also swallows taps so nothing underneath counts.
        if (play.paused) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PauseColor)
                    .clickable(onClick = {})
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .safeDrawingPadding()
                ) {
                    Text(
                        text = stringResource(R.string.game_paused),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextColor
                    )
                    Spacer(Modifier.height(16.dp))
                    // Fixed colors, like the rest of the game screen.
                    PrimaryButton(
                        text = stringResource(R.string.game_resume),
                        onClick = onResume,
                        textStyle = MaterialTheme.typography.titleLarge,
                        containerColor = GamePalette.resumeButton,
                        contentColor = GamePalette.onResumeButton,
                        modifier = Modifier.width(240.dp)
                    )
                }
                // Drawn last, so it receives its taps.
                ExitButton(
                    onClick = { showLeaveDialog = true },
                    contentColor = GamePalette.exitIcon,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .safeDrawingPadding()
                        .padding(16.dp)
                )
            }
        }
    }

    if (showLeaveDialog) {
        LeaveGameDialog(
            // The game stays paused: Resume brings back the countdown.
            onKeepPlaying = { showLeaveDialog = false },
            onChangeTopicsClick = {
                showLeaveDialog = false
                onChangeTopicsClick()
            },
            onMainMenuClick = {
                showLeaveDialog = false
                onMainMenuClick()
            }
        )
    }
}

/**
 * A third of the screen that answers taps. Its half disc is flush with the screen edge, centered
 * vertically, and the label sits in the middle of the visible half.
 */
@Composable
private fun TouchZone(
    side: ControlSide,
    onLeftEdge: Boolean,
    diameter: Dp,
    showHalfDisc: Boolean,
    clickable: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clickable(
                enabled = clickable,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = side.onClick
            ),
        contentAlignment = if (onLeftEdge) Alignment.CenterStart else Alignment.CenterEnd
    ) {
        if (showHalfDisc) {
            Box(
                modifier = Modifier
                    .size(width = diameter / 2f, height = diameter)
                    .background(side.color, HalfDiscShape(onLeftEdge)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = side.label,
                    color = TextColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

/**
 * Half of a circle, with the flat side on the screen edge. The shape's box is as tall as the
 * circle's diameter and as wide as its radius.
 */
private class HalfDiscShape(private val onLeftEdge: Boolean) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path()
        if (onLeftEdge) {
            // The circle's center is on the left edge: only its right half is inside the box.
            path.moveTo(0f, 0f)
            path.arcTo(Rect(-size.width, 0f, size.width, size.height), -90f, 180f, false)
        } else {
            // The circle's center is on the right edge: only its left half is inside the box.
            path.moveTo(size.width, size.height)
            path.arcTo(Rect(0f, 0f, size.width * 2f, size.height), 90f, 180f, false)
        }
        path.close()
        return Outline.Generic(path)
    }
}

/**
 * White, bold, centered text that starts at [maxFontSize] and shrinks until it fits the space it's
 * given: not taller than the space, not wider, and no word split across two lines.
 * It stays invisible until the right size is found, so you never see it shrinking.
 */
@Composable
private fun FitText(
    text: String,
    modifier: Modifier = Modifier,
    maxFontSize: TextUnit = 64.sp,
    minFontSize: TextUnit = 18.sp
) {
    var fontSize by remember(text) { mutableStateOf(maxFontSize) }
    var fits by remember(text) { mutableStateOf(false) }

    Text(
        text = text,
        fontSize = fontSize,
        lineHeight = fontSize * 1.1f,
        fontWeight = FontWeight.ExtraBold,
        color = TextColor,
        textAlign = TextAlign.Center,
        onTextLayout = { result ->
            val tooBig = result.didOverflowHeight ||
                    result.didOverflowWidth ||
                    result.splitsAWord(text)
            if (tooBig && fontSize > minFontSize) {
                val smaller = fontSize * 0.9f
                fontSize = if (smaller < minFontSize) minFontSize else smaller
            } else {
                fits = true
            }
        },
        modifier = modifier.drawWithContent { if (fits) drawContent() }
    )
}

/** Calls [onPause] whenever the app leaves the foreground (call, lock screen, app switch...). */
@Composable
private fun PauseWhenLeaving(onPause: () -> Unit) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnPause by rememberUpdatedState(onPause)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) currentOnPause()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
}

/**
 * While this screen is visible: forces landscape, keeps the screen on, and hides the status bar
 * and the navigation buttons. A swipe from the screen edge shows them for a moment.
 */
@Composable
private fun GameWindowSettings() {
    val context = LocalContext.current
    DisposableEffect(Unit) {
        val activity = context.findActivity()
        val window = activity?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, it.decorView) }

        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        controller?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.systemBars())

        onDispose {
            // Every other screen in the app is portrait and shows the bars.
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }
    }
}

private fun Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

@Preview(showBackground = true, widthDp = 800, heightDp = 400)
@Composable
private fun GameScreenPreview() {
    WordGuessingTheme {
        GameScreen(
            play = PlayState(status = TurnStatus.RUNNING, word = "ELEPHANT", secondsLeft = 42),
            settings = GameSettings(),
            onSkip = {},
            onCorrect = {},
            onTiltCorrect = {},
            onTiltSkip = {},
            onPause = {},
            onResume = {},
            onUprightChange = {},
            onChangeTopicsClick = {},
            onMainMenuClick = {}
        )
    }
}