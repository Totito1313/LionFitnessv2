package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.JournalEntryEntity
import com.schwarckstudio.lionfitness.data.model.Gear
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.MusclePart
import com.schwarckstudio.lionfitness.data.model.PainArea
import com.schwarckstudio.lionfitness.data.model.zone
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.util.inLanguage
import com.schwarckstudio.lionfitness.util.toLocalDate
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** Qué se quiere entrenar. */
enum class RoutineFocus(private val es: String, private val en: String, val muscles: Set<Muscle>?) {
    /** Lo que más lejos va de su meta esta semana. */
    Needed("Lo que me falta", "What I’m missing", null),
    Full("Cuerpo entero", "Full body", Muscle.entries.toSet()),
    Push("Empuje", "Push", setOf(Muscle.CHEST, Muscle.DELTS, Muscle.TRICEPS)),
    Pull("Tirón", "Pull", setOf(Muscle.LATS, Muscle.UPPER_BACK, Muscle.TRAPS, Muscle.BICEPS, Muscle.FOREARMS)),
    Legs("Pierna", "Legs", setOf(Muscle.QUADS, Muscle.HAMSTRINGS, Muscle.GLUTES, Muscle.CALVES, Muscle.ADDUCTORS, Muscle.ABDUCTORS)),
    Upper("Torso", "Upper body", Push.muscles!! + Pull.muscles!!),
    Core("Abdomen", "Core", setOf(Muscle.ABDOMINALS, Muscle.OBLIQUES));

    val label: String get() = inLanguage(es, en)
}

/** De dónde salen los ejercicios. */
enum class ExerciseSource(private val es: String, private val en: String) {
    Mixed("Mezcla", "Mix"), Mine("Los que hago", "Mine"), Favorites("Favoritos", "Favourites"), New("Sin probar", "Untried");

    val label: String get() = inLanguage(es, en)
}

/** Lo que pide la persona. [muscle], si se viene de uno en concreto. */
@Serializable
data class CoachWish(
    val focus: RoutineFocus = RoutineFocus.Needed, val minutes: Int = 60, val source: ExerciseSource = ExerciseSource.Mixed, val gear: Set<Gear> = Gear.entries.toSet(),
    val muscle: Muscle? = null
) {
    companion object {
        private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }

        fun read(saved: String?): CoachWish = (saved?.let { runCatching { json.decodeFromString<CoachWish>(it) }.getOrNull() } ?: CoachWish()).let {
            // Quien tenía todo marcado antes de que existiera la rueda, la sigue teniendo
            if (it.gear.size == Gear.entries.size - 1 && Gear.Wheel !in it.gear) it.copy(gear = Gear.entries.toSet()) else it
        }

        /** El músculo del que se venía no se guarda: la próxima vez se vendrá de otro sitio. */
        fun write(wish: CoachWish): String = json.encodeToString(wish.copy(muscle = null))
    }
}

/** Con qué criterio se eligen los ejercicios. Se cambia en Administración. Los que terminan en `Boost` son tantos por ciento de más en los puntos. */
@Serializable
data class RoutineRules(
    val setsEach: Int = 3,
    /** Series de un músculo en un mismo día, como mucho: el resto de la semana también cuenta. */
    val mostPerMuscle: Int = 8,
    /** Días que se deja a un músculo tras trabajarlo. */
    val restDays: Int = 2,
    /** A cuánto esfuerzo: 8 es dejar dos repeticiones por hacer. */
    val targetRpe: Float = 8f,
    val compoundFrom: Int = 6, val compoundTo: Int = 10,
    val isolationFrom: Int = 10, val isolationTo: Int = 15,
    val compoundRest: Int = 120, val isolationRest: Int = 75,
    val compoundBoost: Int = 15,
    val favoriteBoost: Int = 20,
    val knownBoost: Int = 15,
    /** Los de toda la vida: [Staples]. */
    val standardBoost: Int = 50,
    /** Lo que baja, en tanto por ciento, uno poco corriente que la persona no ha hecho nunca. */
    val rareCut: Int = 45,
    /** Lo que baja otro más de lo mismo si aún quedan zonas o músculos esperando. */
    val repeatCut: Int = 50,
    /** Por cada semana sin hacerlo, hasta tres. */
    val awayBoost: Int = 8,
    /** Si da en la parte del músculo que menos se ha trabajado. */
    val forgottenBoost: Int = 20
)

/** Todo lo que se sabe de la persona a la hora de aconsejarla. */
data class CoachFacts(
    val reports: List<WorkoutReport>, val exercises: List<Exercise>, val goals: Map<Muscle, SetGoal>, val entries: List<JournalEntryEntity>, val plates: Collection<Double>, val today: LocalDate,
    val profile: TrainingProfile = TrainingProfile()
)

/** Cómo va un músculo y qué se le quiere dar hoy. */
data class MuscleNeed(
    val muscle: Muscle,
    /** Las series de los últimos siete días. */
    val done: Float,
    val goal: SetGoal,
    val wanted: Float,
    /** Se trabajó hace nada: se le da menos. */
    val isTired: Boolean
)

/** Por qué se elige un ejercicio, siempre con un dato de la persona detrás. */
sealed interface PickReason {
    /** Sin historial no se puede decir que algo va corto: se dice a dónde se quiere llegar. */
    data class Start(val muscle: Muscle, val from: Int) : PickReason
    data class Behind(val muscle: Muscle, val done: Float, val from: Int) : PickReason
    data class Room(val muscle: Muscle, val done: Float, val to: Int) : PickReason
    data class Forgotten(val part: MusclePart) : PickReason
    data class Away(val weeks: Int) : PickReason
    data class Compound(val muscles: List<Muscle>) : PickReason
    data class Comfortable(val times: Int) : PickReason
    data object New : PickReason
    data object Favorite : PickReason
}

/** Lo que sube o baja la nota de un ejercicio: 1 lo deja igual. */
data class PickFactor(val kind: Kind, val times: Float) {
    enum class Kind { Compound, Favorite, Known, Standard, Rare, Repeat, Away, Forgotten }
}

/** La nota de un ejercicio: [fit], las series útiles que da, por cada uno de sus [factors]. */
data class ScoredExercise(val exercise: Exercise, val fit: Float, val factors: List<PickFactor>, val reasons: List<PickReason>) {
    val points: Float get() = factors.fold(fit) { points, factor -> points * factor.times }
}

data class CoachPlan(
    val draft: RoutineDraft,
    val needs: List<MuscleNeed>,
    /** Los que más nota sacaron al empezar a elegir, para ver cómo se decide. */
    val considered: List<ScoredExercise>
) {
    /** Las series de cada músculo que añade. */
    fun added(muscle: Muscle): Float = draft.exercises.sumOf { ((it.exercise.work.muscles[muscle] ?: 0f) * it.sets).toDouble() }.toFloat()
}

/** Las repeticiones de cada serie que quedan cerca del fallo, que son las que más cuentan: hasta cinco. Es una manera de comparar, no una medida exacta. */
fun RoutineDraft.effectiveReps(): Int = exercises.sumOf { exercise ->
    val reps = exercise.reps?.average() ?: return@sumOf 0.0
    exercise.sets * minOf(reps, (EFFECTIVE - (10.0 - (exercise.rpe ?: 8f))).coerceAtLeast(0.0))
}.roundToInt()

private const val EFFECTIVE = 5.0

/** Lo que se tarda en llegar a la primera serie de verdad. */
private const val WARM_UP = 300
private const val WORK = 45
private const val MOST_EXERCISES = 8
private const val LEAST_POINTS = 0.6f
private const val TIRED_SHARE = 0.35f
private const val SHOWN = 12

/** Lo que cuenta el músculo que más gana con un ejercicio, el segundo, el tercero…: hacer un poco de todo no gana a hacer bien lo que falta. */
private val Shares = listOf(1f, 0.5f, 0.25f, 0.1f)

/** Una meta de tantas series cuenta el doble que ninguna. */
private const val BIG_GOAL = 20f

/** Desde cuántos entrenos se puede decir que algo «no lo has probado». */
private const val WITH_HISTORY = 3

/** Lo que se sabe de cada ejercicio por haberlo hecho. */
private class Past(facts: CoachFacts) {
    val times: Map<String, List<Pair<LocalDate, ExerciseReport>>> = facts.reports.flatMap { report -> report.exercises.filter { it.workingSets.isNotEmpty() }.map { report.startTime.toLocalDate() to it } }
        .groupBy { it.second.exerciseId }.mapValues { (_, all) -> all.sortedBy { it.first } }
    val comfort = comfortOf(journalOf(facts.reports, facts.entries)).associateBy { it.exercise.exerciseId }
    private val lately = facts.reports.filter { it.startTime.toLocalDate() > facts.today.minusDays(14) }.map { it.muscleWork to 1 }.totalWork()

    /** La parte de cada músculo que menos se ha tocado en dos semanas, si unas han trabajado bastante más que otras. */
    val forgotten: Set<MusclePart> = Muscle.entries.mapNotNull { muscle ->
        if (muscle in lately.loose) return@mapNotNull null
        val parts = MusclePart.entries.filter { it.muscle == muscle }.map { it to (lately.parts[it] ?: 0f) }
        parts.takeIf { it.size > 1 && it.maxOf { part -> part.second } >= 4f }?.minBy { it.second }?.takeIf { least -> least.second <= parts.maxOf { it.second } / 3 }?.first
    }.toSet()
}

/** Los músculos que se quejan con cada molestia. */
val PainArea.muscles: Set<Muscle>
    get() = when (this) {
        PainArea.Neck -> setOf(Muscle.TRAPS)
        PainArea.Shoulder -> setOf(Muscle.DELTS, Muscle.CHEST)
        PainArea.Elbow -> setOf(Muscle.BICEPS, Muscle.TRICEPS, Muscle.FOREARMS)
        PainArea.Wrist -> setOf(Muscle.FOREARMS)
        PainArea.Chest -> setOf(Muscle.CHEST)
        PainArea.UpperBack -> setOf(Muscle.UPPER_BACK, Muscle.LATS, Muscle.TRAPS)
        PainArea.LowerBack -> setOf(Muscle.LOWER_BACK, Muscle.HAMSTRINGS)
        PainArea.Core -> setOf(Muscle.ABDOMINALS, Muscle.OBLIQUES)
        PainArea.Hip -> setOf(Muscle.GLUTES, Muscle.ABDUCTORS, Muscle.ADDUCTORS)
        PainArea.Thigh -> setOf(Muscle.QUADS, Muscle.HAMSTRINGS)
        PainArea.Knee -> setOf(Muscle.QUADS, Muscle.HAMSTRINGS, Muscle.CALVES)
        PainArea.Calf, PainArea.Ankle -> setOf(Muscle.CALVES)
    }

/** Cuántas series se le quieren dar hoy a cada músculo. */
fun needsOf(facts: CoachFacts, wish: CoachWish, rules: RoutineRules = RoutineRules()): List<MuscleNeed> {
    val asked = wish.muscle?.let(::setOf) ?: wish.focus.muscles
    val week = facts.reports.filter { it.startTime.toLocalDate() > facts.today.minusDays(7) }
    val done = week.map { it.muscleWork to 1 }.totalWork().muscles
    val fresh = week.filter { it.startTime.toLocalDate() > facts.today.minusDays(rules.restDays.toLong()) }.map { it.muscleWork to 1 }.totalWork().muscles
    return facts.goals.filter { (muscle, goal) -> if (asked == null) goal.isFollowed else muscle in asked }.map { (muscle, goal) ->
        val sets = done[muscle] ?: 0f
        val tired = (fresh[muscle] ?: 0f) >= rules.setsEach
        // Los pequeños ya trabajan acompañando: con llegar a su mínimo basta
        val middle = if (goal.from <= SMALL_GOAL) goal.from.toFloat() else (goal.from + goal.to) / 2f
        // Si se pide un músculo, algo se le da aunque ya haya llegado
        val least = if (asked == null || !goal.isFollowed) 0f else minOf(rules.setsEach.toFloat(), middle)
        val wanted = (middle - sets).coerceIn(least, rules.mostPerMuscle.toFloat())
        MuscleNeed(muscle, sets, goal, if (tired && wish.muscle == null) wanted * TIRED_SHARE else wanted, tired)
    }.sortedByDescending { it.wanted }
}

/** Hasta esta meta, el músculo es de los que ya se llevan lo suyo con los grandes. */
private const val SMALL_GOAL = 3

/** Los ejercicios que valen: con lo que se tiene, que se sepan hacer y que no toquen lo que duele. */
private fun candidates(facts: CoachFacts, wish: CoachWish, past: Past, rest: RestRules): List<Exercise> {
    val isNew = facts.profile.experience == Experience.New
    val painful = openPains(facts.entries, emptyMap(), facts.today, rest.painDays).filter { it.level >= rest.stopPain }.flatMap { it.area.muscles }.toSet()
    return facts.exercises.filter { exercise ->
        val isKnown = exercise.id in past.times
        exercise.sameAs == null && !exercise.isStretch && exercise.category != CARDIO && exercise.measure != Measure.DISTANCE && Gear.of(exercise.equipment) in wish.gear &&
            // A quien empieza, los que se aprenden pronto
            (isKnown || exercise.difficulty.lowercase().let { it !in HARD && (!isNew || it.isEmpty() || it in EASY) }) && !exercise.strains(facts.profile.care) && past.comfort[exercise.id]?.hurts != true &&
            exercise.work.muscles.none { (muscle, share) -> share >= 1f && muscle in painful } &&
            when (wish.source) {
                ExerciseSource.Mixed -> true
                ExerciseSource.Mine -> isKnown
                ExerciseSource.Favorites -> exercise.isFavorite
                ExerciseSource.New -> !isKnown
            }
    }
}

private const val CARDIO = "cardio"
private val EASY = setOf("beginner", "principiante")
internal val HARD = setOf("expert", "advanced", "avanzado")

private fun score(
    exercise: Exercise, left: Map<Muscle, Float>, facts: CoachFacts, needs: Map<Muscle, MuscleNeed>, past: Past, rules: RoutineRules, picks: List<Exercise> = emptyList()
): ScoredExercise {
    val work = exercise.work
    // Lo que no hace falta resta un poco: así no se cuela un ejercicio que cansa lo que ya va sobrado
    val (useful, spare) = work.muscles.entries.partition { (left[it.key] ?: 0f) > 0f }
    // Los que piden más series van primero: con poco tiempo, antes una sentadilla que un curl
    val gains = useful.map { (muscle, share) -> share * minOf(left.getValue(muscle), rules.setsEach.toFloat()) * (1 + (needs[muscle]?.goal?.from ?: 0) / BIG_GOAL) }.sortedDescending()
    val fit = gains.mapIndexed { index, gain -> gain * (Shares.getOrNull(index) ?: 0f) }.sum() - spare.sumOf { (it.value * 0.3f).toDouble() }.toFloat()
    val times = past.times[exercise.id].orEmpty()
    val weeks = times.lastOrNull()?.first?.let { ChronoUnit.WEEKS.between(it, facts.today).toInt() } ?: 0
    val forgotten = work.parts.filter { it.value >= 1f }.keys.firstOrNull { it in past.forgotten && (left[it.muscle] ?: 0f) > 0f }
    val main = work.muscles.filter { it.value >= 1f }.keys.maxByOrNull { left[it] ?: 0f }
    // Si aún no se ha tocado media persona, repetir espalda espera; con todo empezado, solo espera repetir el mismo músculo
    val mains = picks.mapNotNull { it.mainMuscle }
    val zonesWait = left.any { (muscle, sets) -> sets >= 2f && muscle.zone != main?.zone && mains.none { it.zone == muscle.zone } }
    val musclesWait = left.any { (muscle, sets) -> sets >= 2f && muscle != main && muscle !in mains }
    val repeats = (if (zonesWait) mains.count { it.zone == main?.zone } else if (musclesWait) mains.count { it == main } else 0) + if (picks.any { it.work.parts == work.parts && it.compound == exercise.compound }) 1 else 0
    fun boost(kind: PickFactor.Kind, percent: Int) = PickFactor(kind, 1 + percent / 100f)
    val factors = listOfNotNull(
        if (exercise.compound == true) boost(PickFactor.Kind.Compound, rules.compoundBoost) else null,
        if (exercise.isFavorite) boost(PickFactor.Kind.Favorite, rules.favoriteBoost) else null,
        if (times.isNotEmpty()) boost(PickFactor.Kind.Known, rules.knownBoost) else null,
        if (exercise.id in Staples) boost(PickFactor.Kind.Standard, rules.standardBoost) else if (times.isEmpty() && !exercise.isFavorite && !exercise.isCustom) boost(PickFactor.Kind.Rare, -rules.rareCut) else null,
        if (repeats > 0) PickFactor(PickFactor.Kind.Repeat, (1 - rules.repeatCut / 100f).pow(repeats)) else null,
        if (weeks > 0) boost(PickFactor.Kind.Away, rules.awayBoost * weeks.coerceAtMost(3)) else null,
        if (forgotten != null) boost(PickFactor.Kind.Forgotten, rules.forgottenBoost) else null
    )
    val hasHistory = facts.reports.size >= WITH_HISTORY
    val reasons = buildList {
        main?.let(needs::get)?.let { need ->
            add(if (!hasHistory && need.done == 0f) PickReason.Start(need.muscle, need.goal.from) else if (need.done < need.goal.from) PickReason.Behind(need.muscle, need.done, need.goal.from) else PickReason.Room(need.muscle, need.done, need.goal.to))
        }
        if (forgotten != null) add(PickReason.Forgotten(forgotten))
        if (weeks >= 2) add(PickReason.Away(weeks))
        if (exercise.compound == true && work.muscles.size >= 3) add(PickReason.Compound(work.muscles.entries.sortedByDescending { it.value }.map { it.key }.take(3)))
        if (times.isEmpty() && hasHistory) add(PickReason.New)
        if (exercise.isFavorite) add(PickReason.Favorite)
        past.comfort[exercise.id]?.takeIf { it.hurt == 0 && it.told >= 3 }?.let { add(PickReason.Comfortable(it.told)) }
    }
    return ScoredExercise(exercise, fit, factors, reasons)
}

private const val REASONS = 2

/** Lo que se pide a un ejercicio: series, repeticiones, peso y por qué. [told]: los músculos de los que ya se ha dicho que van cortos. */
private fun ScoredExercise.asked(sets: Int, facts: CoachFacts, past: Past, rules: CoachRules, told: Set<Muscle>): DraftExercise {
    val routine = rules.routine
    val isCompound = exercise.compound == true
    val isCore = exercise.work.muscles.filter { it.value >= 1f }.keys.all { it.isCore }
    val reps = when {
        !exercise.measure.hasReps -> null
        !isCompound || isCore -> routine.isolationFrom..routine.isolationTo
        // Sin peso que ajustar, el margen es más ancho
        exercise.measure == Measure.BODYWEIGHT -> routine.compoundFrom..routine.isolationTo
        else -> routine.compoundFrom..routine.compoundTo
    }
    val days = past.times[exercise.id].orEmpty().takeLast(3).map { (day, report) -> LoadDay(day, report.sets) }
    val load = if (exercise.measure == Measure.WEIGHT) nextLoad(days, reps, loadStep(exercise.equipment, facts.plates), facts.today, rules.load) else null
    // Decir de cuatro ejercicios seguidos que la espalda va corta no explica nada: se pasa a lo que tiene cada uno
    val (repeated, own) = reasons.partition { it.about in told }
    return DraftExercise(
        exercise, sets, reps, load?.kilos, routine.targetRpe.takeIf { reps != null }, if (isCompound) routine.compoundRest else routine.isolationRest,
        seconds = if (exercise.measure == Measure.TIME) 30 else null, why = (own + repeated).take(REASONS).joinToString(" ") { it.text() }
    )
}

/** Una rutina para hoy; null si no hay nada que haga falta o con qué hacerlo. [skip]: los que ya se han visto y no convencieron. */
fun recommendRoutine(facts: CoachFacts, wish: CoachWish, given: CoachRules = CoachRules(), skip: Set<String> = emptySet()): CoachPlan? {
    val rules = given.copy(routine = given.routine.fitting(facts.profile))
    val routine = rules.routine
    val needs = needsOf(facts, wish, routine)
    val byMuscle = needs.associateBy { it.muscle }
    val left = needs.associate { it.muscle to it.wanted }.toMutableMap()
    val past = Past(facts)
    val pool = candidates(facts, wish, past, rules.rest).filter { it.id !in skip }.toMutableList()
    var considered = emptyList<ScoredExercise>()
    var seconds = wish.minutes * 60 - WARM_UP
    val picks = mutableListOf<DraftExercise>()
    val told = mutableSetOf<Muscle>()
    while (picks.size < MOST_EXERCISES) {
        val scored = pool.map { score(it, left, facts, byMuscle, past, routine, picks.map { pick -> pick.exercise }) }.sortedByDescending { it.points }
        if (picks.isEmpty()) considered = scored.take(SHOWN)
        val best = scored.firstOrNull()?.takeIf { it.points >= LEAST_POINTS } ?: break
        val most = best.exercise.work.muscles.filter { it.value >= 1f }.keys.maxOfOrNull { left[it] ?: 0f } ?: break
        val rest = if (best.exercise.compound == true) routine.compoundRest else routine.isolationRest
        val room = seconds / (rest + WORK)
        // Una serie suelta de un ejercicio no vale la pena: se acaba antes
        if (room < 2) break
        // Con otros esperando, mejor un ejercicio más que una serie más
        val othersWait = left.any { (muscle, sets) -> sets >= 2f && muscle != best.exercise.mainMuscle && picks.none { it.exercise.mainMuscle == muscle } }
        val sets = (if (most >= routine.setsEach + 2 && !othersWait) routine.setsEach + 1 else if (most < 2f) routine.setsEach - 1 else routine.setsEach).coerceIn(2, maxOf(2, room))
        picks += best.asked(sets, facts, past, rules, told)
        told += best.reasons.mapNotNull { it.about }
        seconds -= sets * (rest + WORK)
        best.exercise.work.muscles.forEach { (muscle, share) -> left[muscle]?.let { left[muscle] = it - share * sets } }
        pool -= best.exercise
    }
    if (picks.isEmpty()) return null
    // Los que mueven más cosa, con el cuerpo fresco; el abdomen, al final
    val ordered = picks.sortedWith(compareBy<DraftExercise> { it.isCore }.thenByDescending { it.exercise.compound == true }.thenByDescending { it.exercise.work.muscles.size })
    return CoachPlan(RoutineDraft(if (wish.muscle == null && wish.focus.muscles != null) wish.focus.label else nameOf(ordered), ordered), needs, considered)
}

/** El que da nombre al ejercicio: el primero de los que trabaja a fondo. */
internal val Exercise.mainMuscle: Muscle? get() = work.muscles.entries.firstOrNull { it.value >= 1f }?.key

private val Muscle.isCore: Boolean get() = this == Muscle.ABDOMINALS || this == Muscle.OBLIQUES

private val DraftExercise.isCore: Boolean get() = exercise.work.muscles.filter { it.value >= 1f }.keys.all { it.isCore }

/** El músculo del que habla un motivo, para no decir dos veces lo mismo. */
private val PickReason.about: Muscle?
    get() = when (this) {
        is PickReason.Start -> muscle
        is PickReason.Behind -> muscle
        is PickReason.Room -> muscle
        else -> null
    }

/** Por cuáles se puede cambiar uno, del que mejor encaja al que menos, sin tocar el resto. */
fun alternativesFor(draft: RoutineDraft, index: Int, facts: CoachFacts, wish: CoachWish, given: CoachRules = CoachRules(), count: Int = 6): List<DraftExercise> {
    val rules = given.copy(routine = given.routine.fitting(facts.profile))
    val needs = needsOf(facts, wish, rules.routine)
    val old = draft.exercises.getOrNull(index) ?: return emptyList()
    val left = needs.associate { it.muscle to it.wanted }.toMutableMap()
    draft.exercises.forEachIndexed { at, other -> if (at != index) other.exercise.work.muscles.forEach { (muscle, share) -> left[muscle]?.let { left[muscle] = it - share * other.sets } } }
    // Lo que hacía el que se quita tiene que seguir haciendo falta, aunque la meta ya estuviera cumplida
    old.exercise.work.muscles.forEach { (muscle, share) -> left[muscle] = (left[muscle] ?: 0f).coerceAtLeast(share * old.sets) }
    val past = Past(facts)
    val used = draft.exercises.map { it.exercise.id }.toSet()
    val main = old.exercise.work.muscles.filter { it.value >= 1f }.keys
    return candidates(facts, wish, past, rules.rest).filter { it.id !in used && it.work.muscles.any { (muscle, share) -> share >= 1f && muscle in main } }
        .map { score(it, left, facts, needs.associateBy { need -> need.muscle }, past, rules.routine) }.sortedByDescending { it.points }.take(count)
        // Que el músculo hace falta ya se sabe: aquí importa en qué se diferencian
        .map { it.asked(old.sets, facts, past, rules, main) }
}

/** «Espalda y bíceps»: lo que más se trabaja. */
private fun nameOf(exercises: List<DraftExercise>): String {
    val groups = exercises.flatMap { pick -> pick.exercise.work.muscles.filter { it.value >= 1f }.keys.map { it.group to pick.sets } }.groupBy({ it.first }, { it.second }).mapValues { it.value.sum() }
        .entries.sortedByDescending { it.value }.map { it.key }
    if (groups.size >= 5) return RoutineFocus.Full.label
    val names = groups.take(2).map { it.label }
    return if (names.size < 2) names.firstOrNull() ?: RoutineFocus.Full.label else "${names[0]} ${inLanguage(andBefore(names[1]), "and")} ${names[1].lowercase()}"
}
