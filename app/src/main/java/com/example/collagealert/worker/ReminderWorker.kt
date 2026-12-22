package com.example.collagealert.worker

import com.example.collagealert.R
import com.example.collagealert.data.model.*
import com.example.collagealert.data.local.*
import com.example.collagealert.data.repository.*
import com.example.collagealert.viewmodel.*
import com.example.collagealert.notifications.*
import com.example.collagealert.worker.*
import com.example.collagealert.ui.fragments.*
import com.example.collagealert.ui.activities.*
import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class ReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val announcementId = inputData.getString("announcement_id") ?: ""
        val reminderId = inputData.getLong("reminder_id", -1)
        val title = inputData.getString("title") ?: "Reminder"
        val message = inputData.getString("message") ?: "You have a scheduled event in 2 minutes!"

        // Announcement 2-minute pre-event reminder
        if (announcementId.isNotBlank()) {
            NotificationHelper.showLocalNotification(
                context = applicationContext,
                title = "â° Starting in 2 min: $title",
                message = message,
                announcementId = announcementId,
                isUrgent = true
            )
            return Result.success()
        }

        if (reminderId == -1L) return Result.failure()

        val db = AppDatabase.getDatabase(applicationContext)
        val reminder = db.reminderDao().getReminderById(reminderId)

        // Only show notification if the reminder is not completed and still exists
        if (reminder != null && !reminder.isCompleted) {
            NotificationHelper.showLocalNotification(
                applicationContext,
                "â° Reminder: $title",
                message
            )
        }

        return Result.success()
    }
}
