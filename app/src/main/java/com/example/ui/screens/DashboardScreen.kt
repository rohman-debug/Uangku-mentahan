package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FilterAltOff
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TransactionEntity
import com.example.model.FinanceCategories
import com.example.ui.components.GlassCard
import com.example.ui.components.HeroBalanceCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.SummaryMiniCard
import com.example.ui.components.TransactionRowItem
import com.example.ui.theme.GlassInputBg
import com.example.ui.theme.GlassStroke
import com.example.ui.theme.GlassSurfaceElevated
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
import com.example.ui.viewmodel.TransactionFormState
import com.example.util.FormatUtils
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    uiState: FinanceUiState,
    formState: TransactionFormState,
    listState: LazyListState,
    onTitleChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onDateChange: (Long) -> Unit,
    onIncomeChange: (String) -> Unit,
    onExpenseChange: (String) -> Unit,
    onSaveClick: () -> Boolean,
    onCancelEdit: () -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onFilterDateChange: (Long?) -> Unit,
    onFilterTypeChange: (TransactionFilterType) -> Unit,
    onFilterCategoryChange: (String?) -> Unit,
    onClearFilters: () -> Unit,
    onOpenInitialBalanceDialog: () -> Unit,
    contentPadding: PaddingValues
) {
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    var showFormDatePicker by remember { mutableStateOf(false) }
    var showFilterDatePicker by remember { mutableStateOf(false) }

    if (showFormDatePicker) {
        NeonDatePickerDialog(
            initialLocalMillis = formState.dateMillis,
            onDismiss = { showFormDatePicker = false },
            onConfirm = { picked ->
                onDateChange(picked)
                showFormDatePicker = false
            }
        )
    }

    if (showFilterDatePicker) {
        NeonDatePickerDialog(
            initialLocalMillis = uiState.filterDateMillis ?: System.currentTimeMillis(),
            onDismiss = { showFilterDatePicker = false },
            onConfirm = { picked ->
                onFilterDateChange(picked)
                showFilterDatePicker = false
            }
        )
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .testTag("dashboard_list"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 14.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Hero Balance Card ("SALDO KITA")
            item(key = "hero_balance") {
                HeroBalanceCard(
                    finalBalance = uiState.finalBalance,
                    initialBalance = uiState.initialBalance,
                    transactionCount = uiState.transactions.size,
                    onEditInitialBalance = onOpenInitialBalanceDialog
                )
            }

            // 1b. Separate Balance Cards per Category (Uang Sendiri, Uang Orang Lain, Tabungan Luar, Tabungan ATM)
            item(key = "category_balances") {
                Column(
                    modifier = Modifier.testTag("category_balances_section"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SALDO PER KATEGORI",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = TextPrimary,
                                fontSize = 13.5.sp,
                                letterSpacing = 1.4.sp
                            )
                        )
                        if (uiState.filterCategory != null) {
                            TextButton(onClick = { onFilterCategoryChange(null) }) {
                                Text(
                                    text = "Tampilkan Semua",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = NeonCyan,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        } else {
                            Text(
                                text = "Ketuk untuk filter",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                            )
                        }
                    }

                    uiState.categoryBalances.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { catBal ->
                                com.example.ui.components.CategoryBalanceCard(
                                    category = catBal.category,
                                    balance = catBal.balance,
                                    totalIncome = catBal.totalIncome,
                                    totalExpense = catBal.totalExpense,
                                    isSelected = uiState.filterCategory.equals(catBal.category, ignoreCase = true),
                                    onClick = { onFilterCategoryChange(catBal.category) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // 2. Three Summary Cards (TOTAL PEMASUKAN, TOTAL PENGELUARAN, SALDO AKHIR)
            item(key = "summary_cards") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SummaryMiniCard(
                            title = "TOTAL PEMASUKAN",
                            amount = uiState.totalIncome,
                            accentColor = NeonGreen,
                            icon = Icons.Rounded.TrendingUp,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("summary_total_income")
                        )
                        SummaryMiniCard(
                            title = "TOTAL PENGELUARAN",
                            amount = uiState.totalExpense,
                            accentColor = NeonPink,
                            icon = Icons.Rounded.TrendingDown,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("summary_total_expense")
                        )
                    }
                    SummaryMiniCard(
                        title = "SALDO AKHIR  •  (Awal + Pemasukan - Pengeluaran)",
                        amount = uiState.finalBalance,
                        accentColor = NeonCyan,
                        icon = Icons.Rounded.AccountBalance,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("summary_final_balance")
                    )
                }
            }

            // 3. Form Pencatatan Keuangan
            item(key = "transaction_form") {
                TransactionFormCard(
                    formState = formState,
                    onTitleChange = onTitleChange,
                    onCategoryChange = onCategoryChange,
                    onOpenDatePicker = { showFormDatePicker = true },
                    onIncomeChange = onIncomeChange,
                    onExpenseChange = onExpenseChange,
                    onSaveClick = {
                        focusManager.clearFocus()
                        onSaveClick()
                    },
                    onCancelEdit = {
                        focusManager.clearFocus()
                        onCancelEdit()
                    }
                )
            }

            // 4. Section Header + Search & Date Filters
            item(key = "tx_header_filters") {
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
                                imageVector = Icons.Rounded.ReceiptLong,
                                contentDescription = null,
                                tint = NeonCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "DAFTAR TRANSAKSI",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    color = TextPrimary,
                                    fontSize = 15.sp,
                                    letterSpacing = 1.4.sp
                                )
                            )
                        }
                        Text(
                            text = "${uiState.filteredTransactions.size} item",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = NeonPurple,
                                fontFamily = MonoFontFamily
                            )
                        )
                    }

                    // Search Bar
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dashboard_search_input"),
                        placeholder = {
                            Text(
                                "Cari nama transaksi atau kategori...",
                                color = TextMuted,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Cari",
                                tint = NeonCyan
                            )
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Hapus pencarian",
                                        tint = TextSecondary
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = neonTextFieldColors(NeonCyan)
                    )

                    // Filter chips row: Type + Date
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(TransactionFilterType.entries) { type ->
                            val selected = uiState.filterType == type
                            val chipColor = when (type) {
                                TransactionFilterType.SEMUA -> NeonCyan
                                TransactionFilterType.PEMASUKAN -> NeonGreen
                                TransactionFilterType.PENGELUARAN -> NeonPink
                            }
                            NeonFilterChip(
                                label = type.label,
                                selected = selected,
                                accentColor = chipColor,
                                onClick = { onFilterTypeChange(type) },
                                modifier = Modifier.testTag("filter_type_${type.name.lowercase()}")
                            )
                        }

                        item {
                            val hasDate = uiState.filterDateMillis != null
                            Surface(
                                onClick = { showFilterDatePicker = true },
                                modifier = Modifier.testTag("filter_date_button"),
                                shape = RoundedCornerShape(50),
                                color = if (hasDate) NeonPurple.copy(alpha = 0.24f) else GlassInputBg,
                                border = BorderStroke(
                                    1.dp,
                                    if (hasDate) NeonPurple else GlassStroke
                                )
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
                                        contentDescription = "Filter tanggal",
                                        tint = if (hasDate) NeonPurple else TextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = uiState.filterDateMillis?.let {
                                            FormatUtils.formatDateShort(it)
                                        } ?: "Tanggal",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = if (hasDate) TextPrimary else TextSecondary
                                        )
                                    )
                                }
                            }
                        }

                        if (uiState.searchQuery.isNotEmpty() ||
                            uiState.filterDateMillis != null ||
                            uiState.filterType != TransactionFilterType.SEMUA ||
                            uiState.filterCategory != null
                        ) {
                            item {
                                IconButton(
                                    onClick = onClearFilters,
                                    modifier = Modifier.testTag("clear_filters_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.FilterAltOff,
                                        contentDescription = "Reset filter",
                                        tint = NeonPink
                                    )
                                }
                            }
                        }
                    }

                    // Show active category filter pill if tapped from top cards
                    AnimatedVisibility(visible = uiState.filterCategory != null) {
                        val activeCat = uiState.filterCategory.orEmpty()
                        val info = FinanceCategories.infoFor(activeCat)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(info.color.copy(alpha = 0.16f))
                                .border(1.dp, info.color.copy(alpha = 0.5f), RoundedCornerShape(50))
                                .clickable { onFilterCategoryChange(null) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = info.icon,
                                contentDescription = null,
                                tint = info.color,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Filter: $activeCat",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Hapus filter kategori",
                                tint = info.color,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            // 5. Transaction List or Empty State
            if (uiState.filteredTransactions.isEmpty()) {
                item(key = "empty_state") {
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
                                imageVector = Icons.Rounded.ReceiptLong,
                                contentDescription = null,
                                tint = NeonCyan.copy(alpha = 0.65f),
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (uiState.transactions.isEmpty()) {
                                    "Belum ada transaksi tersimpan"
                                } else {
                                    "Tidak ada transaksi cocok"
                                },
                                style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (uiState.transactions.isEmpty()) {
                                    "Isi formulir di atas lalu tekan SIMPAN untuk mulai mencatat keuanganmu."
                                } else {
                                    "Coba ubah kata kunci pencarian atau reset filter tanggal."
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(
                    items = uiState.filteredTransactions,
                    key = { it.id }
                ) { tx ->
                    TransactionRowItem(
                        transaction = tx,
                        onEdit = {
                            onEditTransaction(tx)
                            scope.launch {
                                listState.animateScrollToItem(index = 3)
                            }
                        },
                        onDelete = { onDeleteTransaction(tx) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TransactionFormCard(
    formState: TransactionFormState,
    onTitleChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onOpenDatePicker: () -> Unit,
    onIncomeChange: (String) -> Unit,
    onExpenseChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onCancelEdit: () -> Unit
) {
    val isEditing = formState.editingId != null
    val borderColors = if (isEditing) {
        listOf(NeonPurple, NeonCyan)
    } else {
        listOf(NeonCyan.copy(alpha = 0.65f), NeonPurple.copy(alpha = 0.45f), NeonGreen.copy(alpha = 0.35f))
    }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("transaction_form_card"),
        shape = RoundedCornerShape(24.dp),
        borderColors = borderColors,
        backgroundColor = Color(0xD90B1124),
        contentPadding = PaddingValues(18.dp)
    ) {
        // Form Header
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
                    imageVector = if (isEditing) Icons.Rounded.EditNote else Icons.Rounded.AddCircleOutline,
                    contentDescription = null,
                    tint = if (isEditing) NeonPurple else NeonGreen,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = if (isEditing) "EDIT TRANSAKSI" else "CATAT TRANSAKSI",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = TextPrimary,
                        fontSize = 15.sp,
                        letterSpacing = 1.3.sp
                    )
                )
            }
            if (isEditing) {
                TextButton(
                    onClick = onCancelEdit,
                    modifier = Modifier.testTag("cancel_edit_button")
                ) {
                    Text(
                        "BATAL",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = NeonPink,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 1. Nama transaksi atau keterangan
        OutlinedTextField(
            value = formState.title,
            onValueChange = onTitleChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_title"),
            label = { Text("Nama transaksi / keterangan") },
            placeholder = { Text("Mis. Simpan gaji, Titipan teman, Setor ATM") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = neonTextFieldColors(NeonCyan)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 2. Tanggal transaksi selector
        Surface(
            onClick = onOpenDatePicker,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_date_button"),
            shape = RoundedCornerShape(14.dp),
            color = GlassInputBg,
            border = BorderStroke(1.dp, GlassStroke)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Tanggal transaksi",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                    )
                    Text(
                        text = FormatUtils.formatDateShort(formState.dateMillis),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = TextPrimary,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = "Pilih tanggal",
                    tint = NeonPurple,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 3. Kategori 2x2 grid selector (4 fixed categories)
        Text(
            text = "Kategori",
            style = MaterialTheme.typography.labelMedium.copy(
                color = TextSecondary,
                fontWeight = FontWeight.SemiBold
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FinanceCategories.all.chunked(2).forEach { rowCats ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowCats.forEach { cat ->
                        val selected = formState.category.equals(cat.name, ignoreCase = true)
                        Surface(
                            onClick = { onCategoryChange(cat.name) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("category_chip_${cat.name.lowercase().replace(" ", "_")}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) cat.color.copy(alpha = 0.22f) else GlassInputBg,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) cat.color else GlassStroke
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = cat.icon,
                                    contentDescription = null,
                                    tint = if (selected) cat.color else TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = cat.name,
                                    maxLines = 1,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (selected) TextPrimary else TextSecondary,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 11.5.sp
                                    )
                                )
                            }
                        }
                    }
                    if (rowCats.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 4. Pemasukan & Pengeluaran side-by-side
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = formState.incomeText,
                onValueChange = onIncomeChange,
                modifier = Modifier
                    .weight(1f)
                    .testTag("input_income"),
                label = { Text("Pemasukan") },
                prefix = {
                    Text(
                        "Rp ",
                        color = NeonGreen,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                },
                placeholder = { Text("0") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = MonoFontFamily,
                    color = NeonGreen,
                    fontWeight = FontWeight.Bold
                ),
                colors = neonTextFieldColors(NeonGreen)
            )

            OutlinedTextField(
                value = formState.expenseText,
                onValueChange = onExpenseChange,
                modifier = Modifier
                    .weight(1f)
                    .testTag("input_expense"),
                label = { Text("Pengeluaran") },
                prefix = {
                    Text(
                        "Rp ",
                        color = NeonPink,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                },
                placeholder = { Text("0") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = MonoFontFamily,
                    color = NeonPink,
                    fontWeight = FontWeight.Bold
                ),
                colors = neonTextFieldColors(NeonPink)
            )
        }

        // Validation error banner
        AnimatedVisibility(
            visible = formState.errorMessage != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Text(
                text = formState.errorMessage.orEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(NeonPink.copy(alpha = 0.14f))
                    .border(1.dp, NeonPink.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                style = MaterialTheme.typography.bodySmall.copy(color = NeonPink)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 5. Tombol SIMPAN
        NeonGradientButton(
            text = if (isEditing) "SIMPAN PERUBAHAN" else "SIMPAN",
            leadingIcon = Icons.Rounded.Save,
            onClick = onSaveClick,
            colors = if (isEditing) {
                listOf(NeonPurple, NeonCyan)
            } else {
                listOf(NeonCyan, NeonGreen)
            },
            modifier = Modifier.testTag("save_transaction_button")
        )
    }
}

@Composable
fun NeonFilterChip(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = if (selected) accentColor.copy(alpha = 0.22f) else GlassInputBg,
        border = BorderStroke(
            width = if (selected) 1.4.dp else 1.dp,
            color = if (selected) accentColor else GlassStroke
        )
    ) {
        Box(
            modifier = Modifier
                .height(48.dp)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = if (selected) accentColor else TextSecondary,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
            )
        }
    }
}

@Composable
fun neonTextFieldColors(accentColor: Color) = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = accentColor,
    unfocusedBorderColor = GlassStroke,
    focusedContainerColor = GlassInputBg,
    unfocusedContainerColor = GlassInputBg,
    focusedLabelColor = accentColor,
    unfocusedLabelColor = TextSecondary,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    cursorColor = accentColor
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NeonDatePickerDialog(
    initialLocalMillis: Long,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = FormatUtils.localMillisToUtcPicker(initialLocalMillis)
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val selectedUtc = datePickerState.selectedDateMillis
                    if (selectedUtc != null) {
                        onConfirm(FormatUtils.utcPickerMillisToLocalDay(selectedUtc))
                    } else {
                        onDismiss()
                    }
                }
            ) {
                Text(
                    "PILIH",
                    color = NeonCyan,
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("BATAL", color = TextSecondary)
            }
        },
        colors = DatePickerDefaults.colors(
            containerColor = GlassSurfaceElevated
        )
    ) {
        DatePicker(
            state = datePickerState,
            colors = DatePickerDefaults.colors(
                containerColor = GlassSurfaceElevated,
                titleContentColor = NeonCyan,
                headlineContentColor = TextPrimary,
                weekdayContentColor = TextSecondary,
                selectedDayContainerColor = NeonCyan,
                selectedDayContentColor = Color(0xFF04040A),
                todayDateBorderColor = NeonPurple,
                todayContentColor = NeonPurple
            )
        )
    }
}
