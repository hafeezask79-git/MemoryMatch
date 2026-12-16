package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.BestRecord
import com.example.model.Difficulty

interface ScoreStorage {
    fun loadBestRecords(): Map<Difficulty, BestRecord>
    fun saveWinRecord(
        difficulty: Difficulty,
        score: Int,
        timeSeconds: Int,
        moves: Int
    ): Pair<Boolean, Boolean>

    fun clearRecords()
    fun isMuted(): Boolean
    fun setMuted(muted: Boolean)
}

class SharedPrefsScoreStorage(context: Context) : ScoreStorage {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun loadBestRecords(): Map<Difficulty, BestRecord> {
        return Difficulty.entries.associateWith { difficulty ->
            val prefix = difficulty.name.lowercase()
            val hasScore = prefs.contains("${prefix}_best_score")
            val hasTime = prefs.contains("${prefix}_best_time")
            val hasMoves = prefs.contains("${prefix}_best_moves")
            BestRecord(
                bestScore = if (hasScore) prefs.getInt("${prefix}_best_score", 0) else null,
                bestTimeSeconds = if (hasTime) prefs.getInt("${prefix}_best_time", 0) else null,
                bestMoves = if (hasMoves) prefs.getInt("${prefix}_best_moves", 0) else null,
                gamesWon = prefs.getInt("${prefix}_games_won", 0)
            )
        }
    }

    override fun saveWinRecord(
        difficulty: Difficulty,
        score: Int,
        timeSeconds: Int,
        moves: Int
    ): Pair<Boolean, Boolean> {
        val prefix = difficulty.name.lowercase()
        val prevScore = if (prefs.contains("${prefix}_best_score")) {
            prefs.getInt("${prefix}_best_score", 0)
        } else null
        val prevTime = if (prefs.contains("${prefix}_best_time")) {
            prefs.getInt("${prefix}_best_time", Int.MAX_VALUE)
        } else null
        val prevMoves = if (prefs.contains("${prefix}_best_moves")) {
            prefs.getInt("${prefix}_best_moves", Int.MAX_VALUE)
        } else null
        val prevWins = prefs.getInt("${prefix}_games_won", 0)

        val isNewBestScore = prevScore == null || score > prevScore
        val isNewBestTime = prevTime == null || timeSeconds < prevTime
        val isNewBestMoves = prevMoves == null || moves < prevMoves

        prefs.edit().apply {
            if (isNewBestScore) putInt("${prefix}_best_score", score)
            if (isNewBestTime) putInt("${prefix}_best_time", timeSeconds)
            if (isNewBestMoves) putInt("${prefix}_best_moves", moves)
            putInt("${prefix}_games_won", prevWins + 1)
            apply()
        }
        return isNewBestScore to isNewBestTime
    }

    override fun clearRecords() {
        val muted = isMuted()
        prefs.edit().clear().putBoolean(KEY_MUTED, muted).apply()
    }

    override fun isMuted(): Boolean = prefs.getBoolean(KEY_MUTED, false)

    override fun setMuted(muted: Boolean) {
        prefs.edit().putBoolean(KEY_MUTED, muted).apply()
    }

    companion object {
        private const val PREFS_NAME = "memory_match_records"
        private const val KEY_MUTED = "sound_muted"
    }
}
