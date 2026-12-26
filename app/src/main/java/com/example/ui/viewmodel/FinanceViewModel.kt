package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.FinanceRepository
import com.example.data.TransactionEntity
import com.example.model.FinanceCategories
import com.example.util.FormatUtils
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

enum class AppTab(val label: String) {
    BERANDA("Beranda"),
    LAPORAN("Laporan"),
    DATA("Riwayat & Data")
}

enum class ReportPeriod(val label: String) {
    HARIAN("Harian"),
    MINGGUAN("Mingguan"),
    BULANAN("Bulanan")
}

enum class TransactionFilterType(val label: String) {
    SEMUA("Semua"),
    PEMASUKAN("Pemasukan"),
    PENGELUARAN("Pengeluaran")
}

data class PeriodChartBucket(
    val label: String,
    val income: Long,
    val expense: Long
)

data class CategoryBreakdown(
    val category: String,
    val amount: Long,
    val fraction: Float
)

data class TransactionFormState(
    val editingId: Long? = null,
    val title: String = "",
    val category: String = FinanceCategories.all.first().name,
    val dateMillis: Long = System.currentTimeMillis(),
    val incomeText: String = "",
    val expenseText: String = "",
    val errorMessage: String? = null
)

data class CategoryBalance(
    val category: String,
    val totalIncome: Long,
    val totalExpense: Long,
    val balance: Long
)

data class FinanceUiState(
    val transactions: List<TransactionEntity> = emptyList(),
    val filteredTransactions: List<TransactionEntity> = emptyList(),
    val initialBalance: Long = 0L,
    val totalIncome: Long = 0L,
    val totalExpense: Long = 0L,
    val finalBalance: Long = 0L,
    val categoryBalances: List<CategoryBalance> = FinanceCategories.all.map {
        CategoryBalance(it.name, 0L, 0L, 0L)
    },
    val searchQuery: String = "",
    val filterDateMillis: Long? = null,
    val filterType: TransactionFilterType = TransactionFilterType.SEMUA,
    val filterCategory: String? = null,
    val reportPeriod: ReportPeriod = ReportPeriod.HARIAN,
    val periodIncome: Long = 0L,
    val periodExpense: Long = 0L,
    val periodNet: Long = 0L,
    val periodBuckets: List<PeriodChartBucket> = emptyList(),
    val expenseBreakdown: List<CategoryBreakdown> = emptyList(),
    val incomeBreakdown: List<CategoryBreakdown> = emptyList(),
    val periodTransactions: List<TransactionEntity> = emptyList(),
    val isLoading: Boolean = true
)

class FinanceViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FinanceRepository(AppDatabase.getInstance(application).financeDao())

    private val _searchQuery = MutableStateFlow("")
    private val _filterDateMillis = MutableStateFlow<Long?>(null)
    private val _filterType = MutableStateFlow(TransactionFilterType.SEMUA)
    private val _filterCategory = MutableStateFlow<String?>(null)
    private val _reportPeriod = MutableStateFlow(ReportPeriod.HARIAN)

    private val _formState = MutableStateFlow(TransactionFormState())
    val formState: StateFlow<TransactionFormState> = _formState.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    val uiState: StateFlow<FinanceUiState> = combine(
        repository.allTransactions,
        repository.initialBalance,
        _searchQuery,
        _filterDateMillis,
        combine(_filterType, _reportPeriod, _filterCategory) { t, p, c -> Triple(t, p, c) }
    ) { transactions, initialBalance, query, filterDate, (filterType, reportPeriod, filterCategory) ->
        val totalIncome = transactions.sumOf { it.income }
        val totalExpense = transactions.sumOf { it.expense }
        val finalBalance = initialBalance + totalIncome - totalExpense

        val categoryBalances = FinanceCategories.all.map { info ->
            val catTx = transactions.filter { it.category.equals(info.name, ignoreCase = true) }
            val catIn = catTx.sumOf { it.income }
            val catOut = catTx.sumOf { it.expense }
            CategoryBalance(
                category = info.name,
                totalIncome = catIn,
                totalExpense = catOut,
                balance = catIn - catOut
            )
        }

        val normalizedQuery = query.trim().lowercase()
        val filtered = transactions.filter { tx ->
            val matchesQuery = normalizedQuery.isEmpty() ||
                tx.title.lowercase().contains(normalizedQuery) ||
                tx.category.lowercase().contains(normalizedQuery)
            val matchesDate = filterDate == null || (
                tx.dateMillis >= FormatUtils.startOfDayMillis(filterDate) &&
                    tx.dateMillis <= FormatUtils.endOfDayMillis(filterDate)
                )
            val matchesType = when (filterType) {
                TransactionFilterType.SEMUA -> true
                TransactionFilterType.PEMASUKAN -> tx.income > 0L
                TransactionFilterType.PENGELUARAN -> tx.expense > 0L
            }
            val matchesCategory = filterCategory == null ||
                tx.category.equals(filterCategory, ignoreCase = true)
            matchesQuery && matchesDate && matchesType && matchesCategory
        }

        val reportData = buildReportData(transactions, reportPeriod)

        FinanceUiState(
            transactions = transactions,
            filteredTransactions = filtered,
            initialBalance = initialBalance,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            finalBalance = finalBalance,
            categoryBalances = categoryBalances,
            searchQuery = query,
            filterDateMillis = filterDate,
            filterType = filterType,
            filterCategory = filterCategory,
            reportPeriod = reportPeriod,
            periodIncome = reportData.periodIncome,
            periodExpense = reportData.periodExpense,
            periodNet = reportData.periodIncome - reportData.periodExpense,
            periodBuckets = reportData.buckets,
            expenseBreakdown = reportData.expenseBreakdown,
            incomeBreakdown = reportData.incomeBreakdown,
            periodTransactions = reportData.periodTransactions,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FinanceUiState()
    )

    // Form handlers
    fun onTitleChange(value: String) {
        _formState.update { it.copy(title = value.take(120), errorMessage = null) }
    }

    fun onCategoryChange(value: String) {
        _formState.update { it.copy(category = value, errorMessage = null) }
    }

    fun onDateChange(millis: Long) {
        _formState.update { it.copy(dateMillis = millis, errorMessage = null) }
    }

    fun onIncomeChange(raw: String) {
        val formatted = FormatUtils.formatPlainDigits(raw)
        _formState.update { it.copy(incomeText = formatted, errorMessage = null) }
    }

    fun onExpenseChange(raw: String) {
        val formatted = FormatUtils.formatPlainDigits(raw)
        _formState.update { it.copy(expenseText = formatted, errorMessage = null) }
    }

    fun startEdit(tx: TransactionEntity) {
        _formState.value = TransactionFormState(
            editingId = tx.id,
            title = tx.title,
            category = tx.category,
            dateMillis = tx.dateMillis,
            incomeText = if (tx.income > 0) FormatUtils.formatPlainDigits(tx.income.toString()) else "",
            expenseText = if (tx.expense > 0) FormatUtils.formatPlainDigits(tx.expense.toString()) else "",
            errorMessage = null
        )
    }

    fun cancelEdit() {
        _formState.value = TransactionFormState(dateMillis = System.currentTimeMillis())
    }

    fun saveTransaction(): Boolean {
        val current = _formState.value
        val title = current.title.trim()
        val income = FormatUtils.parseDigitsToLong(current.incomeText)
        val expense = FormatUtils.parseDigitsToLong(current.expenseText)

        if (title.isEmpty()) {
            _formState.update { it.copy(errorMessage = "Nama transaksi atau keterangan wajib diisi.") }
            return false
        }
        if (income <= 0L && expense <= 0L) {
            _formState.update {
                it.copy(errorMessage = "Isi minimal salah satu nominal Pemasukan atau Pengeluaran.")
            }
            return false
        }

        val now = System.currentTimeMillis()
        viewModelScope.launch {
            if (current.editingId != null) {
                repository.updateTransaction(
                    TransactionEntity(
                        id = current.editingId,
                        title = title,
                        category = current.category,
                        dateMillis = current.dateMillis,
                        income = income,
                        expense = expense,
                        createdAt = now,
                        updatedAt = now
                    )
                )
                _snackbarEvents.emit("Transaksi berhasil diperbarui")
            } else {
                repository.insertTransaction(
                    TransactionEntity(
                        title = title,
                        category = current.category,
                        dateMillis = current.dateMillis,
                        income = income,
                        expense = expense,
                        createdAt = now,
                        updatedAt = now
                    )
                )
                _snackbarEvents.emit("Transaksi berhasil disimpan")
            }
            _formState.value = TransactionFormState(
                category = current.category,
                dateMillis = System.currentTimeMillis()
            )
        }
        return true
    }

    fun deleteTransaction(tx: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(tx)
            if (_formState.value.editingId == tx.id) {
                cancelEdit()
            }
            _snackbarEvents.emit("Transaksi \"${tx.title}\" dihapus")
        }
    }

    // Filter handlers
    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onFilterDateChange(millis: Long?) {
        _filterDateMillis.value = millis
    }

    fun onFilterTypeChange(type: TransactionFilterType) {
        _filterType.value = type
    }

    fun onFilterCategoryChange(category: String?) {
        _filterCategory.value = if (_filterCategory.value == category) null else category
    }

    fun clearFilters() {
        _searchQuery.value = ""
        _filterDateMillis.value = null
        _filterType.value = TransactionFilterType.SEMUA
        _filterCategory.value = null
    }

    fun onReportPeriodChange(period: ReportPeriod) {
        _reportPeriod.value = period
    }

    // Settings & Data handlers
    fun updateInitialBalance(amount: Long) {
        viewModelScope.launch {
            repository.setInitialBalance(amount.coerceAtLeast(0L))
            _snackbarEvents.emit("Saldo awal diperbarui ke ${FormatUtils.formatRupiah(amount)}")
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            repository.resetAllData()
            cancelEdit()
            clearFilters()
            _snackbarEvents.emit("Semua data berhasil direset")
        }
    }

    suspend fun generateBackupJson(): String = repository.exportBackupJson()

    fun notifyMessage(message: String) {
        viewModelScope.launch { _snackbarEvents.emit(message) }
    }

    fun restoreBackupJson(json: String, replaceExisting: Boolean) {
        viewModelScope.launch {
            val result = repository.importBackupJson(json, replaceExisting)
            result.onSuccess { count ->
                val modeText = if (replaceExisting) "mengganti" else "menambahkan"
                _snackbarEvents.emit("Berhasil restore ($modeText) $count transaksi")
            }.onFailure { err ->
                _snackbarEvents.emit("Gagal restore: ${err.message ?: "File tidak valid"}")
            }
        }
    }

    private data class ComputedReport(
        val periodIncome: Long,
        val periodExpense: Long,
        val buckets: List<PeriodChartBucket>,
        val expenseBreakdown: List<CategoryBreakdown>,
        val incomeBreakdown: List<CategoryBreakdown>,
        val periodTransactions: List<TransactionEntity>
    )

    private fun buildReportData(
        transactions: List<TransactionEntity>,
        period: ReportPeriod
    ): ComputedReport {
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance()

        val periodStartMillis: Long
        val buckets: List<PeriodChartBucket>

        when (period) {
            ReportPeriod.HARIAN -> {
                // Last 7 days daily breakdown
                val days = (6 downTo 0).map { offset ->
                    val c = Calendar.getInstance().apply {
                        timeInMillis = now
                        add(Calendar.DAY_OF_YEAR, -offset)
                    }
                    val start = FormatUtils.startOfDayMillis(c.timeInMillis)
                    val end = FormatUtils.endOfDayMillis(c.timeInMillis)
                    Triple(FormatUtils.formatDayLabel(start), start, end)
                }
                periodStartMillis = days.first().second
                buckets = days.map { (label, start, end) ->
                    val inRange = transactions.filter { it.dateMillis in start..end }
                    PeriodChartBucket(
                        label = label,
                        income = inRange.sumOf { it.income },
                        expense = inRange.sumOf { it.expense }
                    )
                }
            }

            ReportPeriod.MINGGUAN -> {
                // Last 4 weeks
                val weeks = (3 downTo 0).map { offset ->
                    val cEnd = Calendar.getInstance().apply {
                        timeInMillis = now
                        add(Calendar.DAY_OF_YEAR, -offset * 7)
                    }
                    val end = FormatUtils.endOfDayMillis(cEnd.timeInMillis)
                    val cStart = Calendar.getInstance().apply {
                        timeInMillis = end
                        add(Calendar.DAY_OF_YEAR, -6)
                    }
                    val start = FormatUtils.startOfDayMillis(cStart.timeInMillis)
                    Triple("M-${offset + 1}".let { if (offset == 0) "Ini" else "M-${offset}" }, start, end)
                }
                periodStartMillis = weeks.first().second
                buckets = weeks.map { (label, start, end) ->
                    val inRange = transactions.filter { it.dateMillis in start..end }
                    PeriodChartBucket(
                        label = label,
                        income = inRange.sumOf { it.income },
                        expense = inRange.sumOf { it.expense }
                    )
                }
            }

            ReportPeriod.BULANAN -> {
                // Last 6 months
                val months = (5 downTo 0).map { offset ->
                    cal.timeInMillis = now
                    cal.set(Calendar.DAY_OF_MONTH, 1)
                    cal.add(Calendar.MONTH, -offset)
                    val start = FormatUtils.startOfDayMillis(cal.timeInMillis)
                    cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
                    val end = FormatUtils.endOfDayMillis(cal.timeInMillis)
                    Triple(FormatUtils.formatMonthLabel(start), start, end)
                }
                periodStartMillis = months.first().second
                buckets = months.map { (label, start, end) ->
                    val inRange = transactions.filter { it.dateMillis in start..end }
                    PeriodChartBucket(
                        label = label,
                        income = inRange.sumOf { it.income },
                        expense = inRange.sumOf { it.expense }
                    )
                }
            }
        }

        val periodTx = transactions.filter { it.dateMillis >= periodStartMillis }
        val periodIncome = periodTx.sumOf { it.income }
        val periodExpense = periodTx.sumOf { it.expense }

        val expenseByCat = periodTx.filter { it.expense > 0 }
            .groupBy { it.category }
            .mapValues { (_, list) -> list.sumOf { it.expense } }
            .entries.sortedByDescending { it.value }
            .map { (cat, sum) ->
                CategoryBreakdown(
                    category = cat,
                    amount = sum,
                    fraction = if (periodExpense > 0) sum.toFloat() / periodExpense.toFloat() else 0f
                )
            }

        val incomeByCat = periodTx.filter { it.income > 0 }
            .groupBy { it.category }
            .mapValues { (_, list) -> list.sumOf { it.income } }
            .entries.sortedByDescending { it.value }
            .map { (cat, sum) ->
                CategoryBreakdown(
                    category = cat,
                    amount = sum,
                    fraction = if (periodIncome > 0) sum.toFloat() / periodIncome.toFloat() else 0f
                )
            }

        return ComputedReport(
            periodIncome = periodIncome,
            periodExpense = periodExpense,
            buckets = buckets,
            expenseBreakdown = expenseByCat,
            incomeBreakdown = incomeByCat,
            periodTransactions = periodTx
        )
    }
}
