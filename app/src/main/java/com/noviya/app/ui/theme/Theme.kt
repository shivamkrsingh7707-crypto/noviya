package com.noviya.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.noviya.app.data.local.NoviyaColorPalette

val MidnightBg = Color(0xFF040814)
val NavySurface = Color(0xFF0B1428)
val NavyElevated = Color(0xFF111F3D)
val NavyBorder = Color(0xFF1D3A70)
val IceWhite = Color(0xFFF8FAFC)
val SlateMuted = Color(0xFF94A3B8)

data class NoviyaThemeSpec(
    val primary: Color,
    val glow: Color,
    val heroTop: Color,
    val heroBottom: Color,
    val animationsEnabled: Boolean,
    val liquidGlassEnabled: Boolean,
    val glassIntensity: Float
)

val LocalNoviyaTheme = staticCompositionLocalOf {
    NoviyaThemeSpec(
        primary = Color(0xFF3B82F6),
        glow = Color(0xFF38BDF8),
        heroTop = Color(0xFF152C5B),
        heroBottom = Color(0xFF0A1633),
        animationsEnabled = true,
        liquidGlassEnabled = true,
        glassIntensity = 0.72f
    )
}

fun paletteSpec(
    palette: NoviyaColorPalette,
    animationsEnabled: Boolean,
    liquidGlassEnabled: Boolean,
    glassIntensity: Float
): NoviyaThemeSpec {
    return when (palette) {
        NoviyaColorPalette.ELECTRIC_BLUE -> NoviyaThemeSpec(
            primary = Color(0xFF3B82F6),
            glow = Color(0xFF38BDF8),
            heroTop = Color(0xFF152C5B),
            heroBottom = Color(0xFF0A1633),
            animationsEnabled = animationsEnabled,
            liquidGlassEnabled = liquidGlassEnabled,
            glassIntensity = glassIntensity
        )
        NoviyaColorPalette.ROYAL_INDIGO -> NoviyaThemeSpec(
            primary = Color(0xFF6366F1),
            glow = Color(0xFFA78BFA),
            heroTop = Color(0xFF251E5A),
            heroBottom = Color(0xFF110E2E),
            animationsEnabled = animationsEnabled,
            liquidGlassEnabled = liquidGlassEnabled,
            glassIntensity = glassIntensity
        )
        NoviyaColorPalette.EMERALD_TEAL -> NoviyaThemeSpec(
            primary = Color(0xFF10B981),
            glow = Color(0xFF2DD4BF),
            heroTop = Color(0xFF0E3A36),
            heroBottom = Color(0xFF071E1D),
            animationsEnabled = animationsEnabled,
            liquidGlassEnabled = liquidGlassEnabled,
            glassIntensity = glassIntensity
        )
        NoviyaColorPalette.CRIMSON_NEON -> NoviyaThemeSpec(
            primary = Color(0xFFF43F5E),
            glow = Color(0xFFFB7185),
            heroTop = Color(0xFF4A1426),
            heroBottom = Color(0xFF220913),
            animationsEnabled = animationsEnabled,
            liquidGlassEnabled = liquidGlassEnabled,
            glassIntensity = glassIntensity
        )
        NoviyaColorPalette.AMBER_GOLD -> NoviyaThemeSpec(
            primary = Color(0xFFE59A24),
            glow = Color(0xFFFBBF24),
            heroTop = Color(0xFF452C0A),
            heroBottom = Color(0xFF201405),
            animationsEnabled = animationsEnabled,
            liquidGlassEnabled = liquidGlassEnabled,
            glassIntensity = glassIntensity
        )
    }
}

@Composable
fun NoviyaTheme(
    palette: NoviyaColorPalette = NoviyaColorPalette.ELECTRIC_BLUE,
    animationsEnabled: Boolean = true,
    liquidGlassEnabled: Boolean = true,
    glassIntensity: Float = 0.72f,
    content: @Composable () -> Unit
) {
    val spec = paletteSpec(palette, animationsEnabled, liquidGlassEnabled, glassIntensity)
    val colorScheme = darkColorScheme(
        primary = spec.primary,
        onPrimary = IceWhite,
        secondary = spec.glow,
        onSecondary = MidnightBg,
        background = MidnightBg,
        onBackground = IceWhite,
        surface = NavySurface,
        onSurface = IceWhite,
        surfaceVariant = NavyElevated,
        onSurfaceVariant = SlateMuted,
        outline = NavyBorder
    )
    CompositionLocalProvider(LocalNoviyaTheme provides spec) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
