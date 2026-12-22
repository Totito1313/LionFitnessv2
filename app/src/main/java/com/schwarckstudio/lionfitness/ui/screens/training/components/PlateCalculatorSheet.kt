package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.calculators.PlateCalculator
import com.schwarckstudio.lionfitness.ui.components.kit.Eyebrow
import com.schwarckstudio.lionfitness.ui.components.kit.LionCell
import com.schwarckstudio.lionfitness.ui.components.kit.LionChip
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.toDecimalOrNull
import com.schwarckstudio.lionfitness.util.toLocalText
import kotlin.math.ceil
import kotlin.math.floor

/** Las barras y cómo las llaman en el gimnasio. */
private val BAR_NAMES = PlateCalculator.BARS.zip(
    listOf(
        R.string.plates_bar_olympic, R.string.plates_bar_women, R.string.plates_bar_ez,
        R.string.plates_bar_short, R.string.plates_bar_technique, R.string.plates_bar_dumbbell
    )
)

/** Los colores reglamentarios de los discos: así se reconocen en el gimnasio. */
private class Plate(val height: Dp, val width: Dp, val color: Color)

private fun plate(weight: Double) = when (weight) {
    25.0 -> Plate(132.dp, 26.dp, Color(0xFFD0312D))
    20.0 -> Plate(132.dp, 24.dp, Color(0xFF1F6FD6))
    15.0 -> Plate(116.dp, 22.dp, Color(0xFFF2C230))
    10.0 -> Plate(98.dp, 22.dp, Color(0xFF2E9E4F))
    5.0 -> Plate(80.dp, 20.dp, Color(0xFFF4F4F5))
    2.5 -> Plate(64.dp, 20.dp, Color(0xFF3A3A3F))
    else -> Plate(52.dp, 26.dp, Color(0xFF9A9AA2))
}

/** Qué discos van a cada lado de la barra para llegar a un peso. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlateCalculatorSheet(
    initialWeight: Double,
    bar: Double,
    available: Set<Double>,
    onBarChange: (Double) -> Unit,
    onAvailableChange: (Set<Double>) -> Unit,
    onDismiss: () -> Unit
) {
    LionSheet(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.plates_title),
        subtitle = stringResource(R.string.plates_subtitle)
    ) {
        Column(Modifier.weight(1f, fill = false).fadingVerticalScroll()) {
            PlateCalculator(initialWeight, bar, available, onBarChange, onAvailableChange)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlateCalculator(
    initialWeight: Double,
    bar: Double,
    available: Set<Double>,
    onBarChange: (Double) -> Unit,
    onAvailableChange: (Set<Double>) -> Unit
) {
    val colors = LionTheme.colors
    val locale = appLocale
    var total by rememberSaveable { mutableStateOf<Double?>(initialWeight.takeIf { it > 0 } ?: 60.0) }
    val target = total ?: 0.0
    val plates = remember(target, bar, available) { PlateCalculator.calculatePlates(target, bar, available.toList()) }
    val loaded = bar + plates.sum() * 2

    FigureInput(
        label = stringResource(R.string.plates_total),
        text = total?.toLocalText(locale) ?: "",
        keyboardType = KeyboardType.Decimal,
        imeAction = ImeAction.Done,
        lessDescription = stringResource(R.string.train_weight_less),
        moreDescription = stringResource(R.string.train_weight_more),
        canGoLower = target > bar,
        onType = { total = it.toDecimalOrNull() },
        onStep = { direction ->
            val steps = target / 2.5
            val next = (if (direction > 0) floor(steps + 1) else ceil(steps - 1)) * 2.5
            next.coerceAtLeast(bar).also { total = it }.toLocalText(locale)
        },
        background = colors.Cell,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(16.dp))
    Eyebrow(stringResource(R.string.plates_bar), Modifier.padding(start = 4.dp))
    Spacer(Modifier.height(8.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BAR_NAMES.forEach { (weight, name) ->
            LionChip("${stringResource(name)} · ${weight.localText()} kg", selected = bar == weight, onClick = { onBarChange(weight) })
        }
    }
    Spacer(Modifier.height(16.dp))
    LionCell(Modifier.fillMaxWidth()) {
        Barbell(plates)
        Spacer(Modifier.height(12.dp))
        val locale = appLocale
        val perSide = plates.groupingBy { it }.eachCount().entries.joinToString("  +  ") { (weight, count) ->
            if (count > 1) "$count × ${weight.toLocalText(locale)}" else weight.toLocalText(locale)
        }
        Text(
            text = if (plates.isEmpty()) stringResource(R.string.plates_empty) else stringResource(R.string.plates_per_side, perSide),
            style = LionType.title,
            color = colors.TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        if (target > 0 && loaded != target) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(if (target < bar) R.string.plates_below_bar else R.string.plates_closest, loaded.localText()),
                style = LionType.secondary,
                color = colors.WarningText,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
    Spacer(Modifier.height(16.dp))
    Eyebrow(stringResource(R.string.plates_available), Modifier.padding(start = 4.dp))
    Spacer(Modifier.height(8.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PlateCalculator.PLATES.forEach { weight ->
            val has = weight in available
            // Sin ningún disco no hay nada que calcular: el último no se puede quitar
            LionChip(weight.localText(), selected = has, onClick = { if (!has) onAvailableChange(available + weight) else if (available.size > 1) onAvailableChange(available - weight) })
        }
    }
}

/** Media barra: el eje, el tope y los discos, del más pesado al más ligero. */
@Composable
private fun Barbell(plates: List<Double>) {
    val steel = LionTheme.colors.TextPrimary.copy(alpha = 0.28f)
    Row(
        modifier = Modifier.fillMaxWidth().height(140.dp).clearAndSetSemantics {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(Modifier.weight(1f).height(8.dp).background(steel, RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp)))
        Box(Modifier.size(9.dp, 30.dp).background(steel.copy(alpha = 0.5f), RoundedCornerShape(3.dp)))
        plates.forEach { weight ->
            Spacer(Modifier.width(2.dp))
            val plate = plate(weight)
            Box(
                modifier = Modifier.size(plate.width, plate.height).background(plate.color, RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = weight.localText(),
                    style = LionType.micro,
                    color = if (plate.color.luminance() > 0.35f) Color.Black else Color.White,
                    softWrap = false
                )
            }
        }
        Spacer(Modifier.width(2.dp))
        Box(Modifier.width(44.dp).height(14.dp).background(steel, RoundedCornerShape(topEnd = 5.dp, bottomEnd = 5.dp)))
    }
}
