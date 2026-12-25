package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.calculators.PlateCalculator
import com.schwarckstudio.lionfitness.ui.components.kit.AccordionItem
import com.schwarckstudio.lionfitness.ui.components.kit.Eyebrow
import com.schwarckstudio.lionfitness.ui.components.kit.LionAccordion
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionCell
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionEasing
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.components.kit.rememberLionHaptics
import com.schwarckstudio.lionfitness.ui.theme.LionColors
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.ui.theme.plateColor
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.localWeight
import com.schwarckstudio.lionfitness.util.tidyKilos
import com.schwarckstudio.lionfitness.util.toKilosOrNull
import com.schwarckstudio.lionfitness.util.toLocalText
import com.schwarckstudio.lionfitness.util.weighed
import com.schwarckstudio.lionfitness.util.weightNumber

/** Las barras y cómo las llaman en el gimnasio. */
private val BAR_NAMES get() = PlateCalculator.BARS.zip(
    listOf(
        R.string.plates_bar_olympic, R.string.plates_bar_women, R.string.plates_bar_ez,
        R.string.plates_bar_short, R.string.plates_bar_technique, R.string.plates_bar_dumbbell
    )
)

private class Plate(val height: Dp, val width: Dp, val color: Color)

private fun LionColors.plate(weight: Double): Plate {
    val (height, width) = when {
        weight >= 22 -> 132.dp to 26.dp
        weight >= 18 -> 132.dp to 24.dp
        weight >= 15 -> 116.dp to 22.dp
        weight >= 10 -> 98.dp to 22.dp
        weight >= 4.5 -> 80.dp to 20.dp
        weight >= 2.2 -> 64.dp to 20.dp
        else -> 52.dp to 26.dp
    }
    return Plate(height, width, plateColor(weight))
}

/**
 * Qué discos van a cada lado de la barra para llegar a un peso. También al revés: tocando un disco se pone, tocando uno de la barra se
 * quita, y dice cuánto se lleva puesto. Con [onUse], lo que haya se lleva a la serie.
 */
@Composable
fun PlateCalculatorSheet(
    initialWeight: Double, bar: Double, available: Set<Double>, onBarChange: (Double) -> Unit, onAvailableChange: (Set<Double>) -> Unit, onDismiss: () -> Unit, onUse: ((Double) -> Unit)? = null
) = LionSheet(onDismiss, title = stringResource(R.string.plates_title), subtitle = stringResource(R.string.plates_subtitle)) {
    val colors = LionTheme.colors
    val locale = appLocale
    val haptics = rememberLionHaptics()
    var target by rememberSaveable { mutableDoubleStateOf(initialWeight.takeIf { it > 0 } ?: StartWeight) }
    // Lo que se ha puesto a mano manda hasta que se gira la rueda: dos de 10 pesan lo mismo que uno de 20, pero no son lo mismo
    var byHand by remember { mutableStateOf<List<Double>?>(null) }
    val plates = byHand ?: remember(target, bar, available) { PlateCalculator.calculatePlates(target, bar, available.toList()) }
    val loaded = (bar + plates.sum() * 2).tidyKilos()
    val total = if (byHand != null) loaded else target
    fun load(next: List<Double>) {
        haptics.tick()
        byHand = next.sortedDescending()
        target = (bar + next.sum() * 2).tidyKilos()
    }
    fun aim(kilos: Double) = kilos.also { byHand = null; target = it }

    Barbell(plates, Modifier.padding(top = LionSpace.x4)) { load(plates - it) }
    PlateTally(plates, Modifier.fillMaxWidth().padding(top = LionSpace.x12, bottom = LionSpace.x14))
    Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x10), verticalAlignment = Alignment.CenterVertically) {
        WheelInput(
            SetFigure(
                label = stringResource(R.string.plates_total, Units.weight), unit = Units.weight, text = total.weightNumber(locale), lessDescription = stringResource(R.string.train_weight_less), moreDescription = stringResource(R.string.train_weight_more),
                keyboard = KeyboardType.Decimal, ime = ImeAction.Done, onType = { typed -> aim(typed.toKilosOrNull() ?: 0.0) },
                after = { total.weightAfter(it, bar)?.weightNumber(locale) }, put = { aim(total.weightAfter(it, bar) ?: bar).weightNumber(locale) }, step = Units.weightStep.toLocalText(locale)
            ), Modifier.weight(1.3f)
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
            LoadLine(stringResource(R.string.plates_each_side), plates.sum())
            LoadLine(stringResource(R.string.plates_bar), bar)
        }
    }
    AnimatedVisibility(total > 0 && loaded != total) {
        Text(
            stringResource(if (total < bar) R.string.plates_below_bar else R.string.plates_closest, loaded.weighed()), Modifier.fillMaxWidth().padding(top = LionSpace.x8),
            colors.WarningText, style = LionType.secondary, textAlign = TextAlign.Center
        )
    }
    PlateRack(available, Modifier.padding(top = LionSpace.x16)) { if (plates.size < MostPerSide) load(plates + it) else haptics.reject() }
    Text(stringResource(R.string.plates_by_hand), Modifier.fillMaxWidth().padding(top = LionSpace.x8), colors.TextSecondary, style = LionType.caption, textAlign = TextAlign.Center)
    if (onUse != null) LionButton(stringResource(R.string.plates_use, loaded.weighed()), { onUse(loaded) }, Modifier.fillMaxWidth().padding(top = LionSpace.x16), icon = UiIcons.Check)
    // Lo que hay en el gimnasio se dice una vez: no estorba lo de cada día
    LionAccordion(
        listOf(
            AccordionItem(stringResource(R.string.gym_plates), UiIcons.Barbell, stringResource(R.string.gym_plates_now, bar.weighed(), available.max().weighed())) {
                Eyebrow(stringResource(R.string.plates_bar), Modifier.padding(start = LionSpace.x4, bottom = LionSpace.x8))
                BarChips(bar) { byHand = null; onBarChange(it) }
                Eyebrow(stringResource(R.string.plates_available), Modifier.padding(start = LionSpace.x4, top = LionSpace.x16, bottom = LionSpace.x8))
                PlateChips(available) { byHand = null; onAvailableChange(it) }
            }
        ), Modifier.padding(top = LionSpace.x8)
    )
}

/** Con lo que se empieza si no hay peso puesto. */
private const val StartWeight = 60.0

/** Lo que cabe en la manga de una barra. */
private const val MostPerSide = 10

/** Un peso de los que suman el total. */
@Composable
private fun LoadLine(label: String, kilos: Double) = Row(
    Modifier.fillMaxWidth().clip(LionShapes.Pill).background(LionTheme.colors.Cell).padding(horizontal = LionSpace.x16, vertical = LionSpace.x10), Arrangement.SpaceBetween, Alignment.CenterVertically
) {
    Text(label, color = LionTheme.colors.TextSecondary, style = LionType.secondary, maxLines = 1)
    Text(kilos.weighed(), color = LionTheme.colors.TextPrimary, style = LionType.body.copy(fontWeight = FontWeight.Bold), maxLines = 1)
}

/** Lo mismo con palabras: cuántos de cada uno, con su color delante. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlateTally(plates: List<Double>, modifier: Modifier = Modifier) = FlowRow(
    modifier, horizontalArrangement = Arrangement.spacedBy(LionSpace.x6, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(LionSpace.x6)
) {
    if (plates.isEmpty()) Text(stringResource(R.string.plates_empty), Modifier.padding(vertical = LionSpace.x4), LionTheme.colors.TextPrimary, style = LionType.title)
    plates.groupingBy { it }.eachCount().forEach { (weight, count) ->
        Row(Modifier.clip(LionShapes.Pill).background(LionTheme.colors.Cell).padding(horizontal = LionSpace.x12, vertical = LionSpace.x6), Arrangement.spacedBy(LionSpace.x6), Alignment.CenterVertically) {
            Box(Modifier.size(LionSpace.x10).clip(CircleShape).background(LionTheme.colors.plate(weight).color).border(1.dp, LionTheme.colors.TextPrimary.copy(alpha = LionVeil.Light), CircleShape))
            Text("$count × ${weight.localWeight()}", color = LionTheme.colors.TextPrimary, style = LionType.control.copy(fontWeight = FontWeight.Bold))
        }
    }
}

/** Los discos que hay, vistos de frente: tocar uno lo pone en la barra, uno a cada lado. */
@Composable
private fun PlateRack(available: Set<Double>, modifier: Modifier = Modifier, onAdd: (Double) -> Unit) = Row(modifier.fillMaxWidth(), Arrangement.spacedBy(LionSpace.x6, Alignment.CenterHorizontally), Alignment.CenterVertically) {
    available.sortedDescending().forEach { weight ->
        val color = LionTheme.colors.plate(weight).color
        val ink = if (color.luminance() > 0.35f) LionTheme.colors.Ink else LionTheme.colors.OnDark
        val label = stringResource(R.string.plates_add, weight.weighed())
        val rim = LionTheme.colors.TextPrimary.copy(alpha = LionVeil.Light)
        Box(
            Modifier.weight(1f, fill = false).widthIn(max = LionSize.Tile).aspectRatio(1f).pressable({ onAdd(weight) }).clearAndSetSemantics { contentDescription = label; role = Role.Button; onClick { onAdd(weight); true } }.drawBehind {
                drawCircle(color)
                drawCircle(rim, style = Stroke(1.dp.toPx()), radius = size.minDimension / 2 - 0.5.dp.toPx())
                drawCircle(ink.copy(alpha = 0.22f), size.minDimension * 0.4f, style = Stroke(1.5.dp.toPx()))
            }, Alignment.Center
        ) { Text(weight.localWeight(), color = ink, style = LionType.micro.copy(fontWeight = FontWeight.Bold), maxLines = 1, softWrap = false) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BarChips(bar: Double, onChange: (Double) -> Unit) = FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
    BAR_NAMES.forEach { (weight, name) -> LionChip("${stringResource(name)} · ${weight.weighed()}", selected = bar == weight, onClick = { onChange(weight) }) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlateChips(available: Set<Double>, onChange: (Set<Double>) -> Unit) = FlowRow(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
    PlateCalculator.PLATES.forEach { weight ->
        val has = weight in available
        // Sin ningún disco no hay nada que calcular: el último no se puede quitar
        LionChip(weight.localWeight(), selected = has, onClick = { if (!has) onChange(available + weight) else if (available.size > 1) onChange(available - weight) })
    }
}

/** Lo que hay en el gimnasio de cada quien, sin nada que calcular. La barra de arriba lleva puesto uno de cada disco que se tiene. */
@Composable
fun GymPlatesSheet(bar: Double, available: Set<Double>, onBarChange: (Double) -> Unit, onAvailableChange: (Set<Double>) -> Unit, onDismiss: () -> Unit) =
    LionSheet(onDismiss, title = stringResource(R.string.gym_plates), subtitle = stringResource(R.string.gym_plates_note)) {
        LionCell(Modifier.fillMaxWidth()) { Barbell(available.sortedDescending()) }
        Eyebrow(stringResource(R.string.plates_bar), Modifier.padding(start = LionSpace.x4, top = LionSpace.x16, bottom = LionSpace.x8))
        BarChips(bar, onBarChange)
        Eyebrow(stringResource(R.string.plates_available), Modifier.padding(start = LionSpace.x4, top = LionSpace.x16, bottom = LionSpace.x8))
        PlateChips(available, onAvailableChange)
    }

/** Media barra: el eje, el tope y los discos, del más pesado al más ligero, que entran y salen por la punta. Con [onRemove], tocar uno lo quita. */
@Composable
private fun Barbell(plates: List<Double>, modifier: Modifier = Modifier, onRemove: ((Double) -> Unit)? = null) {
    val steel = LionTheme.colors.TextPrimary
    val motion = LionTheme.tokens.motion
    BoxWithConstraints(modifier.fillMaxWidth().height(BarbellHeight)) {
        // Con muchos discos se estrechan: la barra nunca se sale de la hoja
        val wanted = plates.sumOf { (LionTheme.colors.plate(it).width + PlateGap).value.toDouble() }.dp
        val fit = ((maxWidth - ShaftLeast - CollarWidth - SleeveEnd) / wanted.coerceAtLeast(1.dp)).coerceAtMost(1f)
        Row(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterVertically) {
            Box(Modifier.weight(1f).height(9.dp).background(steelBrush(steel, 0.3f), RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp)))
            Box(Modifier.size(CollarWidth, 34.dp).background(steelBrush(steel, 0.42f), RoundedCornerShape(3.dp)))
            PlateCalculator.PLATES.forEach { weight ->
                val count = plates.count { it == weight }
                repeat(MostPerSide * 2) { index ->
                    AnimatedVisibility(
                        index < count, enter = expandHorizontally(spring(motion.slideDamping, motion.slideStiffness), Alignment.Start) + slideInHorizontally(tween(motion.medium, easing = LionEasing)) { it * 4 } + fadeIn(tween(motion.quick)),
                        exit = shrinkHorizontally(tween(motion.short, easing = LionEasing), Alignment.Start) + slideOutHorizontally(tween(motion.short)) { it * 3 } + fadeOut(tween(motion.quick))
                    ) { PlateOnBar(weight, fit, onRemove) }
                }
            }
            Box(Modifier.padding(start = PlateGap).width(SleeveEnd).height(15.dp).background(steelBrush(steel, 0.36f), RoundedCornerShape(topEnd = 5.dp, bottomEnd = 5.dp)))
        }
    }
}

private val BarbellHeight = 140.dp
private val PlateGap = 2.dp
private val CollarWidth = 9.dp
private val SleeveEnd = 46.dp

/** Lo que se ve siempre del eje. */
private val ShaftLeast = 56.dp

/** Un cilindro de metal: la luz le da por arriba. */
private fun steelBrush(steel: Color, alpha: Float) = Brush.verticalGradient(0f to steel.copy(alpha = alpha * 0.7f), 0.3f to steel.copy(alpha = alpha), 1f to steel.copy(alpha = alpha * 0.45f))

/** Un disco de canto, con su llanta y su peso. */
@Composable
private fun PlateOnBar(weight: Double, fit: Float, onRemove: ((Double) -> Unit)?) {
    val plate = LionTheme.colors.plate(weight)
    val ink = if (plate.color.luminance() > 0.35f) LionTheme.colors.Ink else LionTheme.colors.OnDark
    val label = stringResource(R.string.plates_remove, weight.weighed())
    val touch = if (onRemove == null) Modifier.clearAndSetSemantics { } else Modifier.pressable({ onRemove(weight) }).clearAndSetSemantics { contentDescription = label; role = Role.Button; onClick { onRemove(weight); true } }
    Box(Modifier.padding(start = PlateGap * fit).then(touch), Alignment.Center) {
        Box(
            Modifier.size(plate.width * fit, plate.height).background(Brush.horizontalGradient(listOf(lerp(plate.color, LionTheme.colors.OnDark, 0.16f), plate.color, lerp(plate.color, LionTheme.colors.Ink, 0.22f))), RoundedCornerShape(6.dp)).drawBehind {
                // La llanta: dos filos que lo separan del de al lado
                val inset = 3.dp.toPx()
                drawLine(ink.copy(alpha = 0.2f), Offset(inset, inset * 2), Offset(inset, size.height - inset * 2), 1.dp.toPx())
                drawLine(ink.copy(alpha = 0.2f), Offset(size.width - inset, inset * 2), Offset(size.width - inset, size.height - inset * 2), 1.dp.toPx())
            }, Alignment.Center
        ) { Text(weight.localWeight(), color = ink, style = LionType.micro, softWrap = false, maxLines = 1) }
    }
}
