package com.schwarckstudio.lionfitness.di

import com.schwarckstudio.lionfitness.data.repository.AuthRepository
import com.schwarckstudio.lionfitness.data.repository.AuthRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository
    
    // Existing bindings (assuming they might be here or checking if I should add this file)
    // If RoutineRepository binding exists elsewhere, I should check first. 
    // Since I cannot see other files yet, I will create a dedicated AuthRepositoryModule to be safe and avoid conflict.
}
