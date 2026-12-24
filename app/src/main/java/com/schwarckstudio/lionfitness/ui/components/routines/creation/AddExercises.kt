package com.schwarckstudio.lionfitness.ui.components.routines.creation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.CoachFacts
import com.schwarckstudio.lionfitness.domain.logic.CoachPlan
import com.schwarckstudio.lionfitness.domain.logic.CoachWish
import com.schwarckstudio.lionfitness.domain.logic.ExerciseChoice
import com.schwarckstudio.lionfitness.domain.logic.ExerciseSource
import com.schwarckstudio.lionfitness.domain.logic.RoutineFocus
import com.schwarckstudio.lionfitness.domain.logic.choicesFor
import com.schwarckstudio.lionfitness.domain.logic.kind
import com.schwarckstudio.lionfitness.domain.logic.kindOf
import com.schwarckstudio.lionfitness.domain.logic.searchChoices
import com.schwarckstudio.lionfitness.domain.model.Exercise
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.exercises.MusclePicker
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonSize
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionCheckbox
import com.schwarckstudio.lionfitness.ui.components.kit.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionPhrase
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionSplitButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionTextField
import com.schwarckstudio.lionfitness.ui.components.kit.PhrasePart
import com.schwarckstudio.lionfitness.ui.components.kit.fadingEdges
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.screens.body.parse
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.equipmentLabel
import com.schwarckstudio.lionfitness.util.forSearch
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.setText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Cómo se buscan ejercicios para una rutina. */
enum class AddWay(val title: Int) { Muscle(R.string.create_by_muscle), Search(R.string.create_search), Made(R.string.create_made) }

/** Lo que hace la app con lo que se le pide, y cómo pedírselo de otra manera. */
class MadeForYou(val wish: CoachWish, val plan: CoachPlan?, val onAsk: (CoachWish) -> Unit, val onAnother: () -> Unit)

/** El músculo principal de cada ejercicio que ya está y cuántos lleva cada uno. */
fun RoutineLook.countByMuscle(): Map<Muscle, Int> = exercises.mapNotNull { line -> line.work.muscles.entries.filter { it.value >= 1f }.maxByOrNull { it.value }?.key }.groupingBy { it }.eachCount()

/**
 * Poner ejercicios: tocando el cuerpo, buscándolos o dejando que los elija la app. Las tres caras miden lo mismo, así al pasar de una a
 * otra no se mueve nada. [made] es null si la app no hace rutinas.
 */
@Composable
fun AddExercises(
    look: RoutineLook, facts: CoachFacts?, way: AddWay, onWay: (AddWay) -> Unit, made: MadeForYou?, onMuscle: (Muscle) -> Unit, onAdd: (List<Exercise>) -> Unit, onUse: (CoachPlan) -> Unit, onSeeAll: () -> Unit,
    modifier: Modifier = Modifier, onClose: (() -> Unit)? = null, hint: (@Composable () -> Unit)? = null
) {
    val height = minOf(LocalConfiguration.current.screenHeightDp * 0.47f, 392f).dp
    val ways = AddWay.entries.filter { it != AddWay.Made || made != null }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(LionSpace.x14)) {
            AnimatedContent(way, Modifier.fillMaxWidth().height(height), transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "addWay") { now ->
                when (now) {
                    AddWay.Muscle -> Box {
                        MusclePicker(look.shape, remember(look.exercises) { look.countByMuscle() }, look.color, onMuscle, Modifier.fillMaxSize())
                        // Sobre los pies, que es lo único del cuerpo que no se toca
                        if (hint != null) Box(Modifier.fillMaxWidth().align(Alignment.BottomCenter)) { hint() }
                    }
                    AddWay.Search -> Finder(look, facts, onAdd, onSeeAll)
                    AddWay.Made -> if (made != null) Maker(look, made, onUse)
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            LionTabs(ways.map { stringResource(it.title) }, ways.indexOf(way).coerceAtLeast(0), { onWay(ways[it]) }, Modifier.weight(1f))
            if (onClose != null) LionIconButton(UiIcons.Close, stringResource(R.string.create_less), onClose)
        }
    }
}

/** Buscar en el catálogo y añadir uno o varios. Mientras no se escribe, lo último que se hizo. */
@Composable
internal fun Finder(look: RoutineLook, facts: CoachFacts?, onAdd: (List<Exercise>) -> Unit, onSeeAll: (() -> Unit)? = null) {
    var query by rememberSaveable { mutableStateOf("") }
    var chosen by remember { mutableStateOf(emptyList<Exercise>()) }
    val found by produceState(emptyList<ExerciseChoice>(), query, facts) {
        value = if (facts == null) emptyList() else withContext(Dispatchers.Default) { searchChoices(facts, query) { "${it.name} ${Muscle.parse(it.target)?.label.orEmpty()} ${equipmentLabel(it.equipment)}".forSearch() } }
    }
    val there = look.exercises.map { it.exerciseId }.toSet()
    val list = rememberLazyListState()
    LaunchedEffect(query) { list.scrollToItem(0) }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        LionTextField(query, { query = it }, placeholder = stringResource(R.string.create_search_hint), icon = UiIcons.Search)
        LazyColumn(Modifier.weight(1f).fadingEdges(list), list) {
            items(found.filter { it.exercise.id !in there }, key = { it.exercise.id }) { choice ->
                val isOn = chosen.any { it.id == choice.exercise.id }
                ChoiceLine(choice, choice.exercise.color, isOn) { chosen = if (isOn) chosen.filter { it.id != choice.exercise.id } else chosen + choice.exercise }
            }
        }
        if (chosen.isEmpty() && onSeeAll != null) LionButton(stringResource(R.string.create_see_all), onSeeAll, Modifier.fillMaxWidth(), LionButtonStyle.Secondary, LionButtonSize.Medium)
        else if (chosen.isNotEmpty()) LionButton(pluralStringResource(R.plurals.create_add_some, chosen.size, chosen.size), { onAdd(chosen); chosen = emptyList(); query = "" }, Modifier.fillMaxWidth(), size = LionButtonSize.Medium, icon = UiIcons.Plus)
    }
}

private val Minutes = listOf(30, 45, 60, 75, 90)

/** Lo que se le pide a la app, dicho en una frase, y lo que saldría. */
@Composable
private fun Maker(look: RoutineLook, made: MadeForYou, onUse: (CoachPlan) -> Unit) {
    val wish = made.wish
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
        LionPhrase(
            listOf(
                PhrasePart.Words(stringResource(R.string.create_made_one)),
                PhrasePart.Choice(Minutes.map { "$it min" }, Minutes.indexOf(wish.minutes).coerceAtLeast(0), stringResource(R.string.create_made_time)) { made.onAsk(wish.copy(minutes = Minutes[it])) },
                PhrasePart.Words(stringResource(R.string.create_made_for)),
                PhrasePart.Choice(RoutineFocus.entries.map { it.label.lowercase(appLocale) }, wish.focus.ordinal, stringResource(R.string.create_made_what)) { made.onAsk(wish.copy(focus = RoutineFocus.entries[it])) },
                PhrasePart.Words(stringResource(R.string.create_made_with)),
                PhrasePart.Choice(ExerciseSource.entries.map { it.label.lowercase(appLocale) }, wish.source.ordinal, stringResource(R.string.create_made_source)) { made.onAsk(wish.copy(source = ExerciseSource.entries[it])) }
            ), style = LionType.title
        )
        val plan = made.plan
        if (plan == null || plan.draft.exercises.isEmpty()) {
            Text(stringResource(R.string.recommend_none_message), Modifier.weight(1f), LionTheme.colors.TextSecondary, style = LionType.body)
            return@Column
        }
        Column(Modifier.weight(1f).fadingVerticalScroll()) {
            plan.draft.exercises.forEach { one ->
                Row(Modifier.fillMaxWidth().heightIn(min = LionSize.Row), verticalAlignment = Alignment.CenterVertically) {
                    ExerciseMark(one.exercise.name, one.exercise.work, plan.draft.kind.color)
                    Column(Modifier.weight(1f).padding(start = LionSpace.x12)) {
                        Text(one.exercise.name, style = LionType.title, color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(one.why, style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            LionButton(stringResource(R.string.create_made_other), made.onAnother, style = LionButtonStyle.Secondary, size = LionButtonSize.Medium, icon = UiIcons.Repeat)
            LionButton(pluralStringResource(R.plurals.create_use_some, plan.draft.exercises.size, plan.draft.exercises.size), { onUse(plan) }, Modifier.weight(1f), size = LionButtonSize.Medium)
        }
    }
}

/** Con qué trabajar un músculo: lo que ya se hace, primero. Quitar la marca de uno que está en la rutina lo saca de ella. */
@Composable
fun MuscleChoiceSheet(muscle: Muscle, look: RoutineLook, facts: CoachFacts, onDone: (add: List<Exercise>, remove: Set<String>) -> Unit, onSeeAll: () -> Unit, onCreate: () -> Unit, onDismiss: () -> Unit) {
    val choices = remember(muscle, facts) { choicesFor(facts, muscle) }
    val there = remember(muscle) { look.exercises.map { it.exerciseId }.filter { id -> choices.options.any { it.exercise.id == id } }.toSet() }
    var chosen by remember(muscle) { mutableStateOf(there.toList()) }
    val add = choices.options.map { it.exercise }.filter { it.id in chosen && it.id !in there }.sortedBy { chosen.indexOf(it.id) }
    val remove = there - chosen.toSet()
    val goal = choices.goal
    val done = choices.done.toDouble().localText(1)
    LionSheet(
        onDismiss, title = muscle.label, scrolls = false,
        subtitle = if (goal != null) stringResource(R.string.create_muscle_goal, goal.from, done) else stringResource(R.string.create_muscle_done, done)
    ) {
        val list = rememberLazyListState()
        LazyColumn(Modifier.weight(1f, fill = false).fadingEdges(list), list) {
            items(choices.options, key = { it.exercise.id }) { choice ->
                val isOn = choice.exercise.id in chosen
                ChoiceLine(choice, choice.exercise.color, isOn) { chosen = if (isOn) chosen - choice.exercise.id else chosen + choice.exercise.id }
            }
        }
        LionSplitButton(
            when {
                add.isNotEmpty() -> pluralStringResource(R.plurals.create_add_some, add.size, add.size)
                remove.isNotEmpty() -> pluralStringResource(R.plurals.create_remove_some, remove.size, remove.size)
                else -> stringResource(R.string.create_pick_some)
            },
            { onDone(add, remove) }, stringResource(R.string.content_desc_more), Modifier.padding(top = LionSpace.x12), fill = true, enabled = add.isNotEmpty() || remove.isNotEmpty()
        ) { close ->
            LionDropdownMenuItem(stringResource(R.string.create_see_all), { close(); onSeeAll() }, icon = UiIcons.Search)
            LionDropdownMenuItem(stringResource(R.string.create_exercise_title), { close(); onCreate() }, icon = UiIcons.Plus)
        }
    }
}

/** Un ejercicio que se marca: quién lo hace, cómo se llama y cómo fue la última vez. */
@Composable
private fun ChoiceLine(choice: ExerciseChoice, color: Color, isOn: Boolean, onToggle: () -> Unit) {
    val exercise = choice.exercise
    Row(
        Modifier.fillMaxWidth().pressable(onToggle, scaleDown = LionTheme.tokens.motion.pressWide, role = Role.Checkbox, haptic = { tick() }).semantics(mergeDescendants = true) { toggleableState = ToggleableState(isOn) }
            .heightIn(min = LineHeight).padding(horizontal = LionSpace.x2),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ExerciseMark(exercise.name, exercise.work, color, size = LionSize.Large)
        Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
            Text(exercise.name, style = LionType.title, color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(choice.lastText(), style = LionType.secondary, color = LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        LionCheckbox(ToggleableState(isOn))
    }
}

private val LineHeight = 64.dp

/** El de las rutinas de lo que trabaja: en una lista mezclada, dice de un vistazo de qué va. */
private val Exercise.color: Color @Composable get() = remember(id) { kindOf(listOf(work to 1)) }.color

/** Hasta cuándo la última marca dice algo; después, lo que cuenta es que hace mucho. */
private const val RECENT_DAYS = 45
private const val MONTH = 30

@Composable
private fun ExerciseChoice.lastText(): String {
    val last = last ?: return stringResource(R.string.create_never_done)
    val months = daysAgo / MONTH
    return if (daysAgo <= RECENT_DAYS) stringResource(R.string.create_last_time, setText(appLocale, last.weight, last.reps.takeIf { it > 0 }?.toString(), last.seconds, last.meters))
    else pluralStringResource(R.plurals.create_months_ago, months, months)
}
