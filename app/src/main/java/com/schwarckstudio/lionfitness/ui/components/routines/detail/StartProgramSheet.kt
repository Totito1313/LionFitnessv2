package com.schwarckstudio.lionfitness.ui.components.routines.detail

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.InUse
import com.schwarckstudio.lionfitness.domain.logic.programEnd
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionRadioRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.appLocale
import com.schwarckstudio.lionfitness.util.text
import com.schwarckstudio.lionfitness.util.weekStart
import java.time.LocalDate

/** Qué día empieza un programa, y qué pasa con lo que se seguía. */
@Composable
fun StartProgramSheet(weeks: Int, inUse: InUse, onStart: (LocalDate) -> Unit, onDismiss: () -> Unit) {
    val today = remember { LocalDate.now() }
    val days = remember(today) { listOf(today, today.weekStart().plusWeeks(1)) }
    var chosen by rememberSaveable { mutableStateOf(0) }
    LionSheet(onDismiss, title = stringResource(R.string.program_start_title)) {
        Column(Modifier.selectableGroup()) {
            days.forEachIndexed { index, day ->
                LionRadioRow(
                    title = if (index == 0) stringResource(R.string.home_today) else stringResource(R.string.program_start_on, day.text("EEEEdMMMM", appLocale)),
                    selected = chosen == index, onClick = { chosen = index },
                    subtitle = stringResource(R.string.program_start_until, programEnd(day, weeks).text("EEEEdMMMM", appLocale))
                )
            }
        }
        inUse.leftBehind()?.let {
            Spacer(Modifier.height(LionSpace.x8))
            Text(it, style = LionType.secondary, color = LionTheme.colors.TextSecondary)
        }
        Spacer(Modifier.height(LionSpace.x16))
        LionButton(stringResource(R.string.program_start_button), { onStart(days[chosen]) }, Modifier.fillMaxWidth(), icon = UiIcons.Play)
    }
}

/** Lo que pasa con lo que se sigue ahora al ponerse con otra cosa; null si no se sigue nada. */
@Composable
fun InUse.leftBehind(): String? = when {
    programName != null && week > 0 -> stringResource(R.string.plans_program_pauses, programName, week)
    programName != null -> stringResource(R.string.plans_program_waits, programName)
    planName != null -> stringResource(R.string.plans_plan_leaves, planName)
    else -> null
}
