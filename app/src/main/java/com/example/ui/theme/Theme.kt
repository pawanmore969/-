package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorOnVariant = WarmCream.copy(alpha = 0.82f)

private val PatangColorScheme = darkColorScheme(
    primary = SaffronPrimary,
    onPrimary = WarmCream,
    primaryContainer = TwilightPlum,
    onPrimaryContainer = SoftGold,
    secondary = MarigoldGlow,
    onSecondary = DeepIndigo,
    secondaryContainer = DeepIndigo,
    onSecondaryContainer = SoftGold,
    tertiary = PeacockTeal,
    onTertiary = MidnightSky,
    background = MidnightSky,
    onBackground = WarmCream,
    surface = DeepIndigo,
    onSurface = WarmCream,
    surfaceVariant = GlassSurface,
    onSurfaceVariant = ColorOnVariant,
    outline = OutlineGold,
    error = HeartRed,
    onError = WarmCream,
)

val PatangShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun PatangUdaanTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = PatangColorScheme,
        typography = PatangTypography,
        shapes = PatangShapes,
        content = content,
    )
}
