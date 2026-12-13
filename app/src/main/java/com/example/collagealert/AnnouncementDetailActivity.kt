package com.example.collagealert

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.collagealert.databinding.ActivityAnnouncementDetailBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AnnouncementDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAnnouncementDetailBinding
    private lateinit var auth: FirebaseAuth
    private var alertId: String = ""
    private var isRead: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAnnouncementDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        extractAndBindData()
    }

    private fun extractAndBindData() {
        alertId = intent.getStringExtra(EXTRA_ID) ?: ""
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "No Title"
        val message = intent.getStringExtra(EXTRA_MESSAGE) ?: ""
        val typeStr = intent.getStringExtra(EXTRA_TYPE) ?: "GENERAL"
        val priorityStr = intent.getStringExtra(EXTRA_PRIORITY) ?: "NORMAL"
        val timestamp = intent.getLongExtra(EXTRA_TIMESTAMP, System.currentTimeMillis())
        val author = intent.getStringExtra(EXTRA_AUTHOR) ?: "System"
        val department = intent.getStringExtra(EXTRA_DEPARTMENT) ?: "ALL"
        val attachmentUrl = intent.getStringExtra(EXTRA_ATTACHMENT) ?: ""
        isRead = intent.getBooleanExtra(EXTRA_IS_READ, false)

        val alertType = try { AlertType.valueOf(typeStr) } catch (e: Exception) { AlertType.GENERAL }
        val priority = try { Priority.valueOf(priorityStr) } catch (e: Exception) { Priority.NORMAL }

        val dummyAlertData = AlertData(type = alertType, priority = priority)

        binding.categoryBadge.text = "${dummyAlertData.typeEmoji} ${dummyAlertData.typeLabel.uppercase()}"
        binding.priorityBadge.text = dummyAlertData.priorityLabel.uppercase()
        binding.titleTextView.text = title
        binding.messageTextView.text = message
        binding.authorTextView.text = "👤 Author: $author"
        binding.departmentTextView.text = "🎓 Target Department: $department"

        val sdf = SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault())
        binding.dateTextView.text = "🕒 Posted: ${sdf.format(Date(timestamp))}"

        updateReadButtonState()

        if (attachmentUrl.isNotBlank()) {
            binding.attachmentCard.visibility = View.VISIBLE
            binding.attachmentUrlTextView.text = attachmentUrl
            binding.attachmentButton.setOnClickListener {
                openAttachment(attachmentUrl)
            }
            binding.attachmentCard.setOnClickListener {
                openAttachment(attachmentUrl)
            }
        } else {
            binding.attachmentCard.visibility = View.GONE
        }

        binding.markReadButton.setOnClickListener {
            toggleReadStatus()
        }

        binding.shareButton.setOnClickListener {
            shareNotice(title, message, author)
        }
    }

    private fun updateReadButtonState() {
        if (isRead) {
            binding.markReadButton.text = "Mark as Unread"
        } else {
            binding.markReadButton.text = "Mark as Read"
        }
    }

    private fun toggleReadStatus() {
        if (alertId.isBlank()) return
        val newReadState = !isRead
        isRead = newReadState
        updateReadButtonState()

        val uid = auth.currentUser?.uid
        val db = AppDatabase.getDatabase(applicationContext)
        val repo = AlertRepository(db.alertDao())

        lifecycleScope.launch(Dispatchers.IO) {
            repo.updateReadStatus(alertId, newReadState)
            if (!uid.isNullOrEmpty()) {
                FirebaseDatabase.getInstance().reference
                    .child("users")
                    .child(uid)
                    .child("read_alerts")
                    .child(alertId)
                    .setValue(newReadState)
            }
        }

        val statusText = if (newReadState) "Marked as read" else "Marked as unread"
        Toast.makeText(this, statusText, Toast.LENGTH_SHORT).show()
    }

    private fun openAttachment(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Could not open attachment link", Toast.LENGTH_SHORT).show()
        }
    }

    private fun shareNotice(title: String, message: String, author: String) {
        val shareText = "📌 $title\n\n$message\n\nPosted by: $author\nvia College Alert App"
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(Intent.createChooser(shareIntent, "Share Announcement via"))
    }

    companion object {
        private const val EXTRA_ID = "extra_alert_id"
        private const val EXTRA_TITLE = "extra_alert_title"
        private const val EXTRA_MESSAGE = "extra_alert_message"
        private const val EXTRA_TYPE = "extra_alert_type"
        private const val EXTRA_PRIORITY = "extra_alert_priority"
        private const val EXTRA_TIMESTAMP = "extra_alert_timestamp"
        private const val EXTRA_AUTHOR = "extra_alert_author"
        private const val EXTRA_DEPARTMENT = "extra_alert_department"
        private const val EXTRA_ATTACHMENT = "extra_alert_attachment"
        private const val EXTRA_IS_READ = "extra_alert_is_read"

        fun start(context: Context, alert: AlertData) {
            val intent = Intent(context, AnnouncementDetailActivity::class.java).apply {
                putExtra(EXTRA_ID, alert.id)
                putExtra(EXTRA_TITLE, alert.title)
                putExtra(EXTRA_MESSAGE, alert.message)
                putExtra(EXTRA_TYPE, alert.type.name)
                putExtra(EXTRA_PRIORITY, alert.priority.name)
                putExtra(EXTRA_TIMESTAMP, alert.timestamp)
                putExtra(EXTRA_AUTHOR, alert.createdBy)
                putExtra(EXTRA_DEPARTMENT, alert.targetDepartment)
                putExtra(EXTRA_ATTACHMENT, alert.attachmentUrl)
                putExtra(EXTRA_IS_READ, alert.isRead)
            }
            context.startActivity(intent)
        }
    }
}
