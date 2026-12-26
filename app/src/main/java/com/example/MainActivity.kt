package com.example

import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.TransactionEntity
import com.example.ui.components.NeonAuroraBackground
import com.example.ui.components.NeonGlassDialogCard
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.NeonMarqueeHeader
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HistoryDataScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.neonTextFieldColors
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.FinanceViewModel
import com.example.util.FormatUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        hideSystemBars()
        setContent {
            MyApplicationTheme {
                KeuanganByRohmanApp()
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemBars()
        }
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}

@Composable
fun KeuanganByRohmanApp(
    viewModel: FinanceViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(AppTab.BERANDA) }
    val dashboardListState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Dialog states
    var showInitialBalanceDialog by remember { mutableStateOf(false) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var txToDelete by remember { mutableStateOf<TransactionEntity?>(null) }
    var pendingRestoreJson by remember { mutableStateOf<String?>(null) }

    // Back handler on secondary tabs returns to Beranda
    if (currentTab != AppTab.BERANDA) {
        BackHandler {
            currentTab = AppTab.BERANDA
        }
    }

    // Collect snackbar events
    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Zero-permission SAF Backup launcher (CreateDocument)
    val backupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = viewModel.generateBackupJson()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { os ->
                            os.write(json.toByteArray(Charsets.UTF_8))
                            os.flush()
                        } ?: throw IllegalStateException("Tidak dapat membuka file tujuan.")
                    }
                }.onSuccess {
                    viewModel.notifyMessage("Backup JSON berhasil disimpan!")
                }.onFailure { err ->
                    viewModel.notifyMessage("Gagal menyimpan backup: ${err.message}")
                }
            }
        }
    }

    // Zero-permission SAF Restore launcher (OpenDocument)
    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                            it.readText()
                        } ?: throw IllegalStateException("Tidak dapat membaca file backup.")
                    }
                }.onSuccess { json ->
                    pendingRestoreJson = json
                }.onFailure { err ->
                    viewModel.notifyMessage("Gagal membaca file: ${err.message}")
                }
            }
        }
    }

    // Dialog: Edit Saldo Awal
    if (showInitialBalanceDialog) {
        InitialBalanceDialog(
            currentBalance = uiState.initialBalance,
            onDismiss = { showInitialBalanceDialog = false },
            onSave = { amount ->
                viewModel.updateInitialBalance(amount)
                showInitialBalanceDialog = false
            }
        )
    }

    // Dialog: Delete single transaction confirmation
    txToDelete?.let { tx ->
        ConfirmDeleteDialog(
            transaction = tx,
            onDismiss = { txToDelete = null },
            onConfirm = {
                viewModel.deleteTransaction(tx)
                txToDelete = null
            }
        )
    }

    // Dialog: Reset all data confirmation
    if (showResetConfirmDialog) {
        ResetDataConfirmDialog(
            transactionCount = uiState.transactions.size,
            onDismiss = { showResetConfirmDialog = false },
            onConfirm = {
                viewModel.resetAllData()
                showResetConfirmDialog = false
            }
        )
    }

    // Dialog: Restore mode choice (Replace vs Merge)
    pendingRestoreJson?.let { json ->
        RestoreChoiceDialog(
            onDismiss = { pendingRestoreJson = null },
            onReplace = {
                viewModel.restoreBackupJson(json, replaceExisting = true)
                pendingRestoreJson = null
            },
            onMerge = {
                viewModel.restoreBackupJson(json, replaceExisting = false)
                pendingRestoreJson = null
            }
        )
    }

    NeonAuroraBackground {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                // Permanent pinned scrolling marquee: NEVER disappears on scroll!
                NeonMarqueeHeader()
            },
            bottomBar = {
                NeonBottomNavBar(
                    currentTab = currentTab,
                    onTabSelected = { currentTab = it }
                )
            },
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) { data ->
                    Snackbar(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .border(
                                1.dp,
                                Brush.horizontalGradient(listOf(NeonCyan, NeonGreen)),
                                RoundedCornerShape(14.dp)
                            ),
                        shape = RoundedCornerShape(14.dp),
                        containerColor = GlassSurfaceElevated,
                        contentColor = TextPrimary
                    ) {
                        Text(
                            text = data.visuals.message,
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary)
                        )
                    }
                }
            }
        ) { innerPadding ->
            Crossfade(
                targetState = currentTab,
                animationSpec = tween(220),
                label = "tab_crossfade"
            ) { tab ->
                when (tab) {
                    AppTab.BERANDA -> DashboardScreen(
                        uiState = uiState,
                        formState = formState,
                        listState = dashboardListState,
                        onTitleChange = viewModel::onTitleChange,
                        onCategoryChange = viewModel::onCategoryChange,
                        onDateChange = viewModel::onDateChange,
                        onIncomeChange = viewModel::onIncomeChange,
                        onExpenseChange = viewModel::onExpenseChange,
                        onSaveClick = viewModel::saveTransaction,
                        onCancelEdit = viewModel::cancelEdit,
                        onEditTransaction = { tx -> viewModel.startEdit(tx) },
                        onDeleteTransaction = { tx -> txToDelete = tx },
                        onSearchQueryChange = viewModel::onSearchQueryChange,
                        onFilterDateChange = viewModel::onFilterDateChange,
                        onFilterTypeChange = viewModel::onFilterTypeChange,
                        onFilterCategoryChange = viewModel::onFilterCategoryChange,
                        onClearFilters = viewModel::clearFilters,
                        onOpenInitialBalanceDialog = { showInitialBalanceDialog = true },
                        contentPadding = innerPadding
                    )

                    AppTab.LAPORAN -> ReportsScreen(
                        uiState = uiState,
                        onPeriodChange = viewModel::onReportPeriodChange,
                        contentPadding = innerPadding
                    )

                    AppTab.DATA -> HistoryDataScreen(
                        uiState = uiState,
                        onSearchQueryChange = viewModel::onSearchQueryChange,
                        onFilterDateChange = viewModel::onFilterDateChange,
                        onFilterTypeChange = viewModel::onFilterTypeChange,
                        onClearFilters = viewModel::clearFilters,
                        onEditTransaction = { tx ->
                            viewModel.startEdit(tx)
                            currentTab = AppTab.BERANDA
                            scope.launch {
                                dashboardListState.animateScrollToItem(index = 3)
                            }
                        },
                        onDeleteTransaction = { tx -> txToDelete = tx },
                        onOpenInitialBalanceDialog = { showInitialBalanceDialog = true },
                        onBackupClick = {
                            backupLauncher.launch(FormatUtils.formatBackupFilename())
                        },
                        onRestoreClick = {
                            restoreLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                        },
                        onResetDataClick = { showResetConfirmDialog = true },
                        contentPadding = innerPadding
                    )
                }
            }
        }
    }
}

@Composable
private fun NeonBottomNavBar(
    currentTab: AppTab,
    onTabSelected: (AppTab) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xEB050712))
    ) {
        // Luminous top hairline accent
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            NeonCyan.copy(alpha = 0.55f),
                            NeonPurple.copy(alpha = 0.55f),
                            NeonGreen.copy(alpha = 0.55f)
                        )
                    )
                )
        )
        NavigationBar(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
            containerColor = Color.Transparent,
            tonalElevation = 0.dp
        ) {
            AppTab.entries.forEach { tab ->
                val selected = currentTab == tab
                val selectedIcon = when (tab) {
                    AppTab.BERANDA -> Icons.Rounded.Home
                    AppTab.LAPORAN -> Icons.Rounded.Analytics
                    AppTab.DATA -> Icons.Rounded.Storage
                }
                val unselectedIcon = when (tab) {
                    AppTab.BERANDA -> Icons.Outlined.Home
                    AppTab.LAPORAN -> Icons.Outlined.Analytics
                    AppTab.DATA -> Icons.Outlined.Storage
                }
                val accent = when (tab) {
                    AppTab.BERANDA -> NeonCyan
                    AppTab.LAPORAN -> NeonPurple
                    AppTab.DATA -> NeonGreen
                }

                NavigationBarItem(
                    selected = selected,
                    onClick = { onTabSelected(tab) },
                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                    icon = {
                        Icon(
                            imageVector = if (selected) selectedIcon else unselectedIcon,
                            contentDescription = tab.label,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = {
                        Text(
                            text = tab.label,
                            maxLines = 1,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = accent,
                        selectedTextColor = accent,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted,
                        indicatorColor = accent.copy(alpha = 0.16f)
                    )
                )
            }
        }
    }
}

@Composable
private fun InitialBalanceDialog(
    currentBalance: Long,
    onDismiss: () -> Unit,
    onSave: (Long) -> Unit
) {
    var inputText by remember {
        mutableStateOf(
            if (currentBalance > 0L) FormatUtils.formatPlainDigits(currentBalance.toString()) else ""
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        NeonGlassDialogCard {
            Text(
                text = "ATUR SALDO AWAL",
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = NeonCyan,
                    fontSize = 15.sp,
                    letterSpacing = 1.2.sp
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Saldo akhir dihitung otomatis dari Saldo Awal + Total Pemasukan - Total Pengeluaran.",
                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
            )
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = FormatUtils.formatPlainDigits(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dialog_initial_balance_input"),
                label = { Text("Nominal Saldo Awal") },
                prefix = {
                    Text(
                        "Rp ",
                        color = NeonGreen,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                textStyle = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = MonoFontFamily,
                    color = NeonGreen,
                    fontWeight = FontWeight.Bold
                ),
                colors = neonTextFieldColors(NeonGreen)
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(0.7f)
                ) {
                    Text("BATAL", color = TextSecondary)
                }
                NeonGradientButton(
                    text = "SIMPAN",
                    onClick = { onSave(FormatUtils.parseDigitsToLong(inputText)) },
                    colors = listOf(NeonCyan, NeonGreen),
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("dialog_initial_balance_save")
                )
            }
        }
    }
}

@Composable
private fun ConfirmDeleteDialog(
    transaction: TransactionEntity,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        NeonGlassDialogCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = NeonPink,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "HAPUS TRANSAKSI?",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = NeonPink,
                        fontSize = 15.sp
                    )
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Transaksi \"${transaction.title}\" akan dihapus permanen dan saldo akan dihitung ulang.",
                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss, modifier = Modifier.weight(0.8f)) {
                    Text("BATAL", color = TextSecondary)
                }
                NeonGradientButton(
                    text = "HAPUS",
                    onClick = onConfirm,
                    colors = listOf(NeonPink, NeonPurple),
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("dialog_confirm_delete")
                )
            }
        }
    }
}

@Composable
private fun ResetDataConfirmDialog(
    transactionCount: Int,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        NeonGlassDialogCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = NeonPink,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "RESET SEMUA DATA?",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = NeonPink,
                        fontSize = 15.sp
                    )
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Seluruh $transactionCount transaksi dan Saldo Awal akan dihapus permanen menjadi Rp 0. Disarankan melakukan Backup terlebih dahulu.",
                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss, modifier = Modifier.weight(0.8f)) {
                    Text("BATAL", color = TextSecondary)
                }
                NeonGradientButton(
                    text = "YA, RESET",
                    onClick = onConfirm,
                    colors = listOf(NeonPink, NeonPurple),
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("dialog_confirm_reset")
                )
            }
        }
    }
}

@Composable
private fun RestoreChoiceDialog(
    onDismiss: () -> Unit,
    onReplace: () -> Unit,
    onMerge: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        NeonGlassDialogCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CloudDownload,
                    contentDescription = null,
                    tint = NeonCyan,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "PILIH MODE RESTORE",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = NeonCyan,
                        fontSize = 15.sp
                    )
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Pilih apakah data dari file backup ingin mengganti semua data saat ini atau digabungkan.",
                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
            )
            Spacer(modifier = Modifier.height(16.dp))
            NeonGradientButton(
                text = "GABUNGKAN DATA",
                onClick = onMerge,
                colors = listOf(NeonCyan, NeonGreen)
            )
            Spacer(modifier = Modifier.height(10.dp))
            NeonGradientButton(
                text = "GANTI SEMUA DATA",
                onClick = onReplace,
                colors = listOf(NeonPurple, NeonPink)
            )
            Spacer(modifier = Modifier.height(6.dp))
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("BATAL", color = TextSecondary)
            }
        }
    }
}
