package com.schwarckstudio.lionfitness.ui.screens.workouts

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.components.exercises.MiniBody
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.components.kit.LionPill
import com.schwarckstudio.lionfitness.ui.components.kit.LionShapes
import com.schwarckstudio.lionfitness.ui.components.kit.ListLabel
import com.schwarckstudio.lionfitness.ui.components.kit.PillTitle
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll
import com.schwarckstudio.lionfitness.ui.screens.bring.rememberBringHistory
import com.schwarckstudio.lionfitness.ui.theme.LionIcon
import com.schwarckstudio.lionfitness.ui.theme.LionSize
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.weekDayLetter
import com.schwarckstudio.lionfitness.util.weekStart
import java.time.LocalDate

/** Entrenos antes del primero: la semana en blanco, que es lo que se va a ir pintando, y tres maneras de empezar. */
@Composable
internal fun WorkoutsEmpty(padding: PaddingValues, today: LocalDate, onFree: () -> Unit, onMake: () -> Unit, onBackup: () -> Unit) {
    val colors = LionTheme.colors
    val monday = today.weekStart()
    Column(Modifier.fillMaxSize().fadingVerticalScroll().padding(padding), verticalArrangement = Arrangement.spacedBy(LionSpace.x8)) {
        LionCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(LionSpace.x16), verticalArrangement = Arrangement.spacedBy(LionSpace.x14)) {
            Row(Modifier.fillMaxWidth().clearAndSetSemantics { }, horizontalArrangement = Arrangement.SpaceBetween) {
                repeat(7) { index ->
                    val day = monday.plusDays(index.toLong())
                    val isToday = day == today
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(LionSpace.x4)) {
                        Text(weekDayLetter(index), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = if (isToday) colors.TextPrimary else colors.TextSecondary)
                        Box(Modifier.clip(LionShapes.Pill).background(if (isToday) colors.Cta else Color.Transparent).padding(horizontal = LionSpace.x8, vertical = LionSpace.x2)) {
                            Text(day.dayOfMonth.toString(), style = LionType.control.copy(fontWeight = FontWeight.Bold), color = if (isToday) colors.OnCta else colors.TextSecondary)
                        }
                        MiniBody({ 0f }, Modifier.height(BodyHeight))
                    }
                }
            }
            Text(stringResource(R.string.workouts_empty_title), Modifier.semantics { heading() }, colors.TextPrimary, style = LionType.headline)
            Text(stringResource(R.string.workouts_empty_desc), style = LionType.body, color = colors.TextSecondary)
        }
        ListLabel(stringResource(R.string.workouts_empty_how))
        Way(UiIcons.Play, colors.RoutinePush, R.string.workouts_empty_free, R.string.workouts_empty_free_note, onFree)
        Way(UiIcons.Bolt, colors.RoutinePull, R.string.recommend_make, R.string.workouts_empty_make_note, onMake)
        val bring = rememberBringHistory()
        Way(UiIcons.History, colors.RoutineLegs, R.string.workouts_empty_bring, R.string.workouts_empty_bring_note, bring.start)
        Way(UiIcons.Save, colors.RoutineCore, R.string.workouts_empty_backup, R.string.workouts_empty_backup_note, onBackup)
    }
}

private val BodyHeight = 88.dp

@Composable
private fun Way(icon: ImageVector, color: Color, @StringRes title: Int, @StringRes note: Int, onClick: () -> Unit) = LionPill(onClick = onClick) {
    IconCircle(icon, color = LionTheme.colors.OnDark, size = LionSize.Thumb, background = color)
    Column(Modifier.weight(1f).padding(horizontal = LionSpace.x12)) {
        PillTitle(stringResource(title))
        Text(stringResource(note), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
    }
    Icon(UiIcons.ChevronRight, null, Modifier.size(LionIcon.Small), LionTheme.colors.TextTertiary)
}
