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
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    highlightBorder: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val theme = LocalNoviyaTheme.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && theme.animationsEnabled) 0.965f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "glassTapScale"
    )

    val shape = RoundedCornerShape(cornerRadius)
    val glassAlpha = if (theme.liquidGlassEnabled) 0.35f + (theme.glassIntensity * 0.30f) else 0.96f

    val borderBrush = if (theme.liquidGlassEnabled) {
        Brush.linearGradient(
            listOf(
                IceWhite.copy(alpha = if (highlightBorder) 0.42f else 0.24f),
                theme.glow.copy(alpha = if (highlightBorder) 0.55f else 0.22f),
                NavyBorder.copy(alpha = 0.5f)
            )
        )
    } else {
        Brush.linearGradient(listOf(NavyBorder, NavyBorder))
    }

    val bgBrush = if (theme.liquidGlassEnabled) {
        Brush.linearGradient(
            listOf(
                theme.heroTop.copy(alpha = glassAlpha * 0.65f),
                NavySurface.copy(alpha = glassAlpha)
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
        border = BorderStroke(1.dp, borderBrush)
    ) {
        Box(
            modifier = Modifier.background(bgBrush),
            content = content
        )
    }
}
