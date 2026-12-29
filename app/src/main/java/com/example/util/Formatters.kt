package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

object Formatters {
    private val inrLocale = Locale("en", "IN")

    fun formatInr(amount: Double): String {
        val formatter = NumberFormat.getCurrencyInstance(inrLocale)
        val absAmount = abs(amount)
        when {
            absAmount >= 1000.0 -> {
                formatter.minimumFractionDigits = 0
                formatter.maximumFractionDigits = 0
            }
            absAmount >= 1.0 -> {
                formatter.minimumFractionDigits = 2
                formatter.maximumFractionDigits = 2
            }
            else -> {
                formatter.minimumFractionDigits = 4
                formatter.maximumFractionDigits = 4
            }
        }
        return formatter.format(amount)
    }

    fun formatInrCompact(amount: Double): String {
        val absVal = abs(amount)
        val sign = if (amount < 0) "-" else ""
        return when {
            absVal >= 1_00_00_00_00_000.0 -> "${sign}₹%.2fT".format(absVal / 1_00_00_00_00_000.0)
            absVal >= 1_00_00_000.0 -> "${sign}₹%.2f Cr".format(absVal / 1_00_00_000.0)
            absVal >= 1_00_000.0 -> "${sign}₹%.2f L".format(absVal / 1_00_000.0)
            absVal >= 1_000.0 -> "${sign}₹%.1fK".format(absVal / 1_000.0)
            else -> formatInr(amount)
        }
    }

    fun formatPercent(value: Double): String {
        val prefix = if (value > 0) "+" else ""
        return "$prefix%.2f%%".format(Locale.US, value)
    }

    fun formatQuantity(value: Double): String {
        return when {
            value >= 100.0 -> "%.2f".format(Locale.US, value).trimEnd('0').trimEnd('.')
            value >= 1.0 -> "%.4f".format(Locale.US, value).trimEnd('0').trimEnd('.')
            else -> "%.6f".format(Locale.US, value).trimEnd('0').trimEnd('.')
        }
    }

    fun formatRelativeTime(timestampMillis: Long): String {
        val now = System.currentTimeMillis()
        val diff = (now - timestampMillis).coerceAtLeast(0L)
        val minutes = diff / 60_000L
        val hours = minutes / 60L
        val days = hours / 24L
        return when {
            minutes < 1 -> "Just now"
            minutes < 60 -> "${minutes}m ago"
            hours < 24 -> "${hours}h ago"
            days == 1L -> "Yesterday"
            else -> "${days}d ago"
        }
    }

    fun openExternalUrl(context: Context, url: String) {
        if (!url.startsWith("https://") && !url.startsWith("http://")) return
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}
