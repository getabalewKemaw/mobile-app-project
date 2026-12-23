package com.example.collagealert.ui.fragments

import com.example.collagealert.R
import com.example.collagealert.data.model.*
import com.example.collagealert.data.local.*
import com.example.collagealert.data.repository.*
import com.example.collagealert.viewmodel.*
import com.example.collagealert.notifications.*
import com.example.collagealert.worker.*
import com.example.collagealert.ui.fragments.*
import com.example.collagealert.ui.activities.*
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import com.example.collagealert.ui.screens.NotificationsScreen
import com.example.collagealert.utils.DepartmentUtils
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class NotificationFragment : Fragment() {

    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference
    private var userNotifListener: ValueEventListener? = null
    private var globalNotifListener: ValueEventListener? = null
    private val userNotifMap = mutableMapOf<String, AppNotification>()
    private val globalNotifMap = mutableMapOf<String, AppNotification>()
    private val notificationsList = mutableStateListOf<AppNotification>()
    private var userDepartment: String = "ALL"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        auth = FirebaseAuth.getInstance()
        val uid = auth.currentUser?.uid
        database = FirebaseDatabase.getInstance().reference

        fetchGlobalNotifications()
        if (uid != null) {
            fetchUserDepartment(uid)
            fetchUserNotifications(uid)
        }

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                NotificationsScreen(
                    notificationsList = notificationsList,
                    onNotificationClick = { notification ->
                        markAsRead(notification)
                        if (!notification.relatedId.isNullOrBlank()) {
                            val dummyAlert = AlertData(
                                id = notification.relatedId,
                                title = notification.title,
                                message = notification.message,
                                type = AlertType.NOTICE
                            )
                            AnnouncementDetailActivity.start(requireContext(), dummyAlert)
                        }
                    }
                )
            }
        }
    }

    private fun fetchGlobalNotifications() {
        val globalRef = database.child("global_notifications")
        globalNotifListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                globalNotifMap.clear()
                for (child in snapshot.children) {
                    try {
                        child.getValue(AppNotification::class.java)?.let { notif ->
                            val key = notif.id.ifBlank { child.key ?: "" }
                            if (key.isNotBlank()) {
                                globalNotifMap[key] = notif.copy(id = key)
                            }
                        }
                    } catch (_: Exception) {}
                }
                rebuildNotificationsList()
            }

            override fun onCancelled(error: DatabaseError) {}
        }
        globalRef.addValueEventListener(globalNotifListener!!)
    }

    private fun fetchUserDepartment(uid: String) {
        database.child("users").child(uid).child("department").get()
            .addOnSuccessListener { snapshot ->
                val dept = snapshot.getValue(String::class.java)
                if (!dept.isNullOrBlank()) {
                    userDepartment = dept
                    rebuildNotificationsList()
                }
            }
    }

    private fun fetchUserNotifications(uid: String) {
        val notifRef = database.child("users").child(uid).child("notifications")
        userNotifListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                userNotifMap.clear()
                for (child in snapshot.children) {
                    try {
                        child.getValue(AppNotification::class.java)?.let { notif ->
                            val key = notif.id.ifBlank { child.key ?: "" }
                            if (key.isNotBlank()) {
                                userNotifMap[key] = notif.copy(id = key)
                            }
                        }
                    } catch (_: Exception) {}
                }
                rebuildNotificationsList()
            }

            override fun onCancelled(error: DatabaseError) {}
        }
        notifRef.addValueEventListener(userNotifListener!!)
    }

    private fun rebuildNotificationsList() {
        val merged = LinkedHashMap<String, AppNotification>()
        globalNotifMap.values
            .filter { DepartmentUtils.matchesDepartment(it.targetDepartment, userDepartment) }
            .forEach { merged[it.id] = it }
        merged.putAll(userNotifMap)
        notificationsList.clear()
        notificationsList.addAll(merged.values.sortedByDescending { it.timestamp })
    }

    private fun markAsRead(notification: AppNotification) {
        val uid = auth.currentUser?.uid ?: return
        database.child("users").child(uid).child("notifications").child(notification.id).child("isRead").setValue(true)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        globalNotifListener?.let {
            database.child("global_notifications").removeEventListener(it)
        }
        userNotifListener?.let {
            val uid = auth.currentUser?.uid
            if (uid != null) {
                database.child("users").child(uid).child("notifications").removeEventListener(it)
            }
        }
    }
}
