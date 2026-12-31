package com.schwarckstudio.lionfitness.wear

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.watch.DoneOnWatch
import com.schwarckstudio.lionfitness.watch.RepCount
import com.schwarckstudio.lionfitness.watch.SetAt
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
import com.schwarckstudio.lionfitness.wear.ui.TimeStep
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
enum class Step { Set, Counting, Timing, Effort, Rest, Controls, Exercises, Plates, Leaving }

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
    val countsReps: Boolean = true,
    val hasSounds: Boolean = true,
    /** Las repeticiones que se ven las puso el reloj. */
    val isCounted: Boolean = false,
    val isChoosing: Boolean = false,
    /** El que se acaba de terminar, hasta que se cierra su resumen. */
    val finished: DoneOnWatch? = null,
    val finishedFrom: WatchWorkout? = null,
    val isDelivered: Boolean = false
)

class WatchViewModel(app: Application) : AndroidViewModel(app) {
    private val store = (app as WatchApp).store
    private val phone = (app as WatchApp).phone
    private val sensor = RepSensor(app)
    private val sounds = (app as WatchApp).sounds
    private val saving = (app as WatchApp).scope
    private var later: Job? = null

    private data class Local(
        val step: Step = Step.Set, val dialled: Dialled = Dialled.First, val reps: Int = 0, val timedFrom: Long = 0, val countsReps: Boolean = true, val hasSounds: Boolean = true, val isCounted: Boolean = false, val isChoosing: Boolean = false,
        val finished: DoneOnWatch? = null, val finishedFrom: WatchWorkout? = null
    )

    private val local = MutableStateFlow(Local(hasSounds = sounds.isOn.value))
    val state: StateFlow<WatchUiState> = combine(store.plan, store.workout, local, store.waiting) { plan, workout, here, waiting ->
        WatchUiState(
            plan, workout, here.step, here.dialled, here.reps, here.timedFrom, here.countsReps && sensor.exists, here.hasSounds, here.isCounted, here.isChoosing, here.finished, here.finishedFrom,
            isDelivered = here.finished != null && waiting.none { it.id == here.finished.id }
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, WatchUiState(store.plan.value, store.workout.value))

    /** Lo que pedía la rutina en la serie de ahora, antes de tocarla: para saber si se cambió el peso. */
    private var asked: Pair<SetAt, WatchSet>? = null
    private var counting: Job? = null
    private var timing: Job? = null

    init {
        viewModelScope.launch { phone.catchUp() }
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

    fun choose(isOpen: Boolean) = local.update { it.copy(isChoosing = isOpen) }

    fun start(routine: WatchRoutine) = change {
        choose(false)
        WatchWorkout.start(UUID.randomUUID().toString(), routine, store.plan.value?.restSeconds ?: 90, System.currentTimeMillis())
    }.also { atSet() }

    fun show(step: Step) {
        if (step != Step.Counting) counting?.cancel()
        local.update { it.copy(step = step) }
    }

    /** Vuelve a la serie que toca, con el bisel en el primer número y el reloj atento al movimiento. */
    fun atSet() {
        val workout = store.workout.value ?: return
        val at = workout.now ?: return show(Step.Leaving)
        if (asked?.first != at) asked = at to workout.exercises[at.exercise].sets[at.set]
        local.update { it.copy(step = Step.Set, dialled = Dialled.First, reps = 0, isCounted = false) }
        watchWrist()
    }

    private fun watchWrist() {
        counting?.cancel()
        val exercise = store.workout.value?.exercise ?: return
        if (!local.value.countsReps || !exercise.counts || !sensor.exists) return
        counting = viewModelScope.launch {
            sensor.reps().collect { count ->
                if (count.isSure && count.reps > 0) onReps(count)
            }
        }
    }

    /** Sube con cada repetición. Cuando la muñeca se queda quieta, las deja puestas en la serie: guardarlas lo decide la persona. */
    private fun onReps(count: RepCount) {
        // Un toque por repetición: se sabe cuántas van sin mirar
        if (count.reps > local.value.reps) getApplication<WatchApp>().nudge()
        local.update { it.copy(step = if (count.isOver) it.step else Step.Counting, reps = count.reps) }
        if (count.isOver) keepCount()
    }

    /** Deja en la serie lo contado hasta aquí: al parar la muñeca o al tocar la pantalla. */
    fun keepCount() {
        counting?.cancel()
        val reps = local.value.reps
        if (reps == 0) return atSet()
        change { it?.with(reps = reps) }
        local.update { it.copy(step = Step.Set, dialled = Dialled.Reps, isCounted = true) }
    }

    /** Pone en marcha una serie por tiempo. */
    fun startTime() {
        local.update { it.copy(step = Step.Timing, timedFrom = System.currentTimeMillis()) }
        val goal = store.workout.value?.set?.seconds ?: return
        timing?.cancel()
        timing = viewModelScope.launch {
            delay(goal * 1000L)
            getApplication<WatchApp>().run { buzz(GoalReached); sounds.play(Sounds.Kind.RestOver) }
        }
    }

    /** Para el cronómetro y deja en la serie lo que se ha aguantado: completarla lo decide la persona. */
    fun keepTime() {
        timing?.cancel()
        val seconds = ((System.currentTimeMillis() - local.value.timedFrom) / 1000).toInt()
        change { it?.with(seconds = seconds) }
        show(Step.Set)
    }

    fun dial(which: Dialled) = local.update { it.copy(dialled = which) }

    fun turn(which: Dialled, steps: Int) {
        dial(which)
        if (which == Dialled.Reps) local.update { it.copy(isCounted = false) }
        change(isSettling = true) { workout ->
            val exercise = workout?.exercise ?: return@change workout
            val set = workout.set ?: return@change workout
            if (which == Dialled.Reps) workout.with(reps = set.reps + steps) else workout.with(weight = set.weight + steps * exercise.step)
        }
    }

    fun turnTime(steps: Int) = change(isSettling = true) { workout -> workout?.set?.let { workout.with(seconds = (it.seconds ?: 0) + steps * TimeStep) } ?: workout }

    fun complete() {
        val counted = local.value.isCounted
        counting?.cancel()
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

    fun countReps(isOn: Boolean) {
        local.update { it.copy(countsReps = isOn) }
        if (!isOn) counting?.cancel()
    }

    fun sound(isOn: Boolean) {
        sounds.turn(isOn)
        local.update { it.copy(hasSounds = isOn) }
    }

    private fun thenSet(move: (WatchWorkout) -> WatchWorkout) {
        asked = null
        change { it?.let(move) }
        atSet()
    }

    /** Lo guarda y lo manda. Sin ninguna serie hecha no hay nada que guardar. */
    fun finish() {
        counting?.cancel()
        later?.cancel()
        val workout = store.workout.value ?: return
        val done = workout.finish(System.currentTimeMillis())
        asked = null
        // Fuera de la pantalla: si se cierra la app justo ahora, el entreno se guarda igual
        saving.launch {
            if (done == null) store.keepWorkout(null) else store.finish(done)
            local.update { Local(countsReps = it.countsReps, hasSounds = it.hasSounds, finished = done, finishedFrom = workout.takeIf { done != null }) }
            if (done != null) phone.deliver(done)
        }
    }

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
}
