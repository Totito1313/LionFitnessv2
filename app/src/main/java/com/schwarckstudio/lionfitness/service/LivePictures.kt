package com.schwarckstudio.lionfitness.service

import android.content.Context
import android.graphics.drawable.Icon
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import com.schwarckstudio.lionfitness.data.local.entity.RoutineSetEntity
import com.schwarckstudio.lionfitness.data.local.model.SetType
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.domain.logic.kind
import com.schwarckstudio.lionfitness.domain.manager.ActiveWorkoutState
import com.schwarckstudio.lionfitness.domain.model.ActiveWorkoutExercise
import com.schwarckstudio.lionfitness.domain.model.PlannedLine
import com.schwarckstudio.lionfitness.domain.model.RoutineLook
import com.schwarckstudio.lionfitness.ui.components.exercises.colorIn
import com.schwarckstudio.lionfitness.ui.components.phone.PhoneArt
import com.schwarckstudio.lionfitness.ui.theme.Appearance
import com.schwarckstudio.lionfitness.ui.theme.DesignTokens
import com.schwarckstudio.lionfitness.ui.theme.LightLionColors
import com.schwarckstudio.lionfitness.ui.theme.parseHexColor
import com.schwarckstudio.lionfitness.ui.theme.parseHexColor

/** Los dibujos de la notificación: el músculo de cada ejercicio, en su círculo. Se guardan: la barra se vuelve a publicar cada pocos segundos. */
class LivePictures(context: Context, form: BodyForm = BodyForm.Male) {
    private val colors = LightLionColors
    private val art = PhoneArt(context, colors, Appearance(), DesignTokens(), form)
    private val drawn = mutableMapOf<String, Icon>()

    /** El color de la rutina: el que se le puso o el de lo que más trabaja. */
    fun colorOf(state: ActiveWorkoutState, own: String?): Int = (own?.let(::parseHexColor) ?: state.kind.colorIn(colors)).toArgb()

    fun medal(exercise: ActiveWorkoutExercise, color: Int): Icon = drawn.getOrPut("${exercise.exerciseId}-$color") {
        val look = RoutineLook(exercise.exerciseId, exercise.exerciseName, exercises = listOf(PlannedLine(exercise.exerciseId, exercise.exerciseName, exercise.work, exercise.measure, listOf(RoutineSetEntity(routineId = "", exerciseId = exercise.exerciseId, setNumber = 1, type = SetType.NORMAL)))))
        Icon.createWithBitmap(art.medal(look, androidx.compose.ui.graphics.Color(color)).asAndroidBitmap())
    }
}
