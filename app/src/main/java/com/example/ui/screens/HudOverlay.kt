package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SwipeLeftAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.HudSnapshot
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.HeartRed
import com.example.ui.theme.MagnetViolet
import com.example.ui.theme.MarigoldGlow
import com.example.ui.theme.OutlineGold
import com.example.ui.theme.PeacockTeal
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.ShieldCyan
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmCream

@Composable
fun HudOverlay(
    hud: HudSnapshot,
    soundEnabled: Boolean,
    showDragHint: Boolean,
    onPauseClick: () -> Unit,
    onToggleSoundClick: () -> Unit,
    onBoostClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        // Top HUD row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            // Left: Lives + Active Power-up badges
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = GlassSurface,
                    border = BorderStroke(1.dp, OutlineGold),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        for (i in 0 until hud.maxLives) {
                            val alive = i < hud.lives
                            Icon(
                                imageVector = if (alive) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = stringResource(R.string.cd_heart),
                                tint = if (alive) HeartRed else WarmCream.copy(alpha = 0.35f),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                // Active shield / magnet indicators
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (hud.shieldActive) {
                        Surface(
                            shape = CircleShape,
                            color = ShieldCyan.copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, ShieldCyan),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Shield,
                                contentDescription = stringResource(R.string.cd_shield),
                                tint = ShieldCyan,
                                modifier = Modifier
                                    .padding(6.dp)
                                    .size(16.dp),
                            )
                        }
                    }
                    if (hud.magnetTimeLeft > 0f) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MagnetViolet.copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, MagnetViolet),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = stringResource(R.string.cd_magnet),
                                    tint = MagnetViolet,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "${hud.magnetTimeLeft.toInt() + 1}s",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmCream,
                                )
                            }
                        }
                    }
                }
            }

            // Center: Score + Sky Phase & Altitude
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = hud.score.toString(),
                    style = MaterialTheme.typography.displayMedium,
                    color = WarmCream,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = GlassSurface,
                    ) {
                        Text(
                            text = "${hud.altitudeMeters} मी • ${stringResource(hud.skyPhase.labelRes)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        )
                    }
                    if (hud.combo >= 2) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SaffronPrimary,
                        ) {
                            Text(
                                text = "x${hud.combo}",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmCream,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }

            // Right: Sound toggle & Pause (unsized IconButtons for >= 48.dp touch target)
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(shape = CircleShape, color = GlassSurface, border = BorderStroke(1.dp, OutlineGold)) {
                    IconButton(
                        onClick = onToggleSoundClick,
                        modifier = Modifier.testTag("hud_sound_button"),
                    ) {
                        Icon(
                            imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = stringResource(
                                if (soundEnabled) R.string.cd_sound_on else R.string.cd_sound_off
                            ),
                            tint = WarmCream,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Surface(shape = CircleShape, color = GlassSurface, border = BorderStroke(1.dp, OutlineGold)) {
                    IconButton(
                        onClick = onPauseClick,
                        modifier = Modifier.testTag("hud_pause_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Pause,
                            contentDescription = stringResource(R.string.cd_pause),
                            tint = WarmCream,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }

        // Bottom area: Drag hint + Gust Dash bar/button
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AnimatedVisibility(
                visible = showDragHint,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = GlassSurface,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SwipeLeftAlt,
                            contentDescription = null,
                            tint = SoftGold,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(R.string.hint_drag),
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmCream,
                        )
                    }
                }
            }

            // Gust Dash (हवा का झोंका) meter / clickable boost pill
            val isReady = hud.gustCharge >= 1f && !hud.isGustActive
            val pillBrush = if (isReady) {
                Brush.horizontalGradient(listOf(PeacockTeal, MarigoldGlow))
            } else {
                Brush.horizontalGradient(listOf(GlassSurface, GlassSurface))
            }

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.Transparent,
                border = BorderStroke(
                    width = if (isReady) 2.dp else 1.dp,
                    color = if (isReady) WarmCream else OutlineGold,
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(28.dp))
                    .background(pillBrush)
                    .clickable(enabled = isReady, onClick = onBoostClick)
                    .testTag("gust_boost_button"),
            ) {
                Row(
                    modifier = Modifier
                        .height(50.dp)
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Air,
                        contentDescription = stringResource(R.string.cd_boost),
                        tint = if (isReady) DeepIndigo else PeacockTeal,
                        modifier = Modifier.size(22.dp),
                    )
                    Column(modifier = Modifier.width(128.dp)) {
                        Text(
                            text = stringResource(R.string.label_gust),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isReady) DeepIndigo else WarmCream,
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        LinearProgressIndicator(
                            progress = { if (hud.isGustActive) 1f else hud.gustCharge },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (isReady) DeepIndigo else if (hud.isGustActive) SoftGold else PeacockTeal,
                            trackColor = WarmCream.copy(alpha = 0.22f),
                        )
                    }
                }
            }
        }
    }
}
