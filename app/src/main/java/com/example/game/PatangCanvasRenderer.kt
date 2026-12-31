package com.example.game

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.example.ui.theme.DuskBottom
import com.example.ui.theme.DuskMid
import com.example.ui.theme.DuskTop
import com.example.ui.theme.LightningYellow
import com.example.ui.theme.MagnetViolet
import com.example.ui.theme.MarigoldGlow
import com.example.ui.theme.MorningBottom
import com.example.ui.theme.MorningMid
import com.example.ui.theme.MorningTop
import com.example.ui.theme.NightBottom
import com.example.ui.theme.NightMid
import com.example.ui.theme.NightTop
import com.example.ui.theme.NoonBottom
import com.example.ui.theme.NoonMid
import com.example.ui.theme.NoonTop
import com.example.ui.theme.PeacockTeal
import com.example.ui.theme.ShieldCyan
import com.example.ui.theme.SoftGold
import com.example.ui.theme.StormDark
import com.example.ui.theme.StormSlate
import com.example.ui.theme.WarmCream
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun PatangGameCanvas(
    engine: GameEngine,
    selectedSkin: KiteSkin,
    frameTick: Long,
    modifier: Modifier = Modifier,
) {
    val popupPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }

    Canvas(modifier = modifier) {
        // Touch frameTick so Compose redraws on every animation frame
        val unusedTick = frameTick
        if (unusedTick < 0L) return@Canvas

        val w = size.width
        val h = size.height
        val t = engine.elapsedTime

        // 1. Dynamic Sky Gradient
        val (topColor, midColor, botColor) = interpolatedSkyColors(
            phase = engine.currentSkyPhase(),
            blend = engine.phaseBlendProgress(),
        )
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to topColor,
                    0.52f to midColor,
                    1.0f to botColor,
                )
            )
        )

        // Screen shake offset on impacts / gust start
        val shakeX = if (engine.shakeTimer > 0f) {
            (Random.nextFloat() - 0.5f) * 2f * engine.shakeMagnitude * w
        } else 0f
        val shakeY = if (engine.shakeTimer > 0f) {
            (Random.nextFloat() - 0.5f) * 2f * engine.shakeMagnitude * h
        } else 0f

        // 2. Twinkling Stars in Dusk & Night
        val starVisibility = when (engine.currentSkyPhase()) {
            SkyPhase.MORNING -> 0.12f
            SkyPhase.NOON -> 0.0f
            SkyPhase.DUSK -> 0.55f
            SkyPhase.NIGHT -> 1.0f
        }
        if (starVisibility > 0.01f) {
            for (s in engine.ambientStars) {
                val twinkle = 0.5f + 0.5f * sin(t * 2.4f + s.twinkleOffset)
                drawCircle(
                    color = WarmCream.copy(alpha = starVisibility * (0.3f + 0.7f * twinkle)),
                    radius = s.radius * density * 0.65f,
                    center = Offset(s.x * w, s.y * h),
                )
            }
        }

        // 3. Celestial Body (Sun or Crescent Moon)
        drawCelestialBody(engine.currentSkyPhase(), w, h, t)

        // 4. Parallax Clouds
        for (cloud in engine.clouds) {
            drawSoftCloud(
                center = Offset(cloud.x * w + shakeX * 0.3f, cloud.y * h),
                scale = cloud.scale * (w / 420f),
                color = WarmCream.copy(alpha = cloud.alpha),
            )
        }

        // 5. Floating Warm Sky Lanterns (Kandil)
        val lanternAlpha = if (engine.currentSkyPhase() == SkyPhase.NOON) 0.22f else 0.72f
        for (lantern in engine.ambientLanterns) {
            drawAmbientLantern(
                center = Offset(lantern.x * w, lantern.y * h),
                scale = lantern.scale * (w / 420f),
                alpha = lanternAlpha,
                flicker = 0.85f + 0.15f * sin(t * 5f + lantern.swayOffset),
            )
        }

        // 6. Launch Rooftop Silhouette (glides down off screen smoothly)
        if (engine.altitudeMeters < 150f) {
            val rooftopOffsetY = h * 0.90f + (engine.altitudeMeters / 150f) * h * 0.28f
            drawHeritageRooftops(w, h, rooftopOffsetY)
        }

        // 7. Entities (collectibles & hazards)
        for (entity in engine.entities) {
            val pos = Offset(entity.x * w + shakeX, entity.y * h + shakeY)
            when (entity.kind) {
                EntityKind.STAR -> drawStarCollectible(pos, entity.radius * w, t + entity.phaseOffset)
                EntityKind.GUST_ORB -> drawGustOrb(pos, entity.radius * w, t + entity.phaseOffset)
                EntityKind.SHIELD_LANTERN -> drawShieldLantern(pos, entity.radius * w, t + entity.phaseOffset)
                EntityKind.MAGNET_CHARKHI -> drawMagnetCharkhi(pos, entity.radius * w, t + entity.phaseOffset)
                EntityKind.STORM_CLOUD -> drawStormCloud(pos, entity.radius * w, t + entity.phaseOffset)
                EntityKind.SKY_BIRD -> drawSkyBird(pos, entity.radius * w, entity.vx >= 0f, t + entity.phaseOffset)
                EntityKind.RIVAL_KITE -> drawRivalKite(pos, entity.radius * w, entity.colorIndex, t + entity.phaseOffset)
            }
        }

        // 8. Player Kite String (Manjha) curving down to bottom center anchor
        val kitePos = Offset(engine.kiteX * w + shakeX, engine.kiteY * h + shakeY)
        drawManjhaString(
            kitePos = kitePos,
            w = w,
            h = h,
            sway = sin(t * 3.2f) * 18f,
        )

        // 9. Flowing Cloth Kite Tail (Pooch)
        drawKiteTail(engine.tailPoints, w, h, selectedSkin.ribbonColor, shakeX, shakeY)

        // 10. Player Kite + Active Aura
        val blinkVisible = engine.invulnerableTimer <= 0f ||
            engine.gustTimer > 0f ||
            ((engine.invulnerableTimer * 14f).toInt() % 2 == 0)

        if (blinkVisible) {
            val kiteRadius = w * 0.088f
            if (engine.gustTimer > 0f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SoftGold.copy(alpha = 0.55f),
                            PeacockTeal.copy(alpha = 0.25f),
                            Color.Transparent,
                        ),
                        center = kitePos,
                        radius = kiteRadius * 2.15f,
                    ),
                    radius = kiteRadius * 2.15f,
                    center = kitePos,
                )
            }
            if (engine.magnetTimer > 0f) {
                val pulse = 1.35f + 0.14f * sin(t * 8f)
                drawCircle(
                    color = MagnetViolet.copy(alpha = 0.42f),
                    radius = kiteRadius * pulse,
                    center = kitePos,
                    style = Stroke(width = 3.5f * density),
                )
            }
            if (engine.shieldActive) {
                val pulse = 1.25f + 0.08f * sin(t * 5f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ShieldCyan.copy(alpha = 0.08f),
                            ShieldCyan.copy(alpha = 0.38f),
                        ),
                        center = kitePos,
                        radius = kiteRadius * pulse,
                    ),
                    radius = kiteRadius * pulse,
                    center = kitePos,
                )
                drawCircle(
                    color = ShieldCyan.copy(alpha = 0.85f),
                    radius = kiteRadius * pulse,
                    center = kitePos,
                    style = Stroke(width = 2.6f * density),
                )
            }

            drawPatangKite(
                center = kitePos,
                radius = kiteRadius,
                tiltDeg = engine.kiteTiltDeg,
                skin = selectedSkin,
            )
        }

        // 11. Burst Particles
        for (p in engine.particles) {
            val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
            drawCircle(
                color = p.color.copy(alpha = alpha),
                radius = p.size * (0.4f + 0.6f * alpha) * (w / 420f),
                center = Offset(p.x * w + shakeX, p.y * h + shakeY),
            )
        }

        // 12. Floating Score Popups
        popupPaint.textSize = w * 0.048f
        for (pop in engine.popups) {
            val alpha = ((pop.life / pop.maxLife).coerceIn(0f, 1f) * 255).toInt()
            val px = pop.x * w
            val py = pop.y * h
            // Shadow
            popupPaint.color = Color.Black.copy(alpha = (alpha / 255f) * 0.65f).toArgb()
            drawContext.canvas.nativeCanvas.drawText(pop.text, px + 2f, py + 3f, popupPaint)
            // Foreground
            popupPaint.color = pop.color.copy(alpha = alpha / 255f).toArgb()
            drawContext.canvas.nativeCanvas.drawText(pop.text, px, py, popupPaint)
        }
    }
}

private fun interpolatedSkyColors(phase: SkyPhase, blend: Float): Triple<Color, Color, Color> {
    val startBlend = ((blend - 0.72f) / 0.28f).coerceIn(0f, 1f)
    val nextPhase = SkyPhase.entries[(phase.ordinal + 1) % SkyPhase.entries.size]

    fun colorsOf(p: SkyPhase): Triple<Color, Color, Color> = when (p) {
        SkyPhase.MORNING -> Triple(MorningTop, MorningMid, MorningBottom)
        SkyPhase.NOON -> Triple(NoonTop, NoonMid, NoonBottom)
        SkyPhase.DUSK -> Triple(DuskTop, DuskMid, DuskBottom)
        SkyPhase.NIGHT -> Triple(NightTop, NightMid, NightBottom)
    }

    val cur = colorsOf(phase)
    val nxt = colorsOf(nextPhase)
    return Triple(
        lerp(cur.first, nxt.first, startBlend),
        lerp(cur.second, nxt.second, startBlend),
        lerp(cur.third, nxt.third, startBlend),
    )
}

private fun DrawScope.drawCelestialBody(phase: SkyPhase, w: Float, h: Float, t: Float) {
    val center = Offset(w * 0.78f, h * 0.19f)
    when (phase) {
        SkyPhase.NIGHT -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(WarmCream.copy(alpha = 0.28f), Color.Transparent),
                    center = center,
                    radius = w * 0.22f,
                ),
                radius = w * 0.22f,
                center = center,
            )
            drawCircle(color = WarmCream, radius = w * 0.068f, center = center)
            drawCircle(
                color = NightTop,
                radius = w * 0.062f,
                center = Offset(center.x + w * 0.025f, center.y - w * 0.015f),
            )
        }

        else -> {
            val glowColor = if (phase == SkyPhase.NOON) Color(0xFFFFF59D) else MarigoldGlow
            val pulse = 1f + 0.04f * sin(t * 1.4f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowColor.copy(alpha = 0.45f), Color.Transparent),
                    center = center,
                    radius = w * 0.24f * pulse,
                ),
                radius = w * 0.24f * pulse,
                center = center,
            )
            drawCircle(
                color = WarmCream.copy(alpha = 0.92f),
                radius = w * 0.065f,
                center = center,
            )
        }
    }
}

private fun DrawScope.drawSoftCloud(center: Offset, scale: Float, color: Color) {
    drawCircle(color = color, radius = 26f * scale, center = center)
    drawCircle(color = color, radius = 22f * scale, center = Offset(center.x - 24f * scale, center.y + 8f * scale))
    drawCircle(color = color, radius = 24f * scale, center = Offset(center.x + 26f * scale, center.y + 7f * scale))
    drawRoundRect(
        color = color,
        topLeft = Offset(center.x - 38f * scale, center.y + 6f * scale),
        size = Size(76f * scale, 22f * scale),
        cornerRadius = CornerRadius(12f * scale, 12f * scale),
    )
}

private fun DrawScope.drawAmbientLantern(center: Offset, scale: Float, alpha: Float, flicker: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(MarigoldGlow.copy(alpha = 0.35f * alpha * flicker), Color.Transparent),
            center = center,
            radius = 22f * scale,
        ),
        radius = 22f * scale,
        center = center,
    )
    drawRoundRect(
        color = SoftGold.copy(alpha = alpha * 0.9f),
        topLeft = Offset(center.x - 5.5f * scale, center.y - 7.5f * scale),
        size = Size(11f * scale, 14f * scale),
        cornerRadius = CornerRadius(3f * scale, 3f * scale),
    )
    drawCircle(
        color = WarmCream.copy(alpha = alpha * flicker),
        radius = 2.6f * scale,
        center = Offset(center.x, center.y + 1.5f * scale),
    )
}

private fun DrawScope.drawHeritageRooftops(w: Float, h: Float, baseY: Float) {
    val sill = Color(0xFF1A1438).copy(alpha = 0.85f)
    val path = Path().apply {
        moveTo(0f, h * 1.15f)
        lineTo(0f, baseY)
        lineTo(w * 0.12f, baseY)
        lineTo(w * 0.12f, baseY - h * 0.035f)
        lineTo(w * 0.24f, baseY - h * 0.035f)
        lineTo(w * 0.24f, baseY + h * 0.01f)
        lineTo(w * 0.36f, baseY + h * 0.01f)
        // Small dome (chhatri)
        lineTo(w * 0.39f, baseY - h * 0.025f)
        quadraticTo(w * 0.45f, baseY - h * 0.08f, w * 0.51f, baseY - h * 0.025f)
        lineTo(w * 0.54f, baseY + h * 0.01f)
        lineTo(w * 0.68f, baseY + h * 0.01f)
        lineTo(w * 0.68f, baseY - h * 0.045f)
        lineTo(w * 0.82f, baseY - h * 0.045f)
        lineTo(w * 0.82f, baseY - h * 0.01f)
        lineTo(w * 0.92f, baseY - h * 0.01f)
        lineTo(w * 0.92f, baseY - h * 0.03f)
        lineTo(w, baseY - h * 0.03f)
        lineTo(w, h * 1.15f)
        close()
    }
    drawPath(path, color = sill)
}

private fun DrawScope.drawManjhaString(kitePos: Offset, w: Float, h: Float, sway: Float) {
    val anchor = Offset(w * 0.5f, h * 1.02f)
    val control = Offset((kitePos.x + anchor.x) * 0.5f + sway, (kitePos.y + anchor.y) * 0.55f)
    val path = Path().apply {
        moveTo(kitePos.x, kitePos.y + w * 0.022f)
        quadraticTo(control.x, control.y, anchor.x, anchor.y)
    }
    drawPath(
        path = path,
        color = WarmCream.copy(alpha = 0.45f),
        style = Stroke(width = 1.6f * density, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawKiteTail(
    points: List<TailPoint>,
    w: Float,
    h: Float,
    ribbonColor: Color,
    shakeX: Float,
    shakeY: Float,
) {
    if (points.size < 2) return
    val path = Path().apply {
        moveTo(points[0].x * w + shakeX, points[0].y * h + shakeY)
        for (i in 1 until points.size) {
            val prev = points[i - 1]
            val cur = points[i]
            val mx = ((prev.x + cur.x) * 0.5f) * w + shakeX
            val my = ((prev.y + cur.y) * 0.5f) * h + shakeY
            quadraticTo(prev.x * w + shakeX, prev.y * h + shakeY, mx, my)
        }
    }
    drawPath(
        path = path,
        color = ribbonColor.copy(alpha = 0.92f),
        style = Stroke(width = 3.2f * density, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    // Little decorative bows on the tail
    for (idx in listOf(2, 5, 7)) {
        if (idx < points.size) {
            val p = Offset(points[idx].x * w + shakeX, points[idx].y * h + shakeY)
            val bow = w * 0.015f
            val bowPath = Path().apply {
                moveTo(p.x, p.y)
                lineTo(p.x - bow, p.y - bow * 0.55f)
                lineTo(p.x - bow, p.y + bow * 0.55f)
                close()
                moveTo(p.x, p.y)
                lineTo(p.x + bow, p.y - bow * 0.55f)
                lineTo(p.x + bow, p.y + bow * 0.55f)
                close()
            }
            drawPath(bowPath, color = SoftGold)
        }
    }
}

fun DrawScope.drawPatangKite(
    center: Offset,
    radius: Float,
    tiltDeg: Float,
    skin: KiteSkin,
) {
    rotate(degrees = tiltDeg, pivot = center) {
        val top = Offset(center.x, center.y - radius * 1.15f)
        val right = Offset(center.x + radius * 0.96f, center.y - radius * 0.06f)
        val bottom = Offset(center.x, center.y + radius * 1.12f)
        val left = Offset(center.x - radius * 0.96f, center.y - radius * 0.06f)

        // Subtle drop shadow
        val shadowPath = Path().apply {
            moveTo(top.x + radius * 0.08f, top.y + radius * 0.14f)
            lineTo(right.x + radius * 0.08f, right.y + radius * 0.14f)
            lineTo(bottom.x + radius * 0.08f, bottom.y + radius * 0.14f)
            lineTo(left.x + radius * 0.08f, left.y + radius * 0.14f)
            close()
        }
        drawPath(shadowPath, color = Color.Black.copy(alpha = 0.22f))

        // Left wing panel
        val leftWing = Path().apply {
            moveTo(top.x, top.y)
            lineTo(center.x, center.y)
            lineTo(bottom.x, bottom.y)
            lineTo(left.x, left.y)
            close()
        }
        drawPath(leftWing, color = skin.primaryColor)

        // Right wing panel
        val rightWing = Path().apply {
            moveTo(top.x, top.y)
            lineTo(right.x, right.y)
            lineTo(bottom.x, bottom.y)
            lineTo(center.x, center.y)
            close()
        }
        drawPath(rightWing, color = skin.secondaryColor)

        // Inner accent diamond
        val innerScale = 0.44f
        val inner = Path().apply {
            moveTo(center.x, center.y - radius * innerScale)
            lineTo(center.x + radius * innerScale, center.y - radius * 0.02f)
            lineTo(center.x, center.y + radius * innerScale)
            lineTo(center.x - radius * innerScale, center.y - radius * 0.02f)
            close()
        }
        drawPath(inner, color = skin.accentColor.copy(alpha = 0.85f))

        // Center emblem petals
        val petalCount = 6
        for (i in 0 until petalCount) {
            val angle = i * (360f / petalCount)
            rotate(degrees = angle, pivot = Offset(center.x, center.y - radius * 0.02f)) {
                drawOval(
                    color = skin.emblemColor,
                    topLeft = Offset(center.x - radius * 0.09f, center.y - radius * 0.27f),
                    size = Size(radius * 0.18f, radius * 0.24f),
                )
            }
        }
        drawCircle(
            color = skin.primaryColor,
            radius = radius * 0.075f,
            center = Offset(center.x, center.y - radius * 0.02f),
        )

        // Bamboo arched spar (Kaman)
        val sparPath = Path().apply {
            moveTo(left.x, left.y)
            quadraticTo(center.x, center.y - radius * 0.62f, right.x, right.y)
        }
        drawPath(
            path = sparPath,
            color = skin.stickColor,
            style = Stroke(width = radius * 0.075f, cap = StrokeCap.Round),
        )

        // Center spine (Thadda)
        drawLine(
            color = skin.stickColor,
            start = top,
            end = bottom,
            strokeWidth = radius * 0.075f,
            cap = StrokeCap.Round,
        )

        // Outer crisp border
        val outline = Path().apply {
            moveTo(top.x, top.y)
            lineTo(right.x, right.y)
            lineTo(bottom.x, bottom.y)
            lineTo(left.x, left.y)
            close()
        }
        drawPath(
            path = outline,
            color = WarmCream.copy(alpha = 0.72f),
            style = Stroke(width = radius * 0.045f, join = StrokeJoin.Round),
        )

        // Bottom little triangle tail base (Patti)
        val base = Path().apply {
            moveTo(bottom.x, bottom.y)
            lineTo(bottom.x - radius * 0.22f, bottom.y + radius * 0.24f)
            lineTo(bottom.x + radius * 0.22f, bottom.y + radius * 0.24f)
            close()
        }
        drawPath(base, color = skin.ribbonColor)
    }
}

private fun DrawScope.drawStarCollectible(center: Offset, r: Float, t: Float) {
    val pulse = 1f + 0.12f * sin(t * 5f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(SoftGold.copy(alpha = 0.55f), Color.Transparent),
            center = center,
            radius = r * 1.9f * pulse,
        ),
        radius = r * 1.9f * pulse,
        center = center,
    )
    rotate(degrees = (t * 48f) % 360f, pivot = center) {
        val starPath = Path().apply {
            val points = 5
            val outer = r * pulse
            val inner = outer * 0.45f
            for (i in 0 until points * 2) {
                val angle = -PI / 2 + i * PI / points
                val rad = if (i % 2 == 0) outer else inner
                val px = center.x + (cos(angle) * rad).toFloat()
                val py = center.y + (sin(angle) * rad).toFloat()
                if (i == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
        }
        drawPath(starPath, color = MarigoldGlow)
        drawPath(
            starPath,
            color = WarmCream,
            style = Stroke(width = 2.2f, join = StrokeJoin.Round),
        )
    }
}

private fun DrawScope.drawGustOrb(center: Offset, r: Float, t: Float) {
    val pulse = 1f + 0.14f * sin(t * 6f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(PeacockTeal.copy(alpha = 0.65f), Color.Transparent),
            center = center,
            radius = r * 2.1f * pulse,
        ),
        radius = r * 2.1f * pulse,
        center = center,
    )
    drawCircle(color = PeacockTeal, radius = r * 0.85f * pulse, center = center)
    drawCircle(color = WarmCream, radius = r * 0.42f * pulse, center = Offset(center.x - r * 0.18f, center.y - r * 0.18f))
    // Swirl arc
    drawArc(
        color = WarmCream.copy(alpha = 0.85f),
        startAngle = (t * 140f) % 360f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(center.x - r * 1.15f, center.y - r * 1.15f),
        size = Size(r * 2.3f, r * 2.3f),
        style = Stroke(width = 3f, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawShieldLantern(center: Offset, r: Float, t: Float) {
    val pulse = 1f + 0.10f * sin(t * 5f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(ShieldCyan.copy(alpha = 0.55f), Color.Transparent),
            center = center,
            radius = r * 1.9f * pulse,
        ),
        radius = r * 1.9f * pulse,
        center = center,
    )
    val shield = Path().apply {
        moveTo(center.x, center.y - r * 0.9f)
        lineTo(center.x + r * 0.78f, center.y - r * 0.45f)
        quadraticTo(center.x + r * 0.72f, center.y + r * 0.5f, center.x, center.y + r * 0.95f)
        quadraticTo(center.x - r * 0.72f, center.y + r * 0.5f, center.x - r * 0.78f, center.y - r * 0.45f)
        close()
    }
    drawPath(shield, color = ShieldCyan)
    drawPath(shield, color = WarmCream, style = Stroke(width = 3f, join = StrokeJoin.Round))
    drawCircle(color = WarmCream, radius = r * 0.25f, center = center)
}

private fun DrawScope.drawMagnetCharkhi(center: Offset, r: Float, t: Float) {
    val pulse = 1f + 0.12f * sin(t * 5.5f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(MagnetViolet.copy(alpha = 0.55f), Color.Transparent),
            center = center,
            radius = r * 1.9f * pulse,
        ),
        radius = r * 1.9f * pulse,
        center = center,
    )
    rotate(degrees = (t * 95f) % 360f, pivot = center) {
        // Stylized Charkhi spool
        drawRoundRect(
            color = MagnetViolet,
            topLeft = Offset(center.x - r * 0.58f, center.y - r * 0.66f),
            size = Size(r * 1.16f, r * 1.32f),
            cornerRadius = CornerRadius(r * 0.2f, r * 0.2f),
        )
        drawRect(
            color = SoftGold,
            topLeft = Offset(center.x - r * 0.78f, center.y - r * 0.72f),
            size = Size(r * 1.56f, r * 0.24f),
        )
        drawRect(
            color = SoftGold,
            topLeft = Offset(center.x - r * 0.78f, center.y + r * 0.48f),
            size = Size(r * 1.56f, r * 0.24f),
        )
    }
    drawCircle(color = WarmCream, radius = r * 0.24f, center = center)
}

private fun DrawScope.drawStormCloud(center: Offset, r: Float, t: Float) {
    val puff = r * 0.55f
    drawCircle(color = StormDark, radius = puff * 1.05f, center = Offset(center.x, center.y - r * 0.14f))
    drawCircle(color = StormSlate, radius = puff * 0.9f, center = Offset(center.x - r * 0.56f, center.y + r * 0.08f))
    drawCircle(color = StormSlate, radius = puff * 0.95f, center = Offset(center.x + r * 0.58f, center.y + r * 0.08f))
    drawRoundRect(
        color = StormDark,
        topLeft = Offset(center.x - r * 0.92f, center.y - r * 0.06f),
        size = Size(r * 1.84f, r * 0.68f),
        cornerRadius = CornerRadius(r * 0.34f, r * 0.34f),
    )

    // Flashing crackling lightning bolt
    if (sin(t * 9f) > 0.35f) {
        val bolt = Path().apply {
            moveTo(center.x + r * 0.05f, center.y + r * 0.18f)
            lineTo(center.x - r * 0.22f, center.y + r * 0.58f)
            lineTo(center.x + r * 0.02f, center.y + r * 0.58f)
            lineTo(center.x - r * 0.14f, center.y + r * 1.05f)
            lineTo(center.x + r * 0.25f, center.y + r * 0.48f)
            lineTo(center.x + r * 0.04f, center.y + r * 0.48f)
            close()
        }
        drawPath(bolt, color = LightningYellow)
    }
}

private fun DrawScope.drawSkyBird(center: Offset, r: Float, facingRight: Boolean, t: Float) {
    val flap = sin(t * 14f) * r * 0.55f
    val dir = if (facingRight) 1f else -1f
    val wingPath = Path().apply {
        moveTo(center.x - r * 0.95f * dir, center.y - flap)
        quadraticTo(center.x - r * 0.4f * dir, center.y - r * 0.45f - flap * 0.4f, center.x, center.y)
        quadraticTo(center.x + r * 0.4f * dir, center.y - r * 0.45f + flap * 0.35f, center.x + r * 0.95f * dir, center.y - flap * 0.7f)
    }
    drawPath(
        path = wingPath,
        color = Color(0xFF1A1025),
        style = Stroke(width = r * 0.28f, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    drawCircle(color = Color(0xFF1A1025), radius = r * 0.26f, center = Offset(center.x + r * 0.14f * dir, center.y))
}

private fun DrawScope.drawRivalKite(center: Offset, r: Float, colorIndex: Int, t: Float) {
    val primary = when (colorIndex % 3) {
        0 -> Color(0xFFDC2626)
        1 -> Color(0xFF7C3AED)
        else -> Color(0xFF1E293B)
    }
    val secondary = when (colorIndex % 3) {
        0 -> Color(0xFF991B1B)
        1 -> Color(0xFF4C1D95)
        else -> Color(0xFFEF4444)
    }
    val tilt = 180f + sin(t * 4f) * 18f
    rotate(degrees = tilt, pivot = center) {
        val kitePath = Path().apply {
            moveTo(center.x, center.y - r)
            lineTo(center.x + r * 0.85f, center.y)
            lineTo(center.x, center.y + r)
            lineTo(center.x - r * 0.85f, center.y)
            close()
        }
        drawPath(kitePath, color = primary)
        val half = Path().apply {
            moveTo(center.x, center.y - r)
            lineTo(center.x + r * 0.85f, center.y)
            lineTo(center.x, center.y + r)
            close()
        }
        drawPath(half, color = secondary)
        drawPath(
            kitePath,
            color = WarmCream.copy(alpha = 0.65f),
            style = Stroke(width = 2.5f, join = StrokeJoin.Round),
        )
        // Crossed warning X highlight so hazards read clearly
        drawLine(
            color = Color.White.copy(alpha = 0.85f),
            start = Offset(center.x - r * 0.35f, center.y - r * 0.35f),
            end = Offset(center.x + r * 0.35f, center.y + r * 0.35f),
            strokeWidth = 3f,
        )
        drawLine(
            color = Color.White.copy(alpha = 0.85f),
            start = Offset(center.x + r * 0.35f, center.y - r * 0.35f),
            end = Offset(center.x - r * 0.35f, center.y + r * 0.35f),
            strokeWidth = 3f,
        )
    }
}
