package com.example.collagealert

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
import com.example.collagealert.ui.NewsScreen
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
                    onCommentClick = { notice -> showCommentsDialog(notice) },
                    onShareClick = { notice -> handleShare(notice) },
                    onDeleteClick = { notice -> showDeleteConfirmation(notice) }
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

    private fun showDeleteConfirmation(notice: RealtimeAlert) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete News")
            .setMessage("Are you sure you want to delete this news post?")
            .setPositiveButton("Delete") { _, _ ->
                database.child(notice.id).removeValue()
            }
            .setNegativeButton("Cancel", null)
            .show()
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

    private fun showCommentsDialog(notice: RealtimeAlert) {
        val input = EditText(requireContext())
        input.hint = "Type your comment..."

        val container = LinearLayout(requireContext())
        container.orientation = LinearLayout.VERTICAL
        val params = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(60, 20, 60, 0)
        input.layoutParams = params
        container.addView(input)

        val commentsCount = notice.comments.size
        AlertDialog.Builder(requireContext())
            .setTitle("Comments ($commentsCount)")
            .setView(container)
            .setPositiveButton("Post Comment") { _, _ ->
                val text = input.text.toString().trim()
                if (text.isNotEmpty()) {
                    postComment(notice, text)
                }
            }
            .setNegativeButton("Close", null)
            .show()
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
