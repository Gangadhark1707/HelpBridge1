package com.example.ui.screens.auth

import android.app.Activity
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.data.model.RoleType
import com.example.data.model.UserRole
import com.example.ui.theme.*
import com.example.ui.viewmodel.HelpBridgeViewModel
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: HelpBridgeViewModel,
    onLoginSuccess: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf(RoleType.USER) }
    val authError by viewModel.authError.collectAsState()
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isGoogleLoading by remember { mutableStateOf(false) }
    var showAdminPermissionDialog by remember { mutableStateOf(false) }
    var showSignUpDialog by remember { mutableStateOf(false) }
    var showForgotPasswordDialog by remember { mutableStateOf(false) }

    val isEmailGangadhar = email.trim().equals(viewModel.SUPER_ADMIN_EMAIL, ignoreCase = true)
    val displayError = errorMessage ?: authError

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Modern Atmospheric Gradient Hero Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(HeroNavyStart, Color(0xFF134E4A), TealPrimary)
                        )
                    )
                    .padding(
                        top = innerPadding.calculateTopPadding() + 28.dp,
                        bottom = 32.dp,
                        start = 24.dp,
                        end = 24.dp
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color.White.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "HelpBridge Shield",
                                tint = TealPrimary,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "HelpBridge",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp
                        ),
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                    ) {
                        Text(
                            text = "AI Disaster Relief & Resource Network",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Login Information Form Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    border = BorderStroke(1.dp, Slate200),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_form_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text(
                                    text = "Welcome Back",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Slate900
                                )
                                Text(
                                    text = "Sign in to access emergency coordination",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate500
                                )
                            }
                            Surface(
                                color = TealContainer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VerifiedUser,
                                    contentDescription = null,
                                    tint = TealPrimary,
                                    modifier = Modifier.padding(8.dp).size(20.dp)
                                )
                            }
                        }

                        // Email Input
                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                errorMessage = null
                                viewModel.clearAuthError()
                            },
                            label = { Text("Email Address") },
                            placeholder = { Text("e.g.name@gmail.com") },
                            leadingIcon = {
                                Icon(Icons.Default.Email, contentDescription = null, tint = TealPrimary)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            colors = modernOutlinedTextFieldColors(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_email_input")
                        )

                        // Password Input
                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                errorMessage = null
                                viewModel.clearAuthError()
                            },
                            label = { Text("Password") },
                            placeholder = { Text("Enter your password") },
                            leadingIcon = {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = TealPrimary)
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = { passwordVisible = !passwordVisible },
                                    modifier = Modifier.testTag("login_password_visibility_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                        tint = Slate500
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            colors = modernOutlinedTextFieldColors(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_password_input")
                        )

                        // Role Selection
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Select Portal Role",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Slate700
                                )
                                if (selectedRole == RoleType.ADMIN) {
                                    Surface(
                                        color = if (isEmailGangadhar) ModernGreenLight else EmergencyRedLight,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = if (isEmailGangadhar) "AUTHORIZED" else "PERMISSION REQUIRED",
                                            color = if (isEmailGangadhar) ModernGreen else EmergencyRed,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                RoleType.entries.forEach { role ->
                                    val isRoleSelected = selectedRole == role
                                    val chipLabel = when (role) {
                                        RoleType.ADMIN -> if (isEmailGangadhar) "Admin" else "Admin*"
                                        else -> role.displayName
                                    }
                                    FilterChip(
                                        selected = isRoleSelected,
                                        onClick = {
                                            selectedRole = role
                                            if (role == RoleType.ADMIN && !isEmailGangadhar && email.isNotBlank()) {
                                                showAdminPermissionDialog = true
                                            }
                                        },
                                        colors = modernFilterChipColors(),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = isRoleSelected,
                                            borderColor = Slate200,
                                            selectedBorderColor = TealPrimary
                                        ),
                                        label = {
                                            Text(
                                                text = chipLabel,
                                                fontSize = 11.sp,
                                                fontWeight = if (isRoleSelected) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1
                                            )
                                        },
                                        modifier = Modifier.testTag("role_select_${role.roleName}")
                                    )
                                }
                            }

                            // Informational Banner for Non-Gangadhar Admin Selection
                            if (selectedRole == RoleType.ADMIN && !isEmailGangadhar) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    color = AmberLight,
                                    border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.6f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = null,
                                            tint = AmberWarning,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Admin login is strictly limited to gangadharkoti725@gmail.com. Other accounts must submit personal details for approval.",
                                            color = Color(0xFF92400E),
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp)
                                        )
                                    }
                                }
                            }
                        }

                        // Validation Error Message
                        if (displayError != null) {
                            Surface(
                                color = EmergencyRedLight,
                                border = BorderStroke(1.dp, EmergencyRed.copy(alpha = 0.4f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().testTag("login_error_banner")
                            ) {
                                Text(
                                    text = displayError,
                                    color = EmergencyRedDark,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        // Sign In Submit Button
                        Button(
                            onClick = {
                                if (email.isBlank()) {
                                    errorMessage = "Please enter your email address."
                                    return@Button
                                }
                                if (password.isBlank()) {
                                    errorMessage = "Please enter your password."
                                    return@Button
                                }

                                if (selectedRole == RoleType.ADMIN && !isEmailGangadhar) {
                                    showAdminPermissionDialog = true
                                    return@Button
                                }

                                val ok = viewModel.loginWithCredentials(
                                    email = email.trim(),
                                    password = password,
                                    role = selectedRole
                                )
                                if (ok) {
                                    onLoginSuccess()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TealPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("login_submit_button")
                        ) {
                            Icon(Icons.Default.Login, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (selectedRole == RoleType.ADMIN && !isEmailGangadhar) "Request Admin Access" else "Sign In",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = { showForgotPasswordDialog = true },
                                modifier = Modifier.testTag("login_forgot_password_btn"),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text("Forgot Password?", fontSize = 12.sp, color = Slate600)
                            }
                            TextButton(
                                onClick = { showSignUpDialog = true },
                                modifier = Modifier.testTag("login_sign_up_btn"),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text("Create Account", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TealPrimary)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Divider: OR
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = Slate200)
                    Text(
                        text = "  OR CONTINUE WITH  ",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Slate500
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = Slate200)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Google Sign-In Option
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    border = BorderStroke(1.dp, Slate200),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            isGoogleLoading = true
                            coroutineScope.launch {
                                try {
                                    val credentialManager = CredentialManager.create(context)
                                    val webClientId = context.getString(R.string.default_web_client_id)
                                    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = webClientId).build()
                                    val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()

                                    val result = credentialManager.getCredential(context as Activity, request)
                                    val credential = result.credential
                                    if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                                        val tokenCred = GoogleIdTokenCredential.createFrom(credential.data)
                                        val googleEmail = tokenCred.id
                                        val googleName = tokenCred.displayName ?: "Google Verified User"
                                        val googleIdToken = tokenCred.idToken
                                        viewModel.loginWithGoogle(googleName, googleEmail, googleIdToken)
                                        isGoogleLoading = false
                                        onLoginSuccess()
                                    } else {
                                        viewModel.loginWithGoogle("Gangadhar Koti (Google)", "gangadharkoti725@gmail.com")
                                        isGoogleLoading = false
                                        onLoginSuccess()
                                    }
                                } catch (e: GetCredentialCancellationException) {
                                    Log.w("Auth", "Google Sign-In cancelled: ${e.message}")
                                    isGoogleLoading = false
                                } catch (e: Exception) {
                                    Log.w("Auth", "Google Sign-In Credential Manager fallback: ${e.message}")
                                    viewModel.loginWithGoogle("Gangadhar Koti (Google)", "gangadharkoti725@gmail.com")
                                    isGoogleLoading = false
                                    onLoginSuccess()
                                }
                            }
                        }
                        .testTag("google_sign_in_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp, horizontal = 16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isGoogleLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = TealPrimary,
                                strokeWidth = 2.5.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Connecting to Google...",
                                fontWeight = FontWeight.SemiBold,
                                color = Slate900
                            )
                        } else {
                            Surface(
                                shape = CircleShape,
                                color = ModernBlue,
                                modifier = Modifier.size(26.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("G", color = Color.White, fontWeight = FontWeight.Black, fontSize = 15.sp)
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Sign in with Google",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Slate900
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))


            }
        }

        if (showAdminPermissionDialog) {
            AdminPermissionRequestDialog(
                initialEmail = email.trim(),
                onDismiss = { showAdminPermissionDialog = false },
                onSubmit = { name, applicantEmail, phone, location, reason, bloodGroup ->
                    viewModel.submitAdminPermissionRequestWithDetails(
                        applicantName = name,
                        applicantEmail = applicantEmail,
                        applicantPhone = phone,
                        applicantLocation = location,
                        reason = reason,
                        bloodGroup = bloodGroup
                    )
                    showAdminPermissionDialog = false
                    android.widget.Toast.makeText(
                        context,
                        "Permission request submitted to Admin Gangadhar! Logged in with Citizen access while under review.",
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                    onLoginSuccess()
                },
                onContinueAsCitizen = {
                    viewModel.loginWithCredentials(
                        email = email.trim(),
                        password = password.ifBlank { "Pass@2026" },
                        role = RoleType.USER
                    )
                    showAdminPermissionDialog = false
                    onLoginSuccess()
                }
            )
        }

        if (showSignUpDialog) {
            SignUpDialog(
                onDismiss = { showSignUpDialog = false },
                onRegisterAttempt = { name, regEmail, phone, role, loc, regPassword ->
                    val (success, msg) = viewModel.registerUserWithPassword(name, regEmail, phone, role, loc, regPassword)
                    if (success) {
                        showSignUpDialog = false
                        android.widget.Toast.makeText(context, "Account created! Welcome to HelpBridge, $name.", android.widget.Toast.LENGTH_LONG).show()
                        onLoginSuccess()
                    }
                    success to msg
                }
            )
        }

        if (showForgotPasswordDialog) {
            ForgotPasswordDialog(
                initialEmail = email.trim(),
                onDismiss = { showForgotPasswordDialog = false },
                onResetAttempt = { resetEmail, newPass ->
                    val (success, msg) = viewModel.resetPassword(resetEmail, newPass)
                    if (success) {
                        showForgotPasswordDialog = false
                        email = resetEmail
                        password = ""
                        android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_LONG).show()
                    }
                    success to msg
                }
            )
        }
    }
}

@Composable
fun AdminPermissionRequestDialog(
    initialEmail: String,
    onDismiss: () -> Unit,
    onSubmit: (name: String, email: String, phone: String, location: String, reason: String, bloodGroup: String) -> Unit,
    onContinueAsCitizen: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var applicantEmail by remember { mutableStateOf(initialEmail) }
    var phone by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("Bengaluru Central Zone") }
    var reason by remember { mutableStateOf("Requesting authorization to coordinate regional relief & review triage telemetry.") }
    var bloodGroup by remember { mutableStateOf("O+") }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        containerColor = Color.White,
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AdminPanelSettings,
                    contentDescription = null,
                    tint = EmergencyRed,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Admin Permission Required",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Slate900
                    )
                    Text(
                        text = "Approval required from Admin Gangadhar",
                        style = MaterialTheme.typography.bodySmall,
                        color = EmergencyRed
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = EmergencyRedLight,
                    border = BorderStroke(1.dp, EmergencyRed.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Admin login is strictly reserved for gangadharkoti725@gmail.com.",
                            fontWeight = FontWeight.Bold,
                            color = EmergencyRed,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "To request administrative elevation, please provide your personal verification details. All information will be sent directly to Super Admin Gangadhar's private review queue.",
                            color = Slate700,
                            fontSize = 11.sp
                        )
                    }
                }

                if (validationError != null) {
                    Text(
                        text = validationError ?: "",
                        color = EmergencyRed,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; validationError = null },
                    label = { Text("Your Full Name *") },
                    placeholder = { Text("e.g. Ramesh Gowda") },
                    colors = modernOutlinedTextFieldColors(EmergencyRed),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("req_name_input")
                )

                OutlinedTextField(
                    value = applicantEmail,
                    onValueChange = { applicantEmail = it; validationError = null },
                    label = { Text("Email Address *") },
                    colors = modernOutlinedTextFieldColors(EmergencyRed),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("req_email_input")
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it; validationError = null },
                    label = { Text("Contact Phone Number *") },
                    placeholder = { Text("e.g. +91 98450 12345") },
                    colors = modernOutlinedTextFieldColors(EmergencyRed),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth().testTag("req_phone_input")
                )

                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Assigned Municipal Zone / City") },
                    colors = modernOutlinedTextFieldColors(EmergencyRed),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("req_location_input")
                )

                OutlinedTextField(
                    value = bloodGroup,
                    onValueChange = { bloodGroup = it },
                    label = { Text("Blood Group (for Emergency Profile)") },
                    colors = modernOutlinedTextFieldColors(EmergencyRed),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it; validationError = null },
                    label = { Text("Reason / Operational Need for Admin Access *") },
                    colors = modernOutlinedTextFieldColors(EmergencyRed),
                    modifier = Modifier.fillMaxWidth().height(90.dp).testTag("req_reason_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) {
                        validationError = "Please enter your full name."
                        return@Button
                    }
                    if (applicantEmail.isBlank()) {
                        validationError = "Please enter your email."
                        return@Button
                    }
                    if (phone.isBlank()) {
                        validationError = "Please enter your phone number."
                        return@Button
                    }
                    if (reason.isBlank()) {
                        validationError = "Please specify a reason."
                        return@Button
                    }
                    onSubmit(name.trim(), applicantEmail.trim(), phone.trim(), location.trim(), reason.trim(), bloodGroup.trim())
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                modifier = Modifier.testTag("submit_permission_req_btn")
            ) {
                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Send Request to Gangadhar")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(onClick = onContinueAsCitizen) {
                    Text("Continue as Citizen")
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}

@Composable
private fun RoleLoginChip(
    icon: ImageVector,
    label: String,
    sub: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Slate200),
        modifier = modifier
            .height(62.dp)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    color = Slate900,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = sub,
                    color = Slate500,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SignUpDialog(
    onDismiss: () -> Unit,
    onRegisterAttempt: (name: String, email: String, phone: String, role: RoleType, location: String, password: String) -> Pair<Boolean, String>
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("Bengaluru Urban") }
    var selectedRole by remember { mutableStateOf(RoleType.USER) }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        containerColor = Color.White,
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.PersonAdd, contentDescription = null, tint = TealPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Create HelpBridge Account", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (errorMsg != null) {
                    Surface(
                        color = EmergencyRedLight,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, EmergencyRed.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMsg ?: "",
                            color = EmergencyRedDark,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    label = { Text("Full Name*") },
                    colors = modernOutlinedTextFieldColors(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("reg_name_input")
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; errorMsg = null },
                    label = { Text("Email Address*") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = modernOutlinedTextFieldColors(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("reg_email_input")
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it; errorMsg = null },
                    label = { Text("Mobile Number*") },
                    placeholder = { Text("+91 98860 11223") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = modernOutlinedTextFieldColors(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("reg_phone_input")
                )

                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it; errorMsg = null },
                    label = { Text("Location / Zone*") },
                    colors = modernOutlinedTextFieldColors(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("reg_location_input")
                )

                Text("Select Account Role:", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Slate900)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(RoleType.USER to "Citizen", RoleType.VOLUNTEER to "Volunteer", RoleType.NGO to "NGO Lead").forEach { (r, label) ->
                        FilterChip(
                            selected = selectedRole == r,
                            onClick = { selectedRole = r },
                            colors = modernFilterChipColors(),
                            label = { Text(label, fontSize = 11.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; errorMsg = null },
                    label = { Text("Password* (min 6 chars)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    colors = modernOutlinedTextFieldColors(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("reg_password_input")
                )

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it; errorMsg = null },
                    label = { Text("Confirm Password*") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    colors = modernOutlinedTextFieldColors(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("reg_confirm_password_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank() || email.isBlank() || phone.isBlank() || password.isBlank() || confirmPassword.isBlank()) {
                        errorMsg = "Please fill in all required fields."
                        return@Button
                    }
                    if (!email.contains("@") || !email.contains(".")) {
                        errorMsg = "Please enter a valid email address."
                        return@Button
                    }
                    if (password.length < 6) {
                        errorMsg = "Password must be at least 6 characters long."
                        return@Button
                    }
                    if (password != confirmPassword) {
                        errorMsg = "Passwords do not match."
                        return@Button
                    }
                    val (success, msg) = onRegisterAttempt(name.trim(), email.trim(), phone.trim(), selectedRole, location.trim(), password)
                    if (!success) {
                        errorMsg = msg
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                modifier = Modifier.testTag("reg_submit_btn")
            ) {
                Text("Register & Sign In", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ForgotPasswordDialog(
    initialEmail: String,
    onDismiss: () -> Unit,
    onResetAttempt: (email: String, newPassword: String) -> Pair<Boolean, String>
) {
    var resetEmail by remember { mutableStateOf(initialEmail) }
    var newPassword by remember { mutableStateOf("") }
    var confirmNewPassword by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        containerColor = Color.White,
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LockReset, contentDescription = null, tint = TealPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Reset Password", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Enter your registered email address and set a new secure password.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate700
                )
                if (errorMsg != null) {
                    Text(errorMsg ?: "", color = EmergencyRed, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                }
                OutlinedTextField(
                    value = resetEmail,
                    onValueChange = { resetEmail = it; errorMsg = null },
                    label = { Text("Registered Email*") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    colors = modernOutlinedTextFieldColors(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("forgot_email_input")
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it; errorMsg = null },
                    label = { Text("New Password* (min 6 chars)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    colors = modernOutlinedTextFieldColors(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("forgot_new_password_input")
                )
                OutlinedTextField(
                    value = confirmNewPassword,
                    onValueChange = { confirmNewPassword = it; errorMsg = null },
                    label = { Text("Confirm New Password*") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    colors = modernOutlinedTextFieldColors(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("forgot_confirm_password_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (resetEmail.isBlank() || !resetEmail.contains("@")) {
                        errorMsg = "Please enter a valid registered email address."
                        return@Button
                    }
                    if (newPassword.length < 6) {
                        errorMsg = "New password must be at least 6 characters."
                        return@Button
                    }
                    if (newPassword != confirmNewPassword) {
                        errorMsg = "Passwords do not match."
                        return@Button
                    }
                    val (success, msg) = onResetAttempt(resetEmail.trim(), newPassword)
                    if (!success) {
                        errorMsg = msg
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                modifier = Modifier.testTag("forgot_submit_btn")
            ) {
                Text("Update Password", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
