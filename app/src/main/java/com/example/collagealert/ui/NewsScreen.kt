package com.example.collagealert.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.collagealert.R
import com.example.collagealert.RealtimeAlert
import com.example.collagealert.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
                .background(SlateBackground)
        ) {
            // Editorial Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Campus Feed",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SlatePrimaryText,
                        letterSpacing = (-0.5).sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Discover what's happening on campus",
                        fontSize = 13.sp,
                        color = SlateSecondaryText
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = IceBlue
                ) {
                    Text(
                        text = "${newsList.size} posts",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = RoyalBlue,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (newsList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 36.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_empty_news),
                                contentDescription = "No campus news",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(150.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "No campus news yet",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = SlatePrimaryText
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Stories, club updates, and campus highlights will appear here.",
                                fontSize = 13.sp,
                                color = SlateSecondaryText,
                                textAlign = TextAlign.Center,
                                lineHeight = 19.sp
                            )
                        }
                    }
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
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 7.dp)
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
    val authorName = if (news.createdByName.isNotBlank()) news.createdByName else "Student"
    val authorInitial = authorName.firstOrNull()?.uppercaseChar()?.toString() ?: "S"

    val formattedDate = remember(news.timestamp) {
        SimpleDateFormat("MMM dd • hh:mm a", Locale.getDefault()).format(Date(news.timestamp))
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        border = BorderStroke(1.dp, SlateBorder),
        shadowElevation = 1.5.dp
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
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
                            .border(1.dp, RoyalBlue.copy(alpha = 0.25f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = authorInitial,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RoyalBlue
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = authorName,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = SlatePrimaryText
                        )
                        Text(
                            text = formattedDate,
                            fontSize = 11.sp,
                            color = SlateMutedText,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                if (isAuthor) {
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete post",
                            tint = ErrorRed,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = news.title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = SlatePrimaryText,
                lineHeight = 23.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = news.message,
                fontSize = 14.sp,
                color = SlateSecondaryText,
                lineHeight = 21.sp
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 14.dp),
                color = SlateBorder
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Like Pill
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isLiked) IceBlue else SlateSurfaceVariant,
                        modifier = Modifier.clickable { onLikeClick() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.ThumbUp,
                                contentDescription = "Like",
                                tint = if (isLiked) RoyalBlue else SlateMutedText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = news.likes.size.toString(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isLiked) RoyalBlue else SlateSecondaryText
                            )
                        }
                    }

                    // Dislike Pill
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isDisliked) ErrorBg else SlateSurfaceVariant,
                        modifier = Modifier.clickable { onDislikeClick() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_dislike),
                                contentDescription = "Dislike",
                                tint = if (isDisliked) ErrorRed else SlateMutedText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = news.dislikes.size.toString(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDisliked) ErrorRed else SlateSecondaryText
                            )
                        }
                    }

                    // Comment Pill
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SlateSurfaceVariant,
                        modifier = Modifier.clickable { onCommentClick() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Comment",
                                tint = RoyalBlue,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (news.comments.isNotEmpty()) "${news.comments.size}" else "Comment",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SlateSecondaryText
                            )
                        }
                    }
                }

                // Share Pill
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SlateSurfaceVariant,
                    modifier = Modifier.clickable { onShareClick() }
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share",
                        tint = SlateSecondaryText,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                            .size(16.dp)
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
            RealtimeAlert(
                title = "Campus Coding Hackathon",
                message = "Join us this Friday at the IT Block for the 2026 Hackathon!",
                createdByName = "Fasika Yonas"
            )
        ),
        currentUserId = "user1",
        onLikeClick = {},
        onDislikeClick = {},
        onCommentClick = {},
        onShareClick = {},
        onDeleteClick = {}
    )
}
