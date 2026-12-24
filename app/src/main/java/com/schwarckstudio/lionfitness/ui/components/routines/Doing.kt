package com.schwarckstudio.lionfitness.ui.components.routines

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.res.stringResource
import com.schwarckstudio.lionfitness.R

/** La rutina que se está entrenando ahora mismo, si hay alguna. */
val LocalDoing = compositionLocalOf<String?> { null }

/** Lo que dice el botón de empezar una rutina: si es la que está en marcha, no se empieza otra vez, se sigue. */
@Composable
fun startText(routineId: String, usual: String): String = if (routineId == LocalDoing.current) stringResource(R.string.train_keep_going) else usual
