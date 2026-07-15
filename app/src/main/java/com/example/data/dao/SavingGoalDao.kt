package com.example.data.dao

import androidx.room.*
import com.example.data.model.SavingGoal
import kotlinx.coroutines.flow.Flow

@Dao
interface SavingGoalDao {
    @Query("SELECT * FROM saving_goals ORDER BY id DESC")
    fun getAllSavingGoals(): Flow<List<SavingGoal>>

    @Query("SELECT * FROM saving_goals WHERE id = :id")
    suspend fun getSavingGoalById(id: Long): SavingGoal?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavingGoal(savingGoal: SavingGoal): Long

    @Update
    suspend fun updateSavingGoal(savingGoal: SavingGoal)

    @Delete
    suspend fun deleteSavingGoal(savingGoal: SavingGoal)

    @Query("DELETE FROM saving_goals WHERE id = :id")
    suspend fun deleteById(id: Long)
}
