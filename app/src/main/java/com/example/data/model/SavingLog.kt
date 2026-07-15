package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saving_logs")
data class SavingLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val savingGoalId: Long,
    val amount: Double,
    val date: Long, // timestamp
    val type: String // "DEPOSIT" or "WITHDRAWAL"
)
