package com.example.collagealert.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.collagealert.Comment
import com.example.collagealert.RealtimeAlert
import com.example.collagealert.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsScreen(
    newsList: List<RealtimeAlert>,
    currentUserId: String,
    onLikeClick: (RealtimeAlert) -> Unit,
    onDislikeClick: (RealtimeAlert) -> Unit,
    onCommentClick: (RealtimeAlert) -> Unit,
    onShareClick: (RealtimeAlert) -> Unit,
    onDeleteClick: (RealtimeAlert) -> Unit
) {
    CollageAlertTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Header Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Text(
                    text = "Campus Feed",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = SlatePrimaryText,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = "Discover what's happening on campus today",
                    fontSize = 14.sp,
                    color = SlateSecondaryText
                )
            }

            if (newsList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No campus news posts yet ✨",
                        color = SlateSecondaryText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(newsList, key = { it.id }) { news ->
                        NewsItemCard(
                            news = news,
                            currentUserId = currentUserId,
                            onLikeClick = { onLikeClick(news) },
                            onDislikeClick = { onDislikeClick(news) },
                            onCommentClick = { onCommentClick(news) },
                            onShareClick = { onShareClick(news) },
                            onDeleteClick = { onDeleteClick(news) },
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NewsItemCard(
    news: RealtimeAlert,
    currentUserId: String,
    onLikeClick: () -> Unit,
    onDislikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLiked = news.likes.containsKey(currentUserId)
    val isDisliked = news.dislikes.containsKey(currentUserId)
    val isAuthor = news.createdBy == currentUserId

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Color(0x121E3A8A), Color(0x121E3A8A))))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Top Row: Author & Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(IceBlue)
                            .border(1.dp, RoyalBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = null,
                            tint = RoyalBlue,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = if (news.createdByName.isNotBlank()) news.createdByName else "Student",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = SlatePrimaryText
                        )
                        val formattedDate = remember(news.timestamp) {
                            val sdf = java.text.SimpleDateFormat("MMM dd, yyyy - hh:mm a", java.util.Locale.getDefault())
                            sdf.format(java.util.Date(news.timestamp))
                        }
                        Text(
                            text = formattedDate,
                            fontSize = 11.sp,
                            color = SlateSecondaryText
                        )
                    }
                }

                if (isAuthor) {
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = ErrorRed,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = news.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = SlatePrimaryText,
                lineHeight = 24.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = news.message,
                fontSize = 14.sp,
                color = SlateSecondaryText,
                lineHeight = 20.sp
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 14.dp),
                color = Color(0x10000000)
            )

            // Bottom Action Row: Like, Comment, Share
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Like
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onLikeClick() }
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ThumbUp,
                            contentDescription = "Like",
                            tint = if (isLiked) RoyalBlue else SlateSecondaryText,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = news.likes.size.toString(),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isLiked) RoyalBlue else SlateSecondaryText
                        )
                    }

                    // Comment
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onCommentClick() }
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Comment",
                            tint = RoyalBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (news.comments.isNotEmpty()) news.comments.size.toString() else "Comment",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = SlateSecondaryText
                        )
                    }
                }

                // Share Button
                IconButton(onClick = onShareClick) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share",
                        tint = RoyalBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NewsScreenPreview() {
    NewsScreen(
        newsList = listOf(
            RealtimeAlert(title = "Campus Coding Hackathon", message = "Join us this Friday at the IT Block for the 2026 Hackathon!", createdByName = "Fasika Yonas")
        ),
        currentUserId = "user1",
        onLikeClick = {},
        onDislikeClick = {},
        onCommentClick = {},
        onShareClick = {},
        onDeleteClick = {}
    )
}
