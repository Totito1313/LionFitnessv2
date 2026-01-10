package com.schwarckstudio.lionfitness.data.manager

import com.schwarckstudio.lionfitness.data.model.UserTier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object SubscriptionManager {

    private val _currentTier = MutableStateFlow(UserTier.FREE)
    val currentTier = _currentTier.asStateFlow()

    fun setTier(tier: UserTier) {
        _currentTier.value = tier
    }

    fun canAccess(feature: Feature): Boolean {
        return when (feature) {
            Feature.BASIC_ROUTINES -> true
            Feature.ADVANCED_CHARTS -> _currentTier.value == UserTier.PLUS || _currentTier.value == UserTier.ELITE
            Feature.AI_TRAINER -> _currentTier.value == UserTier.ELITE
        }
    }
}

enum class Feature {
    BASIC_ROUTINES,
    ADVANCED_CHARTS,
    AI_TRAINER
}
