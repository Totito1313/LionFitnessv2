package com.schwarckstudio.lionfitness.ui.components.routines.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.ExecutionStatus
import com.schwarckstudio.lionfitness.ui.components.kit.Eyebrow
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionCell
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionTag
import com.schwarckstudio.lionfitness.ui.components.kit.StatCell
import com.schwarckstudio.lionfitness.ui.components.kit.pressable
import com.schwarckstudio.lionfitness.ui.screens.routines.ProgramPhaseUi
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.dayText
import com.schwarckstudio.lionfitness.util.localText

/** Una fila que lleva a otra parte: algo a la izquierda, dos líneas y, si se puede tocar, la flecha. */
@Composable
fun DetailRow(
    title: String,
    subtitle: String?,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    subtitleColor: Color = LionTheme.colors.TextSecondary,
    trailing: @Composable (RowScope.() -> Unit)? = null,
    leading: @Composable () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.pressable(onClick, scaleDown = LionTheme.tokens.motion.pressWide) else Modifier)
            .heightIn(min = LionSize.Row)
            .padding(vertical = LionSpace.x8),
        verticalAlignment = Alignment.CenterVertically
    ) {
        leading()
        Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
            Text(
                text = title,
                style = LionType.body.copy(fontWeight = FontWeight.SemiBold),
                color = LionTheme.colors.TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = LionType.secondary, color = subtitleColor, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
        trailing?.invoke(this)
        if (onClick != null) {
            Icon(UiIcons.ChevronRight, null, tint = LionTheme.colors.TextTertiary, modifier = Modifier.padding(start = LionSpace.x6).size(LionIcon.Small))
        }
    }
}

@Composable
fun IconRow(icon: ImageVector, title: String, subtitle: String?, color: Color = LionTheme.colors.TextPrimary, onClick: (() -> Unit)? = null) =
    DetailRow(title, subtitle, onClick = onClick) { IconCircle(icon, color = color, size = LionSize.Large) }

/** Lo que se escribió de una fase: sus notas, su nutrición y sus suplementos. */
@Composable
fun PhaseExtras(phase: ProgramPhaseUi, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        if (phase.description.isNotBlank()) Text(phase.description, style = LionType.body, color = LionTheme.colors.TextPrimary)
        if (phase.calories != null || !phase.dietType.isNullOrBlank()) {
            Row(horizontalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                phase.calories?.let {
                    StatCell(stringResource(R.string.detail_calories), it.toDouble().localText(0), Modifier.weight(1f), unit = "kcal", icon = UiIcons.Flame)
                }
                phase.dietType?.takeIf { it.isNotBlank() }?.let {
                    StatCell(stringResource(R.string.detail_diet), it, Modifier.weight(1f), valueStyle = LionType.title)
                }
            }
        }
        phase.supplements.forEach { supplement ->
            LionCell(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x14, vertical = LionSpace.x10)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(supplement.name, style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary)
                        if (supplement.timing.isNotBlank()) Text(supplement.timing, style = LionType.secondary, color = LionTheme.colors.TextSecondary)
                    }
                    if (supplement.dose.isNotBlank()) LionTag(supplement.dose)
                }
            }
        }
    }
}

/** Una vez que se siguió un plan: cuándo empezó, cuándo acabó y cómo. */
data class PlanRun(
    val id: String,
    val status: ExecutionStatus,
    val startDate: Long,
    val endDate: Long?,
    val reason: String? = null,
    val stoppedAt: String? = null
)

@Composable
private fun ExecutionStatus.look(): Pair<Int, Color> = when (this) {
    ExecutionStatus.ACTIVE -> R.string.detail_run_active to LionTheme.colors.InfoText
    ExecutionStatus.COMPLETED -> R.string.detail_run_completed to LionTheme.colors.PositiveText
    ExecutionStatus.PAUSED -> R.string.detail_run_paused to LionTheme.colors.WarningText
    ExecutionStatus.CANCELLED -> R.string.detail_run_cancelled to LionTheme.colors.NegativeText
}

@Composable
fun PlanRuns(runs: List<PlanRun>) {
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    if (runs.isEmpty()) {
        QuietMessage(stringResource(R.string.detail_no_runs))
        return
    }
    LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = LionSpace.x16, vertical = LionSpace.x6)) {
        runs.forEach { run ->
            val (label, color) = run.status.look()
            DetailRow(
                title = stringResource(label),
                subtitle = runDates(run),
                onClick = { open = run.id }
            ) { IconCircle(if (run.status == ExecutionStatus.COMPLETED) UiIcons.Check else UiIcons.Calendar, color = color, size = LionSize.Large) }
        }
    }
    runs.find { it.id == open }?.let { run ->
        LionSheet(onDismissRequest = { open = null }, title = stringResource(run.status.look().first), subtitle = runDates(run)) {
            Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
                run.stoppedAt?.let { LabeledCell(stringResource(R.string.detail_run_reached), it) }
                run.reason?.takeIf { it.isNotBlank() }?.let { LabeledCell(stringResource(R.string.detail_run_reason), it) }
            }
        }
    }
}

@Composable
private fun runDates(run: PlanRun): String {
    val end = run.endDate?.let { dayText(it, appLocale) } ?: stringResource(R.string.detail_today)
    return "${dayText(run.startDate, appLocale)} – $end"
}

@Composable
private fun LabeledCell(label: String, value: String) {
    LionCell(Modifier.fillMaxWidth()) {
        Eyebrow(label)
        Spacer(Modifier.height(LionSpace.x4))
        Text(value, style = LionType.body, color = LionTheme.colors.TextPrimary)
    }
}

/** Una sección vacía que no merece ocupar media pantalla. */
@Composable
fun QuietMessage(text: String, modifier: Modifier = Modifier) {
    LionCard(modifier.fillMaxWidth()) { Text(text, style = LionType.body, color = LionTheme.colors.TextSecondary) }
}
