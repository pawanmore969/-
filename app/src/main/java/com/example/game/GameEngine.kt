package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CoralRose
import com.example.ui.theme.HeartRed
import com.example.ui.theme.MagnetViolet
import com.example.ui.theme.MarigoldGlow
import com.example.ui.theme.PeacockTeal
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.ShieldCyan
import com.example.ui.theme.SoftGold
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

class GameEngine {
    // Player kite normalized position
    var kiteX: Float = 0.5f
        private set
    var kiteY: Float = 0.66f
        private set
    var targetKiteX: Float = 0.5f
    var kiteVx: Float = 0f
        private set
    var kiteTiltDeg: Float = 0f
        private set

    // World progress
    var elapsedTime: Float = 0f
        private set
    var altitudeMeters: Float = 0f
        private set
    var score: Int = 0
        private set
    var starsCollected: Int = 0
        private set
    var lives: Int = 3
        private set
    val maxLives: Int = 3
    var combo: Int = 0
        private set
    private var comboTimer: Float = 0f

    // Power-ups & statuses
    var gustCharge: Float = 0.5f
        private set
    var gustTimer: Float = 0f
        private set
    var shieldActive: Boolean = false
        private set
    var magnetTimer: Float = 0f
        private set
    var invulnerableTimer: Float = 0f
        private set
    var shakeTimer: Float = 0f
        private set
    var shakeMagnitude: Float = 0f
        private set

    // Spawn timers
    private var nextId = 1
    private var starSpawnTimer = 0.5f
    private var hazardSpawnTimer = 1.6f
    private var orbSpawnTimer = 3.2f
    private var powerUpSpawnTimer = 9.0f
    private var baselineBestScore = 0
    private var gameOverFired = false

    // Render lists
    val entities = ArrayList<GameEntity>(40)
    val particles = ArrayList<Particle>(120)
    val popups = ArrayList<FloatingPopup>(20)
    val clouds = ArrayList<CloudLayerItem>(10)
    val ambientStars = ArrayList<AmbientStar>(42)
    val ambientLanterns = ArrayList<AmbientLantern>(7)
    val tailPoints = ArrayList<TailPoint>(9)

    init {
        initAtmosphere()
        resetTail()
    }

    private fun initAtmosphere() {
        clouds.clear()
        val rng = Random(42)
        repeat(8) { i ->
            clouds.add(
                CloudLayerItem(
                    x = rng.nextFloat(),
                    y = i / 8f,
                    scale = 0.65f + rng.nextFloat() * 0.85f,
                    speedFactor = 0.25f + rng.nextFloat() * 0.4f,
                    alpha = 0.16f + rng.nextFloat() * 0.22f,
                )
            )
        }
        ambientStars.clear()
        repeat(42) {
            ambientStars.add(
                AmbientStar(
                    x = rng.nextFloat(),
                    y = rng.nextFloat() * 0.92f,
                    radius = 1.1f + rng.nextFloat() * 2.2f,
                    twinkleOffset = rng.nextFloat() * (2f * PI.toFloat()),
                )
            )
        }
        ambientLanterns.clear()
        repeat(6) { i ->
            ambientLanterns.add(
                AmbientLantern(
                    x = 0.08f + rng.nextFloat() * 0.84f,
                    y = i / 6f,
                    speedFactor = 0.16f + rng.nextFloat() * 0.18f,
                    scale = 0.55f + rng.nextFloat() * 0.65f,
                    swayOffset = rng.nextFloat() * (2f * PI.toFloat()),
                )
            )
        }
    }

    private fun resetTail() {
        tailPoints.clear()
        repeat(9) { i ->
            tailPoints.add(TailPoint(kiteX, kiteY + 0.045f + i * 0.017f))
        }
    }

    fun reset(previousBestScore: Int) {
        baselineBestScore = previousBestScore
        kiteX = 0.5f
        kiteY = 0.66f
        targetKiteX = 0.5f
        kiteVx = 0f
        kiteTiltDeg = 0f
        elapsedTime = 0f
        altitudeMeters = 0f
        score = 0
        starsCollected = 0
        lives = maxLives
        combo = 0
        comboTimer = 0f
        gustCharge = 0.5f
        gustTimer = 0f
        shieldActive = false
        magnetTimer = 0f
        invulnerableTimer = 0f
        shakeTimer = 0f
        shakeMagnitude = 0f
        gameOverFired = false

        starSpawnTimer = 0.45f
        hazardSpawnTimer = 1.55f
        orbSpawnTimer = 3.0f
        powerUpSpawnTimer = 8.5f

        entities.clear()
        particles.clear()
        popups.clear()
        resetTail()

        // Welcome star arc so the sky feels immediately rewarding
        spawnStarArc(startY = -0.05f, count = 4)
    }

    fun moveTargetXBy(deltaNormalizedX: Float) {
        targetKiteX = (targetKiteX + deltaNormalizedX).coerceIn(0.08f, 0.92f)
    }

    fun setTargetX(normalizedX: Float) {
        targetKiteX = normalizedX.coerceIn(0.08f, 0.92f)
    }

    fun triggerGust(onEvent: (GameEvent) -> Unit): Boolean {
        if (gustCharge < 1f || gustTimer > 0f || lives <= 0) return false
        gustCharge = 0f
        gustTimer = 2.4f
        invulnerableTimer = maxOf(invulnerableTimer, 2.7f)
        shakeTimer = 0.18f
        shakeMagnitude = 0.008f
        spawnBurst(kiteX, kiteY, SoftGold, count = 20, speed = 0.5f)
        spawnBurst(kiteX, kiteY, PeacockTeal, count = 12, speed = 0.4f)
        addPopup(kiteX, kiteY - 0.08f, "हवा का झोंका!", SoftGold)
        onEvent(GameEvent.BoostStarted)
        return true
    }

    fun currentSkyPhase(): SkyPhase {
        val cycle = ((altitudeMeters / 360f).toInt()) % SkyPhase.entries.size
        return SkyPhase.entries[cycle]
    }

    fun phaseBlendProgress(): Float {
        return (altitudeMeters % 360f) / 360f
    }

    fun update(dtRaw: Float, onEvent: (GameEvent) -> Unit) {
        val dt = dtRaw.coerceIn(0.001f, 0.05f)
        if (lives <= 0) {
            updateParticles(dt)
            updatePopups(dt)
            return
        }

        elapsedTime += dt

        // Difficulty ramps smoothly with altitude
        val difficulty = (altitudeMeters / 900f).coerceIn(0f, 1.35f)
        val isGusting = gustTimer > 0f
        val baseScrollSpeed = 0.25f + difficulty * 0.15f
        val scrollSpeed = if (isGusting) baseScrollSpeed * 2.25f else baseScrollSpeed

        // Altitude & trickle score
        altitudeMeters += scrollSpeed * dt * 52f
        if (isGusting) {
            gustTimer = (gustTimer - dt).coerceAtLeast(0f)
            if (Random.nextFloat() < 0.7f) {
                particles.add(
                    Particle(
                        x = kiteX + (Random.nextFloat() - 0.5f) * 0.09f,
                        y = kiteY + 0.02f,
                        vx = (Random.nextFloat() - 0.5f) * 0.08f,
                        vy = 0.35f + Random.nextFloat() * 0.25f,
                        life = 0.35f,
                        maxLife = 0.35f,
                        size = 4f + Random.nextFloat() * 5f,
                        color = if (Random.nextBoolean()) SoftGold else PeacockTeal,
                    )
                )
            }
        }
        if (magnetTimer > 0f) magnetTimer = (magnetTimer - dt).coerceAtLeast(0f)
        if (invulnerableTimer > 0f) invulnerableTimer = (invulnerableTimer - dt).coerceAtLeast(0f)
        if (shakeTimer > 0f) shakeTimer = (shakeTimer - dt).coerceAtLeast(0f)
        if (comboTimer > 0f) {
            comboTimer -= dt
            if (comboTimer <= 0f) combo = 0
        }

        // Smooth kite horizontal spring steering
        val prevX = kiteX
        val stiffness = if (isGusting) 18f else 14f
        kiteX += (targetKiteX - kiteX) * (1f - kotlin.math.exp(-stiffness * dt))
        kiteX = kiteX.coerceIn(0.08f, 0.92f)
        kiteVx = (kiteX - prevX) / dt
        val desiredTilt = (kiteVx * 24f).coerceIn(-30f, 30f) + sin(elapsedTime * 3.1f) * 2.5f
        kiteTiltDeg += (desiredTilt - kiteTiltDeg) * (1f - kotlin.math.exp(-12f * dt))

        // Gentle bobbing vertical float
        val boostLift = if (isGusting) -0.055f else 0f
        val desiredY = 0.66f + boostLift + sin(elapsedTime * 2.6f) * 0.012f
        kiteY += (desiredY - kiteY) * (1f - kotlin.math.exp(-8f * dt))

        updateTail(dt, scrollSpeed)
        updateAtmosphere(dt, scrollSpeed)
        updateSpawners(dt, difficulty)
        updateEntities(dt, scrollSpeed, isGusting, onEvent)
        updateParticles(dt)
        updatePopups(dt)
    }

    private fun updateTail(dt: Float, scrollSpeed: Float) {
        if (tailPoints.isEmpty()) return
        val rad = Math.toRadians(kiteTiltDeg.toDouble())
        val anchorX = kiteX - (sin(rad) * 0.052).toFloat()
        val anchorY = kiteY + (cos(rad) * 0.052).toFloat()
        tailPoints[0].x = anchorX
        tailPoints[0].y = anchorY

        val segLen = 0.0185f
        for (i in 1 until tailPoints.size) {
            val prev = tailPoints[i - 1]
            val cur = tailPoints[i]
            // Subtle wind flutter pushing down and swaying sideways
            cur.x += sin(elapsedTime * 7.5f - i * 0.85f) * 0.0022f
            cur.y += scrollSpeed * dt * 0.16f
            val dx = cur.x - prev.x
            val dy = cur.y - prev.y
            val dist = hypot(dx, dy).coerceAtLeast(0.0001f)
            cur.x = prev.x + (dx / dist) * segLen
            cur.y = prev.y + (dy / dist) * segLen
        }
    }

    private fun updateAtmosphere(dt: Float, scrollSpeed: Float) {
        for (cloud in clouds) {
            cloud.y += scrollSpeed * cloud.speedFactor * dt
            cloud.x += sin(elapsedTime * 0.25f + cloud.scale * 4f) * dt * 0.006f
            if (cloud.y > 1.15f) {
                cloud.y = -0.14f
                cloud.x = Random.nextFloat()
            }
        }
        for (lantern in ambientLanterns) {
            lantern.y += scrollSpeed * lantern.speedFactor * dt * 0.72f
            lantern.x += sin(elapsedTime * 0.8f + lantern.swayOffset) * dt * 0.008f
            if (lantern.y > 1.1f) {
                lantern.y = -0.08f
                lantern.x = 0.08f + Random.nextFloat() * 0.84f
            }
        }
    }

    private fun updateSpawners(dt: Float, difficulty: Float) {
        starSpawnTimer -= dt
        if (starSpawnTimer <= 0f) {
            val roll = Random.nextFloat()
            if (roll < 0.55f) {
                spawnStarArc(startY = -0.06f, count = 3 + Random.nextInt(3))
                starSpawnTimer = (2.2f - difficulty * 0.45f).coerceAtLeast(1.3f)
            } else {
                spawnStarLine(startY = -0.06f, count = 3)
                starSpawnTimer = (1.85f - difficulty * 0.4f).coerceAtLeast(1.1f)
            }
        }

        hazardSpawnTimer -= dt
        if (hazardSpawnTimer <= 0f) {
            val roll = Random.nextFloat()
            when {
                roll < 0.40f -> spawnStormCloud()
                roll < 0.72f -> spawnSkyBird(difficulty)
                else -> spawnRivalKite(difficulty)
            }
            // Occasionally pair a second hazard at higher altitudes
            if (difficulty > 0.35f && Random.nextFloat() < difficulty * 0.38f) {
                if (Random.nextBoolean()) spawnStormCloud() else spawnRivalKite(difficulty)
            }
            hazardSpawnTimer = (1.85f - difficulty * 0.68f).coerceAtLeast(0.78f)
        }

        orbSpawnTimer -= dt
        if (orbSpawnTimer <= 0f) {
            entities.add(
                GameEntity(
                    id = nextId++,
                    kind = EntityKind.GUST_ORB,
                    x = 0.14f + Random.nextFloat() * 0.72f,
                    y = -0.06f,
                    vy = 0.92f,
                    radius = 0.042f,
                    phaseOffset = Random.nextFloat() * 6.28f,
                )
            )
            orbSpawnTimer = 3.8f + Random.nextFloat() * 2.1f
        }

        powerUpSpawnTimer -= dt
        if (powerUpSpawnTimer <= 0f) {
            val kind = if (!shieldActive && Random.nextFloat() < 0.55f) {
                EntityKind.SHIELD_LANTERN
            } else {
                EntityKind.MAGNET_CHARKHI
            }
            entities.add(
                GameEntity(
                    id = nextId++,
                    kind = kind,
                    x = 0.18f + Random.nextFloat() * 0.64f,
                    y = -0.07f,
                    vy = 0.85f,
                    radius = 0.048f,
                    phaseOffset = Random.nextFloat() * 6.28f,
                )
            )
            powerUpSpawnTimer = 10.5f + Random.nextFloat() * 5.0f
        }
    }

    private fun spawnStarArc(startY: Float, count: Int) {
        val centerX = 0.2f + Random.nextFloat() * 0.6f
        val dir = if (Random.nextBoolean()) 1f else -1f
        for (i in 0 until count) {
            val t = i.toFloat() / (count - 1).coerceAtLeast(1)
            val x = (centerX + dir * (t - 0.5f) * 0.34f).coerceIn(0.12f, 0.88f)
            val y = startY - i * 0.068f - sin(t * PI.toFloat()) * 0.02f
            entities.add(
                GameEntity(
                    id = nextId++,
                    kind = EntityKind.STAR,
                    x = x,
                    y = y,
                    vy = 1f,
                    radius = 0.036f,
                    phaseOffset = i * 0.7f,
                )
            )
        }
    }

    private fun spawnStarLine(startY: Float, count: Int) {
        val laneX = 0.14f + Random.nextFloat() * 0.72f
        for (i in 0 until count) {
            entities.add(
                GameEntity(
                    id = nextId++,
                    kind = EntityKind.STAR,
                    x = laneX,
                    y = startY - i * 0.072f,
                    vy = 1f,
                    radius = 0.036f,
                    phaseOffset = i * 0.5f,
                )
            )
        }
    }

    private fun spawnStormCloud() {
        val x = 0.15f + Random.nextFloat() * 0.70f
        entities.add(
            GameEntity(
                id = nextId++,
                kind = EntityKind.STORM_CLOUD,
                x = x,
                y = -0.1f,
                vy = 0.88f,
                radius = 0.075f,
                baseX = x,
                phaseOffset = Random.nextFloat() * 6.28f,
            )
        )
    }

    private fun spawnSkyBird(difficulty: Float) {
        val fromLeft = Random.nextBoolean()
        val x = if (fromLeft) -0.06f else 1.06f
        val vx = (if (fromLeft) 1f else -1f) * (0.20f + difficulty * 0.10f)
        entities.add(
            GameEntity(
                id = nextId++,
                kind = EntityKind.SKY_BIRD,
                x = x,
                y = 0.06f + Random.nextFloat() * 0.30f,
                vx = vx,
                vy = 0.58f,
                radius = 0.044f,
                phaseOffset = Random.nextFloat() * 6.28f,
            )
        )
    }

    private fun spawnRivalKite(difficulty: Float) {
        val x = 0.18f + Random.nextFloat() * 0.64f
        entities.add(
            GameEntity(
                id = nextId++,
                kind = EntityKind.RIVAL_KITE,
                x = x,
                y = -0.09f,
                vy = 0.96f + difficulty * 0.14f,
                radius = 0.052f,
                baseX = x,
                phaseOffset = Random.nextFloat() * 6.28f,
                colorIndex = Random.nextInt(3),
            )
        )
    }

    private fun updateEntities(
        dt: Float,
        scrollSpeed: Float,
        isGusting: Boolean,
        onEvent: (GameEvent) -> Unit,
    ) {
        val magnetActive = magnetTimer > 0f || isGusting
        val kiteHitRadius = 0.046f

        val iter = entities.iterator()
        while (iter.hasNext()) {
            val e = iter.next()
            e.y += scrollSpeed * e.vy * dt

            when (e.kind) {
                EntityKind.SKY_BIRD -> {
                    e.x += e.vx * dt
                    e.y += sin(elapsedTime * 6f + e.phaseOffset) * dt * 0.025f
                }

                EntityKind.RIVAL_KITE -> {
                    e.x = (e.baseX + sin(elapsedTime * 2.2f + e.phaseOffset) * 0.12f)
                        .coerceIn(0.1f, 0.9f)
                }

                EntityKind.STORM_CLOUD -> {
                    e.x = (e.baseX + sin(elapsedTime * 0.9f + e.phaseOffset) * 0.03f)
                        .coerceIn(0.12f, 0.88f)
                }

                EntityKind.STAR, EntityKind.GUST_ORB -> {
                    if (magnetActive) {
                        val dx = kiteX - e.x
                        val dy = kiteY - e.y
                        val dist = hypot(dx, dy)
                        val pullRange = if (isGusting) 0.42f else 0.34f
                        if (dist < pullRange && dist > 0.001f) {
                            val pullSpeed = 0.95f * dt
                            e.x += (dx / dist) * pullSpeed
                            e.y += (dy / dist) * pullSpeed
                        }
                    }
                }

                else -> Unit
            }

            if (e.y > 1.18f || e.x < -0.22f || e.x > 1.22f) {
                iter.remove()
                continue
            }

            val isCollectible = e.kind == EntityKind.STAR ||
                e.kind == EntityKind.GUST_ORB ||
                e.kind == EntityKind.SHIELD_LANTERN ||
                e.kind == EntityKind.MAGNET_CHARKHI

            // Account roughly for portrait aspect ratio when checking collisions
            val dx = (e.x - kiteX) * 0.72f
            val dy = e.y - kiteY
            val dist = hypot(dx, dy)

            if (isCollectible) {
                val collectDist = kiteHitRadius + e.radius
                if (dist < collectDist) {
                    handleCollect(e, onEvent)
                    iter.remove()
                }
            } else {
                // Hazard collision
                val hitDist = (kiteHitRadius * 0.82f) + (e.radius * 0.74f)
                if (dist < hitDist) {
                    if (isGusting) {
                        // Slice through hazard during Gust Dash!
                        score += 15
                        spawnBurst(e.x, e.y, SoftGold, count = 14, speed = 0.45f)
                        addPopup(e.x, e.y, "+15", SoftGold)
                        onEvent(GameEvent.HazardSliced)
                        iter.remove()
                    } else if (invulnerableTimer <= 0f) {
                        handleHazardHit(e, onEvent)
                        iter.remove()
                    }
                } else if (!e.nearMissed && e.y > kiteY + 0.02f && dist < hitDist + 0.095f && invulnerableTimer <= 0f) {
                    e.nearMissed = true
                    score += 5
                    addPopup(kiteX, kiteY - 0.08f, "+5 करीब!", PeacockTeal)
                    onEvent(GameEvent.NearMiss)
                }
            }
        }
    }

    private fun handleCollect(e: GameEntity, onEvent: (GameEvent) -> Unit) {
        when (e.kind) {
            EntityKind.STAR -> {
                starsCollected++
                combo = (combo + 1).coerceAtMost(5)
                comboTimer = 2.8f
                val points = 10 * combo
                score += points
                gustCharge = (gustCharge + 0.06f).coerceAtMost(1f)
                spawnBurst(e.x, e.y, MarigoldGlow, count = 9, speed = 0.32f)
                val label = if (combo >= 2) "+$points x$combo" else "+$points"
                addPopup(e.x, e.y, label, if (combo >= 3) SoftGold else Color.White)
                onEvent(GameEvent.StarPicked(combo))
            }

            EntityKind.GUST_ORB -> {
                gustCharge = (gustCharge + 0.28f).coerceAtMost(1f)
                score += 15
                spawnBurst(e.x, e.y, PeacockTeal, count = 12, speed = 0.35f)
                addPopup(e.x, e.y, "+15", PeacockTeal)
                onEvent(GameEvent.OrbPicked)
            }

            EntityKind.SHIELD_LANTERN -> {
                shieldActive = true
                score += 20
                spawnBurst(e.x, e.y, ShieldCyan, count = 16, speed = 0.4f)
                addPopup(e.x, e.y, "सुरक्षा कवच!", ShieldCyan)
                onEvent(GameEvent.PowerUpPicked)
            }

            EntityKind.MAGNET_CHARKHI -> {
                magnetTimer = 6.5f
                score += 20
                spawnBurst(e.x, e.y, MagnetViolet, count = 16, speed = 0.4f)
                addPopup(e.x, e.y, "चुंबक!", MagnetViolet)
                onEvent(GameEvent.PowerUpPicked)
            }

            else -> Unit
        }
    }

    private fun handleHazardHit(e: GameEntity, onEvent: (GameEvent) -> Unit) {
        if (shieldActive) {
            shieldActive = false
            invulnerableTimer = 1.4f
            shakeTimer = 0.22f
            shakeMagnitude = 0.011f
            spawnBurst(kiteX, kiteY, ShieldCyan, count = 20, speed = 0.46f)
            addPopup(kiteX, kiteY - 0.07f, "बच गए!", ShieldCyan)
            onEvent(GameEvent.ShieldBroken)
            return
        }

        lives = (lives - 1).coerceAtLeast(0)
        combo = 0
        comboTimer = 0f
        invulnerableTimer = 1.85f
        shakeTimer = 0.32f
        shakeMagnitude = 0.018f
        spawnBurst(e.x, e.y, HeartRed, count = 18, speed = 0.45f)
        spawnBurst(kiteX, kiteY, SaffronPrimary, count = 14, speed = 0.38f)

        if (lives <= 0 && !gameOverFired) {
            gameOverFired = true
            onEvent(GameEvent.GameOver)
        } else {
            addPopup(kiteX, kiteY - 0.08f, "ध्यान से!", CoralRose)
            onEvent(GameEvent.HitTaken)
        }
    }

    private fun spawnBurst(x: Float, y: Float, color: Color, count: Int, speed: Float) {
        repeat(count) {
            val angle = Random.nextFloat() * 2f * PI.toFloat()
            val spd = speed * (0.4f + Random.nextFloat() * 0.8f)
            val life = 0.32f + Random.nextFloat() * 0.35f
            particles.add(
                Particle(
                    x = x,
                    y = y,
                    vx = cos(angle) * spd * 0.75f,
                    vy = sin(angle) * spd,
                    life = life,
                    maxLife = life,
                    size = 4f + Random.nextFloat() * 7f,
                    color = color,
                )
            )
        }
    }

    private fun addPopup(x: Float, y: Float, text: String, color: Color) {
        popups.add(
            FloatingPopup(
                id = nextId++,
                x = x.coerceIn(0.14f, 0.86f),
                y = y.coerceIn(0.15f, 0.85f),
                text = text,
                color = color,
                life = 0.85f,
            )
        )
    }

    private fun updateParticles(dt: Float) {
        val iter = particles.iterator()
        while (iter.hasNext()) {
            val p = iter.next()
            p.life -= dt
            if (p.life <= 0f) {
                iter.remove()
            } else {
                p.x += p.vx * dt
                p.y += p.vy * dt
                p.vy += 0.35f * dt
            }
        }
    }

    private fun updatePopups(dt: Float) {
        val iter = popups.iterator()
        while (iter.hasNext()) {
            val pop = iter.next()
            pop.life -= dt
            if (pop.life <= 0f) {
                iter.remove()
            } else {
                pop.y -= 0.11f * dt
            }
        }
    }

    fun snapshot(): HudSnapshot {
        return HudSnapshot(
            score = score,
            altitudeMeters = altitudeMeters.toInt(),
            starsCollected = starsCollected,
            lives = lives,
            maxLives = maxLives,
            combo = combo,
            gustCharge = gustCharge,
            isGustActive = gustTimer > 0f,
            shieldActive = shieldActive,
            magnetTimeLeft = magnetTimer,
            skyPhase = currentSkyPhase(),
            isNewRecord = score > baselineBestScore && score > 0,
        )
    }
}
