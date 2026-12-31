package com.schwarckstudio.lionfitness.wear.ui

import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.watch.WatchExercise
import com.schwarckstudio.lionfitness.watch.WatchPlan
import com.schwarckstudio.lionfitness.watch.WatchRoutine
import com.schwarckstudio.lionfitness.watch.WatchWorkout
import com.schwarckstudio.lionfitness.wear.R

/** El entreno libre, en el estante: se ve como una rutina más, y al tocarlo se elige por qué ejercicio se empieza. */
internal const val FreeRoutine = "free"

internal val WatchRoutine.isFree: Boolean get() = id == FreeRoutine

/** Null si el reloj aún no conoce ningún ejercicio: no habría de dónde elegir. */
@Composable
internal fun WatchPlan.freeRoutine(): WatchRoutine? {
    val name = stringResource(R.string.free_workout)
    return remember(this, name) { if (pickable.isEmpty()) null else WatchRoutine(FreeRoutine, name, freeColor, "PressFlatBb", isWoman = routines.firstOrNull()?.isWoman == true) }
}

/** Qué ejercicio se hace o se añade: los últimos primero, y sin los que ya están en el entreno. */
@Composable
fun AddScreen(plan: WatchPlan?, workout: WatchWorkout?, onAdd: (WatchExercise) -> Unit) = Dial(LocalLook.current, Color.Black) {
    val list = rememberLazyListState()
    val here = workout?.exercises.orEmpty().map { it.id }.toSet()
    val shown = remember(plan, here) { plan?.pickable.orEmpty().filter { it.id !in here } }
    Rolling(list) {
        item { Say(stringResource(if (shown.isEmpty()) R.string.add_none else if (workout == null) R.string.free_first else R.string.add_exercise), 27, Modifier.rolls().width(px(360)), lines = 3) }
        items(shown, key = { it.id }) { one -> RollingPill(one.name, one.summary(), Slate, one.figure, { onAdd(one) }, plate = StrongVeil) }
    }
    Clock(with = list)
}
