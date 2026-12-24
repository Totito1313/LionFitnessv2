package com.schwarckstudio.lionfitness.ui.components.kit

import android.text.format.DateFormat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.monthWeeks
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.weekDayLetter
import java.text.DateFormatSymbols
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Un mes para elegir un día. Los [marked] llevan un punto: los que ya tienen algo. Los de fuera de [from] y [to] no se pueden tocar,
 * ni se puede ir a un mes que quede entero fuera.
 */
@Composable
fun LionCalendar(
    selected: LocalDate?,
    onSelect: (LocalDate) -> Unit,
    today: LocalDate,
    modifier: Modifier = Modifier,
    marked: Set<LocalDate> = emptySet(),
    from: LocalDate? = null,
    to: LocalDate? = null
) {
    var shift by rememberSaveable { mutableIntStateOf(0) }
    val start = rememberSaveable { (selected ?: today).toEpochDay() }
    val month = YearMonth.from(LocalDate.ofEpochDay(start)).plusMonths(shift.toLong())
    val motion = LionTheme.tokens.motion
    val locale = appLocale
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                month.atDay(1).text("LLLLyyyy", locale).replaceFirstChar { it.uppercase() },
                Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite }, style = LionType.title, color = LionTheme.colors.TextPrimary
            )
            LionIconButton(UiIcons.Back, stringResource(R.string.kit_previous_month), { shift-- }, enabled = from == null || month > YearMonth.from(from), background = Color.Transparent)
            LionIconButton(UiIcons.ChevronRight, stringResource(R.string.kit_next_month), { shift++ }, enabled = to == null || month < YearMonth.from(to), background = Color.Transparent)
        }
        Row {
            repeat(7) {
                Text(
                    weekDayLetter(it), Modifier.weight(1f).clearAndSetSemantics {}, style = LionType.label, color = LionTheme.colors.TextTertiary, textAlign = TextAlign.Center
                )
            }
        }
        AnimatedContent(
            shift, label = "month",
            transitionSpec = {
                // El mes que sigue llega de la derecha
                val side = if (targetState > initialState) 1 else -1
                slideInHorizontally(tween(motion.medium, easing = LionEasing)) { it * side / 3 } + fadeIn(tween(motion.medium)) togetherWith
                    slideOutHorizontally(tween(motion.short, easing = LionEasing)) { -it * side / 3 } + fadeOut(tween(motion.short)) using SizeTransform(clip = false)
            }
        ) { at ->
            val weeks = remember(start, at) { monthWeeks(YearMonth.from(LocalDate.ofEpochDay(start)).plusMonths(at.toLong())) }
            Column(Modifier.selectableGroup()) {
                weeks.forEach { week ->
                    Row {
                        week.forEach { day ->
                            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                if (day != null) Day(day, day == selected, day == today, day in marked, (from == null || day >= from) && (to == null || day <= to), locale) { onSelect(day) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Day(day: LocalDate, chosen: Boolean, today: Boolean, marked: Boolean, enabled: Boolean, locale: Locale, onClick: () -> Unit) {
    val colors = LionTheme.colors
    val motion = LionTheme.tokens.motion
    val fill by animateColorAsState(colors.Primary.copy(alpha = if (chosen) 1f else 0f), tween(motion.short), label = "dayFill")
    val ink by animateColorAsState(if (chosen) colors.OnPrimary else if (today) colors.AccentText else colors.TextPrimary, tween(motion.short), label = "dayInk")
    val name = day.text("EEEEdMMMM", locale).let { if (marked) stringResource(R.string.kit_marked_day, it) else it }
    Box(
        Modifier.pressable(onClick, enabled = enabled, role = Role.RadioButton).semantics { contentDescription = name; selected = chosen }
            .size(LionTheme.tokens.data.day.dp).alpha(if (enabled) 1f else 0.32f).clip(CircleShape).background(fill)
            .then(if (today && !chosen) Modifier.border(1.dp, colors.AccentText, CircleShape) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Text(day.dayOfMonth.toString(), Modifier.clearAndSetSemantics {}, style = LionType.number, color = ink)
        if (marked) Box(Modifier.align(Alignment.BottomCenter).padding(bottom = LionSpace.x4).size(4.dp).background(ink, CircleShape))
    }
}

/**
 * Una rueda: se gira y lo que queda en el centro es lo elegido. Vibra con cada fila que pasa y las de los bordes se apagan. El lector
 * de pantalla la sube y la baja como a un deslizador.
 */
@Composable
fun LionWheel(options: List<String>, chosen: Int, onChoose: (Int) -> Unit, label: String, modifier: Modifier = Modifier, style: TextStyle = LionType.section, rows: Int = LionTheme.tokens.data.wheelRows) {
    val tokens = LionTheme.tokens.data
    val row = tokens.wheelRow.dp
    val haptics = rememberLionHaptics()
    val list = rememberLazyListState(chosen)
    val rowPx = with(LocalDensity.current) { row.toPx() }
    val centered by remember(rowPx) { derivedStateOf { (list.firstVisibleItemIndex + (list.firstVisibleItemScrollOffset / rowPx).roundToInt()).coerceAtMost(options.lastIndex) } }
    val choose by rememberUpdatedState(onChoose)
    val current by rememberUpdatedState(chosen)
    // Solo elige quien la gira: si el valor cambia fuera, la rueda va hasta él
    LaunchedEffect(list) {
        snapshotFlow { centered to list.isScrollInProgress }.collect { (at, moving) ->
            if (moving && at != current) {
                haptics.step()
                choose(at)
            }
        }
    }
    LaunchedEffect(chosen) { if (!list.isScrollInProgress && centered != chosen) list.animateScrollToItem(chosen) }
    val stay = remember {
        object : NestedScrollConnection {
            // Al llegar al final no arrastra la pantalla
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource) = available
            override suspend fun onPostFling(consumed: Velocity, available: Velocity) = available
        }
    }
    val height = row * rows
    Box(
        modifier.height(height).semantics {
            contentDescription = label
            stateDescription = options.getOrElse(current) { "" }
            progressBarRangeInfo = ProgressBarRangeInfo(current.toFloat(), 0f..options.lastIndex.coerceAtLeast(1).toFloat(), (options.size - 2).coerceAtLeast(0))
            setProgress { target -> target.roundToInt().let { next -> (next in options.indices && next != current).also { if (it) choose(next) } } }
        },
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.fillMaxWidth().height(row).background(LionTheme.colors.Hover, LionShapes.Tile))
        LazyColumn(
            Modifier.fillMaxWidth().nestedScroll(stay), list, PaddingValues(vertical = (height - row) / 2), flingBehavior = rememberSnapFlingBehavior(list)
        ) {
            itemsIndexed(options) { index, it ->
                Box(
                    Modifier.fillMaxWidth().height(row).graphicsLayer {
                        val away = index - (list.firstVisibleItemIndex + list.firstVisibleItemScrollOffset / rowPx)
                        val edge = (abs(away) / (rows / 2f)).coerceIn(0f, 1f)
                        alpha = 1f - edge * 0.85f
                        scaleX = 1f - edge * 0.22f
                        scaleY = scaleX
                        rotationX = away.coerceIn(-3f, 3f) * -18f
                    }.pointerInput(index) { detectTapGestures { haptics.tick(); choose(index) } }.clearAndSetSemantics {},
                    contentAlignment = Alignment.Center
                ) { Text(it, style = style, color = LionTheme.colors.TextPrimary, maxLines = 1) }
            }
        }
    }
}

/** La hora, con una rueda por parte. De 12 o de 24 horas, como la tenga el teléfono. */
@Composable
fun LionTimeWheel(time: LocalTime, onChange: (LocalTime) -> Unit, modifier: Modifier = Modifier, minuteStep: Int = 5, twentyFour: Boolean = DateFormat.is24HourFormat(LocalContext.current)) {
    val minutes = remember(minuteStep) { (0 until 60 step minuteStep).toList() }
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        if (twentyFour) LionWheel(List(24) { "%02d".format(it) }, time.hour, { onChange(time.withHour(it)) }, stringResource(R.string.kit_hour), Modifier.weight(1f))
        else LionWheel(
            List(12) { (if (it == 0) 12 else it).toString() }, time.hour % 12, { onChange(time.withHour(it + if (time.hour >= 12) 12 else 0)) },
            stringResource(R.string.kit_hour), Modifier.weight(1f)
        )
        Text(":", style = LionType.section, color = LionTheme.colors.TextTertiary)
        LionWheel(minutes.map { "%02d".format(it) }, (time.minute / minuteStep).coerceAtMost(minutes.lastIndex), { onChange(time.withMinute(minutes[it])) }, stringResource(R.string.kit_minute), Modifier.weight(1f))
        if (!twentyFour) {
            val locale = appLocale
            val halves = remember(locale) { DateFormatSymbols.getInstance(locale).amPmStrings.toList() }
            LionWheel(halves, time.hour / 12, { onChange(time.withHour(time.hour % 12 + it * 12)) }, stringResource(R.string.kit_day_half), Modifier.weight(1f), LionType.title)
        }
    }
}
