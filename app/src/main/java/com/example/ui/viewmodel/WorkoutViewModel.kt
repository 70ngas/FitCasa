package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.local.WorkoutDatabase
import com.example.data.local.WorkoutEntity
import com.example.data.local.UserProfileStore
import com.example.data.local.WeeklyPlanStore
import com.example.data.model.BodyPart
import com.example.data.model.Exercise
import com.example.data.model.IntensityLevel
import com.example.data.model.UserProfile
import com.example.data.model.WeeklyPlan
import com.example.data.model.WorkoutPlan
import com.example.data.repository.WorkoutRepository
import com.example.util.AudioCueMode
import com.example.util.AppUpdater
import com.example.util.WeeklyReminder
import com.example.util.VoiceCoachUiState
import com.example.util.WorkoutSoundCuePlayer
import com.example.util.WorkoutVoiceCoach
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class ActiveWorkoutUiState(
    val plan: WorkoutPlan? = null,
    val currentExerciseIndex: Int = 0,
    val remainingSeconds: Int = 30,
    val totalSecondsForCurrentStep: Int = 30,
    val isResting: Boolean = false,
    val isPaused: Boolean = false,
    val isWaitingToStart: Boolean = false,
    val isCompleted: Boolean = false,
    val elapsedTotalSeconds: Int = 0,
    val exercisesCompletedCount: Int = 0,
    val soundCueCounter: Int = 0
) {
    val currentExercise: Exercise?
        get() = plan?.exercises?.getOrNull(currentExerciseIndex)

    val nextExercise: Exercise?
        get() = plan?.exercises?.getOrNull(currentExerciseIndex + 1)

    val progressFraction: Float
        get() {
            val total = plan?.exercises?.size ?: 1
            return (currentExerciseIndex.toFloat() / total.toFloat()).coerceIn(0f, 1f)
        }
}

class WorkoutViewModel(application: Application) : AndroidViewModel(application) {

    private val app: Application = application
    private val repository: WorkoutRepository
    private var timerJob: Job? = null
    private val vibrator: Vibrator?
    private val voiceCoach: WorkoutVoiceCoach
    private val soundCuePlayer: WorkoutSoundCuePlayer

    init {
        val database = WorkoutDatabase.getDatabase(application)
        repository = WorkoutRepository(database.workoutDao())
        voiceCoach = WorkoutVoiceCoach(application)
        soundCuePlayer = WorkoutSoundCuePlayer(application)

        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = application.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            application.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    val workoutHistory: StateFlow<List<WorkoutEntity>> = repository.allWorkouts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalWorkouts: StateFlow<Int> = repository.totalWorkoutsCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalMinutes: StateFlow<Int> = repository.totalMinutes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalCalories: StateFlow<Int> = repository.totalCalories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val streakDays: StateFlow<Int> = repository.currentStreakDays
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Version nueva disponible, para avisar en Inicio sin tener que
    // buscarla dentro del perfil. Se comprueba al arrancar, como
    // mucho una vez cada 12 horas.
    private val _availableUpdateVersion = MutableStateFlow<String?>(null)
    val availableUpdateVersion: StateFlow<String?> = _availableUpdateVersion.asStateFlow()

    init {
        viewModelScope.launch {
            val prefs = app.getSharedPreferences("fitcasa_updates", Context.MODE_PRIVATE)
            val lastCheck = prefs.getLong("last_check_ms", 0L)
            val now = System.currentTimeMillis()
            if (now - lastCheck > 12 * 60 * 60 * 1000L) {
                prefs.edit().putLong("last_check_ms", now).apply()
                val result = AppUpdater.check()
                if (result is AppUpdater.CheckResult.Available) {
                    _availableUpdateVersion.value = result.update.versionName
                }
            }
        }
    }

    val voiceCoachState: StateFlow<VoiceCoachUiState> = voiceCoach.uiState
    val currentVoiceMessage: StateFlow<String?> = voiceCoach.currentVoiceMessage

    fun toggleVoiceCoach() {
        voiceCoach.toggleVoice()
    }

    fun selectVoiceOption(voiceId: String) {
        voiceCoach.selectVoice(voiceId)
    }

    fun setVoiceRate(rate: Float) {
        voiceCoach.setSpeechRate(rate)
    }

    fun setVoicePitch(pitch: Float) {
        voiceCoach.setSpeechPitch(pitch)
    }

    fun previewVoice() {
        voiceCoach.previewVoice()
    }

    private val _isSoundCuesEnabled = MutableStateFlow(soundCuePlayer.isEnabled)
    val isSoundCuesEnabled: StateFlow<Boolean> = _isSoundCuesEnabled.asStateFlow()

    fun toggleSoundCues() {
        val newState = !soundCuePlayer.isEnabled
        soundCuePlayer.isEnabled = newState
        _isSoundCuesEnabled.value = newState
        if (newState) {
            soundCuePlayer.playCountdownBeep()
        }
    }

    fun previewSoundCue() {
        soundCuePlayer.previewBeep()
    }

    /**
     * Aplica el modo de avisos elegido (voz, pitidos, ambos o silencio)
     * ajustando los dos interruptores a la vez.
     */
    fun setAudioCueMode(mode: AudioCueMode) {
        if (voiceCoach.uiState.value.isEnabled != mode.voiceOn) {
            voiceCoach.toggleVoice()
        }
        if (soundCuePlayer.isEnabled != mode.beepsOn) {
            toggleSoundCues()
        }
    }

    private val _activeWorkoutState = MutableStateFlow(ActiveWorkoutUiState())
    val activeWorkoutState: StateFlow<ActiveWorkoutUiState> = _activeWorkoutState.asStateFlow()

    // Configurator selection state
    private val _selectedBodyPart = MutableStateFlow(BodyPart.CUERPO_COMPLETO)
    val selectedBodyPart: StateFlow<BodyPart> = _selectedBodyPart.asStateFlow()

    private val _selectedIntensity = MutableStateFlow(IntensityLevel.PRINCIPIANTE)
    val selectedIntensity: StateFlow<IntensityLevel> = _selectedIntensity.asStateFlow()

    private val _selectedDurationMinutes = MutableStateFlow(15)
    val selectedDurationMinutes: StateFlow<Int> = _selectedDurationMinutes.asStateFlow()

    // Previews configured plan
    private val _configuredPlan = MutableStateFlow<WorkoutPlan?>(null)
    val configuredPlan: StateFlow<WorkoutPlan?> = _configuredPlan.asStateFlow()

    // Modo sorpresa: rutina al azar con criterio, en vista previa hasta
    // que el usuario la acepta o vuelve a tirar los dados.
    private val _surprisePlan = MutableStateFlow<WorkoutPlan?>(null)
    val surprisePlan: StateFlow<WorkoutPlan?> = _surprisePlan.asStateFlow()

    // Plan semanal: días, minutos e intensidad elegidos por el usuario.
    private val weeklyPlanStore = WeeklyPlanStore(application)
    private val _weeklyPlan = MutableStateFlow(weeklyPlanStore.load())
    val weeklyPlan: StateFlow<WeeklyPlan?> = _weeklyPlan.asStateFlow()

    fun saveWeeklyPlan(days: Set<Int>, minutes: Int, intensity: IntensityLevel, reminderHour: Int) {
        if (days.isEmpty()) return
        val plan = WeeklyPlan(
            trainingDays = days,
            minutesPerSession = minutes,
            intensity = intensity,
            zonesByDay = WeeklyPlan.assignZones(days),
            reminderHour = reminderHour
        )
        weeklyPlanStore.save(plan)
        _weeklyPlan.value = plan
        WeeklyReminder.schedule(getApplication())
    }

    fun startTodayPlanWorkout() {
        val plan = _weeklyPlan.value ?: return
        val zone = plan.zoneFor(WeeklyPlan.todayWeekday()) ?: return
        startWorkout(
            repository.generateWorkoutPlan(
                bodyPart = zone,
                intensity = plan.intensity,
                targetDurationMinutes = plan.minutesPerSession,
                profile = _profile.value
            )
        )
    }

    // Perfil del usuario: ajusta las kcal de los planes nuevos.
    private val profileStore = UserProfileStore(application)
    private val _profile = MutableStateFlow(profileStore.load())
    val profile: StateFlow<UserProfile> = _profile.asStateFlow()

    init {
        updateConfiguredPlan()
    }

    fun selectBodyPart(bodyPart: BodyPart) {
        _selectedBodyPart.value = bodyPart
        updateConfiguredPlan()
    }

    fun selectIntensity(intensity: IntensityLevel) {
        _selectedIntensity.value = intensity
        updateConfiguredPlan()
    }

    fun selectDuration(minutes: Int) {
        _selectedDurationMinutes.value = minutes
        updateConfiguredPlan()
    }

    fun updateConfiguredPlan() {
        val plan = repository.generateWorkoutPlan(
            bodyPart = _selectedBodyPart.value,
            intensity = _selectedIntensity.value,
            targetDurationMinutes = _selectedDurationMinutes.value,
            profile = _profile.value
        )
        _configuredPlan.value = plan
    }

    /**
     * Guarda el perfil y regenera el plan visible para que las kcal reflejen
     * el nuevo cuerpo. El orden manual de los ejercicios se pierde al regenerar.
     */
    fun saveProfile(profile: UserProfile) {
        val clean = profile.sanitized()
        _profile.value = clean
        profileStore.save(clean)
        updateConfiguredPlan()
    }

    /**
     * Mueve un ejercicio del plan visible una posición arriba (-1) o abajo (+1).
     * Trabaja sobre el plan ya generado: no lo regenera, para no perder el orden elegido.
     */
    fun moveExercise(index: Int, direction: Int) {
        val current = _configuredPlan.value ?: return
        val target = index + direction
        if (index !in current.exercises.indices || target !in current.exercises.indices) return

        val reordered = current.exercises.toMutableList().apply {
            val moved = removeAt(index)
            add(target, moved)
        }
        _configuredPlan.value = current.copy(exercises = reordered)
    }

    fun startWorkout(plan: WorkoutPlan) {
        val firstExercise = plan.exercises.firstOrNull() ?: return
        timerJob?.cancel()

        _activeWorkoutState.value = ActiveWorkoutUiState(
            plan = plan,
            currentExerciseIndex = 0,
            remainingSeconds = firstExercise.defaultDurationSeconds,
            totalSecondsForCurrentStep = firstExercise.defaultDurationSeconds,
            isResting = false,
            isPaused = false,
            isWaitingToStart = true,
            isCompleted = false,
            elapsedTotalSeconds = 0,
            exercisesCompletedCount = 0
        )

        // El entrenador avisa del ejercicio y espera: así da tiempo a colocarse
        // antes de que empiece a correr el tiempo.
        vibrateShort(120)
        voiceCoach.speakPrepareNext(firstExercise.localizedName(), firstExercise.voiceTip())
        startTimerLoop()
    }

    /**
     * Rutina recomendada de la portada: 10 minutos de cuerpo completo para
     * principiantes. Se genera en el momento de pulsar "Entrenar" para que las
     * kcal salgan con el perfil actual.
     */
    fun startRecommendedWorkout() {
        val plan = repository.generateWorkoutPlan(
            bodyPart = BodyPart.CUERPO_COMPLETO,
            intensity = adaptedIntensity(),
            targetDurationMinutes = RECOMMENDED_DURATION_MINUTES,
            profile = _profile.value
        )
        startWorkout(plan)
    }

    /**
     * Tira los dados del modo sorpresa: zona al azar sin repetir la de la
     * última sesión ni la de la tirada anterior, intensidad cercana a la
     * última usada y duración corta-media. La rutina queda en vista
     * previa; nada empieza hasta que el usuario pulsa Empezar.
     */
    fun rollSurprise(preferredIntensity: IntensityLevel? = null) {
        val last = workoutHistory.value.firstOrNull()
        val excluded = setOfNotNull(
            last?.let { BodyPart.fromId(it.bodyPartId) },
            _surprisePlan.value?.bodyPart
        )
        val bodyPart = BodyPart.values().filter { it !in excluded }.random()

        // Intensidad: la elegida en la ventana, o azar uniforme entre
        // los tres niveles si el usuario deja decidir al dado.
        val intensity = preferredIntensity ?: IntensityLevel.values().random()
        val duration = listOf(8, 10, 10, 12, 15, 15, 20).random()

        _surprisePlan.value = repository.generateWorkoutPlan(
            bodyPart = bodyPart,
            intensity = intensity,
            targetDurationMinutes = duration,
            profile = _profile.value
        )
    }

    fun startSurpriseWorkout() {
        val plan = _surprisePlan.value ?: return
        startWorkout(plan)
    }

    /** El usuario ya está en posición: empieza a contar el ejercicio actual. */
    fun startCurrentStep() {
        val state = _activeWorkoutState.value
        if (!state.isWaitingToStart) return
        val exercise = state.currentExercise ?: return
        val repOrDuration = if (exercise.isTimeBased) {
            app.getString(R.string.unit_seconds, exercise.defaultDurationSeconds)
        } else {
            app.getString(R.string.unit_reps, exercise.defaultReps)
        }
        voiceCoach.speakExerciseStart(repOrDuration)
        soundCuePlayer.playStartOrCompleteTone()
        _activeWorkoutState.update {
            it.copy(
                isWaitingToStart = false,
                isResting = false,
                remainingSeconds = exercise.defaultDurationSeconds,
                totalSecondsForCurrentStep = exercise.defaultDurationSeconds
            )
        }
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            // Los segundos se cuentan contra un reloj monótono: cada vuelta del
            // bucle tardaba algo más de un segundo y la cuenta atrás se retrasaba,
            // así que el "tres, dos, uno" de la voz no cuadraba con la pantalla.
            var nextTick = SystemClock.elapsedRealtime() + TICK_MS
            while (isActive) {
                val now = SystemClock.elapsedRealtime()
                // Si el móvil estuvo bloqueado, no se aceleran los segundos de golpe.
                if (now - nextTick > 2 * TICK_MS) {
                    nextTick = now + TICK_MS
                }
                delay((nextTick - SystemClock.elapsedRealtime()).coerceAtLeast(0))
                nextTick += TICK_MS
                val currentState = _activeWorkoutState.value
                if (currentState.isPaused || currentState.isCompleted ||
                    currentState.isWaitingToStart || currentState.plan == null
                ) {
                    continue
                }

                val newRemaining = currentState.remainingSeconds - 1
                val newElapsed = currentState.elapsedTotalSeconds + 1

                // Voice cues during active workout
                if (!currentState.isResting) {
                    val halfTime = currentState.totalSecondsForCurrentStep / 2
                    // En pasos cortos el aviso de la mitad chocaría con el de los
                    // últimos diez segundos: solo se dice en pasos largos.
                    if (newRemaining == halfTime && halfTime > 20) {
                        voiceCoach.speakHalfway()
                    } else if (newRemaining == 10 && currentState.totalSecondsForCurrentStep > 15) {
                        voiceCoach.speakTenSecondsLeft()
                    } else if (newRemaining in 1..3) {
                        vibrateShort(60)
                        soundCuePlayer.playCountdownBeep()
                        voiceCoach.speakCountdownNumber(newRemaining)
                    }
                } else {
                    // Voice cues during rest
                    if (newRemaining == 4) {
                        voiceCoach.speakRestAlmost()
                    } else if (newRemaining in 1..3) {
                        vibrateShort(50)
                        soundCuePlayer.playCountdownBeep()
                    }
                }

                if (newRemaining <= 0) {
                    soundCuePlayer.playStartOrCompleteTone()
                    handleStepFinished(currentState, newElapsed)
                } else {
                    _activeWorkoutState.update {
                        it.copy(
                            remainingSeconds = newRemaining,
                            elapsedTotalSeconds = newElapsed
                        )
                    }
                }
            }
        }
    }

    private fun handleStepFinished(state: ActiveWorkoutUiState, updatedElapsed: Int) {
        val plan = state.plan ?: return

        if (state.isResting) {
            // Descanso terminado: se avisa del ejercicio y se espera al play.
            val exercise = plan.exercises[state.currentExerciseIndex]
            vibrateDouble()
            voiceCoach.speakPrepareNext(exercise.localizedName(), exercise.voiceTip())
            _activeWorkoutState.update {
                it.copy(
                    isResting = false,
                    isWaitingToStart = true,
                    remainingSeconds = exercise.defaultDurationSeconds,
                    totalSecondsForCurrentStep = exercise.defaultDurationSeconds,
                    elapsedTotalSeconds = updatedElapsed
                )
            }
        } else {
            // Finished active exercise
            val newCompletedCount = state.exercisesCompletedCount + 1
            val nextIdx = state.currentExerciseIndex + 1

            if (nextIdx < plan.exercises.size) {
                // Enter rest period
                vibrateShort(150)
                val nextExercise = plan.exercises[nextIdx]
                voiceCoach.speakRestStart(plan.restBetweenSeconds, nextExercise.localizedName())
                _activeWorkoutState.update {
                    it.copy(
                        currentExerciseIndex = nextIdx,
                        isResting = true,
                        remainingSeconds = plan.restBetweenSeconds,
                        totalSecondsForCurrentStep = plan.restBetweenSeconds,
                        elapsedTotalSeconds = updatedElapsed,
                        exercisesCompletedCount = newCompletedCount
                    )
                }
            } else {
                // Workout completed!
                finishWorkout(state, updatedElapsed, newCompletedCount)
            }
        }
    }

    private var lastSavedWorkoutId: Long = 0L

    /** Marca cómo resultó la sesión recién guardada: "facil", "bien" o "duro". */
    fun markLastWorkoutEffort(effort: String) {
        val id = lastSavedWorkoutId
        if (id <= 0L) return
        viewModelScope.launch { repository.updateEffort(id, effort) }
    }

    /**
     * Nivel adaptado a partir de cómo resultaron las últimas sesiones:
     * dos «fácil» seguidos suben un nivel, un «duro» lo baja, «bien» lo
     * mantiene. Sin datos, el último nivel usado o Principiante.
     */
    fun adaptedIntensity(): IntensityLevel {
        val history = workoutHistory.value
        val last = history.firstOrNull() ?: return IntensityLevel.PRINCIPIANTE
        val base = IntensityLevel.fromId(last.intensityId) ?: IntensityLevel.PRINCIPIANTE
        val marked = history.filter { it.effort != null }
        val lastTwoEasy = marked.take(2).let {
            it.size == 2 && it.all { record -> record.effort == "facil" }
        }
        return when {
            lastTwoEasy -> IntensityLevel.values()
                .getOrElse(base.ordinal + 1) { base }
            marked.firstOrNull()?.effort == "duro" -> IntensityLevel.values()
                .getOrElse(base.ordinal - 1) { base }
            else -> base
        }
    }

    private fun finishWorkout(state: ActiveWorkoutUiState, totalSeconds: Int, completedExercises: Int) {
        timerJob?.cancel()
        vibrateTriple()
        soundCuePlayer.playStartOrCompleteTone()

        val plan = state.plan ?: return
        val calculatedCalories = (plan.estimatedCalories * (completedExercises.toFloat() / plan.exercises.size.toFloat()))
            .toInt()
            .coerceAtLeast(15)

        val record = WorkoutEntity(
            dateMillis = System.currentTimeMillis(),
            workoutTitle = app.getString(
                R.string.plan_title,
                app.getString(plan.bodyPart.nameRes),
                app.getString(plan.intensity.nameRes)
            ),
            bodyPartId = plan.bodyPart.id,
            intensityId = plan.intensity.id,
            durationSeconds = totalSeconds,
            caloriesBurned = calculatedCalories,
            exercisesCompleted = completedExercises,
            totalExercises = plan.exercises.size
        )

        viewModelScope.launch {
            lastSavedWorkoutId = repository.saveWorkout(record)
        }

        val minutes = (totalSeconds / 60).coerceAtLeast(1)
        voiceCoach.speakWorkoutCompleted(calculatedCalories, minutes)

        _activeWorkoutState.update {
            it.copy(
                isCompleted = true,
                remainingSeconds = 0,
                elapsedTotalSeconds = totalSeconds,
                exercisesCompletedCount = completedExercises
            )
        }
    }

    fun togglePause() {
        // Mientras espera al play no hay nada que pausar.
        if (_activeWorkoutState.value.isWaitingToStart) return
        val willPause = !_activeWorkoutState.value.isPaused
        _activeWorkoutState.update { it.copy(isPaused = willPause) }
        if (willPause) {
            voiceCoach.speakPaused()
        } else {
            voiceCoach.speakResumed()
        }
    }

    fun skipRest() {
        val state = _activeWorkoutState.value
        val plan = state.plan ?: return
        if (state.isResting && state.currentExerciseIndex < plan.exercises.size) {
            val nextExercise = plan.exercises[state.currentExerciseIndex]
            voiceCoach.speakPrepareNext(nextExercise.localizedName(), nextExercise.voiceTip())
            _activeWorkoutState.update {
                it.copy(
                    isResting = false,
                    isWaitingToStart = true,
                    remainingSeconds = nextExercise.defaultDurationSeconds,
                    totalSecondsForCurrentStep = nextExercise.defaultDurationSeconds
                )
            }
        }
    }

    fun add20SecondsToRest() {
        _activeWorkoutState.update {
            if (it.isResting) {
                val newSeconds = it.remainingSeconds + 20
                it.copy(
                    remainingSeconds = newSeconds,
                    totalSecondsForCurrentStep = it.totalSecondsForCurrentStep + 20
                )
            } else it
        }
    }

    fun nextExercise() {
        val state = _activeWorkoutState.value
        val plan = state.plan ?: return
        val nextIdx = state.currentExerciseIndex + 1
        if (nextIdx < plan.exercises.size) {
            val ex = plan.exercises[nextIdx]
            voiceCoach.speakPrepareNext(ex.localizedName(), ex.voiceTip())
            _activeWorkoutState.update {
                it.copy(
                    currentExerciseIndex = nextIdx,
                    isResting = false,
                    isWaitingToStart = true,
                    remainingSeconds = ex.defaultDurationSeconds,
                    totalSecondsForCurrentStep = ex.defaultDurationSeconds
                )
            }
        } else {
            finishWorkout(state, state.elapsedTotalSeconds, state.exercisesCompletedCount + 1)
        }
    }

    fun previousExercise() {
        val state = _activeWorkoutState.value
        val plan = state.plan ?: return
        val prevIdx = (state.currentExerciseIndex - 1).coerceAtLeast(0)
        val ex = plan.exercises[prevIdx]
        voiceCoach.speakPrepareNext(ex.localizedName(), ex.voiceTip())
        _activeWorkoutState.update {
            it.copy(
                currentExerciseIndex = prevIdx,
                isResting = false,
                isWaitingToStart = true,
                remainingSeconds = ex.defaultDurationSeconds,
                totalSecondsForCurrentStep = ex.defaultDurationSeconds
            )
        }
    }

    fun cancelWorkout() {
        timerJob?.cancel()
        voiceCoach.stop()
        _activeWorkoutState.value = ActiveWorkoutUiState()
    }

    fun deleteWorkoutRecord(id: Long) {
        viewModelScope.launch {
            repository.deleteWorkout(id)
        }
    }

    private fun Exercise.localizedName(): String = app.getString(nameRes)

    /** Respiración clave del ejercicio, para que el entrenador la diga al prepararte. */
    private fun Exercise.voiceTip(): String = app.getString(breathingTipsRes)

    private fun vibrateShort(millis: Long = 80) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(millis, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(millis)
            }
        } catch (_: Exception) {}
    }

    private fun vibrateDouble() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0, 100, 100, 150), -1)
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(300)
            }
        } catch (_: Exception) {}
    }

    private fun vibrateTriple() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0, 100, 100, 100, 100, 200), -1)
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(500)
            }
        } catch (_: Exception) {}
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        voiceCoach.shutdown()
        soundCuePlayer.release()
    }
}

private const val TICK_MS = 1000L

/** Duración de la rutina recomendada de la portada (solo trabajo principal). */
private const val RECOMMENDED_DURATION_MINUTES = 10
