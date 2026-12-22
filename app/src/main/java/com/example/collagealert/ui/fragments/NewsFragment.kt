package com.example.collagealert.ui.fragments

import com.example.collagealert.R
import com.example.collagealert.data.model.*
import com.example.collagealert.data.local.*
import com.example.collagealert.data.repository.*
import com.example.collagealert.viewmodel.*
import com.example.collagealert.notifications.*
import com.example.collagealert.worker.*
import com.example.collagealert.ui.fragments.*
import com.example.collagealert.ui.activities.*
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import com.example.collagealert.ui.screens.NewsScreen
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class NewsFragment : Fragment() {

    private lateinit var database: DatabaseReference
    private lateinit var auth: FirebaseAuth
    private var newsFeedListener: ValueEventListener? = null
    private val newsList = mutableStateListOf<RealtimeAlert>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().reference.child("news")

        fetchNews()

        return ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                NewsScreen(
                    newsList = newsList,
                    currentUserId = auth.currentUser?.uid ?: "",
                    onLikeClick = { notice -> handleLike(notice) },
                    onDislikeClick = { notice -> handleDislike(notice) },
                    onCommentClick = { },
                    onPostComment = { notice, text -> postComment(notice, text) },
                    onDeleteComment = { notice, commentId -> deleteComment(notice, commentId) },
                    onToggleCommentLike = { notice, commentId -> toggleCommentLike(notice, commentId) },
                    onPostReply = { notice, commentId, replyText -> postReply(notice, commentId, replyText) },
                    onDeleteReply = { notice, commentId, replyId -> deleteReply(notice, commentId, replyId) },
                    onShareClick = { notice -> handleShare(notice) },
                    onDeleteClick = { notice -> deleteNewsConfirmed(notice) }
                )
            }
        }
    }

    private fun fetchNews() {
        newsFeedListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<RealtimeAlert>()
                for (child in snapshot.children) {
                    try {
                        child.getValue(RealtimeAlert::class.java)?.let { alert ->
                            val id = alert.id.ifBlank { child.key ?: "" }
                            list.add(if (id != alert.id) alert.copy(id = id) else alert)
                        }
                    } catch (_: Exception) {}
                }
                newsList.clear()
                newsList.addAll(list.sortedByDescending { it.timestamp })
            }

            override fun onCancelled(error: DatabaseError) {}
        }
        database.addValueEventListener(newsFeedListener!!)
    }

    private fun deleteNewsConfirmed(notice: RealtimeAlert) {
        database.child(notice.id).removeValue()
    }

    private fun handleLike(notice: RealtimeAlert) {
        val uid = auth.currentUser?.uid ?: return
        val likeRef = database.child(notice.id).child("likes").child(uid)

        if (notice.likes.containsKey(uid)) {
            likeRef.removeValue()
        } else {
            likeRef.setValue(true)
            if (notice.dislikes.containsKey(uid)) {
                database.child(notice.id).child("dislikes").child(uid).removeValue()
            }
        }
    }

    private fun handleDislike(notice: RealtimeAlert) {
        val uid = auth.currentUser?.uid ?: return
        val dislikeRef = database.child(notice.id).child("dislikes").child(uid)

        if (notice.dislikes.containsKey(uid)) {
            dislikeRef.removeValue()
        } else {
            dislikeRef.setValue(true)
            if (notice.likes.containsKey(uid)) {
                database.child(notice.id).child("likes").child(uid).removeValue()
            }
        }
    }

    private fun postComment(notice: RealtimeAlert, text: String) {
        val user = auth.currentUser ?: return
        val commentId = database.child(notice.id).child("comments").push().key ?: return

        FirebaseDatabase.getInstance().reference.child("users").child(user.uid).child("name").get()
            .addOnSuccessListener { snapshot ->
                val userName = snapshot.getValue(String::class.java) ?: "Student"
                val comment = Comment(commentId, user.uid, userName, text, System.currentTimeMillis())
                database.child(notice.id).child("comments").child(commentId).setValue(comment)
            }
    }

    private fun deleteComment(notice: RealtimeAlert, commentId: String) {
        val uid = auth.currentUser?.uid ?: return
        val comment = notice.comments[commentId] ?: return
        if (comment.userId == uid) {
            database.child(notice.id).child("comments").child(commentId).removeValue()
        }
    }

    private fun toggleCommentLike(notice: RealtimeAlert, commentId: String) {
        val uid = auth.currentUser?.uid ?: return
        val comment = notice.comments[commentId] ?: return
        val likeRef = database.child(notice.id).child("comments").child(commentId).child("likes").child(uid)
        if (comment.likes.containsKey(uid)) {
            likeRef.removeValue()
        } else {
            likeRef.setValue(true)
        }
    }

    private fun postReply(notice: RealtimeAlert, commentId: String, replyText: String) {
        val user = auth.currentUser ?: return
        val replyId = database.child(notice.id).child("comments").child(commentId).child("replies").push().key ?: return
        FirebaseDatabase.getInstance().reference.child("users").child(user.uid).child("name").get()
            .addOnSuccessListener { snapshot ->
                val userName = snapshot.getValue(String::class.java) ?: "Student"
                val reply = CommentReply(replyId, user.uid, userName, replyText, System.currentTimeMillis())
                database.child(notice.id).child("comments").child(commentId).child("replies").child(replyId).setValue(reply)
            }
    }

    private fun deleteReply(notice: RealtimeAlert, commentId: String, replyId: String) {
        val uid = auth.currentUser?.uid ?: return
        val reply = notice.comments[commentId]?.replies?.get(replyId) ?: return
        if (reply.userId == uid) {
            database.child(notice.id).child("comments").child(commentId).child("replies").child(replyId).removeValue()
        }
    }

    private fun handleShare(notice: RealtimeAlert) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, notice.title)
            putExtra(Intent.EXTRA_TEXT, "${notice.title}\n\n${notice.message}\n\nPosted by: ${notice.createdByName}")
        }
        startActivity(Intent.createChooser(shareIntent, "Share News via"))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        newsFeedListener?.let {
            database.removeEventListener(it)
        }
    }
}
