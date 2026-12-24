package com.schwarckstudio.lionfitness.ui.screens.compare

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.ExerciseNumbers
import com.schwarckstudio.lionfitness.domain.logic.sharedAreas
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyMap
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseThumb
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionEmpty
import com.schwarckstudio.lionfitness.ui.components.kit.LionRadar
import com.schwarckstudio.lionfitness.ui.components.kit.LionRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionSparkline
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.SectionTitle
import com.schwarckstudio.lionfitness.ui.components.kit.fadingEdges
import com.schwarckstudio.lionfitness.ui.components.navigation.BottomBar
import com.schwarckstudio.lionfitness.ui.components.navigation.ConfigureTopBar
import com.schwarckstudio.lionfitness.ui.components.navigation.barsPadding
import com.schwarckstudio.lionfitness.ui.components.workouts.displayName
import com.schwarckstudio.lionfitness.ui.navigation.LocalNavigator
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.text
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.abs

/** Un radar con menos de tres puntas no es una figura. */
private const val LeastAxes = 3

/** Dos ejercicios frente a frente: qué trabaja cada uno, cuánto sube y cómo sienta. */
@Composable
fun CompareScreen(first: String?, second: String?, viewModel: CompareViewModel = hiltViewModel()) {
    LaunchedEffect(first, second) { viewModel.start(first, second) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current
    var changing by rememberSaveable { mutableStateOf<Int?>(null) }
    ConfigureTopBar(stringResource(R.string.compare_title), onBackClick = { navigator.back() })
    if (state.isLoading) return
    val (a, b) = state.first to state.second
    changing?.let { side ->
        PickSheet(state.options, except = if (side == 0) b?.exercise?.exerciseId else a?.exercise?.exerciseId, { changing = null }) { id ->
            changing = null
            if (side == 0) viewModel.choose(id, b?.exercise?.exerciseId) else viewModel.choose(a?.exercise?.exerciseId, id)
        }
    }
    if (state.options.size < 2) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            LionEmpty(UiIcons.Turn, stringResource(R.string.compare_empty_title), stringResource(R.string.compare_empty_message), hero = true, color = LionTheme.colors.RoutinePush)
        }
        return
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(barsPadding(BottomBar.None)), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            Side(a, LionTheme.colors.Chart, Modifier.weight(1f).fillMaxHeight()) { changing = 0 }
            Side(b, LionTheme.colors.ChartSecond, Modifier.weight(1f).fillMaxHeight()) { changing = 1 }
        }
        if (a != null && b != null) {
            Verdict(a, b)
            Muscles(a, b)
            SectionTitle(stringResource(R.string.compare_numbers), Modifier.padding(top = LionSpace.x8))
            Numbers(a, b)
        }
    }
}

@Composable
private fun Side(numbers: ExerciseNumbers?, color: Color, modifier: Modifier, onChange: () -> Unit) {
    LionCard(modifier, verticalArrangement = Arrangement.spacedBy(LionSpace.x10), onClick = onChange) {
        if (numbers != null) {
            BodyMap(numbers.exercise.work, Modifier.height(LionSize.Tile * 2).align(Alignment.CenterHorizontally))
            if (numbers.points.size > 1) LionSparkline(
                numbers.points.map { it.max }, stringResource(R.string.compare_trend, numbers.exercise.displayName()), Modifier.fillMaxWidth().height(LionSize.Large),
                days = numbers.points.map { it.day.toEpochDay() }, color = color
            )
        }
        Text(
            numbers?.exercise?.displayName()?.replaceFirstChar { it.uppercase() } ?: stringResource(R.string.compare_pick), style = LionType.title, color = LionTheme.colors.TextPrimary, maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
        Text(stringResource(R.string.compare_change), style = LionType.caption, color = LionTheme.colors.AccentText)
    }
}

/** La comparación en una frase, solo con lo que dicen los datos. */
@Composable
private fun Verdict(a: ExerciseNumbers, b: ExerciseNumbers) {
    val (fast, slow) = if ((a.monthlyGrowth ?: Double.NEGATIVE_INFINITY) >= (b.monthlyGrowth ?: Double.NEGATIVE_INFINITY)) a to b else b to a
    val quick = fast.monthlyGrowth
    val lines = listOfNotNull(
        if (quick == null || slow.monthlyGrowth == null) stringResource(R.string.compare_no_growth)
        else if (abs(quick - slow.monthlyGrowth!!) < 0.5) stringResource(R.string.compare_same_growth)
        else stringResource(R.string.compare_grows, fast.name(), quick.percent(), slow.monthlyGrowth!!.percent()),
        listOf(a, b).filter { it.hurt > 0 }.takeIf { it.isNotEmpty() }?.let { bad -> stringResource(R.string.compare_hurts, bad.joinToString(stringResource(R.string.compare_and)) { it.exercise.name.orEmpty() }) },
        forgotten(a, b)
    )
    LionCard(Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x12), verticalAlignment = Alignment.CenterVertically) {
            IconCircle(UiIcons.Sparkle, color = LionTheme.colors.AccentText)
            Text(lines.joinToString(" "), Modifier.weight(1f), style = LionType.body, color = LionTheme.colors.TextPrimary)
        }
    }
}

/** El que lleva semanas sin hacerse, si el otro se sigue haciendo. */
@Composable
private fun forgotten(a: ExerciseNumbers, b: ExerciseNumbers): String? {
    val today = LocalDate.now()
    val (old, new) = if (a.last < b.last) a to b else b to a
    val weeks = ChronoUnit.WEEKS.between(old.last, today).toInt()
    return if (weeks < 3 || ChronoUnit.WEEKS.between(new.last, today) >= 3) null else pluralStringResource(R.plurals.compare_forgotten, weeks, weeks, old.name())
}

@Composable
private fun ExerciseNumbers.name(): String = exercise.displayName().replaceFirstChar { it.uppercase() }

@Composable
private fun Double.percent(): String = (if (this > 0) "+" else "") + localText(1) + " %"

@Composable
private fun Muscles(a: ExerciseNumbers, b: ExerciseNumbers) {
    val areas = remember(a, b) { sharedAreas(a.exercise, b.exercise) }
    if (areas.isEmpty()) return
    SectionTitle(stringResource(R.string.compare_muscles), Modifier.padding(top = LionSpace.x8))
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        if (areas.all { it.second == it.third }) {
            Text(stringResource(R.string.compare_alike, areas.joinToString(", ") { it.first.label }), style = LionType.body, color = LionTheme.colors.TextPrimary)
            return@LionCard
        }
        val colors = LionTheme.colors
        if (areas.size >= LeastAxes) {
            LionRadar(
                areas.map { it.first.label }, areas.map { it.second }, stringResource(R.string.compare_radar, a.name(), b.name()), color = colors.Chart, before = areas.map { it.third }, beforeColor = colors.ChartSecond
            )
            Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                Mark(a.name(), colors.Chart)
                Mark(b.name(), colors.ChartSecond)
            }
        }
        areas.forEachIndexed { index, (area, first, second) ->
            if (index > 0) Hairline()
            Versus(area.label, stringResource(shareName(first)), stringResource(shareName(second)), first.compareTo(second), LionType.secondary)
        }
    }
}

/** De quién es cada color. */
@Composable
private fun Mark(name: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        Box(Modifier.size(LionSpace.x8).background(color, CircleShape))
        Text(name, style = LionType.caption, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

private fun shareName(share: Float): Int = if (share >= 1f) R.string.compare_main else if (share > 0f) R.string.compare_helps else R.string.compare_nothing

@Composable
private fun Numbers(a: ExerciseNumbers, b: ExerciseNumbers) {
    LionCard(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        val rows = listOfNotNull(
            if (a.max != null || b.max != null) Line(stringResource(R.string.exercise_one_rm_estimate), a.max?.let { "${it.localText(0)} kg" }, b.max?.let { "${it.localText(0)} kg" }, 0) else null,
            if (a.growth != null || b.growth != null) Line(stringResource(R.string.compare_growth), a.growth?.percent(), b.growth?.percent(), 0) else null,
            if (a.monthlyGrowth != null || b.monthlyGrowth != null) Line(stringResource(R.string.compare_monthly), a.monthlyGrowth?.percent(), b.monthlyGrowth?.percent(), compared(a.monthlyGrowth, b.monthlyGrowth)) else null,
            Line(stringResource(R.string.compare_times), a.times.toString(), b.times.toString(), a.times.compareTo(b.times)),
            Line(stringResource(R.string.report_sets), a.sets.toString(), b.sets.toString(), a.sets.compareTo(b.sets)),
            if (a.kilos + b.kilos > 0) Line(stringResource(R.string.compare_kilos), "${a.kilos.localText(0)} kg", "${b.kilos.localText(0)} kg", a.kilos.compareTo(b.kilos)) else null,
            if (a.effort != null || b.effort != null) Line(stringResource(R.string.compare_effort), a.effort?.localText(1), b.effort?.localText(1), 0) else null,
            if (a.told + b.told > 0) Line(
                stringResource(R.string.compare_pain), if (a.told > 0) stringResource(R.string.challenges_of, a.hurt, a.told) else null, if (b.told > 0) stringResource(R.string.challenges_of, b.hurt, b.told) else null, b.hurt.compareTo(a.hurt)
            ) else null,
            Line(stringResource(R.string.compare_last), a.last.text("dMMM", appLocale), b.last.text("dMMM", appLocale), 0)
        )
        rows.forEachIndexed { index, line ->
            if (index > 0) Hairline()
            Versus(line.label, line.first ?: "—", line.second ?: "—", line.better)
        }
    }
}

private fun compared(a: Double?, b: Double?): Int = if (a == null || b == null) 0 else a.compareTo(b)

/** [better]: positivo si gana el primero, negativo si el segundo; 0 si no hay uno mejor. */
private class Line(val label: String, val first: String?, val second: String?, val better: Int)

@Composable
private fun Versus(label: String, first: String, second: String, better: Int, style: TextStyle = LionType.number) {
    val colors = LionTheme.colors
    Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) { }, verticalAlignment = Alignment.CenterVertically) {
        Text(first, Modifier.weight(1f), style = style, color = if (better > 0) colors.PositiveText else colors.TextPrimary)
        Text(label, Modifier.weight(1.4f), style = LionType.secondary, color = colors.TextSecondary, textAlign = TextAlign.Center)
        Text(second, Modifier.weight(1f), style = style, color = if (better < 0) colors.PositiveText else colors.TextPrimary, textAlign = TextAlign.End)
    }
}

@Composable
private fun PickSheet(options: List<Pair<ExerciseReport, Int>>, except: String?, onDismiss: () -> Unit, onPick: (String) -> Unit) {
    var search by remember { mutableStateOf("") }
    val shown = options.filter { it.first.exerciseId != except && it.first.name.orEmpty().contains(search.trim(), ignoreCase = true) }
    LionSheet(onDismiss, title = stringResource(R.string.compare_pick), subtitle = stringResource(R.string.compare_pick_note), scrolls = false) {
        LionTextField(search, { search = it }, Modifier.fillMaxWidth(), placeholder = stringResource(R.string.compare_search), icon = UiIcons.Search)
        val list = rememberLazyListState()
        LazyColumn(Modifier.weight(1f, fill = false).padding(top = LionSpace.x8).fadingEdges(list), list) {
            items(shown, key = { it.first.exerciseId }) { (exercise, times) ->
                LionRow(
                    exercise.displayName().replaceFirstChar { it.uppercase() }, subtitle = pluralStringResource(R.plurals.compare_done, times, times), onClick = { onPick(exercise.exerciseId) },
                    leading = { ExerciseThumb(exercise.gifUrl, exercise.localMediaPath, exercise.target, size = LionSize.Large, work = exercise.work) }
                )
            }
        }
    }
}
