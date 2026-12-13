package com.example.collagealert

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.collagealert.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference

    private var userNotifListener: ChildEventListener? = null
    private var globalNotifListener: ChildEventListener? = null

    private val requestPermissionLauncher: ActivityResultLauncher<String> =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (!isGranted) {
                Toast.makeText(this, "Notifications disabled. You might miss important campus updates.", Toast.LENGTH_LONG).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().reference

        if (auth.currentUser == null) {
            navigateToLogin()
            return
        }

        setupNavigation()
        setupBackNavigation()
        updateFCMToken()
        requestNotificationPermission()
        startNotificationListener()
        handleDeepLinkIntent(intent)

        if (savedInstanceState == null) {
            replaceFragment(AlertsFragment())
        }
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

    private fun setupNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_alerts -> {
                    replaceFragment(AlertsFragment())
                    true
                }
                R.id.navigation_news -> {
                    replaceFragment(NewsFragment())
                    true
                }
                R.id.navigation_notifications -> {
                    replaceFragment(NotificationFragment())
                    true
                }
                R.id.navigation_settings -> {
                    replaceFragment(SettingsFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun setupBackNavigation() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (binding.bottomNavigation.selectedItemId != R.id.navigation_alerts) {
                    binding.bottomNavigation.selectedItemId = R.id.navigation_alerts
                } else {
                    finish()
                }
            }
        })
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.nav_host_fragment, fragment)
            .commit()
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun updateFCMToken() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                auth.currentUser?.uid?.let { uid ->
                    database.child("users").child(uid).child("fcmToken").setValue(task.result)
                }
            }
        }
        FirebaseMessaging.getInstance().subscribeToTopic("all_students")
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
        globalNotifRef.addChildEventListener(globalNotifListener!!)
    }

    private fun stopNotificationListener() {
        val uid = auth.currentUser?.uid
        if (uid != null && userNotifListener != null) {
            database.child("users").child(uid).child("notifications").removeEventListener(userNotifListener!!)
            userNotifListener = null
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