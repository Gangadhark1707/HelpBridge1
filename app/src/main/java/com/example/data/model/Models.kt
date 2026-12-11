package com.example.data.model

enum class UserRole(val displayName: String, val badgeColorHex: Long) {
    CITIZEN("Citizen", 0xFF0D9488),
    VOLUNTEER("Volunteer", 0xFF2563EB),
    NGO("NGO Coordinator", 0xFF7C3AED),
    ADMIN("District Admin", 0xFFDC2626)
}

data class PersonalData(
    val bloodGroup: String = "O+",
    val emergencyContactName: String = "Suresh Sharma (Spouse)",
    val emergencyContactPhone: String = "+91 98450 11223",
    val medicalNotes: String = "Asthmatic, carries salbutamol inhaler. No penicillin allergy.",
    val maskedGovId: String = "XXXX-XXXX-4921",
    val homeAddress: String = "Flat 402, Green Glen Layout, Bellandur, Bengaluru - 560103",
    val isEncryptedAndStored: Boolean = true,
    val lastSyncTime: String = "Just now (Encrypted AES-256)"
)

data class HelpBridgeUser(
    val uid: String = "",
    val displayName: String = "Relief Citizen",
    val email: String = "",
    val role: UserRole = UserRole.CITIZEN,
    val phone: String = "+91 98765 43210",
    val assignedZone: String = "Bengaluru Urban Zone",
    val personalData: PersonalData = PersonalData()
)

enum class EmergencySeverity(val label: String, val colorHex: Long) {
    CRITICAL("Immediate Rescue", 0xFFE11D48),
    HIGH("Urgent Medical / Food", 0xFFF97316),
    MEDIUM("Shelter / Supply Needed", 0xFFF59E0B),
    LOW("General Inquiry / Non-urgent", 0xFF10B981)
}

data class EmergencyRequest(
    val id: String = "",
    val userId: String = "",
    val requesterName: String = "",
    val requesterPhone: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "Medical", // Medical, Food & Water, Rescue, Shelter, Flood
    val severity: EmergencySeverity = EmergencySeverity.HIGH,
    val location: String = "Bengaluru Urban",
    val status: String = "Dispatched", // Open, Dispatched, In Progress, Resolved
    val createdAt: Long = System.currentTimeMillis(),
    val peopleCount: Int = 1
)

data class ReliefResource(
    val id: String = "",
    val title: String = "",
    val category: String = "Food", // Food, Water, Medicine, Shelter, Clothing
    val quantity: Int = 0,
    val unit: String = "packets",
    val location: String = "Indiranagar Relief Center",
    val contactNumber: String = "+91 80 2297 5555",
    val isAvailable: Boolean = true
)

data class TrackingStage(
    val stageNumber: Int,
    val title: String,
    val titleKn: String,
    val description: String,
    val descriptionKn: String,
    val isCompleted: Boolean,
    val isCurrent: Boolean,
    val timestamp: String
)

// Academic Deliverables
data class AcademicDeliverable(
    val id: String,
    val title: String,
    val category: String, // "System Architecture", "Triage Algorithm", "Security Specification", "Evaluation"
    val summary: String,
    val content: String,
    val keyPoints: List<String>
)

// Database Schema Documentation
data class SchemaField(
    val fieldName: String,
    val type: String,
    val constraints: String,
    val description: String
)

data class SchemaDefinition(
    val collectionName: String,
    val primaryKey: String,
    val purpose: String,
    val securityLevel: String,
    val fields: List<SchemaField>
)

// Admin & Fraud Console Models
enum class AnomalySeverity(val label: String, val colorHex: Long) {
    CRITICAL("Critical Fraud Risk", 0xFFDC2626),
    HIGH("Suspicious Activity", 0xFFF97316),
    MEDIUM("Moderate Deviation", 0xFFF59E0B),
    LOW("Informational Anomaly", 0xFF3B82F6)
}

enum class AnomalyStatus {
    FLAGGED,
    UNDER_REVIEW,
    BLOCKED,
    RESOLVED
}

data class FraudAnomaly(
    val id: String,
    val title: String,
    val anomalyType: String, // "Duplicate SOS Flood", "GPS Coordinate Spoof", "Relief Hoarding Pattern", "Sybil Volunteer Account"
    val severity: AnomalySeverity,
    val entityTarget: String,
    val detectionEngine: String,
    val timestamp: String,
    val description: String,
    var status: AnomalyStatus = AnomalyStatus.FLAGGED
)

data class AdminAuditLog(
    val id: String,
    val timestamp: String,
    val actor: String,
    val action: String,
    val target: String,
    val outcome: String
)

// In-App & System Notification Models
enum class NotificationType(val title: String) {
    EMERGENCY_ALERT("Emergency Alert"),
    STATUS_UPDATE("Status Update"),
    VOLUNTEER_ASSIGNMENT("Volunteer Assigned"),
    RELIEF_DISPATCH("Relief Dispatched"),
    NEW_MESSAGE("New Message"),
    FEEDBACK_RECEIVED("Feedback Received"),
    COMPLAINT_UPDATE("Complaint Update"),
    SYSTEM_INFO("System Notice")
}

data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val type: NotificationType = NotificationType.EMERGENCY_ALERT,
    val requestId: String? = null,
    val isRead: Boolean = false
)

