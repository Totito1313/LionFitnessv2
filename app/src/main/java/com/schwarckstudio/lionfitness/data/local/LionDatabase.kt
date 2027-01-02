package com.schwarckstudio.lionfitness.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.schwarckstudio.lionfitness.data.local.converters.ComplexTypeConverters
import com.schwarckstudio.lionfitness.data.local.converters.EnumTypeConverters
import com.schwarckstudio.lionfitness.data.local.converters.StringListConverter
import com.schwarckstudio.lionfitness.data.local.dao.BodyDao
import com.schwarckstudio.lionfitness.data.local.dao.VitalDao
import com.schwarckstudio.lionfitness.data.local.dao.ExerciseDao
import com.schwarckstudio.lionfitness.data.local.dao.ExerciseStatsDao
import com.schwarckstudio.lionfitness.data.local.dao.GymVisitDao
import com.schwarckstudio.lionfitness.data.local.dao.JournalDao
import com.schwarckstudio.lionfitness.data.local.dao.RoutineDao
import com.schwarckstudio.lionfitness.data.local.dao.SupplementDao
import com.schwarckstudio.lionfitness.data.local.dao.SyncDao
import com.schwarckstudio.lionfitness.data.local.dao.UserDao
import com.schwarckstudio.lionfitness.data.local.entity.*
import com.schwarckstudio.lionfitness.data.local.entity.GymVisitEntity

@Database(
    entities = [
        UserEntity::class,
        RoutineEntity::class,
        ExerciseEntity::class,
        RoutineExerciseCrossRef::class,
        WeeklyRoutineEntity::class,
        WeeklyRoutineRoutineCrossRef::class,
        WeeklyRoutineExecutionEntity::class,
        ProgramEntity::class,
        ProgramWeeklyRoutineCrossRef::class,
        ProgramExecutionEntity::class,
        RoutineGhostDataEntity::class,
        WeeklyRoutineGhostDataEntity::class,
        ProgramGhostDataEntity::class,
        ExerciseStatsEntity::class,
        RoutineSetEntity::class,
        WorkoutSessionEntity::class,
        WorkoutSetEntity::class,
        DailyRoutineCompletionEntity::class,
        BodyMeasurementEntity::class,
        VitalEntity::class,
        JournalEntryEntity::class,
        ProgressPhotoEntity::class,
        GymVisitEntity::class,
        SupplementPlanEntity::class,
        SupplementIntakeEntity::class,
        SyncChangeEntity::class,
        SyncStateEntity::class
    ],
    version = 36,
    exportSchema = true
)
@TypeConverters(StringListConverter::class, ComplexTypeConverters::class, EnumTypeConverters::class)
abstract class LionDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun routineDao(): RoutineDao
    abstract fun exerciseDao(): ExerciseDao
    abstract fun bodyDao(): BodyDao
    abstract fun vitalDao(): VitalDao
    abstract fun journalDao(): JournalDao
    abstract fun gymVisitDao(): GymVisitDao
    abstract fun supplementDao(): SupplementDao
    abstract fun syncDao(): SyncDao
    abstract fun exerciseStatsDao(): ExerciseStatsDao
    abstract fun workoutDao(): com.schwarckstudio.lionfitness.data.local.dao.WorkoutDao
}
