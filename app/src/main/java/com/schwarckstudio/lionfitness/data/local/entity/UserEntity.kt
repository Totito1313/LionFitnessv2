package com.schwarckstudio.lionfitness.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val email: String,
    val displayName: String?,
    val photoUrl: String?,
    val tier: String = "FREE", // FREE, PLUS, ELITE
    val isOnboarded: Boolean = false,
    val gender: String? = null,
    val age: Int? = null,
    val weight: Double? = null, // kg
    val height: Double? = null, // cm
    val goal: String? = null
)
