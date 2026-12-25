package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AuraShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun AuraDeskTheme(
    themeId: AuraThemeId = AuraThemeId.EMERALD_PRISM,
    perfMode: AuraPerfMode = AuraPerfMode.ADRENO_308,
    content: @Composable () -> Unit,
) {
    val palette = remember(themeId) { AuraPalettes.forId(themeId) }
    val colorScheme = remember(palette) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = Color(0xFF040712),
            secondary = palette.positive,
            onSecondary = Color(0xFF040712),
            background = palette.bgDeep,
            onBackground = palette.textPrimary,
            surface = palette.glassBg,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.glassBgStrong,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.glassBorder,
            error = palette.danger,
        )
    }

    CompositionLocalProvider(
        LocalAuraPalette provides palette,
        LocalAuraPerfMode provides perfMode,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AuraTypography,
            shapes = AuraShapes,
            content = content,
        )
    }
}
