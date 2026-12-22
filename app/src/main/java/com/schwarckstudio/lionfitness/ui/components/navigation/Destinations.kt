package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.Destination
import com.schwarckstudio.lionfitness.ui.navigation.Screen

/** La pantalla que abre. */
val Destination.screen: Screen
    get() = when (this) {
        Destination.Home -> Screen.Home
        Destination.Progress -> Screen.Statistics
        Destination.Training -> Screen.Workouts
        Destination.Body -> Screen.BodyMeasurements
        Destination.Profile -> Screen.Profile
        Destination.Community -> Screen.Community
        Destination.Exercises -> Screen.Exercises
        Destination.News -> Screen.News
        Destination.Settings -> Screen.Settings
    }

/** El destino al que pertenece una pantalla; null si no es de ninguno. */
val Screen.destination: Destination?
    get() = when (this) {
        Screen.Routines -> Destination.Training
        Screen.VisualComposition -> Destination.Body
        else -> Destination.entries.firstOrNull { it.screen == this }
    }

@Composable
fun Destination.label(): String = stringResource(
    when (this) {
        Destination.Home -> R.string.nav_home
        Destination.Progress -> R.string.nav_statistics_short
        Destination.Training -> R.string.nav_workouts_short
        Destination.Body -> R.string.nav_measurements_short
        Destination.Profile -> R.string.nav_profile
        Destination.Community -> R.string.nav_community
        Destination.Exercises -> R.string.nav_exercises
        Destination.News -> R.string.nav_news
        Destination.Settings -> R.string.nav_settings
    }
)

/** Su dibujo, el mismo en la isla, en el menú y donde se elige. */
@Composable
fun DestinationIcon(destination: Destination, color: Color) {
    val whole = Modifier.fillMaxSize()
    when (destination) {
        Destination.Home -> DrawSvgPath(SvgPaths.HOME_VECTOR, color, style = "fill_stroke", viewportWidth = 13f, viewportHeight = 15f)
        Destination.Progress -> DrawSvgPath(SvgPaths.STATS_VECTOR, color, style = "stroke")
        Destination.Training -> DrawSvgPath(SvgPaths.WORKOUT_VECTOR, color, style = "fill_even_odd")
        Destination.Body -> {
            DrawSvgPath(SvgPaths.MEASURE_FILL, color, style = "fill_even_odd")
            DrawSvgPath(SvgPaths.MEASURE_STROKE, color, style = "stroke")
        }
        Destination.Profile -> DrawSvgPath(SvgPaths.PROFILE_VECTOR, color, whole, viewportWidth = 24f, viewportHeight = 24f)
        Destination.Community -> DrawSvgPath(SvgPaths.COMMUNITY_VECTOR, color, whole, viewportWidth = 24f, viewportHeight = 24f)
        Destination.Exercises -> SvgPaths.ENERGY_SCORE_PARTS.forEach { DrawSvgPath(it, color, whole) }
        Destination.News -> DrawSvgPath(SvgPaths.NEWS_VECTOR, color, whole, viewportWidth = 24f, viewportHeight = 24f)
        Destination.Settings -> DrawSvgPath(SvgPaths.SETTINGS_VECTOR, color, whole, viewportWidth = 24f, viewportHeight = 24f)
    }
}

/** Los tres puntos del menú, que no es un destino. */
@Composable
fun MenuIcon(color: Color) {
    DrawSvgPath(SvgPaths.MENU_FILL, color, style = "fill")
    DrawSvgPath(SvgPaths.MENU_STROKE, color, style = "stroke")
}
