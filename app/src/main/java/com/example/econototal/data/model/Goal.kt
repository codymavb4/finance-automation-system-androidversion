package com.example.econototal.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
data class Goal(
    val id: Long = 0,
    val name: String,
    val targetAmount: Double,
    val targetDate: String, // YYYY-MM-DD
    val isActive: Boolean = true
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val targetAmount: Double,
    val targetDate: String,
    val isActive: Boolean = true
) {
    fun toDomain() = Goal(
        id = id,
        name = name,
        targetAmount = targetAmount,
        targetDate = targetDate,
        isActive = isActive
    )
}

fun Goal.toEntity() = GoalEntity(
    id = id,
    name = name,
    targetAmount = targetAmount,
    targetDate = targetDate,
    isActive = isActive
)
