package com.example.collagealert

import androidx.lifecycle.LiveData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AlertRepository(private val alertDao: AlertDao) {

    val allAlerts: LiveData<List<AlertEntity>> = alertDao.getAllAlerts()
    val unreadCount: LiveData<Int> = alertDao.getUnreadCount()
    val totalCount: LiveData<Int> = alertDao.getTotalCount()

    suspend fun getAlertById(id: String): AlertEntity? {
        return withContext(Dispatchers.IO) {
            alertDao.getAlertById(id)
        }
    }

    suspend fun insert(alert: AlertData) {
        withContext(Dispatchers.IO) {
            val existing = alertDao.getAlertById(alert.id)
            if (existing != null && existing.isDeleted) {
                return@withContext
            }
            alertDao.insert(AlertEntity.fromAlertData(alert))
        }
    }

    suspend fun saveAnnouncementFromCloud(
        notice: RealtimeAlert,
        isRead: Boolean = false,
        userDepartment: String = "ALL"
    ) {
        withContext(Dispatchers.IO) {
            val dept = notice.displayDepartment
            val matchesDept = dept.equals("ALL", ignoreCase = true) ||
                    userDepartment.equals("ALL", ignoreCase = true) ||
                    dept.equals(userDepartment, ignoreCase = true)
            if (!matchesDept) return@withContext

            val existing = alertDao.getAlertById(notice.id)
            if (existing != null && existing.isDeleted) return@withContext

            val finalIsRead = isRead || (existing?.isRead == true)
            val entity = AlertEntity.fromRealtimeAlert(notice, isRead = finalIsRead)
            alertDao.insert(entity)
        }
    }

    suspend fun updateReadStatus(id: String, isRead: Boolean) {
        withContext(Dispatchers.IO) {
            alertDao.updateReadStatus(id, isRead)
        }
    }

    suspend fun update(alert: AlertData) {
        withContext(Dispatchers.IO) {
            alertDao.update(AlertEntity.fromAlertData(alert))
        }
    }

    suspend fun delete(alert: AlertData) {
        withContext(Dispatchers.IO) {
            alertDao.softDelete(alert.id)
        }
    }

    suspend fun deleteAll() {
        withContext(Dispatchers.IO) {
            alertDao.deleteAll()
        }
    }
}