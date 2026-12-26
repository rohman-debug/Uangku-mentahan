package com.example.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object FormatUtils {
    private val indoLocale = Locale.forLanguageTag("id-ID")
    private val symbols = DecimalFormatSymbols(indoLocale).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }
    private val numberFormat = DecimalFormat("#,##0", symbols)

    fun formatRupiah(amount: Long, showPlusSign: Boolean = false): String {
        val absFormatted = numberFormat.format(kotlin.math.abs(amount))
        return when {
            amount < 0 -> "-Rp $absFormatted"
            amount > 0 && showPlusSign -> "+Rp $absFormatted"
            else -> "Rp $absFormatted"
        }
    }

    fun formatCompactRupiah(amount: Long): String {
        val abs = kotlin.math.abs(amount)
        val sign = if (amount < 0) "-" else ""
        return when {
            abs >= 1_000_000_000L -> {
                val valStr = String.format(Locale.US, "%.1f", abs / 1_000_000_000.0).removeSuffix(".0")
                "${sign}${valStr}M"
            }
            abs >= 1_000_000L -> {
                val valStr = String.format(Locale.US, "%.1f", abs / 1_000_000.0).removeSuffix(".0")
                "${sign}${valStr}Jt"
            }
            abs >= 1_000L -> {
                val valStr = String.format(Locale.US, "%.0f", abs / 1_000.0)
                "${sign}${valStr}rb"
            }
            else -> "${sign}$abs"
        }
    }

    fun formatPlainDigits(raw: String): String {
        val digits = raw.filter { it.isDigit() }.take(13)
        if (digits.isEmpty()) return ""
        val value = digits.toLongOrNull() ?: return ""
        return numberFormat.format(value)
    }

    fun parseDigitsToLong(raw: String): Long {
        val digits = raw.filter { it.isDigit() }.take(13)
        return digits.toLongOrNull() ?: 0L
    }

    fun formatDateShort(millis: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", indoLocale)
        return sdf.format(Date(millis))
    }

    fun formatDateHeader(millis: Long): String {
        val todayCal = startOfDayCalendar(System.currentTimeMillis())
        val targetCal = startOfDayCalendar(millis)
        val diffDays = ((todayCal.timeInMillis - targetCal.timeInMillis) / (24L * 60L * 60L * 1000L)).toInt()
        val formatted = SimpleDateFormat("EEEE, dd MMM yyyy", indoLocale).format(Date(millis))
        return when (diffDays) {
            0 -> "Hari Ini • $formatted"
            1 -> "Kemarin • $formatted"
            else -> formatted
        }
    }

    fun formatDayLabel(millis: Long): String =
        SimpleDateFormat("dd/MM", indoLocale).format(Date(millis))

    fun formatMonthLabel(millis: Long): String =
        SimpleDateFormat("MMM yy", indoLocale).format(Date(millis))

    fun formatMonthFull(millis: Long): String =
        SimpleDateFormat("MMMM yyyy", indoLocale).format(Date(millis))

    fun startOfDayMillis(millis: Long): Long = startOfDayCalendar(millis).timeInMillis

    fun endOfDayMillis(millis: Long): Long {
        val cal = startOfDayCalendar(millis)
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        return cal.timeInMillis
    }

    fun utcPickerMillisToLocalDay(utcMillis: Long): Long {
        val utc = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
        utc.timeInMillis = utcMillis
        val local = Calendar.getInstance()
        local.set(
            utc.get(Calendar.YEAR),
            utc.get(Calendar.MONTH),
            utc.get(Calendar.DAY_OF_MONTH),
            12, 0, 0
        )
        local.set(Calendar.MILLISECOND, 0)
        return local.timeInMillis
    }

    fun localMillisToUtcPicker(localMillis: Long): Long {
        val local = Calendar.getInstance()
        local.timeInMillis = localMillis
        val utc = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
        utc.set(
            local.get(Calendar.YEAR),
            local.get(Calendar.MONTH),
            local.get(Calendar.DAY_OF_MONTH),
            0, 0, 0
        )
        utc.set(Calendar.MILLISECOND, 0)
        return utc.timeInMillis
    }

    fun formatBackupFilename(): String {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        return "backup_keuangan_rohman_$stamp.json"
    }

    private fun startOfDayCalendar(millis: Long): Calendar {
        return Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
}
