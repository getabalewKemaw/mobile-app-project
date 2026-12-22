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
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.lifecycle.ViewModelProvider
import com.example.collagealert.ui.auth.SignUpScreen

class SignUpActivity : ComponentActivity() {

    private lateinit var authViewModel: AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        authViewModel = ViewModelProvider(this)[AuthViewModel::class.java]

        setContent {
            val isLoading by authViewModel.isLoading.observeAsState(false)
            val errorMsg by authViewModel.error.observeAsState(null)
            val successMsg by authViewModel.updateSuccess.observeAsState(null)

            LaunchedEffect(successMsg) {
                if (!successMsg.isNullOrBlank()) {
                    Toast.makeText(this@SignUpActivity, successMsg, Toast.LENGTH_LONG).show()
                    authViewModel.clearUpdateSuccess()
                    startActivity(Intent(this@SignUpActivity, LoginActivity::class.java))
                    finish()
                }
            }

            SignUpScreen(
                onSignUpClick = { email, password, name, department ->
                    authViewModel.signUp(email, password, name, department)
                },
                onLoginClick = {
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                },
                isLoading = isLoading,
                errorMessage = errorMsg
            )
        }
    }
}
