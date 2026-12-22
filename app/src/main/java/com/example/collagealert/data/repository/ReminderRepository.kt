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
import androidx.lifecycle.LiveData

class ReminderRepository(private val reminderDao: ReminderDao) {

    val allReminders: LiveData<List<ReminderEntity>> = reminderDao.getAllReminders()

    fun getUpcomingReminders(currentTime: Long): LiveData<List<ReminderEntity>> {
        return reminderDao.getUpcomingReminders(currentTime)
    }

    suspend fun insert(reminder: ReminderEntity): Long {
        return reminderDao.insert(reminder)
    }

    suspend fun update(reminder: ReminderEntity) {
        reminderDao.update(reminder)
    }

    suspend fun delete(reminder: ReminderEntity) {
        reminderDao.delete(reminder)
    }

    suspend fun updateCompletionStatus(id: Long, completed: Boolean) {
        reminderDao.updateCompletionStatus(id, completed)
    }

    suspend fun getReminderById(id: Long): ReminderEntity? {
        return reminderDao.getReminderById(id)
    }
}
