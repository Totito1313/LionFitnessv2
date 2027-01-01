package com.schwarckstudio.lionfitness.ui.components.blocks

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.domain.logic.BlockLook
import com.schwarckstudio.lionfitness.domain.logic.BlockSize
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.Challenge
import com.schwarckstudio.lionfitness.domain.logic.ChallengeKind
import com.schwarckstudio.lionfitness.domain.logic.GoalProgress
import com.schwarckstudio.lionfitness.domain.logic.GoalState
import com.schwarckstudio.lionfitness.domain.logic.HeavyThing
import com.schwarckstudio.lionfitness.domain.logic.Lift
import com.schwarckstudio.lionfitness.domain.logic.RoutineKind
import com.schwarckstudio.lionfitness.domain.logic.kindOf
import com.schwarckstudio.lionfitness.domain.logic.label
import com.schwarckstudio.lionfitness.domain.logic.reference
import com.schwarckstudio.lionfitness.domain.logic.shortName
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.challenges.ChallengeLine
import com.schwarckstudio.lionfitness.ui.components.challenges.color
import com.schwarckstudio.lionfitness.ui.components.challenges.icon
import com.schwarckstudio.lionfitness.ui.components.challenges.label
import com.schwarckstudio.lionfitness.ui.components.exercises.BestSide
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPill
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPose
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyPoster
import com.schwarckstudio.lionfitness.ui.components.exercises.BothSides
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseMark
import com.schwarckstudio.lionfitness.ui.components.exercises.RoutineMedal
import com.schwarckstudio.lionfitness.ui.components.exercises.color
import com.schwarckstudio.lionfitness.ui.components.kit.LionArea
import com.schwarckstudio.lionfitness.ui.components.kit.LionBlocks
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionIconButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSparkline
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.asGround
import com.schwarckstudio.lionfitness.ui.components.kit.drawnOnce
import com.schwarckstudio.lionfitness.ui.components.kit.edged
import com.schwarckstudio.lionfitness.ui.components.kit.poster
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.navigation.rememberPosterMove
import com.schwarckstudio.lionfitness.ui.components.navigation.staysWith
import com.schwarckstudio.lionfitness.ui.components.navigation.travels
import com.schwarckstudio.lionfitness.ui.components.routines.daysAheadText
import com.schwarckstudio.lionfitness.ui.components.routines.detail.color as goalColor
import com.schwarckstudio.lionfitness.ui.components.workouts.VehicleDrawing
import com.schwarckstudio.lionfitness.ui.components.workouts.countText
import com.schwarckstudio.lionfitness.ui.components.workouts.displayName
import com.schwarckstudio.lionfitness.ui.components.workouts.drawingRatio
import com.schwarckstudio.lionfitness.ui.components.workouts.icon
import com.schwarckstudio.lionfitness.ui.components.workouts.isDrawn
import com.schwarckstudio.lionfitness.ui.components.workouts.moreThan
import com.schwarckstudio.lionfitness.ui.components.workouts.vehicleColors
import com.schwarckstudio.lionfitness.ui.screens.statistics.LiftRecord
import com.schwarckstudio.lionfitness.ui.screens.training.components.PosterPill
import com.schwarckstudio.lionfitness.ui.screens.workouts.WeekSummary
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.markOf
import com.schwarckstudio.lionfitness.ui.theme.readableOn
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.durationText
import com.schwarckstudio.lionfitness.util.inShownWeight
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.localWeight
import com.schwarckstudio.lionfitness.util.percent
import com.schwarckstudio.lionfitness.util.signedText
import com.schwarckstudio.lionfitness.util.signedWeight
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.toLocalDate
import com.schwarckstudio.lionfitness.util.told
import com.schwarckstudio.lionfitness.util.weekDayLetter
import com.schwarckstudio.lionfitness.util.weekStart
import com.schwarckstudio.lionfitness.util.weighed
import com.schwarckstudio.lionfitness.util.weightWord
import com.schwarckstudio.lionfitness.util.weightWords
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.abs

// Las cifras de Inicio y de Progreso, cada una en tres tamaños. No es lo mismo estirado: cuanto más grande, más cuenta.

/** Lo que mide de alto un bloque: una celda o dos. Con la letra grande crece, para que lo escrito quepa. */
@Composable
internal fun BlockSize.height(): Dp {
    val cell = LionTheme.tokens.blocks.tile.dp * LocalDensity.current.fontScale.coerceIn(1f, 1.35f)
    return if (this == BlockSize.Large) cell * 2 + LionTheme.tokens.card.gap.dp else cell
}

/** La tarjeta de un widget: siempre del alto de su tamaño, para que los de al lado casen. [content] puede llegar a los bordes. */
@Composable
internal fun Widget(size: BlockSize, onClick: (() -> Unit)?, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) =
    LionCard(modifier.fillMaxWidth().height(size.height()), contentPadding = PaddingValues(), onClick = onClick) { Box(Modifier.fillMaxSize(), content = content) }

internal val Inside @Composable get() = PaddingValues(horizontal = LionSpace.x16, vertical = LionSpace.x14)

@Composable
internal fun Name(text: String, modifier: Modifier = Modifier) = Text(text, modifier, LionTheme.colors.TextSecondary, style = LionType.secondary.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)

/** La cifra, que se encoge si no cabe: un millón de kilos no se corta. */
@Composable
internal fun Big(text: String, size: BlockSize, modifier: Modifier = Modifier, unit: String? = null) = Row(modifier, horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
    val style = if (size == BlockSize.Small) LionType.figure else LionType.display
    BasicText(text, Modifier.alignByBaseline(), style.copy(color = LionTheme.colors.TextPrimary), maxLines = 1, autoSize = TextAutoSize.StepBased(LionType.section.fontSize, style.fontSize))
    if (unit != null) Text(unit, Modifier.alignByBaseline(), LionTheme.colors.TextSecondary, style = LionType.body.copy(fontWeight = FontWeight.Bold), maxLines = 1)
}

/** Un titular dentro de un widget: antes de cortarse, se encoge. */
@Composable
internal fun Headline(text: String, modifier: Modifier = Modifier, color: Color = LionTheme.colors.TextPrimary, style: TextStyle = LionType.headline, lines: Int = 1) =
    BasicText(text, modifier, style.copy(color = color), maxLines = lines, overflow = TextOverflow.Ellipsis, autoSize = TextAutoSize.StepBased(LionType.section.fontSize, style.fontSize))

/** Cuatro redondeles en fila, del tamaño que quepa. */
@Composable
internal fun <T> Marks(items: List<T>, count: Int = MarksInCell, content: @Composable (T, Dp) -> Unit) = BoxWithConstraints(Modifier.fillMaxWidth()) {
    val size = ((maxWidth - LionSpace.x6 * (count - 1)) / count).coerceAtMost(LionSize.Small)
    Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x6)) { items.take(count).forEach { content(it, size) } }
}

internal const val MarksInCell = 4

@Composable
internal fun Note(text: String, modifier: Modifier = Modifier, color: Color = LionTheme.colors.TextPrimary, lines: Int = 1) =
    Text(text, modifier, color, style = LionType.secondary.copy(fontWeight = FontWeight.Bold), maxLines = lines, overflow = TextOverflow.Ellipsis)

// La fuerza

/** Cuánto ha cambiado la fuerza de media. Grande, con los ejercicios que mandan o, si [isChart], con la curva entera. [told], en vez de cuántos ejercicios son. */
@Composable
fun StrengthWidget(size: BlockSize, change: Double?, curve: List<Double>, lifts: List<Lift>, isChart: Boolean, told: String? = null, onClick: () -> Unit) = Widget(size, onClick) {
    val name = stringResource(R.string.stats_strength)
    // Sin con qué comparar se dice de dónde se parte: una raya no le cuenta nada a nadie
    val first = lifts.firstOrNull()?.takeIf { change == null }
    val value = change?.signedText()?.let { it.percent() } ?: first?.told() ?: "–"
    val compared = lifts.count { it.change != null }
    val note = if (first != null) stringResource(R.string.widget_strength_first, shortName(first.exercise.displayName()).lowercase()) else if (change == null) stringResource(R.string.widget_strength_none) else told ?: pluralStringResource(R.plurals.detail_exercises, compared, compared)
    val area: @Composable (Modifier) -> Unit = { if (curve.size > 1) LionArea(curve, "$name, $value", it, least = 4.0) }
    when {
        size == BlockSize.Small -> {
            area(Modifier.align(Alignment.BottomStart).fillMaxWidth().height(SmallChart))
            Column(Modifier.padding(Inside)) { Name(name); Big(value, size); if (curve.size < 2) Note(note, color = LionTheme.colors.TextSecondary, lines = 2) }
        }
        size == BlockSize.Wide -> {
            area(Modifier.align(Alignment.BottomEnd).fillMaxWidth(0.55f).fillMaxHeight(0.78f))
            Column(Modifier.padding(Inside).fillMaxWidth(0.62f)) { Name(name); Big(value, size); Note(note, color = LionTheme.colors.TextSecondary, lines = 2) }
        }
        isChart && curve.size > 1 -> {
            area(Modifier.align(Alignment.BottomStart).fillMaxWidth().fillMaxHeight(0.54f))
            Row(Modifier.padding(Inside)) {
                Column(Modifier.weight(1f)) {
                    Name(name)
                    Text(value, style = LionType.hero, color = LionTheme.colors.TextPrimary, maxLines = 1)
                    Note(if (change == null) note else pluralStringResource(R.plurals.widget_strength_of, compared, compared))
                }
                lifts.filter { (it.change ?: 0.0) > 0 }.maxByOrNull { it.change!! }?.let { best ->
                    LionTag(stringResource(R.string.widget_best, shortName(best.exercise.displayName()).lowercase()), Modifier.widthIn(max = TagWidth), LionTheme.colors.PositiveText)
                }
            }
        }
        // De arriba abajo: con dos ejercicios, la mitad de la tarjeta se quedaba vacía
        else -> Column(Modifier.fillMaxHeight().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
            Row {
                Column(Modifier.weight(1f)) { Name(name); Big(value, size); if (change == null) Note(note, color = LionTheme.colors.TextSecondary) }
                area(Modifier.width(BestWidth).height(SmallChart + LionSpace.x10))
            }
            lifts.take(if (change == null) LiftsShown - 1 else LiftsShown).forEach { lift -> LiftLine(lift) }
        }
    }
}

internal val SmallChart = 50.dp
private val BestWidth = 150.dp
private val TagWidth = 190.dp
private const val LiftsShown = 4

@Composable
internal fun LiftLine(lift: Lift) = Row(Modifier.fillMaxWidth().heightIn(min = LineHeight), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
    ExerciseMark(lift.exercise.displayName(), lift.exercise.work, kindOf(listOf(lift.exercise.work to 1)).color, size = LionSize.Small)
    Column(Modifier.weight(1f)) {
        Text(lift.exercise.displayName(), style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        lift.change?.let { Text(it.signedText().percent(), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = if (it > 0) LionTheme.colors.PositiveText else LionTheme.colors.TextSecondary) }
    }
    if (lift.points.size > 1) LionSparkline(lift.points.map { it.max }, "", Modifier.width(LionSize.Tile).height(LionSize.Dot).clearAndSetSemantics {}, days = lift.points.map { it.day.toEpochDay() })
    Text(lift.told(), Modifier.widthIn(min = LionSize.Tile), LionTheme.colors.TextPrimary, style = LionType.number, textAlign = TextAlign.End, maxLines = 1)
}

private val LineHeight = 40.dp

// Los kilos

/** Lo levantado: [volume] es de lo más antiguo a lo de ahora. Ancho y grande, con algo que pesa lo mismo. [period] dice de cuándo es [total]. */
@Composable
fun KilosWidget(size: BlockSize, look: BlockLook?, period: String, total: Double, volume: List<Double>, labels: List<String>, onClick: () -> Unit) = Widget(size, onClick) {
    val chart = stringResource(R.string.home_volume_chart, volume.size, total.weighed(0))
    val heavy = moreThan(total)
    val kilos = weightWord()
    val like = heavy?.let { (_, more) -> "$kilos, ${more.replaceFirstChar { it.lowercase() }}" } ?: kilos
    if (size == BlockSize.Small) {
        val drawn = heavy?.first?.takeIf { it.isDrawn }
        if (drawn == null) Column(Modifier.fillMaxSize().padding(Inside)) {
            Name(kilos.replaceFirstChar { it.uppercase() })
            Big(total.localWeight(0), size)
            LionBlocks(volume, chart, Modifier.fillMaxWidth().weight(1f).padding(top = LionSpace.x6))
        } else if (look == BlockLook.Seesaw && drawn.drawingRatio > SeesawRatio) {
            Seesaw(Modifier.align(Alignment.BottomCenter).padding(horizontal = LionSpace.x16).padding(bottom = LionSpace.x10).fillMaxWidth().height(SeesawTall)) { VehicleDrawing(drawn, vehicleColors(), it) }
            Column(Modifier.padding(horizontal = LionSpace.x16, vertical = LionSpace.x10)) { Big(total.localWeight(0), size, unit = Units.weight) }
        } else {
            Column(Modifier.fillMaxSize().padding(horizontal = LionSpace.x16, vertical = LionSpace.x10)) {
                Name(period)
                Text(total.weighed(0), style = LionType.tile, color = LionTheme.colors.TextPrimary, maxLines = 1)
                // Dos o más dicen más que «más que uno»
                val times = drawn.countIn(total)
                Note(if (times > 1) drawn.countText(times) else like.removePrefix("$kilos, ").replaceFirstChar { it.uppercase() }, lines = 2)
                // En lo que deja libre el texto: con la letra grande da la vuelta, y el dibujo lo pisaba
                BoxWithConstraints(Modifier.fillMaxWidth().weight(1f), Alignment.BottomEnd) {
                    val tall = minOf(maxHeight, if (drawn.drawingRatio > TruckWide / TruckTall) TruckWide / drawn.drawingRatio else TruckTall)
                    if (tall >= TruckLeast) VehicleDrawing(drawn, vehicleColors(), Modifier.height(tall))
                }
            }
        }
        return@Widget
    }
    if (heavy?.first?.isDrawn == true) VehicleDrawing(heavy.first, vehicleColors(), Modifier.align(if (size == BlockSize.Wide) Alignment.CenterEnd else BiasAlignment(1f, 0.05f)).padding(end = LionSpace.x12).then(heavy.first.fit(size)))
    Column(Modifier.padding(Inside)) {
        Name(period)
        Big(total.localWeight(0), size)
        Note(like, Modifier.fillMaxWidth(if (size == BlockSize.Wide) 0.58f else 0.9f), lines = 2)
    }
    if (size == BlockSize.Large) LionBlocks(volume, chart, Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(BlocksHeight).padding(horizontal = LionSpace.x14).padding(bottom = LionSpace.x12), labels)
}

private val BlocksHeight = 84.dp
private val TruckWide = 118.dp
private val TruckTall = 32.dp

/** Más bajo que esto ya no se sabe qué es. */
private val TruckLeast = 12.dp
private val SeesawTall = 80.dp

/** Un cohete no cabe tumbado en un balancín. */
private const val SeesawRatio = 1.4f

/** Un cohete manda por alto y un tren, por ancho. */
private fun HeavyThing.fit(size: BlockSize): Modifier {
    val wide = if (size == BlockSize.Wide) 132.dp else 210.dp
    val tall = if (size == BlockSize.Wide) 84.dp else 68.dp
    return if (drawingRatio > wide / tall) Modifier.width(wide) else Modifier.height(tall)
}

/** «Más que un tanque»: los kilos de un periodo, en algo que se sabe que pesa. Grande, también lo siguiente que se puede superar. */
@Composable
fun HeavyWidget(size: BlockSize, kilos: Double, onClick: () -> Unit) = Widget(size, onClick) {
    val heavy = moreThan(kilos)
    if (size == BlockSize.Small) {
        if (heavy?.first?.isDrawn == true) VehicleDrawing(heavy.first, vehicleColors(), Modifier.align(Alignment.BottomCenter).padding(bottom = LionSpace.x14).then(if (heavy.first.drawingRatio > 2f) Modifier.fillMaxWidth(0.72f) else Modifier.height(SmallChart)))
        Column(Modifier.padding(Inside)) { Name(kilos.weightWords()); Headline(heavy?.second ?: stringResource(R.string.heavy_month), style = LionType.title, lines = 2) }
        return@Widget
    }
    if (size == BlockSize.Large) {
        val next = HeavyThing.entries.firstOrNull { it.kilos > kilos }
        Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
            Column { Name(kilos.weightWords()); Headline(heavy?.second ?: stringResource(R.string.heavy_month), lines = 1) }
            if (heavy?.first?.isDrawn == true) VehicleDrawing(heavy.first, vehicleColors(), Modifier.align(Alignment.CenterHorizontally).then(heavy.first.fit(size)))
            if (next != null) Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
                LionProgressBar((kilos / next.kilos).toFloat(), color = LionTheme.colors.Chart, height = LionSpace.x8)
                Note(stringResource(R.string.widget_heavy_next, next.label.lowercase(), (next.kilos - kilos).weighed(0)), color = LionTheme.colors.TextSecondary)
            }
        }
        return@Widget
    }
    if (heavy?.first?.isDrawn == true) VehicleDrawing(heavy.first, vehicleColors(), Modifier.align(Alignment.CenterEnd).padding(end = LionSpace.x14).then(heavy.first.fit(BlockSize.Wide)))
    else if (heavy != null) Icon(heavy.first.icon, null, Modifier.align(Alignment.CenterEnd).padding(end = LionSpace.x24).size(LionSize.Tile), LionTheme.colors.TextPrimary)
    Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.Center) {
        Name(kilos.weightWords())
        Headline(heavy?.second ?: stringResource(R.string.heavy_month), Modifier.fillMaxWidth(0.56f), lines = 2, style = LionType.section)
        heavy?.let { (thing) -> Note(stringResource(R.string.heavy_weighs, thing.kilos.weighed(0)), Modifier.fillMaxWidth(0.56f), LionTheme.colors.TextSecondary) }
    }
}

// Los entrenos

/** Cuántos entrenos, cuánto tiempo y de qué fueron. */
@Composable
fun WorkoutsWidget(size: BlockSize, count: Int, seconds: Long, routines: List<RoutineLook>, onClick: () -> Unit) = Widget(size, onClick) {
    Column(Modifier.fillMaxSize().padding(Inside)) {
        Name(stringResource(R.string.nav_workouts_short))
        Big(count.toString(), size, unit = durationText(seconds))
        Spacer(Modifier.weight(1f))
        if (size == BlockSize.Large) routines.distinctBy { it.name }.take(4).forEach { routine ->
            Row(Modifier.fillMaxWidth().padding(top = LionSpace.x8), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                RoutineMedal(routine, size = LionSize.Small)
                Text(routine.name, Modifier.weight(1f), LionTheme.colors.TextPrimary, style = LionType.body.copy(fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Note(routines.count { it.name == routine.name }.toString())
            }
        }
        else Marks(routines, if (size == BlockSize.Small) MarksInCell else MarksInCell * 2) { routine, side -> RoutineMedal(routine, size = side) }
    }
}

// Los récords

@Composable
fun RecordsWidget(size: BlockSize, look: BlockLook?, records: List<LiftRecord>, days: String, onClick: () -> Unit) = Widget(size, onClick) {
    val gold = LionTheme.colors.RoutineOchre
    if (records.isEmpty()) Column(Modifier.padding(Inside)) {
        Name(stringResource(R.string.stats_records))
        Big("0", size)
        Note(stringResource(R.string.widget_records_soon), color = LionTheme.colors.TextSecondary, lines = 2)
    } else if (size == BlockSize.Small) {
        val last = records.maxBy { it.date }
        when (look) {
            BlockLook.Days -> {
                val today = remember { LocalDate.now() }
                val byDay = remember(records) { records.groupingBy { ChronoUnit.DAYS.between(it.date.toLocalDate(), today).toInt() }.eachCount().filterKeys { it in 0 until RecordDays } }
                val count = byDay.values.sum()
                Column(Modifier.fillMaxSize().padding(Inside)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) { Text(count.toString(), style = LionType.figure, color = LionTheme.colors.TextPrimary, maxLines = 1); Note(pluralStringResource(R.plurals.widget_records_month, count), lines = 2) }
                    RecordDots(byDay, Modifier.fillMaxWidth().weight(1f).padding(top = LionSpace.x8))
                }
            }
            BlockLook.Last -> {
                ExerciseMark(last.exercise.displayName(), last.exercise.work, gold, Modifier.align(Alignment.BottomEnd).padding(LionSpace.x14), size = LionSize.Medium)
                Column(Modifier.fillMaxSize().padding(Inside)) {
                    Name(stringResource(R.string.widget_record_last))
                    Note(last.exercise.displayName(), Modifier.fillMaxWidth(), lines = 1)
                    Spacer(Modifier.weight(1f))
                    Headline(last.mark.text(), Modifier.fillMaxWidth(0.72f), LionTheme.colors.GoldText, LionType.tile)
                }
            }
            else -> {
                GoldPlate(last.exercise.displayName(), last.exercise.work, records.size - 1, PlateSize, Modifier.align(Alignment.CenterEnd).padding(end = LionSpace.x10).offset(y = LionSpace.x6))
                Column(Modifier.padding(Inside).fillMaxWidth(0.44f)) { Name(stringResource(R.string.stats_records)); Big(records.size.toString(), size); Note(days, lines = 2) }
            }
        }
    } else Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
        Row { Name(stringResource(R.string.widget_last_marks), Modifier.weight(1f)); if (size == BlockSize.Large) Name("${records.size} $days") }
        records.take(if (size == BlockSize.Large) 4 else 2).forEach { record ->
            Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
                ExerciseMark(record.exercise.displayName(), record.exercise.work, gold, size = if (size == BlockSize.Large) LionSize.Medium else LionSize.Small)
                Column(Modifier.weight(1f)) {
                    Text(record.exercise.displayName(), style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    record.before?.let { Text(stringResource(R.string.widget_before, it.text()), style = LionType.caption, color = LionTheme.colors.TextSecondary, maxLines = 1) }
                }
                Text(record.mark.text(), style = LionType.number, color = LionTheme.colors.GoldText, maxLines = 1)
            }
        }
    }
}

private val PlateSize = 82.dp
private const val RecordDays = 30
private const val RecordRows = 3

/** Los últimos treinta días, con un punto de oro en los que cayó algún récord: más grande, si fueron varios. */
@Composable
private fun RecordDots(byDay: Map<Int, Int>, modifier: Modifier) {
    val gold = LionTheme.colors.Gold
    val rest = LionTheme.colors.TextTertiary.copy(alpha = LionVeil.Half)
    Canvas(modifier.clearAndSetSemantics { }) {
        val columns = RecordDays / RecordRows
        val step = Offset(size.width / columns, size.height / RecordRows)
        repeat(RecordDays) { index ->
            val at = Offset((index % columns + 0.5f) * step.x, (index / columns + 0.5f) * step.y)
            val count = byDay[RecordDays - 1 - index] ?: 0
            if (count > 0) drawCircle(gold, (5f + count.coerceAtMost(3)).dp.toPx(), at) else drawCircle(rest, 2.5.dp.toPx(), at)
        }
    }
}

// El peso

/** El último peso y hacia dónde va. Grande, con la meta y lo que cambia cada semana. */
@Composable
fun WeightWidget(size: BlockSize, weights: List<BodyMeasurementEntity>, goal: Double?, onAdd: () -> Unit, onOpen: () -> Unit) = Widget(size, onOpen) {
    val shown = weights.takeLast(WeightsShown)
    val last = weights.lastOrNull()
    val before = weights.reference()
    val name = stringResource(R.string.body_weight)
    val change = if (last != null && before != null) last.value - before.value else null
    val days = if (last != null && before != null) (last.day - before.day).toInt() else 0
    val changeText = change?.let { if (abs(it) < 0.05) stringResource(R.string.home_weight_same) else pluralStringResource(R.plurals.home_weight_change, days, "${it.signedWeight()} ${Units.weight}", days) }
    val area: @Composable (Modifier) -> Unit = { if (shown.size > 1) LionArea(shown.map { it.value }, name, it, days = shown.map { it.day }, least = 1.0) }
    when (size) {
        BlockSize.Small -> area(Modifier.align(Alignment.BottomStart).fillMaxWidth().height(SmallChart))
        BlockSize.Wide -> area(Modifier.align(Alignment.BottomEnd).fillMaxWidth(0.52f).fillMaxHeight(0.74f))
        BlockSize.Large -> area(Modifier.align(BiasAlignment(0f, 0.24f)).fillMaxWidth().fillMaxHeight(0.32f))
    }
    Column(Modifier.padding(Inside)) {
        Name(name)
        if (last == null) Headline(stringResource(R.string.widget_weight_none), Modifier.fillMaxWidth(0.62f).padding(top = LionSpace.x4), style = LionType.section, lines = 2)
        else Big(last.value.localWeight(1), size, unit = if (size == BlockSize.Small) null else Units.weight)
        if (last == null) Unit
        else if (size != BlockSize.Small && changeText != null) Note(changeText, color = LionTheme.colors.PositiveText)
    }
    LionIconButton(UiIcons.Plus, stringResource(R.string.body_log), onAdd, Modifier.align(Alignment.TopEnd).padding(LionSpace.x10), LionSize.Medium, background = LionTheme.colors.Cta, tint = LionTheme.colors.OnCta)
    if (size == BlockSize.Large) Row(Modifier.align(Alignment.BottomCenter).padding(LionSpace.x12), horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        Told(stringResource(R.string.widget_goal), goal?.let { it.weighed(1) } ?: "–", Modifier.weight(1f))
        Told(stringResource(R.string.widget_each_week), if (change != null && days >= 7) "${(change / days * 7).signedWeight(2)} ${Units.weight}" else "–", Modifier.weight(1f))
    }
}

private const val WeightsShown = 12

@Composable
internal fun Told(label: String, value: String, modifier: Modifier) = Column(modifier.clip(LionShapes.Tile).background(LionTheme.colors.Cell).padding(horizontal = LionSpace.x12, vertical = LionSpace.x8)) {
    Text(label, style = LionType.caption, color = LionTheme.colors.TextSecondary, maxLines = 1)
    Text(value, style = LionType.number, color = LionTheme.colors.TextPrimary, maxLines = 1)
}

// Los músculos

/** Cuántos músculos llegan a su meta esta semana, y a cuáles les falta. */
@Composable
fun MusclesWidget(size: BlockSize, sets: List<GoalProgress>, work: BodyWork, onClick: () -> Unit) = Widget(size, onClick) {
    val reached = sets.count { it.state != GoalState.Short }
    val short = sets.filter { it.state == GoalState.Short }.sortedByDescending { it.sets / it.goal.from.coerceAtLeast(1) }
    when (size) {
        BlockSize.Small -> {
            // Uno entero dice más que dos cortados por el borde
            BestSide(work, null, Modifier.align(Alignment.CenterEnd).padding(end = LionSpace.x18).height(SmallBodies))
            Column(Modifier.padding(Inside)) {
                Name(stringResource(R.string.block_muscles_short))
                Headline(stringResource(R.string.log_of, reached, sets.size), Modifier.fillMaxWidth(0.52f), style = LionType.figure)
                Note(stringResource(R.string.widget_at_goal), color = LionTheme.colors.TextSecondary)
            }
        }
        BlockSize.Wide -> Row(Modifier.fillMaxSize().padding(Inside), horizontalArrangement = Arrangement.spacedBy(LionSpace.x14), verticalAlignment = Alignment.CenterVertically) {
            BothSides(work, null, Modifier.height(SmallBodies))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                Name(stringResource(if (short.isEmpty()) R.string.widget_all_done else R.string.widget_left_to_do))
                short.ifEmpty { sets }.take(2).forEach { GoalLine(it) }
            }
        }
        BlockSize.Large -> Row(Modifier.fillMaxSize().padding(Inside), horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            BothSides(work, null, Modifier.weight(1.1f, fill = false).fillMaxHeight())
            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
                Name("${stringResource(R.string.block_muscles_short)}, ${stringResource(R.string.log_of, reached, sets.size)}")
                (short + sets.filter { it.state != GoalState.Short }).take(GoalsShown).forEach { GoalLine(it) }
            }
        }
    }
}

private val SmallBodies = 100.dp
private const val GoalsShown = 5

@Composable
private fun GoalLine(progress: GoalProgress) = Column(Modifier.semantics(mergeDescendants = true) {}, verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
    val color = progress.goalColor()
    Row {
        Text(progress.muscle.label, Modifier.weight(1f), LionTheme.colors.TextPrimary, style = LionType.control, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(stringResource(R.string.plan_of, progress.sets.toDouble().localText(1), progress.goal.from), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = color, maxLines = 1)
    }
    LionProgressBar(progress.sets / progress.goal.from.coerceAtLeast(1), color = color)
}

// La constancia

/** La semana con su plan; pequeña, cuántos van y qué días; grande, el mes con lo que se hizo cada uno. [plan] y [done], de lunes a domingo. */
@Composable
fun WeekWidget(
    size: BlockSize, look: BlockLook?, week: List<Boolean>, today: Int, plan: List<RoutineLook?>?, done: List<Boolean>, trained: List<RoutineLook?>, kilos: List<Double>, month: Map<LocalDate, RoutineLook>,
    /** Lo que suma la semana y las semanas seguidas que se llevan. */
    sums: WeekSummary?, streak: Int, onClick: () -> Unit
) = if (size == BlockSize.Wide && look == BlockLook.Capsule) WeekCapsule(week, today, plan, done, trained, sums, streak, onClick) else Widget(size, onClick) {
    val colors = LionTheme.colors
    when (size) {
        BlockSize.Small -> Column(Modifier.fillMaxSize().padding(horizontal = LionSpace.x12, vertical = LionSpace.x12), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)) {
            val asked = plan?.count { it != null } ?: 0
            val made = week.count { it }
            val byKilos = look == BlockLook.ByKilos
            Row(Modifier.padding(horizontal = LionSpace.x4)) {
                Name(stringResource(R.string.widget_your_week), Modifier.weight(1f))
                Note(if (byKilos) kilos.sum().weighed(0) else if (asked > 0) stringResource(R.string.log_of, made, asked) else made.toString())
            }
            // Lo que falta se espera como la última vez: así se ve también lo que queda por levantar
            val sizes = List(7) { day -> if (week[day]) kilos.getOrNull(day) ?: 0.0 else plan?.getOrNull(day)?.let { it.last?.kilos ?: it.plannedKilos } ?: 0.0 }
            val most = sizes.max().coerceAtLeast(1.0)
            Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(LionSpace.x4), verticalAlignment = Alignment.Bottom) {
                repeat(7) { day ->
                    val isDone = week[day]
                    val routine = (if (isDone) trained.getOrNull(day) else null) ?: plan?.getOrNull(day)?.takeUnless { done.getOrNull(day) == true && !isDone }
                    DayPill(weekDayLetter(day), routine, isDone, day == today, Modifier.weight(1f).fillMaxHeight(if (!byKilos) 1f else if (routine == null) RestPill else (LeastPill + (1 - LeastPill) * (sizes[day] / most).toFloat())))
                }
            }
        }
        BlockSize.Wide -> Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
            val asked = plan?.count { it != null } ?: 0
            Row { Name(stringResource(R.string.widget_your_week), Modifier.weight(1f)); Note(if (asked > 0) stringResource(R.string.log_of, week.count { it }, asked) else week.count { it }.toString()) }
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                repeat(7) { day ->
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                        Text(weekDayLetter(day), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = if (day == today) colors.TextPrimary else colors.TextSecondary)
                        val routine = plan?.getOrNull(day)
                        if (routine != null) RoutineMedal(routine, size = LionSize.Medium, resting = done.getOrNull(day) != true, isDone = done.getOrNull(day) == true)
                        else DayDot(if (day == today) stringResource(R.string.home_today) else null, week[day], day == today, LionSize.Medium)
                    }
                }
            }
            WeekSums(sums, streak, colors.TextPrimary, colors.TextSecondary)
        }
        BlockSize.Large -> Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
            val day = LocalDate.now()
            val first = day.withDayOfMonth(1)
            Row { Name(first.text("LLLL", appLocale).replaceFirstChar { it.uppercase() }, Modifier.weight(1f)); Name(pluralStringResource(R.plurals.share_total_workouts_short, month.size, month.size)) }
            val start = first.weekStart()
            val weeks = (ChronoUnit.DAYS.between(start, first.plusMonths(1).minusDays(1)) / 7).toInt() + 1
            repeat(weeks) { week ->
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    repeat(7) { column ->
                        val date = start.plusDays(week * 7L + column)
                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            if (date.month == first.month) month[date]?.let { RoutineMedal(it, size = MonthDot) } ?: DayDot(date.dayOfMonth.toString(), false, date == day, MonthDot)
                        }
                    }
                }
            }
        }
    }
}

/** Lo que suma la semana, en una línea: kilos, series, tiempo y racha. Sin nada hecho no hay nada que sumar. */
@Composable
private fun WeekSums(sums: WeekSummary?, streak: Int, ink: Color, pale: Color, modifier: Modifier = Modifier) {
    if (sums == null || sums.workouts == 0) return
    val facts = listOfNotNull(
        (sums.volumeKg.inShownWeight().localText(0) to Units.weight).takeIf { sums.volumeKg > 0 }, "${sums.sets}" to pluralStringResource(R.plurals.phone_sets_word, sums.sets), "${sums.seconds / 60}" to "min",
        ("$streak" to stringResource(R.string.phone_streak_word)).takeIf { streak > 0 }
    )
    Row(modifier.fillMaxWidth(), Arrangement.SpaceEvenly) {
        facts.forEach { (figure, word) ->
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                Text(figure, Modifier.alignByBaseline(), ink, style = LionType.control.copy(fontWeight = FontWeight.Bold), maxLines = 1)
                Text(word, Modifier.alignByBaseline(), pale, style = LionType.caption, maxLines = 1)
            }
        }
    }
}

/** La semana como en el reloj: una píldora del color de lo que toca hoy, con los siete días y lo que suman. */
@Composable
private fun WeekCapsule(week: List<Boolean>, today: Int, plan: List<RoutineLook?>?, done: List<Boolean>, trained: List<RoutineLook?>, sums: WeekSummary?, streak: Int, onClick: () -> Unit) {
    val colors = LionTheme.colors
    val accent = (trained.getOrNull(today) ?: plan?.getOrNull(today) ?: plan?.firstNotNullOfOrNull { it } ?: trained.firstNotNullOfOrNull { it })?.color ?: colors.RoutineFull
    val pale = lerp(colors.OnDark, accent, 0.26f)
    val asked = plan?.count { it != null } ?: 0
    val made = week.count { it }
    Column(
        Modifier.fillMaxWidth().height(BlockSize.Wide.height()).pressable(onClick, scaleDown = LionTheme.tokens.motion.pressWide).clip(CircleShape)
            .background(Brush.linearGradient(listOf(lerp(colors.Ink, accent, 0.64f).asGround(), lerp(colors.Ink, accent, 0.3f).asGround()))).edged(CircleShape, accent).padding(vertical = LionSpace.x10),
        Arrangement.SpaceBetween, Alignment.CenterHorizontally
    ) {
        Text(stringResource(R.string.week_capsule, if (asked > 0) stringResource(R.string.log_of, made, asked) else made.toString()), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = colors.OnDark, maxLines = 1)
        Row(Modifier.fillMaxWidth().padding(horizontal = LionSpace.x18)) {
            repeat(7) { day ->
                val isDone = week[day]
                // Lo del plan que se cumplió otro día ya no falta
                val routine = trained.getOrNull(day) ?: plan?.getOrNull(day)?.takeUnless { done.getOrNull(day) == true && !isDone }
                Column(Modifier.weight(1f), Arrangement.spacedBy(LionSpace.x2), Alignment.CenterHorizontally) {
                    val ring = if (day == today) Modifier.border(2.dp, colors.OnDark, CircleShape).padding(LionSpace.x2) else Modifier.padding(LionSpace.x2)
                    Box(ring) {
                        if (routine != null) RoutineMedal(routine, Modifier.alpha(if (isDone || day == today) 1f else 0.42f), size = LionSize.Small)
                        else Box(Modifier.size(LionSize.Small).background(colors.OnDark.copy(alpha = 0.12f), CircleShape))
                    }
                    Text(weekDayLetter(day), style = LionType.caption.copy(fontWeight = FontWeight.Bold), color = if (day == today) colors.OnDark else pale, maxLines = 1)
                }
            }
        }
        WeekSums(sums, streak, colors.OnDark, pale, Modifier.padding(horizontal = LionSpace.x32))
    }
}

private val MonthDot = 34.dp

/** Un día de descanso ocupa lo justo para su letra, y el entreno con menos kilos, lo justo para verlo. */
private const val RestPill = 0.3f
private const val LeastPill = 0.5f

/** Un día en una píldora de pie: su letra y, debajo, el cuerpo de lo que se hizo o de lo que toca. */
@Composable
private fun DayPill(letter: String, routine: RoutineLook?, isDone: Boolean, isToday: Boolean, modifier: Modifier) {
    val colors = LionTheme.colors
    val isFull = isDone || isToday && routine == null
    val ground = if (isDone) routine?.color ?: colors.SuccessFill else if (isToday && routine == null) colors.TextPrimary else colors.Cell
    val ink = if (isDone) colors.OnDark else if (isToday && routine == null) colors.Background else if (isToday) colors.TextPrimary else colors.TextSecondary
    Box((if (isDone) modifier.poster(ground, LionShapes.Pill) else modifier.clip(LionShapes.Pill).background(ground)).then(if (isToday && !isFull) Modifier.border(1.5.dp, colors.TextPrimary, LionShapes.Pill) else Modifier).semantics(mergeDescendants = true) { routine?.let { contentDescription = "$letter, ${it.name}" } }, Alignment.TopCenter) {
        if (routine != null && routine.kind != RoutineKind.Other) BodyPill(routine.shape, ground, Modifier.fillMaxSize().padding(top = LionSpace.x16), resting = !isDone, kind = routine.kind)
        else Box(Modifier.fillMaxSize().padding(top = LionSpace.x14), Alignment.Center) { if (isDone) Icon(UiIcons.Check, null, tint = ink, modifier = Modifier.size(LionIcon.Tiny)) else Box(Modifier.size(LionSpace.x6).clip(CircleShape).background(ink)) }
        Text(letter, Modifier.padding(top = LionSpace.x2), ink, style = LionType.caption.copy(fontWeight = FontWeight.Bold), maxLines = 1)
    }
}

@Composable
private fun DayDot(text: String?, trained: Boolean, isToday: Boolean, size: Dp) {
    val colors = LionTheme.colors
    Box(Modifier.size(size).clip(CircleShape).background(if (trained) colors.SuccessFill else if (isToday) colors.TextPrimary else colors.Cell), contentAlignment = Alignment.Center) {
        if (trained) Icon(UiIcons.Check, null, tint = colors.OnDark, modifier = Modifier.size(size * 0.5f))
        else Text(text ?: "·", style = LionType.caption.copy(fontWeight = FontWeight.Bold), color = if (isToday) colors.Background else colors.TextSecondary, maxLines = 1)
    }
}

// Los retos

@Composable
fun ChallengesWidget(size: BlockSize, look: BlockLook?, challenges: List<Challenge>, today: LocalDate, onClick: () -> Unit) = Widget(size, onClick) {
    val colors = LionTheme.colors
    val left = today.lengthOfMonth() - today.dayOfMonth
    val name = stringResource(R.string.widget_challenges_of, today.text("LLLL", appLocale))
    val leftText = pluralStringResource(R.plurals.widget_days_left, left, left)
    when (size) {
        BlockSize.Small -> {
            val done = challenges.count { it.isDone }
            val count = stringResource(R.string.log_of, done, challenges.size)
            // El que está más cerca de cumplirse; con todos hechos, el primero
            val closest = challenges.filterNot { it.isDone }.maxByOrNull { it.progress } ?: challenges.firstOrNull() ?: return@Widget
            when (look) {
                BlockLook.All -> Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
                    Row { Name(stringResource(R.string.widget_challenges), Modifier.weight(1f)); Note(count) }
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) { challenges.forEach { one -> FillingMedal(one.kind.icon, one.kind.color, one.progress, LionSize.Small, Modifier.semantics { contentDescription = "${one.kind.label}, ${one.value}/${one.goal}" }) } }
                    Note(if (done == challenges.size) stringResource(R.string.widget_challenges_all) else leftText)
                }
                BlockLook.Rings -> {
                    ProgressRings(challenges.map { it.progress to colors.markOf(it.kind.color) }, Modifier.align(Alignment.CenterEnd).padding(end = LionSpace.x12).size(RingsSize))
                    Column(Modifier.padding(Inside).fillMaxWidth(0.42f)) { Name(stringResource(R.string.widget_challenges)); Big(done.toString(), size); Note(stringResource(R.string.widget_of, challenges.size.toString())) }
                }
                else -> {
                    FillingMedal(closest.kind.icon, closest.kind.color, closest.progress, MedalSize, Modifier.align(Alignment.CenterEnd).padding(end = LionSpace.x14))
                    Column(Modifier.fillMaxSize().padding(Inside)) {
                        Name(closest.kind.label)
                        Headline(if (closest.kind == ChallengeKind.Kilos) "${(closest.progress * 100).toInt()}".percent() else closest.value.toString(), Modifier.fillMaxWidth(0.54f), style = LionType.figure)
                        Name(stringResource(R.string.widget_of, if (closest.kind == ChallengeKind.Kilos) closest.goal.toDouble().weighed(0) else closest.goal.toDouble().localText(0)))
                        Spacer(Modifier.weight(1f))
                        Note(if (closest.isDone) stringResource(R.string.widget_challenges_all) else leftText)
                    }
                }
            }
        }
        BlockSize.Wide -> Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
            Row { Name(name, Modifier.weight(1f)); Name(leftText) }
            Row {
                challenges.forEach { one ->
                    Column(Modifier.weight(1f).semantics(mergeDescendants = true) { contentDescription = one.kind.label }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                        FillingMedal(one.kind.icon, one.kind.color, one.progress, LionSize.Thumb)
                        Text(if (one.isDone) stringResource(R.string.widget_done) else one.value.toDouble().localText(0), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = if (one.isDone) colors.PositiveText else colors.TextPrimary, maxLines = 1)
                    }
                }
            }
        }
        BlockSize.Large -> Column(Modifier.fillMaxSize().padding(Inside), verticalArrangement = Arrangement.SpaceBetween) {
            Row { Name(name, Modifier.weight(1f)); Name(leftText) }
            challenges.forEach { ChallengeLine(it) }
        }
    }
}

private val MedalSize = 66.dp
private val RingsSize = 100.dp

/** Cada reto, un anillo: el primero, por fuera. */
@Composable
private fun ProgressRings(rings: List<Pair<Float, Color>>, modifier: Modifier) {
    val track = LionTheme.colors.Track
    Canvas(modifier.clearAndSetSemantics { }.drawnOnce()) {
        val line = size.minDimension * 0.085f
        rings.forEachIndexed { index, (progress, color) ->
            val inset = line / 2 + index * line * 1.3f
            val area = Size(size.minDimension - inset * 2, size.minDimension - inset * 2)
            drawArc(track, 0f, 360f, false, Offset(inset, inset), area, style = Stroke(line))
            if (progress > 0f) drawArc(color, -90f, 360f * progress, false, Offset(inset, inset), area, style = Stroke(line, cap = StrokeCap.Round))
        }
    }
}

// Lo que toca

/** La rutina que toca, en pequeño: cuándo, cuál y empezarla. */
@Composable
fun NextWidget(size: BlockSize, routine: RoutineLook, daysAhead: Int, onStart: () -> Unit, onOpen: () -> Unit) =
    PosterCell(size, routine, listOfNotNull(daysAheadText(daysAhead), "${routine.minutes} min".takeIf { size != BlockSize.Small && routine.minutes > 0 }).joinToString(", "), onStart, onOpen)

/** Una rutina en su cartel, del tamaño de un widget. [note] va encima del nombre. */
@Composable
internal fun PosterCell(size: BlockSize, routine: RoutineLook, note: String, onStart: () -> Unit, onOpen: () -> Unit) {
    val ink = LionTheme.colors.OnDark
    val isSmall = size == BlockSize.Small
    val move = rememberPosterMove(routine, BodyPose(if (isSmall) 330.dp else 420.dp, if (isSmall) 0.86f else 0.76f, 0.5f, corner = LionTheme.tokens.card.radius.dp))
    Box(Modifier.travels(routine, move).fillMaxWidth().height(size.height()).pressable(onOpen, scaleDown = LionTheme.tokens.motion.pressWide).poster(routine.color, LionShapes.Card)) {
        BodyPoster(routine.shape, move.pose, kind = routine.kind, isMoving = move.isMoving, tone = routine.color)
        Column(Modifier.staysWith(move).padding(horizontal = LionSpace.x14, vertical = LionSpace.x10)) {
            Text(note, style = LionType.secondary.copy(fontWeight = FontWeight.Bold), color = ink, maxLines = 1)
            Headline(routine.name, Modifier.fillMaxWidth(if (size == BlockSize.Small) 0.68f else 0.6f), ink, if (size == BlockSize.Small) LionType.tile else LionType.figure)
        }
        val start = stringResource(R.string.plans_start)
        if (size == BlockSize.Small) LionIconButton(UiIcons.Play, "$start ${routine.name}", onStart, Modifier.align(Alignment.BottomStart).padding(LionSpace.x10), LionSize.Large, background = ink, tint = LionTheme.colors.Ink)
        else PosterPill(onStart, Modifier.align(Alignment.BottomStart).padding(LionSpace.x10), filled = true) {
            Icon(UiIcons.Play, null, tint = it, modifier = Modifier.size(LionIcon.Medium))
            Text(start, style = LionType.body.copy(fontWeight = FontWeight.Bold), color = it)
        }
    }
}
