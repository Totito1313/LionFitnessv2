package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.model.Gear
import com.schwarckstudio.lionfitness.data.model.MuscleGroup
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.domain.model.WorkoutReport
import com.schwarckstudio.lionfitness.util.inLanguage
import com.schwarckstudio.lionfitness.util.toLocalDate
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Un ejercicio de una prearmada: el del catálogo incluido, cuántas series y cuánto de cada una. */
data class ReadyLine(val exerciseId: String, val sets: Int, val reps: IntRange? = null, val seconds: Int? = null, val rest: Int = DraftExercise.USUAL_REST)

private infix fun String.by(sets: Int) = ReadyLine("lf_$this", sets)
private operator fun ReadyLine.get(reps: IntRange, rest: Int = DraftExercise.USUAL_REST) = copy(reps = reps, rest = rest)
private fun ReadyLine.held(seconds: Int, rest: Int = 45) = copy(seconds = seconds, rest = rest)

/** Rutinas que vienen con la app, para empezar sin armar nada. Son ejercicios de toda la vida, con los que mueven más cosa primero. */
enum class ReadyRoutine(private val es: String, private val en: String, private val noteEs: String, private val noteEn: String, val lines: List<ReadyLine>) {
    FullBody("Cuerpo entero", "Full body", "Todo en un día", "Everything in one day", listOf(
        ("barbell_squat" by 3)[6..8, 120], ("barbell_bench_press_medium_grip" by 3)[6..8, 120], ("bent_over_barbell_row" by 3)[8..10, 90],
        ("standing_military_press" by 3)[8..10], ("lying_leg_curls" by 3)[10..12, 60], ("plank" by 3).held(45)
    )),
    Push("Empuje", "Push", "Pecho, hombros y tríceps", "Chest, shoulders and triceps", listOf(
        ("barbell_bench_press_medium_grip" by 4)[6..8, 120], ("incline_dumbbell_press" by 3)[8..10], ("dumbbell_shoulder_press" by 3)[8..10],
        ("side_lateral_raise" by 3)[12..15, 60], ("triceps_pushdown" by 3)[10..12, 60]
    )),
    Pull("Tirón", "Pull", "Espalda y bíceps", "Back and biceps", listOf(
        ("wide_grip_lat_pulldown" by 4)[8..10], ("bent_over_barbell_row" by 3)[8..10, 120], ("seated_cable_rows" by 3)[10..12], ("face_pull" by 3)[12..15, 60], ("barbell_curl" by 3)[8..12, 60]
    )),
    Legs("Pierna", "Legs", "De glúteo a gemelo", "From glutes to calves", listOf(
        ("barbell_squat" by 4)[6..8, 150], ("romanian_deadlift" by 3)[8..10, 120], ("leg_press" by 3)[10..12], ("lying_leg_curls" by 3)[10..12, 75], ("standing_calf_raises" by 4)[12..15, 60]
    )),
    Core("Abdomen", "Core", "Abdomen y lumbar", "Abs and lower back", listOf(
        ("cable_crunch" by 3)[12..15, 60], ("hanging_leg_raise" by 3)[8..12, 60], ("plank" by 3).held(45), ("hyperextensions_back_extensions" by 3)[12..15, 60]
    )),
    Upper("Torso", "Upper body", "Pecho y espalda a partes iguales", "Chest and back in equal parts", listOf(
        ("barbell_bench_press_medium_grip" by 3)[6..8, 120], ("bent_over_barbell_row" by 3)[6..8, 120], ("dumbbell_shoulder_press" by 3)[8..10], ("wide_grip_lat_pulldown" by 3)[8..10],
        ("triceps_pushdown" by 2)[10..12, 60], ("barbell_curl" by 2)[10..12, 60]
    )),
    ChestTriceps("Pecho y tríceps", "Chest and triceps", "Un día de pecho a fondo", "A full chest day", listOf(
        ("barbell_bench_press_medium_grip" by 4)[6..8, 120], ("incline_dumbbell_press" by 3)[8..10], ("butterfly" by 3)[10..12, 60], ("triceps_pushdown" by 3)[10..12, 60],
        ("cable_rope_overhead_triceps_extension" by 2)[10..12, 60]
    )),
    BackBiceps("Espalda y bíceps", "Back and biceps", "De los dorsales al antebrazo", "From lats to forearms", listOf(
        ("wide_grip_lat_pulldown" by 4)[8..10], ("seated_cable_rows" by 3)[8..10], ("one_arm_dumbbell_row" by 3)[8..10], ("ez_bar_curl" by 3)[8..12, 60], ("hammer_curls" by 2)[10..12, 60]
    )),
    Glutes("Glúteo y femoral", "Glutes and hamstrings", "La parte de atrás de la pierna", "The back of your legs", listOf(
        ("barbell_hip_thrust" by 4)[8..10, 120], ("romanian_deadlift" by 3)[8..10, 120], ("dumbbell_lunges" by 3)[10..12], ("lying_leg_curls" by 3)[10..12, 60], ("thigh_abductor" by 3)[12..15, 60]
    )),
    ShouldersArms("Hombros y brazos", "Shoulders and arms", "Para rematar la semana", "To round off the week", listOf(
        ("dumbbell_shoulder_press" by 4)[8..10], ("side_lateral_raise" by 3)[12..15, 60], ("reverse_flyes" by 3)[12..15, 60], ("dumbbell_bicep_curl" by 3)[10..12, 60], ("triceps_pushdown" by 3)[10..12, 60]
    )),
    HomeDumbbells("En casa con mancuernas", "At home with dumbbells", "Cuerpo entero, sin máquinas", "Full body, no machines", listOf(
        ("dumbbell_squat" by 3)[8..12], ("dumbbell_bench_press" by 3)[8..12], ("one_arm_dumbbell_row" by 3)[8..12], ("stiff_legged_dumbbell_deadlift" by 3)[8..12], ("dumbbell_shoulder_press" by 2)[8..12, 75]
    )),
    NoGear("Sin nada", "No equipment", "Donde estés, con tu peso", "Wherever you are, body weight only", listOf(
        ("bodyweight_squat" by 3)[12..20, 60], ("pushups" by 4)[8..15, 60], ("bodyweight_walking_lunge" by 3)[10..14, 60], ("butt_lift_bridge" by 3)[12..20, 45], ("plank" by 3).held(40, 40)
    )),
    Mobility("Movilidad", "Mobility", "Diez minutos para soltar el cuerpo", "Ten minutes to loosen up", listOf(
        ("cat_cow" by 1)[8..10, 15], ("worlds_greatest_stretch" by 1)[6..8, 15], ("thread_the_needle" by 1)[6..8, 15], ("hip_90_90" by 1)[8..10, 15], ("deep_squat_hold" by 2).held(30, 15),
        ("kneeling_hip_flexor_stretch" by 2).held(30, 10), ("doorway_chest_stretch" by 2).held(30, 10), ("seated_hamstring_stretch" by 2).held(30, 10)
    ));

    val label: String get() = inLanguage(es, en)
    val note: String get() = inLanguage(noteEs, noteEn)
}

/** Con qué se filtran. */
enum class ReadyFilter(private val es: String, private val en: String) {
    All("Todas", "All"), Short("Menos de 45 min", "Under 45 min"), Home("En casa", "At home"), Push("Empuje", "Push"), Pull("Tirón", "Pull"), Legs("Pierna", "Legs");

    val label: String get() = inLanguage(es, en)

    fun accepts(draft: RoutineDraft): Boolean = when (this) {
        All -> true
        Short -> draft.minutes < SHORT
        Home -> draft.exercises.all { Gear.of(it.exercise.equipment) in AtHome }
        Push -> draft.kind == RoutineKind.Push
        Pull -> draft.kind == RoutineKind.Pull
        Legs -> draft.kind == RoutineKind.Legs
    }

    private companion object {
        const val SHORT = 45
        val AtHome = setOf(Gear.Body, Gear.Dumbbell, Gear.Band, Gear.Kettlebell)
    }
}

/** De qué va, y con ello su color. */
val RoutineDraft.kind: RoutineKind get() = kindOf(exercises.map { it.exercise.work to it.sets })

/**
 * Una prearmada como propuesta. Los pesos no se inventan: salen de lo que la persona ya levanta, y si nunca hizo un ejercicio va sin
 * peso. Null si el catálogo aún no ha llegado.
 */
fun ReadyRoutine.draft(facts: CoachFacts, rules: LoadRules = LoadRules()): RoutineDraft? {
    val catalog = facts.exercises.associateBy { it.id }
    val exercises = lines.map { line -> line.draft(catalog[line.exerciseId] ?: return null, facts, rules) }
    return RoutineDraft(label, exercises, note)
}

private fun ReadyLine.draft(exercise: Exercise, facts: CoachFacts, rules: LoadRules): DraftExercise = draftOf(exercise, facts, rules, sets, reps, rest, seconds)

/** Lo que falta de un músculo y una propuesta cubre: cuántas series lleva, en cuántas se queda y a cuántas se quiere llegar. */
data class Gap(val need: MuscleNeed, val after: Float) {
    val reachesGoal: Boolean get() = after >= need.goal.from
}

/** Los músculos que van por debajo de su meta y esta rutina trabaja, del que más le falta al que menos. */
val CoachPlan.gaps: List<Gap>
    get() = needs.filter { it.done < it.goal.from }.map { Gap(it, it.done + added(it.muscle)) }.filter { it.after > it.need.done }.sortedByDescending { it.need.goal.from - it.need.done }

/** Cuántos días hace que no se trabaja a fondo nada de [group]; null si nunca. */
fun idleDays(reports: List<WorkoutReport>, group: MuscleGroup, today: LocalDate): Int? =
    reports.filter { report -> report.exercises.any { one -> one.workingSets.isNotEmpty() && one.work.muscles.any { (muscle, share) -> muscle.group == group && share >= 1f } } }.maxOfOrNull { it.startTime.toLocalDate() }?.let { ChronoUnit.DAYS.between(it, today).toInt() }

/** Lo que más trabaja una rutina, si lleva sin tocarse más que un descanso normal: por eso toca hoy. */
fun restedGroup(draft: RoutineDraft, reports: List<WorkoutReport>, today: LocalDate): Pair<MuscleGroup, Int>? {
    val sets = draft.exercises.flatMap { one -> one.exercise.work.muscles.filterValues { it >= 1f }.keys.map { it.group }.distinct().map { it to one.sets } }.groupBy({ it.first }, { it.second }).mapValues { it.value.sum() }
    val group = sets.maxByOrNull { it.value }?.key ?: return null
    return idleDays(reports, group, today)?.takeIf { it >= LONG_REST }?.let { group to it }
}

private const val LONG_REST = 4
