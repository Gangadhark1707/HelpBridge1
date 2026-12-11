package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.HelpBridgeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackingScreen(
    viewModel: HelpBridgeViewModel,
    onBack: () -> Unit
) {
    val language by viewModel.currentLanguage.collectAsState()
    val stages by viewModel.stages.collectAsState()
    val requests by viewModel.helpRequests.collectAsState()
    val selectedId by viewModel.selectedTrackingRequestId.collectAsState()
    val activeReq = remember(requests, selectedId) {
        requests.firstOrNull { it.id == selectedId } ?: requests.firstOrNull()
    }
    val currentStageNumber = remember(stages) {
        stages.firstOrNull { it.isCurrent }?.stageNumber ?: stages.count { it.isCompleted }.coerceAtLeast(1)
    }
    val isKn = language == com.example.data.i18n.SupportedLanguage.KANNADA

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = if (isKn) "ಪರಿಹಾರ ವಿತರಣಾ ಟ್ರ್ಯಾಕಿಂಗ್" else "8-Stage Relief Tracking",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("tracking_back_button")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
            contentPadding = PaddingValues(top = 12.dp, bottom = 40.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, ModernBlue),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth().testTag("tracking_summary_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = activeReq?.let { "${it.id} • ${it.title.ifBlank { it.category.displayName }}" } ?: "No Active Request",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = ModernBlue,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = ModernBlue,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (isKn) "ಹಂತ $currentStageNumber/8" else "Stage $currentStageNumber/8",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        val volInfo = activeReq?.assignedVolunteerName?.takeIf { it.isNotBlank() }
                            ?: if (isKn) "ನಿಯೋಜನೆ ಬಾಕಿ ಇದೆ" else "Awaiting volunteer acceptance"
                        val etaInfo = activeReq?.volunteerEta?.takeIf { it.isNotBlank() } ?: "Real-time"
                        val addressInfo = activeReq?.address ?: "Bengaluru"
                        Text(
                            text = if (isKn)
                                "ಸ್ವಯಂಸೇವಕರು: $volInfo\nಸ್ಥಳ: $addressInfo • ETA: $etaInfo"
                            else
                                "Assigned Volunteer: $volInfo\nLocation: $addressInfo • Status: ${activeReq?.status ?: "Pending"} • ETA: $etaInfo",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate900
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.advanceTrackingStage() },
                            colors = ButtonDefaults.buttonColors(containerColor = ModernBlue),
                            modifier = Modifier.fillMaxWidth().testTag("advance_stage_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isKn) "ಮುಂದಿನ ಹಂತಕ್ಕೆ ಮುಂದುವರಿಯಿರಿ" else "ADVANCE NEXT STAGE")
                        }
                    }
                }
            }

            itemsIndexed(stages) { index, stage ->
                Row(
                    modifier = Modifier.fillMaxWidth().testTag("stage_row_${stage.stageNumber}"),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        stage.isCurrent -> AmberWarning
                                        stage.isCompleted -> ModernBlue
                                        else -> Slate300
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                stage.isCompleted -> {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                stage.isCurrent -> {
                                    Icon(
                                        imageVector = Icons.Default.HourglassTop,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                else -> {
                                    Text(
                                        text = "${stage.stageNumber}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Slate900
                                    )
                                }
                            }
                        }
                        if (index < stages.size - 1) {
                            // Bold, high-contrast, fully visible vertical line
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(52.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(
                                        when {
                                            stage.isCompleted -> ModernBlue
                                            stage.isCurrent -> AmberWarning
                                            else -> Slate300
                                        }
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.5.dp,
                            when {
                                stage.isCurrent -> AmberWarning
                                stage.isCompleted -> ModernBlue
                                else -> Slate200
                            }
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${stage.stageNumber}. ${if (isKn) stage.titleKn else stage.title}",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = if (stage.isCurrent) FontWeight.Bold else FontWeight.SemiBold
                                    ),
                                    color = if (stage.isCurrent) AmberWarning else if (stage.isCompleted) ModernBlue else Slate900
                                )
                                Text(
                                    text = stage.timestamp,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate700,
                                    fontSize = 11.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isKn) stage.descriptionKn else stage.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate700
                            )
                        }
                    }
                }
            }
        }
    }
}
