package com.schwarckstudio.lionfitness.wear.ui

import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.rotary.onRotaryScrollEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.watch.DefaultPlates
import com.schwarckstudio.lionfitness.watch.DoneOnWatch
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

private fun clock(seconds: Long): String = if (seconds >= 3600) "%d:%02d:%02d".format(seconds / 3600, seconds / 60 % 60, seconds % 60) else "%d:%02d".format(seconds / 60, seconds % 60)

@Composable
fun SetScreen(workout: WatchWorkout, state: WatchUiState, look: Look, model: WatchViewModel) = Dial(look, look.deep) {
    val exercise = workout.exercise ?: return@Dial
    val set = workout.set ?: return@Dial
    val at = workout.now ?: return@Dial
    val isTimed = exercise.measure == WatchMeasure.TIME || exercise.measure == WatchMeasure.DISTANCE
    val focus = remember { FocusRequester() }
    val turned = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) { focus.requestFocus() }
    SetsRing(exercise.sets.size, workout.doneOf(at.exercise))
    Column(
        Modifier.fillMaxSize().padding(top = px(62)).onRotaryScrollEvent { event ->
            turned.floatValue += event.verticalScrollPixels
            val steps = (turned.floatValue / Notch).toInt()
            if (steps != 0) {
                turned.floatValue -= steps * Notch
                if (isTimed) model.turnTime(steps) else model.turn(state.dialled, steps)
            }
            true
        }.focusRequester(focus).focusable(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Say(exercise.name, 31, Modifier.width(px(330)))
        Say(if (set.type == WatchSet.WARMUP) stringResource(R.string.warmup) else stringResource(R.string.set_of, at.set + 1, exercise.sets.size), 24, color = look.pale)
        Row(Modifier.padding(top = px(8)), Arrangement.spacedBy(px(8))) {
            if (isTimed) {
                val seconds = set.seconds ?: 0
                Wheel("${(seconds - 5).coerceAtLeast(0)}", clock(seconds.toLong()), "${seconds + 5}", "", stringResource(R.string.time), true, look, 240, {}, onTurn = model::turnTime)
            } else {
                if (exercise.measure == WatchMeasure.WEIGHT || set.weight > 0) Wheel(
                    (set.weight - exercise.step).coerceAtLeast(0.0).short(), set.weight.short(), (set.weight + exercise.step).short(), stringResource(R.string.kilos), stringResource(R.string.weight),
                    state.dialled == Dialled.First, look, 206, { model.dial(Dialled.First) }) { model.turn(Dialled.First, it) }
                Wheel(
                    "${(set.reps - 1).coerceAtLeast(0)}", "${set.reps}", "${set.reps + 1}", stringResource(R.string.reps), stringResource(R.string.repetitions), state.dialled == Dialled.Reps || exercise.measure == WatchMeasure.BODYWEIGHT && set.weight <= 0,
                    look, 176, { model.dial(Dialled.Reps) }, isCounted = state.isCounted) { model.turn(Dialled.Reps, it) }
            }
        }
    }
    Row(Modifier.align(Alignment.TopCenter).padding(top = px(322)), Arrangement.spacedBy(px(16)), Alignment.CenterVertically) {
        if (exercise.bar != null) Round(74, StrongVeil, stringResource(R.string.plates), UiIcons.Plates, 38, { model.show(Step.Plates) })
        else Round(74, StrongVeil, stringResource(R.string.pause), UiIcons.Pause, 34, { model.show(Step.Controls) })
        Round(115, Good, stringResource(R.string.complete_set), UiIcons.Check, 62, model::complete)
        Round(74, StrongVeil, stringResource(R.string.whole_workout), UiIcons.Menu, 34, { model.show(Step.Exercises) })
    }
    Clock(top = 28)
}

/** Lo que hay que girar para pasar de un número al siguiente: un paso del bisel. */
private const val Notch = 48f

/** Un número que rueda, como en el teléfono: el de antes y el de después se ven apagados. El que está en color es el que mueve el bisel. */
@Composable
private fun Wheel(
    before: String, now: String, after: String, unit: String, label: String, isDialled: Boolean, look: Look, width: Int, onDial: () -> Unit, isCounted: Boolean = false, onTurn: (Int) -> Unit
) {
    val turn by rememberUpdatedState(onTurn)
    val dragged = remember { mutableFloatStateOf(0f) }
    val said = "$label, $now $unit" + if (isCounted) ", ${stringResource(R.string.counted)}" else ""
    Column(
        Modifier.width(px(width)).pointerInput(Unit) {
            detectVerticalDragGestures(onDragEnd = { dragged.floatValue = 0f }) { change, by ->
                change.consume()
                dragged.floatValue -= by
                val steps = (dragged.floatValue / DragStep).toInt()
                if (steps != 0) {
                    dragged.floatValue -= steps * DragStep
                    turn(steps)
                }
            }
        }.semantics {
            contentDescription = said
            // Con TalkBack se cambia deslizando arriba y abajo
            progressBarRangeInfo = ProgressBarRangeInfo(0.5f, 0f..1f, 0)
            setProgress { target -> turn(if (target > 0.5f) 1 else -1); true }
        },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Big(before, 32, Modifier.clearAndSetSemantics { }.clickable { turn(-1) }.fillMaxWidth(), look.pale.copy(alpha = 0.7f))
        Row(
            Modifier.fillMaxWidth().height(px(98)).clip(CircleShape).background(if (isDialled) look.accent else Veil).clickable(onClick = onDial).clearAndSetSemantics { },
            Arrangement.spacedBy(px(7), Alignment.CenterHorizontally), Alignment.CenterVertically
        ) {
            Big(now, if (now.length > 5) 58 else 74)
            if (isCounted) Glyph(UiIcons.Watch, 34) else if (unit.isNotEmpty()) Say(unit, 23, Modifier.padding(top = px(26)))
        }
        Big(after, 32, Modifier.clearAndSetSemantics { }.clickable { turn(1) }.fillMaxWidth(), look.pale.copy(alpha = 0.7f))
    }
}

private const val DragStep = 34f

@Composable
fun CountingScreen(workout: WatchWorkout, reps: Int, look: Look, onStop: () -> Unit) = Dial(look, look.middle) {
    val goal = workout.set?.asked?.substringAfterLast('-')?.trim()?.toIntOrNull() ?: workout.set?.reps?.takeIf { it > 0 }
    Box(Modifier.fillMaxSize().clickable(onClick = onStop)) {
        if (goal != null && goal <= 20) Canvas(Modifier.fillMaxSize()) {
            val part = 360f / goal
            val gap = minOf(5f, part * 0.2f)
            repeat(goal) { edge(it * part + gap, (it + 1) * part - gap, Color.White.copy(alpha = if (it < reps) 1f else 0.18f), 16f, 226f) }
        }
        Column(Modifier.fillMaxSize().padding(top = px(76)), horizontalAlignment = Alignment.CenterHorizontally) {
            Say(workout.exercise?.name.orEmpty(), 28, Modifier.width(px(320)))
            Big("$reps", 214)
            Say(if (goal != null) stringResource(R.string.counting_of, workout.set?.asked ?: "$goal") else stringResource(R.string.counting), 27)
            Say(stringResource(R.string.counting_hint), 24, color = look.pale)
        }
    }
    Clock(top = 40)
}

@Composable
fun EffortScreen(workout: WatchWorkout, look: Look, onEffort: (Int) -> Unit, onSkip: () -> Unit, onOver: () -> Unit) = Dial(look, look.deep) {
    val now = ticking()
    val left = workout.restLeft(now)
    val skip by rememberUpdatedState(onSkip)
    LaunchedEffect(Unit) { delay(EffortStays); skip() }
    LaunchedEffect(left == 0) { if (left == 0) onOver() }
    RestRing(left, workout.restTotal, look.accent.takeIf { it != look.deep } ?: Color.White)
    val side = px(88)
    listOf(-80, -40, 0, 40, 80).forEachIndexed { more, angle ->
        val turn = Math.toRadians(angle.toDouble())
        Round(88, StrongVeil, stringResource(R.string.more_reps, if (more == 4) "4+" else "$more"), { onEffort(more) }, Modifier.offset(px(240 + 172 * sin(turn)) - side / 2, px(262 - 172 * cos(turn)) - side / 2)) { Say(if (more == 4) "4+" else "$more", 36) }
    }
    Column(Modifier.align(Alignment.TopCenter).padding(top = px(212)), horizontalAlignment = Alignment.CenterHorizontally) {
        Say(stringResource(R.string.how_many_more), 30, lines = 2)
        Say(stringResource(R.string.rest), 24, Modifier.padding(top = px(28)), look.pale)
        Big(clock(left.toLong()), 62)
    }
}

private const val EffortStays = 12_000L

@Composable
private fun RestRing(left: Int, total: Int, color: Color) = Canvas(Modifier.fillMaxSize().clearAndSetSemantics { }) {
    edge(8f, 352f, Color.White.copy(alpha = 0.18f), 10f)
    edge(8f, 8f + 344f * (left / total.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f), color, 10f)
}

/** El descanso llena la esfera de abajo arriba. Llena, vibra y se sigue. */
@Composable
fun RestScreen(workout: WatchWorkout, look: Look, onMove: (Int) -> Unit, onGo: () -> Unit) = Dial(look, look.middle) {
    val now = ticking()
    val until = workout.restUntil
    val left = workout.restLeft(now)
    val vibrator = LocalContext.current.getSystemService(Vibrator::class.java)
    LaunchedEffect(left == 0) {
        if (left == 0 && until != null) {
            vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 180, 90, 180, 90, 320), -1))
            onGo()
        }
    }
    val full = if (until == null) 1f else 1f - ((until - now) / (workout.restTotal.coerceAtLeast(1) * 1000f)).coerceIn(0f, 1f)
    Canvas(Modifier.fillMaxSize()) { drawRect(look.accent, Offset(0f, size.height * (1 - full)), Size(size.width, size.height * full)) }
    Column(Modifier.fillMaxSize().padding(top = px(68)), horizontalAlignment = Alignment.CenterHorizontally) {
        Say(stringResource(R.string.resting), 28)
        Big(clock(left.toLong()), 146)
        val next = workout.set
        val exercise = workout.exercise
        if (next != null && exercise != null) Say(stringResource(R.string.next_set, if (next.weight > 0) "${next.weight.short()} ${stringResource(R.string.kilos)} × ${next.asked ?: next.reps}" else exercise.name), 27, Modifier.width(px(390)).padding(top = px(4)))
        Row(Modifier.padding(top = px(16)), Arrangement.spacedBy(px(16)), Alignment.CenterVertically) {
            Round(80, look.deep, stringResource(R.string.less_rest), { onMove(-15) }) { Say("−15", 27) }
            Round(104, Color.White, stringResource(R.string.go_on), UiIcons.Skip, 48, onGo, tint = Coal)
            Round(80, look.deep, stringResource(R.string.more_rest), { onMove(15) }) { Say("+15", 27) }
        }
    }
    Clock(top = 30)
}

@Composable
fun ControlsScreen(workout: WatchWorkout, state: WatchUiState, look: Look, model: WatchViewModel) = Dial(look, look.deep) {
    val now = ticking()
    Rolling(top = 74) {
        item { Say(workout.name, 28, Modifier.width(px(330)), look.pale) }
        item {
            Column(Modifier.height(px(330)), Arrangement.spacedBy(px(14))) {
                Row(horizontalArrangement = Arrangement.spacedBy(px(22))) {
                    Control(if (workout.isPaused) stringResource(R.string.resume) else stringResource(R.string.pause), if (workout.isPaused) UiIcons.Play else UiIcons.Pause, StrongVeil, model::pause)
                    Control(stringResource(R.string.skip), UiIcons.Skip, StrongVeil, model::skip)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(px(22))) {
                    Control(stringResource(R.string.finish), UiIcons.Check, Stop) { model.show(Step.Leaving) }
                    Control(stringResource(R.string.whole_workout), UiIcons.Menu, StrongVeil) { model.show(Step.Exercises) }
                }
            }
        }
        if (workout.last != null) item {
            RollingPill(stringResource(R.string.undo), stringResource(R.string.undo_detail), Veil, null, model::undo, plate = StrongVeil, lead = { Glyph(UiIcons.Undo, 38) })
        }
        item {
            RollingPill(
                stringResource(R.string.count_reps), stringResource(R.string.count_reps_detail) + ": " + stringResource(if (state.countsReps) R.string.on else R.string.off), if (state.countsReps) look.accent else Veil, null,
                { model.countReps(!state.countsReps) }, plate = StrongVeil, lead = { Glyph(UiIcons.Watch, 38) }
            )
        }
    }
    Clock(clock(workout.seconds(now)), 30)
}

@Composable
private fun Control(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, onClick: () -> Unit) =
    Column(Modifier.width(px(150)), Arrangement.spacedBy(px(4)), Alignment.CenterHorizontally) {
        Round(96, color, label, icon, 46, onClick)
        Say(label, 23, Modifier.clearAndSetSemantics { }, lines = 2)
    }

@Composable
fun ExercisesScreen(workout: WatchWorkout, look: Look, onPick: (Int) -> Unit) = Dial(look, Color.Black) {
    val here = workout.now?.exercise ?: 0
    Rolling(rememberLazyListState(here)) {
        item { Say(workout.name, 29, Modifier.width(px(330))) }
        itemsIndexed(workout.exercises) { index, exercise ->
            val done = workout.doneOf(index)
            val isNow = index == here
            RollingPill(
                exercise.name, if (isNow) stringResource(R.string.set_of, minOf(done + 1, exercise.sets.size), exercise.sets.size) else pluralStringResource(R.plurals.sets, exercise.sets.size, exercise.sets.size),
                if (isNow) look.accent else Slate, exercise.figure, { onPick(index) }, plate = if (isNow) Color.White else StrongVeil, tint = if (isNow) look.accent else Color.White,
                trail = if (done >= exercise.sets.size) ({ Glyph(UiIcons.Check, 32, GoodText) }) else null
            )
        }
    }
    Clock()
}

@Composable
fun LeavingScreen(workout: WatchWorkout, look: Look, onFinish: () -> Unit, onStay: () -> Unit) = Dial(look, look.deep) {
    val left = workout.exercises.sumOf { it.sets.size } - workout.setsDone
    Column(Modifier.fillMaxSize().padding(top = px(104)), horizontalAlignment = Alignment.CenterHorizontally) {
        Say(if (left == 0) stringResource(R.string.workout_done, workout.name) else stringResource(R.string.leave_title), 34, Modifier.width(px(380)))
        Say(
            when {
                workout.setsDone == 0 -> stringResource(R.string.leave_empty)
                left == 0 -> pluralStringResource(R.plurals.sets, workout.setsDone, workout.setsDone)
                else -> pluralStringResource(R.plurals.leave_message, left, left)
            }, 26, Modifier.width(px(360)).padding(top = px(6)), look.pale, lines = 2
        )
        Row(Modifier.padding(top = px(34)), Arrangement.spacedBy(px(26))) {
            if (left > 0) Control(stringResource(R.string.keep_going), UiIcons.Play, StrongVeil, onStay)
            Control(stringResource(R.string.finish), UiIcons.Check, if (left == 0) Good else Stop, onFinish)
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
        Column(Modifier.fillMaxSize().padding(top = px(292)), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(horizontalArrangement = Arrangement.spacedBy(px(8)), verticalAlignment = Alignment.CenterVertically) {
                Big(weight.short(), 74)
                Say(stringResource(R.string.kilos), 27, Modifier.padding(top = px(24)))
            }
            Say(if (side.plates.isEmpty()) stringResource(R.string.empty_bar) else side.plates.joinToString(" + ") { it.short() }, 26, Modifier.width(px(340)))
            if (side.missing > 0) Say(stringResource(R.string.plate_missing, side.missing.short()), 22, color = Gold)
            else if (side.plates.isNotEmpty()) Say(stringResource(R.string.per_side, side.plates.sum().short()), 23, color = look.pale)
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
    Rolling(top = 0) {
        item {
            Box(Modifier.fillMaxWidth().height(px(404))) {
                state.plan?.routines?.find { it.id == done.routineId }?.let { RoutineBody(it, look, Modifier.offset(px(236), px(58)).size(px(400), px(890))) }
                Column(Modifier.padding(start = px(52), top = px(112))) {
                    Say(stringResource(R.string.workout_done, done.name), 27, Modifier.width(px(260)), align = androidx.compose.ui.text.style.TextAlign.Start)
                    if (done.kilos > 0) {
                        Big(done.kilos.roundToInt().toString().reversed().chunked(3).joinToString(" ").reversed(), 98)
                        Say(stringResource(R.string.kilos), 27)
                    } else {
                        Big("${done.sets.size}", 98)
                        Say(stringResource(R.string.sets_word), 27)
                    }
                }
            }
        }
        item {
            Card {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceEvenly) {
                    Fact("${done.seconds / 60}", stringResource(R.string.minutes_word))
                    Fact("${done.sets.size}", stringResource(R.string.sets_word))
                    if (done.averagePulse > 0) Fact("${done.averagePulse}", stringResource(R.string.beats))
                }
            }
        }
        item {
            Card {
                Say(stringResource(R.string.what_you_did), 25)
                done.sets.groupBy { it.exerciseId }.forEach { (id, sets) ->
                    val exercise = state.finishedFrom?.exercises?.find { it.id == id }
                    val best = sets.maxByOrNull { it.weight }
                    CardLine(
                        exercise?.figure ?: "PressFlatBb", exercise?.name.orEmpty(),
                        if ((best?.weight ?: 0.0) > 0) "${sets.size} × ${best!!.weight.short()} ${stringResource(R.string.kilos)}" else pluralStringResource(R.plurals.sets, sets.size, sets.size),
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
    Clock()
}

@Composable
private fun Fact(value: String, unit: String) = Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Big(value, 46)
    Say(unit, 21)
}
