package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffectsPlayer
import com.example.data.ScoreStorage
import com.example.model.CardCatalog
import com.example.model.Difficulty
import com.example.model.GameUiState
import com.example.model.MemoryCard
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(
    private val scoreStorage: ScoreStorage,
    private val soundPlayer: SoundEffectsPlayer,
    private val mismatchDelayMillis: Long = 750L,
    private val timerTickMillis: Long = 1000L
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        GameUiState(
            difficulty = Difficulty.MEDIUM,
            isMuted = scoreStorage.isMuted(),
            bestRecords = scoreStorage.loadBestRecords()
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var mismatchJob: Job? = null

    init {
        startNewGame(Difficulty.MEDIUM)
    }

    fun selectDifficulty(difficulty: Difficulty) {
        if (_uiState.value.difficulty == difficulty && !_uiState.value.isWon) return
        startNewGame(difficulty)
    }

    fun startNewGame(difficulty: Difficulty = _uiState.value.difficulty) {
        cancelRunningJobs()
        val chosenSymbols = CardCatalog.symbols.shuffled().take(difficulty.pairCount)
        val deck = chosenSymbols.flatMapIndexed { index, symbol ->
            listOf(
                MemoryCard(
                    id = index * 2,
                    pairId = symbol.pairId,
                    emoji = symbol.emoji,
                    label = symbol.label
                ),
                MemoryCard(
                    id = index * 2 + 1,
                    pairId = symbol.pairId,
                    emoji = symbol.emoji,
                    label = symbol.label
                )
            )
        }.shuffled()

        _uiState.update { current ->
            current.copy(
                difficulty = difficulty,
                cards = deck,
                elapsedSeconds = 0,
                timerRunning = false,
                moves = 0,
                matchPoints = 0,
                timeBonus = 0,
                moveBonus = 0,
                comboStreak = 0,
                isCheckingMismatch = false,
                isWon = false,
                isNewBestScore = false,
                isNewBestTime = false,
                bestRecords = scoreStorage.loadBestRecords()
            )
        }
    }

    fun restartGame() {
        cancelRunningJobs()
        val currentCards = _uiState.value.cards
        if (currentCards.isEmpty()) {
            startNewGame(_uiState.value.difficulty)
            return
        }
        val resetDeck = currentCards.map { card ->
            card.copy(
                isFaceUp = false,
                isMatched = false,
                isMismatching = false
            )
        }.shuffled()

        _uiState.update { current ->
            current.copy(
                cards = resetDeck,
                elapsedSeconds = 0,
                timerRunning = false,
                moves = 0,
                matchPoints = 0,
                timeBonus = 0,
                moveBonus = 0,
                comboStreak = 0,
                isCheckingMismatch = false,
                isWon = false,
                isNewBestScore = false,
                isNewBestTime = false
            )
        }
    }

    fun onCardClicked(cardId: Int) {
        val state = _uiState.value
        if (state.isCheckingMismatch || state.isWon) return

        val clickedCard = state.cards.find { it.id == cardId } ?: return
        if (clickedCard.isFaceUp || clickedCard.isMatched) return

        if (!state.timerRunning) {
            startTimer()
        }

        if (!state.isMuted) {
            soundPlayer.playFlip()
        }

        val currentlyFaceUpUnmatched = state.cards.filter { it.isFaceUp && !it.isMatched }
        val updatedCards = state.cards.map { card ->
            if (card.id == cardId) card.copy(isFaceUp = true) else card
        }

        if (currentlyFaceUpUnmatched.isEmpty()) {
            _uiState.update { it.copy(cards = updatedCards, timerRunning = true) }
            return
        }

        // Second card of the turn
        val firstCard = currentlyFaceUpUnmatched.first()
        val newMoves = state.moves + 1

        if (firstCard.pairId == clickedCard.pairId) {
            val matchedCards = updatedCards.map { card ->
                if (card.id == firstCard.id || card.id == clickedCard.id) {
                    card.copy(isFaceUp = true, isMatched = true, isMismatching = false)
                } else {
                    card
                }
            }
            val newStreak = state.comboStreak + 1
            val earnedPoints = POINTS_PER_MATCH + (newStreak - 1) * STREAK_BONUS
            val newMatchPoints = state.matchPoints + earnedPoints
            val allMatched = matchedCards.all { it.isMatched }

            if (allMatched) {
                timerJob?.cancel()
                val elapsed = _uiState.value.elapsedSeconds
                val timeBonus = maxOf(0, (state.difficulty.targetTimeSeconds - elapsed) * TIME_BONUS_PER_SEC)
                val moveBonus = maxOf(0, (state.difficulty.parMoves - newMoves) * MOVE_BONUS_PER_SAVED_MOVE)
                val totalScore = newMatchPoints + timeBonus + moveBonus
                val (newBestScore, newBestTime) = scoreStorage.saveWinRecord(
                    difficulty = state.difficulty,
                    score = totalScore,
                    timeSeconds = elapsed,
                    moves = newMoves
                )
                if (!state.isMuted) {
                    soundPlayer.playVictory()
                }
                _uiState.update {
                    it.copy(
                        cards = matchedCards,
                        moves = newMoves,
                        matchPoints = newMatchPoints,
                        timeBonus = timeBonus,
                        moveBonus = moveBonus,
                        comboStreak = newStreak,
                        timerRunning = false,
                        isWon = true,
                        isNewBestScore = newBestScore,
                        isNewBestTime = newBestTime,
                        bestRecords = scoreStorage.loadBestRecords()
                    )
                }
            } else {
                if (!state.isMuted) {
                    soundPlayer.playMatch(newStreak)
                }
                _uiState.update {
                    it.copy(
                        cards = matchedCards,
                        moves = newMoves,
                        matchPoints = newMatchPoints,
                        comboStreak = newStreak,
                        timerRunning = true
                    )
                }
            }
        } else {
            val mismatchingCards = updatedCards.map { card ->
                if (card.id == firstCard.id || card.id == clickedCard.id) {
                    card.copy(isFaceUp = true, isMismatching = true)
                } else {
                    card
                }
            }
            if (!state.isMuted) {
                soundPlayer.playMismatch()
            }
            _uiState.update {
                it.copy(
                    cards = mismatchingCards,
                    moves = newMoves,
                    comboStreak = 0,
                    isCheckingMismatch = true,
                    timerRunning = true
                )
            }
            mismatchJob?.cancel()
            mismatchJob = viewModelScope.launch {
                delay(mismatchDelayMillis)
                _uiState.update { current ->
                    val flippedBack = current.cards.map { card ->
                        if (card.id == firstCard.id || card.id == clickedCard.id) {
                            card.copy(isFaceUp = false, isMismatching = false)
                        } else {
                            card
                        }
                    }
                    current.copy(
                        cards = flippedBack,
                        isCheckingMismatch = false
                    )
                }
            }
        }
    }

    fun toggleMute() {
        val nextMuted = !_uiState.value.isMuted
        scoreStorage.setMuted(nextMuted)
        _uiState.update { it.copy(isMuted = nextMuted) }
    }

    fun setShowRulesSheet(show: Boolean) {
        _uiState.update { it.copy(showRulesSheet = show) }
    }

    fun setShowRecordsSheet(show: Boolean) {
        _uiState.update { it.copy(showRecordsSheet = show) }
    }

    fun clearBestRecords() {
        scoreStorage.clearRecords()
        _uiState.update { it.copy(bestRecords = scoreStorage.loadBestRecords()) }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(timerTickMillis)
                _uiState.update { current ->
                    if (current.timerRunning && !current.isWon) {
                        current.copy(elapsedSeconds = current.elapsedSeconds + 1)
                    } else {
                        current
                    }
                }
            }
        }
    }

    private fun cancelRunningJobs() {
        timerJob?.cancel()
        mismatchJob?.cancel()
    }

    override fun onCleared() {
        super.onCleared()
        cancelRunningJobs()
        soundPlayer.release()
    }

    companion object {
        const val POINTS_PER_MATCH = 100
        const val STREAK_BONUS = 25
        const val TIME_BONUS_PER_SEC = 5
        const val MOVE_BONUS_PER_SAVED_MOVE = 20

        fun factory(
            scoreStorage: ScoreStorage,
            soundPlayer: SoundEffectsPlayer
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return GameViewModel(scoreStorage, soundPlayer) as T
            }
        }
    }
}
