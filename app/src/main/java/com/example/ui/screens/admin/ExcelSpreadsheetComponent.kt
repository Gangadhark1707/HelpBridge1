package com.example.ui.screens.admin

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.User
import com.example.ui.theme.*
import com.example.ui.viewmodel.HelpBridgeViewModel

// Excel Brand Colors
val ExcelGreenDark = Color(0xFF107C41)
val ExcelGreenLight = Color(0xFFE8F5E9)
val ExcelHeaderBg = Color(0xFF217346)
val ExcelBorderColor = Color(0xFF64748B)
val ExcelGridLine = Color(0xFF94A3B8)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExcelSpreadsheetView(
    viewModel: HelpBridgeViewModel,
    modifier: Modifier = Modifier,
    onClose: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val currentUser by viewModel.currentUser.collectAsState()
    val isGangadhar = currentUser.email.equals(viewModel.SUPER_ADMIN_EMAIL, ignoreCase = true)

    if (!isGangadhar) {
        AdminRestrictedNotice(
            title = "Excel User Vault & Personal Data",
            currentRole = currentUser.role.displayName,
            onBack = { onClose?.invoke() }
        )
        return
    }

    val usersVault by viewModel.allUsersVault.collectAsState()
    val adminRequests by viewModel.adminPermissionRequests.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedRoleFilter by remember { mutableStateOf<String?>(null) }
    var showRawCsvDialog by remember { mutableStateOf(false) }

    val filteredUsers = remember(usersVault, searchQuery, selectedRoleFilter) {
        usersVault.filter { u ->
            val matchesQuery = searchQuery.isBlank() ||
                    u.name.contains(searchQuery, ignoreCase = true) ||
                    u.email.contains(searchQuery, ignoreCase = true) ||
                    u.phone.contains(searchQuery, ignoreCase = true) ||
                    u.location.contains(searchQuery, ignoreCase = true) ||
                    u.personalData.bloodGroup.contains(searchQuery, ignoreCase = true) ||
                    u.personalData.emergencyContactName.contains(searchQuery, ignoreCase = true)

            val matchesRole = selectedRoleFilter == null || u.role.displayName.equals(selectedRoleFilter, ignoreCase = true)
            matchesQuery && matchesRole
        }
    }

    fun shareExcelFile() {
        val csvData = viewModel.exportUsersToCsv()
        clipboardManager.setText(AnnotatedString(csvData))
        try {
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, csvData)
                putExtra(Intent.EXTRA_SUBJECT, "HelpBridge_Users_Registry_Gangadhar.csv")
                type = "text/csv"
            }
            val shareIntent = Intent.createChooser(sendIntent, "Export to Excel / Google Sheets")
            context.startActivity(shareIntent)
        } catch (e: Exception) {
            Toast.makeText(context, "Excel CSV copied to clipboard", Toast.LENGTH_SHORT).show()
        }
    }

    fun copyTsvData() {
        val tsvData = viewModel.exportUsersToTsv()
        clipboardManager.setText(AnnotatedString(tsvData))
        Toast.makeText(context, "Copied spreadsheet grid to clipboard (Ready to paste in Excel)", Toast.LENGTH_LONG).show()
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, ExcelGreenDark),
        modifier = modifier.fillMaxWidth().testTag("excel_spreadsheet_component")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Excel Ribbon Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ExcelHeaderBg, RoundedCornerShape(10.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(Color.White, RoundedCornerShape(6.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "XLS",
                            color = ExcelGreenDark,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "HelpBridge_User_Registry.xlsx",
                            color = Color.White,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Super Admin Gangadhar (gangadharkoti725@gmail.com) • Confidential Master Registry",
                            color = Color(0xFFDCFCE7),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                        )
                    }
                }

                if (onClose != null) {
                    IconButton(onClick = onClose, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Toolbar (Export / Copy / Preview)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { shareExcelFile() },
                    colors = ButtonDefaults.buttonColors(containerColor = ExcelGreenDark),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1.3f).height(42.dp).testTag("excel_share_button")
                ) {
                    Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Export Excel (.csv)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                FilledTonalButton(
                    onClick = { copyTsvData() },
                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = ExcelGreenLight, contentColor = ExcelGreenDark),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).height(42.dp).testTag("excel_copy_grid_button")
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy Grid", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { showRawCsvDialog = true },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(42.dp).testTag("excel_view_raw_button")
                ) {
                    Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(15.dp))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick Stats Counter Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ExcelStatBadge(title = "Total Vault", count = usersVault.size, color = ExcelGreenDark, modifier = Modifier.weight(1f))
                ExcelStatBadge(title = "Citizens", count = usersVault.count { it.role.roleName == "user" }, color = TealPrimary, modifier = Modifier.weight(1f))
                ExcelStatBadge(title = "Volunteers", count = usersVault.count { it.role.roleName == "volunteer" }, color = Color(0xFF2563EB), modifier = Modifier.weight(1f))
                ExcelStatBadge(title = "Pending Req", count = adminRequests.count { it.status == "PENDING_GANGADHAR_APPROVAL" }, color = EmergencyRed, modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Search Bar & Role Filter Row
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search spreadsheet (Name, Email, Phone, City, Blood Grp)") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ExcelGreenDark) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                colors = modernOutlinedTextFieldColors(ExcelGreenDark),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("excel_search_input")
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Spreadsheet Role Filter Chips
            val excelChipColors = modernFilterChipColors(
                accentColor = ExcelGreenDark,
                accentContainer = ExcelGreenLight,
                accentDark = ExcelGreenDark
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = selectedRoleFilter == null,
                    onClick = { selectedRoleFilter = null },
                    colors = excelChipColors,
                    border = FilterChipDefaults.filterChipBorder(enabled = true, selected = selectedRoleFilter == null, borderColor = Slate200, selectedBorderColor = ExcelGreenDark),
                    label = { Text("All (${usersVault.size})", fontSize = 11.sp) }
                )
                FilterChip(
                    selected = selectedRoleFilter == "Citizen",
                    onClick = { selectedRoleFilter = if (selectedRoleFilter == "Citizen") null else "Citizen" },
                    colors = excelChipColors,
                    border = FilterChipDefaults.filterChipBorder(enabled = true, selected = selectedRoleFilter == "Citizen", borderColor = Slate200, selectedBorderColor = ExcelGreenDark),
                    label = { Text("Citizen", fontSize = 11.sp) }
                )
                FilterChip(
                    selected = selectedRoleFilter == "Volunteer",
                    onClick = { selectedRoleFilter = if (selectedRoleFilter == "Volunteer") null else "Volunteer" },
                    colors = excelChipColors,
                    border = FilterChipDefaults.filterChipBorder(enabled = true, selected = selectedRoleFilter == "Volunteer", borderColor = Slate200, selectedBorderColor = ExcelGreenDark),
                    label = { Text("Volunteer", fontSize = 11.sp) }
                )
                FilterChip(
                    selected = selectedRoleFilter == "Ngo",
                    onClick = { selectedRoleFilter = if (selectedRoleFilter == "Ngo") null else "Ngo" },
                    colors = excelChipColors,
                    border = FilterChipDefaults.filterChipBorder(enabled = true, selected = selectedRoleFilter == "Ngo", borderColor = Slate200, selectedBorderColor = ExcelGreenDark),
                    label = { Text("NGO", fontSize = 11.sp) }
                )
                FilterChip(
                    selected = selectedRoleFilter == "Admin",
                    onClick = { selectedRoleFilter = if (selectedRoleFilter == "Admin") null else "Admin" },
                    colors = excelChipColors,
                    border = FilterChipDefaults.filterChipBorder(enabled = true, selected = selectedRoleFilter == "Admin", borderColor = Slate200, selectedBorderColor = ExcelGreenDark),
                    label = { Text("Admin", fontSize = 11.sp) }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Interactive Spreadsheet Grid Table
            val horizontalScrollState = rememberScrollState()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .border(1.dp, ExcelBorderColor, RoundedCornerShape(8.dp))
                    .clip(RoundedCornerShape(8.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(horizontalScrollState)
                ) {
                    // Header Row (Column Labels like Excel)
                    Row(
                        modifier = Modifier
                            .background(Color(0xFFF1F5F9))
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ExcelHeaderCell(text = "#", width = 36.dp)
                        ExcelHeaderCell(text = "User ID", width = 90.dp)
                        ExcelHeaderCell(text = "Full Name", width = 140.dp)
                        ExcelHeaderCell(text = "Email Address", width = 180.dp)
                        ExcelHeaderCell(text = "Contact Phone", width = 130.dp)
                        ExcelHeaderCell(text = "Active Role", width = 100.dp)
                        ExcelHeaderCell(text = "City / Zone", width = 150.dp)
                        ExcelHeaderCell(text = "Blood Group", width = 85.dp)
                        ExcelHeaderCell(text = "Emergency Contact", width = 160.dp)
                        ExcelHeaderCell(text = "Emergency Phone", width = 130.dp)
                        ExcelHeaderCell(text = "Medical Notes / Allergies", width = 200.dp)
                        ExcelHeaderCell(text = "Home Address", width = 220.dp)
                        ExcelHeaderCell(text = "Masked Gov ID", width = 120.dp)
                        ExcelHeaderCell(text = "Sync Status", width = 160.dp)
                    }

                    HorizontalDivider(color = ExcelBorderColor, thickness = 1.dp)

                    // Data Rows
                    if (filteredUsers.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No matching user records found in spreadsheet.", color = Slate700, fontSize = 12.sp)
                        }
                    } else {
                        filteredUsers.forEachIndexed { index, user ->
                            val p = user.personalData
                            val rowBg = if (index % 2 == 0) Color.White else Color(0xFFF8FAFC)
                            Row(
                                modifier = Modifier
                                    .background(rowBg)
                                    .padding(vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ExcelDataCell(text = "${index + 1}", width = 36.dp, isBold = true, textColor = Slate700)
                                ExcelDataCell(text = user.id, width = 90.dp, textColor = TealPrimary)
                                ExcelDataCell(text = user.name, width = 140.dp, isBold = true)
                                ExcelDataCell(text = user.email, width = 180.dp)
                                ExcelDataCell(text = user.phone, width = 130.dp)
                                ExcelDataCell(
                                    text = user.role.displayName,
                                    width = 100.dp,
                                    textColor = when (user.role.roleName) {
                                        "admin" -> EmergencyRed
                                        "volunteer" -> Color(0xFF2563EB)
                                        "ngo" -> Color(0xFF7C3AED)
                                        else -> TealPrimary
                                    },
                                    isBold = true
                                )
                                ExcelDataCell(text = user.location, width = 150.dp)
                                ExcelDataCell(text = p.bloodGroup, width = 85.dp, isBold = true, textColor = EmergencyRed)
                                ExcelDataCell(text = p.emergencyContactName, width = 160.dp)
                                ExcelDataCell(text = p.emergencyContactPhone, width = 130.dp)
                                ExcelDataCell(text = p.medicalNotes.ifBlank { "None" }, width = 200.dp)
                                ExcelDataCell(text = p.homeAddress.ifBlank { "Not specified" }, width = 220.dp)
                                ExcelDataCell(text = p.maskedGovId.ifBlank { "Unlinked" }, width = 120.dp)
                                ExcelDataCell(text = p.lastSyncTime, width = 160.dp, textColor = Color(0xFF16A34A))
                            }
                            HorizontalDivider(color = ExcelGridLine, thickness = 1.dp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "💡 Horizontal and vertical scrollable. Only Super Admin Gangadhar can access or export this complete database record.",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                color = Slate700
            )
        }
    }

    if (showRawCsvDialog) {
        val csv = viewModel.exportUsersToCsv()
        AlertDialog(
            containerColor = Color.White,
            onDismissRequest = { showRawCsvDialog = false },
            title = { Text("Spreadsheet Raw Export Preview (.csv)", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("UTF-8 Delimited CSV for Microsoft Excel / Sheets:", style = MaterialTheme.typography.bodySmall, color = Slate700)
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = Slate900,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(220.dp)
                    ) {
                        Text(
                            text = csv,
                            color = Color(0xFFE2E8F0),
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, fontSize = 9.sp),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        shareExcelFile()
                        showRawCsvDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ExcelGreenDark)
                ) {
                    Text("Export & Share")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRawCsvDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun ExcelHeaderCell(text: String, width: androidx.compose.ui.unit.Dp) {
    Box(
        modifier = Modifier
            .width(width)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = Slate900,
            maxLines = 1
        )
    }
}

@Composable
private fun ExcelDataCell(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    isBold: Boolean = false,
    textColor: Color = Slate900
) {
    Box(
        modifier = Modifier
            .width(width)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = text,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            fontSize = 10.5.sp,
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
private fun ExcelStatBadge(
    title: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = color.copy(alpha = 0.09f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "$count", color = color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(text = title, color = Slate700, fontSize = 9.sp, maxLines = 1)
        }
    }
}
