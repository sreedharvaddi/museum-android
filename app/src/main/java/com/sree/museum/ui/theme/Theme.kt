package com.sree.museum.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Terracotta,
    onPrimary = Color.White,
    primaryContainer = Paper,
    onPrimaryContainer = Ink,
    background = Ivory,
    onBackground = Ink,
    surface = Ivory,
    onSurface = Ink,
    surfaceVariant = Paper,
    onSurfaceVariant = Stone,
    surfaceContainerLowest = Paper,
    surfaceContainerLow = Paper,
    surfaceContainer = Paper,
    surfaceContainerHigh = Paper,
    surfaceContainerHighest = Paper,
    outline = Hairline,
    outlineVariant = Hairline,
    secondaryContainer = Ink,          // selected chip
    onSecondaryContainer = Ivory
)

private val DarkColors = darkColorScheme(
    primary = Clay,
    onPrimary = Color(0xFF2A100A),
    primaryContainer = CharcoalCard,
    onPrimaryContainer = Parchment,
    background = Charcoal,
    onBackground = Parchment,
    surface = Charcoal,
    onSurface = Parchment,
    surfaceVariant = CharcoalCard,
    onSurfaceVariant = Sand,
    surfaceContainerLowest = CharcoalCard,
    surfaceContainerLow = CharcoalCard,
    surfaceContainer = CharcoalCard,
    surfaceContainerHigh = CharcoalCard,
    surfaceContainerHighest = CharcoalCard,
    outline = DarkLine,
    outlineVariant = DarkLine,
    secondaryContainer = Parchment,
    onSecondaryContainer = Charcoal
)

private val MuseumShapes = Shapes(
    small = RoundedCornerShape(14.dp),   // image cards
    medium = RoundedCornerShape(18.dp),   // chips
    large = RoundedCornerShape(24.dp)    // search bar, details sheet
)

@Composable
fun MuseumTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = MuseumTypography,
        shapes = MuseumShapes,
        content = content
    )
}