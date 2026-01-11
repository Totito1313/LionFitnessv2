package com.schwarckstudio.lionfitness.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.schwarckstudio.lionfitness.data.local.dao.RoutineDao
import com.schwarckstudio.lionfitness.data.local.dao.UserDao
import com.schwarckstudio.lionfitness.data.local.dao.ExerciseDao
import com.schwarckstudio.lionfitness.data.local.entity.ExerciseEntity
import com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.UserEntity

@Database(entities = [UserEntity::class, RoutineEntity::class, ExerciseEntity::class], version = 3, exportSchema = false)
abstract class LionDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun routineDao(): RoutineDao
    abstract fun exerciseDao(): ExerciseDao
}
