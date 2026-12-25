package com.schwarckstudio.lionfitness.ui.components.challenges

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.schwarckstudio.lionfitness.domain.logic.BadgeKind
import com.schwarckstudio.lionfitness.domain.logic.Challenge
import com.schwarckstudio.lionfitness.domain.logic.ChallengeKind
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.inLanguage
import com.schwarckstudio.lionfitness.util.localText
import com.schwarckstudio.lionfitness.util.localWeight
import com.schwarckstudio.lionfitness.util.weighed

val BadgeKind.label: String
    get() = when (this) {
        BadgeKind.Workouts -> inLanguage("Entrenos", "Workouts")
        BadgeKind.Streak -> inLanguage("Constancia", "Consistency")
        BadgeKind.Tonnes -> inLanguage("Toneladas", "Tonnes")
        BadgeKind.Records -> inLanguage("Récords", "Records")
        BadgeKind.Exercises -> inLanguage("Variedad", "Variety")
        BadgeKind.WholeBody -> inLanguage("Cuerpo entero", "Whole body")
        BadgeKind.Hours -> inLanguage("Horas", "Hours")
    }

/** Cómo se gana, para quien no lo adivine por el nombre. */
val BadgeKind.how: String
    get() = when (this) {
        BadgeKind.Workouts -> inLanguage("Terminando entrenos.", "By finishing workouts.")
        BadgeKind.Streak -> inLanguage("Entrenando al menos una vez cada semana, sin saltarte ninguna.", "By training at least once every week, without skipping any.")
        BadgeKind.Tonnes -> inLanguage("Sumando los kilos de todas tus series.", "By adding up the kilos of all your sets.")
        BadgeKind.Records -> inLanguage("Superando tu mejor marca en un ejercicio.", "By beating your best mark in an exercise.")
        BadgeKind.Exercises -> inLanguage("Probando ejercicios distintos.", "By trying different exercises.")
        BadgeKind.WholeBody -> inLanguage("Entrenando en una misma semana pecho, espalda, hombros, brazos, abdomen y piernas.", "By training chest, back, shoulders, arms, core and legs in the same week.")
        BadgeKind.Hours -> inLanguage("Con el tiempo que pasas entrenando.", "With the time you spend training.")
    }

/** «25 entrenos». */
@Composable
fun BadgeKind.amount(value: Int): String {
    val count = value.toDouble().localText(0)
    val one = value == 1
    return count + " " + when (this) {
        BadgeKind.Workouts -> if (one) inLanguage("entreno", "workout") else inLanguage("entrenos", "workouts")
        BadgeKind.Streak -> if (one) inLanguage("semana seguida", "week in a row") else inLanguage("semanas seguidas", "weeks in a row")
        BadgeKind.Tonnes -> if (one) inLanguage("tonelada", "tonne") else inLanguage("toneladas", "tonnes")
        BadgeKind.Records -> if (one) inLanguage("récord", "record") else inLanguage("récords", "records")
        BadgeKind.Exercises -> if (one) inLanguage("ejercicio", "exercise") else inLanguage("ejercicios", "exercises")
        BadgeKind.WholeBody -> if (one) inLanguage("semana completa", "complete week") else inLanguage("semanas completas", "complete weeks")
        BadgeKind.Hours -> if (one) inLanguage("hora", "hour") else inLanguage("horas", "hours")
    }
}

val BadgeKind.icon: ImageVector
    get() = when (this) {
        BadgeKind.Workouts -> UiIcons.Barbell
        BadgeKind.Streak -> UiIcons.Flame
        BadgeKind.Tonnes -> UiIcons.Bolt
        BadgeKind.Records -> UiIcons.Trophy
        BadgeKind.Exercises -> UiIcons.Star
        BadgeKind.WholeBody -> UiIcons.Scale
        BadgeKind.Hours -> UiIcons.ClockFilled
    }

val ChallengeKind.label: String
    get() = when (this) {
        ChallengeKind.Days -> inLanguage("Días de entreno", "Training days")
        ChallengeKind.Kilos -> inLanguage("Kilos levantados", "Kilos lifted")
        ChallengeKind.Records -> inLanguage("Récords", "Records")
        ChallengeKind.WholeBody -> inLanguage("Semanas de cuerpo entero", "Whole-body weeks")
    }

val ChallengeKind.icon: ImageVector
    get() = when (this) {
        ChallengeKind.Days -> UiIcons.Calendar
        ChallengeKind.Kilos -> UiIcons.Weight
        ChallengeKind.Records -> UiIcons.Trophy
        ChallengeKind.WholeBody -> UiIcons.Scale
    }

/** «7 de 12». */
@Composable
fun Challenge.countText(): String {
    val of = inLanguage(" de ", " of ")
    return if (kind == ChallengeKind.Kilos) value.toDouble().localWeight(0) + of + goal.toDouble().weighed(0) else value.toDouble().localText(0) + of + goal.toDouble().localText(0)
}
