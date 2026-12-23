package com.example.collagealert.ui.activities

import com.example.collagealert.R
import com.example.collagealert.data.model.*
import com.example.collagealert.data.local.*
import com.example.collagealert.data.repository.*
import com.example.collagealert.viewmodel.*
import com.example.collagealert.notifications.*
import com.example.collagealert.worker.*
import com.example.collagealert.ui.fragments.*
import com.example.collagealert.ui.activities.*
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.compose.runtime.*
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.collagealert.ui.screens.MainTabScreen
import com.example.collagealert.ui.screens.SettingsScreen
import com.example.collagealert.utils.DepartmentUtils
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : FragmentActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference

    private var userNotifListener: ChildEventListener? = null
    private var globalNotifListener: ChildEventListener? = null
    private var userActiveListener: ValueEventListener? = null
    private var userDepartment: String = "ALL"

    private val requestPermissionLauncher: ActivityResultLauncher<String> =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (!isGranted) {
                Toast.makeText(this, "Notifications disabled. You might miss important campus updates.", Toast.LENGTH_LONG).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().reference

        if (auth.currentUser == null) {
            navigateToLogin()
            return
        }

        updateFCMToken()
        requestNotificationPermission()
        startNotificationListener()
        startAccountActiveListener()
        handleDeepLinkIntent(intent)

        setContent {
            var selectedTabId by remember { mutableStateOf(R.id.navigation_alerts) }

            MainTabScreen(
                currentTabId = selectedTabId,
                onTabSelected = { newTabId ->
                    selectedTabId = newTabId
                }
            ) {
                when (selectedTabId) {
                    R.id.navigation_alerts -> {
                        FragmentContainerView(AlertsFragment())
                    }
                    R.id.navigation_news -> {
                        FragmentContainerView(NewsFragment())
                    }
                    R.id.navigation_notifications -> {
                        FragmentContainerView(NotificationFragment())
                    }
                    R.id.navigation_settings -> {
                        FragmentContainerView(SettingsFragment())
                    }
                }
            }
        }
    }

    @Composable
    private fun FragmentContainerView(fragment: androidx.fragment.app.Fragment) {
        AndroidView(
            factory = { context ->
                android.widget.FrameLayout(context).apply {
                    id = android.view.View.generateViewId()
                    supportFragmentManager.beginTransaction()
                        .replace(id, fragment)
                        .commit()
                }
            }
        )
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeepLinkIntent(intent)
    }

    private fun handleDeepLinkIntent(intent: Intent?) {
        if (intent == null) return
        val announcementId = intent.getStringExtra("extra_alert_id")
            ?: intent.getStringExtra("announcementId")
            ?: intent.getStringExtra("relatedId")

        if (!announcementId.isNullOrBlank()) {
            val title = intent.getStringExtra("extra_alert_title") ?: "Campus Announcement"
            val message = intent.getStringExtra("extra_alert_message") ?: ""
            val dummyAlert = AlertData(
                id = announcementId,
                title = title,
                message = message,
                type = AlertType.NOTICE
            )
            AnnouncementDetailActivity.start(this, dummyAlert)
        }
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun updateFCMToken() {
        val uid = auth.currentUser?.uid
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                uid?.let {
                    database.child("users").child(it).child("fcmToken").setValue(task.result)
                }
            }
        }
        FirebaseMessaging.getInstance().subscribeToTopic("all_students")

        if (uid != null) {
            val prefs = getSharedPreferences("Settings", MODE_PRIVATE)
            userDepartment = prefs.getString("user_department", "ALL") ?: "ALL"
            database.child("users").child(uid).child("department").get()
                .addOnSuccessListener { snapshot ->
                    val dept = snapshot.getValue(String::class.java)?.ifBlank { "ALL" } ?: "ALL"
                    userDepartment = dept
                    prefs.edit().putString("user_department", dept).apply()
                    if (!dept.equals("ALL", ignoreCase = true)) {
                        val topic = "dept_" + dept.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
                        FirebaseMessaging.getInstance().subscribeToTopic(topic)
                    }
                }
        }
    }

    private fun startNotificationListener() {
        val uid = auth.currentUser?.uid ?: return
        val startTime = System.currentTimeMillis() - 5000

        val userNotifRef = database.child("users").child(uid).child("notifications")
        userNotifListener = object : ChildEventListener {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                val notif = snapshot.getValue(AppNotification::class.java)
                if (notif != null && notif.timestamp > startTime) {
                    val isUrgent = notif.type.equals("URGENT", ignoreCase = true)
                    NotificationHelper.showLocalNotification(
                        context = this@MainActivity,
                        title = notif.title,
                        message = notif.message,
                        announcementId = notif.relatedId,
                        isUrgent = isUrgent
                    )
                }
            }
            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onChildRemoved(snapshot: DataSnapshot) {}
            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onCancelled(error: DatabaseError) {}
        }
        userNotifRef.addChildEventListener(userNotifListener!!)

        val globalNotifRef = database.child("global_notifications")
        globalNotifListener = object : ChildEventListener {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                val notif = snapshot.getValue(AppNotification::class.java)
                if (notif != null && notif.timestamp > startTime &&
                    DepartmentUtils.matchesDepartment(notif.targetDepartment, userDepartment)
                ) {
                    val isUrgent = notif.type.equals("URGENT", ignoreCase = true)
                    NotificationHelper.showLocalNotification(
                        context = this@MainActivity,
                        title = notif.title,
                        message = notif.message,
                        announcementId = notif.relatedId,
                        isUrgent = isUrgent
                    )
                }
            }
            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onChildRemoved(snapshot: DataSnapshot) {}
            override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {}
            override fun onCancelled(error: DatabaseError) {}
        }
        globalNotifRef.addChildEventListener(globalNotifListener!!)
    }

    private fun startAccountActiveListener() {
        val uid = auth.currentUser?.uid ?: return
        val activeRef = database.child("users").child(uid).child("isActive")
        userActiveListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val isActive = snapshot.getValue(Boolean::class.java) ?: true
                if (!isActive) {
                    Toast.makeText(
                        this@MainActivity,
                        "Your account has been deactivated by an administrator.",
                        Toast.LENGTH_LONG
                    ).show()
          
                    auth.signOut()
                    navigateToLogin()
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        }
        activeRef.addValueEventListener(userActiveListener!!)
    }

    private fun stopNotificationListener() {
        val uid = auth.currentUser?.uid
        if (uid != null && userNotifListener != null) {
            database.child("users").child(uid).child("notifications").removeEventListener(userNotifListener!!)
            userNotifListener = null
        }
        if (uid != null && userActiveListener != null) {
            database.child("users").child(uid).child("isActive").removeEventListener(userActiveListener!!)
            userActiveListener = null
        }
        if (globalNotifListener != null) {
            database.child("global_notifications").removeEventListener(globalNotifListener!!)
            globalNotifListener = null
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                if (shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
                    AlertDialog.Builder(this)
                        .setTitle("Notifications Required")
                        .setMessage("College Alert needs notification permission to inform you immediately about urgent campus announcements, exam schedules, and emergency notices.")
                        .setPositiveButton("Allow") { _, _ ->
                            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        .setNegativeButton("Not Now", null)
                        .show()
                } else {
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (auth.currentUser == null) {
            navigateToLogin()
        }
    }

    override fun onStop() {
        super.onStop()
        stopNotificationListener()
    }
}
