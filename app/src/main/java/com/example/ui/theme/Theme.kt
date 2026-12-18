package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = DeepForestGreen,
    onPrimary = Color.White,
    primaryContainer = ForestContainer,
    onPrimaryContainer = OnForestContainer,
    secondary = AgricultureGreen,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD7F2DF),
    onSecondaryContainer = DeepForestGreen,
    tertiary = GoldenHarvest,
    onTertiary = DarkForestText,
    tertiaryContainer = HarvestContainer,
    onTertiaryContainer = OnHarvestContainer,
    background = WarmCream,
    onBackground = DarkForestText,
    surface = CardWhite,
    onSurface = DarkForestText,
    surfaceVariant = WarmSandSurface,
    onSurfaceVariant = MutedForestText,
    outline = SoftBorder,
    error = EmergencyRed,
    onError = Color.White,
    errorContainer = EmergencyContainer,
    onErrorContainer = EmergencyRed
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DeepForestGreen,
    onPrimaryContainer = Color(0xFFD7F5DF),
    secondary = AgricultureGreen,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF194B2A),
    onSecondaryContainer = Color(0xFFC8F2D4),
    tertiary = DarkSecondary,
    onTertiary = DarkOnPrimary,
    tertiaryContainer = Color(0xFF4A3B08),
    onTertiaryContainer = Color(0xFFFFEBA8),
    background = DarkBackground,
    onBackground = DarkOnText,
    surface = DarkSurface,
    onSurface = DarkOnText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMutedText,
    outline = Color(0xFF2F4A37),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF5A0000),
    errorContainer = Color(0xFF5D1313),
    onErrorContainer = Color(0xFFFFDAD6)
)

val TractorNanbanShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TractorNanbanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    isTamil: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = tractorNanbanTypography(isTamil = isTamil),
        shapes = TractorNanbanShapes,
        content = content
    )
}
