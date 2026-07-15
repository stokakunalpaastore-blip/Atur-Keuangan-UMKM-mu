package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.FinanceViewModel
import com.example.ui.components.AppHeader
import com.example.ui.screens.ArusKasScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.MenabungScreen
import com.example.ui.theme.MyApplicationTheme

enum class ScreenTab(val title: String, val icon: ImageVector) {
    DASHBOARD("Beranda", Icons.Default.Dashboard),
    ARUS_KAS("Arus Kas", Icons.Default.SwapVert),
    MENABUNG("Menabung", Icons.Default.Savings)
}

class MainActivity : ComponentActivity() {
    private val viewModel: FinanceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                var currentTab by remember { mutableStateOf(ScreenTab.DASHBOARD) }
                var directAddDialogType by remember { mutableStateOf<String?>(null) }

                // Collect states from database
                val transactions by viewModel.transactions.collectAsStateWithLifecycle()
                val savingGoals by viewModel.savingGoals.collectAsStateWithLifecycle()

                val netBalance by viewModel.netBalance.collectAsStateWithLifecycle()
                val totalIncome by viewModel.totalIncome.collectAsStateWithLifecycle()
                val totalExpense by viewModel.totalExpense.collectAsStateWithLifecycle()
                val totalSavingsAccumulated by viewModel.totalSavingsAccumulated.collectAsStateWithLifecycle()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = { AppHeader() },
                    bottomBar = {
                        NavigationBar(
                            modifier = Modifier.testTag("bottom_nav_bar"),
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp
                        ) {
                            ScreenTab.entries.forEach { tab ->
                                val isSelected = currentTab == tab
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { currentTab = tab },
                                    icon = { 
                                        Icon(
                                            imageVector = tab.icon, 
                                            contentDescription = tab.title
                                        ) 
                                    },
                                    label = { Text(text = tab.title) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primary,
                                        unselectedIconColor = com.example.ui.theme.SophisticatedSecondaryText,
                                        unselectedTextColor = com.example.ui.theme.SophisticatedSecondaryText
                                    ),
                                    modifier = Modifier.testTag("nav_item_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (currentTab) {
                            ScreenTab.DASHBOARD -> {
                                DashboardScreen(
                                    netBalance = netBalance,
                                    totalIncome = totalIncome,
                                    totalExpense = totalExpense,
                                    totalSavings = totalSavingsAccumulated,
                                    recentTransactions = transactions,
                                    onAddTransactionClick = { type ->
                                        directAddDialogType = type
                                        currentTab = ScreenTab.ARUS_KAS
                                    },
                                    onAddSavingGoalClick = {
                                        currentTab = ScreenTab.MENABUNG
                                    },
                                    onViewAllTransactionsClick = {
                                        currentTab = ScreenTab.ARUS_KAS
                                    }
                                )
                            }
                            ScreenTab.ARUS_KAS -> {
                                ArusKasScreen(
                                    transactions = transactions,
                                    onAddTransaction = { type, amount, category, date, note ->
                                        viewModel.addTransaction(type, amount, category, date, note)
                                    },
                                    onDeleteTransaction = { tx ->
                                        viewModel.deleteTransaction(tx)
                                    },
                                    showDirectAddDialogType = directAddDialogType,
                                    onResetDirectAddDialogType = { directAddDialogType = null }
                                )
                            }
                            ScreenTab.MENABUNG -> {
                                MenabungScreen(
                                    savingGoals = savingGoals,
                                    onGetLogsForGoal = { goalId -> viewModel.getLogsForGoal(goalId) },
                                    onAddSavingGoal = { title, targetAmt, targetDate, note ->
                                        viewModel.addSavingGoal(title, targetAmt, targetDate, note)
                                    },
                                    onDeleteSavingGoal = { goal ->
                                        viewModel.deleteSavingGoal(goal)
                                    },
                                    onDeposit = { goalId, amount, date ->
                                        viewModel.depositToSavings(goalId, amount, date)
                                    },
                                    onWithdraw = { goalId, amount, date ->
                                        viewModel.withdrawFromSavings(goalId, amount, date)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
