package com.schwarckstudio.lionfitness.watch

import kotlin.math.abs
import kotlinx.serialization.Serializable

/**
 * El entreno en marcha tal como se lo cuentan el teléfono y el reloj. Es uno solo y ninguno de los dos manda: cada dato lleva su marca de cuándo se cambió ([LiveSet.stamp] y las demás)
 * y al juntar las dos versiones gana la más nueva, sea cual sea el orden en que lleguen.
 */
@Serializable
data class LiveWorkout(
    val id: String, val routineId: String? = null, val name: String, val color: Int, val startedAt: Long, val isWoman: Boolean = false,
    val shape: LiveShape, val sets: List<LiveSet> = emptyList(), val rest: LiveRest = LiveRest(), val clock: LiveClock, val open: LiveOpen = LiveOpen(), val end: LiveEnd? = null
) {
    val setsDone: Int get() = sets.count { it.isDone }
    internal val newest: Long get() = maxOf(maxOf(shape.stamp, rest.stamp, clock.stamp), open.stamp, sets.maxOfOrNull { it.stamp } ?: 0)

    /** Cuándo se tocó por última vez, para no revivir uno que quedó olvidado. */
    val touchedAt: Long get() = maxOf(startedAt, newest)

    /** Junta las dos versiones de un mismo entreno. Da lo mismo cuál se junte con cuál y cuántas veces. */
    fun with(other: LiveWorkout): LiveWorkout {
        if (other.id != id) return this
        val theirs = other.sets.associateBy { it.key }
        val mine = sets.associateBy { it.key }
        return copy(
            shape = newer(shape, other.shape) { it.stamp }, rest = newer(rest, other.rest) { it.stamp }, clock = newer(clock, other.clock) { it.stamp }, open = newer(open, other.open) { it.stamp },
            sets = (mine.keys + theirs.keys).map { key -> mine[key]?.let { own -> theirs[key]?.let(own::with) ?: own } ?: theirs.getValue(key) }.sortedWith(compareBy({ it.exerciseId }, { it.number })),
            // Si uno lo guarda y el otro lo descarta a la vez, se guarda: nunca se pierde un entreno
            end = if (end == LiveEnd.Saved || other.end == LiveEnd.Saved) LiveEnd.Saved else end ?: other.end
        )
    }
}

@Serializable
enum class LiveEnd { Saved, Dropped }

/** Qué ejercicios lleva y con qué series, sin los números que se hacen. */
@Serializable
data class LiveShape(val exercises: List<WatchExercise>, val stamp: Long = 0)

/** Hasta cuándo se descansa. */
@Serializable
data class LiveRest(val until: Long? = null, val total: Int = 0, val stamp: Long = 0)

/** El tiempo del entreno: en marcha, desde cuándo cuenta; en pausa, los segundos que llevaba. */
@Serializable
data class LiveClock(val since: Long? = null, val elapsed: Long = 0, val stamp: Long = 0)

/** El ejercicio por el que se va. */
@Serializable
data class LiveOpen(val exerciseId: String? = null, val stamp: Long = 0)

/** Una serie, con lo que se va a hacer o lo que se hizo. */
@Serializable
data class LiveSet(
    val exerciseId: String, val number: Int, val isDone: Boolean = false, val weight: Double = 0.0, val reps: Int = 0, val seconds: Int? = null, val meters: Double? = null, val rpe: Float? = null,
    /** A qué hora se hizo. */
    val at: Long = 0,
    val counted: Boolean = false, val pulse: Int? = null, val stamp: Long = 0,
    /** Cuándo se quitó la marca de hecha por última vez. */
    val undone: Long = 0
) {
    val key: Pair<String, Int> get() = exerciseId to number

    internal fun says(other: LiveSet): Boolean = copy(stamp = 0, undone = 0) == other.copy(stamp = 0, undone = 0)

    /** Una serie hecha solo deja de estarlo si alguien la deshizo después: girar un número en el otro aparato a la vez no la borra. */
    internal fun with(other: LiveSet): LiveSet {
        val last = maxOf(undone, other.undone)
        val winner = when {
            isDone == other.isDone -> newer(this, other) { it.stamp }
            isDone -> if (other.undone > stamp) other else this
            else -> if (undone > other.stamp) this else other
        }
        return winner.copy(undone = last)
    }
}

/** El de marca más alta; a igualdad, siempre el mismo de los dos, para que ambos aparatos elijan igual. */
private fun <T : Any> newer(one: T, other: T, stamp: (T) -> Long): T =
    compareValuesBy(one, other, stamp, { it.toString() }).let { if (it >= 0) one else other }

/** Cuál se queda cuando cada aparato empezó el suyo sin saber del otro: cede el que no tiene nada hecho. Con series en los dos no cede ninguno, y cada uno se guarda. */
fun yields(mine: LiveWorkout, theirs: LiveWorkout): Boolean = mine.setsDone == 0 && (theirs.setsDone > 0 || theirs.startedAt > mine.startedAt)

/**
 * La libreta de cada aparato. Compara lo que hay ahora en su motor con lo que había la última vez: lo que cambió, lo cambió la persona aquí, y se le pone marca nueva para contarlo.
 * Lo que llega del otro se junta y se da por visto, así que nunca se devuelve como si fuera un cambio propio.
 */
class LiveLedger(private val now: () -> Long = System::currentTimeMillis) {
    /** Lo que se sabe entre los dos. */
    var known: LiveWorkout? = null
        private set
    private var seen: LiveWorkout? = null

    /** Al arrancar: lo que se había contado antes de que se cerrara la app. */
    fun recall(told: LiveWorkout?) {
        known = told
        seen = told
    }

    /** Mira el motor de aquí. Devuelve lo que hay que contar, o null si no ha cambiado nada. */
    fun local(here: LiveWorkout): LiveWorkout? {
        val before = known
        val last = seen
        if (before == null || last == null || before.id != here.id) return here.stamped(now()).also { known = it; seen = here }
        val stamp = maxOf(now(), before.newest + 1)
        val old = last.sets.associateBy { it.key }
        val told = before.sets.associateBy { it.key }
        val changed = here.sets.filter { set -> old[set.key]?.says(set) != true }.map { set ->
            val was = told[set.key]
            set.copy(stamp = stamp, undone = if (was?.isDone == true && !set.isDone) stamp else was?.undone ?: 0)
        }
        val next = before.copy(
            shape = if (here.shape.exercises == last.shape.exercises) before.shape else here.shape.copy(stamp = stamp),
            rest = if (sameRest(last.rest, here.rest)) before.rest else here.rest.copy(stamp = stamp),
            clock = if (sameClock(last.clock, here.clock)) before.clock else here.clock.copy(stamp = stamp),
            open = if (here.open.exerciseId == last.open.exerciseId) before.open else here.open.copy(stamp = stamp),
            sets = if (changed.isEmpty()) before.sets else changed.associateBy { it.key }.let { new -> before.sets.map { new[it.key] ?: it } + changed.filter { it.key !in told } }
        )
        // La hora corre sola: se guarda la de antes para que la diferencia no se vaya sumando sin que nadie la note
        seen = here.copy(clock = if (sameClock(last.clock, here.clock)) last.clock else here.clock)
        if (next == before) return null
        known = next
        return next
    }

    /** Junta lo del otro. Devuelve cómo queda, para ponerlo en el motor de aquí, o null si no trae nada nuevo. Antes hay que haber mirado lo de aquí con [local]. */
    fun remote(theirs: LiveWorkout): LiveWorkout? {
        val before = known?.takeIf { it.id == theirs.id } ?: return theirs.also { known = it }
        val merged = before.with(theirs)
        if (merged == before.with(before)) return null
        known = merged
        return merged
    }

    /** Cómo quedó el motor de aquí tras ponerle lo del otro. */
    fun applied(here: LiveWorkout) {
        seen = here
    }

    /** Se terminó aquí. Null si ya se sabía. */
    fun ended(how: LiveEnd): LiveWorkout? {
        val before = known?.takeIf { it.end == null } ?: return null
        return before.copy(end = how).also { known = it }
    }

    private fun LiveWorkout.stamped(at: Long) =
        copy(shape = shape.copy(stamp = at), sets = sets.map { it.copy(stamp = at) }, rest = rest.copy(stamp = at), clock = clock.copy(stamp = at), open = open.copy(stamp = at))

    /** Un descanso que se acabó solo no es un cambio: los dos lo saben por su reloj. */
    private fun sameRest(one: LiveRest, other: LiveRest): Boolean {
        val edge = now() + Ending
        val a = one.until?.takeIf { it > edge }
        val b = other.until?.takeIf { it > edge }
        return if (a == null || b == null) a == b else abs(a - b) <= Close
    }

    private fun sameClock(one: LiveClock, other: LiveClock): Boolean =
        if (one.since != null && other.since != null) abs(one.since - other.since) <= Drift else one.since == null && other.since == null && abs(one.elapsed - other.elapsed) <= 2

    private companion object {
        const val Ending = 1_500L
        const val Close = 400L
        const val Drift = 2_500L
    }
}

private fun WatchSet.bare() = copy(weight = 0.0, reps = 0, seconds = null, meters = null)

/** Un ejercicio sin los números de sus series, para [LiveShape]. */
fun WatchExercise.bare(): WatchExercise = copy(sets = sets.map { it.bare() })

/** El entreno del reloj, contado. */
fun WatchWorkout.toLive(now: Long, isWoman: Boolean = false): LiveWorkout = LiveWorkout(
    id = id, routineId = routineId, name = name, color = color, startedAt = startedAt, isWoman = isWoman, shape = LiveShape(exercises.map { it.bare() }),
    sets = exercises.flatMapIndexed { index, exercise ->
        exercise.sets.map { set ->
            val made = done[index].orEmpty().find { it.number == set.number }
            if (made == null) LiveSet(exercise.id, set.number, weight = set.weight, reps = set.reps, seconds = set.seconds, meters = set.meters)
            else LiveSet(exercise.id, set.number, true, made.weight, made.reps, made.seconds, made.meters, made.rpe, made.at, made.counted, made.pulse)
        }
    },
    rest = LiveRest(restUntil, if (restUntil == null) 0 else restTotal), clock = if (isPaused) LiveClock(null, seconds(now)) else LiveClock(startedAt + pausedFor),
    open = LiveOpen(exercise?.id)
)

/** Lo mismo, hecho entreno del reloj. [before] es el que había aquí, si era este. */
fun LiveWorkout.toWatch(before: WatchWorkout?, now: Long, restSeconds: Int = 90): WatchWorkout {
    val made = sets.associateBy { it.key }
    val exercises = shape.exercises.map { exercise ->
        exercise.copy(sets = exercise.sets.map { set -> made[exercise.id to set.number]?.let { set.copy(weight = it.weight, reps = it.reps, seconds = it.seconds, meters = it.meters) } ?: set })
    }
    val done = exercises.mapIndexed { index, exercise ->
        index to exercise.sets.mapNotNull { set ->
            made[exercise.id to set.number]?.takeIf { it.isDone }?.let { DoneSet(exercise.id, set.number, set.type, it.weight, it.reps, it.seconds, it.meters, it.rpe, it.at, it.pulse, exercise.superset, it.counted) }
        }
    }.filter { it.second.isNotEmpty() }.toMap()
    val since = clock.since
    val was = before?.takeIf { it.id == id }
    val paused = if (since != null) null else was?.pausedAt?.takeIf { was.seconds(now) == clock.elapsed } ?: now
    val last = done.latest(exercises)
    val workout = WatchWorkout(
        id = id, routineId = routineId, name = name, color = color, startedAt = startedAt, exercises = exercises, done = done, restUntil = rest.until?.takeIf { it > now }, restTotal = rest.total,
        restSeconds = was?.restSeconds ?: restSeconds, pausedAt = paused, pausedFor = if (since != null) since - startedAt else (paused ?: now) - startedAt - clock.elapsed * 1000, pulse = was?.pulse ?: PulseSoFar(), last = last
    )
    // Solo se marca el salto si no es el que tocaba por orden
    val open = exercises.indexOfFirst { it.id == open.exerciseId }
    return if (open < 0 || workout.now?.exercise == open) workout else workout.copy(chosen = open)
}
