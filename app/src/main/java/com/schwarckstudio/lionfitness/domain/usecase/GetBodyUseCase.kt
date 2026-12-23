package com.schwarckstudio.lionfitness.domain.usecase

import com.schwarckstudio.lionfitness.data.local.dao.BodyDao
import com.schwarckstudio.lionfitness.data.local.entity.BodyMeasurementEntity
import com.schwarckstudio.lionfitness.data.local.entity.UserEntity
import com.schwarckstudio.lionfitness.data.model.BodyForm
import com.schwarckstudio.lionfitness.data.model.BodyMetric
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.data.repository.UserRepository
import com.schwarckstudio.lionfitness.domain.logic.weightOn
import com.schwarckstudio.lionfitness.domain.logic.withWholes
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

/** Lo que se sabe del cuerpo: lo que se ha medido y lo que dice el perfil. */
data class BodyFacts(
    /** Las medidas de cada cosa, de la más antigua a la más reciente. Solo están las que tienen alguna. */
    val series: Map<BodyMetric, List<BodyMeasurementEntity>> = emptyMap(),
    /** Del perfil; en cm y kg. */
    val height: Double? = null,
    val profileWeight: Double? = null,
    val form: BodyForm = BodyForm.Male
) {
    /** Lo que se pesaba ese día; sin ninguna medida, lo del perfil. */
    fun weightOn(day: LocalDate): Double? = series[BodyMetric.WEIGHT].orEmpty().weightOn(day) ?: profileWeight
}

class GetBodyUseCase @Inject constructor(
    private val bodyDao: BodyDao,
    private val userRepository: UserRepository,
    private val settings: SettingsRepository
) {
    operator fun invoke(): Flow<BodyFacts> {
        // Lo medido no espera al perfil, que puede tener que buscar la cuenta
        val profile = userRepository.profile.map<UserEntity, UserEntity?> { it }.onStart { emit(null) }
        return combine(bodyDao.getAll(), profile, settings.bodyForm) { measurements, user, chosen ->
            BodyFacts(measurements.withWholes().groupBy { it.metric }, user?.height, user?.weight, BodyForm.of(chosen, user?.gender))
        }
    }
}
