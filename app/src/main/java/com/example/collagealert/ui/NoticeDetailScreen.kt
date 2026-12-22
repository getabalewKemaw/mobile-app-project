package com.example.collagealert.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.collagealert.AlertData
import com.example.collagealert.AlertType
import com.example.collagealert.Priority
import com.example.collagealert.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoticeDetailScreen(
    alert: AlertData,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current

    val categoryIcon = when (alert.type) {
        AlertType.EXAM -> Icons.Default.Edit
        AlertType.SEMINAR -> Icons.Default.DateRange
        AlertType.HOLIDAY -> Icons.Default.CheckCircle
        AlertType.URGENT -> Icons.Default.Warning
        else -> Icons.Default.Notifications
    }

    val iconColor = when (alert.type) {
        AlertType.EXAM -> Color(0xFF2563EB)
        AlertType.SEMINAR -> Color(0xFF8B5CF6)
        AlertType.HOLIDAY -> Color(0xFF10B981)
        AlertType.URGENT -> Color(0xFFEF4444)
        else -> RoyalBlue
    }

    CollageAlertTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(text = "Announcement Details", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = RoyalBlue)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Main Notice Detail Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color(0x121E3A8A), Color(0x121E3A8A))))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(IceBlue),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = categoryIcon,
                                        contentDescription = alert.typeLabel,
                                        tint = iconColor,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = IceBlue
                                    ) {
                                        Text(
                                            text = alert.typeLabel.uppercase(),
                                            color = RoyalBlue,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }

                            // Priority Tag
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = when (alert.priority) {
                                    Priority.HIGH -> Color(0xFFFEF2F2)
                                    Priority.MEDIUM -> Color(0xFFFFFBEB)
                                    Priority.LOW -> Color(0xFFECFDF5)
                                    else -> IceBlue
                                }
                            ) {
                                Text(
                                    text = alert.priorityLabel,
                                    color = when (alert.priority) {
                                        Priority.HIGH -> Color(0xFFEF4444)
                                        Priority.MEDIUM -> Color(0xFFD97706)
                                        Priority.LOW -> Color(0xFF10B981)
                                        else -> RoyalBlue
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = alert.title,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = SlatePrimaryText,
                            lineHeight = 28.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = alert.formattedTime,
                            fontSize = 12.sp,
                            color = SlateSecondaryText
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 16.dp),
                            color = Color(0x10000000)
                        )

                        Text(
                            text = alert.message,
                            fontSize = 15.sp,
                            color = SlatePrimaryText,
                            lineHeight = 24.sp
                        )

                        if (alert.targetDepartment.isNotBlank() && !alert.targetDepartment.equals("ALL", ignoreCase = true)) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = IceBlue
                            ) {
                                Text(
                                    text = "Target Department: ${alert.targetDepartment}",
                                    color = RoyalBlue,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Attachment Button
                if (alert.attachmentUrl.isNotBlank()) {
                    Button(
                        onClick = {
                            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(alert.attachmentUrl))
                            context.startActivity(browserIntent)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                    ) {
                        Text(text = "View Attachment (PDF / Link)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }

                // Share Action Button
                OutlinedButton(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, alert.title)
                            putExtra(Intent.EXTRA_TEXT, "${alert.title}\n\n${alert.message}\n\nShared via College Alert")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Notice via"))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = "Share", tint = RoyalBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Share Announcement", color = RoyalBlue, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    }
}
