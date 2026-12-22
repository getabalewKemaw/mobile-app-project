package com.example.collagealert.utils

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

object FirebaseUserUtils {

    fun fetchDisplayName(
        auth: FirebaseAuth = FirebaseAuth.getInstance(),
        onResult: (String) -> Unit
    ) {
        val currentUser = auth.currentUser ?: return
        FirebaseDatabase.getInstance().reference
            .child("users")
            .child(currentUser.uid)
            .child("name")
            .get()
            .addOnSuccessListener { snapshot ->
                val name = snapshot.getValue(String::class.java)
                if (!name.isNullOrBlank()) {
                    onResult(name)
                } else {
                    currentUser.email?.let { email ->
                        onResult(email.substringBefore("@").replaceFirstChar { it.uppercase() })
                    }
                }
            }
    }
}
