package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ApexDarkColorScheme = darkColorScheme(
    primary = VoltLime,
    onPrimary = VoltLimeDark,
    primaryContainer = VoltLimeContainer,
    onPrimaryContainer = VoltLime,
    secondary = CyberCyan,
    onSecondary = CyberCyanDark,
    secondaryContainer = CyberCyanContainer,
    onSecondaryContainer = CyberCyan,
    tertiary = TrophyGold,
    onTertiary = ColorTokens.Black,
    tertiaryContainer = TrophyGoldContainer,
    onTertiaryContainer = TrophyGold,
    error = LiveCoral,
    onError = ColorTokens.White,
    errorContainer = LiveCoralContainer,
    onErrorContainer = LiveCoral,
    background = ObsidianBg,
    onBackground = TextPrimaryDark,
    surface = ObsidianSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutline.copy(alpha = 0.5f)
)

private val ApexLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = ColorTokens.White,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = ColorTokens.DarkOlive,
    secondary = LightSecondary,
    onSecondary = ColorTokens.White,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = ColorTokens.DeepTeal,
    tertiary = TrophyGold,
    onTertiary = ColorTokens.Black,
    tertiaryContainer = ColorTokens.GoldTint,
    onTertiaryContainer = ColorTokens.DarkAmber,
    error = ColorTokens.RedError,
    onError = ColorTokens.White,
    background = LightBg,
    onBackground = TextPrimaryLight,
    surface = LightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    outline = LightOutline
)

private object ColorTokens {
    val Black = androidx.compose.ui.graphics.Color(0xFF000000)
    val White = androidx.compose.ui.graphics.Color(0xFFFFFFFF)
    val DarkOlive = androidx.compose.ui.graphics.Color(0xFF1A2E00)
    val DeepTeal = androidx.compose.ui.graphics.Color(0xFF001F24)
    val GoldTint = androidx.compose.ui.graphics.Color(0xFFFFECC2)
    val DarkAmber = androidx.compose.ui.graphics.Color(0xFF3F2B00)
    val RedError = androidx.compose.ui.graphics.Color(0xFFCC1E3F)
}

val ApexShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ApexArenaTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ApexDarkColorScheme else ApexLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = ApexTypography,
        shapes = ApexShapes,
        content = content
    )
}
