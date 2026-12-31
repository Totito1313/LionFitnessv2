package com.schwarckstudio.lionfitness.wear.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.foundation.AmbientMode
import androidx.wear.compose.foundation.rememberAmbientModeManager
import com.schwarckstudio.lionfitness.wear.Step
import com.schwarckstudio.lionfitness.wear.WatchUiState
import com.schwarckstudio.lionfitness.wear.WatchViewModel

private enum class Place { Home, Routines, Set, Counting, Timing, Effort, Rest, Controls, Exercises, Plates, Leaving, Summary }

/** Qué se ve. La vuelta atrás nunca saca del entreno sin querer: lleva a los controles. */
@Composable
fun WatchRoot(state: WatchUiState, model: WatchViewModel) {
    val workout = state.workout
    val place = when {
        workout != null -> Place.valueOf(state.step.name)
        state.finished != null -> Place.Summary
        state.isChoosing -> Place.Routines
        else -> Place.Home
    }
    val color = workout?.color ?: state.finishedFrom?.color ?: state.plan?.today?.color
    val look = remember(color) { Look(color?.let(::Color) ?: DefaultAccent) }
    val ambient = rememberAmbientModeManager()
    if (workout != null && ambient?.currentAmbientMode is AmbientMode.Ambient) return AmbientScreen(workout, state.reps.takeIf { state.step == Step.Counting }, look)
    CompositionLocalProvider(LocalFeel provides rememberFeel()) { Crossfade(place, animationSpec = tween(180), label = "place") { here ->
        when (here) {
            Place.Home -> HomeScreen(state, look, onStart = model::start, onChoose = { model.choose(true) })
            Place.Routines -> RoutinesScreen(state, onStart = model::start)
            Place.Set -> if (workout != null) SetScreen(workout, state, look, model)
            Place.Counting -> if (workout != null) CountingScreen(workout, state.reps, look, onStop = model::keepCount)
            Place.Timing -> if (workout != null) TimingScreen(workout, state.timedFrom, look, onStop = model::keepTime)
            Place.Effort -> if (workout != null) EffortScreen(workout, look, onEffort = model::effort, onSkip = model::afterEffort)
            Place.Rest -> if (workout != null) RestScreen(workout, look, onMove = model::moveRest, onGo = model::endRest)
            Place.Controls -> if (workout != null) ControlsScreen(workout, state, look, model)
            Place.Exercises -> if (workout != null) ExercisesScreen(workout, look, onPick = model::jumpTo)
            Place.Plates -> if (workout != null) PlatesScreen(workout, state.plan, look, onClose = model::atSet)
            Place.Leaving -> if (workout != null) LeavingScreen(workout, look, onFinish = model::finish, onStay = model::atSet)
            Place.Summary -> state.finished?.let { SummaryScreen(it, state, look, onClose = model::close) }
        }
    } }
    BackHandler(place != Place.Home) {
        when (place) {
            Place.Routines -> model.choose(false)
            Place.Summary -> model.close()
            Place.Timing -> model.keepTime()
            Place.Set, Place.Counting, Place.Rest, Place.Effort -> model.show(Step.Controls)
            else -> if (workout?.restUntil != null) model.show(Step.Rest) else model.atSet()
        }
    }
}
