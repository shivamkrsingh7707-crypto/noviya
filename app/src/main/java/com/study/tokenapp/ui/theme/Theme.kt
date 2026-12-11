package com.study.tokenapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val PureBlack = Color(0xFF000000)
val SurfaceDark = Color(0xFF121212)
val SurfaceElevated = Color(0xFF1E1E1E)
val AmberPrimary = Color(0xFFE59A24)
val AmberHighlight = Color(0xFFF0A830)
val CrispWhite = Color(0xFFFFFFFF)
val MutedText = Color(0xFFA8A8A8)

private val StudyColorScheme = darkColorScheme(
    primary = AmberPrimary,
    onPrimary = PureBlack,
    secondary = AmberHighlight,
    onSecondary = PureBlack,
    background = PureBlack,
    onBackground = CrispWhite,
    surface = SurfaceDark,
    onSurface = CrispWhite,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = MutedText
)

@Composable
fun StudyTokenTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StudyColorScheme,
        content = content
    )
}
