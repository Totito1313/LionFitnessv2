package com.schwarckstudio.lionfitness.domain.manager

import com.schwarckstudio.lionfitness.data.repository.CommunityRepository
import com.schwarckstudio.lionfitness.domain.logic.isOpen
import com.schwarckstudio.lionfitness.domain.logic.reached
import com.schwarckstudio.lionfitness.domain.usecase.GetWorkoutReportsUseCase
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

/** Cuenta lo que uno lleva en los retos a los que se apuntó: un número por reto, y nada más de lo entrenado. Si no cambió nada no se llama a nadie. */
@Singleton
class ChallengeTeller @Inject constructor(private val community: CommunityRepository, private val getReports: GetWorkoutReportsUseCase) {
    suspend fun tell() {
        val today = LocalDate.now()
        val open = community.state.first().challenges.filter { it.joined && it.isOpen(today) }
        if (open.isEmpty()) return
        val reports = getReports().first()
        open.forEach { challenge ->
            val value = challenge.reached(reports)
            if (challenge.me?.value != value) community.tellChallenge(challenge.id, value)
        }
    }
}
