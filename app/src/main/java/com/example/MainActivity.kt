package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.SoundEffectsManager
import com.example.data.SharedPrefsScoreStorage
import com.example.ui.GameViewModel
import com.example.ui.MemoryMatchScreen
import com.example.ui.theme.MemoryMatchTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val scoreStorage = SharedPrefsScoreStorage(applicationContext)
        val soundPlayer = SoundEffectsManager()

        setContent {
            MemoryMatchTheme {
                val gameViewModel: GameViewModel = viewModel(
                    factory = GameViewModel.factory(scoreStorage, soundPlayer)
                )
                val uiState by gameViewModel.uiState.collectAsStateWithLifecycle()

                MemoryMatchScreen(
                    state = uiState,
                    onCardClick = gameViewModel::onCardClicked,
                    onDifficultySelected = gameViewModel::selectDifficulty,
                    onNewGame = { gameViewModel.startNewGame() },
                    onRestart = gameViewModel::restartGame,
                    onToggleMute = gameViewModel::toggleMute,
                    onShowRules = gameViewModel::setShowRulesSheet,
                    onShowRecords = gameViewModel::setShowRecordsSheet,
                    onResetRecords = gameViewModel::clearBestRecords
                )
            }
        }
    }
}
