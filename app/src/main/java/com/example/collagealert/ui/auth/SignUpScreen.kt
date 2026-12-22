package com.example.collagealert.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.collagealert.R
import com.example.collagealert.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(
    onSignUpClick: (String, String, String, String) -> Unit,
    onLoginClick: () -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null
) {
    val departmentOptions = remember {
        listOf(
            "Software Engineering",
            "Computer Science",
            "Information Technology",
            "Data Science",
            "Other"
        )
    }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var selectedDepartment by remember { mutableStateOf("") }
    var departmentExpanded by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var departmentError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }

    CollageAlertTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF0F7FF))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_auth_bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Create Account",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Black,
                        color = SlatePrimaryText,
                        textAlign = TextAlign.Center,
                        letterSpacing = (-0.5).sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Join College Alert student community",
                        fontSize = 14.sp,
                        color = SlateSecondaryText,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AuthTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            nameError = null
                        },
                        label = "Full Name",
                        placeholder = "John Doe",
                        leadingIcon = Icons.Default.Person,
                        errorMessage = nameError
                    )

                    AuthTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            emailError = null
                        },
                        label = "Student Email",
                        placeholder = "student@college.edu",
                        leadingIcon = Icons.Default.Email,
                        keyboardType = KeyboardType.Email,
                        errorMessage = emailError ?: (if (errorMessage?.contains("email", ignoreCase = true) == true) errorMessage else null)
                    )

                    // Department Dropdown
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Department",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SlatePrimaryText,
                            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
                        )
                        ExposedDropdownMenuBox(
                            expanded = departmentExpanded,
                            onExpandedChange = { departmentExpanded = !departmentExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedDepartment.ifEmpty { "Select your department" },
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Select Department",
                                        tint = RoyalBlue
                                    )
                                },
                                shape = RoundedCornerShape(18.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    focusedBorderColor = if (departmentError != null) ErrorRed else RoyalBlue,
                                    unfocusedBorderColor = if (departmentError != null) ErrorRed else SlateBorder,
                                    focusedTextColor = if (selectedDepartment.isEmpty()) SlateMutedText else SlatePrimaryText,
                                    unfocusedTextColor = if (selectedDepartment.isEmpty()) SlateMutedText else SlatePrimaryText
                                ),
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = departmentExpanded,
                                onDismissRequest = { departmentExpanded = false },
                                modifier = Modifier.background(Color.White)
                            ) {
                                departmentOptions.forEach { dept ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = if (dept == "Other") "Other (All Campus Notices)" else dept,
                                                fontSize = 14.sp,
                                                color = SlatePrimaryText
                                            )
                                        },
                                        onClick = {
                                            selectedDepartment = dept
                                            departmentError = null
                                            departmentExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        if (departmentError != null) {
                            Text(
                                text = departmentError!!,
                                color = ErrorRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(start = 6.dp, top = 4.dp)
                            )
                        }
                    }

                    AuthPasswordField(
                        value = password,
                        onValueChange = {
                            password = it
                            passwordError = null
                        },
                        label = "Password",
                        placeholder = "••••••••",
                        errorMessage = passwordError ?: (if (errorMessage?.contains("password", ignoreCase = true) == true) errorMessage else null)
                    )

                    AuthPasswordField(
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            confirmPasswordError = null
                        },
                        label = "Confirm Password",
                        placeholder = "••••••••",
                        errorMessage = confirmPasswordError
                    )

                    if (errorMessage != null && emailError == null && passwordError == null) {
                        Text(
                            text = errorMessage,
                            color = ErrorRed,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(
                        onClick = {
                            var isValid = true
                            if (name.trim().isEmpty()) {
                                nameError = "Full Name is required"
                                isValid = false
                            }
                            if (email.trim().isEmpty()) {
                                emailError = "Email is required"
                                isValid = false
                            }
                            if (selectedDepartment.isEmpty()) {
                                departmentError = "Please select your department"
                                isValid = false
                            }
                            if (password.trim().length < 6) {
                                passwordError = "Password must be at least 6 characters"
                                isValid = false
                            }
                            if (confirmPassword.trim() != password.trim()) {
                                confirmPasswordError = "Passwords do not match"
                                isValid = false
                            }
                            if (isValid) {
                                val resolvedDept = if (selectedDepartment == "Other") "ALL" else selectedDepartment
                                onSignUpClick(email.trim(), password.trim(), name.trim(), resolvedDept)
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp),
                        shape = RoundedCornerShape(30.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White,
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Text(
                                text = "Create Account ➔",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Already have an account? ",
                            fontSize = 14.sp,
                            color = SlateSecondaryText
                        )
                        Text(
                            text = "Sign In",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoyalBlue,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { onLoginClick() }
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SignUpScreenPreview() {
    SignUpScreen(
        onSignUpClick = { _, _, _, _ -> },
        onLoginClick = {}
    )
}
