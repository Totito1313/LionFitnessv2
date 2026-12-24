package com.schwarckstudio.lionfitness.ui.screens.training.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionButtonStyle
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.ui.theme.LocalEffortAsRir
import com.schwarckstudio.lionfitness.util.localText

/** De verde (sobraba mucho) a rojo (al fallo). */
@Composable
fun effortColor(rpe: Float): Color = when {
    rpe < 6f -> LionTheme.colors.PositiveText
    rpe < 8.5f -> LionTheme.colors.WarningText
    else -> LionTheme.colors.NegativeText
}

/** "RPE 8" o, si así se eligió en Ajustes, "RIR 2". */
@Composable
fun effortText(rpe: Float): String =
    if (LocalEffortAsRir.current) stringResource(R.string.effort_rir, (10 - rpe).toDouble().localText(1))
    else stringResource(R.string.effort_rpe, rpe.toDouble().localText(1))

/** Esfuerzo de la serie. Se pregunta en repeticiones que quedaban, que se entiende sin saber qué es el RPE. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EffortSheet(current: Float?, onSelect: (Float?) -> Unit, onDismiss: () -> Unit) {
    LionSheet(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.effort_title),
        subtitle = stringResource(R.string.effort_subtitle, if (LocalEffortAsRir.current) "RIR" else "RPE")
    ) {
        EffortGrid(current, onSelect)
        if (current != null) {
            Spacer(Modifier.height(LionSpace.x12))
            LionButton(stringResource(R.string.effort_clear), { onSelect(null) }, Modifier.fillMaxWidth(), style = LionButtonStyle.Secondary)
        }
    }
}

@Composable
private fun EffortGrid(current: Float?, onSelect: (Float) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        (1..10).chunked(5).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                row.forEach { value ->
                    val color = effortColor(value.toFloat())
                    val selected = current?.toInt() == value
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .pressable({ onSelect(value.toFloat()) }, role = Role.RadioButton)
                            .clip(LionShapes.Tile)
                            .background(if (selected) color else color.copy(alpha = LionVeil.Faint))
                            .semantics(mergeDescendants = true) { this.selected = selected }
                            .padding(vertical = LionSpace.x10),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // En oscuro los colores de texto son claros: encima de ellos va el fondo, no el blanco
                        val content = if (selected) LionTheme.colors.CardBackground else color
                        Text((if (LocalEffortAsRir.current) 10 - value else value).toString(), style = LionType.tile, color = content)
                        Text(
                            text = when {
                                value == 10 -> stringResource(R.string.effort_none)
                                value >= 5 -> stringResource(R.string.effort_left, 10 - value)
                                else -> stringResource(R.string.effort_easy)
                            },
                            style = LionType.caption,
                            color = content,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
