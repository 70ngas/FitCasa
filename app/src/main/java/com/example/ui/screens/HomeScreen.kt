package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import kotlinx.coroutines.launch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.WorkoutEntity
import com.example.data.model.IntensityLevel
import com.example.data.model.WeeklyPlan
import com.example.data.model.WorkoutPlan
import com.example.ui.components.WeeklyCaloriesChart
import com.example.ui.displayTitle
import com.example.ui.theme.FitMotion
import com.example.ui.rememberAppLocale
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun HomeScreen(
    streakDays: Int,
    totalMinutes: Int,
    totalCalories: Int,
    recentWorkouts: List<WorkoutEntity>,
    onOpenProfile: () -> Unit,
    onStartQuickWorkout: () -> Unit,
    surprisePlan: WorkoutPlan?,
    onRollSurprise: (IntensityLevel?) -> Unit,
    onStartSurprise: () -> Unit,
    weeklyPlan: WeeklyPlan?,
    availableUpdateVersion: String? = null,
    adaptedIntensity: IntensityLevel,
    onSaveWeeklyPlan: (Set<Int>, Int, IntensityLevel, Int) -> Unit,
    onStartTodayPlan: () -> Unit,
    onNavigateToHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showSurpriseDialog by remember { mutableStateOf(false) }
    var showWeeklyPlanDialog by remember { mutableStateOf(false) }

    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    if (showWeeklyPlanDialog) {
        WeeklyPlanDialog(
            current = weeklyPlan,
            onSave = { days, minutes, intensity, reminderHour ->
                onSaveWeeklyPlan(days, minutes, intensity, reminderHour)
                if (reminderHour >= 0 && Build.VERSION.SDK_INT >= 33) {
                    notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                showWeeklyPlanDialog = false
            },
            onDismiss = { showWeeklyPlanDialog = false }
        )
    }

    if (showSurpriseDialog) {
        SurpriseDialog(
            plan = surprisePlan,
            onRoll = onRollSurprise,
            onStart = {
                showSurpriseDialog = false
                onStartSurprise()
            },
            onDismiss = { showSurpriseDialog = false }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        // Top Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.home_brand),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 2.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(R.string.home_title),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        // Perfil y racha, a la derecha del título
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = onOpenProfile,
                                modifier = Modifier.testTag("profile_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AccountCircle,
                                    contentDescription = stringResource(R.string.home_profile),
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }

                            // Streak chip
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                modifier = Modifier.testTag("streak_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Whatshot,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = pluralStringResource(R.plurals.home_streak_days, streakDays, streakDays),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Stats summary banner
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickStatItem(
                            icon = Icons.Default.Timer,
                            label = stringResource(R.string.home_stat_minutes),
                            value = "$totalMinutes",
                            modifier = Modifier.weight(1f)
                        )
                        QuickStatItem(
                            icon = Icons.Default.LocalFireDepartment,
                            label = stringResource(R.string.home_stat_calories),
                            value = "$totalCalories",
                            modifier = Modifier.weight(1f)
                        )
                        QuickStatItem(
                            icon = Icons.Default.FitnessCenter,
                            label = stringResource(R.string.home_stat_sessions),
                            value = "${recentWorkouts.size}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Aviso de version nueva: visible sin entrar en el perfil
        if (availableUpdateVersion != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                        .clickable { onOpenProfile() }
                        .testTag("update_banner"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(
                                R.string.home_update_available,
                                availableUpdateVersion
                            ),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }

        // Quick Daily Workout Hero Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .testTag("quick_workout_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = stringResource(R.string.home_recommended_today),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = stringResource(R.string.home_quick_title),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = stringResource(R.string.home_quick_desc),
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(
                                    R.string.home_quick_meta_adapted,
                                    stringResource(adaptedIntensity.nameRes)
                                ),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Button(
                            onClick = onStartQuickWorkout,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("start_quick_workout_btn")
                        ) {
                            Text(stringResource(R.string.home_start), fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Modo sorpresa: entrada que abre la ventana del dado
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .clickable { showSurpriseDialog = true }
                    .testTag("surprise_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Casino,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.home_surprise_title),
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = stringResource(R.string.home_surprise_desc),
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                            lineHeight = 17.sp
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }

        // Plan semanal: la semana de un vistazo, hoy destacado
        item {
            WeeklyPlanCard(
                plan = weeklyPlan,
                onCreateOrEdit = { showWeeklyPlanDialog = true },
                onStartToday = onStartTodayPlan
            )
        }

        // Section: Gráfico semanal de kilocalorías (tipo fitness)
        item {
            WeeklyCaloriesChart(
                history = recentWorkouts,
                onSeeAll = onNavigateToHistory,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .testTag("weekly_calories_chart")
            )
        }

        // Section: Historial Reciente
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text(
                    text = stringResource(R.string.home_recent),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (recentWorkouts.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.FitnessCenter,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.home_empty_title),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.home_empty_desc),
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 18.sp
                            )
                        }
                    }
                } else {
                    recentWorkouts.take(4).forEach { record ->
                        RecentWorkoutItem(record = record)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun QuickStatItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        // Icono a la izquierda y cifra+etiqueta a la derecha: la fila de tres
        // tarjetas ocupa la mitad de alto y deja sitio al gráfico semanal.
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = value,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = label,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    lineHeight = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun RecentWorkoutItem(record: WorkoutEntity) {
    val formatter = SimpleDateFormat(stringResource(R.string.home_date_pattern), rememberAppLocale())
    val dateText = formatter.format(Date(record.dateMillis))
    val minutes = (record.durationSeconds / 60).coerceAtLeast(1)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(38.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Whatshot,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = record.displayTitle(),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(
                        R.string.home_record_meta,
                        dateText,
                        minutes,
                        record.caloriesBurned
                    ),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = stringResource(
                        R.string.home_record_exercises,
                        record.exercisesCompleted,
                        record.totalExercises
                    ),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

/**
 * Ventana del modo sorpresa: un dado grande que rueda al tirar y luego
 * revela la rutina generada. Tirar de nuevo o empezar; nada arranca
 * sin el toque del usuario.
 */
@Composable
private fun SurpriseDialog(
    plan: WorkoutPlan?,
    onRoll: (IntensityLevel?) -> Unit,
    onStart: () -> Unit,
    onDismiss: () -> Unit
) {
    var rolling by remember { mutableStateOf(false) }
    var chosenIntensity by remember { mutableStateOf<IntensityLevel?>(null) }
    var face by remember { mutableIntStateOf(5) }
    var revealed by remember { mutableStateOf(false) }

    // Giro completo del dado mientras se agita: dos vueltas seguidas y un
    // rebote al caer, en vez de un simple vaivén de 14 grados.
    val diceRotation = remember { Animatable(0f) }
    LaunchedEffect(rolling) {
        if (rolling) {
            val spin = launch {
                diceRotation.animateTo(
                    targetValue = diceRotation.value + 720f,
                    animationSpec = tween(durationMillis = FitMotion.DICE_SPIN, easing = FitMotion.EaseLinear)
                )
            }
            val end = System.currentTimeMillis() + FitMotion.DICE_SPIN
            while (System.currentTimeMillis() < end) {
                face = (1..6).random()
                delay(70)
            }
            spin.join()
            rolling = false
            revealed = true
        }
    }

    val diceScale by animateFloatAsState(
        targetValue = if (rolling) 1.16f else 1f,
        animationSpec = spring(
            dampingRatio = FitMotion.BOUNCY_DAMPING,
            stiffness = FitMotion.BOUNCY_STIFFNESS
        ),
        label = "dice_scale"
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("surprise_dialog")
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.home_surprise_title),
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(18.dp))
                DiceFace(
                    face = face,
                    modifier = Modifier
                        .size(118.dp)
                        .scale(diceScale)
                        .rotate(diceRotation.value)
                )
                Spacer(modifier = Modifier.height(18.dp))
                AnimatedContent(
                    targetState = if (revealed && plan != null && !rolling) plan else null,
                    transitionSpec = {
                        (fadeIn(tween(FitMotion.STANDARD)) + scaleIn(
                            initialScale = 0.9f,
                            animationSpec = tween(FitMotion.STANDARD, easing = FitMotion.EaseOut)
                        )) togetherWith fadeOut(tween(FitMotion.QUICK))
                    },
                    label = "surprise_result"
                ) { result ->
                    if (result != null) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = stringResource(result.bodyPart.nameRes),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(
                                    R.string.home_surprise_meta,
                                    stringResource(result.intensity.nameRes),
                                    result.targetDurationMinutes,
                                    result.exercises.size
                                ),
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.home_surprise_desc),
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                            lineHeight = 19.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IntensityChoiceChip(
                            label = stringResource(R.string.home_surprise_any),
                            selected = chosenIntensity == null,
                            onClick = { chosenIntensity = null },
                            modifier = Modifier.weight(1f)
                        )
                        IntensityChoiceChip(
                            label = stringResource(IntensityLevel.PRINCIPIANTE.nameRes),
                            selected = chosenIntensity == IntensityLevel.PRINCIPIANTE,
                            onClick = { chosenIntensity = IntensityLevel.PRINCIPIANTE },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IntensityChoiceChip(
                            label = stringResource(IntensityLevel.INTERMEDIO.nameRes),
                            selected = chosenIntensity == IntensityLevel.INTERMEDIO,
                            onClick = { chosenIntensity = IntensityLevel.INTERMEDIO },
                            modifier = Modifier.weight(1f)
                        )
                        IntensityChoiceChip(
                            label = stringResource(IntensityLevel.AVANZADO.nameRes),
                            selected = chosenIntensity == IntensityLevel.AVANZADO,
                            onClick = { chosenIntensity = IntensityLevel.AVANZADO },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                if (revealed && plan != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        androidx.compose.material3.OutlinedButton(
                            onClick = {
                                revealed = false
                                onRoll(chosenIntensity)
                                rolling = true
                            },
                            enabled = !rolling,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("reroll_surprise_btn")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.home_surprise_reroll), fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = onStart,
                            enabled = !rolling,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("start_surprise_btn")
                        ) {
                            Text(stringResource(R.string.home_start), fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                } else {
                    Button(
                        onClick = {
                            onRoll(chosenIntensity)
                            rolling = true
                        },
                        enabled = !rolling,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("roll_surprise_btn")
                    ) {
                        Icon(Icons.Default.Casino, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            stringResource(R.string.home_surprise_roll),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}

/** Cara de dado dibujada con puntos, en carbón y lima. */
@Composable
private fun DiceFace(face: Int, modifier: Modifier = Modifier) {
    val positions = when (face) {
        1 -> listOf(4)
        2 -> listOf(0, 8)
        3 -> listOf(0, 4, 8)
        4 -> listOf(0, 2, 6, 8)
        5 -> listOf(0, 2, 4, 6, 8)
        else -> listOf(0, 2, 3, 5, 6, 8)
    }
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            for (row in 0..2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    for (col in 0..2) {
                        val index = row * 3 + col
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(
                                    if (index in positions) MaterialTheme.colorScheme.primary
                                    else Color.Transparent
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IntensityChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val container by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.background,
        animationSpec = tween(FitMotion.STANDARD, easing = FitMotion.EaseOut),
        label = "chip_container"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.outline,
        animationSpec = tween(FitMotion.STANDARD, easing = FitMotion.EaseOut),
        label = "chip_border"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(FitMotion.STANDARD, easing = FitMotion.EaseOut),
        label = "chip_content"
    )
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = container,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .height(44.dp)
            .clickable { onClick() }
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp)
        )
    }
}

@Composable
private fun WeeklyPlanCard(
    plan: WeeklyPlan?,
    onCreateOrEdit: () -> Unit,
    onStartToday: () -> Unit
) {
    val today = WeeklyPlan.todayWeekday()
    val todayZone = plan?.zoneFor(today)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .testTag("weekly_plan_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = stringResource(R.string.home_week_title),
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (plan == null) {
                Text(
                    text = stringResource(R.string.home_week_desc),
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onCreateOrEdit,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("create_weekly_plan_btn")
                ) {
                    Text(stringResource(R.string.home_week_create), fontWeight = FontWeight.Bold)
                }
            } else {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val letters = stringResource(R.string.home_week_letters).split(",")
                    for (day in 1..7) {
                        val isTraining = day in plan.trainingDays
                        val isToday = day == today
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isToday && isTraining -> MaterialTheme.colorScheme.primary
                                            isTraining -> MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                            else -> Color.Transparent
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = letters.getOrNull(day - 1) ?: "",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    color = when {
                                        isToday && isTraining -> MaterialTheme.colorScheme.onPrimary
                                        isTraining -> MaterialTheme.colorScheme.onSurface
                                        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                                    }
                                )
                            }
                            if (isToday) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (todayZone != null) {
                        stringResource(
                            R.string.home_week_today,
                            stringResource(todayZone.nameRes),
                            plan.minutesPerSession
                        )
                    } else {
                        stringResource(R.string.home_week_rest)
                    },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.OutlinedButton(
                        onClick = onCreateOrEdit,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("edit_weekly_plan_btn")
                    ) {
                        Text(stringResource(R.string.home_week_edit), fontWeight = FontWeight.Bold)
                    }
                    if (todayZone != null) {
                        Button(
                            onClick = onStartToday,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("start_today_plan_btn")
                        ) {
                            Text(stringResource(R.string.home_start), fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

/**
 * Ventana de planificación: días de la semana, minutos por sesión e
 * intensidad. Al guardar, la app reparte las zonas sin repetir músculo
 * en días seguidos.
 */
@Composable
private fun WeeklyPlanDialog(
    current: WeeklyPlan?,
    onSave: (Set<Int>, Int, IntensityLevel, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var days by remember {
        mutableStateOf(current?.trainingDays ?: setOf(1, 3, 5))
    }
    var minutes by remember {
        mutableIntStateOf(current?.minutesPerSession ?: 15)
    }
    var intensity by remember {
        mutableStateOf(current?.intensity ?: IntensityLevel.PRINCIPIANTE)
    }
    var reminderHour by remember {
        mutableIntStateOf(current?.reminderHour ?: 18)
    }
    val letters = stringResource(R.string.home_week_letters).split(",")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("weekly_plan_dialog")
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = stringResource(R.string.home_week_title),
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.home_week_days),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    for (day in 1..7) {
                        val selected = day in days
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.background
                                )
                                .clickable {
                                    days = if (selected) days - day else days + day
                                }
                                .testTag("week_day_$day"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letters.getOrNull(day - 1) ?: "",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = stringResource(R.string.home_week_minutes),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(10, 15, 20, 30).forEach { option ->
                        IntensityChoiceChip(
                            label = stringResource(R.string.home_week_minutes_value, option),
                            selected = minutes == option,
                            onClick = { minutes = option },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = stringResource(R.string.home_week_intensity),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IntensityLevel.values().forEach { level ->
                        IntensityChoiceChip(
                            label = stringResource(level.nameRes),
                            selected = intensity == level,
                            onClick = { intensity = level },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = stringResource(R.string.home_week_reminder),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(7, 12, 18, 20).forEach { hour ->
                        IntensityChoiceChip(
                            label = stringResource(R.string.home_week_reminder_hour, hour),
                            selected = reminderHour == hour,
                            onClick = { reminderHour = hour },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    IntensityChoiceChip(
                        label = stringResource(R.string.home_week_reminder_none),
                        selected = reminderHour < 0,
                        onClick = { reminderHour = -1 },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(22.dp))
                Button(
                    onClick = { onSave(days, minutes, intensity, reminderHour) },
                    enabled = days.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("save_weekly_plan_btn")
                ) {
                    Text(
                        stringResource(R.string.home_week_save),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}
