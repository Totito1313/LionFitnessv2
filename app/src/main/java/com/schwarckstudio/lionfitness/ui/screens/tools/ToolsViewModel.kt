package com.schwarckstudio.lionfitness.ui.screens.tools

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Measure
import com.schwarckstudio.lionfitness.domain.logic.Ranks
import com.schwarckstudio.lionfitness.domain.logic.estimatedMax
import com.schwarckstudio.lionfitness.domain.model.ExerciseReport
import com.schwarckstudio.lionfitness.domain.usecase.GetBodyUseCase
import com.schwarckstudio.lionfitness.domain.usecase.GetWorkoutReportsUseCase
import com.schwarckstudio.lionfitness.util.toLocalDate
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn

/** Un ejercicio con su máximo estimado de los últimos meses. */
data class ToolLift(val id: String, val name: String, val max: Double)

/** Lo que ya se sabe, para no tener que escribirlo. */
data class ToolsUiState(
    val isLoading: Boolean = true,
    /** Los que más se hacen, primero. */
    val lifts: List<ToolLift> = emptyList(),
    val squat: Double? = null, val bench: Double? = null, val deadlift: Double? = null,
    val form: BodyForm = BodyForm.Male, val weight: Double? = null, val height: Double? = null, val fat: Double? = null,
    val neck: Double? = null, val waist: Double? = null, val hips: Double? = null,
    /** El último cardio con distancia: segundos y metros. */
    val run: Pair<Int, Double>? = null
)

/** De más atrás, el máximo ya no es el de ahora. */
private const val MONTHS = 6L

@HiltViewModel
class ToolsViewModel @Inject constructor(getReports: GetWorkoutReportsUseCase, getBody: GetBodyUseCase) : ViewModel() {
    val uiState: StateFlow<ToolsUiState> = combine(getReports(), getBody()) { reports, body ->
        val from = LocalDate.now().minusMonths(MONTHS)
        val recent = reports.filter { it.startTime.toLocalDate() >= from }.flatMap { it.exercises }
        val lifts = recent.filter { it.measure == Measure.WEIGHT }.groupBy { it.exerciseId }.values
            // Los que se conocen por su máximo, antes que un jalón o un curl
            .sortedWith(compareByDescending<List<ExerciseReport>> { it.first().exerciseId in Ranks.standards }.thenByDescending { it.size }).mapNotNull { times ->
            val name = times.firstNotNullOfOrNull { it.name } ?: return@mapNotNull null
            times.mapNotNull { it.estimatedMax() }.maxOrNull()?.let { ToolLift(times.first().exerciseId, name.replaceFirstChar { letter -> letter.uppercase() }, it) }
        }
        fun best(vararg ids: String) = lifts.filter { it.id in ids }.maxOfOrNull { it.max }
        fun last(metric: BodyMetric) = body.series[metric]?.lastOrNull()?.value
        ToolsUiState(
            false, lifts, best("lf_barbell_squat"), best("lf_barbell_bench_press_medium_grip"), best("lf_barbell_deadlift", "lf_sumo_deadlift"),
            body.form, last(BodyMetric.WEIGHT) ?: body.profileWeight, body.height, last(BodyMetric.FAT), last(BodyMetric.NECK), last(BodyMetric.WAIST), last(BodyMetric.HIPS),
            reports.sortedByDescending { it.startTime }.firstNotNullOfOrNull { report ->
                report.exercises.flatMap { it.workingSets }.firstOrNull { (it.distance ?: 0.0) > 0 && (it.timeDuration ?: 0) > 0 }?.let { it.timeDuration!! to it.distance!! }
            }
        )
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ToolsUiState())
}
