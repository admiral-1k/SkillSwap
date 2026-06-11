package com.example.skillswap.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = SkillSwapOrange,
    secondary = SkillSwapNavy,
    primaryContainer = SkillSwapOrangeSoft,
    onPrimaryContainer = SkillSwapOrangeDark,
    background = SkillSwapBackground,
    surface = SkillSwapSurface,
    onPrimary = SkillSwapSurface,
    onSecondary = SkillSwapSurface,
    onBackground = SkillSwapInk,
    onSurface = SkillSwapInk,
    onSurfaceVariant = SkillSwapMuted
)

private val DarkColorScheme = darkColorScheme(
    primary = SkillSwapOrange,
    secondary = SkillSwapSurface,
    background = SkillSwapDarkBackground,
    surface = SkillSwapDarkSurface,
    onPrimary = SkillSwapSurface,
    onSecondary = SkillSwapInk,
    onBackground = SkillSwapSurface,
    onSurface = SkillSwapSurface,
    onSurfaceVariant = SkillSwapMuted
)

@Composable
fun SkillSwapTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = SkillSwapTypography,
        shapes = SkillSwapShapes,
        content = content
    )
}
