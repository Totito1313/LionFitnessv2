package com.schwarckstudio.lionfitness.ui.screens.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schwarckstudio.lionfitness.data.local.dao.BodyDao
import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.model.Gear
import com.schwarckstudio.lionfitness.data.model.Gender
import com.schwarckstudio.lionfitness.data.model.Goal
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.domain.logic.Care
import com.schwarckstudio.lionfitness.domain.logic.CoachFacts
import com.schwarckstudio.lionfitness.domain.logic.CoachRules
import com.schwarckstudio.lionfitness.domain.logic.FirstPlan
import com.schwarckstudio.lionfitness.domain.logic.GymGear
import com.schwarckstudio.lionfitness.domain.logic.HomeGear
import com.schwarckstudio.lionfitness.domain.logic.NoGear
import com.schwarckstudio.lionfitness.domain.logic.PlannedSession
import com.schwarckstudio.lionfitness.domain.logic.SetGoals
import com.schwarckstudio.lionfitness.domain.logic.StartAnswers
import com.schwarckstudio.lionfitness.domain.logic.firstPlan
import com.schwarckstudio.lionfitness.domain.logic.possibleWith
import com.schwarckstudio.lionfitness.domain.usecase.GetCoachFactsUseCase
import com.schwarckstudio.lionfitness.domain.usecase.SaveFirstPlanUseCase
import com.schwarckstudio.lionfitness.domain.usecase.SavedPlan
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Los pasos, en orden. Los siete primeros cargan la barra. */
enum class StartStep { Goal, You, Level, Gear, Days, Care, Plan, Notices, Watch, Ready }

enum class TrainPlace(val gear: Set<Gear>) { Gym(GymGear), Home(HomeGear), Nowhere(NoGear) }

/** Nada es obligatorio: lo que no se dice se queda en blanco, y no se pone un número por la persona. */
data class OnboardingUiState(
    val answers: StartAnswers = StartAnswers(),
    val place: TrainPlace = TrainPlace.Gym,
    val gender: Gender? = null, val height: Int? = null, val weight: Double? = null, val age: Int? = null,
    /** Cuántos ejercicios se pueden hacer con lo que se tiene, y de cuántos. */
    val possible: Pair<Int, Int>? = null,
    val plan: FirstPlan? = null,
    val saved: SavedPlan? = null,
    val name: String? = null,
    val isSaving: Boolean = false
) {
    /** Lo que toca hoy, si toca algo. */
    fun sessionOn(day: LocalDate): PlannedSession? = plan?.takeIf { saved != null }?.sessions?.find { it.day == day.dayOfWeek.value - 1 }

    /** Lo primero que toca desde mañana. */
    fun sessionAfter(day: LocalDate): PlannedSession? = plan?.takeIf { saved != null }?.sessions?.minByOrNull { (it.day - day.dayOfWeek.value + 7) % 7 }
}

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val users: UserRepository, private val settings: SettingsRepository, private val body: BodyDao, private val getFacts: GetCoachFactsUseCase, private val savePlan: SaveFirstPlanUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingUiState())
    val state: StateFlow<OnboardingUiState> = _state.asStateFlow()

    /** Kilos o libras: vale para toda la app desde ese momento. */
    fun setUnits(system: String) {
        viewModelScope.launch { settings.setUnitSystem(system) }
    }

    private var facts: CoachFacts? = null
    private var rules = CoachRules()

    init {
        viewModelScope.launch {
            val profile = users.profile.first()
            val wish = settings.coachWish.first()
            _state.update { state ->
                val named = state.copy(name = profile.displayName?.trim()?.substringBefore(' ')?.takeIf { it.isNotBlank() })
                // Quien vuelve a contestar parte de lo que ya había dicho
                if (!profile.isOnboarded) named else named.copy(
                    gender = Gender.from(profile.gender), height = profile.height?.toInt(), weight = profile.weight, age = profile.age,
                    answers = state.answers.copy(goal = Goal.from(profile.goal), experience = settings.experience.first(), care = settings.care.first(), minutes = wish.minutes.coerceIn(MINUTES))
                )
            }
            getFacts().first().let { facts = it.facts; rules = it.rules }
            count()
        }
    }

    fun edit(change: OnboardingUiState.() -> OnboardingUiState) = _state.update(change)

    fun answer(change: StartAnswers.() -> StartAnswers) {
        _state.update { it.copy(answers = it.answers.change()) }
        count()
    }

    fun train(place: TrainPlace) {
        _state.update { it.copy(place = place, answers = it.answers.copy(gear = place.gear)) }
        count()
    }

    /** Tocar una zona la apunta, y tocarla otra vez la quita. */
    fun touch(care: Care) = answer {
        val there = this.care.find { it.area == care.area && it.side == care.side }
        copy(care = if (there != null) this.care - there else (this.care + care).takeLast(MOST_CARE))
    }

    private fun count() {
        val known = facts ?: return
        _state.update { it.copy(possible = possibleWith(it.answers.gear, known.exercises)) }
    }

    fun makePlan() {
        viewModelScope.launch {
            val known = facts ?: getFacts().first().facts.also { facts = it }
            val answers = _state.value.answers
            val plan = withContext(Dispatchers.Default) { firstPlan(answers, known, rules) }
            _state.update { it.copy(plan = plan) }
        }
    }

    /** Guarda lo que se contó y, con [withPlan], la semana, que se pone en marcha. */
    fun save(withPlan: Boolean, onDone: (SavedPlan?) -> Unit) {
        val data = _state.value
        if (data.isSaving) return
        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val answers = data.answers
            val saved = if (withPlan) data.plan?.let { savePlan(it) } else null
            settings.setFirstRunCompleted()
            settings.setExperience(answers.experience)
            settings.setCare(answers.care)
            if (answers.experience != null && data.plan != null) settings.setSetGoals(SetGoals.write(data.plan.goals))
            settings.setCoachWish(settings.coachWish.first().copy(gear = answers.gear + Gear.Other, minutes = answers.minutes))
            // El peso es la primera medida de Cuerpo
            if (data.weight != null) body.save(listOf(BodyMeasurementEntity(BodyMetric.WEIGHT, LocalDate.now().toEpochDay(), data.weight)))
            users.updateProfile {
                copy(
                    goal = answers.goal?.value ?: goal, gender = data.gender?.value ?: gender, age = data.age ?: age, height = data.height?.toDouble() ?: height,
                    weight = data.weight ?: weight, isOnboarded = true
                )
            }
            _state.update { it.copy(isSaving = false, saved = saved) }
            onDone(saved)
        }
    }

    fun setReminder(on: Boolean) {
        viewModelScope.launch { settings.setReminder(if (on) USUAL_REMINDER else null) }
    }

    companion object {
        val MINUTES = 30..90
        private const val MOST_CARE = 4

        /** Las seis de la tarde. */
        const val USUAL_REMINDER = 18 * 60
    }
}
