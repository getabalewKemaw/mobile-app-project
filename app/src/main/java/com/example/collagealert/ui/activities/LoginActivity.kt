package com.example.collagealert.ui.activities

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
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.lifecycle.ViewModelProvider
import com.example.collagealert.ui.auth.LoginScreen
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : ComponentActivity() {

    private lateinit var authViewModel: AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        authViewModel = ViewModelProvider(this)[AuthViewModel::class.java]

        setupObservers()

        authViewModel.checkExistingSession()

        setContent {
            val isLoading by authViewModel.isLoading.observeAsState(false)
            val errorMsg by authViewModel.error.observeAsState(null)

            LoginScreen(
                onLoginClick = { email, password ->
                    authViewModel.login(email, password)
                },
                onForgotPasswordClick = {
                    startActivity(Intent(this, ForgotPasswordActivity::class.java))
                },
                onSignUpClick = {
                    startActivity(Intent(this, SignUpActivity::class.java))
                },
                isLoading = isLoading,
                errorMessage = errorMsg
            )
        }
    }

    private fun setupObservers() {
        authViewModel.userRole.observe(this) { role ->
            if (!role.isNullOrEmpty() && FirebaseAuth.getInstance().currentUser != null) {
                authViewModel.clearUserRole()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
        }
    }
}
