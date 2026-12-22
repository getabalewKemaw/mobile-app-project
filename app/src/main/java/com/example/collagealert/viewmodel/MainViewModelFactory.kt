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
import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class MainViewModelFactory(
    private val application: Application,
    private val alertRepository: AlertRepository,
    private val reminderRepository: ReminderRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(application, alertRepository, reminderRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}