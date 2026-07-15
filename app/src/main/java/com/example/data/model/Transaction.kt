package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // "INCOME" or "EXPENSE"
    val amount: Double,
    val category: String, // e.g., "Penjualan", "Modal", "Bahan Baku", "Operasional", "Gaji", "Lain-lain"
    val date: Long, // timestamp
    val note: String
)
