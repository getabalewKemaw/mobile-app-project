package com.example.collagealert.data.repository

import com.example.collagealert.R
import com.example.collagealert.data.model.*
import com.example.collagealert.data.local.*
import com.example.collagealert.data.repository.*
import com.example.collagealert.viewmodel.*
import com.example.collagealert.notifications.*
import com.example.collagealert.worker.*
import com.example.collagealert.ui.fragments.*
import com.example.collagealert.ui.activities.*
import com.example.collagealert.utils.DepartmentUtils
import androidx.lifecycle.LiveData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AlertRepository(private val alertDao: AlertDao) {

    val allAlerts: LiveData<List<AlertEntity>> = alertDao.getAllAlerts()
    val allAlertsByPriority: LiveData<List<AlertEntity>> = alertDao.getAllAlertsByPriority()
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
            if (!DepartmentUtils.matchesDepartment(notice.displayDepartment, userDepartment)) return@withContext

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