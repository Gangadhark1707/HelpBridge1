package com.example.ui.screens.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.HelpCategory
import com.example.ui.theme.*
import com.example.ui.viewmodel.HelpBridgeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NgoDashboardScreen(
    viewModel: HelpBridgeViewModel,
    onBack: () -> Unit
) {
    val ngos by viewModel.ngos.collectAsState()
    val resources by viewModel.resources.collectAsState()
    val requests by viewModel.helpRequests.collectAsState()

    var showAddResourceDialog by remember { mutableStateOf(false) }
    var newResourceType by remember { mutableStateOf("") }
    var newQuantity by remember { mutableStateOf("500") }
    var newUnit by remember { mutableStateOf("packets") }
    var selectedCategory by remember { mutableStateOf(HelpCategory.FOOD) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("NGO Command Panel", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)) },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("ngo_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        IconButton(onClick = { showAddResourceDialog = true }, modifier = Modifier.testTag("add_resource_btn")) {
                            Icon(Icons.Default.AddBox, contentDescription = "Add Resource", tint = TealPrimary)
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
            // Modern Gradient NGO Overview Card
            item {
                val currentNgo = ngos.firstOrNull()
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth().testTag("ngo_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(HeroNavyStart, HeroSlateMid, TealDark)))
                            .padding(16.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = currentNgo?.name ?: "Akshaya Patra Relief Command",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    color = ModernGreen,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "VERIFIED NGO",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Services: ${currentNgo?.services?.joinToString(", ") ?: "Meal Distribution, Water Logistics"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                            Text(
                                text = "Capacity: ${currentNgo?.capacity ?: 10000} beneficiaries/day • ${currentNgo?.phone ?: "+91 80 2314 4455"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                    }
                }
            }

            // Managed Resource Inventories
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Managed Relief Stocks (${resources.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Slate900
                    )
                    TextButton(onClick = { showAddResourceDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = TealPrimary)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Stock", color = TealPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }

            items(resources) { res ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Slate200),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("ngo_res_${res.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = res.resourceType,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Slate900
                            )
                            Text(
                                text = "${res.organization} • ${res.location}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500
                            )
                        }
                        Surface(
                            color = TealContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "${res.quantity} ${res.unit}",
                                color = TealDark,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // NGO Assigned Distress Requests
            item {
                Text(
                    text = "Assigned Disaster Requests",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Slate900
                )
            }

            items(requests.take(3)) { req ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Slate200),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = req.id, fontWeight = FontWeight.Bold, color = TealPrimary)
                            Text(
                                text = req.status,
                                color = if (req.status == "Resolved") ModernGreen else AmberWarning,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = req.description, style = MaterialTheme.typography.bodyMedium, color = Slate900)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { viewModel.updateRequestStatus(req.id, "Dispatched") },
                                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Dispatch Supplies", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { viewModel.updateRequestStatus(req.id, "Resolved") },
                                border = BorderStroke(1.dp, Slate300),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Mark Completed", fontSize = 11.sp, color = Slate700)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddResourceDialog) {
        AlertDialog(
            containerColor = Color.White,
            onDismissRequest = { showAddResourceDialog = false },
            title = { Text("Add Relief Resource Stock") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newResourceType,
                        onValueChange = { newResourceType = it },
                        label = { Text("Resource Name (e.g. Baby Milk Packs)") },
                        colors = modernOutlinedTextFieldColors()
                    )
                    OutlinedTextField(
                        value = newQuantity,
                        onValueChange = { newQuantity = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Quantity") },
                        colors = modernOutlinedTextFieldColors()
                    )
                    OutlinedTextField(
                        value = newUnit,
                        onValueChange = { newUnit = it },
                        label = { Text("Unit (packets, cans, kits)") },
                        colors = modernOutlinedTextFieldColors()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newResourceType.isNotBlank()) {
                            viewModel.addResourceStock(
                                type = newResourceType,
                                category = selectedCategory,
                                quantity = newQuantity.toIntOrNull() ?: 100,
                                unit = newUnit,
                                location = "Central Warehouse Hub"
                            )
                            showAddResourceDialog = false
                            newResourceType = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
                ) {
                    Text("Add to Inventory")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddResourceDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
