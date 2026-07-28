package com.zyudev.mydaily.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusGoalDao {
    @Query("SELECT * FROM focus_goals")
    fun getAllFocusGoalsFlow(): Flow<List<FocusGoalEntity>>

    @Query("SELECT * FROM focus_goals")
    suspend fun getAllFocusGoals(): List<FocusGoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFocusGoal(goal: FocusGoalEntity)

    @Query("DELETE FROM focus_goals WHERE id = :id")
    suspend fun deleteFocusGoalById(id: String)

    @Query("DELETE FROM focus_goals")
    suspend fun deleteAllFocusGoals()
}
