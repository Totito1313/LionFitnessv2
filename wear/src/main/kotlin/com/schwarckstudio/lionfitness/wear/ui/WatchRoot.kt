package com.schwarckstudio.lionfitness.wear.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.wear.compose.foundation.AmbientMode
import androidx.wear.compose.foundation.rememberAmbientModeManager
import com.schwarckstudio.lionfitness.watch.PulseZone
import com.schwarckstudio.lionfitness.wear.Step
import com.schwarckstudio.lionfitness.wear.WatchApp
import com.schwarckstudio.lionfitness.wear.WatchUiState
import com.schwarckstudio.lionfitness.wear.WatchViewModel

internal enum class Place { Home, Routines, About, Tuning, Faces, Past, Intro, Set, Edit, Counting, Timing, Effort, Rest, Fix, Controls, Exercises, Adding, Plates, Leaving, Summary }

/** Lo que se ve sin los ajustes delante. */
private fun WatchUiState.place(): Place = when {
    workout != null -> Place.valueOf(step.name)
    finished != null -> Place.Summary
    isFreeing -> Place.Adding
    about != null -> Place.About
    isChoosing -> Place.Routines
    past != null -> Place.Past
    else -> Place.Home
}

/** Qué hay al otro lado del dedo. Hacia atrás, del entreno se va a los controles, y de ahí se vuelve; hacia el otro lado está la lista. Null es que por ahí no hay nada. */
private fun WatchUiState.beside(place: Place, way: Way): Place? {
    val training = if (workout?.restUntil != null) Place.Rest else Place.Set
    if (way == Way.On) return when (place) {
        Place.Set, Place.Rest -> Place.Exercises
        Place.Controls -> training
        else -> null
    }
    return when (place) {
        Place.Home, Place.Summary, Place.Leaving -> null
        Place.Tuning -> place()
        Place.Faces -> Place.Tuning
        Place.About -> if (isChoosing) Place.Routines else Place.Home
        Place.Routines, Place.Past -> Place.Home
        Place.Intro, Place.Set, Place.Counting, Place.Rest, Place.Effort -> Place.Controls
        Place.Edit, Place.Timing -> Place.Set
        Place.Fix, Place.Controls, Place.Exercises, Place.Plates -> training
        Place.Adding -> if (workout != null) Place.Exercises else if (isChoosing) Place.Routines else Place.Home
    }
}

/** Si se llegó deslizando, la pantalla ya está puesta: volver a fundirla se vería como un parpadeo. */
private class Arrivals {
    var isSwiped = false
    private var many = 0

    fun next(): Int {
        if (isSwiped) many++
        isSwiped = false
        return many
    }
}

/** Qué se ve, y a dónde lleva el dedo. La vuelta atrás nunca saca del entreno sin querer: lleva a los controles. */
@Composable
fun WatchRoot(state: WatchUiState, model: WatchViewModel) {
    val workout = state.workout
    var seesFaces by rememberSaveable { mutableStateOf(false) }
    val place = if (state.isTuning && seesFaces) Place.Faces else if (state.isTuning) Place.Tuning else state.place()
    val color = workout?.color ?: state.finishedFrom?.color ?: state.plan?.today?.color
    val look = remember(color) { Look(color?.let(::Color) ?: DefaultAccent) }
    val ambient = rememberAmbientModeManager()
    if (workout != null && !state.isTuning && ambient?.currentAmbientMode is AmbientMode.Ambient) return AmbientScreen(workout, state, look)
    val activity = LocalActivity.current
    val back = {
        when (place) {
            Place.Home -> { activity?.finish(); Unit }
            Place.Routines -> model.choose(false)
            Place.About -> model.about(null)
            Place.Adding -> if (workout != null) model.show(Step.Exercises) else model.free(false)
            Place.Tuning -> model.tune(false)
            Place.Faces -> seesFaces = false
            Place.Past -> model.look(null)
            Place.Summary -> model.close()
            Place.Timing -> model.keepTime()
            Place.Edit -> model.backToSet()
            Place.Intro, Place.Set, Place.Counting, Place.Rest, Place.Effort -> model.show(Step.Controls)
            else -> if (workout?.restUntil != null) model.show(Step.Rest) else model.atSet()
        }
    }
    val hold: (() -> Unit)? = when (place) {
        // En los controles no: ahí ya se mantiene pulsado para terminar
        Place.Home, Place.Routines, Place.Set, Place.Rest -> ({ model.tune(true) })
        else -> null
    }
    val onFaces = { seesFaces = true }
    val arrivals = remember { Arrivals() }
    val arrival = remember(place) { arrivals.next() }
    val top = state.plan?.topPulse ?: PulseZone.UsualTop
    CompositionLocalProvider(LocalFeel provides rememberFeel(), LocalSaver provides state.looks.saver, LocalPulse provides state.beat?.takeIf { workout != null }?.let { Pulse(it.beats, top) }) {
        val tours = (LocalContext.current.applicationContext as WatchApp).tours
        val seen by tours.seen.collectAsStateWithLifecycle()
        Box(Modifier.fillMaxSize()) {
            Swiping(
                place,
                behind = { way ->
                    val beside = state.beside(place, way)
                    when {
                        beside != null -> ({ CompositionLocalProvider(LocalIsFront provides false) { Shown(beside, state, look, model, onFaces) } })
                        // Del inicio, del resumen y de la pregunta de terminar también se sale con el dedo; detrás no hay nada que enseñar
                        way == Way.Back -> ({ Box(Modifier.fillMaxSize().background(Color.Black)) })
                        else -> null
                    }
                },
                onGo = { way ->
                    arrivals.isSwiped = true
                    if (way == Way.Back || place == Place.Controls) back() else model.show(Step.Exercises)
                },
                onHold = hold
            ) { key(arrival) { Crossfade(place, animationSpec = tween(180), label = "place") { Shown(it, state, look, model, onFaces) } } }
            Guide(place, state, look, tours, seen)
        }
    }
    BackHandler(place != Place.Home) { back() }
}

@Composable
private fun Shown(place: Place, state: WatchUiState, look: Look, model: WatchViewModel, onFaces: () -> Unit) {
    val workout = state.workout
    when (place) {
        Place.Home -> HomeScreen(state, look, onStart = model::start, onShelf = { model.choose(true, it) }, onPast = model::look, onOpen = model::about, onTune = { model.tune(true) })
        Place.About -> state.about?.let { AboutScreen(it, it.id == state.plan?.todayId, onStart = model::start) }
        Place.Tuning -> TuningScreen(state, onUse = model::use, onFaces = onFaces, onTour = model::tourAgain)
        Place.Faces -> FacesScreen(look)
        Place.Past -> state.past?.let { PastScreen(it) }
        Place.Routines -> RoutinesScreen(state, onStart = model::start, onOpen = model::about, onShelf = { model.choose(true, it) }, onTune = { model.tune(true) })
        Place.Intro -> if (workout != null) IntroScreen(workout, state, look, onSkip = model::passIntro)
        Place.Set -> if (workout != null) SetScreen(workout, state, look, model)
        Place.Edit -> if (workout != null) EditScreen(workout, state, look, model)
        Place.Counting -> if (workout != null) CountingScreen(workout, state.reps, look, onStop = model::keepCount, onTurn = model::turnCount)
        Place.Timing -> if (workout != null) TimingScreen(workout, state.timedFrom, look, onStop = model::keepTime)
        Place.Effort -> if (workout != null) EffortScreen(workout, look, onEffort = model::effort, onSkip = model::afterEffort)
        Place.Rest -> if (workout != null) RestScreen(workout, look, onMove = model::moveRest, onGo = model::endRest, onFix = { model.show(Step.Fix) })
        Place.Fix -> if (workout != null) FixScreen(workout, look, model)
        Place.Controls -> if (workout != null) ControlsScreen(workout, state, look, model)
        Place.Exercises -> if (workout != null) ExercisesScreen(workout, look, onPick = model::jumpTo, onAdd = { model.show(Step.Adding) }, onMore = model::oneMore)
        Place.Adding -> AddScreen(state.plan, workout, onAdd = model::add)
        Place.Plates -> if (workout != null) PlatesScreen(workout, state.plan, look, onClose = model::backToSet)
        Place.Leaving -> if (workout != null) LeavingScreen(workout, look, onFinish = model::finish, onStay = model::atSet, onAdd = { model.show(Step.Adding) }, onMore = model::oneMore)
        Place.Summary -> state.finished?.let { SummaryScreen(it, state, look, onClose = model::close) }
    }
}
