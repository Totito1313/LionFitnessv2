package com.schwarckstudio.lionfitness.domain.manager

import android.os.SystemClock
import com.schwarckstudio.lionfitness.data.local.WorkoutDraftStore
import com.schwarckstudio.lionfitness.data.local.dao.BodyDao
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.Interval
import com.schwarckstudio.lionfitness.domain.logic.IntervalBlock
import com.schwarckstudio.lionfitness.domain.logic.IntervalKind
import com.schwarckstudio.lionfitness.domain.logic.IntervalRun
import com.schwarckstudio.lionfitness.domain.logic.WarmupStep
import com.schwarckstudio.lionfitness.domain.logic.WorkoutOrder
import com.schwarckstudio.lionfitness.domain.logic.adaptedRest
import com.schwarckstudio.lionfitness.domain.logic.carriedFrom
import com.schwarckstudio.lionfitness.domain.logic.following
import com.schwarckstudio.lionfitness.domain.logic.growing
import com.schwarckstudio.lionfitness.domain.logic.lastDone
import com.schwarckstudio.lionfitness.domain.logic.previousFor
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutSet
import com.schwarckstudio.lionfitness.domain.model.LiveWorkoutStats
import com.schwarckstudio.lionfitness.domain.model.Mark
import com.schwarckstudio.lionfitness.domain.model.Records
import com.schwarckstudio.lionfitness.domain.model.SetInput
import com.schwarckstudio.lionfitness.domain.model.mark
import com.schwarckstudio.lionfitness.domain.usecase.GetNextLoadUseCase
import com.schwarckstudio.lionfitness.watch.LiveWorkout
import com.schwarckstudio.lionfitness.watch.PulseSoFar
import com.schwarckstudio.lionfitness.watch.WatchBeat
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@Singleton
class ActiveWorkoutManager @Inject constructor(
    private val workoutRepository: com.schwarckstudio.lionfitness.domain.repository.WorkoutRepository,
    private val exerciseRepository: com.schwarckstudio.lionfitness.data.repository.ExerciseRepository,
    private val wearableManager: WearableManager,
    private val settingsRepository: SettingsRepository,
    private val draftStore: WorkoutDraftStore,
    /** De dónde sale lo que pesa la persona, para contar unas dominadas. En las pruebas puede faltar. */
    private val body: BodyDao? = null
) {

    private val getNextLoad = GetNextLoadUseCase(workoutRepository, exerciseRepository, settingsRepository)
    private val _state = MutableStateFlow(ActiveWorkoutState())
    val state: StateFlow<ActiveWorkoutState> = _state.asStateFlow()
    
    private var bodyKg: Double? = null
    private var intervalJob: Job? = null
    private var timerJob: Job? = null
    private var restTimerJob: Job? = null
    private var restEndsAt = 0L
    private val scope = CoroutineScope(Dispatchers.Main)
    private var restoring: Job? = null

    init {
        // Cada cambio se guarda al momento. La duración no hace falta: se guarda con su hora.
        scope.launch {
            state.map { DraftKey(it.sessionId.takeIf { _ -> it.isActive }, it.routineName, it.exercises, it.openId, it.isPaused, it.isRestTimerRunning, it.restEndsAt, it.interval) }
                .distinctUntilChanged()
                .collectLatest { if (it.sessionId != null) draft()?.let { draft -> draftStore.save(draft) } }
        }
    }

    private data class DraftKey(
        val sessionId: String?, val name: String, val exercises: List<ActiveWorkoutExercise>, val openId: String?,
        val isPaused: Boolean, val isResting: Boolean, val restEndsAt: Long, val interval: IntervalRun?
    )

    private fun draft(): WorkoutDraft? {
        val s = _state.value
        val now = System.currentTimeMillis()
        return WorkoutDraft(
            sessionId = s.sessionId?.takeIf { s.isActive } ?: return null,
            routineId = s.routineId,
            routineName = s.routineName,
            startTime = s.startTime,
            exercises = s.exercises,
            durationSeconds = s.liveStats.durationSeconds,
            isPaused = s.isPaused,
            restEndsAt = s.restEndsAt.takeIf { s.isRestTimerRunning },
            restTotal = s.restTimeTotal,
            savedAt = now,
            openId = s.openId,
            interval = s.interval,
            pulse = s.heart
        )
    }

    /**
     * Sigue el entrenamiento que quedó a medias si la app se cerró. Devuelve true si había uno.
     * Se puede llamar varias veces: solo la primera lo busca.
     */
    suspend fun restore(): Boolean {
        val job = restoring ?: scope.launch {
            val saved = draftStore.load() ?: return@launch
            weigh()
            // Se cerró justo después de guardarse en el historial: ya no está a medias
            if (workoutRepository.getSessionWithSets(saved.sessionId).first() != null) return@launch draftStore.clear()
            if (_state.value.isActive) return@launch
            val now = System.currentTimeMillis()
            val draft = saved.resumedAt(now)
            _state.value = ActiveWorkoutState(
                isActive = true,
                sessionId = draft.sessionId,
                routineId = draft.routineId,
                routineName = draft.routineName,
                startTime = draft.startTime,
                exercises = draft.exercises,
                openId = draft.openId,
                interval = draft.interval,
                isPaused = draft.isPaused,
                liveStats = LiveWorkoutStats(durationSeconds = draft.durationSeconds),
                heart = draft.pulse,
                wasRestored = true
            )
            recalculateStats()
            startGlobalTimer()
            if (draft.interval != null) runInterval()
            draft.restEndsAt?.let { runRest(((it - now + 999) / 1000).toInt(), draft.restTotal) }
        }.also { restoring = it }
        job.join()
        return _state.value.isActive && _state.value.wasRestored
    }

    /**
     * Empieza uno nuevo, si no hay otro. Antes lee el que quedó a medias: al volver Android a abrir la app en la pantalla de entrenar, esta pide
     * empezar antes de que se haya leído, y el nuevo se guardaría encima.
     */
    fun startWorkout(routineName: String, exercises: List<ActiveWorkoutExercise>, routineId: String? = null) {
        if (_state.value.isActive) return 

        scope.launch {
            restore()
            if (_state.value.isActive) return@launch
            weigh()
            val exercisesWithHistory = exercises.map { withHistory(it, routineId) }
            // Mientras se buscaba el historial pudo empezar otro
            if (_state.value.isActive) return@launch

            _state.value = ActiveWorkoutState(
                isActive = true,
                sessionId = UUID.randomUUID().toString(),
                routineId = routineId,
                routineName = routineName,
                startTime = System.currentTimeMillis(),
                exercises = exercisesWithHistory
            )
            
            recalculateStats()
            startGlobalTimer()
        }
    }

    // --- A la vez que en el reloj ---

    /** Sigue aquí un entreno que empezó en el reloj, con el mismo id. Si hay otro a medias no lo toca, y devuelve false. */
    suspend fun join(live: LiveWorkout, exercises: List<ActiveWorkoutExercise>, insteadOf: String? = null): Boolean {
        restore()
        fun isTaken() = _state.value.let { it.isActive && it.sessionId != insteadOf }
        if (isTaken()) return _state.value.sessionId == live.id
        weigh()
        val known = exercises.map { withHistory(it, live.routineId) }
        if (isTaken()) return _state.value.sessionId == live.id
        // El que se deja se cambia por el nuevo de una vez: si hubiera un momento sin ninguno, la pantalla de entrenar se cerraría
        if (_state.value.isActive) stopTimers()
        _state.value = ActiveWorkoutState(isActive = true, sessionId = live.id, routineId = live.routineId, routineName = live.name, startTime = live.startedAt, exercises = known)
        startGlobalTimer()
        follow(live)
        return true
    }

    /** Pone aquí lo que se añadió en el reloj: ejercicios y series. Va antes de [follow], que les pone los números. */
    suspend fun grow(live: LiveWorkout, fresh: List<ActiveWorkoutExercise>) {
        val known = fresh.map { withHistory(it) }
        if (!_state.value.isActive || _state.value.sessionId != live.id) return
        _state.update { it.copy(exercises = it.exercises.growing(live, known)) }
    }

    /** Pone aquí lo que se hizo en el reloj: series, números, descanso, pausa y por dónde se va. */
    fun follow(live: LiveWorkout) {
        if (!_state.value.isActive || _state.value.sessionId != live.id) return
        var touched = emptySet<String>()
        _state.update { state ->
            val (exercises, changed) = state.exercises.following(live)
            touched = changed
            val isPaused = live.clock.since == null
            val seconds = live.clock.since?.let { (System.currentTimeMillis() - it) / 1000 } ?: live.clock.elapsed
            val next = state.copy(
                exercises = exercises, isPaused = isPaused,
                // Uno o dos segundos de diferencia son del viaje: no merece la pena que el reloj de pantalla dé un salto
                liveStats = if (abs(seconds - state.liveStats.durationSeconds) > 2) state.liveStats.copy(durationSeconds = seconds.coerceAtLeast(0)) else state.liveStats
            )
            val open = live.open.exerciseId
            if (open == null || next.next?.exercise?.exerciseId == open || exercises.none { it.exerciseId == open }) next else next.copy(openId = open)
        }
        recalculateStats()
        touched.forEach(::refreshRecord)
        val now = System.currentTimeMillis()
        val until = live.rest.until
        val state = _state.value
        when {
            until != null && until > now -> if (!state.isRestTimerRunning || abs(state.restEndsAt - until) > SAME_REST) runRest(((until - now + 999) / 1000).toInt(), live.rest.total, until)
            // Al que le falta un suspiro se le deja sonar
            state.isRestTimerRunning && state.restEndsAt > now + ALMOST_OVER -> cancelRestTimer()
        }
    }

    /** Fills in what was lifted last time, set by set. */
    private suspend fun withHistory(exercise: ActiveWorkoutExercise, routineId: String? = _state.value.routineId): ActiveWorkoutExercise {
        val sameRoutine = routineId?.takeIf { settingsRepository.previousFromSameRoutine.first() }
        val lastSession = sameRoutine?.let { workoutRepository.getLastSessionForExercise(exercise.exerciseId, it) }
            ?: workoutRepository.getLastSessionForExercise(exercise.exerciseId) ?: return exercise
        val lastSets = previousFor(exercise.sets.map { it.type }, lastSession.sets.filter { it.exerciseId == exercise.exerciseId })
        return exercise.copy(
            previousAt = lastSession.session.startTime,
            toBeat = exercise.load.let { load -> Records.toBeat(workoutRepository.getWorkingSets(exercise.exerciseId).map { load.ranked(it.mark) }) },
            sets = exercise.sets.mapIndexed { index, set ->
                val last = lastSets[index]
                set.copy(
                    previousWeight = last?.weight, previousReps = last?.reps?.takeIf { it > 0 },
                    previousSeconds = last?.timeDuration, previousMeters = last?.distance
                )
            }
        ).withNextLoad()
    }

    private suspend fun ActiveWorkoutExercise.withNextLoad(): ActiveWorkoutExercise =
        // Un plan por porcentajes ya dice cuánto toca
        if (sets.any { it.percent != null }) this else copy(nextLoad = getNextLoad(exerciseId, sets.firstOrNull { it.type != SetType.WARMUP }?.askedReps))

    /** Pone el peso propuesto en las series que faltan; las de calentamiento se quedan como están. */
    fun useNextLoad(exerciseId: String) = updateExercise(exerciseId) { exercise ->
        val next = exercise.nextLoad ?: return@updateExercise exercise
        exercise.copy(nextLoad = null, sets = exercise.sets.map { if (it.isCompleted || it.type == SetType.WARMUP) it else it.copy(weight = next.kilos, reps = next.reps) })
    }

    fun forgetNextLoad(exerciseId: String) = updateExercise(exerciseId) { it.copy(nextLoad = null) }

    /**
     * Start a workout by copying exercises from a previous session.
     * This creates a new workout with the same exercises but fresh sets.
     */
    fun startFromPreviousSession(sessionId: String) {
        if (_state.value.isActive) return
        
        scope.launch {
            restore()
            if (_state.value.isActive) return@launch
            val sessionWithSets = workoutRepository.getSessionWithSets(sessionId).firstOrNull()
            if (sessionWithSets == null) return@launch
            weigh()
            
            val session = sessionWithSets.session
            
            // Get unique exerciseIds from the session's sets
            val exerciseIds = sessionWithSets.sets
                .map { it.exerciseId }
                .distinct()
            
            // Build exercises with their sets from the previous session
            val exercises = exerciseIds.mapNotNull { exerciseId ->
                val exercise = exerciseRepository.getExerciseById(exerciseId).firstOrNull()
                    ?: return@mapNotNull null
                
                // Get sets for this exercise from the previous session as targets
                val previousSets = sessionWithSets.sets
                    .filter { it.exerciseId == exerciseId }
                    .sortedBy { it.setNumber }
                
                // Create new sets copying the previous for reference
                val sets = previousSets.mapIndexed { index, prevSet ->
                    ActiveWorkoutSet(
                        exerciseId = exerciseId,
                        setNumber = index + 1,
                        type = prevSet.type,
                        weight = null, // Fresh input
                        reps = null,   // Fresh input
                        targetWeight = prevSet.weight,  // Previous as target
                        targetReps = prevSet.reps.takeIf { it > 0 }?.toString(), // Previous as target
                        targetSeconds = prevSet.timeDuration,
                        targetMeters = prevSet.distance,
                        previousWeight = prevSet.weight,
                        previousReps = prevSet.reps.takeIf { it > 0 },
                        previousSeconds = prevSet.timeDuration,
                        previousMeters = prevSet.distance
                    )
                }.ifEmpty {
                    // Fallback: one default set
                    listOf(ActiveWorkoutSet(
                        exerciseId = exerciseId, 
                        setNumber = 1, 
                        type = SetType.NORMAL,
                        weight = null,
                        reps = null
                    ))
                }
                
                ActiveWorkoutExercise(
                    exerciseId = exercise.id,
                    exerciseName = exercise.name,
                    exerciseImageUrl = exercise.gifUrl,
                    localMediaPath = exercise.localMediaPath,
                    target = exercise.target,
                    parts = exercise.parts,
                    measure = exercise.measure,
                    equipment = exercise.equipment,
                    loadRule = exercise.loadRule,
                    previousAt = sessionWithSets.session.startTime,
                    // Lo que se hizo en superserie se repite en superserie
                    supersetId = previousSets.firstNotNullOfOrNull { it.supersetId },
                    toBeat = Records.toBeat(workoutRepository.getWorkingSets(exercise.id).map { exercise.load.ranked(it.mark) }),
                    sets = sets
                ).withNextLoad()
            }
            
            if (exercises.isEmpty() || _state.value.isActive) return@launch
            
            _state.value = ActiveWorkoutState(
                isActive = true,
                sessionId = UUID.randomUUID().toString(),
                routineId = session.routineId, // Keep the same routine reference
                routineName = session.name,
                startTime = System.currentTimeMillis(),
                exercises = exercises
            )
            
            recalculateStats()
            startGlobalTimer()
        }
    }

    /** Adds an exercise with as many sets as the last time it was done, or three if it is new. */
    fun addExercise(exerciseId: String) {
        scope.launch {
            // Sets are addressed by exercise, so the same one can't appear twice in a workout
            if (_state.value.exercises.any { it.exerciseId == exerciseId }) return@launch
            val exercise = exerciseRepository.getExerciseById(exerciseId).firstOrNull() ?: return@launch
            val lastSetCount = workoutRepository.getLastSessionForExercise(exerciseId)
                ?.sets?.count { it.exerciseId == exerciseId } ?: 0

            val activeExercise = withHistory(
                ActiveWorkoutExercise(
                    exerciseId = exercise.id,
                    exerciseName = exercise.name,
                    exerciseImageUrl = exercise.gifUrl,
                    localMediaPath = exercise.localMediaPath,
                    target = exercise.target,
                    parts = exercise.parts,
                    measure = exercise.measure,
                    equipment = exercise.equipment,
                    loadRule = exercise.loadRule,
                    sets = List(if (lastSetCount > 0) lastSetCount else exercise.measure.usualSets) { index ->
                        ActiveWorkoutSet(
                            exerciseId = exercise.id,
                            setNumber = index + 1,
                            type = SetType.NORMAL,
                            weight = null,
                            reps = null
                        )
                    },
                    note = exercise.userNotes
                )
            )
            _state.update { it.copy(exercises = it.exercises + activeExercise) }
            recalculateStats()
        }
    }

    fun removeExercise(exerciseId: String) {
        _state.update { state -> state.copy(exercises = WorkoutOrder.tidy(state.exercises.filterNot { it.exerciseId == exerciseId })) }
        recalculateStats()
    }

    /**
     * Cambia un ejercicio por otro en el mismo lugar, con las series que faltaban. Si ya se hizo
     * alguna, esas se quedan con su ejercicio y el nuevo sigue después.
     */
    fun replaceExercise(exerciseId: String, newExerciseId: String) {
        scope.launch {
            val old = _state.value.exercises.find { it.exerciseId == exerciseId } ?: return@launch
            if (_state.value.exercises.any { it.exerciseId == newExerciseId }) return@launch
            val exercise = exerciseRepository.getExerciseById(newExerciseId).firstOrNull() ?: return@launch
            val pending = old.sets.filterNot { it.isCompleted }.ifEmpty { return@launch addExercise(newExerciseId) }
            val replacement = withHistory(
                ActiveWorkoutExercise(
                    exerciseId = exercise.id,
                    exerciseName = exercise.name,
                    exerciseImageUrl = exercise.gifUrl,
                    localMediaPath = exercise.localMediaPath,
                    target = exercise.target,
                    parts = exercise.parts,
                    measure = exercise.measure,
                    equipment = exercise.equipment,
                    loadRule = exercise.loadRule,
                    // El peso no se hereda: era el del otro ejercicio
                    sets = pending.mapIndexed { index, set ->
                        ActiveWorkoutSet(
                            exerciseId = exercise.id, setNumber = index + 1, type = set.type, weight = null, reps = null,
                            targetReps = set.targetReps.takeIf { exercise.measure.hasReps },
                            targetSeconds = set.targetSeconds.takeIf { exercise.measure == old.measure },
                            targetMeters = set.targetMeters.takeIf { exercise.measure == old.measure },
                            restSeconds = set.restSeconds
                        )
                    },
                    note = exercise.userNotes,
                    supersetId = old.supersetId
                )
            )
            val done = old.sets.filter { it.isCompleted }.mapIndexed { index, set -> set.copy(setNumber = index + 1) }
            _state.update { state ->
                state.copy(exercises = WorkoutOrder.tidy(state.exercises.flatMap {
                    when {
                        it.exerciseId != exerciseId -> listOf(it)
                        done.isEmpty() -> listOf(replacement)
                        else -> listOf(it.copy(sets = done), replacement)
                    }
                }))
            }
            recalculateStats()
        }
    }

    /** Une un ejercicio con el siguiente en superserie. */
    fun linkWithNext(exerciseId: String) =
        _state.update { it.copy(exercises = WorkoutOrder.link(it.exercises, exerciseId) { UUID.randomUUID().toString() }) }

    fun unlink(exerciseId: String) = _state.update { it.copy(exercises = WorkoutOrder.unlink(it.exercises, exerciseId)) }

    /** Lo deja para el final (la máquina está ocupada). Una superserie se mueve entera. */
    fun postponeExercise(exerciseId: String) = _state.update { state ->
        val group = WorkoutOrder.group(state.exercises, exerciseId)
        state.copy(exercises = (state.exercises - group.toSet()) + group, openId = WorkoutOrder.insteadOf(state.exercises, exerciseId)?.exerciseId)
    }

    /** Se pasa a otro ejercicio, o con null al que toca. */
    fun openExercise(exerciseId: String?) = _state.update { it.copy(openId = exerciseId) }
    
    /** Lo pone en el sitio de otro. [currentId] es por cuál se va: el orden es el que se ve. */
    fun moveExercise(exerciseId: String, toId: String, currentId: String? = null) = _state.update { it.copy(exercises = WorkoutOrder.move(WorkoutOrder.arranged(it.exercises, currentId), exerciseId, toId)) }

    /** Pausa o reanuda. */
    fun pauseWorkout() {
        val now = System.currentTimeMillis()
        _state.update { if (it.isActive) it.copy(isPaused = !it.isPaused, interval = if (it.isPaused) it.interval?.resumed(now) else it.interval?.paused(now)) else it }
    }

    /** Lo cierra cuando ya está en el historial; de guardarlo se encarga FinishWorkoutUseCase. */
    fun finishWorkout() {
        stopTimers()
        _state.update { it.copy(isFinished = true, isActive = false, isRestTimerRunning = false) }
        scope.launch { draftStore.clear() }
    }
    
    fun cancelWorkout() {
        stopTimers()
        _state.value = ActiveWorkoutState() // Reset
        scope.launch { draftStore.clear() }
    }

    // --- Por tiempo ---

    /** Le pone reloj a un ejercicio, o a la superserie en la que está; con null se lo quita. */
    fun setInterval(exerciseId: String, interval: Interval?) {
        _state.update { it.copy(exercises = IntervalBlock.timed(it.exercises, exerciseId, interval)) }
        recalculateStats()
    }

    /** Lo mismo en todas las series que faltan de un ejercicio. */
    fun updatePendingSets(exerciseId: String, input: SetInput) = updateExercise(exerciseId) { exercise ->
        exercise.copy(sets = exercise.sets.map { if (it.isCompleted || it.type == SetType.WARMUP) it else it.copy(weight = input.weight, reps = input.reps, seconds = input.seconds, meters = input.meters) })
    }

    /** Echa a andar el reloj del bloque, tras unos segundos para ponerse en el sitio. */
    fun startInterval(exerciseId: String) {
        val block = IntervalBlock.of(_state.value.exercises, exerciseId) ?: return
        cancelRestTimer()
        _state.update { it.copy(interval = IntervalRun(block.leader.exerciseId, System.currentTimeMillis() + GET_READY * 1000L), intervalSeconds = -GET_READY, openId = block.leader.exerciseId) }
        runInterval()
    }

    fun pauseInterval() {
        val now = System.currentTimeMillis()
        _state.update { state -> state.copy(interval = state.interval?.let { if (it.pausedAt == null) it.paused(now) else it.resumed(now) }) }
    }

    /** Una vuelta más, contra el reloj. */
    fun lapInterval() = _state.update { state -> state.copy(interval = state.interval?.let { it.copy(laps = it.laps + 1) }) }

    /** Se para antes de tiempo: lo hecho queda hecho y lo demás, por hacer. */
    fun stopInterval() = endInterval(finished = false)

    private fun runInterval() {
        intervalJob?.cancel()
        intervalJob = scope.launch {
            while (isActive && tickInterval()) delay(INTERVAL_TICK)
        }
    }

    /** Pone el reloj al día y da por hechas las vueltas que se acaban de cumplir. False si ya no hay nada que contar. */
    private fun tickInterval(): Boolean {
        val state = _state.value
        val run = state.interval ?: return false
        // Se quitó el ejercicio con el reloj en marcha
        val block = IntervalBlock.of(state.exercises, run.leaderId) ?: return false.also { _state.update { it.copy(interval = null) } }
        val now = System.currentTimeMillis()
        val elapsed = run.elapsed(now)
        if (elapsed == state.intervalSeconds) return true
        val before = block.interval.at(state.intervalSeconds)
        val moment = block.interval.at(elapsed)
        val hasBegun = state.intervalSeconds < 0 && elapsed >= 0
        val finished = block.interval.finishedAt(elapsed)
        val isNewRound = finished > block.interval.finishedAt(state.intervalSeconds)
        _state.update {
            it.copy(
                intervalSeconds = elapsed, exercises = if (isNewRound) block.finish(it.exercises, finished, now) else it.exercises,
                intervalCues = if (elapsed >= 0 && !moment.isDone && (hasBegun || moment.round != before.round || moment.isWork != before.isWork)) it.intervalCues + 1 else it.intervalCues
            )
        }
        if (isNewRound) {
            recalculateStats()
            block.members.forEach { refreshRecord(it.exerciseId) }
        }
        if (moment.isDone) endInterval(finished = true)
        return !moment.isDone
    }

    private fun endInterval(finished: Boolean) {
        val state = _state.value
        val run = state.interval ?: return
        intervalJob?.cancel()
        val block = IntervalBlock.of(state.exercises, run.leaderId)
        val now = System.currentTimeMillis()
        _state.update {
            it.copy(
                interval = null, intervalSeconds = 0, openId = null,
                exercises = if (block?.interval?.kind == IntervalKind.Amrap) block.finishLaps(it.exercises, run.laps, now) else it.exercises,
                // El mismo aviso que al acabarse un descanso: se oye aunque no se mire
                restsFinished = if (finished) it.restsFinished + 1 else it.restsFinished
            )
        }
        recalculateStats()
        block?.members?.forEach { refreshRecord(it.exerciseId) }
    }

    // --- Set Management ---

    fun completeSet(exerciseId: String, setIndex: Int, mark: Mark, rpe: Float?) {
        // 1. Optimistic Update
        _state.update { currentState ->
            val updatedExercises = currentState.exercises.map { exercise ->
                if (exercise.exerciseId == exerciseId) {
                    val updatedSets = exercise.sets.toMutableList()
                    if (setIndex in updatedSets.indices) {
                        val oldSet = updatedSets[setIndex]
                        updatedSets[setIndex] = oldSet.copy(
                            isCompleted = !oldSet.isCompleted, // Toggle
                            weight = mark.weight,
                            reps = mark.reps,
                            seconds = mark.seconds,
                            meters = mark.meters,
                            rpe = rpe,
                            countedByWatch = oldSet.countedByWatch && mark.reps == oldSet.reps,
                            completedAt = if (!oldSet.isCompleted) System.currentTimeMillis() else null,
                            isPersonalRecord = false // Reset initially
                        )
                    }
                    exercise.copy(sets = updatedSets.carriedFrom(setIndex))
                } else {
                    exercise
                }
            }
            // Hecha, manda el orden; si se quita la marca, es que se quiere repetir esa
            val isDone = updatedExercises.find { it.exerciseId == exerciseId }?.sets?.getOrNull(setIndex)?.isCompleted == true
            currentState.copy(exercises = updatedExercises, openId = exerciseId.takeIf { !isDone })
        }
        
        recalculateStats()

        // 2. Rest after a set, unless it was the last one of the workout or the superset round goes on
        val state = _state.value
        val completed = state.exercises.find { it.exerciseId == exerciseId }?.sets?.getOrNull(setIndex)
        if (completed?.isCompleted == true && WorkoutOrder.restsAfter(state.exercises, exerciseId, setIndex)) {
            scope.launch {
                val planned = completed.restSeconds ?: settingsRepository.restTimerDuration.first()
                val isAdapted = completed.type != SetType.WARMUP && settingsRepository.restAdapts.first()
                startRestTimer(if (isAdapted) adaptedRest(planned, completed.rpe) else planned)
            }
        } else {
            cancelRestTimer()
        }

        // 3. Async Check for PR
        refreshRecord(exerciseId)
    }

    /** Da por hecha la serie que toca con lo que ya tiene puesto: es lo que hace el botón de la notificación. */
    fun completeNextSet() {
        val next = _state.value.next?.takeIf { !it.mark.isEmpty } ?: return
        completeSet(next.exercise.exerciseId, next.index, next.mark, next.set.rpe)
    }

    /**
     * Stores the values typed for a set without changing whether it is completed.
     * A completed set always keeps a value: clearing the field leaves the last one logged.
     */
    fun updateSetValues(exerciseId: String, setIndex: Int, input: SetInput) {
        val before = _state.value.exercises.find { it.exerciseId == exerciseId }?.sets?.getOrNull(setIndex)
        _state.update { currentState ->
            currentState.copy(
                exercises = currentState.exercises.map { exercise ->
                    if (exercise.exerciseId != exerciseId) return@map exercise
                    exercise.copy(
                        sets = exercise.sets.mapIndexed { index, set ->
                            if (index != setIndex) return@mapIndexed set
                            set.copy(
                                weight = input.weight ?: set.weight.takeIf { set.isCompleted },
                                reps = input.reps ?: set.reps.takeIf { set.isCompleted },
                                seconds = input.seconds ?: set.seconds.takeIf { set.isCompleted },
                                meters = input.meters ?: set.meters.takeIf { set.isCompleted },
                                rpe = input.rpe,
                                countedByWatch = set.countedByWatch && (input.reps ?: set.reps) == set.reps,
                                isPersonalRecord = false
                            )
                        }
                    )
                }
            )
        }
        recalculateStats()
        refreshRecord(exerciseId)
        // Se dijo cuánto costó mientras se descansa de ella: el reloj se ajusta en el momento
        val isLast = before != null && _state.value.lastDone?.let { it.exercise.sets[it.index].id } == before.id
        if (isLast && _state.value.isRestTimerRunning && before.type != SetType.WARMUP && before.rpe != input.rpe) scope.launch {
            if (!settingsRepository.restAdapts.first()) return@launch
            val planned = before.restSeconds ?: settingsRepository.restTimerDuration.first()
            addRestTime(adaptedRest(planned, input.rpe) - adaptedRest(planned, before.rpe))
        }
    }

    /** Pone las series de calentamiento delante. Si ya lleva alguna, no las dobla. */
    fun addWarmup(exerciseId: String, steps: List<WarmupStep>) {
        updateExercise(exerciseId) { exercise ->
            if (steps.isEmpty() || exercise.completedSets > 0 || exercise.sets.any { it.type == SetType.WARMUP }) return@updateExercise exercise
            val warmup = steps.map { ActiveWorkoutSet(exerciseId = exerciseId, setNumber = 0, type = SetType.WARMUP, weight = it.kilos, reps = it.reps, restSeconds = WARMUP_REST) }
            exercise.copy(sets = (warmup + exercise.sets).mapIndexed { index, set -> set.copy(setNumber = index + 1) })
        }
        recalculateStats()
    }

    /** Marca la serie que supera todo lo anterior, si hay una: ver [Records]. */
    private fun refreshRecord(exerciseId: String) {
        scope.launch {
            val saved = workoutRepository.getWorkingSets(exerciseId).map { it.mark }
            updateExercise(exerciseId) { exercise ->
                val load = exercise.load
                val done = exercise.sets.filter { it.isCompleted && it.type != SetType.WARMUP }
                val best = Records.find(exercise.measure, done.map { load.ranked(it.toLog(exercise.measure)) }, saved.map(load::ranked))?.let { done[it].id }
                exercise.copy(sets = exercise.sets.map { it.copy(isPersonalRecord = it.id == best) })
            }
        }
    }

    private fun updateExercise(exerciseId: String, change: (ActiveWorkoutExercise) -> ActiveWorkoutExercise) {
        _state.update { state ->
            state.copy(exercises = state.exercises.map { if (it.exerciseId == exerciseId) change(it) else it })
        }
    }
    
    /** The new set starts with the numbers of the one before it. */
    fun addSet(exerciseId: String, type: SetType = SetType.NORMAL) {
        updateExercise(exerciseId) { exercise ->
            val last = exercise.sets.lastOrNull()
            exercise.copy(
                sets = exercise.sets + ActiveWorkoutSet(
                    exerciseId = exerciseId,
                    setNumber = exercise.sets.size + 1,
                    type = type,
                    weight = null,
                    reps = null,
                    targetWeight = last?.weightToLog?.takeIf { it > 0 },
                    targetReps = last?.reps?.takeIf { it > 0 }?.toString() ?: last?.targetReps,
                    targetSeconds = last?.secondsToLog?.takeIf { it > 0 },
                    targetMeters = last?.metersToLog?.takeIf { it > 0 }
                )
            )
        }
        recalculateStats()
    }

    fun removeSet(exerciseId: String, setIndex: Int) {
        updateExercise(exerciseId) { exercise ->
            exercise.copy(
                sets = exercise.sets
                    .filterIndexed { index, _ -> index != setIndex }
                    .mapIndexed { index, set -> set.copy(setNumber = index + 1) }
            )
        }
        recalculateStats()
        refreshRecord(exerciseId)
    }

    fun updateSetType(exerciseId: String, setIndex: Int, type: SetType) {
        updateExercise(exerciseId) { exercise ->
            exercise.copy(sets = exercise.sets.mapIndexed { index, set -> if (index == setIndex) set.copy(type = type) else set })
        }
        // Warm-up sets don't count towards the volume
        recalculateStats()
        refreshRecord(exerciseId)
    }

    fun updateExerciseNote(exerciseId: String, note: String) {
        // 1. Update State
        updateExercise(exerciseId) { it.copy(note = note) }

        // 2. Persist to DB (Fire and Forget)
        scope.launch {
            val exercise = exerciseRepository.getExerciseById(exerciseId).firstOrNull()
            if (exercise != null) {
                exerciseRepository.upsertExercise(exercise.copy(userNotes = note))
            }
        }
    }

    // --- Stats Calculation ---

    /** Lo último que pesó la persona, para contar lo que levanta de sí misma. */
    private suspend fun weigh() {
        bodyKg = body?.getAll()?.first()?.filter { it.metric == BodyMetric.WEIGHT }?.maxByOrNull { it.day }?.value
    }
    
    private fun recalculateStats() {
        val s = _state.value
        var totalVolume = 0.0
        var totalSets = 0
        var totalReps = 0
        
        s.exercises.forEach { ex ->
            val load = ex.load
            ex.sets.forEach { set ->
                if (set.isCompleted) {
                    val w = set.weight ?: 0.0
                    val r = set.reps ?: 0
                    if (set.type != SetType.WARMUP) {
                        totalVolume += load.volume(Mark(w, r), bodyKg)
                        totalSets++
                        totalReps += r
                    }
                }
            }
        }
        
        // Sin reloj, una idea por los kilos movidos; con él, lo que mide
        val kcal = if (s.isWatchConnected) s.liveStats.calories else (totalVolume * 0.05).toInt()

        _state.update { 
            it.copy(
                liveStats = it.liveStats.copy(
                    totalVolumeKg = totalVolume,
                    totalSets = totalSets,
                    totalReps = totalReps,
                    calories = kcal
                )
            ) 
        }
    }

    // --- Timers ---
    
    // Both timers measure real time. Counting ticks fell behind whenever the system froze the app.

    private fun startGlobalTimer() {
        timerJob?.cancel()
        timerJob = scope.launch {
            var lastSecond = SystemClock.elapsedRealtime()
            while (isActive) {
                delay(1000)
                val elapsed = (SystemClock.elapsedRealtime() - lastSecond) / 1000
                lastSecond += elapsed * 1000
                if (elapsed > 0 && !_state.value.isPaused) {
                    _state.update { 
                        it.copy(
                            liveStats = it.liveStats.copy(durationSeconds = it.liveStats.durationSeconds + elapsed, heartRate = it.heart.fresh(System.currentTimeMillis()))
                        ) 
                    }
                }
            }
        }
    }
    
    /** Un descanso porque sí, del largo que pide lo que se está haciendo. */
    fun startRest() {
        val planned = _state.value.next?.set?.restSeconds
        scope.launch { startRestTimer(planned ?: settingsRepository.restTimerDuration.first()) }
    }

    private fun startRestTimer(seconds: Int) {
        if (seconds > 0 && _state.value.isActive) runRest(seconds, seconds)
    }

    private fun runRest(left: Int, total: Int, endsAt: Long = System.currentTimeMillis() + left * 1000L) {
        restEndsAt = SystemClock.elapsedRealtime() + endsAt - System.currentTimeMillis()
        _state.update {
            it.copy(
                isRestTimerRunning = true, restTimeRemaining = left, restTimeTotal = maxOf(left, total),
                restEndsAt = endsAt
            )
        }
        
        restTimerJob?.cancel()
        restTimerJob = scope.launch {
            while (restSecondsLeft() > 0) {
                delay(1000)
                _state.update { it.copy(restTimeRemaining = restSecondsLeft()) }
            }
            _state.update { it.copy(isRestTimerRunning = false, restsFinished = it.restsFinished + 1) }
        }
    }

    /** Rounded up, so that it reads 1 until the rest is really over. */
    private fun restSecondsLeft(): Int =
        ((restEndsAt - SystemClock.elapsedRealtime() + 999) / 1000).toInt().coerceAtLeast(0)
    
    fun cancelRestTimer() {
        restTimerJob?.cancel()
        _state.update { it.copy(isRestTimerRunning = false, restTimeRemaining = 0) }
    }

    /** Lengthens the rest in progress or, with a negative number, shortens it. */
    fun addRestTime(seconds: Int) {
        if (!_state.value.isRestTimerRunning) return
        restEndsAt += seconds * 1000L
        val left = restSecondsLeft()
        if (left == 0) {
            cancelRestTimer()
        } else {
            _state.update { it.copy(restTimeRemaining = left, restTimeTotal = maxOf(it.restTimeTotal, left), restEndsAt = it.restEndsAt + seconds * 1000L) }
        }
    }
    
    private fun stopTimers() {
        timerJob?.cancel()
        restTimerJob?.cancel()
        intervalJob?.cancel()
    }
    
    /** Una lectura del pulso, con las calorías que cuenta el reloj. [most]: el pulso máximo de la persona, para las zonas. */
    fun beat(beat: WatchBeat, most: Int) {
        val now = System.currentTimeMillis()
        _state.update {
            if (!it.isActive) return
            it.copy(heart = if (it.isPaused) it.heart else it.heart.plus(beat.beats, now, most), topPulse = most, isWatchConnected = true, liveStats = it.liveStats.copy(heartRate = beat.beats, calories = maxOf(beat.calories, it.liveStats.calories)))
        }
    }

    /** El pulso del entreno entero, tal como lo midió el reloj. */
    fun measured(pulse: PulseSoFar, calories: Int) = _state.update { if (it.isActive && pulse.count > 0) it.copy(heart = if (pulse.line.isDrawn) pulse else pulse.copy(line = it.heart.line), isWatchConnected = true, liveStats = it.liveStats.copy(calories = calories)) else it }

    private companion object {
        /** Lo que se tarda en cambiar los discos. */
        const val WARMUP_REST = 45

        /** Lo que se deja para ponerse en el sitio antes de que corra el reloj. */
        const val GET_READY = 5
        const val INTERVAL_TICK = 100L
        const val SAME_REST = 400L
        const val ALMOST_OVER = 1_500L
    }
}
