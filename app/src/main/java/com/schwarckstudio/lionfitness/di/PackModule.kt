package com.schwarckstudio.lionfitness.di

import com.schwarckstudio.lionfitness.data.pack.PackChannels
import com.schwarckstudio.lionfitness.data.pack.SupabasePackChannels
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class PackModule {
    @Binds
    abstract fun bindPackChannels(impl: SupabasePackChannels): PackChannels
}
