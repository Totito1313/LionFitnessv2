package com.schwarckstudio.lionfitness.ui.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.dao.BodyDao
import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.model.AGE_RANGE
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Gender
import com.schwarckstudio.lionfitness.data.model.Goal
import com.schwarckstudio.lionfitness.data.model.HEIGHT_RANGE
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.ui.screens.body.parse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

/** Nada es obligatorio. */
data class OnboardingUiState(
    val goal: Goal? = null,
    val gender: Gender? = null,
    val age: String = "",
    val height: String = "",
    val weight: String = "",
    val isSaving: Boolean = false
) {
    val ageValue: Int? get() = age.toIntOrNull()?.takeIf { it in AGE_RANGE }
    val heightValue: Double? get() = parseHeight(height)
    val weightValue: Double? get() = BodyMetric.WEIGHT.parse(weight)

    /** Lo que se escribió se entiende. En blanco también vale. */
    val isValid: Boolean
        get() = (age.isBlank() || ageValue != null) && (height.isBlank() || heightValue != null) && (weight.isBlank() || weightValue != null)
}

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val bodyDao: BodyDao
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingUiState())
    val state: StateFlow<OnboardingUiState> = _state.asStateFlow()

    fun edit(change: OnboardingUiState.() -> OnboardingUiState) = _state.update(change)

    fun save(onDone: () -> Unit) {
        val data = _state.value
        if (data.isSaving || !data.isValid) return
        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val weight = data.weightValue
            // El peso es la primera medida de Cuerpo
            if (weight != null) bodyDao.save(listOf(BodyMeasurementEntity(BodyMetric.WEIGHT, LocalDate.now().toEpochDay(), weight)))
            userRepository.updateProfile {
                copy(
                    goal = data.goal?.value ?: goal, gender = data.gender?.value ?: gender, age = data.ageValue ?: age,
                    height = data.heightValue ?: height, weight = weight ?: this.weight, isOnboarded = true
                )
            }
            _state.value = OnboardingUiState()
            onDone()
        }
    }
}

/** En centímetros. "1,75" también se entiende: son metros. */
fun parseHeight(text: String): Double? {
    val value = text.trim().replace(',', '.').toDoubleOrNull() ?: return null
    return (if (value < 3) value * 100 else value).takeIf { it in HEIGHT_RANGE }
}
