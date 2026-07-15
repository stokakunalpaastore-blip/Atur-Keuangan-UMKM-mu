package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.dao.SavingGoalDao
import com.example.data.dao.SavingLogDao
import com.example.data.dao.TransactionDao
import com.example.data.model.SavingGoal
import com.example.data.model.SavingLog
import com.example.data.model.Transaction

@Database(
    entities = [Transaction::class, SavingGoal::class, SavingLog::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun savingGoalDao(): SavingGoalDao
    abstract fun savingLogDao(): SavingLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "atur_keuangan_umkm_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
