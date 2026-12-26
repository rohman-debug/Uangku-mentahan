package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FinanceCategories
import com.example.ui.components.GlassCard
import com.example.ui.components.SummaryMiniCard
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
import com.example.ui.viewmodel.CategoryBreakdown
import com.example.ui.viewmodel.FinanceUiState
import com.example.ui.viewmodel.PeriodChartBucket
import com.example.ui.viewmodel.ReportPeriod
import com.example.util.FormatUtils

@Composable
fun ReportsScreen(
    uiState: FinanceUiState,
    onPeriodChange: (ReportPeriod) -> Unit,
    contentPadding: PaddingValues
) {
    var showExpenseBreakdown by remember { mutableStateOf(true) }

    val periodSubtitle = when (uiState.reportPeriod) {
        ReportPeriod.HARIAN -> "7 hari terakhir"
        ReportPeriod.MINGGUAN -> "4 minggu terakhir"
        ReportPeriod.BULANAN -> "6 bulan terakhir"
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .testTag("reports_list"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 14.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header + Period Switcher (Harian / Mingguan / Bulanan)
            item(key = "period_selector") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Analytics,
                            contentDescription = null,
                            tint = NeonPurple,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "LAPORAN & GRAFIK",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    color = TextPrimary,
                                    fontSize = 16.sp,
                                    letterSpacing = 1.4.sp
                                )
                            )
                            Text(
                                text = "Periode aktif: $periodSubtitle",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(GlassInputBg)
                            .border(1.dp, GlassStroke, RoundedCornerShape(16.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ReportPeriod.entries.forEach { period ->
                            val selected = uiState.reportPeriod == period
                            Surface(
                                onClick = { onPeriodChange(period) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("report_period_${period.name.lowercase()}"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) NeonCyan.copy(alpha = 0.22f) else Color.Transparent,
                                border = if (selected) BorderStroke(1.dp, NeonCyan) else null
                            ) {
                                Box(
                                    modifier = Modifier.height(48.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = period.label,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = if (selected) OrbitronFontFamily else MaterialTheme.typography.labelLarge.fontFamily,
                                            fontSize = 12.sp,
                                            color = if (selected) NeonCyan else TextSecondary,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Period Summary Cards
            item(key = "period_summary") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SummaryMiniCard(
                            title = "PEMASUKAN",
                            amount = uiState.periodIncome,
                            accentColor = NeonGreen,
                            icon = Icons.Rounded.TrendingUp,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryMiniCard(
                            title = "PENGELUARAN",
                            amount = uiState.periodExpense,
                            accentColor = NeonPink,
                            icon = Icons.Rounded.TrendingDown,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    SummaryMiniCard(
                        title = "SELISIH PERIODE  •  ($periodSubtitle)",
                        amount = uiState.periodNet,
                        accentColor = if (uiState.periodNet >= 0) NeonCyan else NeonPink,
                        icon = Icons.Rounded.AccountBalanceWallet,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Glowing Neon Comparison Bar Chart
            item(key = "bar_chart") {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    borderColors = listOf(NeonCyan.copy(alpha = 0.55f), NeonPurple.copy(alpha = 0.35f)),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "GRAFIK PEMASUKAN & PENGELUARAN",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = OrbitronFontFamily,
                                fontSize = 11.5.sp,
                                color = TextPrimary,
                                letterSpacing = 0.8.sp
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Legend
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        ChartLegendDot(color = NeonGreen, label = "Pemasukan")
                        ChartLegendDot(color = NeonPink, label = "Pengeluaran")
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    NeonComparisonBarChart(
                        buckets = uiState.periodBuckets,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                    )
                }
            }

            // Category Donut Breakdown Card
            item(key = "category_breakdown") {
                val activeList = if (showExpenseBreakdown) uiState.expenseBreakdown else uiState.incomeBreakdown
                val activeTotal = if (showExpenseBreakdown) uiState.periodExpense else uiState.periodIncome

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    borderColors = listOf(NeonPurple.copy(alpha = 0.55f), NeonGreen.copy(alpha = 0.3f)),
                    contentPadding = PaddingValues(18.dp)
                ) {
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
                                imageVector = Icons.Rounded.DonutLarge,
                                contentDescription = null,
                                tint = NeonPurple,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "PROPORSI KATEGORI",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = OrbitronFontFamily,
                                    fontSize = 12.sp,
                                    color = TextPrimary,
                                    letterSpacing = 0.8.sp
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NeonFilterChip(
                            label = "Pengeluaran",
                            selected = showExpenseBreakdown,
                            accentColor = NeonPink,
                            onClick = { showExpenseBreakdown = true },
                            modifier = Modifier.weight(1f)
                        )
                        NeonFilterChip(
                            label = "Pemasukan",
                            selected = !showExpenseBreakdown,
                            accentColor = NeonGreen,
                            onClick = { showExpenseBreakdown = false },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    if (activeList.isEmpty() || activeTotal <= 0L) {
                        Text(
                            text = "Belum ada data ${if (showExpenseBreakdown) "pengeluaran" else "pemasukan"} pada periode ini.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            NeonDonutChart(
                                items = activeList,
                                centerLabel = if (showExpenseBreakdown) "Keluar" else "Masuk",
                                centerAmount = FormatUtils.formatCompactRupiah(activeTotal),
                                modifier = Modifier.size(186.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            activeList.forEach { item ->
                                val info = FinanceCategories.infoFor(item.category)
                                val pct = (item.fraction * 100f).toInt()
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .clip(CircleShape)
                                                    .background(info.color)
                                            )
                                            Text(
                                                text = item.category,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    color = TextPrimary,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            )
                                            Text(
                                                text = "$pct%",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = info.color,
                                                    fontFamily = MonoFontFamily
                                                )
                                            )
                                        }
                                        Text(
                                            text = FormatUtils.formatRupiah(item.amount),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = TextPrimary,
                                                fontFamily = MonoFontFamily,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(Color.White.copy(alpha = 0.08f))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(item.fraction.coerceIn(0.02f, 1f))
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(50))
                                                .background(info.color)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Period Bucket Numeric Table
            item(key = "bucket_table_header") {
                Text(
                    text = "RINCIAN ${uiState.reportPeriod.label.uppercase()}",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 14.sp,
                        color = TextPrimary,
                        letterSpacing = 1.3.sp
                    )
                )
            }

            items(uiState.periodBuckets.reversed()) { bucket ->
                val net = bucket.income - bucket.expense
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    borderColors = listOf(NeonCyan.copy(alpha = 0.25f), Color.White.copy(alpha = 0.05f)),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(0.9f)) {
                            Text(
                                text = bucket.label,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = MonoFontFamily,
                                    color = NeonCyan
                                )
                            )
                            Text(
                                text = "Net: ${FormatUtils.formatRupiah(net, showPlusSign = net > 0)}",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = MonoFontFamily,
                                    color = if (net >= 0) TextSecondary else NeonPink
                                )
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "+${FormatUtils.formatRupiah(bucket.income)}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = MonoFontFamily,
                                    color = NeonGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "-${FormatUtils.formatRupiah(bucket.expense)}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = MonoFontFamily,
                                    color = NeonPink,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChartLegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
        )
    }
}

@Composable
private fun NeonComparisonBarChart(
    buckets: List<PeriodChartBucket>,
    modifier: Modifier = Modifier
) {
    if (buckets.isEmpty()) return
    val maxVal = buckets.maxOf { maxOf(it.income, it.expense) }.coerceAtLeast(1L)
    val allZero = buckets.all { it.income == 0L && it.expense == 0L }

    val animProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "barAnim"
    )

    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val bottomPad = 6.dp.toPx()
                val usableH = h - bottomPad

                // Horizontal gridlines
                val gridLines = 3
                for (i in 0..gridLines) {
                    val y = usableH * (i.toFloat() / gridLines)
                    drawLine(
                        color = Color.White.copy(alpha = 0.08f),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                if (!allZero) {
                    val slotW = w / buckets.size
                    val barW = (slotW * 0.28f).coerceIn(6.dp.toPx(), 18.dp.toPx())
                    val gap = 4.dp.toPx()

                    buckets.forEachIndexed { index, bucket ->
                        val centerX = slotW * index + slotW / 2f

                        val incH = (bucket.income.toFloat() / maxVal.toFloat()) * usableH * animProgress
                        if (bucket.income > 0L) {
                            val topY = usableH - incH.coerceAtLeast(4.dp.toPx())
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(NeonGreen, NeonGreen.copy(alpha = 0.35f)),
                                    startY = topY,
                                    endY = usableH
                                ),
                                topLeft = Offset(centerX - gap / 2f - barW, topY),
                                size = Size(barW, usableH - topY),
                                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                            )
                        }

                        val expH = (bucket.expense.toFloat() / maxVal.toFloat()) * usableH * animProgress
                        if (bucket.expense > 0L) {
                            val topY = usableH - expH.coerceAtLeast(4.dp.toPx())
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(NeonPink, NeonPurple.copy(alpha = 0.55f)),
                                    startY = topY,
                                    endY = usableH
                                ),
                                topLeft = Offset(centerX + gap / 2f, topY),
                                size = Size(barW, usableH - topY),
                                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                            )
                        }
                    }
                }
            }

            if (allZero) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Belum ada data grafik di periode ini",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            buckets.forEach { bucket ->
                Text(
                    text = bucket.label,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextSecondary,
                        fontFamily = MonoFontFamily,
                        fontSize = 10.sp
                    )
                )
            }
        }
    }
}

@Composable
private fun NeonDonutChart(
    items: List<CategoryBreakdown>,
    centerLabel: String,
    centerAmount: String,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeW = 22.dp.toPx()
            val inset = strokeW / 2f + 4.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = Offset(inset, inset)

            // Base ring
            drawArc(
                color = Color.White.copy(alpha = 0.07f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeW)
            )

            var startAngle = -90f
            val gapDegrees = if (items.size > 1) 3.5f else 0f
            items.forEach { item ->
                val rawSweep = (item.fraction * 360f).coerceAtLeast(2f)
                val sweep = (rawSweep - gapDegrees).coerceAtLeast(1.5f)
                val color = FinanceCategories.infoFor(item.category).color
                drawArc(
                    color = color,
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                )
                startAngle += rawSweep
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerLabel,
                style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
            )
            Text(
                text = centerAmount,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = MonoFontFamily,
                    fontSize = 18.sp,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}
