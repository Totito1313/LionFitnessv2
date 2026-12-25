package com.schwarckstudio.lionfitness.di

import com.schwarckstudio.lionfitness.data.health.HealthConnectStore
import com.schwarckstudio.lionfitness.data.health.HealthStore
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class HealthModule {
    @Binds
    abstract fun bindHealthStore(impl: HealthConnectStore): HealthStore
}
