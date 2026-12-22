package com.example.collagealert.viewmodel

import com.example.collagealert.R
import com.example.collagealert.data.model.*
import com.example.collagealert.data.local.*
import com.example.collagealert.data.repository.*
import com.example.collagealert.viewmodel.*
import com.example.collagealert.notifications.*
import com.example.collagealert.worker.*
import com.example.collagealert.ui.fragments.*
import com.example.collagealert.ui.activities.*
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import java.util.UUID
import java.util.concurrent.TimeUnit

class MainViewModel(
    application: Application,
    private val alertRepository: AlertRepository,
    private val reminderRepository: ReminderRepository
) : AndroidViewModel(application) {

    private val workManager = WorkManager.getInstance(application)
    private val database = FirebaseDatabase.getInstance().reference

    val allAlerts: LiveData<List<AlertEntity>> = alertRepository.allAlerts
    val allAlertsByPriority: LiveData<List<AlertEntity>> = alertRepository.allAlertsByPriority
    val unreadCount: LiveData<Int> = alertRepository.unreadCount
    val totalCount: LiveData<Int> = alertRepository.totalCount

    val upcomingReminders: LiveData<List<ReminderEntity>> = reminderRepository.getUpcomingReminders(System.currentTimeMillis())

    private val _sortByPriority = MutableLiveData(true)
    val sortByPriority: LiveData<Boolean> = _sortByPriority

    private val _alerts = MediatorLiveData<List<AlertData>>().apply {
        addSource(allAlerts) { entities ->
            if (_sortByPriority.value != true) {
                value = entities.map { it.toAlertData() }
            }
        }
        addSource(allAlertsByPriority) { entities ->
            if (_sortByPriority.value == true) {
                value = entities.map { it.toAlertData() }
            }
        }
        addSource(_sortByPriority) { byPriority ->
            val source = if (byPriority) allAlertsByPriority.value else allAlerts.value
            if (source != null) {
                value = source.map { it.toAlertData() }
            }
        }
    }
    val alerts: LiveData<List<AlertData>> = _alerts

    fun setSortByPriority(byPriority: Boolean) {
        _sortByPriority.value = byPriority
    }

    // Alert Operations
    fun addAlert(
        type: AlertType, 
        title: String, 
        message: String, 
        priority: Priority, 
        createdBy: String = "Student", 
        timestamp: Long = System.currentTimeMillis(),
        id: String? = null
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val alertId = id ?: UUID.randomUUID().toString()
            val existing = alertRepository.getAlertById(alertId)
            if (existing != null) return@launch

            val newAlert = AlertData(
                id = alertId,
                title = title,
                message = message,
                type = type,
                priority = priority,
                timestamp = timestamp,
                isRead = false,
                createdBy = createdBy
            )
            alertRepository.insert(newAlert)
        }
    }

    fun saveCloudAnnouncement(
        notice: RealtimeAlert,
        isRead: Boolean = false,
        userDepartment: String = "ALL"
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            alertRepository.saveAnnouncementFromCloud(notice, isRead, userDepartment)
        }
    }

    fun markAlertAsRead(alert: AlertData, userId: String? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            alertRepository.updateReadStatus(alert.id, true)
            if (!userId.isNullOrEmpty()) {
                database.child("users").child(userId).child("read_alerts").child(alert.id).setValue(true)
            }
        }
    }

    fun markAlertAsUnread(alert: AlertData, userId: String? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            alertRepository.updateReadStatus(alert.id, false)
            if (!userId.isNullOrEmpty()) {
                database.child("users").child(userId).child("read_alerts").child(alert.id).setValue(false)
            }
        }
    }

    fun syncReadStatuses(readAlertsMap: Map<String, Boolean>) {
        viewModelScope.launch(Dispatchers.IO) {
            readAlertsMap.forEach { (announcementId, isRead) ->
                alertRepository.updateReadStatus(announcementId, isRead)
            }
        }
    }

    fun markLatestAsRead(userId: String? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            val currentAlerts = _alerts.value
            if (!currentAlerts.isNullOrEmpty()) {
                val latest = currentAlerts.first()
                markAlertAsRead(latest, userId)
            }
        }
    }

    fun deleteAlert(alert: AlertData) {
        viewModelScope.launch(Dispatchers.IO) {
            alertRepository.delete(alert)
        }
    }

    fun clearAllAlerts() {
        viewModelScope.launch(Dispatchers.IO) {
            alertRepository.deleteAll()
        }
    }

    // Reminder Operations
    fun addReminder(title: String, description: String, dateTime: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val newReminder = ReminderEntity(
                title = title,
                description = description,
                dateTime = dateTime
            )
            val id = reminderRepository.insert(newReminder)
            scheduleReminderNotification(id, title, description, dateTime)
        }
    }

    fun updateReminder(reminder: ReminderEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            reminderRepository.update(reminder)
            // Reschedule notification
            workManager.cancelAllWorkByTag("reminder_${reminder.id}")
            if (!reminder.isCompleted) {
                scheduleReminderNotification(reminder.id, reminder.title, reminder.description, reminder.dateTime)
            }
        }
    }

    private fun scheduleReminderNotification(id: Long, title: String, description: String, dateTime: Long) {
        val delay = dateTime - System.currentTimeMillis()
        if (delay > 0) {
            val data = Data.Builder()
                .putLong("reminder_id", id)
                .putString("title", title)
                .putString("message", description)
                .build()

            val workRequest = OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setInputData(data)
                .addTag("reminder_$id")
                .build()

            workManager.enqueue(workRequest)
        }
    }

    fun updateReminderCompletion(id: Long, completed: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            reminderRepository.updateCompletionStatus(id, completed)
            if (completed) {
                workManager.cancelAllWorkByTag("reminder_$id")
            } else {
                // If unmarking as done, re-schedule if time is in future
                val reminder = reminderRepository.getReminderById(id)
                reminder?.let {
                    scheduleReminderNotification(it.id, it.title, it.description, it.dateTime)
                }
            }
        }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            reminderRepository.delete(reminder)
            workManager.cancelAllWorkByTag("reminder_${reminder.id}")
        }
    }
}