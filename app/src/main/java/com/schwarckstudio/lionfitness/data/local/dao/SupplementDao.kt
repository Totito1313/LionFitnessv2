package com.schwarckstudio.lionfitness.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.schwarckstudio.lionfitness.data.local.entity.SupplementIntakeEntity
import com.schwarckstudio.lionfitness.data.local.entity.SupplementPlanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SupplementDao {
    @Query("SELECT * FROM supplement_plans ORDER BY name COLLATE NOCASE")
    fun getPlans(): Flow<List<SupplementPlanEntity>>

    @Query("SELECT * FROM supplement_intakes WHERE day >= :from ORDER BY day, minute")
    fun getIntakes(from: Long): Flow<List<SupplementIntakeEntity>>

    @Upsert
    suspend fun save(plan: SupplementPlanEntity)

    @Upsert
    suspend fun save(intake: SupplementIntakeEntity)

    @Query("DELETE FROM supplement_plans WHERE id = :id")
    suspend fun deletePlan(id: String)

    @Query("DELETE FROM supplement_intakes WHERE id = :id")
    suspend fun deleteIntake(id: String)
}
