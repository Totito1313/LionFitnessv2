package com.schwarckstudio.lionfitness.di

import com.schwarckstudio.lionfitness.data.repository.BodyScreenRepository
import com.schwarckstudio.lionfitness.data.repository.BodyScreenRepositoryImpl
import com.schwarckstudio.lionfitness.data.repository.SettingsRepository
import com.schwarckstudio.lionfitness.data.repository.SettingsRepositoryImpl
import com.schwarckstudio.lionfitness.data.repository.StatisticsScreenRepository
import com.schwarckstudio.lionfitness.data.repository.StatisticsScreenRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindBodyScreenRepository(
        bodyScreenRepositoryImpl: BodyScreenRepositoryImpl
    ): BodyScreenRepository

    @Binds
    @Singleton
    abstract fun bindStatisticsScreenRepository(
        statisticsScreenRepositoryImpl: StatisticsScreenRepositoryImpl
    ): StatisticsScreenRepository

    @Binds
    @Singleton
    abstract fun bindRoutinesRepository(
        routinesRepositoryImpl: com.schwarckstudio.lionfitness.data.repository.RoutinesRepositoryImpl
    ): com.schwarckstudio.lionfitness.data.repository.RoutinesRepository

    @Binds
    @Singleton
    abstract fun bindSharedContentRepository(
        sharedContentRepositoryImpl: com.schwarckstudio.lionfitness.data.repository.SharedContentRepositoryImpl
    ): com.schwarckstudio.lionfitness.data.repository.SharedContentRepository

    @Binds
    @Singleton
    abstract fun bindWorkoutRepository(
        workoutRepositoryImpl: com.schwarckstudio.lionfitness.data.repository.WorkoutRepositoryImpl
    ): com.schwarckstudio.lionfitness.domain.repository.WorkoutRepository

    @Binds
    @Singleton
    abstract fun bindWearableManager(
        wearableManagerImpl: com.schwarckstudio.lionfitness.data.manager.WearableManagerImpl
    ): com.schwarckstudio.lionfitness.domain.manager.WearableManager
}

