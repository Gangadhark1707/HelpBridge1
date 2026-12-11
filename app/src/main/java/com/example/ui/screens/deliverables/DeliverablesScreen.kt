package com.example.ui.screens.deliverables

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.HelpBridgeViewModel

import com.example.ui.screens.admin.AdminRestrictedNotice

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeliverablesScreen(
    viewModel: HelpBridgeViewModel,
    onBack: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    if (!viewModel.isUserAdmin()) {
        AdminRestrictedNotice(
            title = "Deliverables & SQL Architecture",
            currentRole = currentUser.role.roleName,
            onBack = onBack
        )
        return
    }

    var selectedTab by remember { mutableStateOf(0) } // 0: SQL, 1: Deployment, 2: API, 3: Security

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Deliverables & SQL Architecture", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("deliv_back_button")) {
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
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = ModernBlue,
                indicator = { tabPositions ->
                    if (selectedTab < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            height = 4.dp,
                            color = ModernBlue
                        )
                    }
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, Slate200, RoundedCornerShape(12.dp))
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("SQL (Phase 1)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (selectedTab == 0) ModernBlue else Slate700) })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Deploy (P18)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (selectedTab == 1) ModernBlue else Slate700) })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("API (P19)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (selectedTab == 2) ModernBlue else Slate700) })
                Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text("Security (P16)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (selectedTab == 3) ModernBlue else Slate700) })
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        item {
                            DocCodeViewer(
                                title = "Production Relational SQL DDL Script (PostgreSQL)",
                                subtitle = "Complete entity tables: users, help_requests, volunteers, ngos, resources, fraud_audit_logs.",
                                code = viewModel.sqlScript
                            )
                        }
                    }
                    1 -> {
                        item {
                            DocCodeViewer(
                                title = "Cloud Deployment Architecture (Phase 18)",
                                subtitle = "Comprehensive deployment targets: Render, Railway, AWS ECS, and Bare-Metal VPS Docker-Compose.",
                                code = viewModel.deploymentDoc
                            )
                        }
                    }
                    2 -> {
                        item {
                            DocCodeViewer(
                                title = "OpenAPI REST Endpoints & Contracts (Phase 19)",
                                subtitle = "Specification for Auth, Help Requests, Triage, and Geolocation Matching APIs.",
                                code = viewModel.apiDoc
                            )
                        }
                    }
                    3 -> {
                        item {
                            DocCodeViewer(
                                title = "Security Architecture & Hardening (Phase 16)",
                                subtitle = "JWT tokens, SHA-256 password hashing, SQL injection prevention, and zero-trust data boundaries.",
                                code = """
-- SECURITY SPECIFICATION & HARDENING (PHASE 16)

1. JWT Authentication:
   - Algorithm: HMAC-SHA256 (HS256)
   - Expiration: 24 Hours
   - Token Claims: { sub: user_id, email: user_email, role: user_role, iat, exp }
   - Zero-Knowledge Header Bearer Token verified per API interaction.

2. Password Hashing:
   - Algorithm: SHA-256 with Cryptographic Salt per User
   - Passwords stored exclusively as one-way digests; plain text never persisted.

3. SQL Injection Defense:
   - 100% Parameterized queries and ORM Prepared Statements.
   - Dynamic raw SQL string concatenation strictly prohibited.

4. Cross-Site Scripting (XSS) & Input Sanitization:
   - HTML-escaping of all user emergency descriptions before rendering.
   - Strict Content Security Policy (CSP) headers enabled on reverse proxies.
                                """.trimIndent()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DocCodeViewer(
    title: String,
    subtitle: String,
    code: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Slate900)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = Slate700)
            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                color = Slate900,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = code,
                    color = Color(0xFFE2E8F0),
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, fontSize = 11.sp, lineHeight = 16.sp),
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    }
}
