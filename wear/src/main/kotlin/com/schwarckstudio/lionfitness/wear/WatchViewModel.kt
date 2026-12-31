package com.schwarckstudio.lionfitness.wear

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.watch.DoneOnWatch
import com.schwarckstudio.lionfitness.watch.RepSeen
import com.schwarckstudio.lionfitness.watch.SetAt
import com.schwarckstudio.lionfitness.watch.SetLook
import com.schwarckstudio.lionfitness.watch.ShelfLook
import com.schwarckstudio.lionfitness.watch.WatchBeat
import com.schwarckstudio.lionfitness.watch.WatchExercise
import com.schwarckstudio.lionfitness.watch.WatchLooks
import com.schwarckstudio.lionfitness.watch.WatchPast
import com.schwarckstudio.lionfitness.watch.WatchPlan
import com.schwarckstudio.lionfitness.watch.WatchRoutine
import com.schwarckstudio.lionfitness.watch.WatchSet
import com.schwarckstudio.lionfitness.watch.WatchWorkout
import com.schwarckstudio.lionfitness.wear.data.GoalReached
import com.schwarckstudio.lionfitness.wear.data.RepSensor
import com.schwarckstudio.lionfitness.wear.data.Sounds
import com.schwarckstudio.lionfitness.wear.data.WorkoutService
import com.schwarckstudio.lionfitness.wear.data.buzz
import com.schwarckstudio.lionfitness.wear.data.nudge
import com.schwarckstudio.lionfitness.wear.ui.Shelf
import com.schwarckstudio.lionfitness.wear.ui.TimeStep
import com.schwarckstudio.lionfitness.wear.ui.isFree
import java.util.UUID
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** En qué parte del entreno se está. */
enum class Step { Intro, Set, Edit, Counting, Timing, Effort, Rest, Fix, Controls, Exercises, Adding, Plates, Leaving }

enum class Dialled { First, Reps }

data class WatchUiState(
    val plan: WatchPlan? = null,
    val workout: WatchWorkout? = null,
    val step: Step = Step.Set,
    /** Qué número mueve el bisel. */
    val dialled: Dialled = Dialled.First,
    val reps: Int = 0,
    /** Cuándo empezó la serie por tiempo que está en marcha. */
    val timedFrom: Long = 0,
    val looks: WatchLooks = WatchLooks(),
    /** El reloj sabe contar: tiene con qué. */
    val canCount: Boolean = true,
    /** Atento a la muñeca, aunque aún no haya contado nada; y las que cree ver, antes de estar seguro. */
    val isListening: Boolean = false,
    val maybe: Int = 0,
    /** El pulso de ahora; null, sin él. */
    val beat: WatchBeat? = null,
    /** Se están mirando los ajustes. */
    val isTuning: Boolean = false,
    /** La rutina que se está mirando antes de empezarla. */
    val about: WatchRoutine? = null,
    /** Las repeticiones que se ven las puso el reloj. */
    val isCounted: Boolean = false,
    val isChoosing: Boolean = false,
    /** Eligiendo por qué ejercicio empieza un entreno libre. */
    val isFreeing: Boolean = false,
    val shelf: Shelf = Shelf.Mine,
    /** El del historial que se está mirando. */
    val past: WatchPast? = null,
    /** El que se acaba de terminar, hasta que se cierra su resumen. */
    val finished: DoneOnWatch? = null,
    val finishedFrom: WatchWorkout? = null,
    val isDelivered: Boolean = false
) {
    val setLook: SetLook get() = looks.set
    val shelfLook: ShelfLook get() = looks.shelf
}

class WatchViewModel(app: Application) : AndroidViewModel(app) {
    private val store = (app as WatchApp).store
    private val phone = (app as WatchApp).phone
    private val sensor = RepSensor(app)
    private val sounds = (app as WatchApp).sounds
    private val live = (app as WatchApp).live
    private val looks = (app as WatchApp).looks
    private val heart = (app as WatchApp).heart
    private val saving = (app as WatchApp).scope
    private var later: Job? = null

    private data class Local(
        val step: Step = Step.Set, val dialled: Dialled = Dialled.First, val reps: Int = 0, val timedFrom: Long = 0, val isListening: Boolean = false, val maybe: Int = 0, val isTuning: Boolean = false, val about: WatchRoutine? = null, val isCounted: Boolean = false, val isChoosing: Boolean = false, val isFreeing: Boolean = false, val shelf: Shelf = Shelf.Mine, val past: WatchPast? = null,
        val finished: DoneOnWatch? = null, val finishedFrom: WatchWorkout? = null
    )

    private val local = MutableStateFlow(Local())
    val state: StateFlow<WatchUiState> = combine(combine(store.plan, store.workout, local, store.waiting, looks.now) { plan, workout, here, waiting, looks ->
        WatchUiState(
            plan, workout, here.step, here.dialled, here.reps, here.timedFrom, looks, sensor.exists, here.isListening, here.maybe, null, here.isTuning, here.about, here.isCounted, here.isChoosing, here.isFreeing, here.shelf, here.past, here.finished,
            here.finishedFrom, isDelivered = here.finished != null && waiting.none { it.id == here.finished.id }
        )
    }, heart.beat) { state, beat -> state.copy(beat = beat) }.stateIn(viewModelScope, SharingStarted.Eagerly, WatchUiState(store.plan.value, store.workout.value, looks = looks.now.value))

    /** Lo que pedía la rutina en la serie de ahora, antes de tocarla: para saber si se cambió el peso. */
    private var asked: Pair<SetAt, WatchSet>? = null
    private var counting: Job? = null
    private var presenting: Job? = null
    /** El último ejercicio que se presentó, y de qué entreno. */
    private var introduced: Pair<String, Int>? = null
    private var timing: Job? = null

    init {
        viewModelScope.launch { phone.catchUp() }
        viewModelScope.launch { looks.catchUp() }
        live.start()
        viewModelScope.launch { live.moved.collect { onMoved() } }
        viewModelScope.launch { live.closed.collect { closed -> local.update { Local(finished = closed.done, finishedFrom = closed.from) } } }
        viewModelScope.launch { store.workout.map { it != null }.distinctUntilChanged().collect { if (it) WorkoutService.start(app) } }
        // Al cumplirse el descanso se vuelve a la serie, se esté mirando o no: el contador tiene que estar atento
        viewModelScope.launch {
            store.workout.map { it?.takeUnless(WatchWorkout::isPaused)?.restUntil }.distinctUntilChanged().collectLatest { until ->
                if (until != null) {
                    delay(until - System.currentTimeMillis())
                    // Quien está mirando los controles o la lista sigue donde estaba
                    if (local.value.step == Step.Rest || local.value.step == Step.Effort) endRest() else change { it?.endRest() }
                }
            }
        }
        store.workout.value?.let { if (it.restLeft(System.currentTimeMillis()) > 0) show(Step.Rest) else atSet() }
    }

    /** El teléfono movió algo: se va a donde toca, salvo que se estén mirando los controles o la lista, o contando esta misma serie. */
    private fun onMoved() {
        val workout = store.workout.value ?: return
        val step = local.value.step
        if (step == Step.Controls || step == Step.Exercises || step == Step.Adding || step == Step.Plates || step == Step.Fix) return
        val isSame = asked?.first == workout.now
        when {
            workout.now == null -> show(Step.Leaving)
            workout.restLeft(System.currentTimeMillis()) > 0 -> if (step != Step.Rest && step != Step.Effort) show(Step.Rest)
            !isSame || step == Step.Rest || step == Step.Effort || step == Step.Leaving -> atSet()
        }
    }

    fun choose(isOpen: Boolean, shelf: Shelf = Shelf.Mine) = local.update { it.copy(isChoosing = isOpen, shelf = shelf) }

    /** Abre o cierra la lista para empezar un entreno libre. */
    fun free(isOpen: Boolean) = local.update { it.copy(isFreeing = isOpen) }

    /** Empieza un entreno libre con ese ejercicio o, si ya se está entrenando, lo añade. */
    fun add(exercise: WatchExercise) {
        val before = store.workout.value
        if (before == null) {
            val plan = store.plan.value ?: return
            change { WatchWorkout.free(UUID.randomUUID().toString(), getApplication<WatchApp>().getString(R.string.free_workout), plan.freeColor, exercise, plan.restSeconds, System.currentTimeMillis()) }
            local.update { it.copy(isFreeing = false, isChoosing = false, about = null) }
            return atSet()
        }
        change { it?.add(exercise) }
        // Si ya no quedaba nada, es lo que toca; si no, se ve dónde quedó
        if (before.now == null) atSet() else show(Step.Exercises)
    }

    /** Una serie más de lo que se acaba de hacer. El descanso en marcha sigue. */
    fun oneMore() {
        change { workout -> workout?.growing?.let(workout::oneMore) ?: workout }
        if (store.workout.value?.restUntil != null) show(Step.Rest) else atSet()
    }

    fun start(routine: WatchRoutine) = if (routine.isFree) free(true) else begin(routine)

    private fun begin(routine: WatchRoutine) = change {
        choose(false)
        about(null)
        WatchWorkout.start(UUID.randomUUID().toString(), routine, store.plan.value?.restSeconds ?: 90, System.currentTimeMillis())
    }.also { atSet() }

    fun show(step: Step) {
        if (step != Step.Counting) stopListening()
        local.update { it.copy(step = step) }
    }

    /** Vuelve a la serie que toca, con el bisel en el primer número y el reloj atento al movimiento. */
    fun atSet() {
        val workout = store.workout.value ?: return
        val at = workout.now ?: return show(Step.Leaving)
        val isSame = asked?.first == at
        if (!isSame) asked = at to workout.exercises[at.exercise].sets[at.set]
        // Al cambiar de ejercicio se presenta un momento: cuál viene, qué pide y por dónde se va
        val isNew = introduced != workout.id to at.exercise
        introduced = workout.id to at.exercise
        // Quien vuelve de los controles o de la lista se encuentra la serie como la dejó
        local.update { it.copy(step = if (isNew) Step.Intro else Step.Set, dialled = if (isSame) it.dialled else Dialled.First, reps = 0, isCounted = isSame && it.isCounted) }
        presenting?.cancel()
        if (isNew) presenting = viewModelScope.launch {
            delay(IntroStays)
            passIntro()
        }
        watchWrist()
    }

    fun passIntro() = local.update { if (it.step == Step.Intro) it.copy(step = Step.Set) else it }

    /** Corrige la serie recién hecha. */
    fun fix(weightSteps: Int = 0, repSteps: Int = 0) = change(isSettling = true) { workout ->
        val set = workout?.lastDone ?: return@change workout
        val step = workout.last?.let { workout.exercises[it.exercise].step } ?: 2.5
        workout.fixLast((set.weight + weightSteps * step).takeIf { weightSteps != 0 }, (set.reps + repSteps).takeIf { repSteps != 0 })
    }

    /** De las ruedas del dedo a la serie, sin perder lo contado. */
    fun backToSet() {
        local.update { it.copy(step = Step.Set) }
        if (!local.value.isCounted) watchWrist()
    }

    /** Atento a la muñeca desde que toca la serie: al acabar el descanso, al abrirla o al volver a ella. */
    private fun watchWrist() {
        stopListening()
        val workout = store.workout.value ?: return
        val exercise = workout.exercise ?: return
        if (!looks.now.value.countsReps || !sensor.exists || !exercise.measure.hasReps || !exercise.counts && !sensor.keeps) return
        // Lo que aún no se sabe contar, como unas dominadas, solo se graba en las versiones de afinar
        if (exercise.counts) local.update { it.copy(isListening = true) }
        counting = viewModelScope.launch { sensor.reps(workout.set?.goal).collect { if (exercise.counts) onReps(it) } }
    }

    private fun stopListening() {
        counting?.cancel()
        local.update { it.copy(isListening = false, maybe = 0) }
    }

    /**
     * Sube con cada repetición. Cuando la muñeca se queda quieta, las deja puestas en la serie, a mano para corregirlas, y sigue atento: si aquello era un gesto hablando con alguien, la serie de
     * verdad, que tiene más repeticiones, lo sustituye.
     */
    private fun onReps(count: RepSeen) {
        val here = local.value
        if (here.maybe != count.maybe) local.update { it.copy(maybe = count.maybe) }
        if (count.reps == 0 || count.reps == here.reps && here.step == Step.Counting && !count.isOver) return
        if (count.isOver) {
            if (here.step != Step.Counting) return
            // Con la serie entera a la vista se corrige: el gesto de dejar el peso no era una más
            if (count.reps > 0) local.update { it.copy(reps = count.reps) }
            settle()
            return
        }
        // Un toque por repetición: se sabe cuántas van sin mirar. Al llegar a la meta, uno que no se confunde
        getApplication<WatchApp>().run {
            val goal = store.workout.value?.set?.goal?.last
            if (goal != null && count.reps >= goal && here.reps < goal) buzz(GoalReached) else nudge()
        }
        local.update { it.copy(step = Step.Counting, reps = count.reps) }
    }

    /** Lo contado pasa a la serie. Si la persona lo pidió y se llegó a la meta, además se da por hecha. */
    private fun settle() {
        val reps = local.value.reps
        change { it?.with(reps = reps) }
        local.update { it.copy(step = Step.Set, dialled = Dialled.Reps, isCounted = true) }
        val goal = store.workout.value?.set?.goal ?: return
        if (looks.now.value.advances && reps >= goal.first) complete()
    }

    /** Para la cuenta al tocar la pantalla y deja lo contado en la serie. */
    fun keepCount() {
        stopListening()
        if (local.value.reps == 0) return atSet()
        change { it?.with(reps = local.value.reps) }
        local.update { it.copy(step = Step.Set, dialled = Dialled.Reps, isCounted = true) }
    }

    /** Corrige lo que se está contando, y ya no se cuenta más: manda la persona. */
    fun turnCount(steps: Int) {
        stopListening()
        val reps = (local.value.reps + steps).coerceAtLeast(1)
        change(isSettling = true) { it?.with(reps = reps) }
        local.update { it.copy(step = Step.Set, dialled = Dialled.Reps, reps = reps, isCounted = false) }
    }

    /** Pone en marcha una serie por tiempo. */
    fun startTime() {
        local.update { it.copy(step = Step.Timing, timedFrom = System.currentTimeMillis()) }
        val goal = store.workout.value?.set?.seconds ?: return
        timing?.cancel()
        timing = viewModelScope.launch {
            delay(goal * 1000L)
            getApplication<WatchApp>().run { buzz(GoalReached); sounds.play(Sounds.Kind.RestOver) }
            if (looks.now.value.advances && local.value.step == Step.Timing) {
                keepTime()
                complete()
            }
        }
    }

    /** Para el cronómetro y deja en la serie lo que se ha aguantado: completarla lo decide la persona. */
    fun keepTime() {
        val seconds = ((System.currentTimeMillis() - local.value.timedFrom) / 1000).toInt()
        change { it?.with(seconds = seconds) }
        show(Step.Set)
        timing?.cancel()
    }

    fun dial(which: Dialled) = local.update { it.copy(dialled = which) }

    fun turn(which: Dialled, steps: Int) {
        dial(which)
        if (which == Dialled.Reps && local.value.isCounted) {
            stopListening()
            local.update { it.copy(isCounted = false) }
        }
        change(isSettling = true) { workout ->
            val exercise = workout?.exercise ?: return@change workout
            val set = workout.set ?: return@change workout
            if (which == Dialled.Reps) workout.with(reps = set.reps + steps) else workout.with(weight = set.weight + steps * exercise.step)
        }
    }

    fun turnTime(steps: Int) = change(isSettling = true) { workout -> workout?.set?.let { workout.with(seconds = (it.seconds ?: 0) + steps * TimeStep) } ?: workout }

    fun complete() {
        val counted = local.value.isCounted
        stopListening()
        val before = store.workout.value ?: return
        val after = before.complete(System.currentTimeMillis(), asked?.takeIf { it.first == before.now }?.second, counted)
        if (after == before) return
        change { after }
        val asks = store.plan.value?.asksEffort != false && before.set?.type != WatchSet.WARMUP && before.exercise?.measure?.hasReps == true
        when {
            // Dentro de una superserie no se pregunta: se va directo al otro ejercicio
            after.now != null && after.restUntil == null -> atSet()
            asks -> show(Step.Effort)
            else -> afterEffort()
        }
    }

    fun effort(more: Int) {
        change { it?.effort(more) }
        afterEffort()
    }

    /** Tras la última serie no se descansa: queda terminar. */
    fun afterEffort() = show(if (store.workout.value?.now == null) Step.Leaving else Step.Rest)

    fun moveRest(seconds: Int) {
        change { it?.moveRest(seconds, System.currentTimeMillis()) }
        if (store.workout.value?.restUntil == null) atSet()
    }

    fun endRest() {
        change { it?.endRest() }
        atSet()
    }

    fun undo() = thenSet { it.undo() }
    fun skip() = thenSet { it.skip() }
    fun jumpTo(exercise: Int) = thenSet { it.jumpTo(exercise) }
    fun pause() = change { workout -> System.currentTimeMillis().let { if (workout?.isPaused == true) workout.resume(it) else workout?.pause(it) } }

    /** Acaba de dar los permisos: si ya se está entrenando, el pulso empieza ahora. */
    fun allowed() {
        if (store.workout.value != null && looks.now.value.pulse) saving.launch { heart.start() }
    }

    /** Las guías vuelven a salir, y se vuelve a donde se estaba para verlas. */
    fun tourAgain() {
        getApplication<WatchApp>().tours.again()
        tune(false)
    }

    /** Cambia los ajustes: aquí y en el teléfono. */
    fun use(next: WatchLooks) {
        val before = looks.now.value
        looks.use(next)
        if (before.countsReps && !next.countsReps) stopListening()
    }

    fun tune(isOpen: Boolean) = local.update { it.copy(isTuning = isOpen) }

    /** Desde la carátula. Entrenando no se mueve nada: se ve el entreno. */
    fun openRoutine(id: String) {
        val routine = store.plan.value?.routines?.find { it.id == id } ?: return
        if (store.workout.value == null) local.update { Local(about = routine) }
    }

    /** Abre una rutina antes de empezarla, o la cierra con null. */
    fun about(routine: WatchRoutine?) = if (routine?.isFree == true) free(true) else local.update { it.copy(about = routine) }

    private fun thenSet(move: (WatchWorkout) -> WatchWorkout) {
        asked = null
        change { it?.let(move) }
        atSet()
    }

    /** Quien mantuvo pulsado «Terminar» ya lo ha dicho: solo se pregunta si no hay nada que guardar. */
    fun finishHeld() = if (store.workout.value?.setsDone == 0) show(Step.Leaving) else finish()

    /** Lo guarda y lo manda. Sin ninguna serie hecha no hay nada que guardar. */
    fun finish() {
        stopListening()
        later?.cancel()
        val workout = store.workout.value ?: return
        val done = workout.finish(System.currentTimeMillis())
        asked = null
        // Fuera de la pantalla: si se cierra la app justo ahora, el entreno se guarda igual
        saving.launch {
            if (done == null) store.keepWorkout(null) else store.finish(done)
            local.update { Local(finished = done, finishedFrom = workout.takeIf { done != null }) }
            if (done != null) phone.deliver(done)
        }
    }

    fun look(past: WatchPast?) = local.update { it.copy(past = past) }

    fun close() = local.update { it.copy(finished = null, finishedFrom = null) }

    /** El cambio se ve al momento y se guarda detrás. Con [isSettling], como al girar el bisel, se espera a que se pare para no escribir cada número. */
    private fun change(isSettling: Boolean = false, how: (WatchWorkout?) -> WatchWorkout?) {
        val before = store.workout.value
        val after = how(before)
        if (after == before) return
        store.setWorkout(after)
        later?.cancel()
        // Una serie hecha se escribe ya y nada la detiene; un número girando, cuando se pare
        if (!isSettling) saving.launch { store.saveWorkout() } else later = saving.launch {
            delay(400)
            store.saveWorkout()
        }
    }

    private companion object {
        const val IntroStays = 2_600L
    }
}
