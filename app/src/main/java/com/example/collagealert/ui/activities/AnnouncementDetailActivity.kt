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
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.collagealert.ui.screens.NoticeDetailScreen

class AnnouncementDetailActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val id = intent.getStringExtra(EXTRA_ID) ?: ""
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "No Title"
        val message = intent.getStringExtra(EXTRA_MESSAGE) ?: ""
        val typeStr = intent.getStringExtra(EXTRA_TYPE) ?: "GENERAL"
        val priorityStr = intent.getStringExtra(EXTRA_PRIORITY) ?: "NORMAL"
        val timestamp = intent.getLongExtra(EXTRA_TIMESTAMP, System.currentTimeMillis())
        val author = intent.getStringExtra(EXTRA_AUTHOR) ?: "System"
        val department = intent.getStringExtra(EXTRA_DEPARTMENT) ?: "ALL"
        val attachmentUrl = intent.getStringExtra(EXTRA_ATTACHMENT) ?: ""
        val isRead = intent.getBooleanExtra(EXTRA_IS_READ, false)

        val alertType = try { AlertType.valueOf(typeStr) } catch (e: Exception) { AlertType.GENERAL }
        val priority = try { Priority.valueOf(priorityStr) } catch (e: Exception) { Priority.NORMAL }

        val alertData = AlertData(
            id = id,
            title = title,
            message = message,
            type = alertType,
            priority = priority,
            timestamp = timestamp,
            isRead = isRead,
            createdBy = author,
            targetDepartment = department,
            attachmentUrl = attachmentUrl
        )

        setContent {
            NoticeDetailScreen(
                alert = alertData,
                onBackClick = { finish() }
            )
        }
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
