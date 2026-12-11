package com.example.data.model

import java.util.UUID

// PHASE 1: SQL & Core Entities
enum class RoleType(val roleName: String) {
    USER("user"),
    VOLUNTEER("volunteer"),
    NGO("ngo"),
    ADMIN("admin");

    val displayName: String get() = roleName.replaceFirstChar { it.uppercase() }
    val badgeColorHex: Long get() = when (this) {
        ADMIN -> 0xFFDC2626
        NGO -> 0xFF7C3AED
        VOLUNTEER -> 0xFF2563EB
        USER -> 0xFF0D9488
    }
}

data class User(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val email: String,
    val phone: String,
    val passwordHash: String = "",
    val role: RoleType = RoleType.USER,
    val location: String = "Bengaluru Urban",
    val latitude: Double = 12.9716,
    val longitude: Double = 77.5946,
    val isActive: Boolean = true,
    val personalData: PersonalData = PersonalData(),
    val createdAt: Long = System.currentTimeMillis()
) {
    val uid: String get() = id
    val displayName: String get() = name
    val assignedZone: String get() = location
}

enum class UrgencyLevel(val label: String, val colorHex: Long, val weight: Double) {
    CRITICAL("Critical", 0xFFE11D48, 1.0),
    HIGH("High", 0xFFF97316, 0.8),
    MEDIUM("Medium", 0xFFF59E0B, 0.5),
    LOW("Low", 0xFF10B981, 0.2)
}

enum class HelpCategory(val displayName: String, val iconName: String) {
    FOOD("Food Assistance", "restaurant"),
    TRANSPORTATION("Transportation", "directions_car"),
    ELDERLY_CARE("Elderly Care", "elderly"),
    DISABILITY_SUPPORT("Disability Support", "accessible"),
    EMERGENCY("Emergency Community Support", "warning"),
    SHELTER("Shelter & Relief Housing", "home"),
    OTHER("Other Community Needs", "volunteer_activism")
}

data class CategoryItem(
    val id: String = "CAT-" + UUID.randomUUID().toString().take(6).uppercase(),
    val name: String,
    val description: String,
    val isActive: Boolean = true
)

data class HelpRequest(
    val id: String = "REQ-" + (1000..9999).random(),
    val userId: String,
    val requesterName: String = "Citizen",
    val requesterPhone: String = "",
    val title: String = "",
    val category: HelpCategory = HelpCategory.EMERGENCY,
    val description: String,
    val urgency: UrgencyLevel = UrgencyLevel.HIGH,
    val latitude: Double = 12.9716,
    val longitude: Double = 77.5946,
    val address: String = "Bengaluru",
    val requiredDate: String = "Immediate",
    val contactPreference: String = "In-App & Phone",
    val imageUri: String? = null,
    val status: String = "Pending", // Pending, Approved, Available, Accepted, Dispatched, In Progress, Completed, Resolved, Rejected, Cancelled
    val statusHistory: List<String> = listOf("Pending"),
    val assignedVolunteerId: String? = null,
    val assignedVolunteerName: String? = null,
    val assignedVolunteerPhone: String? = null,
    val volunteerOfferType: String? = null,
    val volunteerEta: String? = null,
    val volunteerNotes: String? = null,
    val assignedNgoId: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

data class Volunteer(
    val id: String = "VOL-" + (100..999).random(),
    val userId: String,
    val name: String,
    val phone: String,
    val email: String,
    val skills: List<String> = listOf("First Aid", "Vehicle Driving", "Food Distribution"),
    val availability: String = "Available 24/7", // Available, Busy, On Call, Offline
    val location: String = "Indiranagar, Bengaluru",
    val latitude: Double = 12.9784,
    val longitude: Double = 77.6408,
    val rating: Double = 4.9,
    val completedTasksCount: Int = 0,
    val activeTasksCount: Int = 1,
    val isVerified: Boolean = true
)

data class Ngo(
    val id: String = "NGO-" + (100..999).random(),
    val name: String,
    val services: List<String> = listOf("Food Relief", "Medical Kits", "Emergency Shelter"),
    val location: String = "Rajajinagar, Bengaluru",
    val latitude: Double = 12.9982,
    val longitude: Double = 77.5530,
    val phone: String = "+91 80 2314 4455",
    val email: String = "contact@akshayapatra.org",
    val verified: Boolean = true,
    val capacity: Int = 5000
)

data class ResourceItem(
    val id: String = "RES-" + (100..999).random(),
    val resourceType: String,
    val category: HelpCategory = HelpCategory.FOOD,
    val organization: String,
    val location: String,
    val latitude: Double = 12.9716,
    val longitude: Double = 77.5946,
    val availability: Boolean = true,
    val quantity: Int = 150,
    val unit: String = "units"
)

data class MatchCandidate(
    val candidateType: String, // "Volunteer" or "NGO" or "Resource"
    val id: String,
    val name: String,
    val categoryOrSkill: String,
    val distanceKm: Double,
    val matchScorePercent: Int,
    val contact: String,
    val location: String
)

data class NlpNeedResult(
    val category: HelpCategory,
    val urgency: UrgencyLevel,
    val confidence: Double,
    val reasoning: String,
    val extractedKeywords: List<String>
)

data class PlatformAnalytics(
    val totalUsers: Int = 0,
    val totalRequests: Int = 0,
    val pendingRequests: Int = 0,
    val availableRequests: Int = 0,
    val activeRequests: Int = 0,
    val resolvedRequests: Int = 0,
    val cancelledRequests: Int = 0,
    val activeVolunteers: Int = 0,
    val registeredNgos: Int = 0,
    val avgResponseTimeMinutes: Int = 14
)

data class AdminPermissionRequest(
    val id: String = "REQ-ADM-" + (1000..9999).random(),
    val applicantName: String,
    val applicantEmail: String,
    val applicantPhone: String,
    val reason: String = "Requested access to Super Admin Panel & Operations",
    val requestedAt: String = "Just Now",
    val status: String = "PENDING_GANGADHAR_APPROVAL"
)

data class Conversation(
    val id: String = "CONV-" + UUID.randomUUID().toString().take(8).uppercase(),
    val requestId: String,
    val requestTitle: String,
    val seekerId: String,
    val seekerName: String,
    val volunteerId: String,
    val volunteerName: String,
    val lastMessage: String = "Conversation started",
    val lastTimestamp: Long = System.currentTimeMillis(),
    val unreadBySeeker: Int = 0,
    val unreadByVolunteer: Int = 0
)

data class DirectMessage(
    val id: String = "MSG-" + UUID.randomUUID().toString().take(8).uppercase(),
    val conversationId: String,
    val requestId: String,
    val senderId: String,
    val senderName: String,
    val receiverId: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

data class VolunteerFeedback(
    val id: String = "FDB-" + UUID.randomUUID().toString().take(8).uppercase(),
    val requestId: String,
    val requestSummary: String,
    val seekerId: String,
    val seekerName: String,
    val volunteerId: String,
    val volunteerName: String,
    val rating: Int, // 1..5
    val comment: String,
    val createdAt: Long = System.currentTimeMillis()
)

data class Complaint(
    val id: String = "CMP-" + (1000..9999).random(),
    val userId: String,
    val userName: String,
    val userRole: String,
    val subject: String,
    val description: String,
    val relatedRequestId: String = "",
    val status: String = "Open", // Open, Under Review, Resolved
    val adminResponse: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
