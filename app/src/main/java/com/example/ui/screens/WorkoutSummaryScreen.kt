package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.example.R
import com.example.data.model.WorkoutPlan
import com.example.ui.displayTitle
import com.example.ui.theme.FitMotion
import com.example.ui.theme.GymAmber
import com.example.ui.theme.GymCoral
import com.example.ui.theme.GymLime
import com.example.ui.viewmodel.ActiveWorkoutUiState
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun WorkoutSummaryScreen(
    state: ActiveWorkoutUiState,
    onMarkEffort: (String) -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val plan = state.plan
    val durationMinutes = state.elapsedTotalSeconds / 60
    val durationSeconds = state.elapsedTotalSeconds % 60
    val formattedDuration = String.format("%02d:%02d", durationMinutes, durationSeconds)

    val calories = ((plan?.estimatedCalories?.toFloat() ?: 60f) *
            (state.exercisesCompletedCount.toFloat() / (plan?.exercises?.size?.toFloat() ?: 1f)))
        .toInt()
        .coerceAtLeast(if (state.exercisesCompletedCount > 0) 15 else 0)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        ConfettiEffect()

        if (maxWidth > maxHeight) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    SummaryHeader(plan = plan, compact = true)
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SummaryMetrics(
                        duration = formattedDuration,
                        calories = calories,
                        completed = state.exercisesCompletedCount,
                        total = plan?.exercises?.size ?: 0
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    EffortSelector(onMarkEffort = onMarkEffort)
                    Spacer(modifier = Modifier.height(14.dp))
                    SummarySavedNote()
                    Spacer(modifier = Modifier.height(16.dp))
                    SummaryFinishButton(onFinish = onFinish)
                }
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                SummaryHeader(plan = plan, compact = false)
                Spacer(modifier = Modifier.height(28.dp))
                SummaryMetrics(
                    duration = formattedDuration,
                    calories = calories,
                    completed = state.exercisesCompletedCount,
                    total = plan?.exercises?.size ?: 0
                )
                Spacer(modifier = Modifier.height(24.dp))
                EffortSelector(onMarkEffort = onMarkEffort)
                Spacer(modifier = Modifier.height(24.dp))
                SummarySavedNote()
                Spacer(modifier = Modifier.height(32.dp))
                SummaryFinishButton(onFinish = onFinish)
            }
        }
    }
}

@Composable
private fun SummaryHeader(plan: WorkoutPlan?, compact: Boolean) {
    var started by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (started) 1f else 0.5f,
        animationSpec = spring(dampingRatio = FitMotion.SOFT_DAMPING, stiffness = FitMotion.SOFT_STIFFNESS),
        label = "trophy_scale"
    )

    LaunchedEffect(Unit) { started = true }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier
                .size(if (compact) 64.dp else 90.dp)
                .scale(scale),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(if (compact) 34.dp else 48.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(if (compact) 10.dp else 20.dp))
        Text(
            text = stringResource(R.string.summary_done),
            fontSize = 13.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.5.sp,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.summary_great),
            fontSize = if (compact) 22.sp else 26.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = plan?.displayTitle() ?: "",
            fontSize = if (compact) 16.sp else 18.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SummaryMetrics(duration: String, calories: Int, completed: Int, total: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        MetricCard(label = stringResource(R.string.summary_duration), value = duration, icon = Icons.Default.Timer)
        MetricCard(label = stringResource(R.string.summary_calories), value = "$calories", icon = Icons.Default.LocalFireDepartment)
        MetricCard(label = stringResource(R.string.summary_exercises), value = "$completed/$total", icon = Icons.Default.CheckCircle)
    }
}

@Composable
private fun MetricCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        AnimatedNumberText(value = value)
    }
}

@Composable
private fun AnimatedNumberText(value: String) {
    var visibleChars by remember { mutableIntStateOf(0) }
    LaunchedEffect(value) {
        visibleChars = 0
        value.forEachIndexed { index, _ ->
            kotlinx.coroutines.delay(30)
            visibleChars = index + 1
        }
    }
    Text(
        text = value.take(visibleChars),
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun SummarySavedNote() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.summary_saved),
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SummaryFinishButton(onFinish: () -> Unit) {
    Button(
        onClick = onFinish,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Text(
            text = stringResource(R.string.summary_back_home),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/** Duración del confeti antes de desvanecerse, en segundos. */
private const val CONFETTI_DURATION_S = 4.5f

@Composable
private fun ConfettiEffect() {
    val confettiCount = 48
    val colors = listOf(GymLime, GymAmber, GymCoral, Color.White)
    val confettiList = remember {
        List(confettiCount) {
            ConfettiPiece(
                x = Random.nextFloat(),
                y = Random.nextFloat() * -0.6f,
                color = colors.random(),
                // Caída en fracciones de pantalla por segundo: igual en
                // cualquier móvil, no depende de los fotogramas por segundo.
                speed = Random.nextFloat() * 0.16f + 0.10f,
                rotationSpeed = Random.nextFloat() * 260f + 120f,
                sway = Random.nextFloat() * 0.03f + 0.01f,
                phase = Random.nextFloat() * 6.28f,
                sizeDp = 6f + Random.nextFloat() * 5f
            )
        }
    }
    var time by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        var last = 0L
        while (time < CONFETTI_DURATION_S) {
            withFrameNanos { now ->
                if (last != 0L) {
                    time += ((now - last) / 1_000_000_000.0).toFloat()
                }
                last = now
            }
        }
    }

    // Se desvanece en el último segundo y deja de dibujar: antes el confeti
    // seguía cayendo para siempre y gastaba batería en la pantalla de resumen.
    val alpha = (1f - (time - (CONFETTI_DURATION_S - 1.2f)) / 1.2f).coerceIn(0f, 1f)
    if (alpha <= 0f) return

    Canvas(modifier = Modifier.fillMaxSize()) {
        confettiList.forEach { piece ->
            val currentY = (piece.y + time * piece.speed) % 1.2f
            val currentX = (piece.x + sin(time * 1.8f + piece.phase) * piece.sway)
                .coerceIn(0f, 1f)
            val center = Offset(currentX * size.width, currentY * size.height)
            rotate(piece.phase * 50f + time * piece.rotationSpeed, pivot = center) {
                val side = piece.sizeDp.dp.toPx()
                drawRect(
                    color = piece.color.copy(alpha = alpha),
                    topLeft = Offset(center.x - side / 2f, center.y - side / 2f),
                    size = Size(side, side * 0.6f)
                )
            }
        }
    }
}

private data class ConfettiPiece(
    val x: Float,
    val y: Float,
    val color: Color,
    val speed: Float,
    val rotationSpeed: Float,
    val sway: Float,
    val phase: Float,
    val sizeDp: Float
)

/**
 * ¿Cómo te resultó? Tres botones grandes; la respuesta se guarda con la
 * sesión y adapta el nivel recomendado de las próximas rutinas.
 */
@Composable
private fun EffortSelector(onMarkEffort: (String) -> Unit) {
    var chosen by remember { mutableStateOf<String?>(null) }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = if (chosen == null) {
                stringResource(R.string.summary_effort_question)
            } else {
                stringResource(R.string.summary_effort_thanks)
            },
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(
                "facil" to R.string.summary_effort_easy,
                "bien" to R.string.summary_effort_good,
                "duro" to R.string.summary_effort_hard
            ).forEach { (value, labelRes) ->
                val selected = chosen == value
                val container by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.surface,
                    animationSpec = tween(FitMotion.STANDARD, easing = FitMotion.EaseOut),
                    label = "effort_container"
                )
                val borderColor by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outline,
                    animationSpec = tween(FitMotion.STANDARD, easing = FitMotion.EaseOut),
                    label = "effort_border"
                )
                val contentColor by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurface,
                    animationSpec = tween(FitMotion.STANDARD, easing = FitMotion.EaseOut),
                    label = "effort_content"
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = container,
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clickable {
                            chosen = value
                            onMarkEffort(value)
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(labelRes),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = contentColor
                        )
                    }
                }
            }
        }
    }
}
