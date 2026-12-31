package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PlayerPrefsRepository
import com.example.data.PlayerStats
import com.example.game.GameEngine
import com.example.game.GameEvent
import com.example.game.GameScreen
import com.example.game.HudSnapshot
import com.example.game.KiteSkin
import com.example.game.KiteSkins
import com.example.game.SoundSynth
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GameUiState(
    val screen: GameScreen = GameScreen.MENU,
    val hud: HudSnapshot = HudSnapshot(),
    val stats: PlayerStats = PlayerStats(),
    val showKitesSheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val showDragHint: Boolean = true,
) {
    val selectedSkin: KiteSkin
        get() = KiteSkins.byId(stats.selectedKiteId)
}

enum class HapticCue {
    LIGHT,
    HEAVY,
}

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val prefsRepo = PlayerPrefsRepository(application.applicationContext)
    val engine = GameEngine()
    private val soundSynth = SoundSynth()

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val _hapticEvents = MutableSharedFlow<HapticCue>(extraBufferCapacity = 8)
    val hapticEvents: SharedFlow<HapticCue> = _hapticEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            prefsRepo.playerStats.collect { stats ->
                soundSynth.enabled = stats.soundEnabled
                _uiState.update { it.copy(stats = stats) }
            }
        }
    }

    fun startGame() {
        val currentBest = _uiState.value.stats.bestScore
        engine.reset(previousBestScore = currentBest)
        _uiState.update {
            it.copy(
                screen = GameScreen.PLAYING,
                hud = engine.snapshot(),
                showKitesSheet = false,
                showSettingsSheet = false,
                showDragHint = true,
            )
        }
    }

    fun pauseGame() {
        if (_uiState.value.screen == GameScreen.PLAYING) {
            _uiState.update { it.copy(screen = GameScreen.PAUSED) }
        }
    }

    fun resumeGame() {
        if (_uiState.value.screen == GameScreen.PAUSED) {
            _uiState.update { it.copy(screen = GameScreen.PLAYING) }
        }
    }

    fun returnToMenu() {
        _uiState.update {
            it.copy(
                screen = GameScreen.MENU,
                showKitesSheet = false,
                showSettingsSheet = false,
            )
        }
    }

    fun dismissDragHint() {
        if (_uiState.value.showDragHint) {
            _uiState.update { it.copy(showDragHint = false) }
        }
    }

    fun onHorizontalDrag(deltaNormalizedX: Float) {
        if (_uiState.value.screen != GameScreen.PLAYING) return
        dismissDragHint()
        engine.moveTargetXBy(deltaNormalizedX)
    }

    fun onBoostTriggered() {
        if (_uiState.value.screen != GameScreen.PLAYING) return
        engine.triggerGust(::handleGameEvent)
        _uiState.update { it.copy(hud = engine.snapshot()) }
    }

    fun onFrameTick(dtSeconds: Float) {
        if (_uiState.value.screen != GameScreen.PLAYING) return
        engine.update(dtSeconds, ::handleGameEvent)
        _uiState.update { it.copy(hud = engine.snapshot()) }
    }

    private fun handleGameEvent(event: GameEvent) {
        val hapticsOn = _uiState.value.stats.hapticsEnabled
        when (event) {
            is GameEvent.StarPicked -> {
                soundSynth.playStar(event.combo)
                if (hapticsOn) _hapticEvents.tryEmit(HapticCue.LIGHT)
            }

            GameEvent.OrbPicked -> {
                soundSynth.playOrb()
                if (hapticsOn) _hapticEvents.tryEmit(HapticCue.LIGHT)
            }

            GameEvent.PowerUpPicked -> {
                soundSynth.playPowerUp()
                if (hapticsOn) _hapticEvents.tryEmit(HapticCue.HEAVY)
            }

            GameEvent.BoostStarted -> {
                soundSynth.playBoost()
                if (hapticsOn) _hapticEvents.tryEmit(HapticCue.HEAVY)
            }

            GameEvent.NearMiss -> {
                soundSynth.playNearMiss()
            }

            GameEvent.ShieldBroken -> {
                soundSynth.playShieldPop()
                if (hapticsOn) _hapticEvents.tryEmit(HapticCue.HEAVY)
            }

            GameEvent.HazardSliced -> {
                soundSynth.playSlice()
                if (hapticsOn) _hapticEvents.tryEmit(HapticCue.LIGHT)
            }

            GameEvent.HitTaken -> {
                soundSynth.playHit()
                if (hapticsOn) _hapticEvents.tryEmit(HapticCue.HEAVY)
            }

            GameEvent.GameOver -> {
                soundSynth.playGameOver()
                if (hapticsOn) _hapticEvents.tryEmit(HapticCue.HEAVY)
                val finalSnap = engine.snapshot()
                _uiState.update {
                    it.copy(
                        screen = GameScreen.GAME_OVER,
                        hud = finalSnap,
                    )
                }
                viewModelScope.launch {
                    prefsRepo.recordGameResult(
                        score = finalSnap.score,
                        starsCollected = finalSnap.starsCollected,
                    )
                }
            }
        }
    }

    fun openKitesSheet() {
        _uiState.update { it.copy(showKitesSheet = true) }
    }

    fun closeKitesSheet() {
        _uiState.update { it.copy(showKitesSheet = false) }
    }

    fun openSettingsSheet() {
        _uiState.update { it.copy(showSettingsSheet = true) }
    }

    fun closeSettingsSheet() {
        _uiState.update { it.copy(showSettingsSheet = false) }
    }

    fun selectKite(skin: KiteSkin) {
        if (_uiState.value.stats.bestScore >= skin.unlockBestScore) {
            viewModelScope.launch {
                prefsRepo.selectKite(skin.id)
            }
            soundSynth.playStar(3)
        }
    }

    fun toggleSound() {
        val next = !_uiState.value.stats.soundEnabled
        soundSynth.enabled = next
        viewModelScope.launch {
            prefsRepo.setSoundEnabled(next)
        }
    }

    fun toggleHaptics() {
        val next = !_uiState.value.stats.hapticsEnabled
        viewModelScope.launch {
            prefsRepo.setHapticsEnabled(next)
        }
    }
}
