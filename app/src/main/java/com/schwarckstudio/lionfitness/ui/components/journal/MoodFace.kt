package com.schwarckstudio.lionfitness.ui.components.journal

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.schwarckstudio.lionfitness.ui.components.kit.drawnOnce
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType

val Moods = 1..5

/** De rojo, muy mal, a verde, genial. */
@Composable
fun moodColor(level: Int): Color = when (level) {
    1 -> LionTheme.colors.NegativeText
    2 -> LionTheme.colors.WarningText
    3 -> LionTheme.colors.InfoText
    4 -> LionTheme.colors.TealText
    else -> LionTheme.colors.PositiveText
}

/** Una cara del 1, muy mal, al 5, genial. Rellena, es la elegida. */
@Composable
fun MoodFace(level: Int, modifier: Modifier = Modifier, size: Dp = LionSize.Large, filled: Boolean = true, color: Color = moodColor(level)) {
    val paper = LionTheme.colors.CardBackground
    Canvas(modifier.size(size).drawnOnce()) {
        val side = this.size.minDimension
        val line = side * 0.06f
        val ink = if (filled) paper else color
        if (filled) drawCircle(color) else drawCircle(color, side / 2 - line / 2, style = Stroke(line))
        listOf(0.36f, 0.64f).forEach { x -> drawCircle(ink, side * 0.05f, Offset(side * x, side * 0.41f)) }
        // La boca baja en el centro cuanto mejor: del 1 al 5, de triste a sonrisa
        val curve = (level - 3) / 2f * 0.2f
        val y = 0.64f - curve / 2
        val mouth = Path().apply {
            moveTo(side * 0.32f, side * y)
            quadraticTo(side * 0.5f, side * (y + curve * 1.6f), side * 0.68f, side * y)
        }
        drawPath(mouth, ink, style = Stroke(line, cap = StrokeCap.Round))
    }
}

/** Las cinco caras, para elegir una. Sin color hasta que se elige: cinco colores a la vez gritan más que la pregunta. */
@Composable
fun MoodPicker(selected: Int?, onSelect: (Int) -> Unit, modifier: Modifier = Modifier, nameOf: (Int) -> Int = ::moodName) {
    val motion = LionTheme.tokens.motion
    Row(modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
        Moods.forEach { level ->
            val name = stringResource(nameOf(level))
            val chosen = level == selected
            val grown by animateFloatAsState(if (chosen) 1f else 0f, spring(motion.popDamping, motion.popStiffness), label = "mood")
            Column(
                Modifier.weight(1f).pressable({ onSelect(level) }, role = Role.RadioButton).semantics(mergeDescendants = true) {
                    contentDescription = name
                    this.selected = chosen
                },
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x6)
            ) {
                MoodFace(level, size = LionSize.Large * (0.92f + 0.12f * grown), filled = chosen, color = if (chosen) LionTheme.colors.Cta else LionTheme.colors.TextSecondary)
                Text(name, style = if (chosen) LionType.caption.copy(fontWeight = FontWeight.Bold) else LionType.caption, color = if (chosen) LionTheme.colors.TextPrimary else LionTheme.colors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
