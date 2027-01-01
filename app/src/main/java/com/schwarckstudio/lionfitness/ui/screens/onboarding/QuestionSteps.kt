package com.schwarckstudio.lionfitness.ui.screens.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Gear
import com.schwarckstudio.lionfitness.data.model.Gender
import com.schwarckstudio.lionfitness.data.model.Goal
import com.schwarckstudio.lionfitness.data.model.PainArea
import com.schwarckstudio.lionfitness.domain.logic.BodyPoint
import com.schwarckstudio.lionfitness.domain.logic.BodySide
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.Care
import com.schwarckstudio.lionfitness.domain.logic.CareLevel
import com.schwarckstudio.lionfitness.domain.logic.Experience
import com.schwarckstudio.lionfitness.domain.logic.SessionKind
import com.schwarckstudio.lionfitness.domain.logic.StartAnswers
import com.schwarckstudio.lionfitness.domain.logic.careAt
import com.schwarckstudio.lionfitness.domain.logic.daysPromise
import com.schwarckstudio.lionfitness.domain.logic.pointOn
import com.schwarckstudio.lionfitness.domain.logic.promise
import com.schwarckstudio.lionfitness.domain.logic.weekOf
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPoster
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyShapes
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseFigure
import com.schwarckstudio.lionfitness.ui.components.exercises.LocalBodyForm
import com.schwarckstudio.lionfitness.ui.components.exercises.bodyColors
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.exercises.drawBody
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionEasing
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSlider
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.LionWheel
import com.schwarckstudio.lionfitness.ui.components.kit.poster
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.feetText
import com.schwarckstudio.lionfitness.util.shownToKilos
import com.schwarckstudio.lionfitness.util.weekDayLetter
import com.schwarckstudio.lionfitness.util.weekDayName
import com.schwarckstudio.lionfitness.util.weightNumber
import kotlin.math.abs
import kotlin.math.roundToInt

/** Qué cambia en la app con lo que se acaba de contestar. */
@Composable
internal fun Consequence(text: String, modifier: Modifier = Modifier) = LionCard(modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x18, vertical = LionSpace.x14)) {
    Text(text, style = LionType.body.copy(fontWeight = FontWeight.Medium), color = LionTheme.colors.TextPrimary)
}

/** La marca de lo elegido sobre un color vivo. */
@Composable
private fun BoxScope.Chosen(on: Boolean, modifier: Modifier) = AnimatedVisibility(on, modifier, enter = scaleIn() + fadeIn(), exit = scaleOut() + fadeOut()) {
    Box(Modifier.size(MarkSize).background(LionTheme.colors.OnDark, CircleShape), Alignment.Center) { Icon(UiIcons.Check, null, Modifier.size(LionIcon.Tiny), LionTheme.colors.Ink) }
}

private val MarkSize = 28.dp

// Qué se busca

@Composable
internal fun ColumnScope.GoalStep(chosen: Goal?, onChoose: (Goal) -> Unit) {
    StartTitle(stringResource(R.string.onboarding_goal_title), stringResource(R.string.start_goal_note))
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
        Goal.entries.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) { pair.forEach { GoalCard(it, it == chosen, Modifier.weight(1f)) { onChoose(it) } } }
        }
    }
    if (chosen != null) Consequence(chosen.promise(), Modifier.padding(top = LionSpace.x14))
}

private val Goal.color: Color
    @Composable get() = when (this) {
        Goal.GAIN_MUSCLE -> LionTheme.colors.RoutineFull
        Goal.GET_STRONGER -> LionTheme.colors.RoutinePush
        Goal.LOSE_WEIGHT -> LionTheme.colors.RoutineLegs
        Goal.KEEP_FIT -> LionTheme.colors.RoutineCore
    }

private val Goal.reps: Int
    get() = when (this) {
        Goal.GAIN_MUSCLE -> R.string.start_goal_muscle_reps
        Goal.GET_STRONGER -> R.string.start_goal_strength_reps
        Goal.LOSE_WEIGHT -> R.string.start_goal_fat_reps
        Goal.KEEP_FIT -> R.string.start_goal_fit_reps
    }

@Composable
private fun GoalCard(goal: Goal, isChosen: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val ring by animateColorAsState(if (isChosen) LionTheme.colors.Primary else Color.Transparent, label = "goalRing")
    val ink = LionTheme.colors.OnDark
    Box(
        modifier.border(RingLine, ring, RoundedCornerShape(CardRound + RingGap + RingLine)).padding(RingGap + RingLine).height(GoalTall).poster(goal.color, RoundedCornerShape(CardRound))
            .pressable(onClick, scaleDown = LionTheme.tokens.motion.pressWide, role = Role.RadioButton).semantics(mergeDescendants = true) { selected = isChosen }
    ) {
        GoalDrawing(goal, goal.color, Modifier.fillMaxSize())
        Text(stringResource(goal.label), Modifier.width(TitleWide).padding(start = LionSpace.x14, top = LionSpace.x12), ink, style = LionType.section)
        Text(stringResource(goal.reps), Modifier.align(Alignment.BottomStart).padding(start = LionSpace.x14, bottom = LionSpace.x12), ink, style = LionType.secondary.copy(fontWeight = FontWeight.Bold))
        Chosen(isChosen, Modifier.align(Alignment.BottomEnd).padding(LionSpace.x10))
    }
}

private val RingLine = 2.5.dp
private val RingGap = 2.5.dp
private val CardRound = 33.dp
private val GoalTall = 212.dp
private val TitleWide = 110.dp

// Quién es

/** En centímetros y en kilos siempre; en pies y libras, los que caen justos. */
private val Heights: List<Int> get() = if (Units.isImperial) (48..86).map { (it * Units.INCH).roundToInt() } else (120..220).toList()
private val Weights: List<Double> get() = if (Units.isImperial) (66..970).map { it.toDouble().shownToKilos() } else (60..440).map { it / 2.0 }
private val Ages = (12..100).toList()

@Composable
internal fun ColumnScope.YouStep(state: OnboardingUiState, onUnits: (String) -> Unit, onEdit: (OnboardingUiState.() -> OnboardingUiState) -> Unit) {
    val locale = appLocale
    StartTitle(stringResource(R.string.start_you_title), stringResource(R.string.start_you_note))
    LionTabs(listOf(Gender.MALE, Gender.FEMALE, Gender.OTHER).map { stringResource(it.label) }, listOf(Gender.MALE, Gender.FEMALE, Gender.OTHER).indexOf(state.gender), { at -> onEdit { copy(gender = listOf(Gender.MALE, Gender.FEMALE, Gender.OTHER)[at]) } })
    Row(Modifier.fillMaxWidth().padding(top = LionSpace.x16), horizontalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
        CompositionLocalProvider(LocalBodyForm provides BodyForm.of(null, state.gender?.value)) { MeasuredBody(state.height, Modifier.weight(1f).height(YouTall)) }
        Column(Modifier.width(WheelWide), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            val isImperial = Units.isImperial
            val heights = remember(isImperial) { Heights }
            val weights = remember(isImperial) { Weights }
            LionTabs(listOf("kg", "lb"), if (isImperial) 1 else 0, { at ->
                onUnits(if (at == 1) Units.IMPERIAL else Units.METRIC)
                // Lo que ya se dijo pasa a lo más cercano de la rueda nueva
                onEdit { copy(height = height?.let { said -> Heights.minBy { abs(it - said) } }, weight = weight?.let { said -> Weights.minBy { abs(it - said) } }) }
            })
            Turn(stringResource(R.string.start_height), if (isImperial) "ft" else "cm", heights, state.height, heights.minBy { abs(it - 170) }, { if (isImperial) feetText(it.toDouble()) else it.toString() }) { onEdit { copy(height = it) } }
            Turn(stringResource(R.string.start_weight), Units.weight, weights, state.weight, weights.minBy { abs(it - 70.0) }, { it.weightNumber(locale, 1) }) { onEdit { copy(weight = it) } }
            Turn(stringResource(R.string.start_age), stringResource(R.string.start_years), Ages, state.age, 28, { it.toString() }) { onEdit { copy(age = it) } }
        }
    }
    Text(stringResource(R.string.start_you_why), Modifier.padding(horizontal = LionSpace.x8).padding(top = LionSpace.x14), LionTheme.colors.TextSecondary, style = LionType.secondary)
}

/**
 * Una rueda con su nombre. Empieza en una raya, al lado de [near]: mientras no se gire no hay dato, y no se guarda uno que nadie dijo.
 */
@Composable
private fun <T : Any> Turn(title: String, unit: String, values: List<T>, value: T?, near: T, text: (T) -> String, onChoose: (T?) -> Unit) {
    val blank = remember(values) { values.indexOf(near) }
    val options = remember(values) { values.toMutableList<T?>().apply { add(blank, null) } }
    LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x8, vertical = LionSpace.x8), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(if (value == null) title else "$title, $unit", style = LionType.secondary.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextSecondary)
        LionWheel(remember(options) { options.map { if (it == null) "–" else text(it) } }, options.indexOf(value).coerceAtLeast(0), { onChoose(options[it]) }, "$title, $unit", Modifier.fillMaxWidth(), rows = 3)
    }
}

private val YouTall = 500.dp
private val WheelWide = 148.dp

/** El cuerpo junto a una regla: crece y encoge con la altura. */
@Composable
private fun MeasuredBody(height: Int?, modifier: Modifier) {
    val form = LocalBodyForm.current
    val side = remember(form) { BodyShapes.front(form) }
    val colors = bodyColors()
    val accent = LionTheme.colors.Primary
    val share by animateFloatAsState(if (height == null) UsualShare else (0.84f + (height - 140) / 60f * 0.16f).coerceIn(0.78f, 1f), tween(LionTheme.tokens.motion.long, easing = LionEasing), label = "height")
    Canvas(modifier.clearAndSetSemantics { }) {
        val ruler = 12.dp.toPx()
        val line = 2.dp.toPx()
        val foot = size.height - line
        val scale = minOf((size.height - line * 2) * share / BodyShapes.HEIGHT, (size.width - ruler) * share / side.whole.width)
        val top = foot - BodyShapes.HEIGHT * scale
        drawLine(accent, Offset(ruler / 2, top), Offset(ruler / 2, foot), line, StrokeCap.Round)
        listOf(top, foot).forEach { drawLine(accent, Offset(0f, it), Offset(ruler, it), line, StrokeCap.Round) }
        repeat(19) { at ->
            val y = top + (foot - top) * (at + 1) / 20f
            drawLine(accent.copy(alpha = 0.5f), Offset(if (at % 5 == 4) ruler * 0.12f else ruler * 0.3f, y), Offset(ruler / 2, y), line * 0.75f, StrokeCap.Round)
        }
        translateTo(ruler + (size.width - ruler - side.whole.width * scale) / 2 - side.whole.left * scale, top, scale) {
            drawPath(side.silhouette, colors.skin)
            side.pieces.forEach { drawPath(it.outline, colors.muscle) }
        }
    }
}

private const val UsualShare = 0.93f

private fun androidx.compose.ui.graphics.drawscope.DrawScope.translateTo(x: Float, y: Float, scale: Float, draw: androidx.compose.ui.graphics.drawscope.DrawScope.() -> Unit) = drawContext.canvas.run {
    save()
    translate(x, y)
    scale(scale, scale)
    draw()
    restore()
}

// Cuánto lleva

@Composable
internal fun ColumnScope.LevelStep(chosen: Experience?, onChoose: (Experience) -> Unit) {
    StartTitle(stringResource(R.string.start_level_title), stringResource(R.string.start_level_note))
    Row(Modifier.fillMaxWidth().height(StairsTall), horizontalArrangement = Arrangement.spacedBy(LionSpace.x6), verticalAlignment = Alignment.Bottom) {
        Experience.entries.forEachIndexed { index, level ->
            val on = level == chosen
            val fill by animateColorAsState(if (on) LionTheme.colors.RoutineLegs else LionTheme.colors.CardBackground, label = "stair")
            Column(
                Modifier.weight(1f).fillMaxHeight().pressable({ onChoose(level) }, scaleDown = LionTheme.tokens.motion.pressWide, role = Role.RadioButton).semantics(mergeDescendants = true) { selected = on },
                verticalArrangement = Arrangement.Bottom, horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedVisibility(on, enter = scaleIn(transformOrigin = TransformOrigin(0.5f, 1f)) + fadeIn(), exit = fadeOut()) {
                    Icon(painterResource(ExerciseFigure.SquatBb.drawable), null, Modifier.requiredSize(LifterSize), LionTheme.colors.TextPrimary)
                }
                Box(Modifier.fillMaxWidth().height(FirstStair + StairStep * index).clip(RoundedCornerShape(StairRound)).background(fill)) {
                    Chosen(on, Modifier.align(Alignment.TopCenter).padding(top = LionSpace.x12))
                    Text(level.label, Modifier.align(Alignment.BottomCenter).padding(horizontal = LionSpace.x4, vertical = LionSpace.x14), if (on) LionTheme.colors.OnDark else LionTheme.colors.TextPrimary, style = LionType.secondary.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.Center)
                }
            }
        }
    }
    if (chosen != null) Consequence(chosen.promise(), Modifier.padding(top = LionSpace.x18))
}

private val StairsTall = 412.dp
private val FirstStair = 96.dp
private val StairStep = 74.dp
private val StairRound = 26.dp
private val LifterSize = 92.dp

// Con qué

/** Lo que se puede marcar, con alguien usándolo. */
private enum class GearMark(val gear: Gear, val figure: ExerciseFigure) {
    Bar(Gear.Barbell, ExerciseFigure.PressFlatBb), Dumbbell(Gear.Dumbbell, ExerciseFigure.PressInclineDb), Machine(Gear.Machine, ExerciseFigure.LegPress), Cable(Gear.Cable, ExerciseFigure.PushdownBar),
    Body(Gear.Body, ExerciseFigure.PullUp), Kettlebell(Gear.Kettlebell, ExerciseFigure.SwingKb), Band(Gear.Band, ExerciseFigure.LateralBand), Wheel(Gear.Wheel, ExerciseFigure.AbWheel)
}

@Composable
internal fun ColumnScope.GearStep(state: OnboardingUiState, onPlace: (TrainPlace) -> Unit, onToggle: (Gear) -> Unit) {
    StartTitle(stringResource(R.string.start_gear_title))
    LionTabs(listOf(R.string.start_place_gym, R.string.start_place_home, R.string.start_place_nowhere).map { stringResource(it) }, state.place.ordinal, { onPlace(TrainPlace.entries[it]) })
    LionCard(Modifier.fillMaxWidth().padding(top = LionSpace.x16), contentPadding = PaddingValues(horizontal = LionSpace.x4, vertical = LionSpace.x20), verticalArrangement = Arrangement.spacedBy(LionSpace.x20)) {
        GearMark.entries.chunked(4).forEach { row ->
            Row(Modifier.fillMaxWidth()) { row.forEach { mark -> GearCircle(mark, mark.gear in state.answers.gear, Modifier.weight(1f)) { onToggle(mark.gear) } } }
        }
    }
    state.possible?.let { (can, all) -> Consequence(stringResource(if (can == 0) R.string.start_gear_none else R.string.start_gear_can, can, all), Modifier.padding(top = LionSpace.x14)) }
}

@Composable
private fun GearCircle(mark: GearMark, on: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val fill by animateColorAsState(if (on) LionTheme.colors.RoutinePull else LionTheme.colors.Cell, label = "gear")
    val ink = if (on) LionTheme.colors.OnDark else LionTheme.colors.TextSecondary
    Column(
        modifier.pressable(onClick, role = Role.Checkbox).semantics(mergeDescendants = true) { selected = on }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x8)
    ) {
        Box {
            Box(Modifier.size(GearSize).background(fill, CircleShape), Alignment.Center) { Icon(painterResource(mark.figure.drawable), null, Modifier.size(GearSize * 0.6f), ink) }
            androidx.compose.animation.AnimatedVisibility(on, Modifier.align(Alignment.BottomEnd), enter = scaleIn() + fadeIn(), exit = scaleOut() + fadeOut()) {
                Box(Modifier.background(LionTheme.colors.CardBackground, CircleShape).padding(LionSpace.x2).size(LionIcon.Large).background(LionTheme.colors.SuccessFill, CircleShape), Alignment.Center) { Icon(UiIcons.Check, null, Modifier.size(LionIcon.Tiny), LionTheme.colors.OnDark) }
            }
        }
        Text(mark.gear.label, style = LionType.secondary.copy(fontWeight = FontWeight.Bold), color = if (on) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary, textAlign = TextAlign.Center)
    }
}

private val GearSize = 66.dp

// Qué días

/** Lo que trabaja un día, para dibujarlo: a fondo lo que va primero. */
internal val SessionKind.work: BodyWork get() = BodyWork.ofMuscles(muscles.associateWith { if (it in lead) 1f else 0.5f })

@Composable
internal fun ColumnScope.DaysStep(answers: StartAnswers, onDay: (Int) -> Unit, onMinutes: (Int) -> Unit) {
    StartTitle(stringResource(R.string.start_days_title), stringResource(R.string.start_days_note))
    val week = weekOf(answers.days, answers.experience, answers.gear)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
        repeat(7) { day -> DayStrip(day, week[day], day in answers.days, Modifier.weight(1f)) { onDay(day) } }
    }
    LionCard(Modifier.fillMaxWidth().padding(top = LionSpace.x18), contentPadding = PaddingValues(horizontal = LionSpace.x18, vertical = LionSpace.x14)) {
        Row {
            Text(stringResource(R.string.start_minutes), Modifier.weight(1f), LionTheme.colors.TextPrimary, style = LionType.title)
            Text(stringResource(R.string.start_minutes_value, answers.minutes), style = LionType.title, color = LionTheme.colors.TextPrimary)
        }
        LionSlider(answers.minutes, onMinutes, OnboardingViewModel.MINUTES, stringResource(R.string.start_minutes), Modifier.padding(top = LionSpace.x6), step = 15, valueText = stringResource(R.string.start_minutes_value, answers.minutes))
    }
    Consequence(daysPromise(answers.days.size), Modifier.padding(top = LionSpace.x14))
}

@Composable
private fun DayStrip(day: Int, kind: SessionKind?, on: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val fill by animateColorAsState(if (kind != null) kind.tone.color else LionTheme.colors.CardBackground, label = "dayStrip")
    val said = listOfNotNull(weekDayName(day), kind?.label).joinToString(", ")
    Box(
        modifier.height(DayTall).poster(fill, RoundedCornerShape(DayRound)).pressable(onClick, scaleDown = LionTheme.tokens.motion.pressWide)
            .clearAndSetSemantics { contentDescription = said; selected = on; role = Role.Checkbox; onClick { onClick(); true } }
    ) {
        // El cuerpo llega hasta arriba y la letra va encima: cortado por debajo de ella parecía roto
        if (kind != null) BodyPoster(kind.work, DayBody, Modifier.fillMaxSize(), kind.tone, focusY = 0.55f, headroom = LionSpace.x40)
        else Icon(if (on) UiIcons.Pause else UiIcons.Plus, null, Modifier.align(Alignment.Center).size(LionIcon.Row), LionTheme.colors.TextTertiary)
        Text(weekDayLetter(day), Modifier.align(Alignment.TopCenter).padding(vertical = LionSpace.x12), if (kind != null) LionTheme.colors.OnDark else LionTheme.colors.TextSecondary, style = LionType.body.copy(fontWeight = FontWeight.Bold))
    }
}

private val DayTall = 228.dp
private val DayRound = 24.dp
private val DayBody = 226.dp

// Qué cuidar

@Composable
internal fun ColumnScope.CareStep(state: OnboardingUiState, onTouch: (Care) -> Unit, onLevel: (Care, CareLevel) -> Unit) {
    val care = state.answers.care
    StartTitle(stringResource(R.string.start_care_title), stringResource(R.string.start_care_note))
    CompositionLocalProvider(LocalBodyForm provides BodyForm.of(null, state.gender?.value)) {
        Row(Modifier.fillMaxWidth().height(CareTall)) { listOf(false, true).forEach { behind -> CareBody(behind, care, Modifier.weight(1f).fillMaxHeight(), onTouch) } }
    }
    Column(Modifier.padding(top = LionSpace.x14), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
        care.forEach { one ->
            LionCard(Modifier.fillMaxWidth(), shape = LionShapes.RowPill, contentPadding = PaddingValues(start = LionSpace.x18, end = LionSpace.x8, top = LionSpace.x8, bottom = LionSpace.x8)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                    Box(Modifier.size(LionSpace.x14).background(one.level.color, CircleShape))
                    Text(one.label, Modifier.weight(1f), LionTheme.colors.TextPrimary, style = LionType.title)
                    LionTabs(CareLevel.entries.map { it.label }, one.level.ordinal, { onLevel(one, CareLevel.entries[it]) }, Modifier.width(LevelWide))
                }
            }
        }
        if (care.isNotEmpty()) Text(stringResource(R.string.start_care_limits), Modifier.fillMaxWidth().padding(LionSpace.x8), LionTheme.colors.TextSecondary, style = LionType.secondary, textAlign = TextAlign.Center)
    }
}

private val CareLevel.color: Color @Composable get() = if (this == CareLevel.Careful) LionTheme.colors.WarningText else LionTheme.colors.NegativeText

@Composable
private fun CareBody(behind: Boolean, care: List<Care>, modifier: Modifier, onTouch: (Care) -> Unit) {
    val form = LocalBodyForm.current
    val side = remember(form, behind) { if (behind) BodyShapes.back(form) else BodyShapes.front(form) }
    val colors = bodyColors()
    val marks = care.mapNotNull { one -> one.pointOn(behind)?.let { it to one.level.color } }
    val touch by rememberUpdatedState(onTouch)
    val said = stringResource(if (behind) R.string.start_care_back else R.string.start_care_front)
    val halo = LionVeil.Light
    val edge = LionTheme.colors.Background
    // Sin ver el dibujo se elige por su nombre
    val named = remember(behind) {
        PainArea.entries.flatMap { area -> listOf(null, BodySide.Right, BodySide.Left).map { Care(area, side = it) } }.filter { one -> one.pointOn(behind)?.let { careAt(it, behind) == one } == true }
    }
    Canvas(
        modifier.semantics {
            contentDescription = said
            customActions = named.map { one -> CustomAccessibilityAction(one.label) { touch(one); true } }
        }.pointerInput(side) {
            detectTapGestures { finger ->
                val scale = minOf(size.width / side.whole.width, size.height / side.whole.height)
                val tall = BodyShapes.HEIGHT * scale
                careAt(BodyPoint((finger.x - size.width / 2f) / tall, (finger.y - (size.height - tall) / 2f) / tall), behind)?.let { touch(it) }
            }
        }
    ) {
        drawBody(side, side.whole, colors, fibers = false) { 0f }
        val tall = BodyShapes.HEIGHT * minOf(size.width / side.whole.width, size.height / side.whole.height)
        marks.forEach { (point, color) ->
            val at = Offset(size.width / 2 + point.x * tall, (size.height - tall) / 2 + point.y * tall)
            drawCircle(color.copy(alpha = halo), PinHalo.toPx(), at)
            drawCircle(edge, PinCore.toPx() + 3.dp.toPx(), at)
            drawCircle(color, PinCore.toPx(), at)
        }
    }
}

private val CareTall = 400.dp
private val LevelWide = 176.dp
private val PinHalo = 23.dp
private val PinCore = 10.dp
