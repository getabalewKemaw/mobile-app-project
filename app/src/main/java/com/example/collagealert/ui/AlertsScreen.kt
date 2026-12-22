package com.example.collagealert.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.collagealert.AlertData
import com.example.collagealert.AlertType
import com.example.collagealert.Priority
import com.example.collagealert.R
import com.example.collagealert.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AlertsScreen(
    userName: String,
    unreadCount: Int,
    alertsList: List<AlertData>,
    onAlertClick: (AlertData) -> Unit,
    onAlertLongClick: (AlertData) -> Unit,
    onMarkLatestAsRead: () -> Unit,
    onShowStats: () -> Unit,
    onClearHistory: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<AlertType?>(null) }

    val currentDate = remember {
        SimpleDateFormat("EEEE, dd MMM", Locale.getDefault()).format(Date())
    }

    val filteredAlerts = remember(alertsList, searchQuery, selectedCategory) {
        alertsList.filter { alert ->
            val matchesQuery = searchQuery.isBlank() ||
                alert.title.contains(searchQuery, ignoreCase = true) ||
                alert.message.contains(searchQuery, ignoreCase = true)
            val matchesCategory = selectedCategory == null || alert.type == selectedCategory
            matchesQuery && matchesCategory
        }
    }

    CollageAlertTheme {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(SlateBackground),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // 1. Clean Editorial Header with 3D Student Avatar
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_student_avatar),
                            contentDescription = "Student Avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .border(2.dp, RoyalBlue.copy(alpha = 0.2f), CircleShape)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = currentDate.uppercase(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SlateMutedText,
                                letterSpacing = 0.6.sp
                            )
                            Text(
                                text = "Hey, $userName",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = SlatePrimaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Compact Unread Pill
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (unreadCount > 0) RoyalBlue else EmeraldBg,
                        modifier = Modifier.clickable { onShowStats() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (unreadCount > 0) Color(0xFF38BDF8) else EmeraldSuccess)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (unreadCount > 0) "$unreadCount New" else "Synced",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (unreadCount > 0) Color.White else EmeraldSuccess
                            )
                        }
                    }
                }
            }

            // 2. Hero Spotlight Card with 3D Megaphone Illustration
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(26.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, SlateBorder),
                    shadowElevation = 3.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(SoftIce, Color.White)
                                )
                            )
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = RoyalBlue.copy(alpha = 0.1f)
                            ) {
                                Text(
                                    text = "CAMPUS PULSE",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalBlue,
                                    letterSpacing = 0.8.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = if (unreadCount > 0) {
                                    "You have $unreadCount unread notice${if (unreadCount == 1) "" else "s"}"
                                } else {
                                    "All campus notices caught up"
                                },
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = SlatePrimaryText,
                                lineHeight = 22.sp
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (unreadCount > 0) RoyalBlue else EmeraldBg,
                                    modifier = Modifier.clickable(enabled = unreadCount > 0) {
                                        onMarkLatestAsRead()
                                    }
                                ) {
                                    Text(
                                        text = if (unreadCount > 0) "Mark Read" else "All Read ✓",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (unreadCount > 0) Color.White else EmeraldSuccess,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, SlateBorder),
                                    modifier = Modifier.clickable { onShowStats() }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = "Analytics",
                                            tint = RoyalBlue,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Stats",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = SlatePrimaryText
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, IceBlue),
                            modifier = Modifier.size(96.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_alerts_hero),
                                contentDescription = "Campus Alerts",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(6.dp)
                            )
                        }
                    }
                }
            }

            // 3. Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Search exams, seminars, notices...",
                            color = SlateMutedText,
                            fontSize = 14.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = RoyalBlue
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear search",
                                    tint = SlateMutedText
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = RoyalBlue,
                        unfocusedBorderColor = SlateBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                )
            }

            // 4. Category Filter Pills
            item {
                val categories = remember {
                    listOf(
                        CategoryFilterData("All", null, Icons.Default.Notifications),
                        CategoryFilterData("Exam", AlertType.EXAM, Icons.Default.Edit),
                        CategoryFilterData("Seminar", AlertType.SEMINAR, Icons.Default.DateRange),
                        CategoryFilterData("Holiday", AlertType.HOLIDAY, Icons.Default.CheckCircle),
                        CategoryFilterData("Notice", AlertType.NOTICE, Icons.Default.Notifications),
                        CategoryFilterData("Urgent", AlertType.URGENT, Icons.Default.Warning)
                    )
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { item ->
                        val isSelected = selectedCategory == item.type
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) SlatePrimaryText else Color.White,
                            border = BorderStroke(1.dp, if (isSelected) SlatePrimaryText else SlateBorder),
                            modifier = Modifier.clickable {
                                selectedCategory = if (isSelected && item.type != null) null else item.type
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label,
                                    tint = if (isSelected) Color(0xFF38BDF8) else RoyalBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = item.label,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSelected) Color.White else SlatePrimaryText
                                )
                            }
                        }
                    }
                }
            }

            // 5. Section Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Announcements",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlatePrimaryText
                    )
                    Text(
                        text = "${filteredAlerts.size} total",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = SlateMutedText
                    )
                }
            }

            // 6. Alert Feed or Empty State with 3D Illustration
            if (filteredAlerts.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_empty_alerts),
                                contentDescription = "No Announcements",
                                modifier = Modifier.size(140.dp)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "No announcements found",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = SlatePrimaryText
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Try adjusting your search or category filter.",
                                fontSize = 13.sp,
                                color = SlateSecondaryText
                            )
                        }
                    }
                }
            } else {
                items(filteredAlerts, key = { it.id }) { alert ->
                    AlertItemCard(
                        alert = alert,
                        onClick = { onAlertClick(alert) },
                        onLongClick = { onAlertLongClick(alert) },
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                    )
                }
            }

            // 7. Subtle Clear History Footer
            if (alertsList.isNotEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        TextButton(onClick = onClearHistory) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                tint = ErrorRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Clear Alert History",
                                color = ErrorRed,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class CategoryFilterData(
    val label: String,
    val type: AlertType?,
    val icon: ImageVector
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AlertItemCard(
    alert: AlertData,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryIcon = when (alert.type) {
        AlertType.EXAM -> Icons.Default.Edit
        AlertType.SEMINAR -> Icons.Default.DateRange
        AlertType.HOLIDAY -> Icons.Default.CheckCircle
        AlertType.URGENT -> Icons.Default.Warning
        else -> Icons.Default.Notifications
    }

    val (iconTint, iconBg) = when (alert.type) {
        AlertType.EXAM -> Color(0xFF2563EB) to Color(0xFFEFF6FF)
        AlertType.SEMINAR -> Color(0xFF7C3AED) to Color(0xFFF5F3FF)
        AlertType.HOLIDAY -> EmeraldSuccess to EmeraldBg
        AlertType.URGENT -> ErrorRed to ErrorBg
        else -> RoyalBlue to IceBlue
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        border = BorderStroke(
            width = 1.dp,
            color = if (!alert.isRead) RoyalBlue.copy(alpha = 0.28f) else SlateBorder
        ),
        shadowElevation = if (!alert.isRead) 2.dp else 0.5.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(iconBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = categoryIcon,
                            contentDescription = alert.typeLabel,
                            tint = iconTint,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = alert.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = SlatePrimaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${alert.typeLabel} • ${alert.formattedTime}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = SlateMutedText
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (alert.priority == Priority.HIGH) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ErrorBg
                        ) {
                            Text(
                                text = "HIGH",
                                color = ErrorRed,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (alert.isRead) SlateSurfaceVariant else RoyalBlue
                    ) {
                        Text(
                            text = if (alert.isRead) "READ" else "NEW",
                            color = if (alert.isRead) SlateMutedText else Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = alert.message,
                fontSize = 13.sp,
                color = SlateSecondaryText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 19.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AlertsScreenPreview() {
    AlertsScreen(
        userName = "Fasika Yonas",
        unreadCount = 3,
        alertsList = listOf(
            AlertData(
                title = "Midterm Exam Schedule",
                message = "Computer Science midterm exams start next Monday in Block 3.",
                type = AlertType.EXAM,
                priority = Priority.HIGH
            ),
            AlertData(
                title = "Campus Tech Seminar",
                message = "Join us at Hall A for the annual AI & Mobile Tech seminar.",
                type = AlertType.SEMINAR,
                priority = Priority.MEDIUM,
                isRead = true
            )
        ),
        onAlertClick = {},
        onAlertLongClick = {},
        onMarkLatestAsRead = {},
        onShowStats = {},
        onClearHistory = {}
    )
}
