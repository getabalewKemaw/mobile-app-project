package com.example.collagealert.ui.screens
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.collagealert.data.model.Comment
import com.example.collagealert.data.model.CommentReply
import com.example.collagealert.R
import com.example.collagealert.data.model.RealtimeAlert
import com.example.collagealert.ui.components.ConfirmActionDialog
import com.example.collagealert.ui.components.EmptyStateCard
import com.example.collagealert.ui.components.ScreenHeaderRow
import com.example.collagealert.ui.theme.*
import com.example.collagealert.utils.DateTimeUtils

private sealed class DeleteTarget {
    data class Post(val news: RealtimeAlert) : DeleteTarget()
    data class CommentItem(val news: RealtimeAlert, val commentId: String) : DeleteTarget()
    data class ReplyItem(val news: RealtimeAlert, val commentId: String, val replyId: String) : DeleteTarget()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsScreen(
    newsList: List<RealtimeAlert>,
    currentUserId: String,
    onLikeClick: (RealtimeAlert) -> Unit,
    onDislikeClick: (RealtimeAlert) -> Unit,
    onCommentClick: (RealtimeAlert) -> Unit = {},
    onPostComment: (RealtimeAlert, String) -> Unit = { _, _ -> },
    onDeleteComment: (RealtimeAlert, String) -> Unit = { _, _ -> },
    onToggleCommentLike: (RealtimeAlert, String) -> Unit = { _, _ -> },
    onPostReply: (RealtimeAlert, String, String) -> Unit = { _, _, _ -> },
    onDeleteReply: (RealtimeAlert, String, String) -> Unit = { _, _, _ -> },
    onShareClick: (RealtimeAlert) -> Unit,
    onDeleteClick: (RealtimeAlert) -> Unit
) {
    var activeCommentNewsId by remember { mutableStateOf<String?>(null) }
    var deleteTarget by remember { mutableStateOf<DeleteTarget?>(null) }

    val activeCommentNews = remember(newsList, activeCommentNewsId) {
        newsList.find { it.id == activeCommentNewsId }
    }

    CollageAlertTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SlateBackground)
        ) {
            ScreenHeaderRow(
                title = "Campus Feed",
                subtitle = "Discover what's happening on campus",
                badgeText = "${newsList.size} posts"
            )

            if (newsList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyStateCard(
                        imageResId = R.drawable.img_empty_news,
                        title = "No campus news yet",
                        subtitle = "Stories, club updates, and campus highlights will appear here."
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
                            onCommentClick = {
                                activeCommentNewsId = news.id
                                onCommentClick(news)
                            },
                            onShareClick = { onShareClick(news) },
                            onDeleteClick = { deleteTarget = DeleteTarget.Post(news) },
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        // YouTube-style Comments Bottom Sheet
        if (activeCommentNews != null) {
            CommentsBottomSheet(
                news = activeCommentNews,
                currentUserId = currentUserId,
                onDismiss = { activeCommentNewsId = null },
                onPostComment = { text -> onPostComment(activeCommentNews, text) },
                onToggleCommentLike = { commentId -> onToggleCommentLike(activeCommentNews, commentId) },
                onPostReply = { commentId, replyText -> onPostReply(activeCommentNews, commentId, replyText) },
                onRequestDeleteComment = { commentId ->
                    deleteTarget = DeleteTarget.CommentItem(activeCommentNews, commentId)
                },
                onRequestDeleteReply = { commentId, replyId ->
                    deleteTarget = DeleteTarget.ReplyItem(activeCommentNews, commentId, replyId)
                }
            )
        }

        // Styled Confirmation Modal for Delete Actions
        deleteTarget?.let { target ->
            val (title, body) = when (target) {
                is DeleteTarget.Post -> "Delete Post?" to "This campus news post and all its comments will be permanently removed."
                is DeleteTarget.CommentItem -> "Delete Comment?" to "Your comment and its replies will be permanently removed."
                is DeleteTarget.ReplyItem -> "Delete Reply?" to "Your reply will be permanently removed."
            }
            ConfirmActionDialog(
                title = title,
                message = body,
                onConfirm = {
                    when (target) {
                        is DeleteTarget.Post -> onDeleteClick(target.news)
                        is DeleteTarget.CommentItem -> onDeleteComment(target.news, target.commentId)
                        is DeleteTarget.ReplyItem -> onDeleteReply(target.news, target.commentId, target.replyId)
                    }
                    deleteTarget = null
                },
                onDismiss = { deleteTarget = null }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CommentsBottomSheet(
    news: RealtimeAlert,
    currentUserId: String,
    onDismiss: () -> Unit,
    onPostComment: (String) -> Unit,
    onToggleCommentLike: (String) -> Unit,
    onPostReply: (String, String) -> Unit,
    onRequestDeleteComment: (String) -> Unit,
    onRequestDeleteReply: (String, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var commentText by remember { mutableStateOf("") }
    var replyingTo by remember { mutableStateOf<Comment?>(null) }

    val sortedComments = remember(news.comments) {
        news.comments.values.sortedByDescending { it.timestamp }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 320.dp, max = 600.dp)
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Sheet Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Comments (${sortedComments.size})",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SlatePrimaryText
                    )
                    Text(
                        text = news.title,
                        fontSize = 12.sp,
                        color = SlateMutedText,
                        maxLines = 1
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close comments",
                        tint = SlateSecondaryText
                    )
                }
            }

            HorizontalDivider(color = SlateBorder)

            // Comments List
            if (sortedComments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No comments yet. Start the conversation!",
                        fontSize = 14.sp,
                        color = SlateMutedText,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(sortedComments, key = { it.id }) { comment ->
                        YouTubeCommentItem(
                            comment = comment,
                            currentUserId = currentUserId,
                            onLikeClick = { onToggleCommentLike(comment.id) },
                            onReplyClick = { replyingTo = comment },
                            onDeleteClick = { onRequestDeleteComment(comment.id) },
                            onDeleteReplyClick = { replyId -> onRequestDeleteReply(comment.id, replyId) }
                        )
                    }
                }
            }

            HorizontalDivider(color = SlateBorder)

            // Replying-to Banner
            if (replyingTo != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SoftIce)
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Replying to ${replyingTo!!.userName}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = RoyalBlue
                    )
                    Text(
                        text = "Cancel",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateSecondaryText,
                        modifier = Modifier.clickable { replyingTo = null }
                    )
                }
            }

            // Sticky Input Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    placeholder = {
                        Text(
                            text = if (replyingTo != null) "Write a reply..." else "Add a comment...",
                            fontSize = 14.sp,
                            color = SlateMutedText
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SlateBackground,
                        unfocusedContainerColor = SlateBackground,
                        focusedBorderColor = RoyalBlue,
                        unfocusedBorderColor = SlateBorder
                    ),
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Surface(
                    shape = CircleShape,
                    color = if (commentText.isNotBlank()) RoyalBlue else SlateSurfaceVariant,
                    modifier = Modifier
                        .size(46.dp)
                        .clickable(enabled = commentText.isNotBlank()) {
                            val trimmed = commentText.trim()
                            if (trimmed.isNotEmpty()) {
                                if (replyingTo != null) {
                                    onPostReply(replyingTo!!.id, trimmed)
                                    replyingTo = null
                                } else {
                                    onPostComment(trimmed)
                                }
                                commentText = ""
                            }
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = if (commentText.isNotBlank()) Color.White else SlateMutedText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun YouTubeCommentItem(
    comment: Comment,
    currentUserId: String,
    onLikeClick: () -> Unit,
    onReplyClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onDeleteReplyClick: (String) -> Unit
) {
    val isLiked = comment.likes.containsKey(currentUserId)
    val isOwner = comment.userId == currentUserId
    val initial = comment.userName.firstOrNull()?.uppercaseChar()?.toString() ?: "S"
    val timeLabel = remember(comment.timestamp) {
        DateTimeUtils.formatShortDateTime(comment.timestamp)
    }
    val sortedReplies = remember(comment.replies) {
        comment.replies.values.sortedBy { it.timestamp }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(IceBlue),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initial,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalBlue
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = comment.userName.ifBlank { "Student" },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlatePrimaryText
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = timeLabel,
                        fontSize = 11.sp,
                        color = SlateMutedText
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = comment.text,
                    fontSize = 14.sp,
                    color = SlateSecondaryText,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Like, Reply, Author-Only Delete Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onLikeClick() }
                            .padding(vertical = 2.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ThumbUp,
                            contentDescription = "Like comment",
                            tint = if (isLiked) RoyalBlue else SlateMutedText,
                            modifier = Modifier.size(15.dp)
                        )
                        if (comment.likes.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = comment.likes.size.toString(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isLiked) RoyalBlue else SlateMutedText
                            )
                        }
                    }

                    Text(
                        text = "Reply",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SlateSecondaryText,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onReplyClick() }
                            .padding(vertical = 2.dp, horizontal = 4.dp)
                    )

                    if (isOwner) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete comment",
                            tint = ErrorRed,
                            modifier = Modifier
                                .size(16.dp)
                                .clickable { onDeleteClick() }
                        )
                    }
                }
            }
        }

        // Nested Replies Thread
        if (sortedReplies.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .padding(start = 46.dp, top = 10.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                sortedReplies.forEach { reply ->
                    ReplyItemRow(
                        reply = reply,
                        currentUserId = currentUserId,
                        onDeleteClick = { onDeleteReplyClick(reply.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ReplyItemRow(
    reply: CommentReply,
    currentUserId: String,
    onDeleteClick: () -> Unit
) {
    val isOwner = reply.userId == currentUserId
    val initial = reply.userName.firstOrNull()?.uppercaseChar()?.toString() ?: "S"
    val timeLabel = remember(reply.timestamp) {
        DateTimeUtils.formatShortDateTime(reply.timestamp)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SlateBackground)
            .padding(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(IceBlue),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initial,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = RoyalBlue
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = reply.userName.ifBlank { "Student" },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlatePrimaryText
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = timeLabel,
                        fontSize = 10.sp,
                        color = SlateMutedText
                    )
                }

                if (isOwner) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete reply",
                        tint = ErrorRed,
                        modifier = Modifier
                            .size(14.dp)
                            .clickable { onDeleteClick() }
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = reply.text,
                fontSize = 13.sp,
                color = SlateSecondaryText,
                lineHeight = 18.sp
            )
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
        DateTimeUtils.formatShortDateTime(news.timestamp)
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
        onShareClick = {},
        onDeleteClick = {}
    )
}
