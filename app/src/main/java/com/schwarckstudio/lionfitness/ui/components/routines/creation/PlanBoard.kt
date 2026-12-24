package com.schwarckstudio.lionfitness.ui.components.routines.creation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.GoalProgress
import com.schwarckstudio.lionfitness.domain.logic.GoalState
import com.schwarckstudio.lionfitness.domain.logic.PlanStep
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMedal
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutinePosterBody
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.LionBadge
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.fadingEdges
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.components.routines.detail.color as goalColor
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.localText
import java.time.DayOfWeek
import java.time.format.TextStyle
import kotlin.math.roundToInt

/** Lo que se lleva con el dedo mientras se arma una semana: qué rutina, de qué día sale si ya estaba puesta, y sobre cuál está. Las posiciones van en la ventana. */
@Stable
class PlanDrag {
    var routine by mutableStateOf<RoutineLook?>(null)
        private set
    var from by mutableStateOf<Int?>(null)
        private set
    var at by mutableStateOf(Offset.Zero)
        private set
    internal val days = mutableStateMapOf<Int, Rect>()

    /** El día sobre el que se soltaría. */
    val over: Int? get() = if (routine == null) null else days.entries.firstOrNull { (_, box) -> at.x in box.left..box.right && at.y in box.top - box.height * 0.2f..box.bottom + box.height * 0.2f }?.key

    fun lift(routine: RoutineLook, at: Offset, from: Int? = null) {
        this.routine = routine
        this.from = from
        this.at = at
    }

    fun move(by: Offset) { at += by }

    fun drop(onDrop: (routine: RoutineLook, from: Int?, to: Int) -> Unit) {
        val what = routine
        val to = over
        if (what != null && to != null && to != from) onDrop(what, from, to)
        routine = null
        from = null
    }
}

/** Lo que se mantiene pulsado se levanta y va con el dedo. [day], si ya está puesto en uno. */
@Composable
private fun Modifier.planDrag(drag: PlanDrag, routine: RoutineLook, day: Int?, onDrop: (RoutineLook, Int?, Int) -> Unit): Modifier {
    val haptics = rememberLionHaptics()
    val drop by rememberUpdatedState(onDrop)
    var here by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var last by remember { mutableStateOf<Int?>(null) }
    return onGloballyPositioned { here = it }.pointerInput(routine.id, day) {
        detectDragGesturesAfterLongPress(
            onDragStart = { finger -> haptics.tap(); last = day; drag.lift(routine, here?.localToWindow(finger) ?: finger, day) },
            onDrag = { change, by ->
                change.consume()
                drag.move(by)
                if (drag.over != last) { last = drag.over; haptics.tick() }
            },
            onDragEnd = { if (drag.over != null) haptics.confirm(); drag.drop(drop) }, onDragCancel = { drag.drop { _, _, _ -> } }
        )
    }
}

/** Los siete días, cada uno con el cuerpo de su rutina sobre su color. Donde se va a soltar algo se marca. */
@Composable
fun PlanBoard(days: List<List<RoutineLook>>, drag: PlanDrag, onDay: (Int) -> Unit, onDrop: (RoutineLook, Int?, Int) -> Unit, modifier: Modifier = Modifier) {
    LionCard(modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x10, vertical = LionSpace.x12)) {
        Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            days.forEachIndexed { day, routines ->
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                    Text(dayLetter(day), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = LionTheme.colors.TextPrimary)
                    DayCapsule(day, routines, drag, { onDay(day) }, onDrop)
                }
            }
        }
    }
}

private val CapsuleHeight = 150.dp

@Composable
private fun DayCapsule(day: Int, routines: List<RoutineLook>, drag: PlanDrag, onClick: () -> Unit, onDrop: (RoutineLook, Int?, Int) -> Unit) {
    val colors = LionTheme.colors
    val first = routines.firstOrNull()
    val isOver = drag.over == day
    val shape = LionShapes.Tile
    val grows by animateFloatAsState(if (isOver) 1.06f else 1f, label = "dayGrows")
    val name = dayName(day)
    val description = if (first == null) stringResource(R.string.editor_add_to_day, name) else "$name, ${routines.joinToString(", ") { it.name }}"
    val dash = colors.Primary
    LionBadge(routines.size.takeIf { it > 1 }?.toString(), color = colors.Cta) {
        Box(
            Modifier.graphicsLayer { scaleX = grows; scaleY = grows }.onGloballyPositioned { drag.days[day] = it.boundsInWindow() }.fillMaxWidth().height(CapsuleHeight).then(if (first != null) Modifier.planDrag(drag, first, day, onDrop) else Modifier)
                .pressable(onClick).clip(shape).background(if (isOver) dash.copy(alpha = LionVeil.Soft) else first?.color ?: colors.Cell).semantics { contentDescription = description }
                .drawBehind { if (isOver) drawOutline(shape.createOutline(size, layoutDirection, this), dash, style = Stroke(2.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 5.dp.toPx())))) },
            contentAlignment = Alignment.Center
        ) {
            if (isOver) Unit
            else if (first == null) Icon(UiIcons.Plus, null, tint = colors.TextSecondary, modifier = Modifier.size(LionIcon.Row))
            else RoutinePosterBody(first, Modifier.wrapContentWidth(unbounded = true).height(CapsuleHeight - LionSpace.x10).alpha(if (drag.from == day) 0.35f else 1f))
        }
    }
}

/** Las rutinas de la persona, para llevarlas a un día. Un toque pone la suya donde mejor cae. */
@Composable
fun RoutineTray(routines: List<RoutineLook>, placed: Set<String>, drag: PlanDrag, onPick: (RoutineLook) -> Unit, onDrop: (RoutineLook, Int?, Int) -> Unit, modifier: Modifier = Modifier) {
    val scroll = rememberLazyListState()
    LazyRow(modifier.fillMaxWidth().fadingEdges(scroll, vertical = false), scroll, contentPadding = PaddingValues(horizontal = LionSpace.x16), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        items(routines, key = { it.id }) { routine ->
            RoutineToken(routine, Modifier.planDrag(drag, routine, null, onDrop).pressable({ onPick(routine) }, onClickLabel = stringResource(R.string.plan_put_best)).alpha(if (routine.id in placed) 0.45f else 1f))
        }
    }
}

@Composable
private fun RoutineToken(routine: RoutineLook, modifier: Modifier = Modifier) = Row(
    modifier.clip(LionShapes.Pill).background(LionTheme.colors.CardBackground).height(TokenHeight).padding(start = LionSpace.x8, end = LionSpace.x18), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)
) {
    RoutineMedal(routine, size = LionSize.Medium)
    Text(routine.name, style = LionType.title, color = LionTheme.colors.TextPrimary, maxLines = 1)
}

private val TokenHeight = 56.dp

/** La rutina que se lleva, bajo el dedo. Va encima de toda la pantalla; [origin] es dónde empieza ella en la ventana. */
@Composable
fun CarriedRoutine(drag: PlanDrag, origin: Offset) {
    val routine = drag.routine ?: return
    var size by remember { mutableStateOf(IntSize.Zero) }
    RoutineToken(
        routine,
        Modifier.onSizeChanged { size = it }.offset { IntOffset((drag.at.x - origin.x - size.width / 2).roundToInt(), (drag.at.y - origin.y - size.height * 0.8f).roundToInt()) }.graphicsLayer { rotationZ = -4f }
            .shadow(18.dp, LionShapes.Pill).border(2.dp, LionTheme.colors.Primary, LionShapes.Pill)
    )
}

/** Cuánto cubre la semana de cada meta, lo que más lejos queda primero, y qué pondría. */
@Composable
fun PlanCoverage(progress: List<GoalProgress>, days: Int, step: PlanStep?, onStep: (PlanStep) -> Unit, modifier: Modifier = Modifier) {
    val colors = LionTheme.colors
    val short = progress.filter { it.state == GoalState.Short }
    LionCard(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.plan_covering), Modifier.weight(1f), colors.TextPrimary, style = LionType.title)
            Text(pluralStringResource(R.plurals.plan_days, days, days), style = LionType.secondary.copy(fontWeight = FontWeight.SemiBold), color = colors.TextSecondary)
        }
        progress.sortedByDescending { it.goal.from }.take(MostGoals).chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x18)) {
                row.forEach { one ->
                    Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                        Row {
                            Text(one.muscle.label, Modifier.weight(1f), colors.TextPrimary, style = LionType.control, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(stringResource(R.string.plan_of, one.sets.toDouble().localText(0), one.goal.from), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = one.goalColor())
                        }
                        LionProgressBar(one.sets / one.goal.from.coerceAtLeast(1), color = one.goalColor())
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        val locale = appLocale
        val tip = when {
            days == 0 -> stringResource(R.string.plan_tip_start)
            step != null -> stringResource(R.string.plan_tip_step, step.muscle.label.lowercase(appLocale), step.routine.name, dayName(step.day).lowercase(appLocale))
            short.isEmpty() -> stringResource(R.string.plan_tip_done)
            else -> stringResource(R.string.plan_tip_left, short.sortedByDescending { it.away }.take(3).joinToString(", ") { it.muscle.label.lowercase(locale) })
        }
        Row(
            (if (step != null && days > 0) Modifier.pressable({ onStep(step) }, scaleDown = LionTheme.tokens.motion.pressWide) else Modifier).fillMaxWidth().heightIn(min = LionSize.Small), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)
        ) {
            Icon(if (short.isEmpty() && days > 0) UiIcons.Check else UiIcons.Tip, null, tint = if (short.isEmpty() && days > 0) colors.PositiveText else colors.WarningText, modifier = Modifier.size(LionIcon.Row))
            Text(tip, Modifier.weight(1f), colors.TextPrimary, style = LionType.secondary.copy(fontWeight = FontWeight.SemiBold))
            if (step != null && days > 0) Icon(UiIcons.Plus, stringResource(R.string.plan_put), tint = colors.AccentText, modifier = Modifier.size(LionIcon.Row))
        }
    }
}

private const val MostGoals = 6

/** Lo que hay en un día, para quitarlo o añadir más. */
@Composable
fun DaySheet(day: Int, routines: List<RoutineLook>, onRemove: (String) -> Unit, onAdd: () -> Unit, onDismiss: () -> Unit) = LionSheet(onDismiss, title = dayName(day)) {
    routines.forEach { routine ->
        Row(Modifier.fillMaxWidth().heightIn(min = LionSize.Row), verticalAlignment = Alignment.CenterVertically) {
            RoutineMedal(routine)
            Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
                Text(routine.name, style = LionType.title, color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${pluralStringResource(R.plurals.detail_exercises, routine.exercises.size, routine.exercises.size)}, ${routine.minutes} min", style = LionType.secondary, color = LionTheme.colors.TextSecondary)
            }
            LionIconButton(UiIcons.Trash, stringResource(R.string.editor_remove_item, routine.name), { onRemove(routine.id) }, size = LionSize.Medium, tint = LionTheme.colors.NegativeText)
        }
    }
    LionButton(stringResource(R.string.plan_change_other), onAdd, Modifier.fillMaxWidth().padding(top = LionSpace.x10), LionButtonStyle.Secondary, icon = UiIcons.Turn)
}

private val DayNames = listOf(R.string.day_monday, R.string.day_tuesday, R.string.day_wednesday, R.string.day_thursday, R.string.day_friday, R.string.day_saturday, R.string.day_sunday)

/** «L», «M», «X»… con el lunes en cero. */
@Composable
@ReadOnlyComposable
fun dayLetter(day: Int): String = DayOfWeek.of(day + 1).getDisplayName(TextStyle.NARROW, appLocale).uppercase(appLocale)

/** El nombre del día, con el lunes en cero. */
@Composable
fun dayName(day: Int): String = stringResource(DayNames[day])
