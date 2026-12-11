package com.example.ui.screens.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.example.data.i18n.SupportedLanguage
import com.example.data.model.RoleType
import com.example.ui.theme.*
import com.example.ui.viewmodel.HelpBridgeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: HelpBridgeViewModel,
    onBack: () -> Unit,
    onSignOut: () -> Unit,
    onNavigateToMessages: () -> Unit = {},
    onNavigateToComplaints: () -> Unit = {}
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val language by viewModel.currentLanguage.collectAsState()
    val syncState by viewModel.syncState.collectAsState()
    val isKn = language == SupportedLanguage.KANNADA

    val context = androidx.compose.ui.platform.LocalContext.current
    var showSignOutDialog by remember { mutableStateOf(false) }
    var showAdminReqDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showChangePasswordDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = if (isKn) "ಬಳಕೆದಾರರ ಪ್ರೊಫೈಲ್" else "User Profile",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("profile_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = modernTopBarColors()
                )
                HorizontalDivider(thickness = 1.dp, color = Slate200)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Atmospheric Gradient Profile Header Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth().testTag("profile_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(HeroNavyStart, HeroSlateMid, HeroTealEnd)
                            )
                        )
                        .padding(22.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(54.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = currentUser.displayName,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = currentUser.email.ifBlank { "Unregistered Session" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = Color(currentUser.role.badgeColorHex),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = currentUser.role.displayName.uppercase(),
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp
                                ),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // Role Switcher Section
            Text(
                text = if (isKn) "ಪಾತ್ರ ಬದಲಾವಣೆ (ಪರೀಕ್ಷಾ ಉದ್ದೇಶ)" else "Active Role in Disaster Response",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall,
                color = Slate900
            )
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(RoleType.entries) { role ->
                    val isGangadhar = currentUser.email.equals(viewModel.SUPER_ADMIN_EMAIL, ignoreCase = true)
                    val labelText = if (role == RoleType.ADMIN && !isGangadhar) "Admin (Permission Req)" else role.displayName
                    val isSelected = currentUser.role == role
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            if (role == RoleType.ADMIN && !isGangadhar) {
                                showAdminReqDialog = true
                            } else {
                                viewModel.setUserRole(role)
                            }
                        },
                        colors = modernFilterChipColors(),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = Slate200,
                            selectedBorderColor = TealPrimary
                        ),
                        label = {
                            Text(
                                labelText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            )
                        },
                        modifier = Modifier.testTag("role_chip_${role.name}")
                    )
                }
            }

            // Details List
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Slate200),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ProfileItemRow(label = if (isKn) "ನಿಯೋಜಿತ ವಲಯ" else "Assigned Zone", value = currentUser.assignedZone)
                    HorizontalDivider(color = Slate200)
                    ProfileItemRow(label = if (isKn) "ತುರ್ತು ಸಂಪರ್ಕ ಸಂಖ್ಯೆ" else "Emergency Phone", value = currentUser.phone)
                    HorizontalDivider(color = Slate200)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = if (isKn) "ಭಾಷೆ (Language)" else "App Language", color = Slate600, style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = { viewModel.toggleLanguage() }) {
                            Text(text = language.nativeName, fontWeight = FontWeight.Bold, color = TealPrimary)
                        }
                    }
                    HorizontalDivider(color = Slate200)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showEditProfileDialog = true },
                            border = BorderStroke(1.dp, TealPrimary),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TealPrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("edit_profile_btn")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit Profile", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { showChangePasswordDialog = true },
                            border = BorderStroke(1.dp, Slate300),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Slate700),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("change_password_btn")
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Password", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Quick Actions: Private Messages & Complaints Desk
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onNavigateToMessages,
                    border = BorderStroke(1.dp, ModernBlue.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = ModernBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(46.dp).testTag("profile_messages_btn")
                ) {
                    Icon(Icons.Default.Forum, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Messages", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onNavigateToComplaints,
                    border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = Color(0xFFB45309)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(46.dp).testTag("profile_complaints_btn")
                ) {
                    Icon(Icons.Default.ReportProblem, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Complaints", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Firestore Persistent Offline Cache Details Card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (syncState.isOfflineMode) AmberLight else Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, if (syncState.isOfflineMode) AmberWarning.copy(alpha = 0.5f) else TealPrimary.copy(alpha = 0.35f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth().testTag("profile_cache_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (syncState.isOfflineMode) AmberWarning.copy(alpha = 0.14f) else TealContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (syncState.isOfflineMode) Icons.Default.CloudOff else Icons.Default.CloudDone,
                                    contentDescription = null,
                                    tint = if (syncState.isOfflineMode) AmberWarning else TealPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (isKn) "ಆಫ್‌ಲೈನ್ ಶೇಖರಣೆ (Offline Cache)" else "Firestore Offline Persistence",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (syncState.isOfflineMode) Color(0xFF92400E) else Slate900
                            )
                        }

                        FilledTonalButton(
                            onClick = { viewModel.toggleOfflineMode() },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = if (syncState.isOfflineMode) Color(0xFFFDE68A) else TealContainer,
                                contentColor = if (syncState.isOfflineMode) Color(0xFF92400E) else TealDark
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (syncState.isOfflineMode) "Go Online" else "Simulate Offline",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (syncState.isOfflineMode)
                            "Operating disconnected from network. User profile, assigned zone, and encrypted medical data are rendered seamlessly from local persistent disk storage (LevelDB)."
                        else
                            "Persistent disk caching enabled with unlimited capacity. All profile and emergency credentials are cached locally for offline disaster response.",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (syncState.isOfflineMode) Color(0xFF78350F) else Slate600
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "• Cache status: ${syncState.lastSyncTimestamp}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TealDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Sign Out Button
            OutlinedButton(
                onClick = { showSignOutDialog = true },
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = EmergencyRed
                ),
                border = BorderStroke(1.5.dp, EmergencyRed.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("sign_out_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isKn) "ಖಾತೆಯಿಂದ ನಿರ್ಗಮಿಸಿ (Sign Out)" else "Sign Out", fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showSignOutDialog) {
        AlertDialog(
            containerColor = Color.White,
            onDismissRequest = { showSignOutDialog = false },
            title = { Text(if (isKn) "ಖಾತೆಯಿಂದ ನಿರ್ಗಮಿಸುವುದೇ?" else "Sign Out?", fontWeight = FontWeight.Bold) },
            text = { Text(if (isKn) "ಖಾತೆಯಿಂದ ನಿರ್ಗಮಿಸಿದರೆ ನೀವು ಅತಿಥಿ ಮೋಡ್‌ಗೆ ಹಿಂತಿರುಗುತ್ತೀರಿ." else "Are you sure you want to sign out of your HelpBridge account?", color = Slate600) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.signOut()
                        showSignOutDialog = false
                        onSignOut()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed)
                ) {
                    Text(if (isKn) "ನಿರ್ಗಮಿಸಿ" else "Sign Out")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text(if (isKn) "ರದ್ದುಮಾಡಿ" else "Cancel")
                }
            }
        )
    }

    if (showAdminReqDialog) {
        AdminPermissionRequestDialog(
            initialEmail = currentUser.email,
            onDismiss = { showAdminReqDialog = false },
            onSubmit = { name, email, phone, location, reason, bloodGroup ->
                viewModel.submitAdminPermissionRequestWithDetails(
                    applicantName = name,
                    applicantEmail = email,
                    applicantPhone = phone,
                    applicantLocation = location,
                    reason = reason,
                    bloodGroup = bloodGroup
                )
                showAdminReqDialog = false
                android.widget.Toast.makeText(
                    context,
                    "Admin permission request submitted to Admin Gangadhar! Your personal verification data has been securely logged.",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            },
            onContinueAsCitizen = {
                viewModel.setUserRole(RoleType.USER)
                showAdminReqDialog = false
            }
        )
    }

    if (showEditProfileDialog) {
        var editName by remember { mutableStateOf(currentUser.name) }
        var editPhone by remember { mutableStateOf(currentUser.phone) }
        var editLocation by remember { mutableStateOf(currentUser.location) }
        var editError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            containerColor = Color.White,
            onDismissRequest = { showEditProfileDialog = false },
            title = { Text("Edit Profile Details", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (editError != null) {
                        Text(editError ?: "", color = EmergencyRed, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                    }
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it; editError = null },
                        label = { Text("Full Name*") },
                        colors = modernOutlinedTextFieldColors(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_profile_name_input")
                    )
                    OutlinedTextField(
                        value = editPhone,
                        onValueChange = { editPhone = it; editError = null },
                        label = { Text("Mobile Number*") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = modernOutlinedTextFieldColors(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_profile_phone_input")
                    )
                    OutlinedTextField(
                        value = editLocation,
                        onValueChange = { editLocation = it; editError = null },
                        label = { Text("Assigned Zone / City*") },
                        colors = modernOutlinedTextFieldColors(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("edit_profile_location_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val (ok, msg) = viewModel.updateProfile(editName, editPhone, editLocation)
                        if (ok) {
                            showEditProfileDialog = false
                            android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                        } else {
                            editError = msg
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                    modifier = Modifier.testTag("save_profile_btn")
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showChangePasswordDialog) {
        var currentPwd by remember { mutableStateOf("") }
        var newPwd by remember { mutableStateOf("") }
        var confirmPwd by remember { mutableStateOf("") }
        var pwdError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            containerColor = Color.White,
            onDismissRequest = { showChangePasswordDialog = false },
            title = { Text("Change Account Password", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (pwdError != null) {
                        Text(pwdError ?: "", color = EmergencyRed, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                    }
                    OutlinedTextField(
                        value = currentPwd,
                        onValueChange = { currentPwd = it; pwdError = null },
                        label = { Text("Current Password*") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = modernOutlinedTextFieldColors(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("change_pwd_current_input")
                    )
                    OutlinedTextField(
                        value = newPwd,
                        onValueChange = { newPwd = it; pwdError = null },
                        label = { Text("New Password* (min 6 chars)") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = modernOutlinedTextFieldColors(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("change_pwd_new_input")
                    )
                    OutlinedTextField(
                        value = confirmPwd,
                        onValueChange = { confirmPwd = it; pwdError = null },
                        label = { Text("Confirm New Password*") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = modernOutlinedTextFieldColors(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("change_pwd_confirm_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPwd != confirmPwd) {
                            pwdError = "New passwords do not match."
                            return@Button
                        }
                        val (ok, msg) = viewModel.changePassword(currentPwd, newPwd)
                        if (ok) {
                            showChangePasswordDialog = false
                            android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                        } else {
                            pwdError = msg
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                    modifier = Modifier.testTag("save_password_btn")
                ) {
                    Text("Update Password")
                }
            },
            dismissButton = {
                TextButton(onClick = { showChangePasswordDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ProfileItemRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = Slate700, style = MaterialTheme.typography.bodyMedium)
        Text(text = value, fontWeight = FontWeight.SemiBold, color = Slate900, style = MaterialTheme.typography.bodyMedium)
    }
}
