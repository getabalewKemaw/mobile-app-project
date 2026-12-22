package com.example.collagealert.ui.screens
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.collagealert.ui.components.FloatingPillBottomNav
import com.example.collagealert.ui.theme.CollageAlertTheme
import com.example.collagealert.ui.theme.SlateBackground

@Composable
fun MainTabScreen(
    currentTabId: Int,
    onTabSelected: (Int) -> Unit,
    content: @Composable () -> Unit
) {
    CollageAlertTheme {
        Scaffold(
            containerColor = SlateBackground,
            contentWindowInsets = WindowInsets.safeDrawing,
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
