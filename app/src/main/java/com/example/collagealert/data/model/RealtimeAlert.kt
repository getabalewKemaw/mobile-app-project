package com.example.collagealert.data.model

import com.example.collagealert.R
import com.example.collagealert.data.model.*
import com.example.collagealert.data.local.*
import com.example.collagealert.data.repository.*
import com.example.collagealert.viewmodel.*
import com.example.collagealert.notifications.*
import com.example.collagealert.worker.*
import com.example.collagealert.ui.fragments.*
import com.example.collagealert.ui.activities.*
/**
 * Unified Announcement schema used across Firebase Realtime Database (/announcements),
 * Admin publication, and Student feed sync.
 */
data class RealtimeAlert(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val category: String = "GENERAL",
    val type: String = "GENERAL",
    val priority: String = "NORMAL",
    val timestamp: Long = System.currentTimeMillis(),
    val author: String = "",
    val createdBy: String = "",
    val createdByName: String = "",
    val targetDepartment: String = "ALL",
    val targetAudience: String = "ALL",
    val attachmentUrl: String = "",
    val eventTime: Long? = null,
    val likes: Map<String, Boolean> = emptyMap(),
    val dislikes: Map<String, Boolean> = emptyMap(),
    val comments: Map<String, Comment> = emptyMap()
) {
    val displayCategory: String
        get() = if (category.isNotBlank() && category != "GENERAL") category else type

    val displayAuthor: String
        get() = if (author.isNotBlank()) author else if (createdByName.isNotBlank()) createdByName else createdBy

    val displayDepartment: String
        get() = if (targetDepartment.isNotBlank() && targetDepartment != "ALL") targetDepartment else targetAudience

    fun toAlertData(isRead: Boolean = false): AlertData {
        val cat = displayCategory
        return AlertData(
            id = id,
            title = title,
            message = message,
            type = when (cat) {
                "EXAM" -> AlertType.EXAM
                "SEMINAR" -> AlertType.SEMINAR
                "HOLIDAY" -> AlertType.HOLIDAY
                "NOTICE" -> AlertType.NOTICE
                "URGENT" -> AlertType.URGENT
                "NEWS" -> AlertType.NEWS
                else -> AlertType.GENERAL
            },
            priority = when (priority) {
                "HIGH" -> Priority.HIGH
                "MEDIUM" -> Priority.MEDIUM
                "LOW" -> Priority.LOW
                else -> Priority.NORMAL
            },
            timestamp = timestamp,
            isRead = isRead,
            createdBy = displayAuthor,
            targetDepartment = displayDepartment,
            attachmentUrl = attachmentUrl,
            eventTime = eventTime
        )
    }
}
