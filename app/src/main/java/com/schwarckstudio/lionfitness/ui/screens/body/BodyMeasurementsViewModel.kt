package com.schwarckstudio.lionfitness.ui.screens.body

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.dao.BodyDao
import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.local.entity.UserEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class BodyUiState(
    val isLoading: Boolean = true,
    /** Las medidas de cada cosa, de la más antigua a la más reciente. Solo están las que tienen alguna. */
    val series: Map<BodyMetric, List<BodyMeasurementEntity>> = emptyMap(),
    /** Del perfil; en cm y kg. */
    val height: Double? = null,
    val profileWeight: Double? = null
) {
    fun last(metric: BodyMetric): BodyMeasurementEntity? = series[metric]?.last()

    val bmi: Double? get() = bmi(last(BodyMetric.WEIGHT)?.value, height)
}

@HiltViewModel
class BodyMeasurementsViewModel @Inject constructor(
    private val bodyDao: BodyDao,
    userRepository: UserRepository
) : ViewModel() {

    private val profile: Flow<UserEntity?> = userRepository.profile.map<UserEntity, UserEntity?> { it }.onStart { emit(null) }

    val uiState: StateFlow<BodyUiState> = combine(bodyDao.getAll(), profile) { measurements, user ->
        BodyUiState(false, measurements.groupBy { it.metric }, user?.height, user?.weight)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BodyUiState())

    fun save(values: Map<BodyMetric, Double>, day: LocalDate = LocalDate.now()) {
        viewModelScope.launch { bodyDao.save(values.map { (metric, value) -> BodyMeasurementEntity(metric, day.toEpochDay(), value) }) }
    }

    fun delete(measurement: BodyMeasurementEntity) {
        viewModelScope.launch { bodyDao.delete(measurement.metric, measurement.day) }
    }
}

fun bmi(weightKg: Double?, heightCm: Double?): Double? {
    if (weightKg == null || heightCm == null || heightCm < 50) return null
    val meters = heightCm / 100
    return weightKg / (meters * meters)
}

/** Contra qué se compara la última medida: la más antigua de los 30 días anteriores a ella. */
fun List<BodyMeasurementEntity>.reference(): BodyMeasurementEntity? {
    val last = lastOrNull() ?: return null
    return firstOrNull { it.day >= last.day - 30 && it.day < last.day }
}

/** Lo que se escribió en un campo: admite coma o punto. Null si no es una medida posible. */
fun BodyMetric.parse(text: String): Double? = text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it > 0 && it <= max }
