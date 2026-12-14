package com.noviya.app.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noviya.app.ui.theme.IceWhite
import com.noviya.app.ui.theme.LocalNoviyaTheme
import com.noviya.app.ui.theme.MidnightBg
import kotlinx.coroutines.delay

private val SnapEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

@Composable
fun LaunchSplashOverlay(onFinished: () -> Unit) {
    val theme = LocalNoviyaTheme.current
    val scale = remember { Animatable(if (theme.animationsEnabled) 0.88f else 1f) }
    val alpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        if (!theme.animationsEnabled) {
            onFinished()
            return@LaunchedEffect
        }
        scale.animateTo(1f, tween(durationMillis = 120, easing = SnapEasing))
        delay(50)
        alpha.animateTo(0f, tween(durationMillis = 100, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { this.alpha = alpha.value }
            .background(
                Brush.verticalGradient(
                    listOf(theme.heroTop.copy(alpha = 0.45f), MidnightBg, MidnightBg)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
        ) {
            Canvas(modifier = Modifier.size(92.dp)) {
                val w = size.width
                val h = size.height

                val shield = Path().apply {
                    moveTo(w * 0.50f, h * 0.10f)
                    lineTo(w * 0.88f, h * 0.30f)
                    lineTo(w * 0.88f, h * 0.70f)
                    lineTo(w * 0.50f, h * 0.90f)
                    lineTo(w * 0.12f, h * 0.70f)
                    lineTo(w * 0.12f, h * 0.30f)
                    close()
                }
                drawPath(path = shield, color = theme.primary.copy(alpha = 0.22f))
                drawPath(
                    path = shield,
                    color = theme.glow,
                    style = Stroke(width = w * 0.04f, join = StrokeJoin.Round)
                )

                val diamond = Path().apply {
                    moveTo(w * 0.50f, h * 0.24f)
                    lineTo(w * 0.61f, h * 0.38f)
                    lineTo(w * 0.50f, h * 0.52f)
                    lineTo(w * 0.39f, h * 0.38f)
                    close()
                }
                drawPath(path = diamond, color = theme.glow)

                val book = Path().apply {
                    moveTo(w * 0.26f, h * 0.56f)
                    quadraticTo(w * 0.38f, h * 0.50f, w * 0.50f, h * 0.59f)
                    quadraticTo(w * 0.62f, h * 0.50f, w * 0.74f, h * 0.56f)
                    lineTo(w * 0.74f, h * 0.75f)
                    quadraticTo(w * 0.62f, h * 0.69f, w * 0.50f, h * 0.77f)
                    quadraticTo(w * 0.38f, h * 0.69f, w * 0.26f, h * 0.75f)
                    close()
                }
                drawPath(
                    path = book,
                    color = IceWhite,
                    style = Stroke(width = w * 0.045f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawLine(
                    color = theme.glow,
                    start = Offset(w * 0.50f, h * 0.59f),
                    end = Offset(w * 0.50f, h * 0.77f),
                    strokeWidth = w * 0.035f,
                    cap = StrokeCap.Round
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Noviya",
                color = IceWhite,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
