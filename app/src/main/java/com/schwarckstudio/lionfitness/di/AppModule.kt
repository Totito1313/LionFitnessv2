package com.schwarckstudio.lionfitness.di

import android.content.Context
import androidx.room.Room
import com.schwarckstudio.lionfitness.data.local.LionDatabase
import com.schwarckstudio.lionfitness.data.local.dao.RoutineDao
import com.schwarckstudio.lionfitness.data.local.dao.UserDao
import com.schwarckstudio.lionfitness.data.local.dao.ExerciseDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // --- SNAPBASE SETUP ---
    // Replace with actual URL and Key
    private const val SUPABASE_URL = "https://piwqnjuzludqpsmevxjc.supabase.co"
    private const val SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InBpd3FuanV6bHVkcXBzbWV2eGpjIiwicm9sZSI6ImFub24iLCJpYXQiOjE3Njc5MzgzODIsImV4cCI6MjA4MzUxNDM4Mn0.yU0DJbf4dlVsIbJziU-exd26jZ-QhtH2V5lc3ZCe2-s"

    @Provides
    @Singleton
    fun provideSupabaseClient(): SupabaseClient {
        return createSupabaseClient(
            supabaseUrl = SUPABASE_URL,
            supabaseKey = SUPABASE_KEY
        ) {
            install(Auth)
            install(Postgrest)
            install(Storage)
        }
    }

    // --- ROOM DATABASE SETUP ---
    @Provides
    @Singleton
    fun provideLionDatabase(@ApplicationContext context: Context): LionDatabase {
        return Room.databaseBuilder(
            context,
            LionDatabase::class.java,
            "lion_fitness.db"
        )
        .fallbackToDestructiveMigration() // For development only
        .build()
    }

    @Provides
    @Singleton
    fun provideUserDao(db: LionDatabase): UserDao = db.userDao()

    @Provides
    @Singleton
    fun provideRoutineDao(db: LionDatabase): RoutineDao = db.routineDao()

    @Provides
    @Singleton
    fun provideExerciseDao(db: LionDatabase): ExerciseDao = db.exerciseDao()
}
