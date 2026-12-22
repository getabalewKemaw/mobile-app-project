package com.example.collagealert

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import com.example.collagealert.ui.NotificationsScreen
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class NotificationFragment : Fragment() {

    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference
    private var notificationsListener: ValueEventListener? = null
    private val notificationsList = mutableStateListOf<AppNotification>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        auth = FirebaseAuth.getInstance()
        val uid = auth.currentUser?.uid
        database = FirebaseDatabase.getInstance().reference

        if (uid != null) {
            fetchNotifications(uid)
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

    private fun fetchNotifications(uid: String) {
        val notifRef = database.child("users").child(uid).child("notifications")
        notificationsListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<AppNotification>()
                for (child in snapshot.children) {
                    child.getValue(AppNotification::class.java)?.let { list.add(it) }
                }
                notificationsList.clear()
                notificationsList.addAll(list.sortedByDescending { it.timestamp })
            }

            override fun onCancelled(error: DatabaseError) {}
        }
        notifRef.addValueEventListener(notificationsListener!!)
    }

    private fun markAsRead(notification: AppNotification) {
        val uid = auth.currentUser?.uid ?: return
        database.child("users").child(uid).child("notifications").child(notification.id).child("isRead").setValue(true)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        notificationsListener?.let {
            val uid = auth.currentUser?.uid
            if (uid != null) {
                database.child("users").child(uid).child("notifications").removeEventListener(it)
            }
        }
    }
}
