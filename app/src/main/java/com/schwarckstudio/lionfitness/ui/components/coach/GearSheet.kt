package com.schwarckstudio.lionfitness.ui.components.coach

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.model.Gear
import com.schwarckstudio.lionfitness.ui.components.kit.LionCheckGroup
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.fadingVerticalScroll

/** Con qué se entrena: de ahí salen los ejercicios que la app propone. */
@Composable
fun GearSheet(gear: Set<Gear>, onGear: (Set<Gear>) -> Unit, onDismiss: () -> Unit) {
    LionSheet(onDismiss, title = stringResource(R.string.recommend_gear), subtitle = stringResource(R.string.recommend_gear_note), scrolls = false) {
        Column(Modifier.weight(1f, fill = false).fadingVerticalScroll()) {
            // Sin nada no hay rutina: el último no se puede quitar
            LionCheckGroup(
                Gear.entries.map { it.label }, gear.map { it.ordinal }.toSet(), { chosen -> if (chosen.isNotEmpty()) onGear(chosen.map { Gear.entries[it] }.toSet()) }, all = stringResource(R.string.recommend_gear_all)
            )
        }
    }
}

/** «Todo el gimnasio», o los dos primeros. */
@Composable
fun gearText(gear: Set<Gear>): String =
    if (gear.size == Gear.entries.size) stringResource(R.string.recommend_gear_all) else gear.sortedBy { it.ordinal }.take(2).joinToString(", ") { it.label } + if (gear.size > 2) "…" else ""
