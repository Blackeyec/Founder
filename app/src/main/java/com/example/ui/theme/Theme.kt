package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val VibeDarkColorScheme = darkColorScheme(
    primary = NeonPurple,
    onPrimary = Color(0xFF19072E),
    primaryContainer = Color(0xFF3B1A6B),
    onPrimaryContainer = Color(0xFFF3E4FF),
    secondary = ElectricBlue,
    onSecondary = Color(0xFF002026),
    secondaryContainer = Color(0xFF003B4A),
    onSecondaryContainer = Color(0xFFC8F7FF),
    tertiary = SoftPink,
    onTertiary = Color(0xFF2D041E),
    tertiaryContainer = Color(0xFF5A163F),
    onTertiaryContainer = Color(0xFFFFD9EE),
    background = ObsidianBg,
    onBackground = TextPrimaryDark,
    surface = ObsidianSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    outline = ObsidianOutline,
    outlineVariant = Color(0xFF2B234A),
    error = AlertCoral,
    onError = Color.White
)

private val VibeLightColorScheme = lightColorScheme(
    primary = LightPrimaryPurple,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE0FF),
    onPrimaryContainer = Color(0xFF2B0052),
    secondary = LightSecondaryBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD2F3FF),
    onSecondaryContainer = Color(0xFF002838),
    tertiary = LightTertiaryPink,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFDCEB),
    onTertiaryContainer = Color(0xFF3D0020),
    background = VaporBg,
    onBackground = TextPrimaryLight,
    surface = VaporSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = VaporSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerHigh = Color(0xFFE5DDFD),
    outline = VaporOutline,
    outlineVariant = Color(0xFFE6E0FA),
    error = Color(0xFFD92D58),
    onError = Color.White
)

val VibeSignShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun VibeSignTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) VibeDarkColorScheme else VibeLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = VibeSignTypography,
        shapes = VibeSignShapes,
        content = content
    )
}
