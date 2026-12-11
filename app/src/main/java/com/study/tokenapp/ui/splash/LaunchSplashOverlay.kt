package com.study.tokenapp.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.study.tokenapp.ui.theme.AmberHighlight
import com.study.tokenapp.ui.theme.AmberPrimary
import com.study.tokenapp.ui.theme.CrispWhite
import com.study.tokenapp.ui.theme.PureBlack
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private fun lerpFloat(start: Float, stop: Float, fraction: Float): Float = start + (stop - start) * fraction

private val SmoothOutEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val ArcSpinEasing = CubicBezierEasing(0.45f, 0.05f, 0.55f, 0.95f)

@Composable
fun LaunchSplashOverlay(
    originBounds: Rect?,
    isContentReady: Boolean,
    onFinished: () -> Unit
) {
    val expandProgress = remember { Animatable(0f) }
    val liftProgress = remember { Animatable(0f) }
    val overlayAlpha = remember { Animatable(1f) }

    val infiniteTransition = rememberInfiniteTransition(label = "arcSpin")
    val arcRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = ArcSpinEasing)
        ),
        label = "arcAngle"
    )

    LaunchedEffect(Unit) {
        // Phase 1: Shared-element expansion from icon bounds into full screen
        expandProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 420, easing = SmoothOutEasing)
        )
        // Phase 2: Hold centered bowl-and-steam mark on black canvas
        delay(450)
        // Phase 3: Ease mark upward while scaling down & fading in rotating amber arc
        liftProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 480, easing = SmoothOutEasing)
        )
    }

    LaunchedEffect(isContentReady, liftProgress.value) {
        if (isContentReady && liftProgress.value >= 1f) {
            overlayAlpha.animateTo(0f, tween(260, easing = FastOutSlowInEasing))
            onFinished()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = overlayAlpha.value }
    ) {
        val density = LocalDensity.current
        val fullWidthPx = with(density) { maxWidth.toPx() }
        val fullHeightPx = with(density) { maxHeight.toPx() }

        val startBounds = originBounds ?: Rect(
            left = fullWidthPx * 0.38f,
            top = fullHeightPx * 0.42f,
            right = fullWidthPx * 0.62f,
            bottom = fullHeightPx * 0.42f + (fullWidthPx * 0.24f)
        )

        val t = expandProgress.value
        val curLeft = lerpFloat(startBounds.left, 0f, t)
        val curTop = lerpFloat(startBounds.top, 0f, t)
        val curWidth = lerpFloat(startBounds.width, fullWidthPx, t)
        val curHeight = lerpFloat(startBounds.height, fullHeightPx, t)
        val cornerRadius = lerpFloat(24f, 0f, t).dp

        Box(
            modifier = Modifier
                .offset { IntOffset(curLeft.roundToInt(), curTop.roundToInt()) }
                .size(
                    width = with(density) { curWidth.toDp() },
                    height = with(density) { curHeight.toDp() }
                )
                .clip(RoundedCornerShape(cornerRadius))
                .background(PureBlack),
            contentAlignment = Alignment.Center
        ) {
            val lift = liftProgress.value

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                BowlAndSteamMark(
                    modifier = Modifier
                        .size(112.dp)
                        .graphicsLayer {
                            translationY = lerpFloat(0f, -56f, lift)
                            val scale = lerpFloat(1f, 0.84f, lift)
                            scaleX = scale
                            scaleY = scale
                        }
                )

                Spacer(modifier = Modifier.height(20.dp))

                Canvas(
                    modifier = Modifier
                        .size(28.dp)
                        .graphicsLayer {
                            alpha = lift
                            rotationZ = arcRotation
                        }
                ) {
                    val strokePx = 2.5.dp.toPx()
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(Color.Transparent, AmberPrimary, AmberHighlight)
                        ),
                        startAngle = 0f,
                        sweepAngle = 255f,
                        useCenter = false,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round),
                        topLeft = Offset(strokePx / 2f, strokePx / 2f),
                        size = Size(size.width - strokePx, size.height - strokePx)
                    )
                }
            }
        }
    }
}

@Composable
private fun BowlAndSteamMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = w * 0.055f

        val bowlPath = Path().apply {
            moveTo(w * 0.18f, h * 0.54f)
            lineTo(w * 0.82f, h * 0.54f)
            cubicTo(
                w * 0.82f, h * 0.78f,
                w * 0.66f, h * 0.86f,
                w * 0.50f, h * 0.86f
            )
            cubicTo(
                w * 0.34f, h * 0.86f,
                w * 0.18f, h * 0.78f,
                w * 0.18f, h * 0.54f
            )
            close()
        }
        drawPath(
            path = bowlPath,
            color = CrispWhite,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        drawLine(
            color = CrispWhite,
            start = Offset(w * 0.38f, h * 0.91f),
            end = Offset(w * 0.62f, h * 0.91f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )

        val steamOffsets = listOf(0.35f, 0.50f, 0.65f)
        steamOffsets.forEachIndexed { index, xRatio ->
            val startX = w * xRatio
            val startY = h * 0.42f
            val endX = startX + (w * 0.06f)
            val endY = h * if (index == 1) 0.16f else 0.22f
            drawLine(
                color = if (index == 1) AmberHighlight else AmberPrimary,
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = strokeWidth * 0.85f,
                cap = StrokeCap.Round
            )
        }
    }
}
