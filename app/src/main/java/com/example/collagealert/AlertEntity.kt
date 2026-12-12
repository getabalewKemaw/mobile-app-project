package com.example.collagealert

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alerts")
data class AlertEntity(
    @PrimaryKey
    val id: String, 
    val title: String,
    val message: String,
    val type: String,
    val priority: String,
    val timestamp: Long,
    val isRead: Boolean,
    val createdBy: String,
    val targetDepartment: String = "ALL",
    val attachmentUrl: String = "",
    val isDeleted: Boolean = false
) {
    fun toAlertData(): AlertData {
        return AlertData(
            id = id,
            title = title,
            message = message,
            type = try { AlertType.valueOf(type) } catch (e: Exception) { AlertType.GENERAL },
            priority = try { Priority.valueOf(priority) } catch (e: Exception) { Priority.NORMAL },
            timestamp = timestamp,
            isRead = isRead,
            createdBy = createdBy,
            targetDepartment = targetDepartment,
            attachmentUrl = attachmentUrl
        )
    }

    companion object {
        fun fromAlertData(alert: AlertData, isDeleted: Boolean = false): AlertEntity {
            return AlertEntity(
                id = alert.id,
                title = alert.title,
                message = alert.message,
                type = alert.type.name,
                priority = alert.priority.name,
                timestamp = alert.timestamp,
                isRead = alert.isRead,
                createdBy = alert.createdBy,
                targetDepartment = alert.targetDepartment,
                attachmentUrl = alert.attachmentUrl,
                isDeleted = isDeleted
            )
        }

        fun fromRealtimeAlert(notice: RealtimeAlert, isRead: Boolean = false, isDeleted: Boolean = false): AlertEntity {
            return fromAlertData(notice.toAlertData(isRead), isDeleted)
        }
    }
}
