package com.shaalevikas.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateUtils {
    private val formatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    fun format(timestamp: Long): String {
        if (timestamp <= 0L) return "No deadline"
        return formatter.format(Date(timestamp))
    }

    fun urgencyLabel(deadline: Long): String {
        if (deadline <= 0L) return "Flexible"
        val days = TimeUnit.MILLISECONDS.toDays(deadline - System.currentTimeMillis())
        return when {
            days < 0 -> "Overdue"
            days <= 7 -> "Urgent"
            days <= 30 -> "$days days left"
            else -> "${days / 30} months left"
        }
    }
}
