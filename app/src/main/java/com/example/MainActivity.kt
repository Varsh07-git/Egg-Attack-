package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.model.GameMode
import com.example.ui.GameViewModel
import com.example.ui.screens.ChangeFaceScreen
import com.example.ui.screens.GameModeSelectionDialog
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsDialog
import com.example.ui.screens.TutorialDialog
import com.example.ui.theme.EggAttackTheme

enum class Screen {
    HOME,
    GAME,
    CHANGE_FACE
}

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            EggAttackTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { _ ->
                    EggAttackApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun EggAttackApp(viewModel: GameViewModel) {
    var currentScreen by remember { mutableStateOf(Screen.HOME) }
    var showModeSelector by remember { mutableStateOf(false) }
    var showTutorialDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    val friendFacePath by viewModel.friendFacePath.collectAsState()
    val soundEnabled by viewModel.soundEnabled.collectAsState(initial = true)
    val musicEnabled by viewModel.musicEnabled.collectAsState(initial = true)
    val vibrationEnabled by viewModel.vibrationEnabled.collectAsState(initial = true)
    val firstLaunchDone by viewModel.firstLaunchDone.collectAsState(initial = false)

    // First launch check - show tutorial
    if (!firstLaunchDone) {
        showTutorialDialog = true
        viewModel.setFirstLaunchDone()
    }

    // Back Button Handler
    BackHandler(enabled = true) {
        when {
            showModeSelector -> showModeSelector = false
            showTutorialDialog -> showTutorialDialog = false
            showSettingsDialog -> showSettingsDialog = false
            currentScreen != Screen.HOME -> currentScreen = Screen.HOME
            else -> {}
        }
    }

    when (currentScreen) {
        Screen.HOME -> {
            HomeScreen(
                friendFacePath = friendFacePath,
                onPlayClicked = {
                    viewModel.soundManager.playButtonClick()
                    showModeSelector = true
                },
                onHowToPlayClicked = {
                    viewModel.soundManager.playButtonClick()
                    showTutorialDialog = true
                },
                onChangeFaceClicked = {
                    viewModel.soundManager.playButtonClick()
                    currentScreen = Screen.CHANGE_FACE
                },
                onSettingsClicked = {
                    viewModel.soundManager.playButtonClick()
                    showSettingsDialog = true
                }
            )

            if (showModeSelector) {
                GameModeSelectionDialog(
                    onSelectMode = { mode ->
                        showModeSelector = false
                        viewModel.startGame(mode)
                        currentScreen = Screen.GAME
                    },
                    onDismiss = { showModeSelector = false }
                )
            }

            if (showTutorialDialog) {
                TutorialDialog(
                    onDismiss = { showTutorialDialog = false }
                )
            }

            if (showSettingsDialog) {
                SettingsDialog(
                    soundEnabled = soundEnabled,
                    musicEnabled = musicEnabled,
                    vibrationEnabled = vibrationEnabled,
                    onToggleSound = { viewModel.setSoundEnabled(it) },
                    onToggleMusic = { viewModel.setMusicEnabled(it) },
                    onToggleVibration = { viewModel.setVibrationEnabled(it) },
                    onChangeFace = {
                        showSettingsDialog = false
                        currentScreen = Screen.CHANGE_FACE
                    },
                    onResetScores = { viewModel.resetHighScores() },
                    onDismiss = { showSettingsDialog = false }
                )
            }
        }

        Screen.GAME -> {
            GameScreen(
                viewModel = viewModel,
                onChangeTarget = {
                    currentScreen = Screen.CHANGE_FACE
                },
                onHome = {
                    currentScreen = Screen.HOME
                }
            )
        }

        Screen.CHANGE_FACE -> {
            ChangeFaceScreen(
                currentFacePath = friendFacePath,
                gamePreferences = viewModel.gamePreferences,
                onBack = {
                    currentScreen = Screen.HOME
                }
            )
        }
    }
}
