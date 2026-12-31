package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PlayerStats
import com.example.game.HudSnapshot
import com.example.game.KiteSkin
import com.example.game.KiteSkins
import com.example.game.drawPatangKite
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.MarigoldGlow
import com.example.ui.theme.MidnightSky
import com.example.ui.theme.OutlineGold
import com.example.ui.theme.PeacockTeal
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmCream

@Composable
fun PauseOverlay(
    onResumeClick: () -> Unit,
    onRestartClick: () -> Unit,
    onHomeClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightSky.copy(alpha = 0.68f)),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = DeepIndigo,
            border = BorderStroke(1.5.dp, OutlineGold),
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 380.dp)
                .fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.paused_title),
                    style = MaterialTheme.typography.displayMedium,
                    color = WarmCream,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onResumeClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("resume_button"),
                    shape = RoundedCornerShape(27.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SaffronPrimary,
                        contentColor = WarmCream,
                    ),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.btn_resume),
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                OutlinedButton(
                    onClick = onRestartClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("pause_restart_button"),
                    shape = RoundedCornerShape(25.dp),
                    border = BorderStroke(1.dp, OutlineGold),
                ) {
                    Icon(Icons.Filled.Replay, contentDescription = null, tint = SoftGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.btn_play_again),
                        style = MaterialTheme.typography.labelLarge,
                        color = WarmCream,
                    )
                }
                OutlinedButton(
                    onClick = onHomeClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("pause_home_button"),
                    shape = RoundedCornerShape(25.dp),
                    border = BorderStroke(1.dp, WarmCream.copy(alpha = 0.25f)),
                ) {
                    Icon(Icons.Filled.Home, contentDescription = null, tint = WarmCream)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.btn_home),
                        style = MaterialTheme.typography.labelLarge,
                        color = WarmCream,
                    )
                }
            }
        }
    }
}

@Composable
fun GameOverOverlay(
    hud: HudSnapshot,
    bestScore: Int,
    onPlayAgainClick: () -> Unit,
    onHomeClick: () -> Unit,
) {
    val displayedBest = maxOf(bestScore, hud.score)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightSky.copy(alpha = 0.72f)),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = DeepIndigo,
            border = BorderStroke(1.5.dp, OutlineGold),
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 400.dp)
                .fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (hud.isNewRecord) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MarigoldGlow,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = DeepIndigo,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.new_record_badge),
                                style = MaterialTheme.typography.labelLarge,
                                color = DeepIndigo,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Text(
                    text = stringResource(R.string.game_over_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = WarmCream,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = hud.score.toString(),
                    style = MaterialTheme.typography.displayLarge,
                    color = SoftGold,
                )
                Text(
                    text = stringResource(R.string.label_score),
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmCream.copy(alpha = 0.75f),
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ResultStatPill(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Filled.EmojiEvents,
                        tint = SoftGold,
                        value = displayedBest.toString(),
                        label = stringResource(R.string.label_best),
                    )
                    ResultStatPill(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Filled.Star,
                        tint = MarigoldGlow,
                        value = hud.starsCollected.toString(),
                        label = stringResource(R.string.label_stars),
                    )
                    ResultStatPill(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Filled.Terrain,
                        tint = PeacockTeal,
                        value = "${hud.altitudeMeters}मी",
                        label = stringResource(R.string.label_altitude),
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = onPlayAgainClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("play_again_button"),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SaffronPrimary,
                        contentColor = WarmCream,
                    ),
                ) {
                    Icon(Icons.Filled.Replay, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.btn_play_again),
                        style = MaterialTheme.typography.titleLarge,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onHomeClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("game_over_home_button"),
                    shape = RoundedCornerShape(25.dp),
                    border = BorderStroke(1.dp, OutlineGold),
                ) {
                    Icon(Icons.Filled.Home, contentDescription = null, tint = SoftGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.btn_home),
                        style = MaterialTheme.typography.labelLarge,
                        color = WarmCream,
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultStatPill(
    modifier: Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    value: String,
    label: String,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MidnightSky.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, WarmCream.copy(alpha = 0.14f)),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, style = MaterialTheme.typography.titleLarge, color = WarmCream)
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = WarmCream.copy(alpha = 0.72f),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KitesCollectionSheet(
    stats: PlayerStats,
    onSelectKite: (KiteSkin) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DeepIndigo,
        contentColor = WarmCream,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.kites_sheet_title),
                style = MaterialTheme.typography.headlineMedium,
                color = WarmCream,
            )
            Spacer(modifier = Modifier.height(16.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(370.dp),
            ) {
                items(KiteSkins.all, key = { it.id }) { skin ->
                    val unlocked = stats.bestScore >= skin.unlockBestScore
                    val selected = stats.selectedKiteId == skin.id
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = if (selected) SaffronPrimary.copy(alpha = 0.2f) else MidnightSky.copy(alpha = 0.7f),
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) SoftGold else WarmCream.copy(alpha = 0.16f),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = unlocked) { onSelectKite(skin) }
                            .testTag("kite_card_${skin.id}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Canvas(modifier = Modifier.size(72.dp)) {
                                drawPatangKite(
                                    center = Offset(size.width * 0.5f, size.height * 0.48f),
                                    radius = size.minDimension * 0.36f,
                                    tiltDeg = -10f,
                                    skin = skin,
                                )
                            }
                            Text(
                                text = stringResource(skin.nameRes),
                                style = MaterialTheme.typography.titleLarge,
                                color = if (unlocked) WarmCream else WarmCream.copy(alpha = 0.5f),
                            )
                            Text(
                                text = stringResource(skin.descRes),
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmCream.copy(alpha = 0.68f),
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            when {
                                selected -> {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = SoftGold,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = stringResource(R.string.kite_selected),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = SoftGold,
                                        )
                                    }
                                }

                                unlocked -> {
                                    Text(
                                        text = stringResource(R.string.kite_select),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = PeacockTeal,
                                    )
                                }

                                else -> {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Filled.Lock,
                                            contentDescription = null,
                                            tint = WarmCream.copy(alpha = 0.55f),
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = stringResource(R.string.kite_locked_hint, skin.unlockBestScore),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WarmCream.copy(alpha = 0.6f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    stats: PlayerStats,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DeepIndigo,
        contentColor = WarmCream,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_sheet_title),
                style = MaterialTheme.typography.headlineMedium,
                color = WarmCream,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MidnightSky.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, WarmCream.copy(alpha = 0.14f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            tint = SoftGold,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.setting_sound),
                            style = MaterialTheme.typography.bodyLarge,
                            color = WarmCream,
                        )
                    }
                    Switch(
                        checked = stats.soundEnabled,
                        onCheckedChange = { onToggleSound() },
                        modifier = Modifier.testTag("setting_sound_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DeepIndigo,
                            checkedTrackColor = SoftGold,
                        ),
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MidnightSky.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, WarmCream.copy(alpha = 0.14f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Vibration,
                            contentDescription = null,
                            tint = PeacockTeal,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.setting_haptics),
                            style = MaterialTheme.typography.bodyLarge,
                            color = WarmCream,
                        )
                    }
                    Switch(
                        checked = stats.hapticsEnabled,
                        onCheckedChange = { onToggleHaptics() },
                        modifier = Modifier.testTag("setting_haptics_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DeepIndigo,
                            checkedTrackColor = PeacockTeal,
                        ),
                    )
                }
            }
        }
    }
}
