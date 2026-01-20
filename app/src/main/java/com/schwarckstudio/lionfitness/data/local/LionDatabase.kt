package com.schwarckstudio.lionfitness.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.schwarckstudio.lionfitness.data.local.converters.ComplexTypeConverters
import com.schwarckstudio.lionfitness.data.local.converters.StringListConverter
import com.schwarckstudio.lionfitness.data.local.dao.ExerciseDao
import com.schwarckstudio.lionfitness.data.local.dao.ExerciseStatsDao
import com.schwarckstudio.lionfitness.data.local.dao.RoutineDao
import com.schwarckstudio.lionfitness.data.local.dao.UserDao
import com.schwarckstudio.lionfitness.data.local.converters.EnumTypeConverters
import com.schwarckstudio.lionfitness.data.local.entity.*

@Database(
    entities = [
        UserEntity::class,
        RoutineEntity::class,
        ExerciseEntity::class,
        WeeklyRoutineEntity::class,
        ProgramEntity::class,
        ExerciseStatsEntity::class,
        // Ghost Data
        RoutineGhostDataEntity::class,
        WeeklyRoutineGhostDataEntity::class,
        ProgramGhostDataEntity::class,
        // Relations (Bridge Tables)
        RoutineExerciseCrossRef::class,
        WeeklyRoutineRoutineCrossRef::class,
        ProgramWeeklyRoutineCrossRef::class,
        ProgramExecutionEntity::class,
        WeeklyRoutineExecutionEntity::class
    ],
    version = 11,
    exportSchema = false
)
@TypeConverters(StringListConverter::class, ComplexTypeConverters::class, EnumTypeConverters::class)
abstract class LionDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun routineDao(): RoutineDao
    abstract fun exerciseDao(): ExerciseDao
    abstract fun exerciseStatsDao(): ExerciseStatsDao
}
