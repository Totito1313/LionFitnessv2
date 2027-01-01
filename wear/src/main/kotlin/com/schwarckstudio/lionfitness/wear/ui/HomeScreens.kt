package com.schwarckstudio.lionfitness.wear.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.watch.ShelfLook
import com.schwarckstudio.lionfitness.watch.WatchExercise
import com.schwarckstudio.lionfitness.watch.WatchMeasure
import com.schwarckstudio.lionfitness.watch.WatchPast
import com.schwarckstudio.lionfitness.watch.WatchPlan
import com.schwarckstudio.lionfitness.watch.WatchRoutine
import com.schwarckstudio.lionfitness.watch.WatchWeek
import com.schwarckstudio.lionfitness.wear.R
import com.schwarckstudio.lionfitness.wear.WatchUiState
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs

/** Lo que toca. Bajando: lo que lleva y cómo va la semana. */
@Composable
fun HomeScreen(state: WatchUiState, look: Look, onStart: (WatchRoutine) -> Unit, onShelf: (Shelf) -> Unit, onPast: (WatchPast) -> Unit, onOpen: (WatchRoutine) -> Unit, onTune: () -> Unit) {
    val plan = state.plan
    if (plan == null || plan.routines.isEmpty()) return NoRoutines()
    val today = plan.today ?: return RoutinesScreen(state, onStart, onOpen, onShelf, onTune)
    Dial(look, look.accent) {
        val list = rememberLazyListState()
        val free = plan.freeRoutine()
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
                        Round(78, look.deep, stringResource(R.string.routines), UiIcons.Menu, 36, { onShelf(Shelf.Mine) })
                        Round(115, Color.White, stringResource(R.string.start_named, today.name), UiIcons.Play, 54, { onStart(today) }, tint = look.accent)
                        Round(78, look.deep, stringResource(R.string.shelf_week), UiIcons.Week, 36, { onShelf(Shelf.Week) })
                    }
                }
            }
            item { WhatItHas(today) }
            item { WeekCard(plan) { onShelf(Shelf.Week) } }
            if (plan.recent.isNotEmpty()) item { Recent(plan.recent, onPast) }
            free?.let { free ->
                item { RollingPill(free.name, stringResource(R.string.free_detail), look.deep, null, { onStart(free) }, plate = StrongVeil, lead = { Glyph(UiIcons.Plus, 38) }) }
            }
            item { TunePill(look.deep, onTune) }
        }
        Clock(with = list)
    }
}

/** El nombre de la rutina, sin pisar el cuerpo: los largos van en dos líneas. */
@Composable
internal fun RoutineName(name: String) {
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
    return if (main.weight > 0) "$count × $each, ${main.weight.asWeight()} ${stringResource(Weigh.unit)}" else "$count × $each"
}

/** Los últimos entrenos. Tocar uno lo abre. */
@Composable
private fun Recent(past: List<WatchPast>, onOpen: (WatchPast) -> Unit) = Card {
    val feel = LocalFeel.current
    Say(stringResource(R.string.recent), 25, Modifier.rolls().fillMaxWidth(), align = TextAlign.Start)
    past.forEach { one ->
        CardLine(
            one.figure, one.name, listOfNotNull(ago(dayOf(one.startedAt)), if (one.kilos > 0) "${grouped(one.kilos)} ${stringResource(Weigh.unit)}" else stringResource(R.string.minutes, one.minutes)).joinToString(", "),
            Modifier.clip(RoundedCornerShape(px(40))).clickable(role = Role.Button) { feel?.tap(); onOpen(one) }, plate = Color(one.color), trail = if (one.records > 0) ({ Glyph(UiIcons.Trophy, 30, Gold) }) else null
        )
    }
}

private fun dayOf(moment: Long): Long = Instant.ofEpochMilli(moment).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay()

/** Un entreno del historial, con lo que se hizo de cada ejercicio. */
@Composable
fun PastScreen(past: WatchPast) {
    val look = remember(past.color) { Look(Color(past.color)) }
    Dial(look, look.deep) {
        val list = rememberLazyListState()
        Rolling(list, top = 70) {
            item { Name(past.name, 32, 17, Modifier.rolls().width(px(340)), TextAlign.Center) }
            item { Say(ago(dayOf(past.startedAt)), 25, Modifier.rolls(), look.pale) }
            item {
                Card(look.accent) {
                    Row(Modifier.rolls().fillMaxWidth(), Arrangement.SpaceEvenly) {
                        if (past.kilos > 0) Fact(grouped(past.kilos), stringResource(Weigh.word))
                        Fact("${past.minutes}", stringResource(R.string.minutes_word))
                        Fact("${past.sets}", pluralStringResource(R.plurals.sets_word, past.sets))
                    }
                }
            }
            item {
                Card {
                    past.lines.forEach { line ->
                        val best = when {
                            line.weight > 0 -> "${line.weight.asWeight()} ${stringResource(Weigh.unit)} × ${line.reps}"
                            line.reps > 0 -> "${line.reps} ${stringResource(R.string.reps)}"
                            else -> "${line.seconds ?: 0} ${stringResource(R.string.seconds_short)}"
                        }
                        CardLine(
                            line.figure, line.name, pluralStringResource(R.plurals.sets, line.sets, line.sets) + ", " + best,
                            trail = if (line.isRecord) ({ Glyph(UiIcons.Trophy, 30, Gold) }) else if (line.counted) ({ Glyph(UiIcons.Watch, 30, look.pale) }) else null
                        )
                    }
                }
            }
        }
        Clock(with = list)
    }
}

/** Lo que hay para elegir: las suyas, las favoritas, cómo va la semana y las que vienen con la app. */
enum class Shelf { Mine, Favorites, Week, Ready }

/** La semana con el cuerpo de cada día, como en el teléfono. */
@Composable
private fun WeekCard(plan: WatchPlan, onOpen: () -> Unit) {
    val feel = LocalFeel.current
    val week = plan.week ?: return
    Card(modifier = Modifier.clickable(role = Role.Button) { feel?.tap(); onOpen() }) {
        Say(if (week.name != null) stringResource(R.string.your_week, week.done, week.planned) else stringResource(R.string.your_week_free), 25, Modifier.rolls().fillMaxWidth(), align = TextAlign.Start)
        WeekBodies(plan, week)
    }
}

@Composable
private fun WeekBodies(plan: WatchPlan, week: WatchWeek) = Row(Modifier.rolls().fillMaxWidth().padding(top = px(12)), Arrangement.SpaceBetween) {
    val today = LocalDate.now().dayOfWeek
    val isWoman = plan.routines.firstOrNull()?.isWoman == true
    DayOfWeek.entries.forEachIndexed { index, day ->
        val one = week.days.getOrNull(index)
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(px(6))) {
            Box(Modifier.size(px(52)).border(px(if (day == today) 4 else 0), if (day == today) Color.White else Color.Transparent, CircleShape), Alignment.Center) {
                if (one != null) Medal(one.parts, isWoman, one.isBack, Color(one.color), if (day == today) 42 else 50, if (one.isDone || day == today) Modifier else Modifier.alpha(0.42f))
                else Box(Modifier.size(px(if (day == today) 42 else 50)).background(Veil, CircleShape))
            }
            Say(day.getDisplayName(TextStyle.NARROW, Locale.getDefault()), 21, color = if (day == today) Color.White else LocalLook.current.pale)
        }
    }
}

@Composable
private fun TunePill(color: Color, onTune: () -> Unit) = RollingPill(stringResource(R.string.settings), stringResource(R.string.settings_detail), color, null, onTune, plate = StrongVeil, lead = { Glyph(UiIcons.Settings, 38) })

/** Las rutinas, como la persona haya elegido verlas. La semana es siempre una lista, y un estante vacío también, para decir por qué. */
@Composable
fun RoutinesScreen(state: WatchUiState, onStart: (WatchRoutine) -> Unit, onOpen: (WatchRoutine) -> Unit, onShelf: (Shelf) -> Unit, onTune: () -> Unit) {
    val plan = state.plan
    val shelf = state.shelf
    val said = rememberShelfSaid(shelf)
    val shown = plan?.routines.orEmpty().filter { if (shelf == Shelf.Ready) it.isReady else !it.isReady && (shelf != Shelf.Favorites || it.isFavorite) }
        .let { own -> if (shelf == Shelf.Mine) own + listOfNotNull(plan?.freeRoutine()) else own }
    if (shown.isNotEmpty() && shelf != Shelf.Week) {
        if (state.shelfLook == ShelfLook.Carousel) return CarouselScreen(shown, plan?.todayId, shelf, onOpen, onShelf, onTune, said)
        if (state.shelfLook == ShelfLook.Pages) return PagesScreen(shown, plan?.todayId, shelf, onStart, onOpen, onShelf, onTune, said)
    }
    Dial(LocalLook.current, Color.Black) {
        val list = remember(shelf) { LazyListState() }
        Rolling(list, top = BarTop) {
            item { ShelfBar(shelf, onShelf, onTune, Modifier.rolls()) }
            if (shelf == Shelf.Week) week(plan) else if (shown.isEmpty()) item { Say(stringResource(if (shelf == Shelf.Favorites) R.string.no_favorites else R.string.none_message), 25, Modifier.rolls().width(px(350)), Color(0xFFB4B4BC), lines = 4) }
            else itemsIndexed(shown, key = { _, routine -> routine.id }) { _, routine -> RoutineRow(routine, routine.id == plan?.todayId) { onOpen(routine) } }
        }
        Clock(said, top = 16, with = list)
    }
}

internal val Shelf.label: Int get() = when (this) { Shelf.Mine -> R.string.routines; Shelf.Favorites -> R.string.shelf_favorites; Shelf.Week -> R.string.shelf_week; Shelf.Ready -> R.string.shelf_ready }
internal val Shelf.icon: ImageVector get() = when (this) { Shelf.Mine -> UiIcons.Barbell; Shelf.Favorites -> UiIcons.HeartFilled; Shelf.Week -> UiIcons.Week; Shelf.Ready -> UiIcons.Flame }

/** Una rutina como en la lista del teléfono: su cuerpo, cuántos ejercicios y minutos, cuándo se hizo y con cuántos kilos. */
@Composable
private fun RoutineRow(routine: WatchRoutine, isToday: Boolean, onClick: () -> Unit) {
    val feel = LocalFeel.current
    val color = Color(routine.color)
    Row(
        Modifier.rolls().width(px(RowWide)).height(px(132)).plate(if (isToday) color else lerp(Color(0xFF0B0C11), color, 0.34f), CircleShape, if (isToday) color else lerp(Color.Black, color, 0.5f)).clickable(role = Role.Button) { feel?.tap(); onClick() }.padding(start = px(14), end = px(30)),
        Arrangement.spacedBy(px(15)), Alignment.CenterVertically
    ) {
        Medal(routine.parts, routine.isWoman, routine.isBack, color, 104, Modifier.border(px(4), Color.White.copy(alpha = 0.16f), CircleShape))
        Column(Modifier.weight(1f)) {
            Name(routine.name, 30, 15)
            Say(routine.sizeSaid(), 22, align = TextAlign.Start)
            routine.lastSaid(isToday)?.let { Say(it, 21, color = lerp(Color.White, color, 0.24f), align = TextAlign.Start) }
        }
    }
}

/** Cómo va la rutina semanal: los siete días, cada entreno y lo que se lleva. Del programa, solo cuál es y por dónde va. */
private fun LazyListScope.week(plan: WatchPlan?) {
    val week = plan?.week ?: return
    item {
        Card(Slate) {
            Say(week.name ?: stringResource(R.string.your_week_free), 26, Modifier.rolls().fillMaxWidth(), align = TextAlign.Start)
            if (week.planned > 0) Say(stringResource(R.string.week_done, week.done, week.planned), 22, Modifier.rolls().fillMaxWidth(), Color(0xFFB4B4BC), align = TextAlign.Start)
            WeekBodies(plan, week)
        }
    }
    if (week.days.any { it != null }) item {
        Card(Slate) {
            val today = LocalDate.now().dayOfWeek
            week.days.forEachIndexed { index, one ->
                if (one == null) return@forEachIndexed
                val day = DayOfWeek.entries[index]
                val length = stringResource(R.string.minutes, one.minutes)
                CardLine(
                    null, one.name, "${if (day == today) stringResource(R.string.today_word) else day.getDisplayName(TextStyle.SHORT, Locale.getDefault()).replaceFirstChar { it.titlecase() }}, $length", plate = Color.Transparent,
                    lead = { Medal(one.parts, plan.routines.firstOrNull()?.isWoman == true, one.isBack, Color(one.color), 60, if (one.isDone || day == today) Modifier else Modifier.alpha(0.55f)) },
                    trail = if (one.isDone) ({ Glyph(UiIcons.Check, 32, GoodText) }) else null
                )
            }
        }
    }
    if (week.sets > 0) item {
        Card(Slate) {
            Say(stringResource(R.string.so_far), 25, Modifier.rolls().fillMaxWidth(), align = TextAlign.Start)
            Row(Modifier.rolls().fillMaxWidth().padding(top = px(4)), Arrangement.SpaceEvenly) {
                if (week.kilos > 0) Fact(grouped(week.kilos), stringResource(Weigh.word))
                Fact("${week.sets}", pluralStringResource(R.plurals.sets_word, week.sets))
                Fact("${week.minutes}", stringResource(R.string.minutes_word))
            }
        }
    }
    if (week.program != null) item { Say(stringResource(R.string.program_line, week.program.orEmpty(), week.programWeek, week.programWeeks), 23, Modifier.rolls().width(px(360)), Color(0xFFB4B4BC), lines = 3) }
}

@Composable
internal fun ago(day: Long?): String {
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
