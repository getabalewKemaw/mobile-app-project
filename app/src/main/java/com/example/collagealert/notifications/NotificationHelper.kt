package com.example.collagealert.notifications

import com.example.collagealert.R
import com.example.collagealert.data.model.*
import com.example.collagealert.data.local.*
import com.example.collagealert.data.repository.*
import com.example.collagealert.viewmodel.*
import com.example.collagealert.notifications.*
import com.example.collagealert.worker.*
import com.example.collagealert.ui.fragments.*
import com.example.collagealert.ui.activities.*
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.database.FirebaseDatabase

object NotificationHelper {

    const val CHANNEL_URGENT = "urgent_announcements_channel"
    const val CHANNEL_GENERAL = "general_campus_news_channel"

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val urgentChannel = NotificationChannel(
                CHANNEL_URGENT,
                "Urgent Announcements",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "High priority notifications for urgent campus alerts"
                enableVibration(true)
            }

            val generalChannel = NotificationChannel(
                CHANNEL_GENERAL,
                "General Campus News",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "General notifications for campus activity and news"
            }

            notificationManager.createNotificationChannel(urgentChannel)
            notificationManager.createNotificationChannel(generalChannel)
        }
    }

    fun sendNotification(toUid: String, type: String, title: String, message: String, relatedId: String = "") {
        val database = FirebaseDatabase.getInstance().reference
        val notifId = database.child("users").child(toUid).child("notifications").push().key ?: return
        
        val notification = AppNotification(
            id = notifId,
            type = type,
            title = title,
            message = message,
            timestamp = System.currentTimeMillis(),
            isRead = false,
            relatedId = relatedId
        )
        
        database.child("users").child(toUid).child("notifications").child(notifId).setValue(notification)
    }

    fun broadcastNotice(title: String, message: String, noticeId: String) {
        val database = FirebaseDatabase.getInstance().reference
        val globalNotifId = database.child("global_notifications").push().key ?: return
        val notification = AppNotification(
            id = globalNotifId,
            type = "NOTICE",
            title = title,
            message = message,
            timestamp = System.currentTimeMillis(),
            isRead = false,
            relatedId = noticeId
        )
        database.child("global_notifications").child(globalNotifId).setValue(notification)
    }

    fun showLocalNotification(
        context: Context,
        title: String,
        message: String,
        announcementId: String = "",
        isUrgent: Boolean = false
    ) {
        createNotificationChannels(context)

        val channelId = if (isUrgent) CHANNEL_URGENT else CHANNEL_GENERAL

        val intent = if (announcementId.isNotBlank()) {
            Intent(context, AnnouncementDetailActivity::class.java).apply {
                putExtra("extra_alert_id", announcementId)
                putExtra("extra_alert_title", title)
                putExtra("extra_alert_message", message)
                putExtra("extra_alert_type", if (isUrgent) "URGENT" else "GENERAL")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
        } else {
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            if (announcementId.isNotBlank()) announcementId.hashCode() else System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val priority = if (isUrgent) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(priority)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notificationId = if (announcementId.isNotBlank()) announcementId.hashCode() else System.currentTimeMillis().toInt()
        notificationManager.notify(notificationId, builder.build())
    }
}
