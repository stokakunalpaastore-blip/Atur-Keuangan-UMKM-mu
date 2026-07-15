package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.SavingGoal
import com.example.data.model.SavingLog
import com.example.ui.components.formatDate
import com.example.ui.components.formatRupiah
import com.example.ui.theme.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

@Composable
fun MenabungScreen(
    savingGoals: List<SavingGoal>,
    onGetLogsForGoal: (Long) -> Flow<List<SavingLog>>,
    onAddSavingGoal: (title: String, targetAmount: Double, targetDate: Long, note: String) -> Unit,
    onDeleteSavingGoal: (SavingGoal) -> Unit,
    onDeposit: (goalId: Long, amount: Double, date: Long) -> Unit,
    onWithdraw: (goalId: Long, amount: Double, date: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddGoalDialog by remember { mutableStateOf(false) }
    var selectedGoalForDetail by remember { mutableStateOf<SavingGoal?>(null) }

    // If active goal details dialog is shown, fetch its logs
    val activeGoalLogs by remember(selectedGoalForDetail) {
        selectedGoalForDetail?.let { onGetLogsForGoal(it.id) } ?: emptyFlow()
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    // Update selected goal details if it changes in database list (e.g. after deposit/withdraw)
    val updatedSelectedGoal = remember(savingGoals, selectedGoalForDetail) {
        savingGoals.find { it.id == selectedGoalForDetail?.id }
    }
    LaunchedEffect(updatedSelectedGoal) {
        if (selectedGoalForDetail != null) {
            selectedGoalForDetail = updatedSelectedGoal
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("menabung_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header card summarizing total targets vs total saved
            if (savingGoals.isNotEmpty()) {
                val totalTarget = savingGoals.sumOf { it.targetAmount }
                val totalSaved = savingGoals.sumOf { it.savedAmount }
                val overallProgress = if (totalTarget > 0) (totalSaved / totalTarget).toFloat() else 0f

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                brush = androidx.compose.ui.graphics.Brush.linearGradient(
                                    colors = listOf(DeepPurpleStart, DeepPurpleEnd)
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Savings, contentDescription = null, tint = SavingsGold)
                            Text(
                                text = "Akumulasi Rencana Tabungan",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Total Terkumpul",
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = formatRupiah(totalSaved),
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Total Target",
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = formatRupiah(totalTarget),
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        LinearProgressIndicator(
                            progress = { overallProgress.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp),
                            color = SavingsGold,
                            trackColor = Color.White.copy(alpha = 0.2f),
                            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                        )
                    }
                }
            }

            // Saving Goals List
            if (savingGoals.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Savings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Belum Ada Rencana Menabung",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Rencanakan tabungan atau investasi usaha Anda dengan menetapkan target nominal dan tenggat waktu.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(savingGoals, key = { it.id }) { goal ->
                        val progress = if (goal.targetAmount > 0) (goal.savedAmount / goal.targetAmount).toFloat() else 0f
                        val progressPct = (progress * 100).toInt()

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedGoalForDetail = goal }
                                .testTag("saving_goal_item_${goal.id}"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = SophisticatedCard.copy(alpha = 0.5f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                width = 1.dp,
                                color = SophisticatedBorder.copy(alpha = 0.3f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = goal.title,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SophisticatedPrimaryText
                                        )
                                        if (goal.note.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = goal.note,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Text(
                                        text = "$progressPct%",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (progress >= 1f) IncomeGreen else PurpleAccent
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = "Dana Terkumpul",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                        )
                                        Text(
                                            text = formatRupiah(goal.savedAmount),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "Target Dana",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                        )
                                        Text(
                                            text = formatRupiah(goal.targetAmount),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { progress.coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp),
                                    color = if (progress >= 1f) IncomeGreen else PurpleAccent,
                                    trackColor = SophisticatedBorder,
                                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Event,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Target: ${formatDate(goal.targetDate)}",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                        )
                                    }
                                    Text(
                                        text = "Sentuh untuk Atur",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PurpleAccent
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating Action Button
        FloatingActionButton(
            onClick = { showAddGoalDialog = true },
            containerColor = PurpleAccent,
            contentColor = DeepPurpleEnd,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_goal_fab")
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Tambah Target Menabung"
            )
        }

        // Create Goal Dialog
        if (showAddGoalDialog) {
            AddSavingGoalDialog(
                onDismiss = { showAddGoalDialog = false },
                onSave = { title, targetAmt, note ->
                    onAddSavingGoal(title, targetAmt, System.currentTimeMillis() + (30 * 24 * 60 * 60 * 1000L), note) // Default 30 days ahead
                    showAddGoalDialog = false
                }
            )
        }

        // Detailed Goal Dialog (Deposit/Withdraw/Logs/Delete)
        selectedGoalForDetail?.let { goal ->
            SavingGoalDetailsDialog(
                goal = goal,
                logs = activeGoalLogs,
                onDismiss = { selectedGoalForDetail = null },
                onDeposit = { amount -> onDeposit(goal.id, amount, System.currentTimeMillis()) },
                onWithdraw = { amount -> onWithdraw(goal.id, amount, System.currentTimeMillis()) },
                onDelete = {
                    onDeleteSavingGoal(goal)
                    selectedGoalForDetail = null
                }
            )
        }
    }
}

@Composable
fun AddSavingGoalDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, targetAmount: Double, note: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var targetStr by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .testTag("add_saving_goal_dialog"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Buat Target Tabungan Baru",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tujuan / Nama Tabungan") },
                    placeholder = { Text("Contoh: Beli Mesin Kasir, Modal Cadangan") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_title_input")
                )

                OutlinedTextField(
                    value = targetStr,
                    onValueChange = { targetStr = it },
                    label = { Text("Target Dana (Rp)") },
                    prefix = { Text("Rp ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_target_input")
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Catatan Singkat (Opsional)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_note_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.testTag("dismiss_goal_btn")) {
                        Text("Batal", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val targetAmt = targetStr.toDoubleOrNull() ?: 0.0
                            if (title.isNotEmpty() && targetAmt > 0) {
                                onSave(title, targetAmt, note)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PurpleAccent,
                            contentColor = DeepPurpleEnd
                        ),
                        modifier = Modifier.testTag("save_goal_btn")
                    ) {
                        Text("Simpan", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun SavingGoalDetailsDialog(
    goal: SavingGoal,
    logs: List<SavingLog>,
    onDismiss: () -> Unit,
    onDeposit: (Double) -> Unit,
    onWithdraw: (Double) -> Unit,
    onDelete: () -> Unit
) {
    var amountStr by remember { mutableStateOf("") }
    var actionType by remember { mutableStateOf("DEPOSIT") } // "DEPOSIT" or "WITHDRAWAL"

    val progress = if (goal.targetAmount > 0) (goal.savedAmount / goal.targetAmount).toFloat() else 0f
    val progressPct = (progress * 100).toInt()

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
                .testTag("saving_goal_details_dialog"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = goal.title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Kemajuan: $progressPct% Terkumpul",
                            fontSize = 12.sp,
                            color = if (progress >= 1f) IncomeGreen else PurpleAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_goal_btn")) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Hapus Target", tint = ExpenseRed)
                    }
                }

                // Balance info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Dana Sekarang", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        Text(formatRupiah(goal.savedAmount), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PurpleAccent)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Target Total", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        Text(formatRupiah(goal.targetAmount), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }
                }

                HorizontalDivider()

                // Save or Withdraw Action Area
                Text(
                    text = "Setor atau Tarik Dana",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { actionType = "DEPOSIT" },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (actionType == "DEPOSIT") PurpleAccent else SophisticatedBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text("Setor (Tabung)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (actionType == "DEPOSIT") DeepPurpleEnd else SophisticatedPrimaryText)
                    }
                    Button(
                        onClick = { actionType = "WITHDRAWAL" },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (actionType == "WITHDRAWAL") ExpenseRed else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text("Tarik", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (actionType == "WITHDRAWAL") Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it },
                        label = { Text("Nominal Uang") },
                        prefix = { Text("Rp ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("action_amount_input")
                    )

                    Button(
                        onClick = {
                            val amount = amountStr.toDoubleOrNull() ?: 0.0
                            if (amount > 0) {
                                if (actionType == "DEPOSIT") {
                                    onDeposit(amount)
                                } else {
                                    onWithdraw(amount)
                                }
                                amountStr = "" // clear
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (actionType == "DEPOSIT") PurpleAccent else ExpenseRed,
                            contentColor = if (actionType == "DEPOSIT") DeepPurpleEnd else Color.White
                        ),
                        modifier = Modifier
                            .height(56.dp)
                            .testTag("execute_action_btn")
                    ) {
                        Text("Proses", fontWeight = FontWeight.Bold)
                    }
                }

                HorizontalDivider()

                // History logs
                Text(
                    text = "Riwayat Setoran/Tarikan",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )

                if (logs.isEmpty()) {
                    Text(
                        text = "Belum ada riwayat setoran",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 140.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(logs) { log ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (log.type == "DEPOSIT") IncomeGreen.copy(alpha = 0.15f) else ExpenseRed.copy(alpha = 0.15f),
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (log.type == "DEPOSIT") Icons.Default.Add else Icons.Default.Remove,
                                                contentDescription = null,
                                                tint = if (log.type == "DEPOSIT") IncomeGreen else ExpenseRed,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (log.type == "DEPOSIT") "Setoran Masuk" else "Penarikan Tabungan",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = if (log.type == "DEPOSIT") "+${formatRupiah(log.amount)}" else "-${formatRupiah(log.amount)}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (log.type == "DEPOSIT") IncomeGreen else ExpenseRed
                                    )
                                    Text(
                                        text = formatDate(log.date),
                                        fontSize = 9.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.testTag("dismiss_details_btn")) {
                        Text("Tutup", fontWeight = FontWeight.Bold, color = PurpleAccent)
                    }
                }
            }
        }
    }
}
