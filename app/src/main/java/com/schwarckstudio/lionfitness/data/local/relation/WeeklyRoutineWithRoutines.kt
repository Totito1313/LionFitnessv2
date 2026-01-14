package com.schwarckstudio.lionfitness.data.local.relation

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.schwarckstudio.lionfitness.data.local.entity.RoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineRoutineCrossRef

data class WeeklyRoutineWithRoutines(
    @Embedded val weeklyRoutine: WeeklyRoutineEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = WeeklyRoutineRoutineCrossRef::class,
            parentColumn = "weeklyRoutineId",
            entityColumn = "routineId"
        )
    )
    val routines: List<RoutineEntity>
)
