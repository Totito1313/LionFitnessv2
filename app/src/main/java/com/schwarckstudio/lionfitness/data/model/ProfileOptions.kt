package com.schwarckstudio.lionfitness.data.model

import androidx.annotation.StringRes
import com.schwarckstudio.lionfitness.R

/** [value] es como se guarda en el perfil: no se cambia ni se traduce. */
enum class Goal(val value: String, @StringRes val label: Int, @StringRes val description: Int) {
    GAIN_MUSCLE("Ganar Músculo", R.string.goal_gain_muscle, R.string.goal_gain_muscle_desc),
    GET_STRONGER("Más Fuerza", R.string.goal_get_stronger, R.string.goal_get_stronger_desc),
    LOSE_WEIGHT("Perder Peso", R.string.goal_lose_weight, R.string.goal_lose_weight_desc),
    KEEP_FIT("Mantenerse en Forma", R.string.goal_keep_fit, R.string.goal_keep_fit_desc);

    companion object {
        fun from(value: String?): Goal? = entries.find { it.value == value }
    }
}

enum class Gender(val value: String, @StringRes val label: Int) {
    FEMALE("Mujer", R.string.gender_female), MALE("Hombre", R.string.gender_male), OTHER("Otro", R.string.gender_other);

    companion object {
        fun from(value: String?): Gender? = entries.find { it.value == value }
    }
}

/** El cuerpo que se dibuja en el mapa muscular. */
enum class BodyForm(@StringRes val label: Int) {
    Male(R.string.gender_male), Female(R.string.gender_female);

    companion object {
        /** El que se eligió en Ajustes y, si no se eligió, el del perfil. Sin ninguno de los dos, el de hombre. */
        fun of(chosen: String?, gender: String?): BodyForm =
            entries.find { it.name == chosen } ?: if (Gender.from(gender) == Gender.FEMALE) Female else Male
    }
}

val AGE_RANGE = 10..110

/** En centímetros. */
val HEIGHT_RANGE = 100.0..250.0
