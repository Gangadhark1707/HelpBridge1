package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.EmergencySeverity
import com.example.ui.theme.*
import com.example.ui.viewmodel.HelpBridgeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyRequestScreen(
    viewModel: HelpBridgeViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val language by viewModel.currentLanguage.collectAsState()
    val isKn = language == com.example.data.i18n.SupportedLanguage.KANNADA

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("Bengaluru Urban") }
    var category by remember { mutableStateOf("Food & Water") }
    var severity by remember { mutableStateOf(EmergencySeverity.HIGH) }
    var peopleCount by remember { mutableStateOf("3") }

    var submitted by remember { mutableStateOf(false) }
    var lastSubmittedId by remember { mutableStateOf("") }
    var lastSubmissionTime by remember { mutableLongStateOf(0L) }

    // Inline field validation states
    var titleError by remember { mutableStateOf(false) }
    var locationError by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = if (isKn) "ಹೊಸ ತುರ್ತು ವಿನಂತಿ" else "New Emergency Request",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("request_back_button")) {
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
            // SOS Triage Hero Header
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(EmergencyRedDark, EmergencyRed)
                            )
                        )
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color.White.copy(alpha = 0.18f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Sos, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Priority Disaster Dispatch",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "Requests are auto-triaged and routed to nearest NGOs & responders.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
            }

            if (submitted) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ModernGreenLight),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ModernGreen),
                    modifier = Modifier.fillMaxWidth().testTag("request_success_banner")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ModernGreen, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isKn) "ತುರ್ತು ವಿನಂತಿ ಯಶಸ್ವಿಯಾಗಿ ದಾಖಲಾಗಿದೆ!" else "Emergency Request Logged ($lastSubmittedId)!",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF15803D),
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isKn) "ವಿಪತ್ತು ರಕ್ಷಣಾ ತಂಡ ಹಾಗೂ ಸ್ವಯಂಸೇವಕರನ್ನು ಸಂಪರ್ಕಿಸಲಾಗಿದೆ. ಫೋನ್ ಲಭ್ಯವಿರಿಸಿ." else "Disaster relief teams, NGOs & nearby volunteers have been dispatched. Status: Pending / Triage.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF166534)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                submitted = false
                                title = ""
                                description = ""
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF15803D)),
                            border = BorderStroke(1.dp, ModernGreen),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Create Another Request", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Quick Service Category Selector
            Text(
                text = if (isKn) "ಸಹಾಯದ ಅಗತ್ಯತೆ (Primary Service Needed)" else "Service Category Required",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall,
                color = Slate900
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                items(listOf("Food & Water", "Medical", "Shelter", "Rescue")) { cat ->
                    val isSelected = category == cat
                    FilterChip(
                        selected = isSelected,
                        onClick = { category = cat },
                        colors = modernFilterChipColors(
                            accentColor = EmergencyRed,
                            accentContainer = EmergencyRedLight,
                            accentDark = EmergencyRedDark
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = Slate200,
                            selectedBorderColor = EmergencyRed
                        ),
                        leadingIcon = {
                            Icon(
                                imageVector = when (cat) {
                                    "Food & Water" -> Icons.Default.Fastfood
                                    "Medical" -> Icons.Default.MedicalServices
                                    "Shelter" -> Icons.Default.Home
                                    else -> Icons.Default.Support
                                },
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(cat, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                        modifier = Modifier.testTag("req_cat_$cat")
                    )
                }
            }

            // Medicine Provider Notice (Policy & Safety)
            if (category == "Medical") {
                Surface(
                    color = ModernBlueLight,
                    border = BorderStroke(1.dp, ModernBlueBorder.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = ModernBlueDark, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Medical Verification: HelpBridge connects requests directly to certified ambulance services (108) and verified medical camps. We do not provide clinical drug prescriptions.",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = HeroIndigoEnd
                        )
                    }
                }
            }

            // Form Container Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, Slate200),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            if (it.isNotBlank()) titleError = false
                        },
                        isError = titleError,
                        supportingText = {
                            if (titleError) {
                                Text("Please provide a short summary of the need.", color = EmergencyRed)
                            }
                        },
                        label = { Text(if (isKn) "ತುರ್ತು ವಿವರ (ಶೀರ್ಷಿಕೆ)*" else "Emergency Need Summary*") },
                        placeholder = { Text("e.g. Need baby milk and dry food packets for 3 stranded people") },
                        colors = modernOutlinedTextFieldColors(EmergencyRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("req_title_input"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text(if (isKn) "ವಿವರಣೆ ಮತ್ತು ಪರಿಸ್ಥಿತಿ" else "Detailed Situation Description") },
                        placeholder = { Text("Mention water level, ground floor flooded, special medical issues...") },
                        colors = modernOutlinedTextFieldColors(EmergencyRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(104.dp).testTag("req_desc_input")
                    )

                    OutlinedTextField(
                        value = location,
                        onValueChange = {
                            location = it
                            if (it.isNotBlank()) locationError = false
                        },
                        isError = locationError,
                        supportingText = {
                            if (locationError) {
                                Text("Location / Landmark cannot be empty.", color = EmergencyRed)
                            }
                        },
                        label = { Text(if (isKn) "ಸ್ಥಳ / ವಿಳಾಸ*" else "Location / Landmark*") },
                        colors = modernOutlinedTextFieldColors(EmergencyRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("req_location_input")
                    )

                    OutlinedTextField(
                        value = peopleCount,
                        onValueChange = { peopleCount = it.filter { ch -> ch.isDigit() } },
                        label = { Text(if (isKn) "ಸಂತ್ರಸ್ತರ ಸಂಖ್ಯೆ" else "Number of Affected People") },
                        colors = modernOutlinedTextFieldColors(EmergencyRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("req_people_input")
                    )
                }
            }

            // Severity Chips
            Text(
                text = if (isKn) "ತುರ್ತು ಮಟ್ಟ (Severity)" else "Priority Level",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall,
                color = Slate900
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(EmergencySeverity.entries) { sev ->
                    val isSelected = severity == sev
                    val sevColor = Color(sev.colorHex)
                    FilterChip(
                        selected = isSelected,
                        onClick = { severity = sev },
                        label = {
                            Text(
                                sev.label,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = modernFilterChipColors(
                            accentColor = sevColor,
                            accentContainer = sevColor.copy(alpha = 0.14f),
                            accentDark = sevColor
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = Slate200,
                            selectedBorderColor = sevColor
                        ),
                        modifier = Modifier.testTag("req_sev_${sev.name}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    var hasError = false
                    if (title.isBlank()) {
                        titleError = true
                        hasError = true
                    }
                    if (location.isBlank()) {
                        locationError = true
                        hasError = true
                    }
                    if (hasError) return@Button

                    val now = System.currentTimeMillis()
                    if (now - lastSubmissionTime < 10000L) {
                        Toast.makeText(context, "Request recently submitted. Please wait before submitting duplicates.", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    val req = viewModel.submitHelpRequest(
                        description = "$title: $description (People: ${peopleCount.ifBlank { "1" }})",
                        address = location
                    )
                    lastSubmittedId = req.id
                    lastSubmissionTime = now
                    submitted = true
                },
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("req_submit_button"),
                colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.AddAlert, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isKn) "ವಿನಂತಿ ಸಲ್ಲಿಸಿ (Submit SOS)" else "SUBMIT EMERGENCY REQUEST",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}
