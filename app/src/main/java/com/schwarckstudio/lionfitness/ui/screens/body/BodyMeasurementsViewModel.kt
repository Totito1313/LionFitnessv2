package com.schwarckstudio.lionfitness.ui.screens.body

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.dao.BodyDao
import com.schwarckstudio.lionfitness.data.local.dao.VitalDao
import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.local.entity.VitalEntity
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Vital
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.BodyRatio
import com.schwarckstudio.lionfitness.domain.logic.Composition
import com.schwarckstudio.lionfitness.domain.logic.Sides
import com.schwarckstudio.lionfitness.domain.logic.WeightGoal
import com.schwarckstudio.lionfitness.domain.logic.WeightPlan
import com.schwarckstudio.lionfitness.domain.logic.compositionOf
import com.schwarckstudio.lionfitness.domain.logic.ratiosOf
import com.schwarckstudio.lionfitness.domain.logic.sidesOf
import com.schwarckstudio.lionfitness.domain.logic.tapeFat
import com.schwarckstudio.lionfitness.domain.logic.waistToHeight
import com.schwarckstudio.lionfitness.domain.usecase.GetBodyUseCase
import com.schwarckstudio.lionfitness.util.stored
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BodyUiState(
    val isLoading: Boolean = true,
    /** Las medidas de cada cosa, de la más antigua a la más reciente. Solo están las que tienen alguna. */
    val series: Map<BodyMetric, List<BodyMeasurementEntity>> = emptyMap(),
    /** Del perfil; en cm y kg. */
    val height: Double? = null,
    val profileWeight: Double? = null,
    val form: BodyForm = BodyForm.Male,
    /** El peso al que se quiere llegar; null si no se ha puesto. */
    val goal: Double? = null,
    /** Cómo se va hacia él; null sin meta o sin ningún peso. */
    val plan: WeightPlan? = null,
    /** Un punto por cada medida de grasa que tenga un peso cercano. */
    val points: List<Composition> = emptyList(),
    /** La grasa que sale de la cinta; null si falta alguna medida. */
    val tapeFat: Double? = null,
    /** Lo que mide el reloj solo, de lo más antiguo a lo más reciente. Solo está lo que tiene algo. */
    val vitals: Map<Vital, List<VitalEntity>> = emptyMap()
) {
    fun last(metric: BodyMetric): BodyMeasurementEntity? = series[metric]?.last()

    val bmi: Double? get() = bmi(last(BodyMetric.WEIGHT)?.value, height)
    val ratios: List<BodyRatio> get() = ratiosOf(series)
    /** Los sitios medidos en cada lado. */
    val sides: List<Sides> get() = BodyMetric.PERIMETERS.mapNotNull { series.sidesOf(it) }
    val waistToHeight: Double? get() = waistToHeight(last(BodyMetric.WAIST)?.value, height)
}

@HiltViewModel
class BodyMeasurementsViewModel @Inject constructor(
    private val bodyDao: BodyDao,
    vitalDao: VitalDao,
    getBody: GetBodyUseCase,
    private val settings: SettingsRepository
) : ViewModel() {

    val uiState: StateFlow<BodyUiState> = combine(getBody(), settings.weightGoal, vitalDao.getAll()) { body, goal, vitals ->
        val weights = body.series[BodyMetric.WEIGHT].orEmpty()
        BodyUiState(
            false, body.series, body.height, body.profileWeight, body.form, goal,
            plan = goal?.let { WeightGoal.planOf(it, weights, LocalDate.now()) },
            points = compositionOf(weights, body.series[BodyMetric.FAT].orEmpty()),
            tapeFat = tapeFat(body.form, body.height, body.series),
            vitals = vitals.groupBy { it.vital }.toSortedMap()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BodyUiState())

    fun save(values: Map<BodyMetric, Double>, day: LocalDate = LocalDate.now()) {
        viewModelScope.launch { bodyDao.save(values.map { (metric, value) -> BodyMeasurementEntity(metric, day.toEpochDay(), value) }) }
    }

    fun delete(measurement: BodyMeasurementEntity) {
        viewModelScope.launch { bodyDao.delete(listOf(measurement.metric) + measurement.metric.sides, measurement.day) }
    }

    /** Null la quita. */
    fun setGoal(kilos: Double?) {
        viewModelScope.launch { settings.setWeightGoal(kilos) }
    }
}

/** Por debajo de este IMC, la Organización Mundial de la Salud habla de bajo peso en adultos. */
const val LEAST_BMI = 18.5

fun bmi(weightKg: Double?, heightCm: Double?): Double? {
    if (weightKg == null || heightCm == null || heightCm < 50) return null
    val meters = heightCm / 100
    return weightKg / (meters * meters)
}

/** Lo que se escribió en un campo: admite coma o punto. Null si no es una medida posible. */
fun BodyMetric.parse(text: String): Double? = text.trim().replace(',', '.').toDoubleOrNull()?.let(::stored)?.takeIf { it > 0 && it <= max }
