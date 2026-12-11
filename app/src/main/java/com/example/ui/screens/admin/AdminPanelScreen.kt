package com.example.ui.screens.admin

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AdminPermissionRequest
import com.example.data.model.CategoryItem
import com.example.data.model.HelpRequest
import com.example.data.model.User
import com.example.ui.theme.*
import com.example.ui.viewmodel.HelpBridgeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    viewModel: HelpBridgeViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val currentUser by viewModel.currentUser.collectAsState()
    val isSuperAdmin = currentUser.email.equals(viewModel.SUPER_ADMIN_EMAIL, ignoreCase = true)

    if (!viewModel.isUserAdmin()) {
        AdminRestrictedNotice(
            title = "Admin Command Panel",
            currentRole = currentUser.role.roleName,
            onBack = onBack
        )
        return
    }

    val analytics by viewModel.analytics.collectAsState()
    val requests by viewModel.helpRequests.collectAsState()
    val volunteers by viewModel.volunteers.collectAsState()
    val ngos by viewModel.ngos.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val complaints by viewModel.complaints.collectAsState()
    val feedbackList by viewModel.feedbackList.collectAsState()
    val auditLogs by viewModel.auditLogs.collectAsState()
    val usersVault by viewModel.allUsersVault.collectAsState()
    val adminRequests by viewModel.adminPermissionRequests.collectAsState()

    var selectedAdminTab by remember { mutableStateOf(0) } // 0=Analytics, 1=Requests, 2=Volunteers, 3=NGOs, 4=Categories, 5=Governance, 6=Excel Vault

    // Request Management Filters, Sort & Pagination
    var reqSearch by remember { mutableStateOf("") }
    var reqStatusFilter by remember { mutableStateOf("ALL") }
    var reqSortBy by remember { mutableStateOf("Newest") }
    var reqPage by remember { mutableStateOf(0) }
    var requestToDelete by remember { mutableStateOf<HelpRequest?>(null) }

    // Volunteer & User search/dialogs
    var volSearch by remember { mutableStateOf("") }
    var userSearch by remember { mutableStateOf("") }
    var userToToggle by remember { mutableStateOf<User?>(null) }

    // Category CRUD dialogs
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var categoryToEdit by remember { mutableStateOf<CategoryItem?>(null) }
    var categoryToDelete by remember { mutableStateOf<CategoryItem?>(null) }

    fun shareExcelCsv() {
        val csvData = viewModel.exportUsersToCsv()
        clipboardManager.setText(AnnotatedString(csvData))
        try {
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, csvData)
                putExtra(Intent.EXTRA_SUBJECT, "HelpBridge_Users_Personal_Data_Vault.csv")
                type = "text/csv"
            }
            context.startActivity(Intent.createChooser(sendIntent, "Export User Vault Excel Spreadsheet (.csv)"))
        } catch (e: Exception) {
            Toast.makeText(context, "Copied CSV to Clipboard (Open in Excel or Sheets)", Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Admin Master Panel", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("admin_panel_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        if (isSuperAdmin) {
                            FilledTonalButton(
                                onClick = { shareExcelCsv() },
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = ModernGreenLight,
                                    contentColor = Color(0xFF166534)
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.padding(end = 8.dp).testTag("top_bar_export_excel_btn")
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Excel Sheet", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    },
                    colors = modernTopBarColors()
                )
                HorizontalDivider(thickness = 1.dp, color = Slate200)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            // Super Admin Authorization Banner for Gangadhar
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().testTag("super_admin_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(HeroNavyStart, HeroSlateMid, EmergencyRedDark)
                                )
                            )
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Super Admin: Gangadhar Koti",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(color = EmergencyRed, shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        text = "ONLY AUTHORIZED",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "gangadharkoti725@gmail.com • Live database stats, moderation, categories, governance & vault.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            // Scrollable Tab Bar covering all Admin modules
            item {
                val tabs = listOf(
                    "Analytics",
                    "Requests (${requests.size})",
                    "Volunteers (${volunteers.size})",
                    "NGOs (${ngos.size})",
                    "Categories (${categories.size})",
                    "Governance (${complaints.size})",
                    "Users & Excel (${usersVault.size})"
                )
                ScrollableTabRow(
                    selectedTabIndex = selectedAdminTab,
                    containerColor = Color.White,
                    contentColor = TealPrimary,
                    edgePadding = 4.dp,
                    indicator = { tabPositions ->
                        if (selectedAdminTab < tabPositions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[selectedAdminTab]),
                                height = 3.dp,
                                color = if (selectedAdminTab == 6) EmergencyRed else TealPrimary
                            )
                        }
                    },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, Slate200, RoundedCornerShape(12.dp))
                ) {
                    tabs.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedAdminTab == idx,
                            onClick = { selectedAdminTab = idx },
                            text = {
                                Text(
                                    text = title,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedAdminTab == idx) {
                                        if (idx == 6) EmergencyRed else TealPrimary
                                    } else Slate600
                                )
                            }
                        )
                    }
                }
            }

            when (selectedAdminTab) {
                // Tab 0: Live Analytics & Charts
                0 -> {
                    item {
                        AdminAnalyticsSection(analytics = analytics, auditLogs = auditLogs)
                    }
                }

                // Tab 1: Requests (Search, Filter, Sort, Pagination, Approve/Reject/Remove)
                1 -> {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = reqSearch,
                                onValueChange = { reqSearch = it; reqPage = 0 },
                                placeholder = { Text("Search requests by ID, title, requester or location...") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TealPrimary) },
                                colors = modernOutlinedTextFieldColors(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("admin_req_search")
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(listOf("ALL", "Pending", "Available", "Accepted", "In Progress", "Completed", "Rejected", "Cancelled")) { st ->
                                    FilterChip(
                                        selected = reqStatusFilter == st,
                                        onClick = { reqStatusFilter = st; reqPage = 0 },
                                        colors = modernFilterChipColors(),
                                        label = { Text(st, fontSize = 11.sp) }
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Sort:", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Slate700)
                                listOf("Newest", "Urgency", "Title").forEach { sortKey ->
                                    FilterChip(
                                        selected = reqSortBy == sortKey,
                                        onClick = { reqSortBy = sortKey; reqPage = 0 },
                                        colors = modernFilterChipColors(),
                                        label = { Text(sortKey, fontSize = 11.sp) }
                                    )
                                }
                            }
                        }
                    }

                    val filtered = requests.filter { r ->
                        val matchQ = reqSearch.isBlank() ||
                                r.id.contains(reqSearch, true) ||
                                r.title.contains(reqSearch, true) ||
                                r.description.contains(reqSearch, true) ||
                                r.requesterName.contains(reqSearch, true) ||
                                r.address.contains(reqSearch, true)
                        val matchSt = reqStatusFilter == "ALL" || r.status.equals(reqStatusFilter, true)
                        matchQ && matchSt
                    }
                    val sorted = when (reqSortBy) {
                        "Urgency" -> filtered.sortedByDescending { it.urgency.ordinal }
                        "Title" -> filtered.sortedBy { it.title.ifBlank { it.category.displayName } }
                        else -> filtered.sortedByDescending { it.createdAt }
                    }
                    val pageSize = 5
                    val totalPages = ((sorted.size + pageSize - 1) / pageSize).coerceAtLeast(1)
                    val safePage = reqPage.coerceIn(0, totalPages - 1)
                    val pageItems = sorted.drop(safePage * pageSize).take(pageSize)

                    items(pageItems, key = { it.id }) { req ->
                        AdminRequestManagementCard(
                            req = req,
                            onApprove = { viewModel.approveHelpRequest(req.id) },
                            onReject = { viewModel.rejectHelpRequest(req.id) },
                            onDelete = { requestToDelete = req }
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { if (safePage > 0) reqPage = safePage - 1 },
                                enabled = safePage > 0,
                                shape = RoundedCornerShape(10.dp)
                            ) { Text("Previous") }
                            Text(
                                text = "Page ${safePage + 1} of $totalPages (${sorted.size} requests)",
                                style = MaterialTheme.typography.labelMedium,
                                color = Slate600
                            )
                            OutlinedButton(
                                onClick = { if (safePage + 1 < totalPages) reqPage = safePage + 1 },
                                enabled = safePage + 1 < totalPages,
                                shape = RoundedCornerShape(10.dp)
                            ) { Text("Next") }
                        }
                    }
                }

                // Tab 2: Volunteers
                2 -> {
                    item {
                        OutlinedTextField(
                            value = volSearch,
                            onValueChange = { volSearch = it },
                            placeholder = { Text("Search volunteers by name, skill, or location...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ModernBlue) },
                            colors = modernOutlinedTextFieldColors(ModernBlue),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    val filteredVols = volunteers.filter {
                        volSearch.isBlank() ||
                                it.name.contains(volSearch, true) ||
                                it.location.contains(volSearch, true) ||
                                it.skills.any { s -> s.contains(volSearch, true) }
                    }
                    items(filteredVols, key = { it.id }) { vol ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Slate200),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = vol.name, fontWeight = FontWeight.Bold, color = Slate900)
                                    Text(text = "★ ${vol.rating} • ${vol.completedTasksCount} done", fontWeight = FontWeight.Bold, color = AmberWarning)
                                }
                                Text(text = "Skills: ${vol.skills.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = Slate600)
                                Text(text = "${vol.availability} • ${vol.location} • ${vol.phone}", style = MaterialTheme.typography.bodySmall, color = Slate600)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = if (vol.isVerified) ModernGreenLight else AmberLight,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = if (vol.isVerified) "VERIFIED RESPONDER" else "UNVERIFIED",
                                            color = if (vol.isVerified) ModernGreen else AmberWarning,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    TextButton(onClick = { viewModel.toggleVolunteerVerified(vol.id) }) {
                                        Text(if (vol.isVerified) "Revoke Verify" else "Verify Volunteer", color = TealPrimary, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Tab 3: NGOs
                3 -> {
                    items(ngos, key = { it.id }) { ngo ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Slate200),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = ngo.name, fontWeight = FontWeight.Bold, color = Slate900, modifier = Modifier.weight(1f))
                                    Text(text = "Capacity: ${ngo.capacity}", fontWeight = FontWeight.Bold, color = TealPrimary)
                                }
                                Text(text = "Services: ${ngo.services.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = Slate600)
                                Text(text = "Location: ${ngo.location} • ${ngo.phone}", style = MaterialTheme.typography.bodySmall, color = Slate600)
                            }
                        }
                    }
                }

                // Tab 4: Categories CRUD
                4 -> {
                    item {
                        Button(
                            onClick = { showAddCategoryDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("admin_add_category_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add New Help Category", fontWeight = FontWeight.Bold)
                        }
                    }
                    items(categories, key = { it.id }) { cat ->
                        AdminCategoryManagementCard(
                            cat = cat,
                            onEdit = { categoryToEdit = cat },
                            onToggleActive = { viewModel.updateCategory(cat.id, cat.name, cat.description, !cat.isActive) },
                            onDelete = { categoryToDelete = cat }
                        )
                    }
                }

                // Tab 5: Governance (Complaints & Volunteer Feedback)
                5 -> {
                    item {
                        Text(
                            text = "Complaints & Grievances (${complaints.size})",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Slate900
                        )
                    }
                    items(complaints, key = { it.id }) { cmp ->
                        AdminComplaintGovernanceCard(
                            cmp = cmp,
                            onUpdateStatus = { st, resp -> viewModel.updateComplaintStatus(cmp.id, st, resp) }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Volunteer Ratings & Feedback (${feedbackList.size})",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Slate900
                        )
                    }
                    items(feedbackList, key = { it.id }) { fb ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Slate200),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${fb.volunteerName} • ${fb.requestId}", fontWeight = FontWeight.Bold, color = Slate900)
                                    Text("★ ${fb.rating}/5", fontWeight = FontWeight.Bold, color = AmberWarning)
                                }
                                Text("\"${fb.comment}\"", style = MaterialTheme.typography.bodySmall, color = Slate700)
                                Text("Submitted by ${fb.seekerName}", fontSize = 11.sp, color = Slate500)
                            }
                        }
                    }
                }

                // Tab 6: Excel Sheet & Personal Data Vault + User Active Controls
                6 -> {
                    item {
                        ExcelSpreadsheetView(viewModel = viewModel)
                    }

                    if (adminRequests.isNotEmpty()) {
                        item {
                            Text(
                                text = "Pending Admin Permission Requests (${adminRequests.size})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Slate900
                            )
                        }
                        items(adminRequests, key = { it.id }) { req ->
                            AdminPermissionRequestCard(
                                request = req,
                                onApprove = { viewModel.approveAdminPermission(req.id) },
                                onReject = { viewModel.rejectAdminPermission(req.id) }
                            )
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = userSearch,
                            onValueChange = { userSearch = it },
                            placeholder = { Text("Search users by name, email, phone, or role...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TealPrimary) },
                            colors = modernOutlinedTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    val filteredUsers = usersVault.filter {
                        userSearch.isBlank() ||
                                it.name.contains(userSearch, true) ||
                                it.email.contains(userSearch, true) ||
                                it.phone.contains(userSearch, true) ||
                                it.role.displayName.contains(userSearch, true)
                    }
                    items(filteredUsers, key = { it.id }) { user ->
                        UserPersonalDataVaultCard(
                            user = user,
                            isSuperAdminEmail = user.email.equals(viewModel.SUPER_ADMIN_EMAIL, true),
                            onToggleActive = { userToToggle = user }
                        )
                    }
                }
            }
        }
    }

    // Confirmation Dialogs
    requestToDelete?.let { target ->
        AlertDialog(
            containerColor = Color.White,
            onDismissRequest = { requestToDelete = null },
            title = { Text("Remove Request #${target.id}?", fontWeight = FontWeight.Bold) },
            text = { Text("Permanently remove this help request from the platform?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteHelpRequest(target.id)
                        requestToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed)
                ) { Text("Remove") }
            },
            dismissButton = {
                TextButton(onClick = { requestToDelete = null }) { Text("Cancel") }
            }
        )
    }

    userToToggle?.let { target ->
        AlertDialog(
            containerColor = Color.White,
            onDismissRequest = { userToToggle = null },
            title = { Text(if (target.isActive) "Deactivate ${target.name}?" else "Activate ${target.name}?", fontWeight = FontWeight.Bold) },
            text = { Text("Confirm changing account access status for ${target.email}.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.toggleUserActiveStatus(target.id)
                        userToToggle = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = if (target.isActive) EmergencyRed else ModernGreen)
                ) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { userToToggle = null }) { Text("Cancel") }
            }
        )
    }

    if (showAddCategoryDialog) {
        var catName by remember { mutableStateOf("") }
        var catDesc by remember { mutableStateOf("") }
        AlertDialog(
            containerColor = Color.White,
            onDismissRequest = { showAddCategoryDialog = false },
            title = { Text("Add Help Category", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = catName, onValueChange = { catName = it }, label = { Text("Category Name*") }, colors = modernOutlinedTextFieldColors(), singleLine = true)
                    OutlinedTextField(value = catDesc, onValueChange = { catDesc = it }, label = { Text("Description") }, colors = modernOutlinedTextFieldColors())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (viewModel.addCategory(catName, catDesc)) showAddCategoryDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showAddCategoryDialog = false }) { Text("Cancel") }
            }
        )
    }

    categoryToEdit?.let { target ->
        var editName by remember(target.id) { mutableStateOf(target.name) }
        var editDesc by remember(target.id) { mutableStateOf(target.description) }
        AlertDialog(
            containerColor = Color.White,
            onDismissRequest = { categoryToEdit = null },
            title = { Text("Edit Category", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = editName, onValueChange = { editName = it }, label = { Text("Category Name*") }, colors = modernOutlinedTextFieldColors(), singleLine = true)
                    OutlinedTextField(value = editDesc, onValueChange = { editDesc = it }, label = { Text("Description") }, colors = modernOutlinedTextFieldColors())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (viewModel.updateCategory(target.id, editName, editDesc, target.isActive)) categoryToEdit = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { categoryToEdit = null }) { Text("Cancel") }
            }
        )
    }

    categoryToDelete?.let { target ->
        AlertDialog(
            containerColor = Color.White,
            onDismissRequest = { categoryToDelete = null },
            title = { Text("Delete Category '${target.name}'?", fontWeight = FontWeight.Bold) },
            text = { Text("Existing requests stay intact, and this category will be removed from the catalog.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteCategory(target.id)
                        categoryToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { categoryToDelete = null }) { Text("Keep") }
            }
        )
    }
}

@Composable
private fun AdminPermissionRequestCard(
    request: AdminPermissionRequest,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFFF59E0B)),
        modifier = Modifier.fillMaxWidth().testTag("admin_request_${request.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${request.applicantName} (${request.applicantEmail})",
                    fontWeight = FontWeight.Bold,
                    color = Slate900,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = when (request.status) {
                        "APPROVED" -> Color(0xFFDCFCE7)
                        "REJECTED" -> Color(0xFFFFE4E6)
                        else -> Color(0xFFFEF3C7)
                    },
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = request.status.replace("_", " "),
                        color = when (request.status) {
                            "APPROVED" -> Color(0xFF15803D)
                            "REJECTED" -> EmergencyRed
                            else -> Color(0xFFB45309)
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "${request.applicantPhone} • Requested: ${request.requestedAt}", style = MaterialTheme.typography.labelSmall, color = Slate700)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "\"${request.reason}\"", style = MaterialTheme.typography.bodySmall, color = Slate900)
            if (request.status == "PENDING_GANGADHAR_APPROVAL") {
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    OutlinedButton(onClick = onReject, shape = RoundedCornerShape(8.dp), modifier = Modifier.height(36.dp)) {
                        Text("Deny", color = EmergencyRed, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onApprove,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(36.dp)
                    ) { Text("Authorize Admin", fontSize = 12.sp) }
                }
            }
        }
    }
}

@Composable
private fun UserPersonalDataVaultCard(
    user: User,
    isSuperAdminEmail: Boolean,
    onToggleActive: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Slate200),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("user_vault_${user.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Slate900
                    )
                    Text(
                        text = "${user.email} • ${user.phone}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate700
                    )
                }
                Surface(color = Color(user.role.badgeColorHex), shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = user.role.displayName.uppercase(),
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = Slate200)
            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(color = Color(0xFFFEF2F2), shape = RoundedCornerShape(6.dp), modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(text = "Blood Group", style = MaterialTheme.typography.labelSmall, color = Slate700)
                        Text(text = user.personalData.bloodGroup, fontWeight = FontWeight.Bold, color = EmergencyRed, fontSize = 13.sp)
                    }
                }
                Surface(color = Color(0xFFF1F5F9), shape = RoundedCornerShape(6.dp), modifier = Modifier.weight(2f)) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(text = "Next-of-Kin Emergency Contact", style = MaterialTheme.typography.labelSmall, color = Slate700)
                        Text(
                            text = "${user.personalData.emergencyContactName} (${user.personalData.emergencyContactPhone})",
                            fontWeight = FontWeight.SemiBold,
                            color = Slate900,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Zone: ${user.location} • ${if (user.isActive) "Active" else "Deactivated"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (user.isActive) Slate700 else EmergencyRed
                )
                if (!isSuperAdminEmail) {
                    TextButton(onClick = onToggleActive) {
                        Text(
                            text = if (user.isActive) "Deactivate" else "Activate",
                            color = if (user.isActive) EmergencyRed else ModernGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
