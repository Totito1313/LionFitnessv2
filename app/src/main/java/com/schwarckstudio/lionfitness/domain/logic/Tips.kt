package com.schwarckstudio.lionfitness.domain.logic

import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.util.toLocalDate
import kotlinx.serialization.Serializable

enum class TipPeriod { Week, Month }

/** Los consejos que la app sabe dar, del que más urge al que menos. El nombre se guarda al apagarlo: no se cambia. */
enum class TipKind(val period: TipPeriod, val study: Study?, vararg val pages: BlockPage) {
    /** Un músculo que semana tras semana se queda lejos de su meta. */
    Behind(TipPeriod.Week, Study.Volume, BlockPage.Home, BlockPage.Muscles),
    /** Todo va al límite. */
    TooHard(TipPeriod.Week, Study.Failure, BlockPage.Home, BlockPage.Progress),
    /** Se baja de peso demasiado deprisa. */
    FastLoss(TipPeriod.Week, Study.SlowLoss, BlockPage.Home, BlockPage.Body),
    /** Tantas series que las últimas ya casi no suman. */
    Over(TipPeriod.Week, Study.Diminishing, BlockPage.Muscles),
    /** Un ejercicio que lleva semanas sin subir. */
    Stalled(TipPeriod.Month, Study.Variation, BlockPage.Home, BlockPage.Progress),
    /** Músculos sin una sola serie en cuatro semanas. */
    Untouched(TipPeriod.Month, Study.Volume, BlockPage.Muscles, BlockPage.Progress),
    /** Se empuja mucho más de lo que se tira, o al revés. */
    Unbalanced(TipPeriod.Month, null, BlockPage.Muscles, BlockPage.Progress),
    /** Un lado mide bastante más que el otro. */
    SideGap(TipPeriod.Month, null, BlockPage.Body),
    /** Cuánta proteína aprovecha un cuerpo de ese peso. */
    Protein(TipPeriod.Month, Study.Protein, BlockPage.Body)
}

/** Un consejo con sus datos. Qué es [value] y qué es [other] depende de cuál sea. */
data class Tip(
    val kind: TipKind, val value: Double = 0.0, val other: Double = 0.0, val muscles: List<Muscle> = emptyList(), val exercise: ExerciseReport? = null, val balance: Balance? = null, val sides: Sides? = null
)

/** Cuándo salta cada consejo. Se cambia en Administración. */
@Serializable
data class TipRules(
    /** Qué parte de la meta, en tanto por ciento, hay que no alcanzar para que se diga. */
    val behindPercent: Int = 70,
    /** Series por semana desde las que cada una suma poco. */
    val mostSets: Int = 25,
    /** RPE medio de dos semanas desde el que todo va al límite. */
    val hardRpe: Float = 9.3f,
    /** Lo que se puede bajar por semana, en tanto por ciento del peso. */
    val lossPercent: Float = 1f,
    /** Gramos de proteína por kilo y día. */
    val protein: Float = 1.6f,
    /** Diferencia entre lados, en tanto por ciento, desde la que se comenta. */
    val sidePercent: Float = 4f,
    val off: Set<TipKind> = emptySet()
)

private const val WEEKS = 4
/** Con menos entrenos que estos en cuatro semanas no se conoce a la persona. */
private const val KNOWN_WORKOUTS = 5
private const val RATED_SETS = 20
private const val LOSS_DAYS = 14
private const val NOTICED = 0.1

/** Los consejos que tocan ahora, uno de cada clase como mucho. */
fun tipsOf(facts: CoachFacts, series: Map<BodyMetric, List<BodyMeasurementEntity>>, rules: TipRules = TipRules()): List<Tip> {
    val today = facts.today
    val recent = facts.reports.filter { it.startTime.toLocalDate() > today.minusWeeks(WEEKS.toLong()) }
    val isKnown = recent.size >= KNOWN_WORKOUTS && facts.reports.any { it.startTime.toLocalDate() <= today.minusWeeks(WEEKS - 1L) }
    val weekly = recent.map { it.muscleWork to 1 }.totalWork().muscles.mapValues { it.value / WEEKS }
    val followed = facts.goals.filterValues { it.isFollowed }
    fun tip(kind: TipKind): Tip? = when (kind) {
        TipKind.Behind -> followed.filter { (muscle, goal) -> weekly[muscle].let { it != null && it > 0f && it < goal.from * rules.behindPercent / 100f } }
            .minByOrNull { (muscle, goal) -> weekly.getValue(muscle) / goal.from }?.takeIf { isKnown }?.let { (muscle, goal) -> Tip(kind, weekly.getValue(muscle).toDouble(), goal.from.toDouble(), listOf(muscle)) }
        TipKind.Over -> weekly.maxByOrNull { it.value }?.takeIf { isKnown && it.value > rules.mostSets }?.let { Tip(kind, it.value.toDouble(), rules.mostSets.toDouble(), listOf(it.key)) }
        TipKind.TooHard -> facts.reports.filter { it.startTime.toLocalDate() > today.minusWeeks(2) }.flatMap { it.exercises }.flatMap { it.workingSets }.mapNotNull { it.rpe }
            .takeIf { it.size >= RATED_SETS && it.average() >= rules.hardRpe }?.let { Tip(kind, it.average()) }
        TipKind.FastLoss -> series[BodyMetric.WEIGHT].orEmpty().filter { it.day > today.toEpochDay() - WEEKS * 7 }.takeIf { it.size >= 2 && it.last().day - it.first().day >= LOSS_DAYS }?.let { all ->
            val weeks = (all.last().day - all.first().day) / 7.0
            val percent = (1 - all.last().value / all.first().value) * 100 / weeks
            // Una décima por encima no se distingue de haberse pesado tras cenar
            if (percent >= rules.lossPercent + NOTICED) Tip(kind, percent, all.last().value * rules.lossPercent / 100) else null
        }
        TipKind.Stalled -> liftsOf(facts.reports, today.minusWeeks(8), today).filter { it.state == LiftState.Stalled && it.exercise.name != null }.maxByOrNull { it.points.size }
            ?.let { Tip(kind, it.weeksSinceBest.toDouble(), exercise = it.exercise) }
        TipKind.Untouched -> followed.keys.filter { (weekly[it] ?: 0f) == 0f }.takeIf { isKnown && it.isNotEmpty() }?.let { Tip(kind, muscles = it) }
        TipKind.Unbalanced -> balancesOf(facts.reports, today).firstOrNull { it.isKnown && !it.isEven }?.let { Tip(kind, it.missing.toDouble(), balance = it) }
        TipKind.SideGap -> BodyMetric.PERIMETERS.mapNotNull { series.sidesOf(it) }.filter { it.percent >= rules.sidePercent }.maxByOrNull { it.percent }?.let { Tip(kind, it.percent, sides = it) }
        TipKind.Protein -> series[BodyMetric.WEIGHT]?.lastOrNull()?.let { Tip(kind, Math.round(it.value * rules.protein / 5) * 5.0, rules.protein.toDouble()) }
    }
    return (TipKind.entries - rules.off).mapNotNull(::tip)
}
