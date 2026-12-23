package com.schwarckstudio.lionfitness.ui.components.journal

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.JournalEntryEntity
import com.schwarckstudio.lionfitness.ui.theme.LionTheme

@StringRes
fun moodName(level: Int): Int = when (level) {
    1 -> R.string.mood_1
    2 -> R.string.mood_2
    3 -> R.string.mood_3
    4 -> R.string.mood_4
    else -> R.string.mood_5
}

@StringRes
fun energyName(level: Int): Int = when (level) {
    1 -> R.string.energy_1
    2 -> R.string.energy_2
    3 -> R.string.energy_3
    4 -> R.string.energy_4
    else -> R.string.energy_5
}

val Pains = 0..4

@StringRes
fun painName(level: Int): Int = when (level) {
    0 -> R.string.pain_0
    1 -> R.string.pain_1
    2 -> R.string.pain_2
    3 -> R.string.pain_3
    else -> R.string.pain_4
}

@Composable
fun painColor(level: Int): Color = when (level) {
    0 -> LionTheme.colors.PositiveText
    1, 2 -> LionTheme.colors.WarningText
    else -> LionTheme.colors.NegativeText
}

/** «Molestia leve en el hombro»; null si no molestó. */
@Composable
fun JournalEntryEntity.painText(): String? {
    val level = pain?.takeIf { it > 0 } ?: return null
    val name = stringResource(painName(level))
    return painArea?.let { stringResource(R.string.pain_in, name, it.label) } ?: stringResource(R.string.pain_somewhere, name)
}

/** Cómo se ve un músculo, del 1 al 5. */
fun lookName(level: Int): Int = when (level) {
    1 -> R.string.look_1
    2 -> R.string.look_2
    3 -> R.string.look_3
    4 -> R.string.look_4
    else -> R.string.look_5
}
