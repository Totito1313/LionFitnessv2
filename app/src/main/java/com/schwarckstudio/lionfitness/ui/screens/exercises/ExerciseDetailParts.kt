package com.schwarckstudio.lionfitness.ui.screens.exercises

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.data.model.parts
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.ExerciseDay
import com.schwarckstudio.lionfitness.domain.logic.ExerciseTotals
import com.schwarckstudio.lionfitness.domain.logic.LoadRule
import com.schwarckstudio.lionfitness.domain.logic.RepBest
import com.schwarckstudio.lionfitness.domain.logic.SimilarExercise
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.domain.model.bestFirst
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyMap
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseThumb
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMedal
import com.schwarckstudio.lionfitness.ui.components.exercises.figure
import com.schwarckstudio.lionfitness.ui.components.exercises.marks
import com.schwarckstudio.lionfitness.ui.components.exercises.oneRepMax
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionLineChart
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.PillHeader
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.StatCell
import com.schwarckstudio.lionfitness.ui.components.kit.bleed
import com.schwarckstudio.lionfitness.ui.components.kit.fadingEdges
import com.schwarckstudio.lionfitness.ui.components.kit.figureWithUnit
import com.schwarckstudio.lionfitness.ui.components.kit.glow
import com.schwarckstudio.lionfitness.ui.components.routines.daysAgoText
import com.schwarckstudio.lionfitness.ui.components.routines.planText
import com.schwarckstudio.lionfitness.ui.screens.training.components.ExerciseSession
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.clockText
import com.schwarckstudio.lionfitness.util.dayText
import com.schwarckstudio.lionfitness.util.equipmentLabel
import com.schwarckstudio.lionfitness.util.percent
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.toLocalText
import com.schwarckstudio.lionfitness.util.weightNumber
import java.time.LocalDate
import java.util.Locale
import kotlin.math.abs

/** El día de un ejercicio con lo justo para echar cuentas. */
internal fun ExerciseSession.toDay() = ExerciseDay(date.toLocalDate(), marks, sets.filter { it.type != SetType.WARMUP }.mapNotNull { it.rpe })

/** Cómo fue la última vez, a la vista sin salir de la técnica. */
@Composable
internal fun LastTimeCard(last: ExerciseSession, onClick: () -> Unit) = LionPill(onClick = onClick) {
    val locale = appLocale
    val best = last.marks.minWithOrNull(bestFirst)
    PillHeader(
        stringResource(R.string.exercise_last_time), daysAgoText(last.date.toLocalDate()), best?.text(locale), pluralStringResource(R.plurals.exercise_sets_done, last.marks.size, last.marks.size)
    ) { IconCircle(UiIcons.History, color = LionTheme.colors.InfoText) }
}

/** Dónde se nota: el dibujo y, al lado, lo que suma cada serie a cada músculo y por qué parte. */
@Composable
internal fun MusclesCard(work: BodyWork, title: String = stringResource(R.string.exercise_each_set_adds)) = LionCard(Modifier.fillMaxWidth()) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        BodyMap(work, Modifier.height(BodyHeight).glow(LionTheme.colors.Chart))
        Column(Modifier.weight(1f).padding(start = LionSpace.x16), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            Text(title, color = LionTheme.colors.TextSecondary, style = LionType.secondary)
            work.muscles.entries.sortedByDescending { it.value }.take(MusclesShown).forEach { (muscle, share) -> MuscleShare(muscle, share, work) }
        }
    }
}

private val BodyHeight = 196.dp
private const val MusclesShown = 5

@Composable
private fun MuscleShare(muscle: Muscle, share: Float, work: BodyWork) = Column(Modifier.semantics(mergeDescendants = true) { }, Arrangement.spacedBy(LionSpace.x4)) {
    val isMain = share >= 1f
    Row(verticalAlignment = Alignment.Bottom) {
        Text(muscle.label, Modifier.weight(1f), LionTheme.colors.TextPrimary, style = if (isMain) LionType.title else LionType.body, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(if (isMain) "1" else "½", color = if (isMain) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary, style = LionType.number)
    }
    // Si se sabe por dónde le da, se dice: no es lo mismo el pecho de arriba que el de abajo
    val parts = muscle.parts.filter { (work.parts[it] ?: 0f) >= share && it.label != muscle.label }
    if (parts.isNotEmpty() && parts.size < muscle.parts.size) Text(parts.joinToString(", ") { it.label }, color = LionTheme.colors.TextSecondary, style = LionType.caption, maxLines = 2, overflow = TextOverflow.Ellipsis)
    LionProgressBar(share, color = LionTheme.colors.Chart.copy(alpha = if (isMain) 1f else 0.6f), height = 4.dp)
}

/** En cuáles de sus rutinas está, y con cuánto. */
@Composable
internal fun InRoutines(exerciseId: String, routines: List<RoutineLook>, onOpen: (id: String) -> Unit) = Column(Modifier.padding(top = LionSpace.x6), Arrangement.spacedBy(LionSpace.x10)) {
    SectionTitle(stringResource(R.string.exercise_in_routines))
    routines.forEach { routine ->
        LionPill(onClick = { onOpen(routine.id) }) {
            val line = routine.exercises.firstOrNull { it.exerciseId == exerciseId }
            PillHeader(routine.name, line?.planText(appLocale)?.ifBlank { null }, trailing = { Icon(UiIcons.ChevronRight, null, tint = LionTheme.colors.TextTertiary, modifier = Modifier.size(LionIcon.Medium)) }) { RoutineMedal(routine) }
        }
    }
}

/** Otros para lo mismo, por si está ocupado o se quiere cambiar. */
@Composable
internal fun SimilarOnes(similar: List<SimilarExercise>, onOpen: (id: String) -> Unit) = Column(Modifier.padding(top = LionSpace.x6), Arrangement.spacedBy(LionSpace.x10)) {
    SectionTitle(stringResource(R.string.exercise_similar))
    val list = rememberLazyListState()
    val side = LionTheme.tokens.topBar.side.dp
    LazyRow(Modifier.bleed(side).fadingEdges(list, vertical = false), list, PaddingValues(horizontal = side), horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        items(similar, key = { it.exercise.id }) { (exercise, times) ->
            LionCard(Modifier.width(SimilarWidth).fillParentMaxHeight(), contentPadding = PaddingValues(LionSpace.x10), onClick = { onOpen(exercise.id) }) {
                ExerciseThumb(exercise.gifUrl, exercise.localMediaPath, exercise.target, size = SimilarWidth - LionSpace.x20, work = exercise.work)
                Text(exercise.name.replaceFirstChar { it.uppercase() }, Modifier.padding(top = LionSpace.x10, start = LionSpace.x4), LionTheme.colors.TextPrimary, style = LionType.control.copy(fontWeight = FontWeight.SemiBold), minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    if (times > 0) pluralStringResource(R.plurals.exercise_times_done, times, times) else equipmentLabel(exercise.equipment), Modifier.padding(start = LionSpace.x4, top = LionSpace.x2, bottom = LionSpace.x4),
                    if (times > 0) LionTheme.colors.InfoText else LionTheme.colors.TextSecondary, style = LionType.caption, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private val SimilarWidth = 148.dp

/** Lo que se puede seguir de un ejercicio con peso, cada día que se hizo. */
private enum class LoadFigure(@StringRes val tab: Int, @StringRes val title: Int, val of: (ExerciseSession, LoadRule) -> Double) {
    Max(R.string.exercise_figure_max, R.string.exercise_one_rm_estimate, { day, _ -> day.oneRepMax }),
    Heaviest(R.string.exercise_figure_weight, R.string.exercise_heaviest, { day, _ -> day.marks.maxOfOrNull { it.weight } ?: 0.0 }),
    Volume(R.string.exercise_figure_volume, R.string.exercise_volume, { day, load -> day.marks.sumOf { load.volume(it, null) } })
}

/**
 * Cómo cambia un ejercicio. Con kilos se elige qué mirar: la repetición máxima estimada, que junta peso y repeticiones, lo más pesado o
 * todo lo movido. Sin ellos, las repeticiones, el tiempo o la distancia.
 */
@Composable
internal fun ProgressCard(sessions: List<ExerciseSession>, measure: Measure, load: LoadRule) {
    var figure by rememberSaveable { mutableStateOf(LoadFigure.Max) }
    var selected by remember(sessions) { mutableStateOf<Int?>(null) }
    val locale = appLocale
    val shown = sessions[selected ?: sessions.lastIndex]
    val value = { day: ExerciseSession -> if (measure == Measure.WEIGHT) figure.of(day, load) else day.figure(measure) }
    val title = stringResource(
        when (measure) {
            Measure.WEIGHT -> figure.title
            Measure.BODYWEIGHT -> R.string.exercise_most_reps
            Measure.TIME -> R.string.exercise_longest
            Measure.DISTANCE -> R.string.exercise_day_distance
        }
    )
    val unit = when (measure) { Measure.WEIGHT -> Units.weight; Measure.BODYWEIGHT -> "reps"; Measure.TIME -> ""; Measure.DISTANCE -> "km" }
    val text = { number: Double, decimals: Int -> when (measure) { Measure.TIME -> clockText(number.toLong()); Measure.WEIGHT -> number.weightNumber(locale, decimals, grouping = true); else -> number.toLocalText(locale, decimals, grouping = true) } }
    LionCard(Modifier.fillMaxWidth()) {
        if (measure == Measure.WEIGHT) LionTabs(LoadFigure.entries.map { stringResource(it.tab) }, figure.ordinal, { figure = LoadFigure.entries[it] }, Modifier.padding(bottom = LionSpace.x14))
        Text(if (selected == null) title else dayText(shown.date, locale), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        Row(verticalAlignment = Alignment.Bottom) {
            Text(figureWithUnit(text(value(shown), if (measure == Measure.DISTANCE) 2 else 1), unit), Modifier.weight(1f), style = LionType.headline, color = LionTheme.colors.TextPrimary)
            // Cuánto ha cambiado desde el primer día que se ve
            val first = value(sessions.first())
            val change = if (first > 0) (value(shown) / first - 1) * 100 else 0.0
            if (abs(change) >= 0.5) LionTag(
                "${if (change > 0) "+" else "−"}${abs(change).toLocalText(locale, 0)}".percent(locale), Modifier.padding(bottom = LionSpace.x4), color = if (change > 0) LionTheme.colors.PositiveText else LionTheme.colors.TextSecondary
            )
        }
        Spacer(Modifier.height(LionSpace.x8))
        LionLineChart(
            values = sessions.map(value), days = sessions.map { it.date.toLocalDate().toEpochDay() }, startLabel = dayText(sessions.first().date, locale), endLabel = dayText(sessions.last().date, locale),
            selected = selected, onSelect = { selected = it },
            description = stringResource(R.string.exercise_progress_description, title, text(value(sessions.first()), 1), text(value(sessions.last()), 1), unit),
            format = { text(it, if (measure == Measure.DISTANCE) 1 else 0) }
        )
    }
}

/** Lo más pesado en cada margen de repeticiones: dice dónde se está fuerte y dónde hace tiempo que no se prueba. */
@Composable
internal fun BestByReps(best: List<RepBest>) = LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
    val locale = appLocale
    val top = best.maxOf { it.mark.weight }
    Text(stringResource(R.string.exercise_best_title), Modifier.semantics { heading() }, LionTheme.colors.TextPrimary, style = LionType.title)
    best.forEach { one ->
        val range = if (one.reps.last == Int.MAX_VALUE) stringResource(R.string.exercise_reps_or_more, one.reps.first) else stringResource(R.string.exercise_reps_range, one.reps.first, one.reps.last)
        Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) { }, Arrangement.spacedBy(LionSpace.x10), Alignment.CenterVertically) {
            Text(range, Modifier.width(RangeWidth), LionTheme.colors.TextSecondary, style = LionType.secondary, maxLines = 1)
            Box(Modifier.weight(1f).height(LionSize.Small).clip(LionShapes.Pill).background(LionTheme.colors.Cell), Alignment.CenterStart) {
                Box(Modifier.fillMaxHeight().fillMaxWidth((one.mark.weight / top).toFloat().coerceIn(0.4f, 1f)).clip(LionShapes.Pill).background(LionTheme.colors.Chart))
                Text(one.mark.text(locale), Modifier.padding(horizontal = LionSpace.x12), LionTheme.colors.OnDark, style = LionType.control.copy(fontWeight = FontWeight.Bold), maxLines = 1)
            }
            Text(one.day.shortText(locale), Modifier.width(DayWidth), LionTheme.colors.TextSecondary, style = LionType.caption, textAlign = TextAlign.End, maxLines = 1)
        }
    }
}

private val RangeWidth = 62.dp
private val DayWidth = 54.dp

/** Todo lo hecho, sumado: cuánto, cada cuánto y cuánto costó. */
@Composable
internal fun ExerciseTotalsCard(totals: ExerciseTotals, measure: Measure) = Column(Modifier.padding(top = LionSpace.x6), Arrangement.spacedBy(LionSpace.x10)) {
    val locale = appLocale
    SectionTitle(stringResource(R.string.exercise_totals))
    val figures = listOfNotNull(
        Triple(stringResource(R.string.exercise_total_sets), totals.sets.toDouble().toLocalText(locale, 0, grouping = true), null),
        if (totals.reps > 0) Triple(stringResource(R.string.exercise_total_reps), totals.reps.toDouble().toLocalText(locale, 0, grouping = true), null) else null,
        when {
            measure == Measure.TIME && totals.seconds > 0 -> Triple(stringResource(R.string.exercise_total_time), (totals.seconds / 60.0).toLocalText(locale, 0, grouping = true), "min")
            totals.kilos >= Tonne * 10 && !Units.isImperial -> Triple(stringResource(R.string.exercise_total_kilos), (totals.kilos / Tonne).toLocalText(locale, 1), "t")
            totals.kilos > 0 -> Triple(stringResource(R.string.exercise_total_kilos), totals.kilos.weightNumber(locale, 0, grouping = true), Units.weight)
            else -> null
        },
        totals.everyDays?.let { Triple(stringResource(R.string.exercise_every), it.toString(), pluralStringResource(R.plurals.exercise_every_days, it)) },
        totals.effort?.let { Triple(stringResource(R.string.exercise_effort), it.toLocalText(locale, 1), "RPE") },
        Triple(stringResource(R.string.exercise_since), totals.first.shortText(locale), null)
    )
    figures.chunked(3).forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) { row.forEach { (label, value, unit) -> StatCell(label, value, Modifier.weight(1f), unit, color = LionTheme.colors.CardBackground) } }
    }
}

private const val Tonne = 1000.0

/** «17 dic», y con el año si es de otro. */
private fun LocalDate.shortText(locale: Locale): String = text(if (year == LocalDate.now().year) "dMMM" else "dMMMy", locale)
