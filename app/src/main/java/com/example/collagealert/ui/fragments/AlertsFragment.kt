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
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.collagealert.ui.screens.AlertsScreen
import com.example.collagealert.utils.DepartmentUtils
import com.example.collagealert.utils.FirebaseUserUtils
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.util.concurrent.TimeUnit

class AlertsFragment : Fragment() {

    private lateinit var viewModel: MainViewModel
    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference
    private var userDepartment: String = "ALL"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        setupDatabase()
        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().reference

        fetchUserDepartment()
        listenForCloudAlerts()

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val alertsList by viewModel.alerts.observeAsState(emptyList())
                val unreadCount by viewModel.unreadCount.observeAsState(0)
                val sortByPriority by viewModel.sortByPriority.observeAsState(true)
                val userName = remember { mutableStateOf("Student") }

                LaunchedEffect(Unit) {
                    FirebaseUserUtils.fetchDisplayName(auth) { name -> userName.value = name }
                }

                AlertsScreen(
                    userName = userName.value,
                    unreadCount = unreadCount,
                    alertsList = alertsList,
                    sortByPriority = sortByPriority,
                    onToggleSort = { viewModel.setSortByPriority(!sortByPriority) },
                    onAlertClick = { showAlertDetails(it) },
                    onAlertLongClick = { showAlertOptions(it) },
                    onMarkLatestAsRead = {
                        viewModel.markLatestAsRead(auth.currentUser?.uid)
                        Toast.makeText(requireContext(), "Latest alert marked as read", Toast.LENGTH_SHORT).show()
                    },
                    onShowStats = { showStatistics() },
                    onClearHistory = {
                        AlertDialog.Builder(requireContext())
                            .setTitle("Clear All")
                            .setMessage("Delete all alerts?")
                            .setPositiveButton("Yes") { _, _ -> viewModel.clearAllAlerts() }
                            .setNegativeButton("No", null)
                            .show()
                    }
                )
            }
        }
    }

    private fun fetchUserDepartment() {
        val uid = auth.currentUser?.uid ?: return
        database.child("users").child(uid).child("department").get()
            .addOnSuccessListener { snapshot ->
                val dept = snapshot.getValue(String::class.java)
                if (!dept.isNullOrEmpty()) {
                    userDepartment = dept
                }
            }
    }

    private fun setupDatabase() {
        val application = requireActivity().application
        val db = AppDatabase.getDatabase(requireContext())
        val alertRepository = AlertRepository(db.alertDao())
        val reminderRepository = ReminderRepository(db.reminderDao())
        val factory = MainViewModelFactory(application, alertRepository, reminderRepository)
        viewModel = ViewModelProvider(requireActivity(), factory)[MainViewModel::class.java]
    }

    private val userReadMap = mutableMapOf<String, Boolean>()
    private var readAlertsListener: ValueEventListener? = null
    private var announcementsListener: ChildEventListener? = null

    private fun listenForCloudAlerts() {
        val uid = auth.currentUser?.uid ?: return

        // 1. Listen for user's private read nodes (/users/{uid}/read_alerts)
        val readAlertsRef = database.child("users").child(uid).child("read_alerts")
        readAlertsListener = readAlertsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                userReadMap.clear()
                for (child in snapshot.children) {
                    val key = child.key ?: continue
                    val isRead = child.getValue(Boolean::class.java) ?: true
                    userReadMap[key] = isRead
                }
                viewModel.syncReadStatuses(userReadMap)
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        // 2. Listen for announcements (/announcements) and cache into Room
        announcementsListener = database.child("announcements").addChildEventListener(object : ChildEventListener {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                snapshot.getValue(RealtimeAlert::class.java)?.let { notice ->
                    val isRead = userReadMap[notice.id] == true
                    viewModel.saveCloudAnnouncement(notice, isRead, userDepartment)
                    scheduleEventReminderIfNeeded(notice)
                }
            }
            override fun onChildChanged(snapshot: DataSnapshot, p1: String?) {
                snapshot.getValue(RealtimeAlert::class.java)?.let { notice ->
                    val isRead = userReadMap[notice.id] == true
                    viewModel.saveCloudAnnouncement(notice, isRead, userDepartment)
                    scheduleEventReminderIfNeeded(notice)
                }
            }
            override fun onChildRemoved(snapshot: DataSnapshot) {}
            override fun onChildMoved(snapshot: DataSnapshot, p1: String?) {}
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun scheduleEventReminderIfNeeded(notice: RealtimeAlert) {
        val eventTime = notice.eventTime ?: return
        if (!DepartmentUtils.matchesDepartment(notice.displayDepartment, userDepartment)) return

        val twoMinutesMs = 2 * 60 * 1000L
        val triggerAt = eventTime - twoMinutesMs
        val delayMs = triggerAt - System.currentTimeMillis()
        if (delayMs <= 0L) return

        val data = Data.Builder()
            .putString("announcement_id", notice.id)
            .putString("title", notice.title)
            .putString("message", notice.message)
            .build()

        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .build()

        WorkManager.getInstance(requireContext()).enqueueUniqueWork(
            "alert_reminder_${notice.id}",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    private fun showAlertDetails(alert: AlertData) {
        val uid = auth.currentUser?.uid
        if (!alert.isRead) {
            viewModel.markAlertAsRead(alert, uid)
        }
        AnnouncementDetailActivity.start(requireContext(), alert)
    }

    private fun showAlertOptions(alert: AlertData) {
        val toggleReadText = if (alert.isRead) "Mark as Unread" else "Mark as Read"
        val options = arrayOf("View Details", toggleReadText, "Delete")
        
        AlertDialog.Builder(requireContext())
            .setTitle("Options")
            .setItems(options) { _, which ->
                val uid = auth.currentUser?.uid
                when (which) {
                    0 -> showAlertDetails(alert)
                    1 -> {
                        if (alert.isRead) {
                            viewModel.markAlertAsUnread(alert, uid)
                            Toast.makeText(requireContext(), "Alert marked as unread", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.markAlertAsRead(alert, uid)
                            Toast.makeText(requireContext(), "Alert marked as read", Toast.LENGTH_SHORT).show()
                        }
                    }
                    2 -> viewModel.deleteAlert(alert)
                }
            }.show()
    }

    private fun showStatistics() {
        val total = viewModel.totalCount.value ?: 0
        val unread = viewModel.unreadCount.value ?: 0
        AlertDialog.Builder(requireContext())
            .setTitle("Statistics")
            .setMessage("Total Alerts: $total\nUnread Alerts: $unread")
            .setPositiveButton("OK", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        readAlertsListener?.let {
            val uid = auth.currentUser?.uid
            if (uid != null) {
                database.child("users").child(uid).child("read_alerts").removeEventListener(it)
            }
        }
        announcementsListener?.let {
            database.child("announcements").removeEventListener(it)
        }
    }
}