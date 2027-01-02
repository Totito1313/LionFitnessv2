package com.schwarckstudio.lionfitness.di

import android.content.Context
import androidx.room.Room
import com.schwarckstudio.lionfitness.data.local.DatabaseMigrations
import com.schwarckstudio.lionfitness.data.local.LionDatabase
import com.schwarckstudio.lionfitness.data.local.dao.BodyDao
import com.schwarckstudio.lionfitness.data.local.dao.VitalDao
import com.schwarckstudio.lionfitness.data.local.dao.ExerciseDao
import com.schwarckstudio.lionfitness.data.local.dao.ExerciseStatsDao
import com.schwarckstudio.lionfitness.data.local.dao.GymVisitDao
import com.schwarckstudio.lionfitness.data.local.dao.SupplementDao
import com.schwarckstudio.lionfitness.data.local.dao.JournalDao
import com.schwarckstudio.lionfitness.data.local.dao.RoutineDao
import com.schwarckstudio.lionfitness.data.local.dao.UserDao
import com.schwarckstudio.lionfitness.data.local.dao.WorkoutDao
import com.schwarckstudio.lionfitness.data.sync.ChangeTracking
import com.schwarckstudio.lionfitness.data.sync.SupabaseCloud
import com.schwarckstudio.lionfitness.data.sync.SyncDocs
import com.schwarckstudio.lionfitness.data.sync.SyncEngine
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
        .addMigrations(*DatabaseMigrations.ALL_MIGRATIONS)
        .addCallback(ChangeTracking)
        // Nada se borra al actualizar: si falta una migración, la app falla en las pruebas y no en el teléfono.
        // Solo las versiones de antes de la primera migración, que nunca salieron del desarrollo, empiezan de cero.
        .fallbackToDestructiveMigrationFrom(dropAllTables = true, *(1 until DatabaseMigrations.ALL_MIGRATIONS.first().startVersion).toList().toIntArray())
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

    @Provides
    fun provideVitalDao(db: LionDatabase): VitalDao = db.vitalDao()

    @Provides
    @Singleton
    fun provideSyncEngine(db: LionDatabase, docs: SyncDocs, cloud: SupabaseCloud): SyncEngine = SyncEngine(db, docs, cloud)

    @Provides
    fun provideJournalDao(db: LionDatabase): JournalDao = db.journalDao()

    @Provides
    fun provideGymVisitDao(db: LionDatabase): GymVisitDao = db.gymVisitDao()

    @Provides
    fun provideSupplementDao(db: LionDatabase): SupplementDao = db.supplementDao()
}
