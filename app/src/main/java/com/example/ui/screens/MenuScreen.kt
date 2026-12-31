package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.PlayerStats
import com.example.game.KiteSkin
import com.example.game.drawPatangKite
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.MarigoldGlow
import com.example.ui.theme.OutlineGold
import com.example.ui.theme.PeacockTeal
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmCream
import kotlin.math.sin

@Composable
fun MenuScreen(
    stats: PlayerStats,
    selectedSkin: KiteSkin,
    onPlayClick: () -> Unit,
    onKitesClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "menu_kite_float")
    val floatPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "float_phase",
    )

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_menu_sky_1798690581591)
    } else {
        null
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Full-bleed painterly golden-hour rooftop sky art
        AsyncImage(
            model = R.drawable.img_menu_sky_1798690581591,
            contentDescription = stringResource(R.string.cd_menu_sky),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Subtle atmospheric gradient scrim for crisp foreground legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to DeepIndigo.copy(alpha = 0.55f),
                            0.42f to Color.Transparent,
                            0.72f to DeepIndigo.copy(alpha = 0.35f),
                            1.0f to DeepIndigo.copy(alpha = 0.78f),
                        )
                    )
                )
        )

        // Foreground layout inside safe insets
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Game Title
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displayLarge,
                color = WarmCream,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.menu_subtitle),
                style = MaterialTheme.typography.titleMedium,
                color = SoftGold,
                textAlign = TextAlign.Center,
            )

            // Center animated drifting kite hero preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(
                    modifier = Modifier
                        .size(210.dp)
                ) {
                    val cx = size.width * 0.5f + sin(floatPhase) * 14f
                    val cy = size.height * 0.42f + sin(floatPhase * 2f) * 10f
                    val radius = size.minDimension * 0.28f
                    val tilt = sin(floatPhase) * 11f - 6f

                    // Gentle curving ribbon tail
                    val tailPath = Path().apply {
                        moveTo(cx, cy + radius * 1.1f)
                        quadraticTo(
                            cx - 26f + sin(floatPhase * 2f) * 14f,
                            cy + radius * 1.7f,
                            cx + 12f + sin(floatPhase) * 20f,
                            cy + radius * 2.25f,
                        )
                    }
                    drawPath(
                        path = tailPath,
                        color = selectedSkin.ribbonColor,
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
                    )

                    // Subtle manjha line down
                    drawLine(
                        color = WarmCream.copy(alpha = 0.35f),
                        start = Offset(cx, cy + radius * 0.2f),
                        end = Offset(size.width * 0.46f, size.height),
                        strokeWidth = 1.5.dp.toPx(),
                    )

                    // Glowing aura behind hero kite
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                MarigoldGlow.copy(alpha = 0.32f),
                                Color.Transparent,
                            ),
                            center = Offset(cx, cy),
                            radius = radius * 1.9f,
                        ),
                        radius = radius * 1.9f,
                        center = Offset(cx, cy),
                    )

                    drawPatangKite(
                        center = Offset(cx, cy),
                        radius = radius,
                        tiltDeg = tilt,
                        skin = selectedSkin,
                    )
                }
            }

            // Glassmorphic Stats Bar
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = GlassSurface,
                border = BorderStroke(1.dp, OutlineGold),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MenuStatItem(
                        icon = Icons.Filled.EmojiEvents,
                        iconTint = SoftGold,
                        value = stats.bestScore.toString(),
                        label = stringResource(R.string.label_best),
                    )
                    MenuStatItem(
                        icon = Icons.Filled.Star,
                        iconTint = MarigoldGlow,
                        value = stats.totalStars.toString(),
                        label = stringResource(R.string.label_stars),
                    )
                    MenuStatItem(
                        icon = Icons.Filled.FlightTakeoff,
                        iconTint = PeacockTeal,
                        value = stats.gamesPlayed.toString(),
                        label = stringResource(R.string.label_games),
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Primary Play CTA
            Button(
                onClick = onPlayClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .testTag("play_button"),
                shape = RoundedCornerShape(30.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SaffronPrimary,
                    contentColor = WarmCream,
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 8.dp,
                    pressedElevation = 2.dp,
                ),
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(30.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.btn_play),
                    style = MaterialTheme.typography.headlineMedium,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Secondary actions: Kites & Settings
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onKitesClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("kites_button"),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.2.dp, OutlineGold),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = GlassSurface,
                        contentColor = WarmCream,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Palette,
                        contentDescription = null,
                        tint = SoftGold,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.btn_kites),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                OutlinedButton(
                    onClick = onSettingsClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("settings_button"),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.2.dp, OutlineGold),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = GlassSurface,
                        contentColor = WarmCream,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = null,
                        tint = SoftGold,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.btn_settings),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun MenuStatItem(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    label: String,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = WarmCream,
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = WarmCream.copy(alpha = 0.78f),
        )
    }
}
