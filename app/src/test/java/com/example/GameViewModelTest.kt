package com.example

import com.example.audio.SoundEffectsPlayer
import com.example.data.ScoreStorage
import com.example.model.BestRecord
import com.example.model.Difficulty
import com.example.ui.GameViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeStorage: FakeScoreStorage
    private lateinit var fakeSound: FakeSoundPlayer

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeStorage = FakeScoreStorage()
        fakeSound = FakeSoundPlayer()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `difficulty selection updates deck size accurately`() = runTest {
        val vm = GameViewModel(fakeStorage, fakeSound, mismatchDelayMillis = 100L, timerTickMillis = 1000L)
        assertEquals(16, vm.uiState.value.cards.size)

        vm.selectDifficulty(Difficulty.EASY)
        assertEquals(12, vm.uiState.value.cards.size)
        assertEquals(6, vm.uiState.value.cards.groupBy { it.pairId }.size)

        vm.selectDifficulty(Difficulty.HARD)
        assertEquals(24, vm.uiState.value.cards.size)
        assertEquals(12, vm.uiState.value.cards.groupBy { it.pairId }.size)
    }

    @Test
    fun `matching pair stays face up and awards streak points`() = runTest(testDispatcher) {
        val vm = GameViewModel(fakeStorage, fakeSound, mismatchDelayMillis = 100L, timerTickMillis = 1000L)
        vm.selectDifficulty(Difficulty.EASY)
        val cards = vm.uiState.value.cards
        val pair = cards.groupBy { it.pairId }.values.first()

        vm.onCardClicked(pair[0].id)
        assertTrue(vm.uiState.value.timerRunning)
        vm.onCardClicked(pair[1].id)

        val state = vm.uiState.value
        assertEquals(1, state.moves)
        assertEquals(1, state.comboStreak)
        assertEquals(100, state.matchPoints)
        assertTrue(state.cards.first { it.id == pair[0].id }.isMatched)
        assertTrue(state.cards.first { it.id == pair[1].id }.isMatched)
        vm.restartGame()
    }

    @Test
    fun `mismatch locks additional clicks and flips cards back after delay`() = runTest(testDispatcher) {
        val vm = GameViewModel(fakeStorage, fakeSound, mismatchDelayMillis = 200L, timerTickMillis = 1000L)
        vm.selectDifficulty(Difficulty.EASY)
        val groups = vm.uiState.value.cards.groupBy { it.pairId }.values.toList()
        val firstCard = groups[0][0]
        val secondCard = groups[1][0]
        val thirdCard = groups[2][0]

        vm.onCardClicked(firstCard.id)
        vm.onCardClicked(secondCard.id)
        assertTrue(vm.uiState.value.isCheckingMismatch)
        assertEquals(1, vm.uiState.value.moves)

        // Third click should be ignored while checking mismatch
        vm.onCardClicked(thirdCard.id)
        assertFalse(vm.uiState.value.cards.first { it.id == thirdCard.id }.isFaceUp)

        advanceTimeBy(250L)
        runCurrent()

        assertFalse(vm.uiState.value.isCheckingMismatch)
        assertFalse(vm.uiState.value.cards.first { it.id == firstCard.id }.isFaceUp)
        assertFalse(vm.uiState.value.cards.first { it.id == secondCard.id }.isFaceUp)
        vm.restartGame()
    }

    @Test
    fun `completing all pairs ends game and saves best record`() = runTest {
        val vm = GameViewModel(fakeStorage, fakeSound, mismatchDelayMillis = 100L, timerTickMillis = 1000L)
        vm.selectDifficulty(Difficulty.EASY)
        val pairs = vm.uiState.value.cards.groupBy { it.pairId }.values.toList()

        pairs.forEach { pair ->
            vm.onCardClicked(pair[0].id)
            vm.onCardClicked(pair[1].id)
        }

        val wonState = vm.uiState.value
        assertTrue(wonState.isWon)
        assertFalse(wonState.timerRunning)
        assertEquals(6, wonState.moves)
        assertTrue(wonState.totalScore > 0)
        assertTrue(wonState.isNewBestScore)
        assertEquals(1, wonState.currentBestRecord.gamesWon)

        // Restart resets game state while keeping best record
        vm.restartGame()
        val restarted = vm.uiState.value
        assertFalse(restarted.isWon)
        assertEquals(0, restarted.moves)
        assertEquals(0, restarted.totalScore)
        assertEquals(0, restarted.elapsedSeconds)
        assertEquals(1, restarted.currentBestRecord.gamesWon)
    }

    @Test
    fun `toggle mute updates state and storage`() = runTest {
        val vm = GameViewModel(fakeStorage, fakeSound)
        assertFalse(vm.uiState.value.isMuted)

        vm.toggleMute()
        assertTrue(vm.uiState.value.isMuted)
        assertTrue(fakeStorage.isMuted())
    }

    private class FakeScoreStorage : ScoreStorage {
        private val records = Difficulty.entries.associateWith { BestRecord() }.toMutableMap()
        private var muted = false

        override fun loadBestRecords(): Map<Difficulty, BestRecord> = records.toMap()

        override fun saveWinRecord(
            difficulty: Difficulty,
            score: Int,
            timeSeconds: Int,
            moves: Int
        ): Pair<Boolean, Boolean> {
            val prev = records[difficulty] ?: BestRecord()
            val newBestScore = prev.bestScore == null || score > prev.bestScore
            val newBestTime = prev.bestTimeSeconds == null || timeSeconds < prev.bestTimeSeconds
            val newBestMoves = prev.bestMoves == null || moves < prev.bestMoves
            records[difficulty] = BestRecord(
                bestScore = if (newBestScore) score else prev.bestScore,
                bestTimeSeconds = if (newBestTime) timeSeconds else prev.bestTimeSeconds,
                bestMoves = if (newBestMoves) moves else prev.bestMoves,
                gamesWon = prev.gamesWon + 1
            )
            return newBestScore to newBestTime
        }

        override fun clearRecords() {
            Difficulty.entries.forEach { records[it] = BestRecord() }
        }

        override fun isMuted(): Boolean = muted

        override fun setMuted(muted: Boolean) {
            this.muted = muted
        }
    }

    private class FakeSoundPlayer : SoundEffectsPlayer {
        override fun playFlip() {}
        override fun playMatch(streak: Int) {}
        override fun playMismatch() {}
        override fun playVictory() {}
        override fun release() {}
    }
}
