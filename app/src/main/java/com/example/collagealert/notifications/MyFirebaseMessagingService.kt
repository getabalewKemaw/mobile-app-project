package com.example.collagealert.notifications

import android.content.Context
import com.example.collagealert.utils.DepartmentUtils
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        val targetDepartment = remoteMessage.data["targetDepartment"] ?: "ALL"
        val prefs = getSharedPreferences("Settings", Context.MODE_PRIVATE)
        val userDepartment = prefs.getString("user_department", "ALL") ?: "ALL"
        if (!DepartmentUtils.matchesDepartment(targetDepartment, userDepartment)) {
            return
        }

        val title = remoteMessage.notification?.title
            ?: remoteMessage.data["title"]
            ?: "New Alert"
        val message = remoteMessage.notification?.body
            ?: remoteMessage.data["message"]
            ?: ""
        val announcementId = remoteMessage.data["announcementId"]
            ?: remoteMessage.data["relatedId"]
            ?: remoteMessage.data["id"]
            ?: ""
        val type = remoteMessage.data["type"] ?: "GENERAL"
        val isUrgent = type.equals("URGENT", ignoreCase = true)

        NotificationHelper.showLocalNotification(
            context = this,
            title = title,
            message = message,
            announcementId = announcementId,
            isUrgent = isUrgent
        )
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        saveTokenToRealtimeDatabase(token)
    }

    private fun saveTokenToRealtimeDatabase(token: String) {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            val database = FirebaseDatabase.getInstance().reference
            database.child("users").child(currentUser.uid).child("fcmToken").setValue(token)
        }
    }
}
