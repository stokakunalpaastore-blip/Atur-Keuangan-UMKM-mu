package com.example.data.dao

import androidx.room.*
import com.example.data.model.SavingLog
import kotlinx.coroutines.flow.Flow

@Dao
interface SavingLogDao {
    @Query("SELECT * FROM saving_logs WHERE savingGoalId = :goalId ORDER BY date DESC")
    fun getLogsForGoal(goalId: Long): Flow<List<SavingLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: SavingLog)

    @Delete
    suspend fun deleteLog(log: SavingLog)

    @Query("DELETE FROM saving_logs WHERE savingGoalId = :goalId")
    suspend fun deleteLogsForGoal(goalId: Long)
}
