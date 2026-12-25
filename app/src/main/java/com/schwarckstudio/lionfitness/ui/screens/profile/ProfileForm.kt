package com.schwarckstudio.lionfitness.ui.screens.profile

import com.schwarckstudio.lionfitness.data.model.AGE_RANGE
import com.schwarckstudio.lionfitness.data.model.Gender
import com.schwarckstudio.lionfitness.data.model.Goal
import com.schwarckstudio.lionfitness.data.model.HEIGHT_RANGE
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.feetToCentimeters

/** Lo que se escribe al editar el perfil. Nada es obligatorio. */
data class ProfileForm(val goal: Goal? = null, val gender: Gender? = null, val age: String = "", val height: String = "") {
    val ageValue: Int? get() = age.toIntOrNull()?.takeIf { it in AGE_RANGE }
    val heightValue: Double? get() = parseHeight(height)

    /** Lo que se escribió se entiende. En blanco también vale. */
    val isValid: Boolean get() = (age.isBlank() || ageValue != null) && (height.isBlank() || heightValue != null)
}

/** En centímetros. "1,75" también se entiende: son metros. Con pulgadas, pies y pulgadas. */
fun parseHeight(text: String): Double? {
    if (Units.isImperial) return text.feetToCentimeters()?.takeIf { it in HEIGHT_RANGE }
    val value = text.trim().replace(',', '.').toDoubleOrNull() ?: return null
    return (if (value < 3) value * 100 else value).takeIf { it in HEIGHT_RANGE }
}
