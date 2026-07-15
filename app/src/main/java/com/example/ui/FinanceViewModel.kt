package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.SavingGoal
import com.example.data.model.SavingLog
import com.example.data.model.Transaction
import com.example.data.repository.FinanceRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class FinanceViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FinanceRepository

    init {
        val db = AppDatabase.getDatabase(application)
        repository = FinanceRepository(
            db.transactionDao(),
            db.savingGoalDao(),
            db.savingLogDao()
        )
    }

    // All general transactions
    val transactions: StateFlow<List<Transaction>> = repository.allTransactions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // All saving goals
    val savingGoals: StateFlow<List<SavingGoal>> = repository.allSavingGoals
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Financial summaries
    val totalIncome: StateFlow<Double> = transactions
        .map { list -> list.filter { it.type == "INCOME" }.sumOf { it.amount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalExpense: StateFlow<Double> = transactions
        .map { list -> list.filter { it.type == "EXPENSE" }.sumOf { it.amount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val netBalance: StateFlow<Double> = combine(totalIncome, totalExpense) { income, expense ->
        income - expense
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalSavingsAccumulated: StateFlow<Double> = savingGoals
        .map { list -> list.sumOf { it.savedAmount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Transactions actions
    fun addTransaction(type: String, amount: Double, category: String, date: Long, note: String) {
        viewModelScope.launch {
            repository.insertTransaction(
                Transaction(type = type, amount = amount, category = category, date = date, note = note)
            )
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    // Saving Goals actions
    fun addSavingGoal(title: String, targetAmount: Double, targetDate: Long, note: String) {
        viewModelScope.launch {
            repository.insertSavingGoal(
                SavingGoal(title = title, targetAmount = targetAmount, savedAmount = 0.0, targetDate = targetDate, note = note)
            )
        }
    }

    fun deleteSavingGoal(savingGoal: SavingGoal) {
        viewModelScope.launch {
            repository.deleteSavingGoal(savingGoal)
        }
    }

    // Saving logs action
    fun depositToSavings(goalId: Long, amount: Double, date: Long) {
        viewModelScope.launch {
            repository.addDeposit(goalId, amount, date)
        }
    }

    fun withdrawFromSavings(goalId: Long, amount: Double, date: Long) {
        viewModelScope.launch {
            repository.addWithdrawal(goalId, amount, date)
        }
    }

    fun getLogsForGoal(goalId: Long): Flow<List<SavingLog>> {
        return repository.getLogsForGoal(goalId)
    }
}
