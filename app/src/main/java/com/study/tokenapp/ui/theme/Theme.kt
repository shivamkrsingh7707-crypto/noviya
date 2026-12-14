package com.study.tokenapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val MidnightBg = Color(0xFF040814)
val NavySurface = Color(0xFF0B1428)
val NavyElevated = Color(0xFF111F3D)
val NavyHeroTop = Color(0xFF152C5B)
val NavyHeroBottom = Color(0xFF0A1633)
val NavyBorder = Color(0xFF1D3A70)
val ElectricBlue = Color(0xFF3B82F6)
val CyanGlow = Color(0xFF38BDF8)
val IceWhite = Color(0xFFF8FAFC)
val SlateMuted = Color(0xFF94A3B8)

private val StudyColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = IceWhite,
    secondary = CyanGlow,
    onSecondary = MidnightBg,
    background = MidnightBg,
    onBackground = IceWhite,
    surface = NavySurface,
    onSurface = IceWhite,
    surfaceVariant = NavyElevated,
    onSurfaceVariant = SlateMuted,
    outline = NavyBorder
)

@Composable
fun StudyTokenTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StudyColorScheme,
        content = content
    )
}
