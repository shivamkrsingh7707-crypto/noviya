package com.noviya.app.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.noviya.app.ui.theme.IceWhite
import com.noviya.app.ui.theme.LocalNoviyaTheme
import com.noviya.app.ui.theme.NavyBorder
import com.noviya.app.ui.theme.NavySurface

@Composable
fun AmbientLiquidBackdrop(modifier: Modifier = Modifier) {
    val theme = LocalNoviyaTheme.current
    androidx.compose.foundation.Canvas(modifier = modifier) {
        drawRect(color = com.noviya.app.ui.theme.MidnightBg)
        if (theme.liquidGlassEnabled) {
            val intensity = theme.glassIntensity
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(theme.primary.copy(alpha = 0.22f * intensity), Color.Transparent),
                    center = androidx.compose.ui.geometry.Offset(size.width * 0.15f, size.height * 0.18f),
                    radius = size.width * 0.75f
                ),
                center = androidx.compose.ui.geometry.Offset(size.width * 0.15f, size.height * 0.18f),
                radius = size.width * 0.75f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(theme.glow.copy(alpha = 0.18f * intensity), Color.Transparent),
                    center = androidx.compose.ui.geometry.Offset(size.width * 0.85f, size.height * 0.72f),
                    radius = size.width * 0.70f
                ),
                center = androidx.compose.ui.geometry.Offset(size.width * 0.85f, size.height * 0.72f),
                radius = size.width * 0.70f
            )
        }
    }
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    highlightBorder: Boolean = false,
    elevation: Dp = 10.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val theme = LocalNoviyaTheme.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && theme.animationsEnabled) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "glassTapScale"
    )

    val shape = RoundedCornerShape(cornerRadius)
    val intensity = theme.glassIntensity
    val glassAlpha = if (theme.liquidGlassEnabled) (0.22f + intensity * 0.42f) else 0.96f

    val borderBrush = if (theme.liquidGlassEnabled) {
        Brush.linearGradient(
            listOf(
                IceWhite.copy(alpha = (if (highlightBorder) 0.55f else 0.30f) * intensity.coerceAtLeast(0.4f)),
                theme.glow.copy(alpha = (if (highlightBorder) 0.65f else 0.30f) * intensity.coerceAtLeast(0.4f)),
                NavyBorder.copy(alpha = 0.45f)
            )
        )
    } else {
        Brush.linearGradient(listOf(NavyBorder, NavyBorder))
    }

    val bgBrush = if (theme.liquidGlassEnabled) {
        Brush.linearGradient(
            listOf(
                theme.heroTop.copy(alpha = glassAlpha * 0.78f),
                NavySurface.copy(alpha = glassAlpha * 0.92f),
                theme.heroBottom.copy(alpha = glassAlpha * 0.85f)
            )
        )
    } else {
        Brush.linearGradient(listOf(NavySurface, NavySurface))
    }

    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
    } else {
        Modifier
    }

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .then(clickModifier),
        shape = shape,
        color = Color.Transparent,
        shadowElevation = if (theme.liquidGlassEnabled) elevation else 2.dp,
        border = BorderStroke(1.2.dp, borderBrush)
    ) {
        Box(
            modifier = Modifier.background(bgBrush),
            content = content
        )
    }
}

@Composable
fun LiquidGlassFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    LiquidGlassCard(
        modifier = modifier,
        cornerRadius = 28.dp,
        highlightBorder = true,
        elevation = 14.dp,
        onClick = onClick
    ) {
        Box(
            modifier = Modifier.background(Color.Transparent),
            content = content
        )
    }
}
