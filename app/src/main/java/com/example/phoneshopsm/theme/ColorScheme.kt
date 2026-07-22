package com.example.phoneshopsm.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val LightColorScheme = lightColorScheme(
    primary = OceanBluePrimary,
    onPrimary = Color.White,
    primaryContainer = OceanBluePrimary.copy(alpha = 0.1f),
    onPrimaryContainer = OceanBluePrimary,
    secondary = SkySecondary,
    onSecondary = Color.White,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
)

val DarkColorScheme = darkColorScheme(
    primary = OceanBluePrimaryDark,
    onPrimary = Color(0xFF001940),
    primaryContainer = OceanBluePrimaryDark.copy(alpha = 0.1f),
    onPrimaryContainer = OceanBluePrimaryDark,
    secondary = SkySecondaryDark,
    onSecondary = Color(0xFF003924),
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
)
