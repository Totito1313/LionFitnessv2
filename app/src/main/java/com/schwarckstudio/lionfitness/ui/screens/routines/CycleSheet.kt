package com.schwarckstudio.lionfitness.ui.screens.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.data.local.entity.ExerciseEntity
import com.schwarckstudio.lionfitness.data.mapper.toEntity
import com.schwarckstudio.lionfitness.data.repository.ExerciseRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.domain.logic.CycleDay
import com.schwarckstudio.lionfitness.domain.logic.StrengthCycle
import com.schwarckstudio.lionfitness.domain.logic.percentLoad
import com.schwarckstudio.lionfitness.domain.repository.WorkoutRepository
import com.schwarckstudio.lionfitness.domain.usecase.LoadBase
import com.schwarckstudio.lionfitness.domain.usecase.SaveCycleUseCase
import com.schwarckstudio.lionfitness.ui.components.kit.LionButton
import com.schwarckstudio.lionfitness.ui.components.kit.LionCell
import com.schwarckstudio.lionfitness.ui.components.kit.LionSheet
import com.schwarckstudio.lionfitness.ui.components.kit.LionStepper
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.util.Units
import com.schwarckstudio.lionfitness.util.inShownWeight
import com.schwarckstudio.lionfitness.util.localWeight
import com.schwarckstudio.lionfitness.util.shownToKilos
import com.schwarckstudio.lionfitness.util.weighed
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Los cuatro levantamientos con su máximo de entrenamiento: el que se sabe o el que se pone. */
data class CycleState(val maxes: Map<CycleDay, Double?> = emptyMap(), val steps: Map<CycleDay, Double> = emptyMap(), val isSaving: Boolean = false) {
    val isReady: Boolean get() = maxes.size == CycleDay.entries.size
}

@HiltViewModel
class CycleViewModel @Inject constructor(exercises: ExerciseRepository, workouts: WorkoutRepository, settings: SettingsRepository, private val saveCycle: SaveCycleUseCase) : ViewModel() {
    private val _state = MutableStateFlow(CycleState())
    val state: StateFlow<CycleState> = _state.asStateFlow()

    /** Los que tocó la persona: los demás se siguen estimando solos. */
    private val touched = mutableSetOf<CycleDay>()

    init {
        viewModelScope.launch {
            val plates = settings.availablePlates.first()
            val bases = CycleDay.entries.mapNotNull { day ->
                val lift: ExerciseEntity = exercises.getExerciseById(day.lift).firstOrNull()?.toEntity() ?: return@mapNotNull null
                day to LoadBase.of(lift, workouts.getWorkingSets(day.lift), plates, System.currentTimeMillis())
            }.toMap()
            _state.update { CycleState(bases.mapValues { it.value.max }, bases.mapValues { it.value.step }) }
        }
    }

    fun setMax(day: CycleDay, kilos: Double) {
        touched += day
        _state.update { it.copy(maxes = it.maxes + (day to kilos)) }
    }

    fun save(onSaved: (programId: String) -> Unit) {
        val state = _state.value
        if (state.isSaving || !state.isReady) return
        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            try {
                onSaved(saveCycle(touched.mapNotNull { day -> state.maxes[day]?.let { day to it } }.toMap()))
            } finally {
                _state.update { it.copy(isSaving = false) }
            }
        }
    }
}

/** Lo que hace falta para armar el ciclo: con cuánto se empieza en cada levantamiento. */
@Composable
internal fun CycleSheet(onSaved: (programId: String) -> Unit, onDismiss: () -> Unit, viewModel: CycleViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LionSheet(onDismiss, title = stringResource(R.string.cycle_title), subtitle = stringResource(R.string.cycle_subtitle)) {
        Column(verticalArrangement = Arrangement.spacedBy(LionSpace.x10)) {
            Text(stringResource(R.string.cycle_note), color = LionTheme.colors.TextSecondary, style = LionType.secondary)
            state.maxes.forEach { (day, max) -> LiftRow(day, max, state.steps[day] ?: Units.weightStep.shownToKilos()) { viewModel.setMax(day, it) } }
            LionButton(stringResource(R.string.cycle_save), { viewModel.save(onSaved) }, Modifier.fillMaxWidth().padding(top = LionSpace.x6), enabled = state.isReady, loading = state.isSaving)
        }
    }
}

/** Con qué se empieza si aún no se sabe nada: la barra sola. */
private const val EmptyBar = 20.0
private const val MostSteps = 400

@Composable
private fun LiftRow(day: CycleDay, max: Double?, step: Double, onChange: (Double) -> Unit) = LionCell(Modifier.fillMaxWidth()) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(day.label, color = LionTheme.colors.TextPrimary, style = LionType.body.copy(fontWeight = FontWeight.SemiBold))
            val top = StrengthCycle.setsOf(1).last()
            Text(
                percentLoad(top.percent, max, step)?.let { stringResource(R.string.cycle_first, it.weighed(1), top.reps) } ?: stringResource(R.string.training_max_unknown),
                color = LionTheme.colors.TextSecondary, style = LionType.secondary
            )
        }
        val shown = (max ?: EmptyBar).inShownWeight()
        val by = step.inShownWeight()
        LionStepper((shown / by).roundToInt(), { onChange((it * by).shownToKilos()) }, 1..MostSteps, day.label, valueText = max?.localWeight(1) ?: "–", unit = Units.weight)
    }
}
