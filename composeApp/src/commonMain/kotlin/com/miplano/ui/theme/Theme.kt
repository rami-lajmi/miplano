package com.miplano.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val MiPlanoLightScheme = lightColorScheme(
    primary = Indigo,
    onPrimary = SurfaceWhite,
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = IndigoDark,

    secondary = Violet,
    onSecondary = SurfaceWhite,
    secondaryContainer = Color(0xFFEDE9FE),
    onSecondaryContainer = VioletDark,

    tertiary = Blue,
    onTertiary = SurfaceWhite,
    tertiaryContainer = Color(0xFFDBEAFE),
    onTertiaryContainer = Color(0xFF1E40AF),

    background = LavenderBg,
    onBackground = TextPrimary,

    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFFF1F0FB),
    onSurfaceVariant = TextSecondary,

    outline = DividerColor,
    outlineVariant = Color(0xFFF3F4F6),

    error = Rose,
    onError = SurfaceWhite,
)

@Composable
fun MiPlanoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MiPlanoLightScheme,
        typography = MiPlanoTypography,
        shapes = MiPlanoShapes,
        content = content,
    )
}
