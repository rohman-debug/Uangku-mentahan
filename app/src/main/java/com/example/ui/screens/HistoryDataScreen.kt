package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.FilterAltOff
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TransactionEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.TransactionRowItem
import com.example.ui.theme.DarkOnNeon
import com.example.ui.theme.GlassInputBg
import com.example.ui.theme.GlassStroke
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.FinanceUiState
import com.example.ui.viewmodel.TransactionFilterType
import com.example.util.FormatUtils

@Composable
fun HistoryDataScreen(
    uiState: FinanceUiState,
    onSearchQueryChange: (String) -> Unit,
    onFilterDateChange: (Long?) -> Unit,
    onFilterTypeChange: (TransactionFilterType) -> Unit,
    onClearFilters: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    onOpenInitialBalanceDialog: () -> Unit,
    onBackupClick: () -> Unit,
    onRestoreClick: () -> Unit,
    onResetDataClick: () -> Unit,
    contentPadding: PaddingValues
) {
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        NeonDatePickerDialog(
            initialLocalMillis = uiState.filterDateMillis ?: System.currentTimeMillis(),
            onDismiss = { showDatePicker = false },
            onConfirm = { picked ->
                onFilterDateChange(picked)
                showDatePicker = false
            }
        )
    }

    // Group filtered transactions by day
    val grouped = remember(uiState.filteredTransactions) {
        uiState.filteredTransactions
            .groupBy { FormatUtils.startOfDayMillis(it.dateMillis) }
            .toSortedMap(compareByDescending { it })
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .testTag("history_data_list"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 14.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Backup, Restore & Settings Section
            item(key = "data_management") {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    borderColors = listOf(NeonCyan.copy(alpha = 0.6f), NeonPurple.copy(alpha = 0.45f)),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Storage,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "DATABASE, BACKUP & RESTORE",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 14.sp,
                                color = TextPrimary,
                                letterSpacing = 1.1.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tersimpan otomatis di database lokal HP (${uiState.transactions.size} transaksi). Data aman walau aplikasi ditutup.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Saldo Awal Row
                    Surface(
                        onClick = onOpenInitialBalanceDialog,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("history_edit_initial_balance"),
                        shape = RoundedCornerShape(14.dp),
                        color = GlassInputBg,
                        border = BorderStroke(1.dp, NeonGreen.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Saldo Awal",
                                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                                )
                                Text(
                                    text = FormatUtils.formatRupiah(uiState.initialBalance),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = MonoFontFamily,
                                        color = NeonGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = "Ubah saldo awal",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Ubah",
                                    style = MaterialTheme.typography.labelMedium.copy(color = NeonCyan)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Backup & Restore buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        NeonGradientButton(
                            text = "BACKUP",
                            leadingIcon = Icons.Rounded.CloudUpload,
                            onClick = onBackupClick,
                            colors = listOf(NeonCyan, NeonGreen),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("backup_data_button")
                        )
                        NeonGradientButton(
                            text = "RESTORE",
                            leadingIcon = Icons.Rounded.CloudDownload,
                            onClick = onRestoreClick,
                            colors = listOf(NeonPurple, NeonCyan),
                            textColor = DarkOnNeon,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("restore_data_button")
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Reset Data button with outlined destructive neon glow
                    Surface(
                        onClick = onResetDataClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reset_data_button"),
                        shape = RoundedCornerShape(14.dp),
                        color = NeonPink.copy(alpha = 0.12f),
                        border = BorderStroke(1.2.dp, NeonPink.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteForever,
                                contentDescription = "Reset semua data",
                                tint = NeonPink,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = "RESET SEMUA DATA",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = OrbitronFontFamily,
                                    color = NeonPink,
                                    fontSize = 12.sp,
                                    letterSpacing = 1.2.sp
                                )
                            )
                        }
                    }
                }
            }

            // Full History Header & Search
            item(key = "history_search_header") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = NeonPurple,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "RIWAYAT LENGKAP",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontSize = 15.sp,
                                    color = TextPrimary,
                                    letterSpacing = 1.3.sp
                                )
                            )
                        }
                        Text(
                            text = "${uiState.filteredTransactions.size} catatan",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = NeonCyan,
                                fontFamily = MonoFontFamily
                            )
                        )
                    }

                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("history_search_input"),
                        placeholder = {
                            Text("Cari riwayat transaksi...", color = TextMuted)
                        },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = "Cari", tint = NeonCyan)
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Bersihkan", tint = TextSecondary)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = neonTextFieldColors(NeonPurple)
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(TransactionFilterType.entries) { type ->
                            val selected = uiState.filterType == type
                            val color = when (type) {
                                TransactionFilterType.SEMUA -> NeonCyan
                                TransactionFilterType.PEMASUKAN -> NeonGreen
                                TransactionFilterType.PENGELUARAN -> NeonPink
                            }
                            NeonFilterChip(
                                label = type.label,
                                selected = selected,
                                accentColor = color,
                                onClick = { onFilterTypeChange(type) }
                            )
                        }

                        item {
                            val hasDate = uiState.filterDateMillis != null
                            Surface(
                                onClick = { showDatePicker = true },
                                shape = RoundedCornerShape(50),
                                color = if (hasDate) NeonPurple.copy(alpha = 0.24f) else GlassInputBg,
                                border = BorderStroke(1.dp, if (hasDate) NeonPurple else GlassStroke)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarMonth,
                                        contentDescription = "Pilih tanggal",
                                        tint = if (hasDate) NeonPurple else TextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = uiState.filterDateMillis?.let { FormatUtils.formatDateShort(it) } ?: "Tanggal",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = if (hasDate) TextPrimary else TextSecondary
                                        )
                                    )
                                }
                            }
                        }

                        if (uiState.searchQuery.isNotEmpty() ||
                            uiState.filterDateMillis != null ||
                            uiState.filterType != TransactionFilterType.SEMUA
                        ) {
                            item {
                                IconButton(onClick = onClearFilters) {
                                    Icon(
                                        imageVector = Icons.Rounded.FilterAltOff,
                                        contentDescription = "Reset filter",
                                        tint = NeonPink
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (grouped.isEmpty()) {
                item(key = "history_empty") {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColors = listOf(NeonPurple.copy(alpha = 0.3f), NeonCyan.copy(alpha = 0.2f)),
                        contentPadding = PaddingValues(vertical = 28.dp, horizontal = 20.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = NeonPurple.copy(alpha = 0.65f),
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Riwayat kosong",
                                style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
                            )
                            Text(
                                text = "Tambahkan transaksi di tab Beranda atau restore file backup JSON.",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                grouped.forEach { (dayStart, dayTransactions) ->
                    val dayIn = dayTransactions.sumOf { it.income }
                    val dayOut = dayTransactions.sumOf { it.expense }

                    item(key = "day_header_$dayStart") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = FormatUtils.formatDateHeader(dayStart),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = NeonCyan,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(NeonCyan.copy(alpha = 0.1f))
                                    .border(1.dp, NeonCyan.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (dayIn > 0) {
                                    Text(
                                        text = "+${FormatUtils.formatCompactRupiah(dayIn)}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = MonoFontFamily,
                                            color = NeonGreen,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                if (dayOut > 0) {
                                    Text(
                                        text = "-${FormatUtils.formatCompactRupiah(dayOut)}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = MonoFontFamily,
                                            color = NeonPink,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }
                    }

                    items(items = dayTransactions, key = { "hist_${it.id}" }) { tx ->
                        TransactionRowItem(
                            transaction = tx,
                            onEdit = { onEditTransaction(tx) },
                            onDelete = { onDeleteTransaction(tx) }
                        )
                    }
                }
            }
        }
    }
}
