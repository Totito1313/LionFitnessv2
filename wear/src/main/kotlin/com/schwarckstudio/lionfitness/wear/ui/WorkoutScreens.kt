package com.schwarckstudio.lionfitness.wear.ui

import android.view.ViewConfiguration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.schwarckstudio.lionfitness.domain.logic.HeavyThing
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.watch.DefaultPlates
import com.schwarckstudio.lionfitness.watch.DoneOnWatch
import com.schwarckstudio.lionfitness.watch.Turning
import com.schwarckstudio.lionfitness.watch.WatchExercise
import com.schwarckstudio.lionfitness.watch.WatchMeasure
import com.schwarckstudio.lionfitness.watch.WatchPlan
import com.schwarckstudio.lionfitness.watch.WatchSet
import com.schwarckstudio.lionfitness.watch.WatchWorkout
import com.schwarckstudio.lionfitness.watch.platesFor
import com.schwarckstudio.lionfitness.wear.Dialled
import com.schwarckstudio.lionfitness.wear.R
import com.schwarckstudio.lionfitness.wear.Step
import com.schwarckstudio.lionfitness.wear.WatchUiState
import com.schwarckstudio.lionfitness.wear.WatchViewModel
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay

/** La hora de ahora, varias veces por segundo: para lo que corre en pantalla. */
@Composable
private fun ticking(): Long {
    val now by produceState(System.currentTimeMillis()) {
        while (true) {
            delay(250)
            value = System.currentTimeMillis()
        }
    }
    return now
}

internal fun clock(seconds: Long): String = if (seconds >= 3600) "%d:%02d:%02d".format(seconds / 3600, seconds / 60 % 60, seconds % 60) else "%d:%02d".format(seconds / 60, seconds % 60)

/** El ejercicio que viene, unos segundos: así se sabe a qué máquina ir sin leer nada más. Un toque lo pasa. */
@Composable
fun IntroScreen(workout: WatchWorkout, state: WatchUiState, look: Look, onSkip: () -> Unit) = Dial(look, look.deep) {
    val exercise = workout.exercise ?: return@Dial
    val set = workout.set ?: return@Dial
    val at = workout.now ?: return@Dial
    BodyBehind(exercise, state.plan?.routines?.find { it.id == workout.routineId }, look)
    Box(Modifier.fillMaxSize().background(Brush.radialGradient(0f to Night.copy(alpha = 0.66f), 1f to Night.copy(alpha = 0.2f))).clickable(onClick = onSkip)) {
        Column(Modifier.fillMaxSize().padding(top = px(64)), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(px(92)).background(look.accent, CircleShape), Alignment.Center) { Figure(exercise.figure, 64) }
            val lines = inTwo(exercise.name)
            Spacer(Modifier.height(px(if (lines.size > 1) 6 else 16)))
            lines.forEach { Big(it, if (lines.maxOf { line -> line.length } <= 13) 56 else 42) }
            val count = pluralStringResource(R.plurals.sets, exercise.sets.size, exercise.sets.size)
            val asked = set.asked ?: set.reps.takeIf { it > 0 }?.toString()
            Say(if (asked != null) stringResource(R.string.sets_asked, count, asked) else count, 27, Modifier.padding(top = px(4)))
            if (set.weight > 0) Say("${set.weight.asWeight()} ${stringResource(Weigh.unit)}", 25, color = look.pale)
        }
        Box(Modifier.align(Alignment.TopCenter).padding(top = px(if (inTwo(exercise.name).size > 1) 396 else 372)).height(px(54)).background(lerp(Night, look.accent, 0.55f), CircleShape).padding(horizontal = px(26)), Alignment.Center) {
            Say(stringResource(R.string.exercise_of, at.exercise + 1, workout.exercises.size), 26)
        }
    }
}

/** Corrige lo que se acaba de apuntar, sin salir del descanso. */
@Composable
fun FixScreen(workout: WatchWorkout, look: Look, model: WatchViewModel) {
    val done = workout.lastDone ?: return
    val exercise = workout.last?.let { workout.exercises[it.exercise] } ?: return
    PickScreen(exercise, done.number, done.weight.takeIf { it > 0 }, done.reps, done.counted, false, look, { model.fix(weightSteps = it) }, { model.fix(repSteps = it) }) { model.show(if (workout.restUntil != null) Step.Rest else Step.Set) }
}

/** Los dos números de la serie de ahora, con sus ruedas para el dedo. */
@Composable
fun EditScreen(workout: WatchWorkout, state: WatchUiState, look: Look, model: WatchViewModel) {
    val exercise = workout.exercise ?: return
    val set = workout.set ?: return
    val hasWeight = exercise.measure == WatchMeasure.WEIGHT || set.weight > 0
    PickScreen(
        exercise, set.number, set.weight.takeIf { hasWeight }, set.reps, state.isCounted, hasWeight && state.dialled == Dialled.First, look, { model.turn(Dialled.First, it) }, { model.turn(Dialled.Reps, it) }, model::backToSet
    )
}

@Composable
private fun PickScreen(
    exercise: WatchExercise, number: Int, weight: Double?, reps: Int, isCounted: Boolean, startsWithWeight: Boolean, look: Look, onWeight: (Int) -> Unit, onReps: (Int) -> Unit, onClose: () -> Unit
) = Dial(look, look.deep) {
    val first = rememberWheel(number, exercise.id)
    val second = rememberWheel(number, exercise.id)
    var movesWeight by remember { mutableStateOf(startsWithWeight) }
    val turning = rememberTurning()
    val focus = remember { FocusRequester() }
    TakesBezel(focus)
    Column(
        Modifier.fillMaxSize().padding(top = px(64)).onRotaryScrollEvent { event ->
            val steps = turning.steps(event.verticalScrollPixels)
            if (steps != 0) (if (movesWeight) first else second).turn(steps)
            true
        }.focusRequester(focus).focusable(), horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Name(exercise.name, 28, 17, Modifier.width(px(300)), TextAlign.Center)
        Say(stringResource(R.string.set_of, number, exercise.sets.size), 23, color = look.pale)
        Row(Modifier.padding(top = px(6)), Arrangement.spacedBy(px(8))) {
            if (weight != null) Wheel(
                first, (weight / exercise.step).roundToInt(), 0, { (weight + it * exercise.step).coerceAtLeast(0.0).asWeight() }, stringResource(Weigh.unit), stringResource(R.string.weight), movesWeight, look, 206, { movesWeight = true }, onTurn = onWeight
            )
            Wheel(second, reps, 1, { "${(reps + it).coerceAtLeast(1)}" }, stringResource(R.string.reps), stringResource(R.string.repetitions), !movesWeight, look, 176, { movesWeight = false }, isCounted = isCounted, onTurn = onReps)
        }
    }
    Round(108, Color.White, stringResource(R.string.done), UiIcons.Check, 56, onClose, Modifier.align(Alignment.TopCenter).offset(y = px(330)), tint = Coal)
    Clock(top = 28)
}

/** Los segundos que hay entre un número y el siguiente en lo que va por tiempo. */
const val TimeStep = 5

/** Si el reloj gira por muescas, cada una es un paso; si gira sin saltos, hay que recorrer un trecho. */
@Composable
internal fun rememberTurning(): Turning {
    val context = LocalContext.current
    val smooth = with(LocalDensity.current) { px(48).toPx() }
    return remember {
        val isNotched = context.packageManager.hasSystemFeature("android.hardware.rotaryencoder.lowres")
        Turning(isNotched, if (isNotched) ViewConfiguration.get(context).scaledVerticalScrollFactor else smooth)
    }
}

/** Lo que se lleva contado. Tocar la pantalla para la cuenta, y girar el bisel la corrige: si se coló un gesto que no era una repetición, se quita ahí mismo. */
@Composable
fun CountingScreen(workout: WatchWorkout, reps: Int, look: Look, onStop: () -> Unit, onTurn: (Int) -> Unit) = Dial(look, look.middle) {
    val goal = workout.set?.goal
    val turning = rememberTurning()
    val focus = remember { FocusRequester() }
    val feel = LocalFeel.current
    // Cada repetición se ve además de notarse
    val beat = remember { Animatable(1f) }
    LaunchedEffect(reps) { if (reps > 0) { beat.snapTo(1.09f); beat.animateTo(1f, tween(260, easing = FastOutSlowInEasing)) } }
    TakesBezel(focus)
    Box(Modifier.fillMaxSize().onRotaryScrollEvent { event ->
        turning.steps(event.verticalScrollPixels).let { if (it != 0) { feel?.tick(); onTurn(it) } }
        true
    }.focusRequester(focus).focusable().clickable(onClick = onStop)) {
        val most = goal?.last
        if (most != null && most <= 20) Canvas(Modifier.fillMaxSize()) {
            val part = 360f / most
            val gap = minOf(5f, part * 0.2f)
            repeat(most) { edge(it * part + gap, (it + 1) * part - gap, Color.White.copy(alpha = if (it < reps) 1f else 0.18f), 16f, 226f) }
        }
        Column(Modifier.fillMaxSize().padding(top = px(76)), horizontalAlignment = Alignment.CenterHorizontally) {
            Name(workout.exercise?.name.orEmpty(), 28, 18, Modifier.width(px(300)), TextAlign.Center)
            Big("$reps", 206, Modifier.graphicsLayer { scaleX = beat.value; scaleY = beat.value })
            Say(if (goal != null) stringResource(R.string.counting_of, if (goal.first == goal.last) "${goal.first}" else "${goal.first}-${goal.last}") else stringResource(R.string.counting), 27)
            Say(stringResource(R.string.counting_hint), 23, Modifier.width(px(300)), look.pale, lines = 2)
        }
    }
    Clock(top = 40)
}

/** Una serie por tiempo: el borde se llena hasta lo que se pide y el reloj vibra al llegar. Después sigue contando: lo de más también vale. */
@Composable
fun TimingScreen(workout: WatchWorkout, from: Long, look: Look, onStop: () -> Unit) = Dial(look, look.middle) {
    val goal = workout.set?.seconds ?: 0
    val now = ticking()
    val passed = ((now - from) / 1000f).coerceAtLeast(0f)
    Box(Modifier.fillMaxSize().clickable(onClick = onStop)) {
        if (goal > 0) Canvas(Modifier.fillMaxSize().clearAndSetSemantics { }) {
            edge(0f, 360f, Color.White.copy(alpha = 0.18f), 16f, 226f)
            edge(0f, 360f * (passed / goal).coerceAtMost(1f), Color.White, 16f, 226f)
        }
        Column(Modifier.fillMaxSize().padding(top = px(92)), horizontalAlignment = Alignment.CenterHorizontally) {
            Name(workout.exercise?.name.orEmpty(), 28, 20, Modifier.width(px(320)), TextAlign.Center)
            Big(clock(passed.toLong()), 150, Modifier.padding(top = px(8)))
            if (goal > 0) Say(stringResource(R.string.timing_of, clock(goal.toLong())), 27, Modifier.padding(top = px(8)))
            Say(stringResource(R.string.timing_hint), 24, color = look.pale)
        }
    }
    Clock(top = 40)
}

@Composable
fun EffortScreen(workout: WatchWorkout, look: Look, onEffort: (Int) -> Unit, onSkip: () -> Unit) = Dial(look, look.deep) {
    val now = ticking()
    val left = workout.restLeft(now)
    val skip by rememberUpdatedState(onSkip)
    LaunchedEffect(Unit) { delay(EffortStays); skip() }
    val rests = workout.now != null
    if (rests) RestRing(left, workout.restTotal, look.accent)
    val side = px(88)
    listOf(-80, -40, 0, 40, 80).forEachIndexed { more, angle ->
        val turn = Math.toRadians(angle.toDouble())
        Round(88, StrongVeil, stringResource(R.string.more_reps, if (more == 4) "4+" else "$more"), { onEffort(more) }, Modifier.offset(px(240 + 172 * sin(turn)) - side / 2, px(262 - 172 * cos(turn)) - side / 2)) { Say(if (more == 4) "4+" else "$more", 36) }
    }
    Column(Modifier.align(Alignment.TopCenter).padding(top = px(212)), horizontalAlignment = Alignment.CenterHorizontally) {
        Say(stringResource(R.string.how_many_more), 30, lines = 2)
        if (rests) {
            Say(stringResource(R.string.rest), 24, Modifier.padding(top = px(28)), look.pale)
            Big(clock(left.toLong()), 62)
        } else Say(stringResource(R.string.last_set), 24, Modifier.padding(top = px(28)), look.pale)
    }
}

private const val EffortStays = 12_000L

@Composable
private fun RestRing(left: Int, total: Int, color: Color) = Canvas(Modifier.fillMaxSize().clearAndSetSemantics { }) {
    edge(8f, 352f, Color.White.copy(alpha = 0.18f), 10f)
    edge(8f, 8f + 344f * (left / total.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f), color, 10f)
}

/** El descanso llena la esfera de abajo arriba; ahorrando batería, es un anillo que se vacía. Al acabar, el servicio vibra y se vuelve a la serie. */
@Composable
fun RestScreen(workout: WatchWorkout, look: Look, onMove: (Int) -> Unit, onGo: () -> Unit, onFix: () -> Unit) = Dial(look, look.middle) {
    val now = ticking()
    val until = workout.restUntil
    val left = workout.restLeft(now)
    val full = if (until == null) 1f else 1f - ((until - (workout.pausedAt ?: now)) / (workout.restTotal.coerceAtLeast(1) * 1000f)).coerceIn(0f, 1f)
    if (LocalSaver.current) RestRing(left, workout.restTotal, look.accent)
    else Canvas(Modifier.fillMaxSize()) { drawRect(look.accent, Offset(0f, size.height * (1 - full)), Size(size.width, size.height * full)) }
    val list = rememberLazyListState()
    // La barra iría justo encima del anillo: hasta que no se baja, no sale
    val saves = LocalSaver.current
    Rolling(list, top = 0, hasBar = { !saves || list.canScrollBackward }) {
        item {
            Column(Modifier.fillMaxWidth().height(px(462)).padding(top = px(68)), horizontalAlignment = Alignment.CenterHorizontally) {
                val made = workout.lastDone?.takeIf { it.reps > 0 }
                if (made == null) Say(stringResource(R.string.resting), 28, Modifier.height(px(48))) else {
                    val feel = LocalFeel.current
                    val said = if (made.weight > 0) "${made.weight.asWeight()} ${stringResource(Weigh.unit)} × ${made.reps}" else "${made.reps} ${stringResource(R.string.reps)}"
                    val label = stringResource(R.string.fix_last, said)
                    Row(
                        Modifier.height(px(50)).plate(look.deep, CircleShape).clickable(role = Role.Button) { feel?.tap(); onFix() }.semantics { contentDescription = label }.padding(start = px(22), end = px(18)),
                        Arrangement.spacedBy(px(9)), Alignment.CenterVertically
                    ) {
                        Say(said, 25, Modifier.clearAndSetSemantics { })
                        Glyph(UiIcons.Edit, 24, look.pale)
                    }
                }
                Big(clock(left.toLong()), 138)
                val next = workout.set
                val exercise = workout.exercise
                if (next != null && exercise != null) {
                    val reps = next.asked ?: next.reps.takeIf { it > 0 }?.toString()
                    // Si cambia el ejercicio, lo primero es saber cuál viene
                    val what = when {
                        workout.now?.exercise != workout.last?.exercise -> exercise.name
                        next.weight > 0 -> "${next.weight.asWeight()} ${stringResource(Weigh.unit)} × ${reps ?: "-"}"
                        reps != null -> "$reps ${stringResource(R.string.reps)}"
                        else -> clock((next.seconds ?: 0).toLong())
                    }
                    Say(stringResource(R.string.next_set, what), if (what.length > 18) 24 else 27, Modifier.width(px(400)))
                }
                Row(Modifier.padding(top = px(14)), Arrangement.spacedBy(px(16)), Alignment.CenterVertically) {
                    Round(80, look.deep, stringResource(R.string.less_rest), { onMove(-15) }) { Say("−15", 27) }
                    Round(104, Color.White, stringResource(R.string.go_on), UiIcons.Skip, 48, onGo, tint = Coal)
                    Round(80, look.deep, stringResource(R.string.more_rest), { onMove(15) }) { Say("+15", 27) }
                }
            }
        }
        item {
            Card {
                Say(stringResource(R.string.up_next), 25, Modifier.rolls().fillMaxWidth(), align = TextAlign.Start)
                workout.upcoming.take(4).forEachIndexed { index, (at, sets) ->
                    val exercise = workout.exercises[at]
                    val weight = exercise.sets.lastOrNull()?.weight?.takeIf { it > 0 }
                    CardLine(
                        exercise.figure, exercise.name,
                        if (index == 0 && workout.doneOf(at) > 0) pluralStringResource(R.plurals.sets_more, sets, sets) else if (weight != null) "$sets × ${weight.asWeight()} ${stringResource(Weigh.unit)}" else pluralStringResource(R.plurals.sets, sets, sets)
                    )
                }
            }
        }
        item {
            Card {
                Say(stringResource(R.string.so_far), 25, Modifier.rolls().fillMaxWidth(), align = TextAlign.Start)
                Row(Modifier.rolls().fillMaxWidth().padding(top = px(4)), Arrangement.SpaceEvenly) {
                    if (workout.kilos() > 0) Fact(grouped(workout.kilos()), stringResource(Weigh.word))
                    Fact("${workout.setsDone}", stringResource(R.string.of_sets, workout.exercises.sumOf { it.sets.size }))
                    Fact("${workout.seconds(now) / 60}", stringResource(R.string.minutes_word))
                }
            }
        }
    }
    Clock(top = 30, with = list)
}

@Composable
fun ControlsScreen(workout: WatchWorkout, state: WatchUiState, look: Look, model: WatchViewModel) = Dial(look, look.deep) {
    val now = ticking()
    val list = rememberLazyListState()
    val total = workout.exercises.sumOf { it.sets.size }.coerceAtLeast(1)
    // El aro es de la esfera, no de la lista: así queda en el borde y no pisa los botones
    Canvas(Modifier.fillMaxSize().graphicsLayer { alpha = if (list.firstVisibleItemIndex > 0) 0f else (1f - list.firstVisibleItemScrollOffset / (size.height * 0.16f)).coerceIn(0f, 1f) }.clearAndSetSemantics { }) {
        edge(0f, 360f, Color.White.copy(alpha = 0.16f), 8f, 232f)
        if (workout.setsDone > 0) edge(0f, 360f * workout.setsDone / total, look.pale, 8f, 232f)
    }
    Rolling(list, top = 0, hasBar = { list.firstVisibleItemIndex > 0 || list.firstVisibleItemScrollOffset > 6 }) {
        item {
            Box(Modifier.fillMaxWidth().height(px(462))) {
                Column(Modifier.fillMaxWidth().padding(top = px(46)), horizontalAlignment = Alignment.CenterHorizontally) {
                    Name(workout.name, 28, 16, Modifier.width(px(280)), TextAlign.Center, look.pale)
                    Big(clock(workout.seconds(now)), 74)
                }
                Row(Modifier.align(Alignment.TopCenter).padding(top = px(164)), Arrangement.spacedBy(px(16)), Alignment.CenterVertically) {
                    Side(stringResource(R.string.next_exercise), UiIcons.NextExercise, model::skip)
                    Round(158, if (workout.isPaused) Good else Color.White, if (workout.isPaused) stringResource(R.string.resume) else stringResource(R.string.pause), if (workout.isPaused) UiIcons.Play else UiIcons.Pause, 74, model::pause, tint = if (workout.isPaused) Color.White else look.accent)
                    Side(stringResource(R.string.list_word), UiIcons.Menu) { model.show(Step.Exercises) }
                }
                HoldPill(stringResource(R.string.finish), UiIcons.Check, Stop, StopFull, 212, 76, model::finishHeld, Modifier.align(Alignment.TopCenter).padding(top = px(342)))
            }
        }
        if (workout.last != null) item {
            RollingPill(stringResource(R.string.undo), stringResource(R.string.undo_detail), Veil, null, model::undo, plate = StrongVeil, lead = { Glyph(UiIcons.Undo, 38) })
        }
        item { RollingPill(stringResource(R.string.settings), stringResource(R.string.settings_detail), Veil, null, { model.tune(true) }, plate = StrongVeil, lead = { Glyph(UiIcons.Settings, 38) }) }
    }
    Clock(top = 18, with = list)
}

@Composable
private fun Side(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) = Column(Modifier.width(px(100)).padding(top = px(30)), horizontalAlignment = Alignment.CenterHorizontally) {
    Round(96, StrongVeil, label, icon, 44, onClick)
    Say(label, if (label.length > 8) 20 else 23, Modifier.padding(top = px(4)).clearAndSetSemantics { })
}

@Composable
private fun Control(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, onClick: () -> Unit) =
    Column(Modifier.width(px(150)), Arrangement.spacedBy(px(5)), Alignment.CenterHorizontally) {
        Round(116, color, label, icon, 52, onClick)
        Say(label, if (label.length > 11) 22 else 26, Modifier.clearAndSetSemantics { }, lines = if (label.length > 11) 2 else 1)
    }

@Composable
fun ExercisesScreen(workout: WatchWorkout, look: Look, onPick: (Int) -> Unit, onAdd: () -> Unit, onMore: () -> Unit) = Dial(look, Color.Black) {
    val here = workout.now?.exercise ?: 0
    val list = rememberLazyListState(here)
    Rolling(list) {
        item { Say(stringResource(R.string.done_of, workout.name, workout.setsDone, workout.exercises.sumOf { it.sets.size }), 27, Modifier.rolls().width(px(350))) }
        exercisePills(workout, Slate, look, onPick)
        workout.growing?.let { index ->
            item { RollingPill(stringResource(R.string.one_more_set), workout.exercises[index].name, Veil, null, onMore, plate = StrongVeil, lead = { Glyph(UiIcons.Repeat, 38) }) }
        }
        item { RollingPill(stringResource(R.string.add_exercise), stringResource(R.string.add_exercise_detail), Veil, null, onAdd, plate = StrongVeil, lead = { Glyph(UiIcons.Plus, 38) }) }
    }
    Clock(with = list)
}

@Composable
fun LeavingScreen(workout: WatchWorkout, look: Look, onFinish: () -> Unit, onStay: () -> Unit, onAdd: () -> Unit, onMore: () -> Unit) = Dial(look, look.deep) {
    val left = workout.exercises.sumOf { it.sets.size } - workout.setsDone
    if (left == 0) return@Dial AllDone(workout, look, onFinish, onAdd, onMore)
    Column(Modifier.fillMaxSize().padding(top = px(104)), horizontalAlignment = Alignment.CenterHorizontally) {
        Say(stringResource(R.string.leave_title), 34, Modifier.width(px(380)))
        Say(
            when {
                workout.setsDone == 0 -> stringResource(R.string.leave_empty)
                else -> pluralStringResource(R.plurals.leave_message, left, left)
            }, 26, Modifier.width(px(360)).padding(top = px(6)), look.pale, lines = 2
        )
        Row(Modifier.padding(top = px(34)), Arrangement.spacedBy(px(26))) {
            Control(stringResource(R.string.keep_going), UiIcons.Play, StrongVeil, onStay)
            Control(stringResource(if (workout.setsDone == 0) R.string.leave_now else R.string.finish), UiIcons.Check, Stop, onFinish)
        }
    }
    Clock()
}

/** Todas las series hechas: el anillo se cierra y queda terminar; a los lados, por si se quiere seguir, otra serie u otro ejercicio. */
@Composable
private fun BoxScope.AllDone(workout: WatchWorkout, look: Look, onFinish: () -> Unit, onAdd: () -> Unit, onMore: () -> Unit) {
    val closed = remember { Animatable(0f) }
    LaunchedEffect(Unit) { closed.animateTo(1f, tween(900, easing = FastOutSlowInEasing)) }
    Canvas(Modifier.fillMaxSize().clearAndSetSemantics { }) { edge(0f, 360f * closed.value, look.accent, 12f) }
    Column(Modifier.fillMaxSize().padding(top = px(78)), horizontalAlignment = Alignment.CenterHorizontally) {
        Name(stringResource(R.string.workout_done, workout.name), 30, 18, Modifier.width(px(350)), TextAlign.Center)
        val kilos = workout.kilos()
        Big(if (kilos > 0) grouped(kilos) else clock(remember { workout.seconds(System.currentTimeMillis()) }), 112, Modifier.padding(top = px(6)))
        Say(pluralStringResource(if (kilos <= 0) R.plurals.sets else if (Weigh.inPounds) R.plurals.pounds_in_sets else R.plurals.kilos_in_sets, workout.setsDone, workout.setsDone), 26, color = look.pale)
        Row(Modifier.offset(y = px(18)), Arrangement.spacedBy(px(16)), Alignment.CenterVertically) {
            Round(78, StrongVeil, stringResource(R.string.one_more_set), UiIcons.Repeat, 36, onMore)
            Round(115, Good, stringResource(R.string.finish), UiIcons.Check, 62, onFinish, touch = Feel::done)
            Round(78, StrongVeil, stringResource(R.string.add_exercise), UiIcons.Plus, 36, onAdd)
        }
    }
    Clock()
}

@Composable
fun PlatesScreen(workout: WatchWorkout, plan: WatchPlan?, look: Look, onClose: () -> Unit) = Dial(look, look.deep) {
    val exercise = workout.exercise
    val weight = workout.set?.weight ?: 0.0
    val side = platesFor(weight, exercise?.bar ?: 20.0, plan?.plates ?: DefaultPlates)
    Box(Modifier.fillMaxSize().clickable(onClick = onClose)) {
        Canvas(Modifier.fillMaxSize().clearAndSetSemantics { }) { barbell(side.plates) }
        Column(Modifier.fillMaxSize().padding(top = px(288)), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(horizontalArrangement = Arrangement.spacedBy(px(8)), verticalAlignment = Alignment.CenterVertically) {
                Big(weight.asWeight(), 74)
                Say(stringResource(Weigh.unit), 27, Modifier.padding(top = px(24)))
            }
            val kinds = side.plates.groupingBy { it }.eachCount().toList().sortedByDescending { it.first }
            when {
                kinds.isEmpty() -> Say(stringResource(R.string.empty_bar), 26, Modifier.width(px(340)))
                kinds.size > 3 -> Say(side.plates.joinToString(" + ") { it.asWeight() }, 25, Modifier.width(px(340)).padding(vertical = px(6)))
                else -> Row(horizontalArrangement = Arrangement.spacedBy(px(6))) {
                    kinds.forEach { (kilos, many) ->
                        Row(Modifier.height(px(44)).background(Veil, CircleShape).padding(start = px(10), end = px(14)), Arrangement.spacedBy(px(7)), Alignment.CenterVertically) {
                            Box(Modifier.size(px(19)).background(plateLook(kilos).first, CircleShape))
                            Say("$many × ${kilos.asWeight()}", 21)
                        }
                    }
                }
            }
            if (side.missing > 0) Say(stringResource(R.string.plate_missing, side.missing.asWeight()), 22, Modifier.padding(top = px(4)), Gold)
            else if (side.plates.isNotEmpty()) Say(stringResource(R.string.per_side, side.plates.sum().asWeight()), 23, Modifier.padding(top = px(4)), look.pale)
        }
    }
    Clock(top = 28)
}

private val Steel = listOf(Color(0xFFF2F3F6), Color(0xFFB9BCC5), Color(0xFF7B7E88), Color(0xFF4C4E57))

private fun plateLook(kilos: Double): Triple<Color, Float, Float> = when {
    kilos >= 25 -> Triple(Color(0xFFD2302F), 206f, 38f)
    kilos >= 20 -> Triple(Color(0xFF1F6FD6), 206f, 36f)
    kilos >= 15 -> Triple(Color(0xFFE9B320), 182f, 33f)
    kilos >= 10 -> Triple(Color(0xFF2E9E4F), 150f, 32f)
    kilos >= 5 -> Triple(Color(0xFFEDEEF1), 112f, 30f)
    kilos >= 2.5 -> Triple(Color(0xFF4A4B51), 98f, 28f)
    else -> Triple(Color(0xFFA3A6AE), 82f, 24f)
}

/** La punta de la barra con sus discos de canto: luz arriba, sombra abajo y las dos llantas. Si son muchos, se estrechan. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.barbell(plates: List<Double>) {
    val unit = size.minDimension / 480f
    val middle = 182f * unit
    fun steel(left: Float, width: Float, height: Float, round: Float) = drawRoundRect(
        Brush.verticalGradient(Steel, middle - height * unit / 2, middle + height * unit / 2), Offset(left * unit, middle - height * unit / 2), Size(width * unit, height * unit), androidx.compose.ui.geometry.CornerRadius(round * unit)
    )
    steel(-20f, 196f, 17f, 0f)
    steel(185f, 245f, 31f, 9f)
    steel(168f, 17f, 63f, 7f)
    val fit = minOf(1f, 215f / plates.sumOf { (plateLook(it).third + 4f).toDouble() }.toFloat().coerceAtLeast(1f))
    var left = 189f
    plates.forEach { kilos ->
        val (color, tall, thick) = plateLook(kilos)
        val width = thick * fit
        val at = Offset(left * unit, middle - tall * unit / 2)
        val box = Size(width * unit, tall * unit)
        val corner = androidx.compose.ui.geometry.CornerRadius(minOf(9f, width * 0.3f) * unit)
        drawRoundRect(color, at, box, corner)
        drawRoundRect(Brush.verticalGradient(0f to Color.White.copy(alpha = 0.42f), 0.16f to Color.White.copy(alpha = 0.1f), 0.46f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.38f), startY = at.y, endY = at.y + box.height), at, box, corner)
        drawRoundRect(Brush.horizontalGradient(0f to Color.Black.copy(alpha = 0.42f), 0.16f to Color.White.copy(alpha = 0.2f), 0.34f to Color.Transparent, 0.66f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.42f), startX = at.x, endX = at.x + box.width), at, box, corner)
        left += width + 4f * fit
    }
}

/** Lo hecho, con todo lo que el reloj sabe. Los récords y la semana los echa la cuenta el teléfono, que tiene el historial. */
@Composable
fun SummaryScreen(done: DoneOnWatch, state: WatchUiState, look: Look, onClose: () -> Unit) = Dial(look, look.accent) {
    val list = rememberLazyListState()
    Rolling(list, top = 0) {
        item {
            val routine = state.plan?.routines?.find { it.id == done.routineId }
            val exercises = done.sets.map { it.exerciseId }.distinct().size
            Box(Modifier.fillMaxWidth().height(px(462))) {
                routine?.let { RoutineBody(it, look, left = 212, wide = 400) }
                Column(Modifier.padding(start = px(58), top = px(84))) {
                    Say(stringResource(R.string.workout_done, done.name), 27, Modifier.width(px(270)), align = TextAlign.Start)
                    if (done.kilos > 0) {
                        Big(grouped(done.kilos), if (done.kilos >= 9_999.5) 82 else 100)
                        Say(stringResource(Weigh.word), 27)
                        val more = done.kilos - (routine?.lastKilos ?: 0.0)
                        // Quien lo dejó antes ya lo sabe: la resta solo se dice si lo hizo entero
                        val isWhole = done.sets.size >= (state.finishedFrom?.exercises?.sumOf { it.sets.size } ?: 0)
                        if ((routine?.lastKilos ?: 0.0) > 0 && (more > 0 || isWhole)) Box(Modifier.padding(top = px(10)).height(px(46)).background(Color.White, CircleShape).padding(horizontal = px(18)), Alignment.Center) {
                            Say(stringResource(R.string.than_last, (if (more >= 0) "+" else "−") + grouped(kotlin.math.abs(more))), 22, color = Coal)
                        }
                    } else {
                        Big("${done.sets.size}", 100)
                        Say(pluralStringResource(R.plurals.sets_word, done.sets.size), 27)
                    }
                }
                Row(Modifier.align(Alignment.TopCenter).padding(top = px(350)), Arrangement.spacedBy(px(26))) {
                    Fact("${done.seconds / 60}", stringResource(R.string.minutes_word))
                    if (done.kilos > 0) Fact("${done.sets.size}", pluralStringResource(R.plurals.sets_word, done.sets.size))
                    if (done.averagePulse > 0) Fact("${done.averagePulse}", stringResource(R.string.beats)) else Fact("$exercises", pluralStringResource(R.plurals.exercises_word, exercises))
                }
            }
        }
        HeavyThing.of(done.kilos)?.let { (thing, count) ->
            item {
                Card {
                    Row(Modifier.rolls().fillMaxWidth(), Arrangement.spacedBy(px(16)), Alignment.CenterVertically) {
                        Box(Modifier.size(px(72)).background(StrongVeil, CircleShape), Alignment.Center) { Glyph(thing.glyph, 42) }
                        Say(thing.said(count), 28, Modifier.weight(1f), lines = 2, align = TextAlign.Start)
                    }
                }
            }
        }
        if (done.averagePulse > 0) item { PulseCard(done.averagePulse, done.topPulse, done.zones, done.calories, done.line.since(done.startedAt)) }
        item {
            Card {
                Say(stringResource(R.string.what_you_did), 25, Modifier.rolls().fillMaxWidth(), align = TextAlign.Start)
                done.sets.groupBy { it.exerciseId }.forEach { (id, sets) ->
                    val exercise = state.finishedFrom?.exercises?.find { it.id == id }
                    val best = sets.maxByOrNull { it.weight }
                    CardLine(
                        exercise?.figure ?: "PressFlatBb", exercise?.name.orEmpty(),
                        if ((best?.weight ?: 0.0) > 0) "${sets.size} × ${best!!.weight.asWeight()} ${stringResource(Weigh.unit)}" else pluralStringResource(R.plurals.sets, sets.size, sets.size),
                        trail = if (sets.any { it.counted }) ({ Glyph(UiIcons.Watch, 30, look.pale) }) else null
                    )
                }
            }
        }
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(px(10))) {
                Round(104, Color.White, stringResource(R.string.done), UiIcons.Check, 54, onClose, tint = Coal)
                Say(stringResource(if (state.isDelivered) R.string.on_the_phone else R.string.waiting_phone), 23, Modifier.width(px(330)), lines = 2)
            }
        }
    }
    Clock(with = list)
}

/** «6 240» */
internal fun grouped(kilos: Double): String = Weigh.shown(kilos).roundToInt().toString().reversed().chunked(3).joinToString(" ").reversed()

@Composable
internal fun Fact(value: String, unit: String) = Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Big(value, 46)
    Say(unit, 21)
}

/**
 * Con la muñeca abajo: lo justo, en gris y sin fondos, que la pantalla sigue encendida. Del descanso se dice a qué hora acaba, que cambia una vez por minuto. Mientras se hace la serie manda la
 * cuenta, lo más grande que cabe, con la meta en el borde: es lo que se mira de reojo con la mancuerna en la mano.
 */
@Composable
fun AmbientScreen(workout: WatchWorkout, state: WatchUiState, look: Look) = Dial(look, Color.Black) {
    val grey = Color(0xFFB4B4BC)
    val bright = Color(0xFFE4E4E8)
    val until = workout.restUntil
    val at = workout.now
    val set = workout.set
    // Al parar se queda lo contado, hasta que se dé la serie por hecha
    val isCounting = state.step == Step.Counting || state.isCounted
    val reps = if (state.step == Step.Counting) state.reps else if (state.isCounted) set?.reps else state.maybe.takeIf { state.isListening && it > 0 }
    val goal = set?.goal?.last
    if (until == null && (reps != null || state.isListening) && set != null) {
        if (goal != null && goal <= 20) Canvas(Modifier.fillMaxSize().clearAndSetSemantics { }) {
            val part = 360f / goal
            val gap = minOf(5f, part * 0.2f)
            repeat(goal) { edge(it * part + gap, (it + 1) * part - gap, Color.White.copy(alpha = if (it < (reps ?: 0)) 0.85f else 0.24f), if (it < (reps ?: 0)) 9f else 4f) }
        }
        Column(Modifier.fillMaxSize().padding(top = px(74)), horizontalAlignment = Alignment.CenterHorizontally) {
            Name(workout.exercise?.name.orEmpty(), 26, 20, Modifier.width(px(320)), TextAlign.Center, grey)
            // Aún sin estar seguro se ve igual, más apagado
            Big("${reps ?: 0}", 230, color = if (isCounting) bright else grey.copy(alpha = 0.62f))
            Say(if (goal != null) stringResource(R.string.counting_of, set.asked ?: "$goal") else stringResource(R.string.reps), 27, color = grey)
            if (set.weight > 0) Say("${set.weight.asWeight()} ${stringResource(Weigh.unit)}", 25, color = grey)
        }
        return@Dial Clock(top = 34)
    }
    if (at != null) Canvas(Modifier.fillMaxSize().clearAndSetSemantics { }) {
        val sets = workout.exercises[at.exercise].sets.size
        val part = 360f / sets
        val gap = if (sets == 1) 0f else minOf(5f, part * 0.18f)
        repeat(sets) { edge(it * part + gap, (it + 1) * part - gap, Color.White.copy(alpha = if (it < at.set) 0.8f else 0.3f), 4f) }
    }
    Column(Modifier.fillMaxSize().padding(top = px(76)), horizontalAlignment = Alignment.CenterHorizontally) {
        Name(workout.exercise?.name ?: workout.name, 30, 19, Modifier.width(px(330)), TextAlign.Center, grey)
        when {
            until != null -> {
                Big(hourOf(until), 124, Modifier.padding(top = px(18)), bright)
                Say(stringResource(R.string.rest_until), 30, Modifier.padding(top = px(6)), grey)
            }
            set != null && set.weight > 0 -> {
                Big(set.weight.asWeight(), 130, Modifier.padding(top = px(18)), bright)
                Say("${stringResource(Weigh.unit)} × ${set.asked ?: set.reps}", 34, color = grey)
            }
            set != null -> Big(set.asked ?: if (set.reps > 0) "${set.reps}" else clock((set.seconds ?: 0).toLong()), 130, Modifier.padding(top = px(18)), bright)
        }
        if (at != null) Say(stringResource(R.string.set_of, at.set + 1, workout.exercises[at.exercise].sets.size), 27, Modifier.padding(top = px(6)), grey)
        workout.pulse.fresh(System.currentTimeMillis()).takeIf { it > 0 }?.let { Say("$it ${stringResource(R.string.beats)}", 25, color = grey) }
    }
    Clock()
}
