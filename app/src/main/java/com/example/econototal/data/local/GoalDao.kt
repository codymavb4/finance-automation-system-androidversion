package com.example.econototal.data.local

import androidx.room.*
import com.example.econototal.data.model.GoalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals WHERE isActive = 1 LIMIT 1")
    fun getActiveGoalFlow(): Flow<GoalEntity?>

    @Query("SELECT * FROM goals WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveGoal(): GoalEntity?

    @Query("SELECT * FROM goals ORDER BY id DESC")
    fun getAllGoalsFlow(): Flow<List<GoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: GoalEntity): Long

    @Update
    suspend fun updateGoal(goal: GoalEntity)

    @Query("UPDATE goals SET isActive = 0 WHERE id != :activeGoalId")
    suspend fun deactivateOtherGoals(activeGoalId: Long)

    @Transaction
    suspend fun setActiveGoal(goal: GoalEntity) {
        val id = insertGoal(goal)
        deactivateOtherGoals(id)
    }

    @Delete
    suspend fun deleteGoal(goal: GoalEntity)

    @Query("DELETE FROM goals")
    suspend fun clearAll()
}
