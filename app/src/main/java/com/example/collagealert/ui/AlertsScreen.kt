package com.example.collagealert.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.collagealert.AlertData
import com.example.collagealert.AlertType
import com.example.collagealert.Priority
import com.example.collagealert.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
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
    var selectedPriority by remember { mutableStateOf<Priority?>(null) }

    val currentDate = remember {
        val sdf = SimpleDateFormat("EEEE, dd MMM", Locale.getDefault())
        sdf.format(Date())
    }

    val filteredAlerts = remember(alertsList, searchQuery, selectedCategory, selectedPriority) {
        alertsList.filter { alert ->
            val matchesQuery = searchQuery.isBlank() ||
                    alert.title.contains(searchQuery, ignoreCase = true) ||
                    alert.message.contains(searchQuery, ignoreCase = true)
            val matchesCategory = selectedCategory == null || alert.type == selectedCategory
            val matchesPriority = selectedPriority == null || alert.priority == selectedPriority
            matchesQuery && matchesCategory && matchesPriority
        }
    }

    CollageAlertTheme {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Top Hero Banner Section
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.linearGradient(
                                colors = listOf(RoyalBlue, NavyBlue)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomStart),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.2f))
                                    .border(1.5.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountCircle,
                                    contentDescription = "Avatar",
                                    tint = Color.White,
                                    modifier = Modifier.size(36.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column {
                                Text(
                                    text = "Welcome back,",
                                    fontSize = 13.sp,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Text(
                                    text = userName,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                                Text(
                                    text = currentDate,
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }

                        // Unread Count Badge Card
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .width(90.dp)
                                .height(64.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = unreadCount.toString(),
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoyalBlue
                                )
                                Text(
                                    text = "UNREAD",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SlateSecondaryText
                                )
                            }
                        }
                    }
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(text = "Search announcements...", color = Color(0xFF94A3B8), fontSize = 14.sp) },
                    leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = RoyalBlue) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = RoyalBlue,
                        unfocusedBorderColor = Color(0xFFCBD5E1)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                )
            }

            // Category Chips Row
            item {
                Column(modifier = Modifier.padding(top = 4.dp)) {
                    Text(
                        text = "Explore Categories",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlatePrimaryText,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val categories = listOf(
                            CategoryFilterData("Exam", AlertType.EXAM, Icons.Default.Edit),
                            CategoryFilterData("Seminar", AlertType.SEMINAR, Icons.Default.DateRange),
                            CategoryFilterData("Holiday", AlertType.HOLIDAY, Icons.Default.CheckCircle),
                            CategoryFilterData("Notice", AlertType.NOTICE, Icons.Default.Notifications),
                            CategoryFilterData("Urgent", AlertType.URGENT, Icons.Default.Warning)
                        )

                        items(categories) { item ->
                            val isSelected = selectedCategory == item.type
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedCategory = if (isSelected) null else item.type
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.label,
                                        tint = if (isSelected) Color.White else RoyalBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                label = { Text(item.label, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RoyalBlue,
                                    selectedLabelColor = Color.White,
                                    containerColor = Color.White,
                                    labelColor = SlatePrimaryText
                                ),
                                shape = RoundedCornerShape(16.dp)
                            )
                        }
                    }
                }
            }

            // Recent Activity Section Title
            item {
                Text(
                    text = "Recent Activity",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = SlatePrimaryText,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
                )
            }

            // Alert Feed List
            if (filteredAlerts.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No announcements found",
                            color = SlateSecondaryText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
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

            // Quick Actions Footer
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onMarkLatestAsRead() },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5)),
                        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color(0xFF10B981), Color(0xFF10B981))))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "✓ Mark Latest as Read",
                                color = Color(0xFF047857),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onShowStats,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Text(text = "View detailed analytics", color = RoyalBlue, fontWeight = FontWeight.Bold)
                    }

                    TextButton(
                        onClick = onClearHistory,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Clear History", color = ErrorRed, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

private data class CategoryFilterData(
    val label: String,
    val type: AlertType,
    val icon: ImageVector
)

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

    val iconColor = when (alert.type) {
        AlertType.EXAM -> Color(0xFF2563EB)
        AlertType.SEMINAR -> Color(0xFF8B5CF6)
        AlertType.HOLIDAY -> Color(0xFF10B981)
        AlertType.URGENT -> Color(0xFFEF4444)
        else -> RoyalBlue
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color(0x121E3A8A), Color(0x121E3A8A))))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(IceBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = categoryIcon,
                            contentDescription = alert.typeLabel,
                            tint = iconColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = alert.title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = SlatePrimaryText
                        )
                        Text(
                            text = alert.formattedTime,
                            fontSize = 12.sp,
                            color = SlateSecondaryText
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Read/Unread Badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (alert.isRead) Color(0xFF94A3B8) else RoyalBlue
                ) {
                    Text(
                        text = if (alert.isRead) "READ" else "NEW",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = alert.message,
                fontSize = 14.sp,
                color = SlateSecondaryText,
                maxLines = 2,
                lineHeight = 20.sp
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
            AlertData(title = "Midterm Exam Schedule", message = "Computer Science midterm exams start next Monday in Block 3.", type = AlertType.EXAM, priority = Priority.HIGH),
            AlertData(title = "Campus Tech Seminar", message = "Join us at Hall A for the annual AI & Mobile Tech seminar.", type = AlertType.SEMINAR, priority = Priority.MEDIUM, isRead = true)
        ),
        onAlertClick = {},
        onAlertLongClick = {},
        onMarkLatestAsRead = {},
        onShowStats = {},
        onClearHistory = {}
    )
}
