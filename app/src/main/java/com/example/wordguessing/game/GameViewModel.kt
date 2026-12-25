package com.example.wordguessing.game

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordguessing.data.Topic
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Length of one turn. Lower it (e.g. to 10) while testing. */
const val TURN_SECONDS = 10

/** How long the "Correct!" / "Skipped!" feedback stays on screen (timer paused). */
const val FEEDBACK_MS = 800L

/** Length of the "Get ready!" countdown, at the start of a turn and after a pause. */
const val READY_SECONDS = 3

/** How long the "Time's up!" screen stays on before the next team's intro appears. */
const val TIME_UP_MS = 1500L

data class Team(
    val name: String,
    val score: Int = 0
)

/** Everything the turn screens need to know about the turn that's about to be played. */
data class TurnInfo(
    val team: Team,
    val topic: Topic,
    val topicsLeft: Int,   // topics left for this team, NOT counting the current one
    val round: Int,        // starts at 1
    val totalRounds: Int
)

enum class WordOutcome { CORRECT, SKIPPED, UNANSWERED }

/** A word that was shown during a turn, and what happened to it. */
data class WordEntry(val word: String, val outcome: WordOutcome)

/** What happened in one finished turn. */
data class TurnRecord(
    val round: Int,
    val teamName: String,
    val topicName: String,
    val correctWords: List<String>,
    val skippedWords: List<String>,
    val entries: List<WordEntry> = emptyList()
)

data class GameUiState(
    val teams: List<Team> = emptyList(),
    // topicOrders[i] is the shuffled list of topics for team i
    val topicOrders: List<List<Topic>> = emptyList(),
    val turnNumber: Int = 0,
    // One record per finished turn, in the order they were played
    val history: List<TurnRecord> = emptyList()
) {
    val totalRounds: Int get() = topicOrders.firstOrNull()?.size ?: 0

    val isFinished: Boolean get() = turnNumber >= teams.size * totalRounds

    val currentTurn: TurnInfo?
        get() {
            if (isFinished) return null
            val round = turnNumber / teams.size
            val teamIndex = turnNumber % teams.size
            return TurnInfo(
                team = teams[teamIndex],
                topic = topicOrders[teamIndex][round],
                topicsLeft = totalRounds - round - 1,
                round = round + 1,
                totalRounds = totalRounds
            )
        }
}

enum class TurnStatus { NOT_STARTED, RUNNING, TIME_UP }

enum class Feedback { CORRECT, SKIPPED }

/** State of the turn being played right now. */
data class PlayState(
    val status: TurnStatus = TurnStatus.NOT_STARTED,
    val word: String = "",
    val secondsLeft: Int = TURN_SECONDS,
    // Not null while the "Correct!" / "Skipped!" message is showing. The timer is paused then.
    val feedback: Feedback? = null,
    // True during the "Get ready!" phase: the countdown, and then the wait at 0 until the phone
    // is upright. The main timer is paused the whole time.
    val ready: Boolean = false,
    // The number shown in the "Get ready!" phase (3, 2, 1, 0).
    val readyLeft: Int = 0,
    // True when the app left the foreground. The timer is paused until the player resumes.
    val paused: Boolean = false,
    // True after a tilt answer, while waiting for the phone to come back upright.
    val waitingForReset: Boolean = false
) {
    /** The countdown has reached 0, and we're waiting for the phone to be held upright. */
    val waitingForUpright: Boolean get() = ready && readyLeft == 0
}

class GameViewModel : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val _play = MutableStateFlow(PlayState())
    val play: StateFlow<PlayState> = _play.asStateFlow()

    private var timerJob: Job? = null
    private var feedbackJob: Job? = null
    private var readyMs = 0L                          // time left in the "Get ready!" countdown
    @Volatile private var upright = false             // reported by the tilt sensor
    private val usedWords = mutableSetOf<String>()   // words already shown this game
    private val wordQueue = ArrayDeque<String>()     // words left for the current turn
    private var selectedTopics: List<Topic> = emptyList()   // kept so a rematch can reuse them
    private var rounds: Int = 0   // kept so a rematch can reuse it
    private val turnCorrectWords = mutableListOf<String>()  // words guessed in the current turn
    private val turnSkippedWords = mutableListOf<String>()  // words skipped in the current turn
    private val turnEntries = mutableListOf<WordEntry>()   // every word shown this turn, in order

    /** Called when leaving the team setup screen. Also resets any previous game. */
    fun setTeams(names: List<String>) {
        resetTurn()
        usedWords.clear()
        _state.value = GameUiState(teams = names.map { Team(it) })
    }

    /** Called when leaving the topic screen. Each team gets its own random topic order. */
    fun startGame(selectedTopics: List<Topic>, rounds: Int) {
        this.selectedTopics = selectedTopics
        this.rounds = rounds
        resetTurn()
        usedWords.clear()
        _state.update { current ->
            current.copy(
                teams = current.teams.map { it.copy(score = 0) },
                topicOrders = current.teams.map { selectedTopics.shuffled().take(rounds) },
                turnNumber = 0,
                history = emptyList()
            )
        }
    }

    /** Same teams, topics and rounds, scores back to 0 and new random topic orders. */
    fun rematch() {
        if (selectedTopics.isEmpty()) return
        startGame(selectedTopics, rounds)
    }

    /** Called by the game screen when it opens. Does nothing if the turn was already started. */
    fun startTurn(turnSeconds: Int = TURN_SECONDS) {
        if (_play.value.status != TurnStatus.NOT_STARTED) return
        val topic = _state.value.currentTurn?.topic ?: return

        readyMs = READY_SECONDS * 1000L
        upright = false
        // The first word is picked now, but the screen hides it until the "Get ready!" phase ends.
        _play.value = PlayState(
            status = TurnStatus.RUNNING,
            word = nextWord(topic),
            ready = true,
            readyLeft = READY_SECONDS,
            secondsLeft = turnSeconds
        )

        timerJob = viewModelScope.launch {
            var remainingMs = turnSeconds * 1000L
            var lastTick = SystemClock.elapsedRealtime()
            while (remainingMs > 0) {
                delay(100)
                val now = SystemClock.elapsedRealtime()
                val elapsed = now - lastTick
                lastTick = now
                val current = _play.value

                // While paused, nothing counts down.
                if (current.paused) continue

                // "Get ready!" phase: the main timer waits.
                if (current.ready) {
                    if (readyMs > 0) {
                        readyMs = (readyMs - elapsed).coerceAtLeast(0)
                        _play.update { it.copy(readyLeft = ((readyMs + 999) / 1000).toInt()) }
                    } else if (upright) {
                        // Countdown finished and the phone is upright: the turn begins.
                        _play.update { it.copy(ready = false) }
                    }
                    continue
                }

                // Time only counts down while no feedback message is showing.
                if (current.feedback == null) remainingMs -= elapsed
                val seconds = ((remainingMs + 999) / 1000).toInt().coerceAtLeast(0)
                _play.update { it.copy(secondsLeft = seconds) }
            }
            _play.update { it.copy(secondsLeft = 0, status = TurnStatus.TIME_UP) }
        }
    }

    /** Called by the tilt sensor: true when the phone has been held upright for a moment. */
    fun setUpright(isUpright: Boolean) {
        upright = isUpright
    }

    /** Called when the app leaves the foreground during a turn. */
    fun pause() {
        _play.update {
            if (it.status == TurnStatus.RUNNING && !it.paused) it.copy(paused = true) else it
        }
    }

    /** Called from the "Resume" button. Runs the countdown again before the turn continues. */
    fun resume() {
        if (!_play.value.paused) return
        readyMs = READY_SECONDS * 1000L
        upright = false
        _play.update { it.copy(paused = false, ready = true, readyLeft = READY_SECONDS) }
    }

    fun onCorrect() = advance(wasCorrect = true, byTilt = false)

    fun onSkip() = advance(wasCorrect = false, byTilt = false)

    /** Same as above, but the answer came from tilting: the next word waits for the phone to be upright. */
    fun onTiltCorrect() = advance(wasCorrect = true, byTilt = true)

    fun onTiltSkip() = advance(wasCorrect = false, byTilt = true)

    /** Saves the finished turn in the history and moves on to the next team (or the end). */
    fun finishTurn() {
        val turn = _state.value.currentTurn
        val playNow = _play.value
        val entries = turnEntries.toMutableList()
        // The word on screen when time ran out was shown but never answered.
        if (playNow.status == TurnStatus.TIME_UP &&
            playNow.feedback == null &&
            playNow.word.isNotBlank() &&
            playNow.word != "(no words)"
        ) {
            entries.add(WordEntry(playNow.word, WordOutcome.UNANSWERED))
        }
        val record = turn?.let {
            TurnRecord(
                round = it.round,
                teamName = it.team.name,
                topicName = it.topic.name,
                correctWords = turnCorrectWords.toList(),
                skippedWords = turnSkippedWords.toList(),
                entries = entries
            )
        }
        resetTurn()
        _state.update {
            it.copy(
                history = if (record != null) it.history + record else it.history,
                turnNumber = it.turnNumber + 1
            )
        }
    }

    /** Stops the turn in progress without counting it, for when the players leave the game. */
    fun cancelTurn() {
        resetTurn()
    }

    private fun advance(wasCorrect: Boolean, byTilt: Boolean) {
        val currentPlay = _play.value
        // Ignore input while the turn isn't active, paused, getting ready, or showing feedback.
        if (currentPlay.status != TurnStatus.RUNNING ||
            currentPlay.paused ||
            currentPlay.ready ||
            currentPlay.feedback != null
        ) return
        val current = _state.value
        val topic = current.currentTurn?.topic ?: return

        // Remember which word this was, for the match details.
        if (wasCorrect) turnCorrectWords.add(currentPlay.word) else turnSkippedWords.add(currentPlay.word)
        turnEntries.add(
            WordEntry(currentPlay.word, if (wasCorrect) WordOutcome.CORRECT else WordOutcome.SKIPPED)
        )

        if (wasCorrect) {
            val teamIndex = current.turnNumber % current.teams.size
            _state.update { s ->
                s.copy(teams = s.teams.mapIndexed { i, team ->
                    if (i == teamIndex) team.copy(score = team.score + 1) else team
                })
            }
        }

        _play.update {
            it.copy(feedback = if (wasCorrect) Feedback.CORRECT else Feedback.SKIPPED)
        }
        // After a tilt, the phone must come back upright before the next word.
        if (byTilt) upright = false

        // When the message has been shown long enough (and, after a tilt, the phone is upright
        // again), bring in the next word. The timer stays paused the whole time.
        feedbackJob = viewModelScope.launch {
            delay(FEEDBACK_MS)
            if (byTilt) {
                _play.update { it.copy(waitingForReset = true) }
                while (!upright) delay(50)
            }
            _play.update {
                it.copy(word = nextWord(topic), feedback = null, waitingForReset = false)
            }
        }
    }

    private fun nextWord(topic: Topic): String {
        if (topic.words.isEmpty()) return "(no words)"
        if (wordQueue.isEmpty()) {
            var fresh = topic.words.filter { it !in usedWords }
            if (fresh.isEmpty()) {
                // Every word of this topic was already used: start over with this topic.
                usedWords.removeAll(topic.words.toSet())
                fresh = topic.words
            }
            wordQueue.addAll(fresh.shuffled())
        }
        val word = wordQueue.removeFirst()
        usedWords.add(word)
        return word
    }

    private fun resetTurn() {
        timerJob?.cancel()
        timerJob = null
        feedbackJob?.cancel()
        feedbackJob = null
        readyMs = 0
        upright = false
        wordQueue.clear()
        turnCorrectWords.clear()
        turnSkippedWords.clear()
        turnEntries.clear()
        _play.value = PlayState()
    }
}