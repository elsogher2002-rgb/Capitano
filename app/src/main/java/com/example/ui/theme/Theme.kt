package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val PitchBossShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun PitchBossTheme(
    visualTheme: AppVisualTheme = AppVisualTheme.EMERALD_NIGHT,
    isArabic: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = darkColorScheme(
        primary = visualTheme.primary,
        onPrimary = Color(0xFF042112),
        primaryContainer = visualTheme.primary.copy(alpha = 0.16f),
        onPrimaryContainer = ChalkWhite,
        secondary = visualTheme.secondary,
        onSecondary = Color(0xFF231800),
        secondaryContainer = visualTheme.secondary.copy(alpha = 0.16f),
        onSecondaryContainer = visualTheme.secondary,
        tertiary = SkyCyan,
        onTertiary = Color(0xFF042033),
        background = visualTheme.background,
        onBackground = ChalkWhite,
        surface = visualTheme.surface,
        onSurface = ChalkWhite,
        surfaceVariant = PitchCard,
        onSurfaceVariant = MutedSlate,
        outline = PitchBorder,
        outlineVariant = Color.White.copy(alpha = 0.08f),
        error = CrimsonRed,
        onError = Color.White,
        errorContainer = CrimsonDim,
        onErrorContainer = CrimsonRed
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = createPitchBossTypography(isArabic),
        shapes = PitchBossShapes,
        content = content
    )
}
