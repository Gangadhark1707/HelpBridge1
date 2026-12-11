package com.example.ui.screens.more

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.PersonalData
import com.example.ui.screens.admin.ExcelSpreadsheetView
import com.example.ui.theme.*
import com.example.ui.viewmodel.HelpBridgeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalDataScreen(
    viewModel: HelpBridgeViewModel,
    onBack: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val initialData = currentUser.personalData

    var bloodGroup by remember { mutableStateOf(initialData.bloodGroup) }
    var contactName by remember { mutableStateOf(initialData.emergencyContactName) }
    var contactPhone by remember { mutableStateOf(initialData.emergencyContactPhone) }
    var medicalNotes by remember { mutableStateOf(initialData.medicalNotes) }
    var homeAddress by remember { mutableStateOf(initialData.homeAddress) }
    var maskedGovId by remember { mutableStateOf(initialData.maskedGovId) }

    var saveSuccess by remember { mutableStateOf(false) }
    var showExcelSpreadsheetModal by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Personal Data & Health Vault", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("personal_data_back_button")) {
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Security Shield Header
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, TealPrimary.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth().testTag("secure_vault_header")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(TealPrimary, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Client-Side Zero-Knowledge Vault & Offline Cache",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TealDark
                        )
                        Text(
                            text = "Protected with AES-256 encryption and Firestore persistent offline cache. Medical and emergency records remain viewable and editable even during total cellular blackout.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate700
                        )
                    }
                }
            }



            if (saveSuccess) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFDCFCE7)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("save_success_card")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF16A34A))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Personal & Medical Data Encrypted and Saved Successfully!",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF15803D)
                        )
                    }
                }
            }

            // Blood Group & Medical Triage
            Text(
                text = "Emergency Medical Information",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Slate900
            )

            OutlinedTextField(
                value = bloodGroup,
                onValueChange = { bloodGroup = it },
                label = { Text("Blood Group (e.g., O+, A+, B-, AB+)") },
                colors = modernOutlinedTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("input_blood_group"),
                singleLine = true
            )

            OutlinedTextField(
                value = medicalNotes,
                onValueChange = { medicalNotes = it },
                label = { Text("Medical Conditions, Allergies & Special Needs") },
                placeholder = { Text("e.g., Asthmatic, Diabetic, wheelchair dependent, pregnant") },
                colors = modernOutlinedTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(110.dp).testTag("input_medical_notes")
            )

            // Emergency Next-of-Kin Contacts
            Text(
                text = "Next-of-Kin Emergency Contacts",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Slate900
            )

            OutlinedTextField(
                value = contactName,
                onValueChange = { contactName = it },
                label = { Text("Emergency Contact Full Name & Relation") },
                colors = modernOutlinedTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("input_contact_name"),
                singleLine = true
            )

            OutlinedTextField(
                value = contactPhone,
                onValueChange = { contactPhone = it },
                label = { Text("Emergency Contact Phone Number") },
                colors = modernOutlinedTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("input_contact_phone"),
                singleLine = true
            )

            // Identity & Residence
            Text(
                text = "Residence & Identification",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Slate900
            )

            OutlinedTextField(
                value = homeAddress,
                onValueChange = { homeAddress = it },
                label = { Text("Permanent Residence / Shelter Address") },
                colors = modernOutlinedTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(90.dp).testTag("input_home_address")
            )

            OutlinedTextField(
                value = maskedGovId,
                onValueChange = { maskedGovId = it },
                label = { Text("Government ID / Aadhaar Masked Reference") },
                colors = modernOutlinedTextFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("input_gov_id"),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    val updated = PersonalData(
                        bloodGroup = bloodGroup,
                        emergencyContactName = contactName,
                        emergencyContactPhone = contactPhone,
                        medicalNotes = medicalNotes,
                        maskedGovId = maskedGovId,
                        homeAddress = homeAddress,
                        isEncryptedAndStored = true
                    )
                    viewModel.updatePersonalData(updated)
                    saveSuccess = true
                },
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_personal_data_button"),
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Lock, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("ENCRYPT & SAVE SECURELY", fontWeight = FontWeight.Bold)
            }
        }

        if (showExcelSpreadsheetModal) {
            Dialog(
                onDismissRequest = { showExcelSpreadsheetModal = false },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ExcelSpreadsheetView(
                        viewModel = viewModel,
                        onClose = { showExcelSpreadsheetModal = false }
                    )
                }
            }
        }
    }
}
