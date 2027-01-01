package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Exercise
import com.example.ui.displayName
import com.example.ui.theme.FitMotion

@Composable
fun RestIntervalOverlay(
    remainingSeconds: Int,
    totalSeconds: Int = 0,
    nextExercise: Exercise?,
    onAdd20Seconds: () -> Unit,
    onSkipRest: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            // Opaco: la mezcla de lima y fondo se calcula sin alfa. Con alfa
            // se transparentaba la pantalla del ejercicio y se leían dos capas
            // de texto a la vez.
            .background(
                Brush.verticalGradient(
                    listOf(
                        lerp(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.primary,
                            0.10f
                        ),
                        MaterialTheme.colorScheme.background
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        val isLandscape = maxWidth > maxHeight

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (isLandscape) 16.dp else 24.dp),
            contentAlignment = Alignment.Center
        ) {
            // En horizontal el descanso se reparte en dos columnas para que los
            // botones de +20 s y saltar no queden fuera de pantalla.
            if (isLandscape) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        RestCountdown(remainingSeconds = remainingSeconds, totalSeconds = totalSeconds)
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        NextExerciseCard(nextExercise = nextExercise)
                        Spacer(modifier = Modifier.height(16.dp))
                        RestActions(
                            onAdd20Seconds = onAdd20Seconds,
                            onSkipRest = onSkipRest
                        )
                    }
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    RestCountdown(remainingSeconds = remainingSeconds, totalSeconds = totalSeconds)
                    Spacer(modifier = Modifier.height(28.dp))
                    NextExerciseCard(nextExercise = nextExercise)
                    Spacer(modifier = Modifier.height(32.dp))
                    RestActions(
                        onAdd20Seconds = onAdd20Seconds,
                        onSkipRest = onSkipRest
                    )
                }
            }
        }
    }
}

@Composable
private fun RestCountdown(remainingSeconds: Int, totalSeconds: Int) {
    // Aro de progreso del descanso y pequeño latido del número en cada
    // segundo: el usuario ve de un vistazo cuánto queda sin mirar la cifra.
    val rawProgress = if (totalSeconds > 0) {
        (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    } else 1f
    // El aro se desliza junto al segundo que corre, igual que el cronómetro.
    val progress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = FitMotion.PROGRESS, easing = FitMotion.EaseLinear),
        label = "rest_progress"
    )
    val isFinalCount = remainingSeconds in 1..3
    val activeColor by animateColorAsState(
        targetValue = if (isFinalCount) {
            MaterialTheme.colorScheme.tertiary
        } else {
            MaterialTheme.colorScheme.primary
        },
        animationSpec = tween(durationMillis = FitMotion.STANDARD, easing = FitMotion.EaseOut),
        label = "rest_color"
    )
    val pulse = remember { Animatable(1f) }
    LaunchedEffect(remainingSeconds) {
        if (remainingSeconds > 0) {
            pulse.snapTo(1.14f)
            pulse.animateTo(1f, animationSpec = tween(FitMotion.SLOW, easing = FitMotion.EaseOut))
        }
    }
    // El sufijo ("s" en español e inglés) se mide para reservarle el mismo hueco
    // a la izquierda: así la cifra queda centrada en el aro y no el grupo.
    val suffix = stringResource(R.string.rest_seconds_suffix)
    val suffixStyle = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Black)
    val suffixWidthLayout = rememberTextMeasurer().measure(suffix, style = suffixStyle)
    val suffixWidth = with(LocalDensity.current) { suffixWidthLayout.size.width.toDp() }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.primary
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.SelfImprovement,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.rest_title),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(contentAlignment = Alignment.Center) {
            if (totalSeconds > 0) {
                val trackColor = MaterialTheme.colorScheme.surfaceVariant
                Canvas(modifier = Modifier.size(168.dp)) {
                    val stroke = 8.dp.toPx()
                    val arcSize = size.minDimension - stroke
                    val topLeft = Offset((size.width - arcSize) / 2f, (size.height - arcSize) / 2f)
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(arcSize, arcSize),
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = activeColor,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(arcSize, arcSize),
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.scale(pulse.value)
            ) {
                // Hueco igual al del sufijo: centra la cifra, no el conjunto.
                Spacer(modifier = Modifier.width(suffixWidth))
                Text(
                    text = "$remainingSeconds",
                    fontSize = 72.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = suffix,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
            }
        }

        Text(
            text = stringResource(R.string.rest_seconds_left),
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun NextExerciseCard(nextExercise: Exercise?) {
    if (nextExercise == null) return

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.rest_next),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = nextExercise.displayName(),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (nextExercise.isTimeBased) {
                    stringResource(R.string.unit_seconds_short, nextExercise.defaultDurationSeconds)
                } else {
                    stringResource(R.string.unit_reps, nextExercise.defaultReps)
                },
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun RestActions(
    onAdd20Seconds: () -> Unit,
    onSkipRest: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedButton(
            onClick = onAdd20Seconds,
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .testTag("add_20s_rest_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.primary
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(stringResource(R.string.rest_add20), fontWeight = FontWeight.SemiBold)
        }

        Button(
            onClick = onSkipRest,
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .testTag("skip_rest_button"),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(stringResource(R.string.rest_skip), fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(4.dp))
            Icon(Icons.Default.FastForward, contentDescription = null, modifier = Modifier.size(18.dp))
        }
    }
}
