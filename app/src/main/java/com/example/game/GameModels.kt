package com.example.game

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class GameScreen {
    MENU,
    PLAYING,
    PAUSED,
    GAME_OVER,
}

enum class SkyPhase(
    @StringRes val labelRes: Int,
) {
    MORNING(R.string.phase_morning),
    NOON(R.string.phase_noon),
    DUSK(R.string.phase_dusk),
    NIGHT(R.string.phase_night),
}

enum class EntityKind {
    STAR,
    GUST_ORB,
    SHIELD_LANTERN,
    MAGNET_CHARKHI,
    STORM_CLOUD,
    SKY_BIRD,
    RIVAL_KITE,
}

data class GameEntity(
    val id: Int,
    val kind: EntityKind,
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 1f,
    val radius: Float,
    val baseX: Float = x,
    val phaseOffset: Float = 0f,
    val colorIndex: Int = 0,
    var collected: Boolean = false,
    var nearMissed: Boolean = false,
)

data class CloudLayerItem(
    var x: Float,
    var y: Float,
    val scale: Float,
    val speedFactor: Float,
    val alpha: Float,
)

data class AmbientStar(
    val x: Float,
    val y: Float,
    val radius: Float,
    val twinkleOffset: Float,
)

data class AmbientLantern(
    var x: Float,
    var y: Float,
    val speedFactor: Float,
    val scale: Float,
    val swayOffset: Float,
)

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    val maxLife: Float,
    val size: Float,
    val color: Color,
)

data class FloatingPopup(
    val id: Int,
    var x: Float,
    var y: Float,
    val text: String,
    val color: Color,
    var life: Float,
    val maxLife: Float = 0.85f,
)

data class TailPoint(var x: Float, var y: Float)

data class HudSnapshot(
    val score: Int = 0,
    val altitudeMeters: Int = 0,
    val starsCollected: Int = 0,
    val lives: Int = 3,
    val maxLives: Int = 3,
    val combo: Int = 0,
    val gustCharge: Float = 0f,
    val isGustActive: Boolean = false,
    val shieldActive: Boolean = false,
    val magnetTimeLeft: Float = 0f,
    val skyPhase: SkyPhase = SkyPhase.MORNING,
    val isNewRecord: Boolean = false,
)

sealed interface GameEvent {
    data class StarPicked(val combo: Int) : GameEvent
    data object OrbPicked : GameEvent
    data object PowerUpPicked : GameEvent
    data object BoostStarted : GameEvent
    data object NearMiss : GameEvent
    data object ShieldBroken : GameEvent
    data object HazardSliced : GameEvent
    data object HitTaken : GameEvent
    data object GameOver : GameEvent
}
