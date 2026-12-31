package com.schwarckstudio.lionfitness.wear.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.rotary.onPreRotaryScrollEvent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.util.lerp
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.watch.SetLook
import com.schwarckstudio.lionfitness.watch.WatchExercise
import com.schwarckstudio.lionfitness.watch.WatchMeasure
import com.schwarckstudio.lionfitness.watch.WatchSet
import com.schwarckstudio.lionfitness.watch.WatchWorkout
import com.schwarckstudio.lionfitness.wear.Dialled
import com.schwarckstudio.lionfitness.wear.R
import com.schwarckstudio.lionfitness.wear.Step
import com.schwarckstudio.lionfitness.wear.WatchUiState
import com.schwarckstudio.lionfitness.wear.WatchViewModel
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

/** Los números de la serie de ahora y quién los mueve. Lo comparten las dos maneras de verla. */
private class SetNumbers(
    val exercise: WatchExercise, val set: WatchSet, val index: Int, val done: Int, val first: WheelState, val reps: WheelState, val isTimed: Boolean, val hasWeight: Boolean, val movesFirst: Boolean, val isCounted: Boolean, val model: WatchViewModel
) {
    val dialled: WheelState get() = if (movesFirst) first else reps
    /** Con dos mancuernas se apunta una: «kg c/u». */
    val kilos: Int get() = if (exercise.isEach) Weigh.each else Weigh.unit
    val firstAt: Int get() = if (isTimed) (set.seconds ?: 0) / TimeStep else (set.weight / exercise.step).roundToInt()
}

/**
 * La serie que toca, como la persona haya elegido verla. Arriba, el bisel mueve el número que manda (sin peso, como en unas dominadas, las repeticiones); bajando con el dedo está todo lo del
 * ejercicio y el entreno entero, y ahí el bisel ya mueve la lista.
 */
@Composable
fun SetScreen(workout: WatchWorkout, state: WatchUiState, look: Look, model: WatchViewModel) {
    val exercise = workout.exercise ?: return
    val set = workout.set ?: return
    val at = workout.now ?: return
    val isTimed = !exercise.measure.hasReps
    val hasWeight = exercise.measure == WatchMeasure.WEIGHT || set.weight > 0
    val numbers = SetNumbers(
        exercise, set, at.set, workout.doneOf(at.exercise), rememberWheel(at), rememberWheel(at), isTimed, hasWeight, movesFirst = isTimed || hasWeight && state.dialled == Dialled.First, state.isCounted, model
    )
    val turning = rememberTurning()
    val list = remember(at.exercise) { LazyListState() }
    val isOnTop by remember(list) { derivedStateOf { list.firstVisibleItemIndex == 0 && list.firstVisibleItemScrollOffset < 6 } }
    // Al llegar arriba girando, las muescas de más no pueden cambiar el peso sin querer
    var turnsNumber by remember(list) { mutableStateOf(true) }
    LaunchedEffect(isOnTop) { if (!isOnTop) turnsNumber = false else if (!turnsNumber) { delay(Settles); turnsNumber = true } }
    val isWoman = state.plan?.routines?.find { it.id == workout.routineId }?.isWoman == true
    val isByBody = state.setLook == SetLook.Body
    Box(Modifier.fillMaxSize().onPreRotaryScrollEvent { event ->
        if (!isOnTop) return@onPreRotaryScrollEvent false
        val steps = turning.steps(event.verticalScrollPixels)
        if (steps != 0 && turnsNumber) numbers.dialled.turn(steps)
        true
    }) {
        Dial(look, if (isByBody) look.accent else look.deep) {
            Rolling(list, top = 0, hasBar = { !isOnTop }) {
                item(key = "set") { Box(Modifier.fillMaxWidth().height(px(FirstPage))) { if (isByBody) ByBody(numbers, look, isWoman) else ByNumber(numbers, look, isWoman) } }
                item(key = "goal") { AboutSet(numbers, workout) }
                if (workout.pulse.count > 0) item(key = "pulse") { PulseCard(workout.pulse.average, workout.pulse.top, workout.pulse.zones.map { it / 1000 }, state.beat?.calories ?: 0, workout.pulse.line.since(workout.startedAt)) }
                item(key = "all") { Say(stringResource(R.string.done_of, workout.name, workout.setsDone, workout.exercises.sumOf { it.sets.size }), 25, Modifier.rolls().width(px(350)).padding(top = px(10))) }
                exercisePills(workout, if (isByBody) look.deep else Veil, look, model::jumpTo)
                if (exercise.bar != null) item { RollingPill(stringResource(R.string.plates), stringResource(R.string.plates_detail), Veil, null, { model.show(Step.Plates) }, plate = StrongVeil, lead = { Glyph(UiIcons.Plates, 38) }) }
                item { RollingPill(stringResource(R.string.pause), stringResource(R.string.pause_detail), Veil, null, { model.show(Step.Controls) }, plate = StrongVeil, lead = { Glyph(UiIcons.Pause, 36) }) }
                item { RollingPill(stringResource(R.string.settings), stringResource(R.string.settings_detail), Veil, null, { model.tune(true) }, plate = StrongVeil, lead = { Glyph(UiIcons.Settings, 38) }) }
            }
            // El borde es de la primera página: al bajar se aparta
            Box(Modifier.fillMaxSize().graphicsLayer { alpha = if (list.firstVisibleItemIndex > 0) 0f else (1f - list.firstVisibleItemScrollOffset / (size.height * 0.16f)).coerceIn(0f, 1f) }) {
                if (isByBody) SetsRing(exercise.sets.size, numbers.done) else {
                    SetsLeft(exercise.sets.size, numbers.done)
                    Ruler(numbers.dialled, if (numbers.movesFirst) numbers.firstAt else set.reps)
                }
            }
            if (state.isListening && state.maybe > 1 && isOnTop) Guess(state.maybe, look, Modifier.align(Alignment.CenterEnd))
            Clock(top = 24, with = list)
        }
    }
}

/** Lo que cree llevar contado, antes de estar seguro: así se sabe que está atento. */
@Composable
private fun BoxScope.Guess(reps: Int, look: Look, modifier: Modifier) {
    val said = stringResource(R.string.guessing, reps)
    Row(modifier.padding(end = px(26)).height(px(58)).background(look.deep.copy(alpha = 0.82f), CircleShape).padding(horizontal = px(16)).semantics { contentDescription = said }, Arrangement.spacedBy(px(8)), Alignment.CenterVertically) {
        Glyph(UiIcons.CountReps, 34, look.pale)
        Say("$reps", 32, Modifier.clearAndSetSemantics { }, look.pale)
    }
}

/** Lo que mide la primera página: deja asomar un poco lo que hay debajo. */
private const val FirstPage = 466
private const val Settles = 500L

/** Lo que se pide, lo de la última vez y las series de este ejercicio, una a una. */
@Composable
private fun AboutSet(numbers: SetNumbers, workout: WatchWorkout) = Card {
    val at = workout.now ?: return@Card
    val kilos = stringResource(numbers.kilos)
    val set = numbers.set
    Row(Modifier.rolls().fillMaxWidth().padding(bottom = px(8)), Arrangement.SpaceEvenly) {
        val goal = if (numbers.isTimed) set.seconds?.let { clock(it.toLong()) } else set.asked ?: set.reps.takeIf { it > 0 }?.toString()
        if (goal != null) Fact(goal, stringResource(if (numbers.isTimed) R.string.goal else R.string.goal_reps))
        val exercise = numbers.exercise
        if (exercise.goalReps > 0) Fact(if (exercise.goalWeight > 0) "${exercise.goalWeight.asWeight()} × ${exercise.goalReps}" else "${exercise.goalReps}", stringResource(R.string.your_goal))
        set.lastReps?.let { reps -> Fact(set.lastWeight?.takeIf { it > 0 }?.let { "${it.asWeight()} × $reps" } ?: "$reps", stringResource(R.string.last_time)) }
    }
    val made = workout.done[at.exercise].orEmpty().associateBy { it.number }
    numbers.exercise.sets.forEachIndexed { index, one ->
        val done = made[one.number]
        val weight = done?.weight ?: one.weight
        val reps = done?.reps?.toString() ?: one.asked ?: "${one.reps}"
        val seconds = done?.seconds ?: one.seconds
        val said = if (numbers.isTimed) clock((seconds ?: 0).toLong()) else if (weight > 0) "${weight.asWeight()} $kilos × $reps" else "$reps ${stringResource(R.string.reps)}"
        val isNow = index == numbers.index
        Row(Modifier.rolls().fillMaxWidth().height(px(56)), Arrangement.spacedBy(px(14)), Alignment.CenterVertically) {
            Box(Modifier.width(px(44)).height(px(44)).background(if (isNow) Color.White else StrongVeil, CircleShape), Alignment.Center) {
                if (done != null) Glyph(UiIcons.Check, 26, GoodText) else Say(if (one.type == WatchSet.WARMUP) stringResource(R.string.warmup).take(1) else "${index + 1}", 24, color = if (isNow) Coal else Color.White)
            }
            Say(said, 26, Modifier.weight(1f), if (isNow || done != null) Color.White else LocalLook.current.pale, align = TextAlign.Start)
            if (done?.counted == true) Glyph(UiIcons.Watch, 28, LocalLook.current.pale)
        }
    }
}

/** Todo el entreno, una píldora por ejercicio: lo hecho, con su marca; tocar uno va a él. */
internal fun LazyListScope.exercisePills(workout: WatchWorkout, color: Color, look: Look, onPick: (Int) -> Unit) = itemsIndexed(workout.exercises, key = { index, _ -> "exercise$index" }) { index, exercise ->
    val done = workout.doneOf(index)
    val isNow = index == workout.now?.exercise
    val isDone = done >= exercise.sets.size
    val sets = exercise.sets.size
    RollingPill(
        exercise.name, if (isNow && !isDone) stringResource(R.string.set_of, minOf(done + 1, sets), sets) else if (done > 0) stringResource(R.string.exercise_of, done, sets) else pluralStringResource(R.plurals.sets, sets, sets),
        if (isNow) (if (color == Slate) look.accent else Color.White) else color, exercise.figure, { onPick(index) }, plate = if (isNow) (if (color == Slate) Color.White else look.accent) else StrongVeil,
        tint = if (isNow) (if (color == Slate) look.accent else Color.White) else if (isDone) GoodText else Color.White,
        titleColor = if (isNow && color != Slate) Coal else if (isDone && !isNow) GoodText else Color.White, detailColor = if (isNow && color != Slate) Coal else Color.White,
        trail = if (isDone) ({ Glyph(UiIcons.Check, 34, GoodText) }) else if (isNow) null else ({ Glyph(UiIcons.Play, 26, Color.White.copy(alpha = 0.8f)) })
    )
}

@Composable
private fun FirstWheel(numbers: SetNumbers, size: Int, tall: Int, modifier: Modifier = Modifier, align: Alignment = Alignment.CenterStart, unitShown: () -> Float = { 1f }, onTap: () -> Unit) {
    val set = numbers.set
    val step = numbers.exercise.step
    if (numbers.isTimed) {
        val seconds = set.seconds ?: 0
        BigWheel(numbers.first, numbers.firstAt, 0, { clock((seconds + it * TimeStep).coerceAtLeast(0).toLong()) }, "", stringResource(R.string.time), size, tall, modifier, align = align, onTap = onTap) { numbers.model.turnTime(it) }
    } else BigWheel(
        numbers.first, numbers.firstAt, 0, { (set.weight + it * step).coerceAtLeast(0.0).asWeight() }, stringResource(numbers.kilos), stringResource(R.string.weight), size, tall, modifier, align = align, unitShown = unitShown, onTap = onTap
    ) { numbers.model.turn(Dialled.First, it) }
}

@Composable
private fun RepsWheel(numbers: SetNumbers, size: Int, tall: Int, modifier: Modifier = Modifier, align: Alignment = Alignment.CenterStart, unitShown: () -> Float = { 1f }, onTap: () -> Unit) =
    BigWheel(numbers.reps, numbers.set.reps, 0, { "${(numbers.set.reps + it).coerceAtLeast(0)}" }, stringResource(R.string.reps), stringResource(R.string.repetitions), size, tall, modifier, numbers.isCounted, align, unitShown, onTap) { numbers.model.turn(Dialled.Reps, it) }

/** Hacia uno o hacia otro, con un poco de rebote: lo que tarda el ojo en seguir el cambio. */
@Composable
private fun swapped(isOn: Boolean) = animateFloatAsState(if (isOn) 1f else 0f, spring(0.78f, Spring.StiffnessMediumLow), label = "swap")

private const val NameWide = 290

@Composable
private fun Heading(numbers: SetNumbers, look: Look, modifier: Modifier, align: Alignment.Horizontal = Alignment.Start) = Column(modifier, horizontalAlignment = align) {
    // Siempre en una línea: con dos, la segunda caía encima del peso. Entero se ve al presentarlo y en la lista
    val name = numbers.exercise.name
    Say(name, (NameWide / (name.length * 0.54f)).coerceIn(19f, 28f), Modifier.width(px(NameWide)), align = if (align == Alignment.Start) TextAlign.Start else TextAlign.Center)
    Say(if (numbers.set.type == WatchSet.WARMUP) stringResource(R.string.warmup) else stringResource(R.string.set_of, numbers.index + 1, numbers.exercise.sets.size), 24, color = look.pale)
}

/** Solo el número que se está girando, enorme, con una regla en el borde que corre con el bisel. El otro espera en la píldora: al tocarla se cambian de sitio. */
@Composable
private fun ByNumber(numbers: SetNumbers, look: Look, isWoman: Boolean) = Box(Modifier.fillMaxSize()) {
    BodyBehind(numbers.exercise, null, look, isWoman = isWoman)
    Heading(numbers, look, Modifier.align(Alignment.TopCenter).padding(top = px(60)), Alignment.CenterHorizontally)
    val edit = { numbers.model.show(Step.Edit) }
    val hasBoth = !numbers.isTimed && numbers.hasWeight
    if (hasBoth) {
        val feel = LocalFeel.current
        val swap = { feel?.tap(); numbers.model.dial(if (numbers.movesFirst) Dialled.Reps else Dialled.First) }
        val said = if (numbers.movesFirst) "${numbers.set.reps} ${stringResource(R.string.repetitions)}" else "${numbers.set.weight.asWeight()} ${stringResource(Weigh.unit)}"
        Box(Modifier.offset(px(PillLeft), px(PillTop)).width(px(PillWide)).height(px(PillTall)).clip(CircleShape).background(StrongVeil.compositeOver(look.deep)).clickable(role = Role.Button) { swap() }.semantics { contentDescription = said })
        val first by swapped(numbers.movesFirst)
        Placed(big = { first }) { FirstWheel(numbers, 150, 176, Modifier.fillMaxSize(), Alignment.Center, { first }) { if (numbers.movesFirst) edit() else swap() } }
        Placed(big = { 1f - first }) { RepsWheel(numbers, 150, 176, Modifier.fillMaxSize(), Alignment.Center, { 1f - first }) { if (numbers.movesFirst) swap() else edit() } }
        // La unidad de la píldora: a ese tamaño, la del número no se leería
        val spot = Modifier.offset(px(PillLeft + 88), px(PillTop + 27)).width(px(66)).clearAndSetSemantics { }
        Say(stringResource(R.string.reps), 24, spot.graphicsLayer { alpha = (first * 2 - 1).coerceIn(0f, 1f) })
        Say(stringResource(numbers.kilos), if (numbers.exercise.isEach) 18 else 24, spot.graphicsLayer { alpha = (1 - first * 2).coerceIn(0f, 1f) })
    } else {
        val big = Modifier.align(Alignment.TopCenter).padding(top = px(BigTop)).width(px(BigWide))
        if (numbers.isTimed) FirstWheel(numbers, 138, 176, big, Alignment.Center) { } else RepsWheel(numbers, 150, 176, big, Alignment.Center, onTap = edit)
    }
    if (numbers.isTimed) Round(PillTall, Color.White, stringResource(R.string.start_time), UiIcons.Play, 42, numbers.model::startTime, Modifier.offset(px(PillLeft + 66), px(PillTop)), tint = look.accent)
    Round(112, Good, stringResource(R.string.complete_set), UiIcons.Check, 58, numbers.model::complete, if (hasBoth || numbers.isTimed) Modifier.offset(px(PillLeft + PillWide + 14), px(PillTop - 12)) else Modifier.align(Alignment.TopCenter).padding(top = px(PillTop - 12)), touch = Feel::done)
}

private const val BigTop = 140
private const val BigTall = 176
private const val BigWide = 372
private const val PillLeft = 88
private const val PillTop = 336
private const val PillWide = 166
private const val PillTall = 88

/** Un número que está entero en el centro ([big] a 1) o pequeño dentro de la píldora (a 0), y que viaja de un sitio al otro. */
@Composable
private fun Placed(big: () -> Float, content: @Composable () -> Unit) {
    val unit = with(LocalDensity.current) { px(1).toPx() }
    Box(Modifier.offset(px((480 - BigWide) / 2), px(BigTop)).width(px(BigWide)).height(px(BigTall)).graphicsLayer {
        val here = big()
        val size = lerp(0.33f, 1f, here)
        scaleX = size
        scaleY = size
        translationX = (PillLeft + 56 - 240) * unit * (1f - here)
        translationY = (PillTop + PillTall / 2 - BigTop - BigTall / 2) * unit * (1f - here)
    }) { content() }
}

/** Las marcas del borde derecho: se mueven con el número, como si se girara una rueda de verdad. */
@Composable
private fun Ruler(wheel: WheelState, position: Int) = Canvas(Modifier.fillMaxSize().clearAndSetSemantics { }) {
    val unit = size.width / 480f
    val moved = position - wheel.slip(position)
    val nearest = moved.roundToInt()
    for (mark in nearest - 14..nearest + 14) {
        val away = mark - moved
        val isFifth = mark % 5 == 0
        val strength = (1f - kotlin.math.abs(away) / 14.5f).coerceIn(0f, 1f)
        rotate(90f + away * 4.4f) {
            drawLine(Color.White.copy(alpha = strength * if (isFifth) 0.7f else 0.4f), Offset(center.x, 9f * unit), Offset(center.x, (if (isFifth) 34f else 22f) * unit), 4f * unit, StrokeCap.Round)
        }
    }
    rotate(90f) { drawLine(Color.White, Offset(center.x, 9f * unit), Offset(center.x, 40f * unit), 7f * unit, StrokeCap.Round) }
}

/** Un tramo por serie en el borde izquierdo, que el derecho es de la regla. */
@Composable
private fun SetsLeft(sets: Int, done: Int) = Canvas(Modifier.fillMaxSize().clearAndSetSemantics { }) {
    val part = 164f / sets
    val gap = minOf(5f, part * 0.18f)
    repeat(sets) { edge(188f + it * part + gap, 188f + (it + 1) * part - gap, Color.White.copy(alpha = if (it < done) 1f else if (it == done) 0.55f else 0.2f), 10f) }
}

/** Como la portada: los músculos del ejercicio a un lado, bien visibles, y los dos números uno sobre otro. El que mueve el bisel va entero; tocar el otro lo elige, y tocar el que manda abre las dos ruedas. */
@Composable
private fun ByBody(numbers: SetNumbers, look: Look, isWoman: Boolean) = Box(Modifier.fillMaxSize()) {
    ExerciseBeside(numbers.exercise, look, isWoman)
    Heading(numbers, look, Modifier.padding(start = px(106), top = px(60)))
    Column(Modifier.padding(start = px(BodyLeft), top = px(138)).width(px(290))) {
        if (numbers.isTimed) FirstWheel(numbers, 108, 206, Modifier.fillMaxWidth()) { }
        else {
            val edit = { numbers.model.show(Step.Edit) }
            val first by swapped(numbers.movesFirst)
            if (numbers.hasWeight) FirstWheel(numbers, 98, 103, Modifier.fillMaxWidth().leads { first }) { if (numbers.movesFirst) edit() else numbers.model.dial(Dialled.First) }
            RepsWheel(numbers, if (numbers.hasWeight) 98 else 138, if (numbers.hasWeight) 103 else 206, Modifier.fillMaxWidth().leads { if (numbers.hasWeight) 1f - first else 1f }) { if (!numbers.movesFirst) edit() else numbers.model.dial(Dialled.Reps) }
        }
    }
    Row(Modifier.align(Alignment.TopCenter).padding(top = px(350)), Arrangement.spacedBy(px(14)), Alignment.CenterVertically) {
        if (numbers.isTimed) Round(74, look.deep, stringResource(R.string.start_time), UiIcons.Play, 34, numbers.model::startTime)
        else if (numbers.exercise.bar != null) Round(74, look.deep, stringResource(R.string.plates), UiIcons.Plates, 36, { numbers.model.show(Step.Plates) })
        else Round(74, look.deep, stringResource(R.string.pause), UiIcons.Pause, 32, { numbers.model.show(Step.Controls) })
        Round(104, Color.White, stringResource(R.string.complete_set), UiIcons.Check, 56, numbers.model::complete, tint = look.accent, touch = Feel::done)
        Round(74, look.deep, stringResource(R.string.whole_workout), UiIcons.Menu, 34, { numbers.model.show(Step.Exercises) })
    }
}

/** Por dentro del aro de las series, que a esa altura ya se mete hacia el centro. */
private const val BodyLeft = 62

/** El número que manda va entero y a su tamaño; el otro, más pequeño y apagado. Pasan de uno a otro sin saltos. */
private fun Modifier.leads(how: () -> Float) = graphicsLayer {
    val much = how()
    alpha = lerp(0.58f, 1f, much)
    val size = lerp(0.8f, 1.04f, much)
    scaleX = size
    scaleY = size
    transformOrigin = TransformOrigin(0f, 0.5f)
}
