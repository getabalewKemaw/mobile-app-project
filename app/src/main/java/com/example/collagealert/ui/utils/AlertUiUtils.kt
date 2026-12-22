package com.example.collagealert.ui.utils

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.collagealert.data.model.AlertType
import com.example.collagealert.ui.theme.*

data class AlertCategoryStyle(
    val icon: ImageVector,
    val tint: Color,
    val background: Color
)

fun getAlertCategoryStyle(type: AlertType): AlertCategoryStyle {
    return when (type) {
        AlertType.EXAM -> AlertCategoryStyle(Icons.Default.Edit, Color(0xFF2563EB), Color(0xFFEFF6FF))
        AlertType.SEMINAR -> AlertCategoryStyle(Icons.Default.DateRange, Color(0xFF7C3AED), Color(0xFFF5F3FF))
        AlertType.HOLIDAY -> AlertCategoryStyle(Icons.Default.CheckCircle, EmeraldSuccess, EmeraldBg)
        AlertType.URGENT -> AlertCategoryStyle(Icons.Default.Warning, ErrorRed, ErrorBg)
        else -> AlertCategoryStyle(Icons.Default.Notifications, RoyalBlue, IceBlue)
    }
}
