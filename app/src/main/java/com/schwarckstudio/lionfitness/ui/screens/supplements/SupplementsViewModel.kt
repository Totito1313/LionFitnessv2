package com.schwarckstudio.lionfitness.ui.screens.supplements

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.SupplementCatalog
import com.schwarckstudio.lionfitness.data.local.dao.SupplementDao
import com.schwarckstudio.lionfitness.data.local.entity.SupplementIntakeEntity
import com.schwarckstudio.lionfitness.data.local.entity.SupplementPlanEntity
import com.schwarckstudio.lionfitness.domain.logic.Dose
import com.schwarckstudio.lionfitness.domain.logic.dosesOn
import com.schwarckstudio.lionfitness.domain.logic.keptUp
import com.schwarckstudio.lionfitness.domain.logic.looseOn
import com.schwarckstudio.lionfitness.domain.logic.overLimit
import com.schwarckstudio.lionfitness.domain.model.Amount
import com.schwarckstudio.lionfitness.domain.model.Substance
import com.schwarckstudio.lionfitness.service.SupplementReminder
import com.schwarckstudio.lionfitness.service.taken
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SupplementsUiState(
    val isLoading: Boolean = true, val substances: List<Substance> = emptyList(), val plans: List<SupplementPlanEntity> = emptyList(), val doses: List<Dose> = emptyList(),
    /** Lo tomado hoy que ya no está en ningún plan. */
    val loose: List<SupplementIntakeEntity> = emptyList(),
    /** Las tomas hechas y las que tocaban en la última semana. */
    val week: Pair<Int, Int> = 0 to 0,
    /** Lo que hoy pasa de su tope, y cuánto suma. */
    val over: List<Pair<Substance, Amount>> = emptyList()
) {
    fun substance(id: String?): Substance? = substances.find { it.id == id }
}

@HiltViewModel
class SupplementsViewModel @Inject constructor(private val catalog: SupplementCatalog, private val dao: SupplementDao, private val reminder: SupplementReminder) : ViewModel() {
    /** Cada minuto: pasada la medianoche, «hoy» es otro día. */
    private val clock = flow {
        while (true) {
            emit(LocalDateTime.now())
            delay(60_000L)
        }
    }

    val uiState: StateFlow<SupplementsUiState> = combine(clock, dao.getPlans(), dao.getIntakes(LocalDate.now().minusDays(DAYS_BACK).toEpochDay())) { now, plans, intakes ->
        val all = catalog.all()
        val doses = dosesOn(now.toLocalDate(), plans, intakes)
        SupplementsUiState(
            false, all, plans, doses, looseOn(now.toLocalDate(), plans, intakes), keptUp(now, plans, intakes), all.mapNotNull { item -> overLimit(item, doses)?.let { item to it } }
        )
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SupplementsUiState())

    fun mark(dose: Dose) = change {
        dose.intake?.let { dao.deleteIntake(it.id) } ?: dao.save(dose.plan.taken(LocalDate.now().toEpochDay(), dose.minute))
    }

    fun save(plan: SupplementPlanEntity) = change { dao.save(plan) }
    fun delete(plan: SupplementPlanEntity) = change { dao.deletePlan(plan.id) }
    fun forget(intake: SupplementIntakeEntity) = change { dao.deleteIntake(intake.id) }

    private fun change(what: suspend () -> Unit) {
        viewModelScope.launch {
            what()
            reminder.schedule()
        }
    }

    private companion object {
        const val DAYS_BACK = 8L
    }
}
