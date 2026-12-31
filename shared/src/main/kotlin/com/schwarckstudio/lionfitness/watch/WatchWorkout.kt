package com.schwarckstudio.lionfitness.watch

import kotlinx.serialization.Serializable

/** Una serie dentro del entreno: de qué ejercicio y cuál de las suyas. */
@Serializable
data class SetAt(val exercise: Int, val set: Int)

/**
 * El entreno que va en el reloj. Cada cambio devuelve otro: así se guarda entero con cada serie y, si el reloj se apaga, sigue donde estaba.
 * Las horas son del reloj, en milisegundos.
 */
@Serializable
data class WatchWorkout(
    val id: String,
    val routineId: String? = null,
    val name: String,
    val color: Int,
    val startedAt: Long,
    val exercises: List<WatchExercise>,
    val done: Map<Int, List<DoneSet>> = emptyMap(),
    /** El ejercicio al que se ha saltado; sin él se sigue el orden. */
    val chosen: Int? = null,
    val restUntil: Long? = null,
    val restTotal: Int = 0,
    val restSeconds: Int = 90,
    val pausedAt: Long? = null,
    val pausedFor: Long = 0,
    val pulse: PulseSoFar = PulseSoFar(),
    /** La última serie hecha: de ella se pregunta el esfuerzo, y es la que se deshace. */
    val last: SetAt? = null
) {
    /** El orden de las series: en una superserie, una de cada ejercicio y vuelta a empezar. */
    private val order: List<SetAt>
        get() = groups().flatMap { group -> (0 until group.maxOf { exercises[it].sets.size }).flatMap { round -> group.filter { round < exercises[it].sets.size }.map { SetAt(it, round) } } }

    private fun groups(): List<List<Int>> {
        val groups = mutableListOf<MutableList<Int>>()
        exercises.forEachIndexed { index, exercise ->
            val before = groups.lastOrNull()?.takeIf { exercise.superset != null && exercises[it.last()].superset == exercise.superset }
            if (before != null) before += index else groups += mutableListOf(index)
        }
        return groups
    }

    private fun isDone(at: SetAt) = done[at.exercise].orEmpty().any { it.number == exercises[at.exercise].sets[at.set].number }

    /** La serie que toca; null si ya están todas. */
    val now: SetAt?
        get() {
            val left = order.filterNot(::isDone)
            val group = chosen?.let { index -> groups().find { index in it } }
            return left.firstOrNull { group != null && it.exercise in group } ?: left.firstOrNull()
        }

    /** Lo que falta, en el orden en que se hará: qué ejercicio y cuántas series le quedan. */
    val upcoming: List<Pair<Int, Int>>
        get() {
            val left = order.filterNot(::isDone)
            return (listOfNotNull(now) + left).map { it.exercise }.distinct().map { index -> index to left.count { it.exercise == index } }
        }

    val exercise: WatchExercise? get() = now?.let { exercises[it.exercise] }
    val set: WatchSet? get() = now?.let { exercises[it.exercise].sets[it.set] }
    val isPaused: Boolean get() = pausedAt != null
    val setsDone: Int get() = done.values.sumOf { it.size }

    fun doneOf(exercise: Int): Int = done[exercise].orEmpty().size

    fun seconds(now: Long): Long = ((pausedAt ?: now) - startedAt - pausedFor).coerceAtLeast(0) / 1000

    /** En pausa el descanso también se para. */
    fun restLeft(now: Long): Int = restUntil?.let { (((it - (pausedAt ?: now)) + 999) / 1000).toInt().coerceAtLeast(0) } ?: 0

    fun kilos(): Double = done.entries.sumOf { (index, sets) -> sets.filter { it.type != WatchSet.WARMUP }.sumOf { exercises[index].moved(it.weight, it.reps) } }

    /** Cambia lo que se va a hacer en la serie de ahora. */
    fun with(weight: Double? = null, reps: Int? = null, seconds: Int? = null, meters: Double? = null): WatchWorkout {
        val at = now ?: return this
        return changing(at) { it.copy(weight = (weight ?: it.weight).coerceAtLeast(0.0), reps = (reps ?: it.reps).coerceIn(0, MostReps), seconds = seconds?.coerceAtLeast(0) ?: it.seconds, meters = meters?.coerceAtLeast(0.0) ?: it.meters) }
    }

    /**
     * Da por hecha la serie de ahora. Si se cambió el peso, las que faltan de ese ejercicio y pedían el mismo se quedan con el nuevo.
     * Dentro de una superserie no se descansa hasta acabar la vuelta.
     */
    fun complete(now: Long, planned: WatchSet? = null, isCounted: Boolean = false): WatchWorkout {
        val at = this.now ?: return this
        val exercise = exercises[at.exercise]
        val set = exercise.sets[at.set]
        if (!set.isFilled(exercise.measure)) return this
        val made = DoneSet(exercise.id, set.number, set.type, set.weight, set.reps, set.seconds, set.meters, at = now, superset = exercise.superset, counted = isCounted)
        val asked = planned?.weight
        val lifted = if (asked == null || asked == set.weight) this else copy(exercises = exercises.replaced(at.exercise) { it.copy(sets = it.sets.mapIndexed { index, other -> if (index > at.set && other.type == set.type && other.weight == asked) other.copy(weight = set.weight) else other }) })
        val next = lifted.copy(done = done + (at.exercise to done[at.exercise].orEmpty() + made), last = at, chosen = chosen.takeIf { it == null || at.exercise in groups().first { group -> it in group } })
        val rests = next.now?.let { following -> !(sameRound(at, following)) } ?: false
        val rest = set.rest ?: restSeconds
        return if (rests && rest > 0) next.copy(restUntil = now + rest * 1000L, restTotal = rest) else next.copy(restUntil = null)
    }

    private fun sameRound(before: SetAt, after: SetAt): Boolean = before.set == after.set && groups().any { it.size > 1 && before.exercise in it && after.exercise in it }

    /** Cuántas más se podían en la última serie. Se guarda como en el teléfono: 10 es no poder ni una. */
    fun effort(more: Int): WatchWorkout = lastDone { it.copy(rpe = (10 - more.coerceIn(0, 4)).toFloat()) }

    /** La última serie hecha, para corregirla en el descanso. */
    val lastDone: DoneSet? get() = last?.let { at -> done[at.exercise]?.find { it.number == exercises[at.exercise].sets[at.set].number } }

    /** Corrige la última serie hecha. Las repeticiones que se cambian a mano dejan de ser las que contó el reloj. */
    fun fixLast(weight: Double? = null, reps: Int? = null): WatchWorkout =
        lastDone { it.copy(weight = (weight ?: it.weight).coerceAtLeast(0.0), reps = (reps ?: it.reps).coerceIn(1, MostReps), counted = it.counted && (reps == null || reps == it.reps)) }

    /** El pulso que había al acabar la última serie. */
    fun pulseAtLast(beats: Int): WatchWorkout = if (beats <= 0) this else lastDone { it.copy(pulse = beats) }

    private fun lastDone(change: (DoneSet) -> DoneSet): WatchWorkout {
        val at = last ?: return this
        val number = exercises[at.exercise].sets[at.set].number
        return copy(done = done + (at.exercise to done[at.exercise].orEmpty().map { if (it.number == number) change(it) else it }))
    }

    /** Quita la última serie dada por hecha y vuelve a ella. Se puede repetir: la siguiente es la que se hizo antes. */
    fun undo(): WatchWorkout {
        val at = last ?: return this
        val number = exercises[at.exercise].sets[at.set].number
        val left = done + (at.exercise to done[at.exercise].orEmpty().filterNot { it.number == number })
        return copy(done = left, last = left.latest(exercises), restUntil = null, chosen = at.exercise)
    }

    fun endRest(): WatchWorkout = copy(restUntil = null)

    fun moveRest(seconds: Int, now: Long): WatchWorkout {
        val until = (restUntil ?: return this) + seconds * 1000L
        return if (until <= now) endRest() else copy(restUntil = until, restTotal = maxOf(restTotal, ((until - now) / 1000).toInt()))
    }

    fun jumpTo(exercise: Int): WatchWorkout = if (exercise in exercises.indices) copy(chosen = exercise, restUntil = null) else this

    /** Añade un ejercicio al final. El que ya está no se repite: las series se buscan por su ejercicio. */
    fun add(exercise: WatchExercise): WatchWorkout =
        if (exercise.sets.isEmpty() || exercises.any { it.id == exercise.id }) this else copy(exercises = exercises + exercise.copy(superset = null))

    /** El ejercicio al que se le añadiría una serie: el de la última hecha o, si no hay ninguna, el de ahora. */
    val growing: Int? get() = last?.exercise ?: now?.exercise

    /** Una serie más de ese ejercicio, con los números de la última que se hizo, y se va a ella. */
    fun oneMore(exercise: Int): WatchWorkout {
        val before = exercises.getOrNull(exercise)?.sets?.maxByOrNull { it.number } ?: return this
        val made = done[exercise].orEmpty().maxByOrNull { it.number }
        val next = before.copy(
            number = before.number + 1, type = WatchSet.NORMAL, weight = made?.weight ?: before.weight, reps = made?.reps ?: before.reps, seconds = made?.seconds ?: before.seconds, meters = made?.meters ?: before.meters,
            lastWeight = null, lastReps = null
        )
        return copy(exercises = exercises.replaced(exercise) { it.copy(sets = it.sets + next) }, chosen = exercise)
    }

    /** Pasa al ejercicio siguiente que tenga algo pendiente; el de ahora se queda para el final. */
    fun skip(): WatchWorkout {
        val from = now?.exercise ?: return this
        val pending = order.filterNot(::isDone).map { it.exercise }.distinct() - groups().first { from in it }.toSet()
        return (pending.firstOrNull { it > from } ?: pending.firstOrNull())?.let(::jumpTo) ?: this
    }

    fun pause(now: Long): WatchWorkout = if (isPaused) this else copy(pausedAt = now)

    fun resume(now: Long): WatchWorkout {
        val stopped = now - (pausedAt ?: return this)
        return copy(pausedAt = null, pausedFor = pausedFor + stopped, restUntil = restUntil?.plus(stopped))
    }

    fun beat(beats: Int, now: Long = 0, most: Int = PulseZone.UsualTop): WatchWorkout = if (isPaused) this else copy(pulse = pulse.plus(beats, now, most))

    /** Para el historial; null si no se hizo ninguna serie: eso no es un entreno. */
    fun finish(now: Long, calories: Int = 0): DoneOnWatch? {
        if (setsDone == 0) return null
        return DoneOnWatch(id, routineId, name, startedAt, now, seconds(now), done.toSortedMap().values.flatten(), pulse.average, pulse.top, calories, moved = kilos(), zones = pulse.zones.map { it / 1000 }, line = pulse.line)
    }

    private fun changing(at: SetAt, change: (WatchSet) -> WatchSet) =
        copy(exercises = exercises.replaced(at.exercise) { exercise -> exercise.copy(sets = exercise.sets.replaced(at.set, change)) })

    companion object {
        private const val MostReps = 200

        fun start(id: String, routine: WatchRoutine, restSeconds: Int, now: Long): WatchWorkout =
            WatchWorkout(id, routine.id.takeUnless { routine.isReady }, routine.name, routine.color, now, routine.exercises.filter { it.sets.isNotEmpty() }, restSeconds = restSeconds)

        /** Sin rutina: empieza con un ejercicio y se van añadiendo. */
        fun free(id: String, name: String, color: Int, first: WatchExercise, restSeconds: Int, now: Long): WatchWorkout =
            WatchWorkout(id, null, name, color, now, listOf(first.copy(superset = null)), restSeconds = restSeconds)
    }
}

/** Si tiene lo que hace falta para guardarla: una serie sin repeticiones ni tiempo no se ha hecho. */
fun WatchSet.isFilled(measure: WatchMeasure): Boolean = when (measure) {
    WatchMeasure.WEIGHT, WatchMeasure.BODYWEIGHT -> reps > 0
    WatchMeasure.TIME -> (seconds ?: 0) > 0
    WatchMeasure.DISTANCE -> (seconds ?: 0) > 0 || (meters ?: 0.0) > 0
}

private fun <T> List<T>.replaced(index: Int, change: (T) -> T): List<T> = mapIndexed { at, item -> if (at == index) change(item) else item }

/** La serie que se hizo más tarde. */
internal fun Map<Int, List<DoneSet>>.latest(exercises: List<WatchExercise>): SetAt? =
    flatMap { (index, sets) -> sets.map { index to it } }.maxByOrNull { it.second.at }?.let { (index, set) -> SetAt(index, exercises[index].sets.indexOfFirst { it.number == set.number }) }
