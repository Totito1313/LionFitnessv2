package com.schwarckstudio.lionfitness.ui.components.routines.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Muscle
import com.schwarckstudio.lionfitness.domain.logic.BodyWork
import com.schwarckstudio.lionfitness.domain.logic.totalWork
import com.schwarckstudio.lionfitness.ui.components.exercises.BodyMap
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionProgressBar
import com.schwarckstudio.lionfitness.ui.components.kit.glow
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import kotlin.math.roundToInt

private const val MAX_BARS = 6

/**
 * Qué músculos trabaja y cuánto, de mayor a menor. Son barras y no un radar: una rutina suele tocar
 * dos o tres músculos, y con eso un radar queda en una línea. [work] es lo mismo, músculo a músculo,
 * para el dibujo; si no se sabe tanto, se colorea el grupo entero.
 */
@Composable
fun MuscleFocusCard(
    muscleFocus: Map<String, Float>,
    modifier: Modifier = Modifier,
    title: String = stringResource(R.string.routine_muscle_focus_title),
    work: BodyWork = muscleFocus.map { (name, value) -> BodyWork.ofMuscles(Muscle.allIn(name).associateWith { value }) to 1 }.totalWork()
) {
    val total = muscleFocus.values.sum()
    val bars = muscleFocus.entries.filter { it.value > 0.01f }.sortedByDescending { it.value }.take(MAX_BARS)
    if (bars.isEmpty() || total <= 0f) return
    val largest = bars.first().value

    LionCard(modifier.fillMaxWidth()) {
        Text(title, style = LionType.title, color = LionTheme.colors.TextPrimary)
        if (!work.isEmpty) BodyMap(work, Modifier.align(Alignment.CenterHorizontally).padding(top = LionSpace.x10).height(216.dp).glow(LionTheme.colors.Chart))
        Spacer(Modifier.height(LionSpace.x14))
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            bars.forEach { (muscle, value) ->
                Row(Modifier.semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = muscle.replaceFirstChar { it.uppercase() },
                        style = LionType.secondary,
                        color = LionTheme.colors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.width(104.dp)
                    )
                    // La barra más larga llena la pista: así se comparan entre sí
                    LionProgressBar(value / largest, Modifier.weight(1f), color = LionTheme.colors.Chart, height = 10.dp)
                    Text(
                        text = "${(value / total * 100).roundToInt()}%",
                        style = LionType.secondary.copy(fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum"),
                        color = LionTheme.colors.TextSecondary,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(46.dp)
                    )
                }
            }
        }
    }
}
