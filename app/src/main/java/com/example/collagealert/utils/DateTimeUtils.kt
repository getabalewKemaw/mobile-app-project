package com.example.collagealert.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateTimeUtils {

    fun formatShortDateTime(timestamp: Long): String {
        val sdf = SimpleDateFormat("MMM dd • hh:mm a", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun formatHeaderDate(timestamp: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("EEEE, dd MMM", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}
