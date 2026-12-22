package com.example.collagealert.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.collagealert.R
import com.example.collagealert.ui.theme.CollageAlertTheme
import com.example.collagealert.ui.theme.SlateMutedText
import com.example.collagealert.ui.theme.SlatePrimaryText

data class NavItemData(
    val id: Int,
    val title: String,
    val icon: ImageVector,
    val hasBadge: Boolean = false
)

@Composable
fun FloatingPillBottomNav(
    selectedItemId: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = remember {
        listOf(
            NavItemData(R.id.navigation_alerts, "Alerts", Icons.Default.Home),
            NavItemData(R.id.navigation_news, "Campus", Icons.Default.Star),
            NavItemData(R.id.navigation_notifications, "Activity", Icons.Default.Notifications, hasBadge = true),
            NavItemData(R.id.navigation_settings, "Profile", Icons.Default.Person)
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp),
            shape = RoundedCornerShape(33.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Color(0x161E3A8A)),
            shadowElevation = 14.dp,
            tonalElevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val isSelected = item.id == selectedItemId
                    val pillBg by animateColorAsState(
                        targetValue = if (isSelected) SlatePrimaryText else Color.Transparent,
                        animationSpec = tween(220),
                        label = "pillBg"
                    )
                    val iconTint by animateColorAsState(
                        targetValue = if (isSelected) Color(0xFF38BDF8) else SlateMutedText,
                        animationSpec = tween(220),
                        label = "iconTint"
                    )

                    Box(
                        modifier = Modifier
                            .height(50.dp)
                            .animateContentSize(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )
                            .clip(RoundedCornerShape(25.dp))
                            .background(pillBg)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onItemSelected(item.id) }
                            .padding(horizontal = if (isSelected) 18.dp else 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    tint = iconTint,
                                    modifier = Modifier.size(22.dp)
                                )
                                if (item.hasBadge && !isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .offset(x = 2.dp, y = (-2).dp)
                                            .size(9.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFEF4444))
                                            .border(1.5.dp, Color.White, CircleShape)
                                    )
                                }
                            }
                            if (isSelected) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = item.title,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FloatingPillBottomNavPreview() {
    CollageAlertTheme {
        FloatingPillBottomNav(
            selectedItemId = R.id.navigation_alerts,
            onItemSelected = {}
        )
    }
}
