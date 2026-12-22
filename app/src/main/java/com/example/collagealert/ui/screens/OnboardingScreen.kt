package com.example.collagealert.ui.screens
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.collagealert.R
import com.example.collagealert.ui.theme.*

data class OnboardingStepData(
    @DrawableRes val imageResId: Int,
    val title: String,
    val description: String,
    val isPrimaryTitle: Boolean = false
)

val onboardingStepsList = listOf(
    OnboardingStepData(
        imageResId = R.drawable.img_01_graduation_bell,
        title = "College Alert",
        description = "Stay Informed. Stay Connected.",
        isPrimaryTitle = true
    ),
    OnboardingStepData(
        imageResId = R.drawable.img_02_student_with_phone,
        title = "Get Instant College Updates",
        description = "News, announcements, and events â€” all in one place."
    ),
    OnboardingStepData(
        imageResId = R.drawable.img_03_calendar_and_clock,
        title = "Never Miss Important Events",
        description = "Stay updated on exams, events and more."
    ),
    OnboardingStepData(
        imageResId = R.drawable.img_04_chat_messages,
        title = "Engage with Your Community",
        description = "Comment, react and be part of the college life."
    )
)

@Composable
fun OnboardingScreen(
    onFinishOnboarding: () -> Unit
) {
    var currentStepIndex by remember { mutableStateOf(0) }
    val step = onboardingStepsList[currentStepIndex]
    val isLastStep = currentStepIndex == onboardingStepsList.size - 1

    CollageAlertTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF0F7FF))
        ) {
            // Background Image Overlay (luanch_firststeps_andauth)
            Image(
                painter = painterResource(id = R.drawable.luanch_firststeps_andauth),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.85f)
            )

            // Foreground Content Layout
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Bar: Skip Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isLastStep) {
                        TextButton(onClick = onFinishOnboarding) {
                            Text(
                                text = "Skip",
                                color = SlateSecondaryText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.height(48.dp))
                    }
                }

                // Center Content: 3D Graphic Image + Title & Subtitle
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(id = step.imageResId),
                        contentDescription = step.title,
                        modifier = Modifier.size(260.dp)
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        text = step.title,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        textAlign = TextAlign.Center,
                        color = if (step.isPrimaryTitle) RoyalBlue else SlatePrimaryText,
                        letterSpacing = (-0.5).sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = step.description,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        color = SlateSecondaryText,
                        lineHeight = 22.sp
                    )
                }

                // Bottom Controls Area
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    // 4 Page Indicator Dots
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 28.dp)
                    ) {
                        onboardingStepsList.forEachIndexed { index, _ ->
                            val isActive = index == currentStepIndex
                            Box(
                                modifier = Modifier
                                    .padding(end = 6.dp)
                                    .height(8.dp)
                                    .width(if (isActive) 24.dp else 8.dp)
                                    .clip(CircleShape)
                                    .background(if (isActive) RoyalBlue else Color(0xFF94A3B8))
                            )
                        }
                    }

                    // Action Pill Button
                    Button(
                        onClick = {
                            if (isLastStep) {
                                onFinishOnboarding()
                            } else {
                                currentStepIndex++
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(62.dp),
                        shape = RoundedCornerShape(31.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                    ) {
                        Text(
                            text = if (isLastStep) "Get Started âž”" else "Next âž”",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OnboardingScreenPreview() {
    OnboardingScreen(onFinishOnboarding = {})
}
