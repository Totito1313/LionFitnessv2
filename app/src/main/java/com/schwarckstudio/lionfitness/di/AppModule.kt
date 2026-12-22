package com.schwarckstudio.lionfitness.di

import android.content.Context
import androidx.room.Room
import com.schwarckstudio.lionfitness.data.local.LionDatabase
import com.schwarckstudio.lionfitness.data.local.dao.RoutineDao
import com.schwarckstudio.lionfitness.data.local.dao.WorkoutDao
import com.schwarckstudio.lionfitness.data.local.dao.UserDao
import com.schwarckstudio.lionfitness.data.local.dao.ExerciseDao
import com.schwarckstudio.lionfitness.data.local.dao.BodyDao
import com.schwarckstudio.lionfitness.data.local.dao.ExerciseStatsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // --- ROOM DATABASE SETUP ---
    @Provides
    @Singleton
    fun provideLionDatabase(@ApplicationContext context: Context): LionDatabase {
        return Room.databaseBuilder(
            context,
            LionDatabase::class.java,
            "lion_fitness.db"
        )
        .addMigrations(*com.schwarckstudio.lionfitness.data.local.DatabaseMigrations.ALL_MIGRATIONS)
        .fallbackToDestructiveMigration() // For development only - fallback if migration fails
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
    fun provideWorkoutDao(database: LionDatabase): WorkoutDao = database.workoutDao()

    @Provides
    @Singleton
    fun provideExerciseDao(db: LionDatabase): ExerciseDao = db.exerciseDao()

    @Provides
    @Singleton
    fun provideExerciseStatsDao(db: LionDatabase): ExerciseStatsDao = db.exerciseStatsDao()

    @Provides
    @Singleton
    fun provideBodyDao(db: LionDatabase): BodyDao = db.bodyDao()
}
