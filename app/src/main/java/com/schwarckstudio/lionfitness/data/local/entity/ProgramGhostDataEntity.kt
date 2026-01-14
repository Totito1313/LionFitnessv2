package com.schwarckstudio.lionfitness.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "program_ghost_data",
    foreignKeys = [
        ForeignKey(
            entity = ProgramEntity::class,
            parentColumns = ["id"],
            childColumns = ["programId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["programId"], unique = true)]
)
data class ProgramGhostDataEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val programId: String,
    val ghostDataJson: String
)
