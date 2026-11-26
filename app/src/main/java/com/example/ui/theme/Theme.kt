package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class MathVisualColors(
    val palette: AppPalette,
    val spec: FlatPaletteSpec,
    val exoticViolet: Color,
    val exoticVioletContainer: Color,
    val canvasDot: Color,
    val orbitPalette: List<Color>,
    val isDark: Boolean
)

val LocalMathColors = staticCompositionLocalOf {
    val defaultSpec = AppPalette.ATER_SANGUIS.spec
    MathVisualColors(
        palette = AppPalette.ATER_SANGUIS,
        spec = defaultSpec,
        exoticViolet = defaultSpec.exotic,
        exoticVioletContainer = defaultSpec.exoticSoft,
        canvasDot = defaultSpec.stippleDot,
        orbitPalette = defaultSpec.orbitPalette,
        isDark = defaultSpec.isDark
    )
}

/** Razor-sharp 0dp window geometry matching classic CRT RPG grimoire frames. */
private val GrimoireShapes = Shapes(
    extraSmall = RoundedCornerShape(0.dp),
    small = RoundedCornerShape(0.dp),
    medium = RoundedCornerShape(0.dp),
    large = RoundedCornerShape(0.dp),
    extraLarge = RoundedCornerShape(0.dp)
)

private fun FlatPaletteSpec.toColorScheme() = if (isDark) {
    darkColorScheme(
        primary = titleGold,
        onPrimary = sheetBg,
        primaryContainer = accentSoft,
        onPrimaryContainer = ink,
        secondary = accent,
        onSecondary = onAccent,
        secondaryContainer = accentSoft,
        onSecondaryContainer = ink,
        tertiary = secondary,
        onTertiary = onSecondary,
        tertiaryContainer = secondarySoft,
        onTertiaryContainer = ink,
        background = paperBg,
        onBackground = ink,
        surface = paperBg,
        onSurface = ink,
        surfaceVariant = headerBand,
        onSurfaceVariant = inkMuted,
        surfaceContainerLowest = sheetBg,
        surfaceContainerLow = sheetBg,
        surfaceContainer = headerBand,
        surfaceContainerHigh = fieldBg,
        outline = border,
        outlineVariant = divider,
        error = accent,
        onError = onAccent
    )
} else {
    lightColorScheme(
        primary = titleGold,
        onPrimary = sheetBg,
        primaryContainer = accentSoft,
        onPrimaryContainer = ink,
        secondary = accent,
        onSecondary = onAccent,
        secondaryContainer = accentSoft,
        onSecondaryContainer = ink,
        tertiary = secondary,
        onTertiary = onSecondary,
        tertiaryContainer = secondarySoft,
        onTertiaryContainer = ink,
        background = paperBg,
        onBackground = ink,
        surface = paperBg,
        onSurface = ink,
        surfaceVariant = headerBand,
        onSurfaceVariant = inkMuted,
        surfaceContainerLowest = sheetBg,
        surfaceContainerLow = sheetBg,
        surfaceContainer = headerBand,
        surfaceContainerHigh = fieldBg,
        outline = border,
        outlineVariant = divider,
        error = accent,
        onError = onAccent
    )
}

@Composable
fun AutomorphTheme(
    palette: AppPalette = AppPalette.ATER_SANGUIS,
    content: @Composable () -> Unit
) {
    val spec = palette.spec
    val colorScheme = spec.toColorScheme()
    val mathColors = MathVisualColors(
        palette = palette,
        spec = spec,
        exoticViolet = spec.exotic,
        exoticVioletContainer = spec.exoticSoft,
        canvasDot = spec.stippleDot,
        orbitPalette = spec.orbitPalette,
        isDark = spec.isDark
    )

    CompositionLocalProvider(LocalMathColors provides mathColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AutomorphTypography,
            shapes = GrimoireShapes,
            content = content
        )
    }
}
