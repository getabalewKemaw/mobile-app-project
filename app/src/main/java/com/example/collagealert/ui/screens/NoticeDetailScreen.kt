package com.example.collagealert.ui.screens
import android.content.Intent
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.collagealert.data.model.AlertData
import com.example.collagealert.data.model.AlertType
import com.example.collagealert.data.model.Priority
import com.example.collagealert.ui.components.PrimaryPillButton
import com.example.collagealert.ui.theme.*
import com.example.collagealert.ui.utils.getAlertCategoryStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoticeDetailScreen(
    alert: AlertData,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current

    val categoryStyle = getAlertCategoryStyle(alert.type)
    val categoryIcon = categoryStyle.icon
    val iconTint = categoryStyle.tint
    val iconBg = categoryStyle.background

    CollageAlertTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Announcement",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = SlatePrimaryText
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = RoyalBlue
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SlateBackground)
                )
            },
            containerColor = SlateBackground
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, SlateBorder),
                    shadowElevation = 2.dp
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
                                        .clip(RoundedCornerShape(15.dp))
                                        .background(iconBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = categoryIcon,
                                        contentDescription = alert.typeLabel,
                                        tint = iconTint,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = iconBg
                                ) {
                                    Text(
                                        text = alert.typeLabel.uppercase(),
                                        color = iconTint,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = when (alert.priority) {
                                    Priority.HIGH -> ErrorBg
                                    Priority.MEDIUM -> AmberBg
                                    Priority.LOW -> EmeraldBg
                                    else -> IceBlue
                                }
                            ) {
                                Text(
                                    text = alert.priorityLabel,
                                    color = when (alert.priority) {
                                        Priority.HIGH -> ErrorRed
                                        Priority.MEDIUM -> AmberWarning
                                        Priority.LOW -> EmeraldSuccess
                                        else -> RoyalBlue
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = alert.title,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SlatePrimaryText,
                            lineHeight = 28.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = alert.formattedTime,
                            fontSize = 12.sp,
                            color = SlateMutedText,
                            fontWeight = FontWeight.Medium
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 16.dp),
                            color = SlateBorder
                        )

                        Text(
                            text = alert.message,
                            fontSize = 15.sp,
                            color = SlateSecondaryText,
                            lineHeight = 24.sp
                        )

                        if (alert.targetDepartment.isNotBlank() && !alert.targetDepartment.equals("ALL", ignoreCase = true)) {
                            Spacer(modifier = Modifier.height(18.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = IceBlue
                            ) {
                                Text(
                                    text = "Department: ${alert.targetDepartment}",
                                    color = RoyalBlue,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                if (alert.attachmentUrl.isNotBlank()) {
                    var showDocPreview by remember { mutableStateOf(true) }
                    val isPdf = alert.attachmentUrl.contains(".pdf", ignoreCase = true)
                    val renderUrl = remember(alert.attachmentUrl) {
                        if (isPdf) {
                            "https://docs.google.com/gview?embedded=true&url=${Uri.encode(alert.attachmentUrl)}"
                        } else {
                            alert.attachmentUrl
                        }
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isPdf) "Attached Document (PDF)" else "Attached Link Preview",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SlatePrimaryText
                                )
                                TextButton(onClick = { showDocPreview = !showDocPreview }) {
                                    Text(
                                        text = if (showDocPreview) "Hide" else "Show",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = RoyalBlue
                                    )
                                }
                            }

                            if (showDocPreview) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(380.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(SlateBackground)
                                ) {
                                    AndroidView(
                                        factory = { ctx ->
                                            WebView(ctx).apply {
                                                settings.javaScriptEnabled = true
                                                settings.domStorageEnabled = true
                                                settings.builtInZoomControls = true
                                                settings.displayZoomControls = false
                                                webViewClient = WebViewClient()
                                                loadUrl(renderUrl)
                                            }
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            PrimaryPillButton(
                                text = "Open in External Browser",
                                onClick = {
                                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(alert.attachmentUrl))
                                    context.startActivity(browserIntent)
                                },
                                height = 48.dp
                            )
                        }
                    }
                }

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
                        .height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, SlateBorder),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share",
                        tint = RoyalBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Share Announcement",
                        color = SlatePrimaryText,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}
