package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SheRouteLogo
import com.example.ui.theme.SheRouteBackground
import com.example.ui.theme.SheRoutePrimary
import com.example.ui.theme.SheRoutePrimaryDark
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextMuted

enum class AuthScreenState {
    LOGIN,
    SIGN_UP,
    FORGOT_PASSWORD,
    ACCOUNT_CREATED
}

@Composable
fun AuthContainerScreen(
    currentAuthScreen: AuthScreenState,
    onNavigateAuthScreen: (AuthScreenState) -> Unit,
    onLoginSuccess: (name: String, emailOrPhone: String, rememberMe: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFFDFE),
                        Color(0xFFFFF0F5),
                        Color(0xFFFDECEF),
                        Color(0xFFFBDDE5)
                    )
                )
            )
    ) {
        AnimatedContent(
            targetState = currentAuthScreen,
            label = "auth_screen_transition"
        ) { screen ->
            when (screen) {
                AuthScreenState.LOGIN -> {
                    LoginContent(
                        onNavigateSignUp = { onNavigateAuthScreen(AuthScreenState.SIGN_UP) },
                        onNavigateForgotPassword = { onNavigateAuthScreen(AuthScreenState.FORGOT_PASSWORD) },
                        onLoginClick = { emailOrPhone, password, rememberMe ->
                            // Derive name from email/phone if not provided
                            val derivedName = if (emailOrPhone.contains("@")) {
                                emailOrPhone.substringBefore("@").replaceFirstChar { it.uppercase() }
                            } else if (emailOrPhone.isNotBlank()) {
                                emailOrPhone
                            } else {
                                "Priya"
                            }
                            onLoginSuccess(derivedName, emailOrPhone, rememberMe)
                        }
                    )
                }
                AuthScreenState.SIGN_UP -> {
                    SignUpContent(
                        onNavigateLogin = { onNavigateAuthScreen(AuthScreenState.LOGIN) },
                        onSignUpSuccess = { fullName, emailOrPhone, password, rememberMe ->
                            onLoginSuccess(fullName, emailOrPhone, rememberMe)
                        }
                    )
                }
                AuthScreenState.FORGOT_PASSWORD -> {
                    ForgotPasswordContent(
                        onNavigateBackToLogin = { onNavigateAuthScreen(AuthScreenState.LOGIN) }
                    )
                }
                AuthScreenState.ACCOUNT_CREATED -> {
                    AccountCreatedContent(
                        onContinueToLogin = { onNavigateAuthScreen(AuthScreenState.LOGIN) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LoginContent(
    onNavigateSignUp: () -> Unit,
    onNavigateForgotPassword: () -> Unit,
    onLoginClick: (emailOrPhone: String, password: String, rememberMe: Boolean) -> Unit
) {
    var emailOrPhone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // SheRoute Branding Header
        SheRouteAuthLogoHeader()

        Spacer(modifier = Modifier.height(20.dp))

        // Illustration Lock Badge
        Box(
            modifier = Modifier
                .size(90.dp)
                .clip(CircleShape)
                .background(Color(0xFFFFE5EE)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(SheRoutePrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Welcome Back!",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF4A0E2E)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Log in to continue your safe journey",
            fontSize = 13.5.sp,
            color = TextMuted,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Input Fields
        AuthTextField(
            value = emailOrPhone,
            onValueChange = { emailOrPhone = it },
            placeholder = "Email or Phone Number",
            leadingIcon = Icons.Default.Email
        )

        Spacer(modifier = Modifier.height(14.dp))

        AuthTextField(
            value = password,
            onValueChange = { password = it },
            placeholder = "Password",
            leadingIcon = Icons.Default.Lock,
            isPassword = true,
            isPasswordVisible = passwordVisible,
            onTogglePasswordVisibility = { passwordVisible = !passwordVisible }
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Remember me & Forgot Password Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { rememberMe = !rememberMe }
            ) {
                Checkbox(
                    checked = rememberMe,
                    onCheckedChange = { rememberMe = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = SheRoutePrimary,
                        uncheckedColor = TextMuted
                    )
                )
                Text(
                    text = "Remember me",
                    fontSize = 12.5.sp,
                    color = TextDark,
                    fontWeight = FontWeight.Medium
                )
            }

            TextTextButton(
                text = "Forgot password?",
                onClick = onNavigateForgotPassword
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Primary Log In Button
        AuthPrimaryButton(
            text = "Log In",
            onClick = {
                onLoginClick(emailOrPhone, password, rememberMe)
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        OrDivider()

        Spacer(modifier = Modifier.height(16.dp))

        // Google Sign-In Button
        GoogleSignInButton(
            onClick = {
                onLoginClick("Priya Sharma", "google_user@sheroute.com", true)
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Footer Sign Up prompt
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Don't have an account? ",
                fontSize = 13.sp,
                color = TextMuted
            )
            Text(
                text = "Sign Up",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = SheRoutePrimary,
                modifier = Modifier.clickable { onNavigateSignUp() }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun SignUpContent(
    onNavigateLogin: () -> Unit,
    onSignUpSuccess: (fullName: String, emailOrPhone: String, password: String, rememberMe: Boolean) -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var emailOrPhone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var dateOfBirth by remember { mutableStateOf("") }
    var selectedGender by remember { mutableStateOf("Female") }
    var phoneNumber by remember { mutableStateOf("") }
    var agreeTerms by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateLogin) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextDark
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            SheRouteLogo(logoSize = 36.dp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "SheRoute",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = SheRoutePrimary
            )
            Spacer(modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Create your account",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF4A0E2E)
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Join SheRoute and take the first step\ntowards a safer journey.",
            fontSize = 13.sp,
            color = TextMuted,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Full Name
        AuthTextField(
            value = fullName,
            onValueChange = { fullName = it },
            placeholder = "Full Name",
            leadingIcon = Icons.Default.Person
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Email or Phone Number
        AuthTextField(
            value = emailOrPhone,
            onValueChange = { emailOrPhone = it },
            placeholder = "Email or Phone Number",
            leadingIcon = Icons.Default.Email
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Password
        AuthTextField(
            value = password,
            onValueChange = { password = it },
            placeholder = "Password",
            leadingIcon = Icons.Default.Lock,
            isPassword = true,
            isPasswordVisible = passwordVisible,
            onTogglePasswordVisibility = { passwordVisible = !passwordVisible }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Date of Birth
        AuthTextField(
            value = dateOfBirth,
            onValueChange = { dateOfBirth = it },
            placeholder = "Date of Birth (DD/MM/YYYY)",
            leadingIcon = Icons.Default.CalendarToday
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Gender Selector
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Gender",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDark
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Female", "Male", "Other").forEach { gender ->
                    val isSelected = selectedGender == gender
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) SheRoutePrimary else Color.White,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) SheRoutePrimary else Color(0xFFE0E0E0)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clickable { selectedGender = gender }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = gender,
                                fontSize = 12.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else TextDark
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Phone Number
        AuthTextField(
            value = phoneNumber,
            onValueChange = { phoneNumber = it },
            placeholder = "Phone Number",
            leadingIcon = Icons.Default.Phone,
            keyboardType = KeyboardType.Phone
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Terms & Conditions Checkbox
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = agreeTerms,
                onCheckedChange = { agreeTerms = it },
                colors = CheckboxDefaults.colors(checkedColor = SheRoutePrimary)
            )
            Text(
                text = buildAnnotatedString {
                    append("I agree to the ")
                    withStyle(SpanStyle(color = SheRoutePrimary, fontWeight = FontWeight.Bold)) {
                        append("Terms & Conditions")
                    }
                    append(" and ")
                    withStyle(SpanStyle(color = SheRoutePrimary, fontWeight = FontWeight.Bold)) {
                        append("Privacy Policy")
                    }
                },
                fontSize = 11.5.sp,
                color = TextDark,
                lineHeight = 15.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Sign Up Primary Button
        AuthPrimaryButton(
            text = "Sign Up",
            onClick = {
                val nameToSave = fullName.ifBlank { "Commuter" }
                onSignUpSuccess(nameToSave, emailOrPhone.ifBlank { phoneNumber }, password, true)
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        OrDivider()

        Spacer(modifier = Modifier.height(14.dp))

        GoogleSignInButton(
            onClick = {
                onSignUpSuccess("Priya Sharma", "google_user@sheroute.com", "", true)
            }
        )

        Spacer(modifier = Modifier.height(18.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Already have an account? ",
                fontSize = 13.sp,
                color = TextMuted
            )
            Text(
                text = "Log In",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = SheRoutePrimary,
                modifier = Modifier.clickable { onNavigateLogin() }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun ForgotPasswordContent(
    onNavigateBackToLogin: () -> Unit
) {
    var emailOrPhone by remember { mutableStateOf("") }
    var isLinkSent by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        SheRouteAuthLogoHeader()

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "Forgot Password?",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF4A0E2E)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "No worries! Enter your email or phone number\nand we'll send you a reset link.",
            fontSize = 13.5.sp,
            color = TextMuted,
            textAlign = TextAlign.Center,
            lineHeight = 19.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        AuthTextField(
            value = emailOrPhone,
            onValueChange = { emailOrPhone = it },
            placeholder = "Email or Phone Number",
            leadingIcon = Icons.Default.Email
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (isLinkSent) {
            Surface(
                color = Color(0xFFE8F5E9),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFA5D6A7)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF2E7D32),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Reset link sent! Please check your inbox or SMS.",
                        fontSize = 12.5.sp,
                        color = Color(0xFF1B5E20),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        AuthPrimaryButton(
            text = "Send Reset Link",
            onClick = { isLinkSent = true }
        )

        Spacer(modifier = Modifier.height(24.dp))

        OrDivider()

        Spacer(modifier = Modifier.height(20.dp))

        GoogleSignInButton(
            onClick = onNavigateBackToLogin
        )

        Spacer(modifier = Modifier.height(28.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { onNavigateBackToLogin() }
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                tint = SheRoutePrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Back to Login",
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = SheRoutePrimary
            )
        }
    }
}

@Composable
private fun AccountCreatedContent(
    onContinueToLogin: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        SheRouteAuthLogoHeader()

        Spacer(modifier = Modifier.height(40.dp))

        Box(
            modifier = Modifier
                .size(110.dp)
                .clip(CircleShape)
                .background(Color(0xFFFFE5EE)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(SheRoutePrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Account Created!",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF4A0E2E)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Your account has been successfully created.\nWelcome to SheRoute!",
            fontSize = 14.sp,
            color = TextMuted,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(36.dp))

        AuthPrimaryButton(
            text = "Continue to Login",
            onClick = onContinueToLogin
        )
    }
}

@Composable
private fun SheRouteAuthLogoHeader() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        SheRouteLogo(logoSize = 44.dp)
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = "sheRoute",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = SheRoutePrimary,
                letterSpacing = (-0.5).sp
            )
        }
    }
}

@Composable
private fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    isPassword: Boolean = false,
    isPasswordVisible: Boolean = false,
    onTogglePasswordVisibility: () -> Unit = {},
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFD9E4)),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = SheRoutePrimary,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            TextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = {
                    Text(
                        text = placeholder,
                        fontSize = 13.sp,
                        color = Color.Gray.copy(alpha = 0.7f)
                    )
                },
                singleLine = true,
                visualTransformation = if (isPassword && !isPasswordVisible) PasswordVisualTransformation() else VisualTransformation.None,
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent
                ),
                modifier = Modifier.weight(1f)
            )

            if (isPassword) {
                IconButton(onClick = onTogglePasswordVisibility) {
                    Icon(
                        imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = "Toggle password visibility",
                        tint = TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthPrimaryButton(
    text: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = SheRoutePrimary),
        shape = RoundedCornerShape(26.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = text,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun GoogleSignInButton(
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0)),
        shadowElevation = 0.5.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable { onClick() }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Text(
                text = "G",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF4285F4)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Continue with Google",
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDark
            )
        }
    }
}

@Composable
private fun OrDivider() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = Color(0xFFFFD0DC)
        )
        Text(
            text = "  OR  ",
            fontSize = 11.sp,
            color = TextMuted,
            fontWeight = FontWeight.Bold
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = Color(0xFFFFD0DC)
        )
    }
}

@Composable
private fun TextTextButton(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = SheRoutePrimary,
        modifier = Modifier.clickable { onClick() }
    )
}
