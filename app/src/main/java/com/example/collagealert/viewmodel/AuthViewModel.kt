package com.example.collagealert.viewmodel

import com.example.collagealert.R
import com.example.collagealert.data.model.*
import com.example.collagealert.data.local.*
import com.example.collagealert.data.repository.*
import com.example.collagealert.viewmodel.*
import com.example.collagealert.notifications.*
import com.example.collagealert.worker.*
import com.example.collagealert.ui.fragments.*
import com.example.collagealert.ui.activities.*
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().getReference("users")

    private val _user = MutableLiveData<FirebaseUser?>()
    val user: LiveData<FirebaseUser?> = _user

    private val _userRole = MutableLiveData<String?>()
    val userRole: LiveData<String?> = _userRole

    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _updateSuccess = MutableLiveData<String?>()
    val updateSuccess: LiveData<String?> = _updateSuccess

    private val _needsEmailVerification = MutableLiveData<Boolean>()
    val needsEmailVerification: LiveData<Boolean> = _needsEmailVerification

    fun checkExistingSession() {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            _userRole.value = null
            _isLoading.value = false
            return
        }
        if (!currentUser.isEmailVerified) {
            _userRole.value = null
            _needsEmailVerification.value = true
            _isLoading.value = false
            return
        }
        _isLoading.value = true
        _user.value = currentUser
        verifyActiveAndFetchRole(currentUser.uid)
    }

    fun login(email: String, password: String) {
        _isLoading.value = true
        _error.value = null
        _needsEmailVerification.value = false

        viewModelScope.launch {
            try {
                val cleanedEmail = email.trim()
                val result = auth.signInWithEmailAndPassword(cleanedEmail, password).await()
                val firebaseUser = result.user

                if (firebaseUser != null) {
                    val userEmail = firebaseUser.email?.lowercase()?.trim()
                    Log.d("AUTH", "Login â†’ email='$userEmail', isVerified=${firebaseUser.isEmailVerified}")

                    if (firebaseUser.isEmailVerified) {
                        _user.value = firebaseUser
                        delay(300)
                        verifyActiveAndFetchRole(firebaseUser.uid)
                    } else {
                        _needsEmailVerification.value = true
                        _error.value = "Please verify your email. Check your inbox and Spam folder."
                        _isLoading.value = false
                    }
                } else {
                    _error.value = "Login failed: No user returned"
                    _isLoading.value = false
                }
            } catch (e: FirebaseAuthException) {
                _error.value = when (e.errorCode) {
                    "ERROR_INVALID_CREDENTIAL", "ERROR_WRONG_PASSWORD", "ERROR_USER_NOT_FOUND" ->
                        "Invalid email or password."
                    "ERROR_INVALID_EMAIL" -> "Invalid email format."
                    "ERROR_TOO_MANY_REQUESTS" ->
                        "Too many failed attempts. Account temporarily locked. Try again later or reset your password."
                    "ERROR_USER_DISABLED" ->
                        "This account has been disabled. Contact support."
                    "ERROR_NETWORK_REQUEST_FAILED" ->
                        "No internet connection. Please check your network."
                    else -> "Login failed: ${e.message}"
                }
                _isLoading.value = false
            } catch (e: Exception) {
                _error.value = "Error: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    fun signUp(email: String, password: String, name: String, department: String = "ALL") {
        _isLoading.value = true
        _error.value = null
        _needsEmailVerification.value = false

        viewModelScope.launch {
            try {
                val cleanedEmail = email.trim()
                val result = auth.createUserWithEmailAndPassword(cleanedEmail, password).await()
                val firebaseUser = result.user ?: throw Exception("User creation failed")

                val resolvedDept = department.ifBlank { "ALL" }
                val userData = User(
                    uid = firebaseUser.uid,
                    email = cleanedEmail,
                    name = name,
                    role = "student",
                    department = resolvedDept,
                    isActive = true
                )
                database.child(firebaseUser.uid).setValue(userData).await()

                firebaseUser.sendEmailVerification().await()

                _needsEmailVerification.value = true
                _updateSuccess.value = "Account created! Verification email sent to $cleanedEmail. Check your Spam folder too."
            } catch (e: FirebaseAuthException) {
                _error.value = when (e.errorCode) {
                    "ERROR_EMAIL_ALREADY_IN_USE" -> "Email already in use."
                    "ERROR_WEAK_PASSWORD" -> "Password is too weak (min 6 characters)."
                    else -> "Sign up failed: ${e.message}"
                }
            } catch (e: Exception) {
                _error.value = "Sign up failed: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun resendVerificationEmail() {
        val currentUser = auth.currentUser ?: run {
            _error.value = "Please log in first, then tap Resend."
            return
        }
        if (currentUser.isEmailVerified) {
            _error.value = "Email is already verified. Please log in normally."
            return
        }
        _isLoading.value = true
        currentUser.sendEmailVerification()
            .addOnSuccessListener {
                _isLoading.value = false
                _updateSuccess.value = "âœ… Verification link resent to ${currentUser.email}. Check Inbox and Spam."
            }
            .addOnFailureListener { e ->
                _isLoading.value = false
                _error.value = "Failed to resend: ${e.message}"
            }
    }

    fun resetPassword(email: String) {
        if (email.isEmpty()) {
            _error.value = "Enter your email address first"
            return
        }
        _isLoading.value = true
        _error.value = null
        val cleanEmail = email.trim()
        Log.d("AUTH", "Sending password reset to: $cleanEmail")
        auth.sendPasswordResetEmail(cleanEmail)
            .addOnSuccessListener {
                _isLoading.value = false
                Log.d("AUTH", "âœ… Reset email sent to $cleanEmail")
                _updateSuccess.value = "âœ… Password reset email sent to $cleanEmail. Check Inbox and Spam."
            }
            .addOnFailureListener { e ->
                _isLoading.value = false
                Log.e("AUTH", "âŒ Reset failed: ${e.message}")
                _error.value = when {
                    e.message?.contains("no user record") == true ||
                    e.message?.contains("USER_NOT_FOUND") == true ->
                        "No account found with that email. Please register first."
                    else -> "Failed to send reset email: ${e.message}"
                }
            }
    }

    private fun verifyActiveAndFetchRole(uid: String) {
        database.child(uid).get()
            .addOnSuccessListener { snapshot ->
                val isActive = snapshot.child("isActive").getValue(Boolean::class.java) ?: true
                if (!isActive) {
                    auth.signOut()
                    _user.value = null
                    _userRole.value = null
                    _error.value = "Your account has been deactivated by an administrator."
                    _isLoading.value = false
                    return@addOnSuccessListener
                }
                val role = snapshot.child("role").getValue(String::class.java)
                _userRole.value = if (!role.isNullOrEmpty()) role else "student"
                _isLoading.value = false
            }
            .addOnFailureListener { e ->
                Log.e("AUTH", "Failed to fetch user profile: ${e.message}")
                _userRole.value = "student"
                _isLoading.value = false
            }
    }

    private fun fetchUserRole() {
        val currentUser = auth.currentUser
        val uid = currentUser?.uid
        if (uid == null) {
            _isLoading.value = false
            return
        }

        database.child(uid).child("role").get()
            .addOnSuccessListener { snapshot ->
                val role = snapshot.getValue(String::class.java)
                _userRole.value = if (!role.isNullOrEmpty()) role else "student"
                _isLoading.value = false
            }
            .addOnFailureListener { e ->
                Log.e("AUTH", "Failed to fetch role: ${e.message}")
                _userRole.value = "student"
                _isLoading.value = false
            }
    }

    fun updateUserName(newName: String) {
        val currentUser = auth.currentUser ?: run {
            _error.value = "Unauthorized: Session expired. Please log in again."
            return
        }
        val cleanName = newName.trim()
        if (cleanName.isEmpty()) {
            _error.value = "Username cannot be empty."
            return
        }
        _isLoading.value = true
        // Only update the display name field under the authenticated user's UID to prevent role/profile tampering
        database.child(currentUser.uid).child("name").setValue(cleanName)
            .addOnSuccessListener {
                _isLoading.value = false
                _updateSuccess.value = "Username updated successfully"
            }
            .addOnFailureListener { e ->
                _isLoading.value = false
                _error.value = "Failed to update username: ${e.message}"
            }
    }

    fun updatePassword(newPassword: String) {
        val currentUser = auth.currentUser ?: run {
            _error.value = "Unauthorized: Session expired. Please log in again."
            return
        }
        if (newPassword.length < 6) {
            _error.value = "New password must be at least 6 characters."
            return
        }
        _isLoading.value = true
        currentUser.updatePassword(newPassword)
            .addOnSuccessListener {
                _isLoading.value = false
                _updateSuccess.value = "Password updated successfully"
            }
            .addOnFailureListener { e ->
                _isLoading.value = false
                if (e is FirebaseAuthException && e.errorCode == "ERROR_REQUIRES_RECENT_LOGIN") {
                    _error.value = "Security timeout: Re-authentication required. Please log out and log in again."
                } else {
                    _error.value = "Failed to update password: ${e.message}"
                }
            }
    }

    fun logout() {
        auth.signOut()
        _user.value = null
        _userRole.value = null
        _needsEmailVerification.value = false
    }

    fun clearUserRole() {
        _userRole.value = null
    }

    fun clearError() { _error.value = null }
    fun clearUpdateSuccess() { _updateSuccess.value = null }
}
