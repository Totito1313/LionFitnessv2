package com.schwarckstudio.lionfitness.ui.screens.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Module
import com.schwarckstudio.lionfitness.domain.logic.ModuleSet
import com.schwarckstudio.lionfitness.ui.components.kit.LionGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionSwitchRow
import com.schwarckstudio.lionfitness.ui.components.kit.LionTabs
import com.schwarckstudio.lionfitness.ui.components.kit.RowDivider
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.LocalModulesOff
import com.schwarckstudio.lionfitness.ui.theme.UiIcons

/** Cómo se llama cada módulo y qué lleva. */
private enum class ModuleRow(val module: Module, val icon: ImageVector, @StringRes val title: Int, @StringRes val note: Int) {
    Effort(Module.Effort, UiIcons.Bolt, R.string.module_effort, R.string.module_effort_note),
    Loading(Module.Loading, UiIcons.Plates, R.string.module_loading, R.string.module_loading_note),
    Strength(Module.Strength, UiIcons.Trend, R.string.module_strength, R.string.module_strength_note),
    Ranks(Module.Ranks, UiIcons.Level, R.string.module_ranks, R.string.module_ranks_note),
    Motivation(Module.Motivation, UiIcons.Trophy, R.string.module_motivation, R.string.module_motivation_note),
    Coach(Module.Coach, UiIcons.Sparkle, R.string.module_coach, R.string.module_coach_note),
    Journal(Module.Journal, UiIcons.Note, R.string.module_journal, R.string.module_journal_note),
    Measures(Module.Measures, UiIcons.Ruler, R.string.module_measures, R.string.module_measures_note),
    Community(Module.Community, UiIcons.Community, R.string.module_community, R.string.module_community_note),
    Watch(Module.Watch, UiIcons.Watch, R.string.watch_title, R.string.module_watch_note)
}

/** Que cada quien vea solo lo que usa. Apagar algo lo quita de la vista y no borra nada. */
@Composable
internal fun ModulesPage(onChange: (Set<Module>) -> Unit) {
    val off = LocalModulesOff.current
    val sets = listOf(R.string.modules_everything, R.string.modules_essential).map { stringResource(it) }
    // Con una mezcla propia no hay ninguno elegido
    LionTabs(sets, ModuleSet.entries.indexOfFirst { it.off == off }, { onChange(ModuleSet.entries[it].off) })
    LionGroup(stringResource(R.string.modules_yours)) {
        ModuleRow.entries.forEachIndexed { index, row ->
            if (index > 0) RowDivider()
            LionSwitchRow(stringResource(row.title), row.module !in off, { onChange(if (it) off - row.module else off + row.module) }, icon = row.icon, subtitle = stringResource(row.note))
        }
    }
    Text(stringResource(R.string.modules_note), Modifier.padding(horizontal = LionSpace.x12), LionTheme.colors.TextSecondary, style = LionType.secondary)
}
