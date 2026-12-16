package com.example.model

enum class Difficulty(
    val pairCount: Int,
    val portraitColumns: Int,
    val portraitRows: Int,
    val landscapeColumns: Int,
    val landscapeRows: Int,
    val targetTimeSeconds: Int,
    val parMoves: Int
) {
    EASY(
        pairCount = 6,
        portraitColumns = 3,
        portraitRows = 4,
        landscapeColumns = 4,
        landscapeRows = 3,
        targetTimeSeconds = 45,
        parMoves = 9
    ),
    MEDIUM(
        pairCount = 8,
        portraitColumns = 4,
        portraitRows = 4,
        landscapeColumns = 4,
        landscapeRows = 4,
        targetTimeSeconds = 75,
        parMoves = 14
    ),
    HARD(
        pairCount = 12,
        portraitColumns = 4,
        portraitRows = 6,
        landscapeColumns = 6,
        landscapeRows = 4,
        targetTimeSeconds = 120,
        parMoves = 22
    );

    val totalCards: Int get() = pairCount * 2
}

data class CardSymbol(
    val pairId: Int,
    val emoji: String,
    val label: String
)

data class MemoryCard(
    val id: Int,
    val pairId: Int,
    val emoji: String,
    val label: String,
    val isFaceUp: Boolean = false,
    val isMatched: Boolean = false,
    val isMismatching: Boolean = false
)

data class BestRecord(
    val bestScore: Int? = null,
    val bestTimeSeconds: Int? = null,
    val bestMoves: Int? = null,
    val gamesWon: Int = 0
)

data class GameUiState(
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val cards: List<MemoryCard> = emptyList(),
    val elapsedSeconds: Int = 0,
    val timerRunning: Boolean = false,
    val moves: Int = 0,
    val matchPoints: Int = 0,
    val timeBonus: Int = 0,
    val moveBonus: Int = 0,
    val comboStreak: Int = 0,
    val isCheckingMismatch: Boolean = false,
    val isMuted: Boolean = false,
    val isWon: Boolean = false,
    val isNewBestScore: Boolean = false,
    val isNewBestTime: Boolean = false,
    val bestRecords: Map<Difficulty, BestRecord> = emptyMap(),
    val showRulesSheet: Boolean = false,
    val showRecordsSheet: Boolean = false
) {
    val totalScore: Int get() = matchPoints + timeBonus + moveBonus
    val matchedPairs: Int get() = cards.count { it.isMatched } / 2
    val totalPairs: Int get() = difficulty.pairCount
    val currentBestRecord: BestRecord get() = bestRecords[difficulty] ?: BestRecord()
}

object CardCatalog {
    val symbols: List<CardSymbol> = listOf(
        CardSymbol(0, "🦊", "Fox"),
        CardSymbol(1, "🐙", "Octopus"),
        CardSymbol(2, "🦋", "Butterfly"),
        CardSymbol(3, "🍓", "Strawberry"),
        CardSymbol(4, "🚀", "Rocket"),
        CardSymbol(5, "💎", "Diamond"),
        CardSymbol(6, "🌈", "Rainbow"),
        CardSymbol(7, "🎸", "Guitar"),
        CardSymbol(8, "🦄", "Unicorn"),
        CardSymbol(9, "🍕", "Pizza"),
        CardSymbol(10, "🐳", "Whale"),
        CardSymbol(11, "🌻", "Sunflower"),
        CardSymbol(12, "🦉", "Owl"),
        CardSymbol(13, "🍉", "Watermelon"),
        CardSymbol(14, "⚡", "Lightning"),
        CardSymbol(15, "🎯", "Target")
    )
}
