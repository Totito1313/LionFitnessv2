package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Gear
import com.schwarckstudio.lionfitness.data.model.Goal
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.util.inLanguage
import kotlin.math.roundToInt

// De unas preguntas a una semana hecha: cuántos días, qué toca en cada uno, cuántas series y cuántas repeticiones.

/** Cuánto lleva entrenando. [bigSets]: de cuántas series por semana se parte en un músculo grande. El nombre se guarda: no se cambia. */
enum class Experience(private val es: String, private val en: String, val bigSets: Int, val rpe: Float) {
    New("Empiezo ahora", "Just starting", 8, 7f),
    UnderAYear("Menos de un año", "Under a year", 10, 8f),
    UpToThree("De uno a tres años", "One to three years", 12, 8.5f),
    Longer("Más de tres", "Over three", 14, 9f);

    val label: String get() = inLanguage(es, en)

    companion object {
        fun from(saved: String?): Experience? = entries.find { it.name == saved }
    }
}

/** Lo que se sabe de la persona sin mirar sus entrenos. */
data class TrainingProfile(val goal: Goal? = null, val experience: Experience? = null, val care: List<Care> = emptyList())

data class StartAnswers(
    val goal: Goal? = null, val experience: Experience? = null, val gear: Set<Gear> = GymGear,
    /** De 0, lunes, a 6, domingo. */
    val days: Set<Int> = setOf(0, 2, 4), val minutes: Int = 60, val care: List<Care> = emptyList()
) {
    val profile: TrainingProfile get() = TrainingProfile(goal, experience, care)
}

/** Lo que se da por hecho en cada sitio; luego se quita o se pone. */
val GymGear: Set<Gear> = setOf(Gear.Barbell, Gear.Dumbbell, Gear.Machine, Gear.Cable, Gear.Body)
val HomeGear: Set<Gear> = setOf(Gear.Dumbbell, Gear.Body, Gear.Band)
val NoGear: Set<Gear> = setOf(Gear.Body)

/** Cuántos de los incluidos se pueden hacer con eso. */
fun possibleWith(gear: Set<Gear>, exercises: List<Exercise>): Pair<Int, Int> {
    val included = exercises.filter { it.id.startsWith("lf_") && !it.isStretch }
    return included.count { it.fits(gear) } to included.size
}

/** Lo que no necesita nada especial, como correr, vale siempre. */
fun Exercise.fits(gear: Set<Gear>): Boolean = Gear.of(equipment).let { it in gear || it == Gear.Other } && ((gear - Gear.Other) != NoGear || needsNothing)

private val Push = setOf(Muscle.CHEST, Muscle.DELTS, Muscle.TRICEPS)
private val Pull = setOf(Muscle.LATS, Muscle.UPPER_BACK, Muscle.TRAPS, Muscle.BICEPS, Muscle.FOREARMS)
private val Legs = setOf(Muscle.QUADS, Muscle.HAMSTRINGS, Muscle.GLUTES, Muscle.CALVES, Muscle.ADDUCTORS, Muscle.ABDUCTORS, Muscle.LOWER_BACK)
private val Core = setOf(Muscle.ABDOMINALS, Muscle.OBLIQUES)

/** Un día de entreno: qué trabaja, con qué empieza y de qué color es. */
enum class SessionKind(private val es: String, private val en: String, val muscles: Set<Muscle>, val lead: Set<Muscle>, private val leadEs: String, private val leadEn: String, val tone: RoutineKind) {
    FullA("Cuerpo entero", "Full body", Push + Pull + Legs + Core, setOf(Muscle.QUADS, Muscle.CHEST), "sentadilla y pecho primero", "squat and chest first", RoutineKind.Push),
    FullB("Cuerpo entero", "Full body", Push + Pull + Legs + Core, setOf(Muscle.LATS, Muscle.HAMSTRINGS), "espalda y femoral primero", "back and hamstrings first", RoutineKind.Core),
    FullC("Cuerpo entero", "Full body", Push + Pull + Legs + Core, setOf(Muscle.GLUTES, Muscle.DELTS), "glúteo y hombro primero", "glutes and shoulders first", RoutineKind.Pull),
    UpperA("Torso", "Upper body", Push + Pull, setOf(Muscle.CHEST, Muscle.DELTS), "pecho y hombros primero", "chest and shoulders first", RoutineKind.Push),
    LowerA("Pierna", "Legs", Legs + Core, setOf(Muscle.QUADS), "cuádriceps primero", "quads first", RoutineKind.Legs),
    UpperB("Torso", "Upper body", Push + Pull, setOf(Muscle.LATS, Muscle.UPPER_BACK), "espalda primero", "back first", RoutineKind.Pull),
    LowerB("Pierna", "Legs", Legs + Core, setOf(Muscle.GLUTES, Muscle.HAMSTRINGS), "glúteo y femoral primero", "glutes and hamstrings first", RoutineKind.Core),
    PushA("Empuje", "Push", Push, setOf(Muscle.CHEST), "pecho primero", "chest first", RoutineKind.Push),
    PullA("Tirón", "Pull", Pull, setOf(Muscle.LATS), "dorsales primero", "lats first", RoutineKind.Pull),
    LegsA("Pierna", "Legs", Legs + Core, setOf(Muscle.QUADS), "cuádriceps primero", "quads first", RoutineKind.Legs),
    PushB("Empuje", "Push", Push, setOf(Muscle.DELTS), "hombros primero", "shoulders first", RoutineKind.Push),
    PullB("Tirón", "Pull", Pull, setOf(Muscle.UPPER_BACK), "espalda alta primero", "upper back first", RoutineKind.Pull),
    LegsB("Pierna", "Legs", Legs + Core, setOf(Muscle.GLUTES, Muscle.HAMSTRINGS), "glúteo y femoral primero", "glutes and hamstrings first", RoutineKind.Core);

    val label: String get() = inLanguage(es, en)
    val begins: String get() = inLanguage(leadEs, leadEn)
}

/** Más de esto no deja recuperarse: si se marcan los siete, el último se descansa. */
const val MOST_TRAINING_DAYS = 6

/** Cómo se reparten los días para que cada músculo se trabaje dos o tres veces por semana, si dan para ello. */
fun splitFor(days: Int, experience: Experience?, gear: Set<Gear> = GymGear): List<SessionKind> = if (gear - Gear.Other == NoGear) {
    // Sin nada no hay con qué hacer un día de tirón: siempre el cuerpo entero, por turnos
    List(days.coerceAtMost(MOST_TRAINING_DAYS)) { listOf(SessionKind.FullA, SessionKind.FullB, SessionKind.FullC)[it % 3] }
} else when (days.coerceAtMost(MOST_TRAINING_DAYS)) {
    0 -> emptyList()
    1 -> listOf(SessionKind.FullA)
    2 -> listOf(SessionKind.FullA, SessionKind.FullB)
    // Al empezar se aprende repitiendo: lo mismo tres veces
    3 -> if (experience == null || experience <= Experience.UnderAYear) listOf(SessionKind.FullA, SessionKind.FullB, SessionKind.FullC) else listOf(SessionKind.UpperA, SessionKind.LowerA, SessionKind.FullB)
    4 -> listOf(SessionKind.UpperA, SessionKind.LowerA, SessionKind.UpperB, SessionKind.LowerB)
    5 -> listOf(SessionKind.UpperA, SessionKind.LowerA, SessionKind.PushB, SessionKind.PullB, SessionKind.LegsB)
    else -> listOf(SessionKind.PushA, SessionKind.PullA, SessionKind.LegsA, SessionKind.PushB, SessionKind.PullB, SessionKind.LegsB)
}

/** Qué toca cada día elegido, en orden. */
fun weekOf(days: Set<Int>, experience: Experience?, gear: Set<Gear> = GymGear): Map<Int, SessionKind> =
    days.sorted().take(MOST_TRAINING_DAYS).let { chosen -> chosen.zip(splitFor(chosen.size, experience, gear)).toMap() }

/** De cuántas series por semana se parte en cada músculo. Los pequeños, en la proporción de siempre. */
fun startGoals(experience: Experience?): Map<Muscle, SetGoal> = Muscle.entries.associateWith { muscle ->
    val usual = SetGoals.suggested(muscle)
    if (experience == null) return@associateWith usual
    val times = experience.bigSets / 10f
    SetGoal((usual.from * times).roundToInt().coerceAtLeast(1), (usual.to * times).roundToInt().coerceIn(2, SetGoals.MOST))
}

/** Repeticiones, descansos y esfuerzo según lo que se busca y lo que se lleva. Lo que se haya tocado en Administración se respeta. */
fun RoutineRules.fitting(profile: TrainingProfile): RoutineRules {
    if (this != RoutineRules()) return this
    val effort = profile.experience?.rpe ?: targetRpe
    return when (profile.goal) {
        // Pocas repeticiones y descanso largo en los grandes; el resto acompaña
        Goal.GET_STRONGER -> copy(compoundFrom = 3, compoundTo = 6, isolationFrom = 8, isolationTo = 12, compoundRest = 180, isolationRest = 90, targetRpe = effort)
        Goal.GAIN_MUSCLE -> copy(compoundFrom = 8, compoundTo = 12, isolationFrom = 10, isolationTo = 15, compoundRest = 120, isolationRest = 75, targetRpe = effort)
        // Comiendo menos, lo que conserva el músculo es seguir moviendo peso: ni más series ni más repeticiones
        Goal.LOSE_WEIGHT -> copy(compoundFrom = 6, compoundTo = 10, isolationFrom = 10, isolationTo = 15, compoundRest = 105, isolationRest = 60, targetRpe = effort)
        Goal.KEEP_FIT -> copy(compoundFrom = 8, compoundTo = 15, isolationFrom = 12, isolationTo = 15, compoundRest = 90, isolationRest = 60, targetRpe = effort)
        null -> copy(targetRpe = effort)
    }
}

/** Un día del plan. [name] lleva letra si hay otro igual. */
data class PlannedSession(val day: Int, val kind: SessionKind, val name: String, val draft: RoutineDraft)

data class FirstPlan(val sessions: List<PlannedSession>, val answers: StartAnswers, val goals: Map<Muscle, SetGoal>) {
    val minutes: Int get() = sessions.sumOf { it.draft.minutes }

    /** «Torso y pierna, dos veces». */
    val title: String
        get() = when (sessions.size) {
            0 -> ""
            1 -> inLanguage("Cuerpo entero, un día", "Full body, one day")
            2 -> inLanguage("Cuerpo entero, dos veces", "Full body, twice")
            3 -> if (isFull) inLanguage("Cuerpo entero, tres veces", "Full body, three times") else inLanguage("Torso, pierna y un día de todo", "Upper, lower and a full day")
            in 4..MOST_TRAINING_DAYS if isFull -> inLanguage("Cuerpo entero, ${sessions.size} días", "Full body, ${sessions.size} days")
            4 -> inLanguage("Torso y pierna, dos veces", "Upper and lower, twice")
            5 -> inLanguage("Cinco días, cada uno distinto", "Five days, each one different")
            else -> inLanguage("Empuje, tirón y pierna, dos veces", "Push, pull and legs, twice")
        }

    private val isFull: Boolean get() = sessions.all { it.kind.label == SessionKind.FullA.label }

    /** Los grandes que se quedan sin trabajar por no tener con qué: con el suelo y poco más no se puede tirar de nada. */
    val missing: List<Muscle> get() = Big.filter { muscle -> sessions.none { session -> session.draft.exercises.any { (it.exercise.work.muscles[muscle] ?: 0f) >= 1f } } }

    /** Cuántos días se trabaja lo que menos: de los músculos grandes. */
    val timesEach: Int get() = (Big - missing.toSet()).ifEmpty { Big }.minOf { muscle -> sessions.count { session -> session.draft.exercises.any { (it.exercise.work.muscles[muscle] ?: 0f) >= 1f } } }

    /** Las series que de verdad lleva un músculo grande a la semana, de media. */
    val setsEach: Int get() = (Big - missing.toSet()).ifEmpty { Big }.map { muscle -> sessions.sumOf { session -> session.draft.exercises.sumOf { ((it.exercise.work.muscles[muscle] ?: 0f) * it.sets).toDouble() } } }.average().roundToInt()

    /** A cuántas se apuntaba, si con esos días y ese rato se queda bastante corto; null si llega. */
    val short: Int? get() = answers.experience?.bigSets?.takeIf { setsEach < it * 0.75f }

    private companion object {
        val Big = listOf(Muscle.CHEST, Muscle.LATS, Muscle.QUADS)
    }
}

/** Lo que se tarda en llegar a la primera serie de verdad, y lo que dura una. */
private const val WARM_UP = 300
private const val WORK = 45
private const val HOLD = 30
private const val LEAST_EXERCISES = 3

/** Cuántos parecidos se prueban antes de dejar un movimiento sin hacer. */
private const val LongestDetour = 3

/** Si hay menos, se busca con qué completar el día. */
private const val ENOUGH = 5
private const val LEAST_SETS = 2
private const val MOST_SETS_EACH = 5

/** Cuántas series de cada ejercicio, según lo que se lleva: con ellas salen las de [Experience.bigSets]. */
private fun setsOf(experience: Experience?, isBig: Boolean): Int = when (experience) {
    Experience.New -> if (isBig) 3 else 2
    Experience.UnderAYear, null -> 3
    Experience.UpToThree -> if (isBig) 4 else 3
    Experience.Longer -> 4
}

/**
 * La semana que sale de [answers]. Cada día tiene sus movimientos, por orden de importancia, y para cada uno se busca el mejor ejercicio que se pueda hacer. Con poco
 * tiempo se queda lo primero; con mucho, los grandes llevan una serie más. El peso no se pone: aún no se sabe. Sin días, sale vacía.
 */
fun firstPlan(answers: StartAnswers, facts: CoachFacts, rules: CoachRules = CoachRules()): FirstPlan {
    val all = facts.exercises.associateBy { it.id }
    val routine = rules.routine.fitting(answers.profile)
    val isNew = answers.experience == Experience.New
    val week = weekOf(answers.days, answers.experience, answers.gear)
    val used = mutableSetOf<String>()
    val fits = { exercise: Exercise -> exercise.fits(answers.gear) && !exercise.strains(answers.care) && exercise.difficulty.lowercase().let { it !in HARD } }
    val sessions = week.map { (day, kind) ->
        val today = mutableListOf<Pair<Move, Exercise>>()
        fun add(move: Move) {
            val there = today.map { it.second.id }.toSet()
            // Si de eso no se puede hacer nada, lo más parecido: cuidar la rodilla no deja el día sin pierna
            generateSequence(move) { it.instead }.take(LongestDetour).firstNotNullOfOrNull { one -> one.pick(all, isNew, used, there, fits)?.let { one to it } }?.let(today::add)
        }
        kind.moves.forEach(::add)
        for (move in kind.spare) if (today.size < ENOUGH) add(move)
        val lines = fill(today.map { (move, exercise) -> exercise.asked(move.isBig && exercise.compound != false, answers.experience, routine) }, answers.minutes, if (isNew) emptySet() else kind.lead)
        used += lines.map { it.exercise.id }
        Triple(day, kind, RoutineDraft(kind.label, lines))
    }.filter { it.third.exercises.isNotEmpty() }
    val letters = mutableMapOf<String, Int>()
    return FirstPlan(
        sessions.map { (day, kind, draft) ->
            val same = sessions.count { it.second.label == kind.label }
            val at = letters.merge(kind.label, 1, Int::plus)!!
            val name = if (same > 1) "${kind.label} ${'A' + at - 1}" else kind.label
            PlannedSession(day, kind, name, draft.copy(name = name))
        }, answers, startGoals(answers.experience)
    )
}

private fun Exercise.asked(isBig: Boolean, experience: Experience?, rules: RoutineRules): DraftExercise {
    val sets = setsOf(experience, isBig)
    val reps = when {
        !measure.hasReps -> null
        // Sin peso que ajustar no se puede pedir tan poco ni tan justo
        measure == Measure.BODYWEIGHT -> maxOf(rules.compoundFrom, 6)..rules.isolationTo
        isBig -> rules.compoundFrom..rules.compoundTo
        else -> rules.isolationFrom..rules.isolationTo
    }
    return DraftExercise(this, sets, reps, rpe = rules.targetRpe.takeIf { reps != null }, restSeconds = if (isBig) rules.compoundRest else rules.isolationRest, seconds = if (measure == Measure.TIME) HOLD else null)
}

private val DraftExercise.time: Int get() = sets * (restSeconds + (seconds ?: WORK))

/** Lo que cabe en [minutes]: primero lo importante. Si no llega ni para tres, menos series de cada uno; si sobra, una más en lo de [lead]. */
private fun fill(lines: List<DraftExercise>, minutes: Int, lead: Set<Muscle>): List<DraftExercise> {
    var left = minutes * 60 - WARM_UP
    val taken = mutableListOf<DraftExercise>()
    val enough = lines.take(LEAST_EXERCISES)
    if (enough.sumOf { it.time } > left) return enough.map { it.copy(sets = LEAST_SETS) }
    for (line in lines) {
        val sets = minOf(line.sets, left / (line.time / line.sets))
        if (sets < LEAST_SETS) break
        taken += line.copy(sets = sets).also { left -= it.time }
    }
    if (taken.size == lines.size) taken.indices.forEach { at ->
        val line = taken[at]
        val more = line.copy(sets = line.sets + 1)
        if (line.exercise.mainMuscle in lead && more.sets <= MOST_SETS_EACH && more.time - line.time <= left) {
            left -= more.time - line.time
            taken[at] = more
        }
    }
    return taken
}

/** Lo que cambia en la app con cada meta, dicho en una frase. */
fun Goal.promise(): String = when (this) {
    Goal.GAIN_MUSCLE -> inLanguage("Te propondrá de 8 a 12 repeticiones y te avisará cuando a un músculo le falten series.", "It will suggest 8 to 12 reps and tell you when a muscle is short on sets.")
    Goal.GET_STRONGER -> inLanguage("En los ejercicios grandes, de 3 a 6 repeticiones y tres minutos de descanso.", "On the big lifts, 3 to 6 reps and three minutes of rest.")
    Goal.LOSE_WEIGHT -> inLanguage("De 6 a 10 repeticiones con peso: es lo que conserva el músculo mientras bajas.", "6 to 10 heavy reps: that’s what keeps your muscle while you lose fat.")
    Goal.KEEP_FIT -> inLanguage("De 8 a 15 repeticiones y descansos cortos, con un poco de todo.", "8 to 15 reps and short rests, with a bit of everything.")
}

/** Con cuánto se empieza. */
fun Experience.promise(): String = when (this) {
    Experience.New -> inLanguage("Apuntamos a 8 series por músculo a la semana, dejando tres repeticiones sin hacer. Los ejercicios, de los fáciles de aprender.", "We aim for 8 sets per muscle a week, leaving three reps in the tank, with exercises that are easy to learn.")
    Experience.UnderAYear -> inLanguage("Apuntamos a 10 series por músculo a la semana, dejando dos repeticiones sin hacer.", "We aim for 10 sets per muscle a week, leaving two reps in the tank.")
    Experience.UpToThree -> inLanguage("Apuntamos a 12 series por músculo a la semana, dejando una o dos repeticiones sin hacer.", "We aim for 12 sets per muscle a week, leaving one or two reps in the tank.")
    Experience.Longer -> inLanguage("Apuntamos a 14 series por músculo a la semana, dejando una repetición sin hacer.", "We aim for 14 sets per muscle a week, leaving one rep in the tank.")
}

/** Para qué dan esos días. */
fun daysPromise(days: Int): String = when (days) {
    0 -> inLanguage("Elige al menos uno. Dos ya se notan.", "Pick at least one. Two already make a difference.")
    1 -> inLanguage("Un día da para trabajar todo el cuerpo una vez. Con dos, el doble.", "One day covers your whole body once. Two will do double.")
    2 -> inLanguage("Dos días dan para trabajar todo el cuerpo dos veces.", "Two days cover your whole body twice.")
    3 -> inLanguage("Tres días dan para trabajar cada músculo dos o tres veces por semana.", "Three days work every muscle two or three times a week.")
    4 -> inLanguage("Cuatro días dan para trabajar cada músculo dos veces por semana.", "Four days work every muscle twice a week.")
    5 -> inLanguage("Cinco días dan para trabajar cada músculo dos veces, con más rato para cada uno.", "Five days work every muscle twice, with more time for each.")
    6 -> inLanguage("Seis días dan para trabajar cada músculo dos veces. Duerme bien.", "Six days work every muscle twice. Sleep well.")
    else -> inLanguage("Siete son demasiados: el domingo lo dejamos para descansar.", "Seven is too many: we’ll leave Sunday to rest.")
}
