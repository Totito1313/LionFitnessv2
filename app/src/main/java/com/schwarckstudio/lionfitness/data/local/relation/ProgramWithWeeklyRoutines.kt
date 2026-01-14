package com.schwarckstudio.lionfitness.data.local.relation

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.schwarckstudio.lionfitness.data.local.entity.ProgramEntity
import com.schwarckstudio.lionfitness.data.local.entity.ProgramWeeklyRoutineCrossRef
import com.schwarckstudio.lionfitness.data.local.entity.WeeklyRoutineEntity

data class ProgramWithWeeklyRoutines(
    @Embedded val program: ProgramEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = ProgramWeeklyRoutineCrossRef::class,
            parentColumn = "programId",
            entityColumn = "weeklyRoutineId"
        )
    )
    val weeklyRoutines: List<WeeklyRoutineEntity>
)
