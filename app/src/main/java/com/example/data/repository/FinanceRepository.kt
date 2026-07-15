package com.example.data.repository

import com.example.data.dao.SavingGoalDao
import com.example.data.dao.SavingLogDao
import com.example.data.dao.TransactionDao
import com.example.data.model.SavingGoal
import com.example.data.model.SavingLog
import com.example.data.model.Transaction
import kotlinx.coroutines.flow.Flow

class FinanceRepository(
    private val transactionDao: TransactionDao,
    private val savingGoalDao: SavingGoalDao,
    private val savingLogDao: SavingLogDao
) {
    // Transactions
    val allTransactions: Flow<List<Transaction>> = transactionDao.getAllTransactions()

    suspend fun insertTransaction(transaction: Transaction) {
        transactionDao.insertTransaction(transaction)
    }

    suspend fun updateTransaction(transaction: Transaction) {
        transactionDao.updateTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: Transaction) {
        transactionDao.deleteTransaction(transaction)
    }

    suspend fun deleteTransactionById(id: Long) {
        transactionDao.deleteById(id)
    }

    // Saving Goals
    val allSavingGoals: Flow<List<SavingGoal>> = savingGoalDao.getAllSavingGoals()

    suspend fun insertSavingGoal(savingGoal: SavingGoal): Long {
        return savingGoalDao.insertSavingGoal(savingGoal)
    }

    suspend fun updateSavingGoal(savingGoal: SavingGoal) {
        savingGoalDao.updateSavingGoal(savingGoal)
    }

    suspend fun deleteSavingGoal(savingGoal: SavingGoal) {
        savingLogDao.deleteLogsForGoal(savingGoal.id)
        savingGoalDao.deleteSavingGoal(savingGoal)
    }

    suspend fun deleteSavingGoalById(id: Long) {
        savingLogDao.deleteLogsForGoal(id)
        savingGoalDao.deleteById(id)
    }

    // Saving Logs
    fun getLogsForGoal(goalId: Long): Flow<List<SavingLog>> {
        return savingLogDao.getLogsForGoal(goalId)
    }

    suspend fun addDeposit(goalId: Long, amount: Double, date: Long) {
        val goal = savingGoalDao.getSavingGoalById(goalId) ?: return
        val updatedAmount = goal.savedAmount + amount
        savingGoalDao.updateSavingGoal(goal.copy(savedAmount = updatedAmount))
        savingLogDao.insertLog(SavingLog(savingGoalId = goalId, amount = amount, date = date, type = "DEPOSIT"))
    }

    suspend fun addWithdrawal(goalId: Long, amount: Double, date: Long) {
        val goal = savingGoalDao.getSavingGoalById(goalId) ?: return
        val updatedAmount = (goal.savedAmount - amount).coerceAtLeast(0.0)
        savingGoalDao.updateSavingGoal(goal.copy(savedAmount = updatedAmount))
        savingLogDao.insertLog(SavingLog(savingGoalId = goalId, amount = amount, date = date, type = "WITHDRAWAL"))
    }
}
