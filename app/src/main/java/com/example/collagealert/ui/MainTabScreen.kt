package com.example.collagealert.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.collagealert.R
import com.example.collagealert.ui.components.FloatingPillBottomNav
import com.example.collagealert.ui.theme.CollageAlertTheme

@Composable
fun MainTabScreen(
    currentTabId: Int,
    onTabSelected: (Int) -> Unit,
    content: @Composable () -> Unit
) {
    CollageAlertTheme {
        Scaffold(
            containerColor = Color(0xFFF8FAFC),
            bottomBar = {
                FloatingPillBottomNav(
                    selectedItemId = currentTabId,
                    onItemSelected = onTabSelected
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                content()
            }
        }
    }
}
