package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.LiveRegionMode
import com.example.R
import com.example.ui.theme.FitMotion

@Composable
fun CircularTimerView(
    remainingSeconds: Int,
    totalSeconds: Int,
    isPaused: Boolean,
    modifier: Modifier = Modifier,
    diameter: Dp = 190.dp
) {
    val scale = diameter.value / 190f

    val progress = if (totalSeconds > 0) {
        (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    } else 0f

    // Barrido continuo: el arco acompaña al segundo que corre en vez de saltar
    // con un resorte que rebotaba en cada tic.
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = FitMotion.PROGRESS, easing = FitMotion.EaseLinear),
        label = "timer_progress"
    )

    val isUrgent = remainingSeconds <= 3 && remainingSeconds > 0
    val activeColor by animateColorAsState(
        targetValue = if (isUrgent) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
        animationSpec = tween(durationMillis = FitMotion.STANDARD, easing = FitMotion.EaseOut),
        label = "timer_color"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    // Pulso suave en los últimos segundos: el número y el aro laten una vez
    // por segundo para avisar sin asustar. Se detiene en pausa.
    val pulse = if (isUrgent && !isPaused) {
        val transition = rememberInfiniteTransition(label = "timer_pulse")
        val value by transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.045f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = FitMotion.PULSE, easing = FitMotion.EaseLinear),
                repeatMode = RepeatMode.Reverse
            ),
            label = "timer_pulse_value"
        )
        value
    } else 1f

    Box(
        modifier = modifier
            .size(diameter)
            .graphicsLayer {
                scaleX = pulse
                scaleY = pulse
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size((diameter.value * 0.947f).dp)) {
            val strokeWidth = 12.dp.toPx() * scale
            val arcSize = size.width - strokeWidth
            val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

            // Background track
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = Size(arcSize, arcSize),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Progress arc
            drawArc(
                color = activeColor,
                startAngle = -90f,
                sweepAngle = animatedProgress * 360f,
                useCenter = false,
                topLeft = topLeft,
                size = Size(arcSize, arcSize),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$remainingSeconds",
                fontSize = (54f * scale).coerceAtLeast(28f).sp,
                fontWeight = FontWeight.Black,
                color = activeColor,
                modifier = Modifier.semantics {
                    liveRegion = LiveRegionMode.Polite
                }
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (isPaused) {
                    stringResource(R.string.timer_paused)
                } else {
                    stringResource(R.string.timer_seconds)
                },
                fontSize = (12f * scale).coerceAtLeast(8f).sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                color = if (isPaused) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
