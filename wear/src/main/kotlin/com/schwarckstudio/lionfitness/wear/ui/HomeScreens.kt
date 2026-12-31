package com.schwarckstudio.lionfitness.wear.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.watch.WatchExercise
import com.schwarckstudio.lionfitness.watch.WatchMeasure
import com.schwarckstudio.lionfitness.watch.WatchPlan
import com.schwarckstudio.lionfitness.watch.WatchRoutine
import com.schwarckstudio.lionfitness.wear.R
import com.schwarckstudio.lionfitness.wear.WatchUiState
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs

/** Lo que toca. Bajando: lo que lleva y cómo va la semana. */
@Composable
fun HomeScreen(state: WatchUiState, look: Look, onStart: (WatchRoutine) -> Unit, onChoose: () -> Unit) {
    val plan = state.plan
    if (plan == null || plan.routines.isEmpty()) return NoRoutines()
    val today = plan.today ?: return RoutinesScreen(state, onStart)
    Dial(look, look.accent) {
        val list = rememberLazyListState()
        Rolling(list, top = 0) {
            item {
                Box(Modifier.fillMaxWidth().height(px(478))) {
                    RoutineBody(today, look, left = 222, wide = 390)
                    Column(Modifier.padding(start = px(54), top = px(102))) {
                        Say(stringResource(R.string.today_is), 27)
                        RoutineName(today.name)
                        Say(pluralStringResource(R.plurals.sets, today.sets, today.sets), 27)
                        if (today.minutes > 0) Say(stringResource(R.string.minutes, today.minutes), 27)
                    }
                    Row(Modifier.align(Alignment.TopCenter).padding(top = px(344)), Arrangement.spacedBy(px(15)), Alignment.CenterVertically) {
                        Round(78, look.deep, stringResource(R.string.routines), UiIcons.Menu, 36, onChoose)
                        Round(115, Color.White, stringResource(R.string.start_named, today.name), UiIcons.Play, 54, { onStart(today) }, tint = look.accent)
                        Box(Modifier.size(px(78)))
                    }
                }
            }
            item { WhatItHas(today) }
            item { Week(plan) }
        }
        Clock(with = list)
    }
}

/** El nombre de la rutina, sin pisar el cuerpo: los largos van en dos líneas. */
@Composable
private fun RoutineName(name: String) {
    val lines = remember(name) { inTwo(name) }
    val longest = lines.maxOf { it.length }
    val size = if (longest <= 6 && lines.size == 1) 76 else if (longest <= 8) 56 else if (longest <= 11) 46 else 36
    lines.forEach { Big(it, size, align = TextAlign.Start) }
}

/** Parte un nombre largo por el espacio que deja las dos mitades más parejas. */
internal fun inTwo(name: String): List<String> {
    if (name.length <= 9) return listOf(name)
    val cut = name.indices.filter { name[it] == ' ' }.minByOrNull { abs(it * 2 - name.length + 1) } ?: return listOf(name)
    return listOf(name.take(cut), name.drop(cut + 1))
}

@Composable
private fun WhatItHas(routine: WatchRoutine) = Card {
    Say(stringResource(R.string.what_it_has), 25, Modifier.rolls().fillMaxWidth(), align = TextAlign.Start)
    routine.exercises.forEach { CardLine(it.figure, it.name, it.summary()) }
}

/** «4 × 6-8, 67.5 kg» */
@Composable
internal fun WatchExercise.summary(): String {
    val main = sets.firstOrNull { it.type != "WARMUP" } ?: sets.firstOrNull() ?: return ""
    val count = sets.count { it.type != "WARMUP" }.coerceAtLeast(1)
    val each = when (measure) {
        WatchMeasure.TIME -> "${main.seconds ?: 0} ${stringResource(R.string.seconds_short)}"
        WatchMeasure.DISTANCE -> "${(main.meters ?: 0.0).short()} ${stringResource(R.string.meters_short)}"
        else -> main.asked ?: main.reps.toString()
    }
    return if (main.weight > 0) "$count × $each, ${main.weight.short()} ${stringResource(R.string.kilos)}" else "$count × $each"
}

@Composable
private fun Week(plan: WatchPlan) = Card {
    val today = LocalDate.now()
    val isThisWeek = plan.monday == today.with(DayOfWeek.MONDAY).toEpochDay()
    val trained = if (isThisWeek) plan.trained else emptyList()
    val planned = plan.planned
    Say(if (planned != null) stringResource(R.string.your_week, trained.count { it }, planned) else stringResource(R.string.your_week_free), 25, Modifier.rolls().fillMaxWidth(), align = TextAlign.Start)
    Row(Modifier.rolls().fillMaxWidth().padding(top = px(12)), Arrangement.SpaceBetween) {
        DayOfWeek.entries.forEachIndexed { index, day ->
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(px(5))) {
                val done = trained.getOrElse(index) { false }
                val isToday = day == today.dayOfWeek
                Canvas(Modifier.size(px(34)).clearAndSetSemantics { }) {
                    if (done) drawCircle(Color.White) else drawCircle(Color.White.copy(alpha = if (isToday) 1f else 0.34f), size.minDimension * 0.45f, style = Stroke(size.minDimension * 0.09f))
                }
                Say(day.getDisplayName(TextStyle.NARROW, Locale.getDefault()), 20)
            }
        }
    }
}

@Composable
fun RoutinesScreen(state: WatchUiState, onStart: (WatchRoutine) -> Unit) = Dial(LocalLook.current, Color.Black) {
    val plan = state.plan
    val list = rememberLazyListState()
    Rolling(list) {
        item { Say(stringResource(R.string.routines), 29, Modifier.rolls()) }
        itemsIndexed(plan?.routines.orEmpty(), key = { _, routine -> routine.id }) { _, routine ->
            RollingPill(routine.name, if (routine.id == plan?.todayId) stringResource(R.string.today_one) else ago(routine.lastDay), Color(routine.color), routine.figure, { onStart(routine) }, height = 100)
        }
    }
    Clock(with = list)
}

@Composable
private fun ago(day: Long?): String {
    val days = LocalDate.now().toEpochDay() - (day ?: return stringResource(R.string.never_done))
    return when {
        days <= 0 -> stringResource(R.string.days_ago_today)
        days == 1L -> stringResource(R.string.days_ago_yesterday)
        else -> pluralStringResource(R.plurals.days_ago, days.toInt(), days.toInt())
    }
}

@Composable
private fun NoRoutines() = Dial(Look(DefaultAccent), Color.Black) {
    Column(Modifier.fillMaxSize().padding(top = px(94)), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(px(124)).background(DefaultAccent, CircleShape), Alignment.Center) { Figure("PressFlatBb", 84) }
        Say(stringResource(R.string.none_title), 32, Modifier.padding(top = px(20)))
        Say(stringResource(R.string.none_message), 26, Modifier.width(px(330)).padding(top = px(6)), Color(0xFFB4B4BC), lines = 3)
    }
    Clock()
}

/** «67.5», «60», sin ceros de más. */
internal fun Double.short(): String = if (this % 1.0 == 0.0) toLong().toString() else String.format(Locale.getDefault(), "%.2f", this).trimEnd('0').trimEnd('.', ',')
