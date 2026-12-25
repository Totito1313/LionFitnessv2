package com.schwarckstudio.lionfitness.ui.components.routines.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.WorkoutSessionEntity
import com.schwarckstudio.lionfitness.ui.components.kit.LionCell
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LionVeil
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.localWeight
import com.schwarckstudio.lionfitness.util.signedWeight
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.toLocalDate
import kotlin.math.abs

/** Cuántas veces se enseñan y lo que pide cada una de ancho, para que su cifra quepa. */
private const val MostTimes = 5
private const val LeastTimes = 3
private val RoomForOne = 60.dp
private val BarRoom = 84.dp
private val LeastBar = 10.dp

/** Los kilos de las últimas veces, cada una con su cifra y su día. Tocar una abre ese entreno. [sessions], de la más reciente a la más antigua. */
@Composable
fun KilosCard(sessions: List<WorkoutSessionEntity>, color: Color, onOpen: (id: String) -> Unit, modifier: Modifier = Modifier) {
    val colors = LionTheme.colors
    LionCell(modifier.fillMaxWidth(), shape = LionShapes.Card, contentPadding = PaddingValues(LionSpace.x16)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.detail_kilos), Modifier.weight(1f).semantics { heading() }, colors.TextPrimary, style = LionType.title)
            val change = sessions[0].totalVolumeKg - sessions[1].totalVolumeKg
            if (abs(change) >= 1) Text("${change.signedWeight(0)} ${Units.weight}", style = LionType.number, color = if (change > 0) colors.PositiveText else colors.TextSecondary)
        }
        BoxWithConstraints(Modifier.padding(top = LionSpace.x10)) {
            val shown = sessions.take((maxWidth / (RoomForOne * LocalDensity.current.fontScale)).toInt().coerceIn(LeastTimes, MostTimes)).reversed()
            val most = shown.maxOf { it.totalVolumeKg }
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8), verticalAlignment = Alignment.Bottom) {
                shown.forEachIndexed { index, session ->
                    val isLast = index == shown.lastIndex
                    val kilos = session.totalVolumeKg.localWeight(0)
                    val day = session.startTime.toLocalDate().text("dMMM", appLocale)
                    Column(
                        Modifier.weight(1f).pressable({ onOpen(session.id) }).semantics(mergeDescendants = true) { contentDescription = "$day, $kilos ${Units.weight}" }, horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(LionSpace.x4)
                    ) {
                        Text(kilos, style = LionType.control.copy(fontWeight = FontWeight.Bold), color = colors.TextPrimary, maxLines = 1, softWrap = false)
                        Box(
                            Modifier.fillMaxWidth().height((BarRoom * (session.totalVolumeKg / most).toFloat()).coerceAtLeast(LeastBar)).clip(RoundedCornerShape(LionSpace.x12))
                                .background(if (isLast) color else colors.TextPrimary.copy(alpha = LionVeil.Soft))
                        )
                        Text(day, style = LionType.secondary, color = colors.TextSecondary, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}
