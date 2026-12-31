package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.GameScreen
import com.example.game.PatangGameCanvas
import com.example.ui.GameViewModel
import com.example.ui.HapticCue
import com.example.ui.screens.GameOverOverlay
import com.example.ui.screens.HudOverlay
import com.example.ui.screens.KitesCollectionSheet
import com.example.ui.screens.MenuScreen
import com.example.ui.screens.PauseOverlay
import com.example.ui.screens.SettingsSheet
import com.example.ui.theme.PatangUdaanTheme

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PatangUdaanTheme {
                PatangUdaanApp(viewModel = viewModel)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.pauseGame()
    }
}

@Composable
private fun PatangUdaanApp(viewModel: GameViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    var frameTick by remember { mutableLongStateOf(0L) }

    // Listen to haptic cues emitted by the game engine
    LaunchedEffect(viewModel) {
        viewModel.hapticEvents.collect { cue ->
            val type = when (cue) {
                HapticCue.LIGHT -> HapticFeedbackType.TextHandleMove
                HapticCue.HEAVY -> HapticFeedbackType.LongPress
            }
            haptic.performHapticFeedback(type)
        }
    }

    // 60+ fps frame loop while actively playing
    LaunchedEffect(state.screen) {
        if (state.screen == GameScreen.PLAYING) {
            var lastNanos = withFrameNanos { it }
            while (true) {
                val nowNanos = withFrameNanos { it }
                val dtSeconds = ((nowNanos - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastNanos = nowNanos
                viewModel.onFrameTick(dtSeconds)
                frameTick++
            }
        }
    }

    // Handle system Back button gracefully across game states
    BackHandler(enabled = state.screen != GameScreen.MENU) {
        when (state.screen) {
            GameScreen.PLAYING -> viewModel.pauseGame()
            GameScreen.PAUSED -> viewModel.resumeGame()
            GameScreen.GAME_OVER -> viewModel.returnToMenu()
            GameScreen.MENU -> Unit
        }
    }

    Crossfade(
        targetState = state.screen == GameScreen.MENU,
        animationSpec = tween(durationMillis = 280),
        label = "screen_crossfade",
    ) { showMenu ->
        if (showMenu) {
            MenuScreen(
                stats = state.stats,
                selectedSkin = state.selectedSkin,
                onPlayClick = viewModel::startGame,
                onKitesClick = viewModel::openKitesSheet,
                onSettingsClick = viewModel::openSettingsSheet,
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("game_play_area")
                    .pointerInput(state.screen) {
                        if (state.screen == GameScreen.PLAYING) {
                            detectHorizontalDragGestures { change, dragAmount ->
                                change.consume()
                                val deltaNormalized = (dragAmount / size.width.coerceAtLeast(1)) * 1.25f
                                viewModel.onHorizontalDrag(deltaNormalized)
                            }
                        }
                    }
                    .pointerInput(state.screen) {
                        if (state.screen == GameScreen.PLAYING) {
                            detectTapGestures(
                                onDoubleTap = { viewModel.onBoostTriggered() },
                            )
                        }
                    },
            ) {
                PatangGameCanvas(
                    engine = viewModel.engine,
                    selectedSkin = state.selectedSkin,
                    frameTick = frameTick,
                    modifier = Modifier.fillMaxSize(),
                )

                HudOverlay(
                    hud = state.hud,
                    soundEnabled = state.stats.soundEnabled,
                    showDragHint = state.showDragHint && state.screen == GameScreen.PLAYING,
                    onPauseClick = viewModel::pauseGame,
                    onToggleSoundClick = viewModel::toggleSound,
                    onBoostClick = viewModel::onBoostTriggered,
                )

                when (state.screen) {
                    GameScreen.PAUSED -> PauseOverlay(
                        onResumeClick = viewModel::resumeGame,
                        onRestartClick = viewModel::startGame,
                        onHomeClick = viewModel::returnToMenu,
                    )

                    GameScreen.GAME_OVER -> GameOverOverlay(
                        hud = state.hud,
                        bestScore = state.stats.bestScore,
                        onPlayAgainClick = viewModel::startGame,
                        onHomeClick = viewModel::returnToMenu,
                    )

                    else -> Unit
                }
            }
        }
    }

    if (state.showKitesSheet) {
        KitesCollectionSheet(
            stats = state.stats,
            onSelectKite = viewModel::selectKite,
            onDismiss = viewModel::closeKitesSheet,
        )
    }

    if (state.showSettingsSheet) {
        SettingsSheet(
            stats = state.stats,
            onToggleSound = viewModel::toggleSound,
            onToggleHaptics = viewModel::toggleHaptics,
            onDismiss = viewModel::closeSettingsSheet,
        )
    }
}
