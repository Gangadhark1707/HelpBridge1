package com.example.ui.viewmodel

import android.content.Context
import com.example.HelpBridgeApp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiTriageEngine
import com.example.data.ai.GeminiAiService
import com.example.data.deliverables.DeliverablesRepository
import com.example.data.i18n.LocalizationManager
import com.example.data.i18n.SupportedLanguage
import com.example.data.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: String, // "user" or "ai"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

class HelpBridgeViewModel(
    internal val geminiService: GeminiAiService = GeminiAiService()
) : ViewModel() {

    // Phase 13: Multilingual state (English, Kannada, Hindi)
    private val _currentLanguage = MutableStateFlow(SupportedLanguage.ENGLISH)
    val currentLanguage: StateFlow<SupportedLanguage> = _currentLanguage.asStateFlow()

    // Phase 3: Active User & Authentication state
    val SUPER_ADMIN_EMAIL = "gangadharkoti725@gmail.com"

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _currentUser = MutableStateFlow(
        User(
            id = "UNAUTHENTICATED",
            name = "Unauthenticated User",
            email = "",
            phone = "",
            role = RoleType.USER,
            location = "Bengaluru"
        )
    )
    val currentUser: StateFlow<User> = _currentUser.asStateFlow()

    // Real-time Vault of all registered/logged-in users
    private val _allUsersVault = MutableStateFlow<List<User>>(
        listOf(
            User(
                id = "USR-7250",
                name = "Gangadhar Koti",
                email = "gangadharkoti725@gmail.com",
                phone = "+91 98450 72500",
                passwordHash = hashPassword("AdminSecure@2026"),
                role = RoleType.ADMIN,
                location = "Bengaluru Central Command Hub",
                personalData = PersonalData(
                    bloodGroup = "O+",
                    emergencyContactName = "Emergency Liaison Desk",
                    emergencyContactPhone = "+91 80 2221 1100",
                    medicalNotes = "Super Admin Authority - Full Security Clearance",
                    maskedGovId = "GOV-ADM-7250",
                    homeAddress = "Command Hub, Vidhana Soudha, Bengaluru",
                    isEncryptedAndStored = true
                )
            ),
            User(
                id = "USR-201",
                name = "Ravi Kumar",
                email = "ravi.kumar@gmail.com",
                phone = "+91 94481 22334",
                passwordHash = hashPassword("Citizen@2026"),
                role = RoleType.USER,
                location = "HSR Layout Sector 6, Bengaluru",
                personalData = PersonalData(
                    bloodGroup = "B+",
                    emergencyContactName = "Suresh Kumar (Brother)",
                    emergencyContactPhone = "+91 94480 33445",
                    medicalNotes = "Mild hypertension, takes amlodipine daily.",
                    maskedGovId = "XXXX-XXXX-3344",
                    homeAddress = "#42, 14th Main, HSR Layout Sector 6, Bengaluru - 560102",
                    isEncryptedAndStored = true
                )
            ),
            User(
                id = "USR-305",
                name = "Sunita Rao",
                email = "sunita.rao@outlook.com",
                phone = "+91 98860 77112",
                passwordHash = hashPassword("Citizen@2026"),
                role = RoleType.USER,
                location = "Indiranagar 12th Main, Bengaluru",
                personalData = PersonalData(
                    bloodGroup = "A-",
                    emergencyContactName = "Prashanth Rao (Son)",
                    emergencyContactPhone = "+91 98860 88223",
                    medicalNotes = "Cardiac patient with pacemaker. Cold-stored insulin dependent.",
                    maskedGovId = "XXXX-XXXX-9912",
                    homeAddress = "Villa 18, Defence Colony, Indiranagar, Bengaluru - 560038",
                    isEncryptedAndStored = true
                )
            ),
            User(
                id = "USR-512",
                name = "Pooja Hegde",
                email = "pooja.hegde@helpbridge.org",
                phone = "+91 98452 33119",
                passwordHash = hashPassword("Citizen@2026"),
                role = RoleType.USER,
                location = "Koramangala 4th Block, Bengaluru",
                personalData = PersonalData(
                    bloodGroup = "AB-",
                    emergencyContactName = "Ramesh Hegde (Father)",
                    emergencyContactPhone = "+91 98452 33000",
                    medicalNotes = "No chronic conditions.",
                    maskedGovId = "XXXX-XXXX-5512",
                    homeAddress = "12th Cross, Koramangala 4th Block, Bengaluru",
                    isEncryptedAndStored = true
                )
            ),
            User(
                id = "USR-501",
                name = "Vikram Sethi",
                email = "vikram.volunteer@helpbridge.org",
                phone = "+91 98451 00223",
                passwordHash = hashPassword("Volunteer@2026"),
                role = RoleType.VOLUNTEER,
                location = "Indiranagar Base Hub",
                personalData = PersonalData(
                    bloodGroup = "O+",
                    emergencyContactName = "Neha Sethi (Wife)",
                    emergencyContactPhone = "+91 98451 99887",
                    medicalNotes = "Certified first aid responder and swimmer. No allergies.",
                    maskedGovId = "XXXX-XXXX-1123",
                    homeAddress = "#104, Palm Grove, Domlur, Bengaluru - 560071",
                    isEncryptedAndStored = true
                )
            ),
            User(
                id = "USR-502",
                name = "Dr. Sneha Nair",
                email = "dr.sneha@helpbridge.org",
                phone = "+91 98862 11334",
                passwordHash = hashPassword("Volunteer@2026"),
                role = RoleType.VOLUNTEER,
                location = "Victoria Hospital Camp",
                personalData = PersonalData(
                    bloodGroup = "B-",
                    emergencyContactName = "Arun Nair",
                    emergencyContactPhone = "+91 98862 11000",
                    medicalNotes = "Emergency Physician & Trauma Lead.",
                    maskedGovId = "MED-KA-5502",
                    homeAddress = "Chamrajpet, Bengaluru",
                    isEncryptedAndStored = true
                )
            ),
            User(
                id = "USR-301",
                name = "Kavitha Rao",
                email = "ngo@akshayapatra.org",
                phone = "+91 80 2314 4455",
                passwordHash = hashPassword("NgoLead@2026"),
                role = RoleType.NGO,
                location = "Rajajinagar Depot Hub",
                personalData = PersonalData(
                    bloodGroup = "AB+",
                    emergencyContactName = "Akshaya Patra Logistics Desk",
                    emergencyContactPhone = "+91 80 2314 4400",
                    medicalNotes = "Disaster food response coordinator. Valid heavy transport badge.",
                    maskedGovId = "NGO-REG-9812",
                    homeAddress = "Akshaya Patra Complex, Hare Krishna Hill, Rajajinagar, Bengaluru",
                    isEncryptedAndStored = true
                )
            )
        )
    )
    val allUsersVault: StateFlow<List<User>> = _allUsersVault.asStateFlow()

    // Pending Admin Permission Requests
    private val _adminPermissionRequests = MutableStateFlow<List<AdminPermissionRequest>>(
        listOf(
            AdminPermissionRequest(
                id = "REQ-ADM-901",
                applicantName = "Rohit Verma",
                applicantEmail = "rohit.verma@civils.org",
                applicantPhone = "+91 98459 22001",
                reason = "Requesting admin elevation to coordinate South Zone food distribution & view SQL analytics.",
                requestedAt = "Today, 10:30 AM",
                status = "PENDING_GANGADHAR_APPROVAL"
            )
        )
    )
    val adminPermissionRequests: StateFlow<List<AdminPermissionRequest>> = _adminPermissionRequests.asStateFlow()

    private val _jwtToken = MutableStateFlow("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ1c3ItNzI1MCIsImVtYWlsIjoiZ2FuZ2FkaGFya290aTcyNUBnbWFpbC5jb20iLCJyb2xlIjoiYWRtaW4ifQ.signature")
    val jwtToken: StateFlow<String> = _jwtToken.asStateFlow()

    // Help Requests State
    private val _helpRequests = MutableStateFlow<List<HelpRequest>>(emptyList())
    val helpRequests: StateFlow<List<HelpRequest>> = _helpRequests.asStateFlow()

    // Categories State (Admin CRUD)
    private val _categories = MutableStateFlow<List<CategoryItem>>(emptyList())
    val categories: StateFlow<List<CategoryItem>> = _categories.asStateFlow()

    // Volunteers State
    private val _volunteers = MutableStateFlow<List<Volunteer>>(emptyList())
    val volunteers: StateFlow<List<Volunteer>> = _volunteers.asStateFlow()

    // NGOs State
    private val _ngos = MutableStateFlow<List<Ngo>>(emptyList())
    val ngos: StateFlow<List<Ngo>> = _ngos.asStateFlow()

    // Resources State
    private val _resources = MutableStateFlow<List<ResourceItem>>(emptyList())
    val resources: StateFlow<List<ResourceItem>> = _resources.asStateFlow()

    // Active Matched Candidates
    private val _matchedCandidates = MutableStateFlow<List<MatchCandidate>>(emptyList())
    val matchedCandidates: StateFlow<List<MatchCandidate>> = _matchedCandidates.asStateFlow()

    // Private Messaging State
    private val _conversations = MutableStateFlow<List<Conversation>>(emptyList())
    val conversations: StateFlow<List<Conversation>> = _conversations.asStateFlow()

    private val _directMessages = MutableStateFlow<List<DirectMessage>>(emptyList())
    val directMessages: StateFlow<List<DirectMessage>> = _directMessages.asStateFlow()

    private val _selectedConversationId = MutableStateFlow<String?>(null)
    val selectedConversationId: StateFlow<String?> = _selectedConversationId.asStateFlow()

    // Volunteer Feedback & Ratings State
    private val _feedbackList = MutableStateFlow<List<VolunteerFeedback>>(emptyList())
    val feedbackList: StateFlow<List<VolunteerFeedback>> = _feedbackList.asStateFlow()

    // Complaints State
    private val _complaints = MutableStateFlow<List<Complaint>>(emptyList())
    val complaints: StateFlow<List<Complaint>> = _complaints.asStateFlow()

    // Chatbot Messages
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()
    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    // Dynamic Analytics (Computed from real database/state collections!)
    private val _analytics = MutableStateFlow(PlatformAnalytics())
    val analytics: StateFlow<PlatformAnalytics> = _analytics.asStateFlow()

    // Selected Tracking Request ID & Stages (must be initialized before init { loadInitialData() })
    private val _selectedTrackingRequestId = MutableStateFlow<String?>(null)
    val selectedTrackingRequestId: StateFlow<String?> = _selectedTrackingRequestId.asStateFlow()

    private val _stages = MutableStateFlow<List<TrackingStage>>(emptyList())
    val stages: StateFlow<List<TrackingStage>> = _stages.asStateFlow()

    // Firestore Offline Persistence State
    private var firestoreRepo: com.example.data.repository.FirestoreRepository? = null
    private val _syncState = MutableStateFlow(
        com.example.data.repository.OfflineSyncState(
            isOfflineMode = false,
            isFromCache = true,
            hasPendingWrites = false,
            lastSyncTimestamp = "Firestore Persistent Disk Cache Ready"
        )
    )
    val syncState: StateFlow<com.example.data.repository.OfflineSyncState> = _syncState.asStateFlow()

    private var appContext: android.content.Context? = null

    private val _notifications = MutableStateFlow<List<AppNotification>>(
        listOf(
            AppNotification(
                id = "NOTIF-101",
                title = "🚨 Emergency Dispatch Active",
                message = "Critical Food & Water relief dispatched to Indiranagar relief camp (50 affected residents).",
                type = NotificationType.EMERGENCY_ALERT,
                timestamp = System.currentTimeMillis() - 3600000L,
                isRead = false
            ),
            AppNotification(
                id = "NOTIF-102",
                title = "🛡️ Client-Side AES-256 Vault Initialized",
                message = "Personal health records and emergency contacts are encrypted with zero-knowledge keys.",
                type = NotificationType.SYSTEM_INFO,
                timestamp = System.currentTimeMillis() - 7200000L,
                isRead = true
            )
        )
    )
    val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    fun clearAuthError() {
        _authError.value = null
    }

    fun markNotificationAsRead(id: String) {
        _notifications.value = _notifications.value.map {
            if (it.id == id) it.copy(isRead = true) else it
        }
    }

    fun markAllNotificationsAsRead() {
        _notifications.value = _notifications.value.map { it.copy(isRead = true) }
    }

    fun addNotification(notification: AppNotification) {
        _notifications.value = listOf(notification) + _notifications.value
    }

    fun initFirestore(context: android.content.Context) {
        appContext = context.applicationContext
        if (firestoreRepo != null) return
        val repo = com.example.data.repository.FirestoreRepository(context)
        firestoreRepo = repo

        viewModelScope.launch {
            repo.syncState.collect {
                _syncState.value = it
            }
        }

        repo.loadCachedRequestsImmediately { cachedRequests ->
            if (cachedRequests.isNotEmpty()) {
                _helpRequests.value = cachedRequests
                recomputeAnalytics()
            }
        }

        repo.loadCachedProfileImmediately(_currentUser.value.id) { cachedUser ->
            _currentUser.value = cachedUser
        }

        repo.startListeningToRequests { cachedRequests ->
            if (cachedRequests.isNotEmpty()) {
                _helpRequests.value = cachedRequests
                recomputeAnalytics()
            }
        }

        repo.startListeningToProfile(_currentUser.value.id) { cachedUser ->
            _currentUser.value = cachedUser
        }

        repo.seedInitialCacheIfEmpty(
            defaultRequests = _helpRequests.value,
            defaultUser = _currentUser.value,
            defaultCategories = _categories.value,
            defaultVolunteers = _volunteers.value,
            defaultNgos = _ngos.value,
            defaultResources = _resources.value
        )

        repo.startListeningToUsersVault { users ->
            if (users.isNotEmpty()) {
                val merged = (_allUsersVault.value + users).distinctBy { it.email.lowercase() }
                _allUsersVault.value = merged
                recomputeAnalytics()
            }
        }

        repo.startListeningToAdminAccessRequests { reqs ->
            if (reqs.isNotEmpty()) {
                _adminPermissionRequests.value = reqs
            }
        }

        repo.startListeningToVolunteers { vols ->
            if (vols.isNotEmpty()) {
                val merged = (vols + _volunteers.value).distinctBy { it.id }
                _volunteers.value = merged
                recomputeAnalytics()
            }
        }

        repo.startListeningToCategories { cats ->
            if (cats.isNotEmpty()) {
                _categories.value = cats
            }
        }

        repo.startListeningToConversations { convs ->
            if (convs.isNotEmpty()) {
                val merged = (convs + _conversations.value).distinctBy { it.id }
                _conversations.value = merged
            }
        }

        repo.startListeningToMessages { msgs ->
            if (msgs.isNotEmpty()) {
                val merged = (msgs + _directMessages.value).distinctBy { it.id }.sortedBy { it.timestamp }
                _directMessages.value = merged
            }
        }

        repo.startListeningToFeedback { fb ->
            if (fb.isNotEmpty()) {
                val merged = (fb + _feedbackList.value).distinctBy { it.id }
                _feedbackList.value = merged
            }
        }

        repo.startListeningToComplaints { cmps ->
            if (cmps.isNotEmpty()) {
                val merged = (cmps + _complaints.value).distinctBy { it.id }
                _complaints.value = merged
            }
        }
    }

    fun toggleOfflineMode() {
        firestoreRepo?.toggleOfflineSimulation()
    }

    // SQL Scripts & Documentation
    val sqlScript = DeliverablesRepository.completeSqlScript
    val deploymentDoc = DeliverablesRepository.deploymentDocumentation
    val apiDoc = DeliverablesRepository.apiDocumentation

    private val _isSessionRestoring = MutableStateFlow(true)
    val isSessionRestoring: StateFlow<Boolean> = _isSessionRestoring.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val prefs = HelpBridgeApp.instance.getSharedPreferences("helpbridge_session", Context.MODE_PRIVATE)
                val savedLoggedIn = prefs.getBoolean("is_logged_in", false)
                val savedEmail = prefs.getString("current_user_email", null)
                val savedId = prefs.getString("current_user_id", null)

                val isGuest = savedEmail.isNullOrBlank() || 
                              savedEmail.equals("guest@helpbridge.org", true) || 
                              savedId.equals("GUEST", true) ||
                              savedId.equals("UNAUTHENTICATED", true)

                if (savedLoggedIn && !isGuest && (!savedEmail.isNullOrEmpty() || !savedId.isNullOrEmpty())) {
                    val existingUser = _allUsersVault.value.firstOrNull { 
                        (savedId != null && it.id.equals(savedId, ignoreCase = true)) || 
                        (!savedEmail.isNullOrEmpty() && it.email.equals(savedEmail, ignoreCase = true)) 
                    }
                    withContext(Dispatchers.Main) {
                        if (existingUser != null) {
                            _currentUser.value = existingUser
                            _isLoggedIn.value = true
                        } else if (!savedEmail.isNullOrBlank()) {
                            val constructed = User(
                                id = savedId ?: ("USR-" + (1000..9999).random()),
                                name = savedEmail.substringBefore('@').replaceFirstChar { it.uppercase() },
                                email = savedEmail,
                                phone = "+91 98450 72500",
                                passwordHash = hashPassword("secret123"),
                                role = if (savedEmail.equals(SUPER_ADMIN_EMAIL, true)) RoleType.ADMIN else RoleType.USER,
                                location = "Bengaluru"
                            )
                            _currentUser.value = constructed
                            _isLoggedIn.value = true
                        }
                    }
                } else {
                    try {
                        prefs.edit().clear().apply()
                    } catch (e: Exception) {}

                    withContext(Dispatchers.Main) {
                        _isLoggedIn.value = false
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _isLoggedIn.value = false
                }
            } finally {
                withContext(Dispatchers.Main) {
                    _isSessionRestoring.value = false
                }
            }
        }
        loadInitialData()
    }

    private fun saveSession(user: User) {
        try {
            if (user.id.equals("GUEST", ignoreCase = true) || user.id.equals("UNAUTHENTICATED", ignoreCase = true) || user.email.equals("guest@helpbridge.org", true)) {
                return
            }
            val prefs = HelpBridgeApp.instance.getSharedPreferences("helpbridge_session", Context.MODE_PRIVATE)
            val editor = prefs.edit()
            editor.putBoolean("is_logged_in", true)
            editor.putString("current_user_email", user.email)
            editor.putString("current_user_id", user.id)
            editor.apply()
        } catch (e: Exception) {}
    }

    private fun loadInitialData() {
        // Seed all 9 standard categories + Shelter compatibility
        _categories.value = listOf(
            CategoryItem("CAT-1", "Food Assistance", "Dry rations, clean drinking water, baby nutrition, and meal kits."),
            CategoryItem("CAT-4", "Transportation", "Emergency patient transit, evacuation vehicles, mobility transport."),
            CategoryItem("CAT-5", "Elderly Care", "Senior citizen wellness checks, meal delivery."),
            CategoryItem("CAT-6", "Disability Support", "Wheelchair transit, assistive equipment, accessible evacuation aid."),
            CategoryItem("CAT-7", "Emergency Community Support", "Urgent flood/fire rescue, SOS coordination, crisis shelter."),
            CategoryItem("CAT-9", "Other Community Needs", "General community aid, local coordination, miscellaneous supplies.")
        )

        // Initial Help Requests spanning Pending, Available, Accepted, In Progress, Resolved/Completed
        _helpRequests.value = listOf(
            HelpRequest(
                id = "REQ-103",
                userId = "USR-409",
                requesterName = "Farooq Ahmed",
                requesterPhone = "+91 97400 99881",
                title = "Terrace Flood Evacuation",
                category = HelpCategory.EMERGENCY,
                description = "Flood water level above 4 feet. 6 people including two children stranded on terrace needing boat rescue.",
                urgency = UrgencyLevel.CRITICAL,
                latitude = 12.9081,
                longitude = 77.6841,
                address = "Rainbow Drive Layout, Sarjapur Road",
                requiredDate = "Immediate",
                status = "Pending",
                statusHistory = listOf("Pending")
            ),
            HelpRequest(
                id = "REQ-101",
                userId = "USR-201",
                requesterName = "Ravi Kumar",
                requesterPhone = "+91 94481 22334",
                title = "Drinking Water & Dry Rations",
                category = HelpCategory.FOOD,
                description = "Waterlogged ground floor, need clean drinking water and dry ration packs for 5 families.",
                urgency = UrgencyLevel.HIGH,
                latitude = 12.9121,
                longitude = 77.6446,
                address = "HSR Layout Sector 6, Bengaluru",
                requiredDate = "Today",
                contactPreference = "In-App Message & Phone",
                status = "In Progress",
                statusHistory = listOf("Pending", "Available", "Accepted", "In Progress"),
                assignedVolunteerId = "USR-501",
                assignedVolunteerName = "Vikram Sethi",
                assignedVolunteerPhone = "+91 98451 00223",
                volunteerOfferType = "Food & Water Support",
                volunteerEta = "20 mins",
                volunteerNotes = "Carrying 5 ration kits and 40L potable water cans."
            ),
            HelpRequest(
                id = "REQ-105",
                userId = "USR-201",
                requesterName = "Ravi Kumar",
                requesterPhone = "+91 94481 22334",
                title = "Senior Mobility Wheelchair Support",
                category = HelpCategory.ELDERLY_CARE,
                description = "Elderly resident needed wheelchair assistance from flooded apartment to clinic.",
                urgency = UrgencyLevel.MEDIUM,
                latitude = 12.9121,
                longitude = 77.6446,
                address = "HSR Layout Sector 4, Bengaluru",
                requiredDate = "Completed Yesterday",
                status = "Completed",
                statusHistory = listOf("Pending", "Available", "Accepted", "In Progress", "Completed"),
                assignedVolunteerId = "USR-501",
                assignedVolunteerName = "Vikram Sethi",
                assignedVolunteerPhone = "+91 98451 00223",
                volunteerOfferType = "Transportation / Rescue",
                volunteerEta = "Arrived",
                volunteerNotes = "Safely escorted to clinic and back.",
                createdAt = System.currentTimeMillis() - 86400000L
            )
        )

        // Initial Volunteers
        _volunteers.value = listOf(
            Volunteer(
                id = "VOL-501",
                userId = "USR-501",
                name = "Vikram Sethi",
                phone = "+91 98451 00223",
                email = "vikram.volunteer@helpbridge.org",
                skills = listOf("Vehicle Driving", "Boat Rescue", "Heavy Lifter", "Elderly Care"),
                availability = "Available 24/7",
                location = "Indiranagar Base Hub",
                latitude = 12.9784,
                longitude = 77.6408,
                rating = 4.9,
                completedTasksCount = 12,
                activeTasksCount = 1
            ),
            Volunteer(
                id = "VOL-502",
                userId = "USR-502",
                name = "Dr. Sneha Nair",
                phone = "+91 98862 11334",
                email = "dr.sneha@helpbridge.org",
                skills = listOf("First Aid", "Trauma Triage", "Pediatric Care", "Medical Assistance"),
                availability = "On Call",
                location = "Victoria Hospital Camp",
                latitude = 12.9625,
                longitude = 77.5750,
                rating = 5.0,
                completedTasksCount = 18,
                activeTasksCount = 2
            ),
            Volunteer(
                id = "VOL-503",
                userId = "USR-503",
                name = "Karthik Gowda",
                phone = "+91 94480 99441",
                email = "karthik.g@helpbridge.org",
                skills = listOf("Food Distribution", "Inventory Tally", "Kannada Interpreter"),
                availability = "Available",
                location = "Rajajinagar Depot",
                latitude = 12.9982,
                longitude = 77.5530,
                rating = 4.8,
                completedTasksCount = 9,
                activeTasksCount = 0
            )
        )

        // Initial NGOs
        _ngos.value = listOf(
            Ngo(
                id = "NGO-301",
                name = "Akshaya Patra Disaster Relief Unit",
                services = listOf("Hot Meal Packets", "Dry Rations", "Drinking Water"),
                location = "Rajajinagar, Bengaluru",
                latitude = 12.9982,
                longitude = 77.5530,
                phone = "+91 80 2314 4455",
                email = "disaster@akshayapatra.org",
                verified = true,
                capacity = 10000
            ),
            Ngo(
                id = "NGO-302",
                name = "Red Cross Karnataka Medical Command",
                services = listOf("Emergency Ambulance", "Oxygen Bank", "Mobile ICU"),
                location = "Race Course Road, Bengaluru",
                latitude = 12.9830,
                longitude = 77.5810,
                phone = "+91 80 2226 4205",
                email = "info@redcrosskarnataka.org",
                verified = true,
                capacity = 500
            ),
            Ngo(
                id = "NGO-303",
                name = "Goonj Disaster Shelter & Clothing",
                services = listOf("Dry Blankets", "Tarpaulins", "Sanitary Kits"),
                location = "Koramangala, Bengaluru",
                latitude = 12.9352,
                longitude = 77.6245,
                phone = "+91 80 4115 2200",
                email = "bangalore@goonj.org",
                verified = true,
                capacity = 3000
            )
        )

        // Initial Resources
        _resources.value = listOf(
            ResourceItem(
                id = "RES-1",
                resourceType = "Ready Meal Packs",
                category = HelpCategory.FOOD,
                organization = "Akshaya Patra",
                location = "Rajajinagar Depot Hub",
                latitude = 12.9982,
                longitude = 77.5530,
                quantity = 1500,
                unit = "meal boxes"
            ),
            ResourceItem(
                id = "RES-2",
                resourceType = "Emergency Oxygen Cylinders",
                category = HelpCategory.EMERGENCY,
                organization = "Red Cross",
                location = "Victoria Hospital Base",
                latitude = 12.9625,
                longitude = 77.5750,
                quantity = 45,
                unit = "cylinders"
            ),
            ResourceItem(
                id = "RES-3",
                resourceType = "Inflatable Rescue Rafts",
                category = HelpCategory.TRANSPORTATION,
                organization = "Civil Defense & SDRF",
                location = "Ulsoor Lake Post",
                latitude = 12.9820,
                longitude = 77.6200,
                quantity = 12,
                unit = "boats"
            ),
            ResourceItem(
                id = "RES-4",
                resourceType = "Waterproof Family Tents",
                category = HelpCategory.SHELTER,
                organization = "Goonj Karnataka",
                location = "Kanteerava Stadium Depot",
                latitude = 12.9698,
                longitude = 77.5926,
                quantity = 250,
                unit = "tents"
            )
        )

        // Initial Conversations & Messages
        _conversations.value = listOf(
            Conversation(
                id = "CONV-REQ-101",
                requestId = "REQ-101",
                requestTitle = "Drinking Water & Dry Rations",
                seekerId = "USR-201",
                seekerName = "Ravi Kumar",
                volunteerId = "USR-501",
                volunteerName = "Vikram Sethi",
                lastMessage = "On my way with 5 ration kits and 40L water.",
                lastTimestamp = System.currentTimeMillis() - 900000L,
                unreadBySeeker = 1,
                unreadByVolunteer = 0
            )
        )
        _directMessages.value = listOf(
            DirectMessage(
                id = "MSG-101",
                conversationId = "CONV-REQ-101",
                requestId = "REQ-101",
                senderId = "USR-201",
                senderName = "Ravi Kumar",
                receiverId = "USR-501",
                text = "Hello Vikram, thank you for accepting REQ-101. Gate 2 is accessible.",
                timestamp = System.currentTimeMillis() - 1200000L,
                isRead = true
            ),
            DirectMessage(
                id = "MSG-102",
                conversationId = "CONV-REQ-101",
                requestId = "REQ-101",
                senderId = "USR-501",
                senderName = "Vikram Sethi",
                receiverId = "USR-201",
                text = "On my way with 5 ration kits and 40L water.",
                timestamp = System.currentTimeMillis() - 900000L,
                isRead = false
            )
        )

        // Initial Feedback
        _feedbackList.value = listOf(
            VolunteerFeedback(
                id = "FDB-101",
                requestId = "REQ-105",
                requestSummary = "Senior Mobility Wheelchair Support",
                seekerId = "USR-201",
                seekerName = "Ravi Kumar",
                volunteerId = "USR-501",
                volunteerName = "Vikram Sethi",
                rating = 5,
                comment = "Very punctual, patient, and ensured safe clinic drop-off.",
                createdAt = System.currentTimeMillis() - 43200000L
            )
        )

        // Initial Complaints
        _complaints.value = listOf(
            Complaint(
                id = "CMP-201",
                userId = "USR-305",
                userName = "Sunita Rao",
                userRole = "User",
                subject = "Delayed Ambulance Callback",
                description = "Local dispatcher callback took 15 minutes during evening rain surge.",
                relatedRequestId = "REQ-102",
                status = "Under Review",
                adminResponse = "Reviewed with Indiranagar hub; backup responder assigned.",
                createdAt = System.currentTimeMillis() - 7200000L
            )
        )

        // Initial Chatbot greeting
        _chatMessages.value = listOf(
            ChatMessage(
                sender = "ai",
                text = "Welcome to HelpBridge! I am your 24/7 AI Emergency Coordinator. Ask me about food camps, ambulance dispatch, nearest shelters, or volunteer onboarding in English, Kannada, or Hindi."
            )
        )

        _selectedTrackingRequestId.value = _helpRequests.value.firstOrNull()?.id
        _helpRequests.value.firstOrNull()?.let {
            evaluateMatchingForRequest(it)
            syncTrackingStagesForRequest(it)
        }
        recomputeAnalytics()
    }

    private fun recomputeAnalytics() {
        val reqs = _helpRequests.value
        val completedCount = reqs.count { it.status.equals("Resolved", true) || it.status.equals("Completed", true) }
        val activeCount = reqs.count { it.status in listOf("Accepted", "Dispatched", "In Progress") }
        val pendingCount = reqs.count { it.status.equals("Pending", true) }
        val availableCount = reqs.count { it.status.equals("Available", true) || it.status.equals("Approved", true) }
        val cancelledCount = reqs.count { it.status.equals("Cancelled", true) || it.status.equals("Rejected", true) }

        _analytics.value = PlatformAnalytics(
            totalUsers = _allUsersVault.value.size,
            totalRequests = reqs.size,
            pendingRequests = pendingCount,
            availableRequests = availableCount,
            activeRequests = activeCount,
            resolvedRequests = completedCount,
            cancelledRequests = cancelledCount,
            activeVolunteers = _volunteers.value.size,
            registeredNgos = _ngos.value.size,
            avgResponseTimeMinutes = 14
        )
    }

    // Phase 13: Language switcher
    fun setLanguage(lang: SupportedLanguage) {
        _currentLanguage.value = lang
    }

    fun getLocaleString(key: String): String {
        return LocalizationManager.getString(key, _currentLanguage.value)
    }

    // Phase 3: Authentication & Role Management
    fun canDirectlyLoginAsAdmin(email: String): Boolean {
        return email.trim().equals(SUPER_ADMIN_EMAIL, ignoreCase = true)
    }

    private fun recordUserInVault(user: User) {
        val currentList = _allUsersVault.value.toMutableList()
        val existingIndex = currentList.indexOfFirst { it.email.equals(user.email, ignoreCase = true) || it.id == user.id }
        if (existingIndex != -1) {
            currentList[existingIndex] = user
        } else {
            currentList.add(0, user)
        }
        _allUsersVault.value = currentList
        firestoreRepo?.saveUserProfile(user)
        recomputeAnalytics()
    }

    fun requestAdminPermission(applicantName: String, applicantEmail: String, applicantPhone: String, reason: String) {
        submitAdminPermissionRequestWithDetails(
            applicantName = applicantName,
            applicantEmail = applicantEmail,
            applicantPhone = applicantPhone,
            applicantLocation = "Bengaluru Urban",
            reason = reason
        )
    }

    fun submitAdminPermissionRequestWithDetails(
        applicantName: String,
        applicantEmail: String,
        applicantPhone: String,
        applicantLocation: String,
        reason: String,
        bloodGroup: String = "O+",
        emergencyContactName: String = "",
        emergencyContactPhone: String = "",
        medicalNotes: String = ""
    ) {
        val reqId = "REQ-ADM-" + (1000..9999).random()
        val newReq = AdminPermissionRequest(
            id = reqId,
            applicantName = applicantName.ifBlank { "Applicant" },
            applicantEmail = applicantEmail.trim(),
            applicantPhone = applicantPhone.ifBlank { "+91 98450 00000" },
            reason = reason.ifBlank { "Attempted Admin Login. Awaiting Super Admin Gangadhar's authorization." },
            requestedAt = "Today, " + SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date()),
            status = "PENDING_GANGADHAR_APPROVAL"
        )
        _adminPermissionRequests.value = listOf(newReq) + _adminPermissionRequests.value.filter { it.applicantEmail != applicantEmail.trim() }
        firestoreRepo?.saveAdminAccessRequest(newReq)

        val applicantUser = User(
            id = "USR-REQ-" + (1000..9999).random(),
            name = applicantName.ifBlank { applicantEmail.substringBefore('@').replaceFirstChar { it.uppercase() } },
            email = applicantEmail.trim(),
            phone = applicantPhone.ifBlank { "+91 98450 " + (10000..99999).random() },
            role = RoleType.USER,
            location = applicantLocation.ifBlank { "Bengaluru Urban" },
            personalData = PersonalData(
                bloodGroup = bloodGroup.ifBlank { "O+" },
                emergencyContactName = emergencyContactName.ifBlank { "${applicantName.ifBlank { "Applicant" }} (Kin)" },
                emergencyContactPhone = emergencyContactPhone.ifBlank { applicantPhone },
                medicalNotes = if (medicalNotes.isNotBlank()) medicalNotes else "Applicant requested Admin clearance. Reason: $reason",
                maskedGovId = "GOV-REQ-" + (1000..9999).random(),
                homeAddress = "$applicantLocation (Registered via Admin Request Portal)",
                isEncryptedAndStored = true,
                lastSyncTime = "Admin Elevation Requested - Pending Gangadhar Approval"
            )
        )
        recordUserInVault(applicantUser)
        _currentUser.value = applicantUser
        _isLoggedIn.value = true
        saveSession(applicantUser)
    }

    fun approveAdminPermission(requestId: String) {
        _adminPermissionRequests.value = _adminPermissionRequests.value.map { req ->
            if (req.id == requestId) req.copy(status = "APPROVED") else req
        }
        firestoreRepo?.updateAdminAccessRequestStatus(requestId, "APPROVED")
    }

    fun rejectAdminPermission(requestId: String) {
        _adminPermissionRequests.value = _adminPermissionRequests.value.map { req ->
            if (req.id == requestId) req.copy(status = "REJECTED") else req
        }
        firestoreRepo?.updateAdminAccessRequestStatus(requestId, "REJECTED")
    }

    fun login(email: String, role: RoleType) {
        loginWithCredentials(email, "secret123", role)
    }

    fun loginWithCredentials(email: String, password: String, role: RoleType): Boolean {
        _authError.value = null
        val trimmedEmail = email.trim()
        val existingUser = _allUsersVault.value.firstOrNull { it.email.equals(trimmedEmail, ignoreCase = true) }

        if (existingUser != null) {
            if (!existingUser.isActive) {
                _authError.value = "This account has been deactivated by an Administrator."
                return false
            }
            if (existingUser.passwordHash.isNotBlank() && existingUser.passwordHash != hashPassword(password)) {
                _authError.value = "Incorrect password for $trimmedEmail."
                return false
            }
        }

        val isGangadhar = canDirectlyLoginAsAdmin(trimmedEmail)
        val resolvedRole = if (role == RoleType.ADMIN) {
            if (isGangadhar) {
                RoleType.ADMIN
            } else {
                requestAdminPermission(
                    applicantName = trimmedEmail.substringBefore('@').replaceFirstChar { it.uppercase() },
                    applicantEmail = trimmedEmail,
                    applicantPhone = existingUser?.phone ?: "+91 98450 11223",
                    reason = "Attempted Admin Login without Super Admin credentials. Awaiting Gangadhar's authorization."
                )
                RoleType.USER
            }
        } else {
            existingUser?.role ?: role
        }

        val user = if (existingUser != null) {
            existingUser.copy(role = if (role == RoleType.ADMIN && !isGangadhar) RoleType.USER else role)
        } else {
            val name = if (isGangadhar) {
                "Gangadhar Koti (Super Admin)"
            } else {
                trimmedEmail.substringBefore('@').replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            }
            User(
                id = "USR-" + (1000..9999).random(),
                name = name,
                email = trimmedEmail,
                phone = "+91 98450 " + (10000..99999).random(),
                passwordHash = hashPassword(password),
                role = resolvedRole,
                location = if (isGangadhar) "Bengaluru Central Command Hub" else "Bengaluru Urban"
            )
        }

        _currentUser.value = user
        _jwtToken.value = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiI${user.id}iLCJyb2xlIjoi${resolvedRole.roleName}In0.sig"
        _isLoggedIn.value = true
        saveSession(user)
        recordUserInVault(user)
        return isGangadhar || role != RoleType.ADMIN
    }

    fun loginWithGoogle(displayName: String, email: String, idToken: String = "") {
        _authError.value = null
        val isGangadhar = canDirectlyLoginAsAdmin(email)
        val resolvedRole = if (isGangadhar) RoleType.ADMIN else RoleType.USER
        val existing = _allUsersVault.value.firstOrNull { it.email.equals(email, ignoreCase = true) }
        val user = existing?.copy(
            name = if (isGangadhar) "Gangadhar Koti (Super Admin)" else displayName.ifBlank { existing.name },
            role = if (isGangadhar) RoleType.ADMIN else existing.role
        ) ?: User(
            id = "USR-G-" + (1000..9999).random(),
            name = if (isGangadhar) "Gangadhar Koti (Super Admin)" else displayName.ifBlank { "Verified Google User" },
            email = email.ifBlank { "user@helpbridge.org" },
            phone = "+91 98450 72500",
            passwordHash = hashPassword("GoogleAuth@2026"),
            role = resolvedRole,
            location = "Bengaluru Central Command Hub"
        )
        _currentUser.value = user
        _jwtToken.value = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiI${user.id}iLCJyb2xlIjoi${user.role.roleName}In0.sig"
        _isLoggedIn.value = true
        saveSession(user)
        recordUserInVault(user)

        firestoreRepo?.let { repo ->
            repo.signInWithGoogleToken(idToken, displayName, email) { _, uid, name, mail ->
                val syncedUser = user.copy(
                    id = uid,
                    name = name,
                    email = mail
                )
                _currentUser.value = syncedUser
                repo.saveUserProfile(syncedUser)
            }
        }
    }

    fun registerUser(name: String, email: String, phone: String, role: RoleType, location: String) {
        registerUserWithPassword(name, email, phone, role, location, "SecureP@ss2026")
    }

    fun registerUserWithPassword(
        name: String,
        email: String,
        phone: String,
        role: RoleType,
        location: String,
        password: String
    ): Pair<Boolean, String> {
        val cleanEmail = email.trim()
        if (_allUsersVault.value.any { it.email.equals(cleanEmail, ignoreCase = true) }) {
            return false to "An account with $cleanEmail already exists."
        }
        if (password.length < 6) {
            return false to "Password must be at least 6 characters long."
        }

        val isGangadhar = canDirectlyLoginAsAdmin(cleanEmail)
        val resolvedRole = if (role == RoleType.ADMIN) {
            if (isGangadhar) RoleType.ADMIN else {
                requestAdminPermission(name, cleanEmail, phone, "New user registered with Admin request.")
                RoleType.USER
            }
        } else role

        val newUser = User(
            id = "USR-" + (1000..9999).random(),
            name = name.trim(),
            email = cleanEmail,
            phone = phone.trim(),
            passwordHash = hashPassword(password),
            role = resolvedRole,
            location = location.trim().ifBlank { "Bengaluru Urban" }
        )
        _currentUser.value = newUser
        _jwtToken.value = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiI${newUser.id}iLCJyb2xlIjoi${resolvedRole.roleName}In0.sig"
        _isLoggedIn.value = true
        saveSession(newUser)
        recordUserInVault(newUser)

        if (resolvedRole == RoleType.VOLUNTEER) {
            val vol = Volunteer(
                id = "VOL-" + (600..999).random(),
                userId = newUser.id,
                name = newUser.name,
                phone = newUser.phone,
                email = newUser.email,
                skills = listOf("First Aid", "Community Support"),
                availability = "Available 24/7",
                location = newUser.location,
                rating = 5.0,
                activeTasksCount = 0
            )
            _volunteers.value = listOf(vol) + _volunteers.value
            firestoreRepo?.saveVolunteer(vol)
            recomputeAnalytics()
        }

        return true to "Account registered successfully."
    }

    fun resetPassword(email: String, newPassword: String): Pair<Boolean, String> {
        val cleanEmail = email.trim()
        val idx = _allUsersVault.value.indexOfFirst { it.email.equals(cleanEmail, ignoreCase = true) }
        if (idx == -1) {
            return false to "No registered account found for $cleanEmail."
        }
        if (newPassword.length < 6) {
            return false to "New password must be at least 6 characters."
        }
        val updated = _allUsersVault.value[idx].copy(passwordHash = hashPassword(newPassword))
        val mutable = _allUsersVault.value.toMutableList()
        mutable[idx] = updated
        _allUsersVault.value = mutable
        if (_currentUser.value.email.equals(cleanEmail, ignoreCase = true)) {
            _currentUser.value = updated
        }
        firestoreRepo?.saveUserProfile(updated)
        return true to "Password reset successfully. You can now sign in."
    }

    fun updateProfile(name: String, phone: String, location: String): Pair<Boolean, String> {
        if (name.isBlank() || phone.isBlank() || location.isBlank()) {
            return false to "Name, phone, and location are required."
        }
        val updated = _currentUser.value.copy(
            name = name.trim(),
            phone = phone.trim(),
            location = location.trim()
        )
        _currentUser.value = updated
        recordUserInVault(updated)

        // Sync volunteer profile name/location/phone if user is a volunteer
        _volunteers.value = _volunteers.value.map { vol ->
            if (vol.userId == updated.id || vol.email.equals(updated.email, true)) {
                val syncedVol = vol.copy(name = updated.name, phone = updated.phone, location = updated.location)
                firestoreRepo?.saveVolunteer(syncedVol)
                syncedVol
            } else vol
        }
        return true to "Profile updated successfully."
    }

    fun changePassword(currentPassword: String, newPassword: String): Pair<Boolean, String> {
        val user = _currentUser.value
        if (user.passwordHash.isNotBlank() && user.passwordHash != hashPassword(currentPassword)) {
            return false to "Current password is incorrect."
        }
        if (newPassword.length < 6) {
            return false to "New password must be at least 6 characters."
        }
        val updated = user.copy(passwordHash = hashPassword(newPassword))
        _currentUser.value = updated
        recordUserInVault(updated)
        return true to "Password updated securely."
    }

    fun logout() {
        try {
            val prefs = HelpBridgeApp.instance.getSharedPreferences("helpbridge_session", Context.MODE_PRIVATE)
            val editor = prefs.edit()
            editor.clear()
            editor.apply()
        } catch (e: Exception) {}

        firestoreRepo?.signOut()
        _currentUser.value = User(
            id = "UNAUTHENTICATED",
            name = "Unauthenticated User",
            email = "",
            phone = "",
            role = RoleType.USER,
            location = "Bengaluru"
        )
        _jwtToken.value = ""
        _isLoggedIn.value = false
    }

    fun loginAs(name: String, email: String, role: RoleType) {
        val isGangadhar = canDirectlyLoginAsAdmin(email)
        val resolvedRole = if (role == RoleType.ADMIN) {
            if (isGangadhar) RoleType.ADMIN else {
                requestAdminPermission(name, email, "+91 98450 11223", "Demo quick role selected Admin. Awaiting Gangadhar.")
                RoleType.USER
            }
        } else role

        val existing = _allUsersVault.value.firstOrNull { it.email.equals(email, ignoreCase = true) }
        val user = existing?.copy(
            name = if (isGangadhar) "Gangadhar Koti (Super Admin)" else name,
            role = resolvedRole
        ) ?: User(
            id = if (resolvedRole == RoleType.VOLUNTEER && email.contains("vikram")) "USR-501" else "USR-" + (1000..9999).random(),
            name = if (isGangadhar) "Gangadhar Koti (Super Admin)" else name,
            email = email,
            phone = "+91 98450 11223",
            passwordHash = hashPassword("secret123"),
            role = resolvedRole,
            location = "Bengaluru Urban"
        )
        _currentUser.value = user
        _jwtToken.value = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiI${user.id}iLCJyb2xlIjoi${resolvedRole.roleName}In0.sig"
        _isLoggedIn.value = true
        saveSession(user)
        recordUserInVault(user)
    }

    fun loginAs(name: String, email: String, role: UserRole) {
        val mappedRole = when (role) {
            UserRole.ADMIN -> RoleType.ADMIN
            UserRole.NGO -> RoleType.NGO
            UserRole.VOLUNTEER -> RoleType.VOLUNTEER
            UserRole.CITIZEN -> RoleType.USER
        }
        loginAs(name, email, mappedRole)
    }

    fun setUserRole(role: UserRole) {
        val mappedRole = when (role) {
            UserRole.ADMIN -> RoleType.ADMIN
            UserRole.NGO -> RoleType.NGO
            UserRole.VOLUNTEER -> RoleType.VOLUNTEER
            UserRole.CITIZEN -> RoleType.USER
        }
        setUserRole(mappedRole)
    }

    fun setUserRole(role: RoleType) {
        val isGangadhar = canDirectlyLoginAsAdmin(_currentUser.value.email)
        val resolvedRole = if (role == RoleType.ADMIN && !isGangadhar) {
            requestAdminPermission(
                _currentUser.value.name,
                _currentUser.value.email,
                _currentUser.value.phone,
                "User changed profile role to Admin. Awaiting Gangadhar's approval."
            )
            RoleType.USER
        } else {
            role
        }
        _currentUser.value = _currentUser.value.copy(role = resolvedRole)
        recordUserInVault(_currentUser.value)
    }

    fun signOut() {
        logout()
    }

    fun updatePersonalData(data: PersonalData) {
        _currentUser.value = _currentUser.value.copy(personalData = data)
        recordUserInVault(_currentUser.value)
    }

    fun toggleUserActiveStatus(userId: String): Boolean {
        if (!isUserAdmin()) return false
        val target = _allUsersVault.value.firstOrNull { it.id == userId } ?: return false
        if (target.email.equals(SUPER_ADMIN_EMAIL, ignoreCase = true)) return false
        val updated = target.copy(isActive = !target.isActive)
        _allUsersVault.value = _allUsersVault.value.map { if (it.id == userId) updated else it }
        firestoreRepo?.saveUserProfile(updated)
        return true
    }

    fun exportUsersToCsv(): String {
        if (!isSuperAdminGangadhar()) {
            return "ACCESS DENIED: Confidential registry reserved exclusively for Admin Gangadhar (gangadharkoti725@gmail.com)"
        }
        val sb = StringBuilder()
        sb.append("\"User ID\",\"Full Name\",\"Email\",\"Phone\",\"Role\",\"City/Zone\",\"Blood Group\",\"Emergency Contact Name\",\"Emergency Contact Phone\",\"Medical Notes\",\"Home Address\",\"Masked Gov ID\",\"Record Sync Status\"\n")
        _allUsersVault.value.forEach { u ->
            val p = u.personalData
            sb.append("\"${escapeCsv(u.id)}\",")
            sb.append("\"${escapeCsv(u.name)}\",")
            sb.append("\"${escapeCsv(u.email)}\",")
            sb.append("\"${escapeCsv(u.phone)}\",")
            sb.append("\"${escapeCsv(u.role.displayName)}\",")
            sb.append("\"${escapeCsv(u.location)}\",")
            sb.append("\"${escapeCsv(p.bloodGroup)}\",")
            sb.append("\"${escapeCsv(p.emergencyContactName)}\",")
            sb.append("\"${escapeCsv(p.emergencyContactPhone)}\",")
            sb.append("\"${escapeCsv(p.medicalNotes)}\",")
            sb.append("\"${escapeCsv(p.homeAddress)}\",")
            sb.append("\"${escapeCsv(p.maskedGovId)}\",")
            sb.append("\"${escapeCsv(p.lastSyncTime)}\"\n")
        }
        return sb.toString()
    }

    fun exportUsersToTsv(): String {
        if (!isSuperAdminGangadhar()) {
            return "ACCESS DENIED: Confidential registry reserved exclusively for Admin Gangadhar (gangadharkoti725@gmail.com)"
        }
        val sb = StringBuilder()
        sb.append("User ID\tFull Name\tEmail\tPhone\tRole\tCity/Zone\tBlood Group\tEmergency Contact Name\tEmergency Contact Phone\tMedical Notes\tHome Address\tMasked Gov ID\tRecord Status\n")
        _allUsersVault.value.forEach { u ->
            val p = u.personalData
            sb.append("${u.id}\t${u.name}\t${u.email}\t${u.phone}\t${u.role.displayName}\t${u.location}\t${p.bloodGroup}\t${p.emergencyContactName}\t${p.emergencyContactPhone}\t${p.medicalNotes.replace("\n", " ")}\t${p.homeAddress.replace("\n", " ")}\t${p.maskedGovId}\t${p.lastSyncTime}\n")
        }
        return sb.toString()
    }

    private fun escapeCsv(str: String): String {
        return str.replace("\"", "\"\"").replace("\n", " ").replace("\r", "")
    }

    // Deliverables state getters
    val academicDeliverables: StateFlow<List<AcademicDeliverable>> = MutableStateFlow(
        listOf(
            AcademicDeliverable(
                id = "DELIV-1",
                title = "Distributed Architecture & Fault-Tolerant Hybrid Triage",
                category = "System Architecture",
                summary = "End-to-end multi-tier architecture designed for disrupted network environments during municipal disasters.",
                content = DeliverablesRepository.deploymentDocumentation,
                keyPoints = listOf(
                    "P99 latency under 240ms on 2G/3G EDGE networks",
                    "Offline SOS queue with cryptographic device timestamping",
                    "Serverless scalability supporting 100k+ concurrent requests"
                )
            )
        )
    ).asStateFlow()

    val schemaDefinitions: StateFlow<List<SchemaDefinition>> = MutableStateFlow(
        listOf(
            SchemaDefinition(
                collectionName = "users",
                primaryKey = "id (UUID)",
                purpose = "Stores registered users, volunteers, NGOs, and admins with roles and location coordinates.",
                securityLevel = "STRICT_OWNER_OR_ADMIN",
                fields = listOf(
                    SchemaField("id", "UUID", "Primary Key", "Unique user identifier"),
                    SchemaField("name", "VARCHAR(150)", "Non-null", "Full name"),
                    SchemaField("email", "VARCHAR(255)", "Unique", "Email address"),
                    SchemaField("role", "ENUM", "user|volunteer|ngo|admin", "Role-based access claim"),
                    SchemaField("location", "VARCHAR(255)", "Indexed", "City / Zone")
                )
            ),
            SchemaDefinition(
                collectionName = "emergency_requests",
                primaryKey = "id (VARCHAR)",
                purpose = "Stores community help & emergency requests with category, urgency, location, imageUri, and status history.",
                securityLevel = "AUTHENTICATED_READ_WRITE",
                fields = listOf(
                    SchemaField("id", "VARCHAR(50)", "Primary Key", "Help request identifier"),
                    SchemaField("userId", "UUID", "Foreign Key", "Requester ID"),
                    SchemaField("category", "ENUM", "Food|Transportation|Elderly Care|Disability Support|Emergency|Shelter|Other", "Help category"),
                    SchemaField("urgency", "ENUM", "Low|Medium|High|Critical", "Priority level"),
                    SchemaField("status", "ENUM", "Pending|Approved|Available|Accepted|In Progress|Completed|Rejected|Cancelled", "Fulfillment status")
                )
            ),
            SchemaDefinition(
                collectionName = "conversations & messages",
                primaryKey = "id (VARCHAR)",
                purpose = "Private participant-scoped chat threads between help seekers and assigned volunteers.",
                securityLevel = "PARTICIPANT_ONLY",
                fields = listOf(
                    SchemaField("conversationId", "VARCHAR", "Foreign Key", "Thread ID"),
                    SchemaField("senderId", "UUID", "Foreign Key", "Sender UID"),
                    SchemaField("receiverId", "UUID", "Foreign Key", "Receiver UID"),
                    SchemaField("text", "TEXT", "Non-null", "Message body")
                )
            ),
            SchemaDefinition(
                collectionName = "feedback & complaints",
                primaryKey = "id (VARCHAR)",
                purpose = "Verified post-completion volunteer ratings and community grievance tracking.",
                securityLevel = "ROLE_VALIDATED",
                fields = listOf(
                    SchemaField("requestId", "VARCHAR", "Foreign Key", "Completed Request ID"),
                    SchemaField("rating", "INT", "1..5", "Volunteer star rating"),
                    SchemaField("status", "ENUM", "Open|Under Review|Resolved", "Complaint workflow status")
                )
            )
        )
    ).asStateFlow()

    private val _fraudAnomalies = MutableStateFlow(
        listOf(
            FraudAnomaly(
                id = "FRAUD-401",
                title = "Duplicate SOS Flood Attack",
                anomalyType = "Duplicate SOS Flood",
                severity = AnomalySeverity.CRITICAL,
                entityTarget = "Device #D-9812A (IP: 49.207.198.12)",
                detectionEngine = "Temporal Heuristic Engine v2.4",
                timestamp = "Today, 07:42 AM",
                description = "14 identical high-severity medical requests spawned across 90 seconds from same device token.",
                status = AnomalyStatus.FLAGGED
            ),
            FraudAnomaly(
                id = "FRAUD-402",
                title = "GPS Geolocation Spoofing",
                anomalyType = "GPS Coordinate Spoof",
                severity = AnomalySeverity.HIGH,
                entityTarget = "User: anonymous-sos-882",
                detectionEngine = "Cellular Tower Triangulation Validator",
                timestamp = "Today, 06:15 AM",
                description = "Device reported Bellandur coordinates while cellular mast is 34km away.",
                status = AnomalyStatus.UNDER_REVIEW
            )
        )
    )
    val fraudAnomalies: StateFlow<List<FraudAnomaly>> = _fraudAnomalies.asStateFlow()

    fun updateAnomalyStatus(anomalyId: String, newStatus: AnomalyStatus) {
        val current = _fraudAnomalies.value.toMutableList()
        val idx = current.indexOfFirst { it.id == anomalyId }
        if (idx != -1) {
            current[idx] = current[idx].copy(status = newStatus)
            _fraudAnomalies.value = current
        }
    }

    private val _auditLogs = MutableStateFlow(
        listOf(
            AdminAuditLog("LOG-801", "08:14 AM", "Admin (Gangadhar Koti)", "System Security Review", "All Nodes", "COMPLETED"),
            AdminAuditLog("LOG-802", "07:44 AM", "Automated Triage", "Quarantined FRAUD-401", "Device #D-9812A", "QUARANTINED")
        )
    )
    val auditLogs: StateFlow<List<AdminAuditLog>> = _auditLogs.asStateFlow()

    private fun recordAuditLog(action: String, target: String, outcome: String) {
        val time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        val log = AdminAuditLog(
            id = "LOG-" + (100..999).random(),
            timestamp = time,
            actor = _currentUser.value.name,
            action = action,
            target = target,
            outcome = outcome
        )
        _auditLogs.value = listOf(log) + _auditLogs.value
    }

    fun isUserAdmin(): Boolean {
        val u = _currentUser.value
        return u.role == RoleType.ADMIN && u.email.equals(SUPER_ADMIN_EMAIL, ignoreCase = true)
    }

    fun isSuperAdminGangadhar(): Boolean {
        return _currentUser.value.email.equals(SUPER_ADMIN_EMAIL, ignoreCase = true)
    }

    fun toggleLanguage() {
        val next = when (_currentLanguage.value) {
            SupportedLanguage.ENGLISH -> SupportedLanguage.KANNADA
            SupportedLanguage.KANNADA -> SupportedLanguage.HINDI
            SupportedLanguage.HINDI -> SupportedLanguage.ENGLISH
        }
        _currentLanguage.value = next
    }

    fun selectRequestForTracking(requestId: String) {
        _selectedTrackingRequestId.value = requestId
        val req = _helpRequests.value.firstOrNull { it.id == requestId } ?: _helpRequests.value.firstOrNull()
        req?.let { syncTrackingStagesForRequest(it) }
    }

    private fun syncTrackingStagesForRequest(req: HelpRequest) {
        val currentStageIndex = when (req.status) {
            "Pending" -> 1
            "Approved", "Available" -> 2
            "Accepted" -> 3
            "Dispatched" -> 4
            "In Progress" -> 5
            "Resolved", "Completed" -> 8
            else -> 1
        }
        val volLabel = req.assignedVolunteerName?.let { "Assigned to $it" } ?: "Awaiting volunteer acceptance"
        _stages.value = listOf(
            TrackingStage(1, "Request Logged", "ವಿನಂತಿ ದಾಖಲಾಗಿದೆ", "Submitted by ${req.requesterName} at ${req.address}", "GPS ಮೂಲಕ ಪರಿಶೀಲಿಸಲಾಗಿದೆ", currentStageIndex > 1, currentStageIndex == 1, "Logged"),
            TrackingStage(2, "Triage & Approval", "ತೀವ್ರತೆ ಪರಿಶೀಲನೆ", "Category: ${req.category.displayName} • Priority: ${req.urgency.label}", "AI ಮೂಲಕ ಆದ್ಯತೆ", currentStageIndex > 2, currentStageIndex == 2, if (currentStageIndex >= 2) "Verified" else "Pending"),
            TrackingStage(3, "Volunteer Assigned", "ಸ್ವಯಂಸೇವಕ ನಿಯೋಜನೆ", volLabel, "ಸ್ವಯಂಸೇವಕರು ನಿಯೋಜಿತರಾಗಿದ್ದಾರೆ", currentStageIndex > 3, currentStageIndex == 3, if (currentStageIndex >= 3) "Confirmed" else "Pending"),
            TrackingStage(4, "Supplies Assembled", "ಸಾಮಗ್ರಿ ಸಿದ್ಧತೆ", req.volunteerOfferType ?: "Support materials prepared", "ಸಾಮಗ್ರಿ ಸಿದ್ಧಪಡಿಸಲಾಗಿದೆ", currentStageIndex > 4, currentStageIndex == 4, if (currentStageIndex >= 4) "Ready" else "Pending"),
            TrackingStage(5, "In Progress / En Route", "ಮಾರ್ಗದಲ್ಲಿದ್ದಾರೆ", "ETA: ${req.volunteerEta ?: "Active dispatch"}", "ಸ್ವಯಂಸೇವಕರು ಮಾರ್ಗದಲ್ಲಿದ್ದಾರೆ", currentStageIndex > 5, currentStageIndex == 5, if (currentStageIndex >= 5) "Active" else "Pending"),
            TrackingStage(6, "Transit Checkpoint", "ಮಾರ್ಗ ತಪಾಸಣೆ", "Arriving near ${req.address}", "ಮಾರ್ಗ ತಪಾಸಣೆ ಪೂರ್ಣ", currentStageIndex > 6, currentStageIndex == 6, if (currentStageIndex >= 6) "Cleared" else "Upcoming"),
            TrackingStage(7, "On-Site Assistance", "ಸ್ಥಳದಲ್ಲಿ ವಿತರಣೆ", "Delivering support to beneficiary", "ಸ್ಥಳೀಯ ನಿವಾಸಿಗಳಿಗೆ ವಿತರಣೆ", currentStageIndex > 7, currentStageIndex == 7, if (currentStageIndex >= 7) "Delivered" else "Upcoming"),
            TrackingStage(8, "Closed-Loop Completion", "ಅಂತಿಮ ದೃಢೀಕರಣ", "Request completed & ready for feedback", "ಸುರಕ್ಷತಾ ದೃಢೀಕರಣ", currentStageIndex >= 8, currentStageIndex == 8, if (currentStageIndex >= 8) "Completed" else "Pending")
        )
    }

    fun advanceTrackingStage() {
        val reqId = _selectedTrackingRequestId.value ?: _helpRequests.value.firstOrNull()?.id
        val currentList = _stages.value.toMutableList()
        val currentIndex = currentList.indexOfFirst { it.isCurrent }
        if (currentIndex != -1 && currentIndex + 1 < currentList.size) {
            currentList[currentIndex] = currentList[currentIndex].copy(isCompleted = true, isCurrent = false)
            currentList[currentIndex + 1] = currentList[currentIndex + 1].copy(isCompleted = true, isCurrent = true, timestamp = "Just Now")
            _stages.value = currentList

            if (reqId != null) {
                val nextStatus = when (currentIndex + 2) {
                    2 -> "Available"
                    3 -> "Accepted"
                    4 -> "Dispatched"
                    5, 6, 7 -> "In Progress"
                    8 -> "Completed"
                    else -> "In Progress"
                }
                updateRequestStatus(reqId, nextStatus)
            }
        }
    }

    fun createEmergencyRequest(
        title: String,
        description: String,
        category: String,
        severity: EmergencySeverity,
        location: String,
        peopleCount: Int
    ) {
        submitHelpRequest(
            description = "$title: $description",
            address = location,
            title = title
        )
    }

    // Phase 4: Submit Help Request with AI Classification + Full Fields
    fun submitHelpRequest(
        description: String,
        address: String,
        latitude: Double = 12.9716,
        longitude: Double = 77.5946,
        title: String = "",
        categoryOverride: HelpCategory? = null,
        urgencyOverride: UrgencyLevel? = null,
        requiredDate: String = "Immediate",
        contactPreference: String = "In-App & Phone",
        imageUri: String? = null
    ): HelpRequest {
        val nlpResult = AiTriageEngine.classifyNeed(description)
        val finalCat = categoryOverride ?: nlpResult.category
        val finalUrgency = urgencyOverride ?: nlpResult.urgency

        val newReq = HelpRequest(
            id = "REQ-" + (5000..9999).random(),
            userId = _currentUser.value.id,
            requesterName = _currentUser.value.name,
            requesterPhone = _currentUser.value.phone,
            title = title.ifBlank { "${finalCat.displayName} Request" },
            category = finalCat,
            description = description.trim(),
            urgency = finalUrgency,
            latitude = latitude,
            longitude = longitude,
            address = address.trim().ifBlank { "Bengaluru" },
            requiredDate = requiredDate.ifBlank { "Immediate" },
            contactPreference = contactPreference,
            imageUri = imageUri,
            status = "Pending",
            statusHistory = listOf("Pending")
        )

        _helpRequests.value = listOf(newReq) + _helpRequests.value
        _selectedTrackingRequestId.value = newReq.id
        evaluateMatchingForRequest(newReq)
        syncTrackingStagesForRequest(newReq)
        recomputeAnalytics()
        firestoreRepo?.saveHelpRequest(newReq)

        val notif = AppNotification(
            id = "NOTIF-" + System.currentTimeMillis(),
            title = "🚨 [${finalUrgency.label}] ${finalCat.displayName} SOS",
            message = "$description ($address)",
            type = NotificationType.EMERGENCY_ALERT,
            requestId = newReq.id,
            timestamp = System.currentTimeMillis()
        )
        addNotification(notif)
        appContext?.let { ctx ->
            com.example.util.NotificationHelper.showEmergencyNotification(ctx, newReq)
        }

        return newReq
    }

    fun editHelpRequest(
        requestId: String,
        title: String,
        description: String,
        category: HelpCategory,
        urgency: UrgencyLevel,
        address: String,
        requiredDate: String = "Immediate",
        contactPreference: String = "In-App & Phone",
        imageUri: String? = null
    ): Pair<Boolean, String> {
        val existing = _helpRequests.value.firstOrNull { it.id == requestId }
            ?: return false to "Request not found."
        val isOwnerOrAdmin = existing.userId == _currentUser.value.id || isUserAdmin()
        if (!isOwnerOrAdmin) {
            return false to "Only the request creator or an Administrator can edit this request."
        }
        if (existing.status !in listOf("Pending", "Approved", "Available")) {
            return false to "Cannot edit request once accepted or completed (Status: ${existing.status})."
        }
        val updated = existing.copy(
            title = title.trim().ifBlank { existing.title },
            description = description.trim().ifBlank { existing.description },
            category = category,
            urgency = urgency,
            address = address.trim().ifBlank { existing.address },
            requiredDate = requiredDate.ifBlank { existing.requiredDate },
            contactPreference = contactPreference,
            imageUri = imageUri ?: existing.imageUri
        )
        _helpRequests.value = _helpRequests.value.map { if (it.id == requestId) updated else it }
        firestoreRepo?.saveHelpRequest(updated)
        recordAuditLog("Edited Request", requestId, "SUCCESS")
        return true to "Request $requestId updated."
    }

    fun deleteHelpRequest(requestId: String): Pair<Boolean, String> {
        val existing = _helpRequests.value.firstOrNull { it.id == requestId }
            ?: return false to "Request not found."
        val isOwner = existing.userId == _currentUser.value.id
        if (!isOwner && !isUserAdmin()) {
            return false to "Unauthorized to delete this request."
        }
        if (!isUserAdmin() && existing.status !in listOf("Pending", "Available", "Cancelled", "Rejected")) {
            return false to "Active or completed requests cannot be deleted."
        }
        _helpRequests.value = _helpRequests.value.filterNot { it.id == requestId }
        firestoreRepo?.deleteHelpRequest(requestId)
        recomputeAnalytics()
        recordAuditLog("Deleted Request", requestId, "REMOVED")
        return true to "Request $requestId deleted."
    }

    // Phase 9: Evaluate Resources
    fun evaluateMatchingForRequest(request: HelpRequest) {
        val matches = AiTriageEngine.matchResources(
            request = request,
            volunteers = _volunteers.value,
            ngos = _ngos.value,
            resources = _resources.value
        )
        _matchedCandidates.value = matches
    }

    // Phase 5: Volunteer Actions & Persistence
    fun registerVolunteer(skills: List<String>, availability: String, location: String) {
        val newVol = Volunteer(
            id = "VOL-" + (600..999).random(),
            userId = _currentUser.value.id,
            name = _currentUser.value.name,
            phone = _currentUser.value.phone,
            email = _currentUser.value.email,
            skills = skills,
            availability = availability,
            location = location,
            latitude = 12.9750,
            longitude = 77.6000,
            rating = 5.0,
            activeTasksCount = 0
        )
        _volunteers.value = listOf(newVol) + _volunteers.value
        firestoreRepo?.saveVolunteer(newVol)
        recomputeAnalytics()
    }

    fun getCurrentVolunteerProfile(): Volunteer? {
        val user = _currentUser.value
        return _volunteers.value.firstOrNull {
            it.userId == user.id || (user.email.isNotBlank() && it.email.equals(user.email, ignoreCase = true))
        }
    }

    fun updateVolunteerProfile(skills: List<String>, availability: String, location: String = _currentUser.value.location) {
        val user = _currentUser.value
        val existing = getCurrentVolunteerProfile()
        val updated = existing?.copy(
            skills = skills,
            availability = availability,
            location = location
        ) ?: Volunteer(
            id = "VOL-" + (600..999).random(),
            userId = user.id,
            name = user.name,
            phone = user.phone,
            email = user.email,
            skills = skills,
            availability = availability,
            location = location,
            rating = 5.0,
            activeTasksCount = 0
        )
        _volunteers.value = if (existing != null) {
            _volunteers.value.map { if (it.id == existing.id) updated else it }
        } else {
            listOf(updated) + _volunteers.value
        }
        firestoreRepo?.saveVolunteer(updated)
        recomputeAnalytics()
    }

    fun toggleVolunteerVerified(volunteerId: String): Boolean {
        if (!isUserAdmin()) return false
        _volunteers.value = _volunteers.value.map { vol ->
            if (vol.id == volunteerId) {
                val updated = vol.copy(isVerified = !vol.isVerified)
                firestoreRepo?.saveVolunteer(updated)
                updated
            } else vol
        }
        return true
    }

    fun acceptRequestAsVolunteer(requestId: String, volunteerId: String): Boolean {
        val target = _helpRequests.value.firstOrNull { it.id == requestId } ?: return false
        // Duplicate / concurrency acceptance guard
        if (!target.assignedVolunteerId.isNullOrBlank() && target.assignedVolunteerId != volunteerId) {
            return false
        }
        if (target.status in listOf("Cancelled", "Rejected", "Completed", "Resolved")) {
            return false
        }

        val volName = _volunteers.value.firstOrNull { it.id == volunteerId || it.userId == volunteerId }?.name
            ?: _currentUser.value.name
        val updated = target.copy(
            status = "Accepted",
            assignedVolunteerId = volunteerId,
            assignedVolunteerName = target.assignedVolunteerName ?: volName,
            statusHistory = (target.statusHistory + "Accepted").distinct()
        )
        _helpRequests.value = _helpRequests.value.map { if (it.id == requestId) updated else it }
        firestoreRepo?.saveHelpRequest(updated)
        ensureConversationExists(updated)
        recomputeAnalytics()

        val notif = AppNotification(
            id = "NOTIF-" + System.currentTimeMillis(),
            title = "✅ Volunteer Dispatched",
            message = "Volunteer $volunteerId has accepted distress request #$requestId.",
            type = NotificationType.VOLUNTEER_ASSIGNMENT,
            requestId = requestId,
            timestamp = System.currentTimeMillis()
        )
        addNotification(notif)
        appContext?.let { ctx ->
            com.example.util.NotificationHelper.showStatusNotification(
                ctx,
                requestId,
                "Volunteer Dispatched (#$requestId)",
                "Volunteer $volunteerId has accepted the task.",
                "Accepted"
            )
        }
        return true
    }

    fun offerHelpToRequest(
        requestId: String,
        offerType: String,
        eta: String,
        notes: String
    ): Boolean {
        val user = _currentUser.value
        val target = _helpRequests.value.firstOrNull { it.id == requestId } ?: return false

        // Prevent two volunteers from claiming the same request
        if (!target.assignedVolunteerId.isNullOrBlank() && target.assignedVolunteerId != user.id) {
            return false
        }
        if (target.status in listOf("Cancelled", "Rejected", "Completed", "Resolved")) {
            return false
        }

        val updated = target.copy(
            status = "Accepted",
            assignedVolunteerId = user.id,
            assignedVolunteerName = user.name,
            assignedVolunteerPhone = user.phone,
            volunteerOfferType = offerType,
            volunteerEta = eta,
            volunteerNotes = notes,
            statusHistory = (target.statusHistory + "Accepted").distinct()
        )
        _helpRequests.value = _helpRequests.value.map { if (it.id == requestId) updated else it }

        firestoreRepo?.offerHelpToRequest(
            requestId = requestId,
            volunteerId = user.id,
            volunteerName = user.name,
            volunteerPhone = user.phone,
            offerType = offerType,
            eta = eta,
            notes = notes
        )
        ensureConversationExists(updated)
        recomputeAnalytics()

        val notif = AppNotification(
            id = "NOTIF-" + System.currentTimeMillis(),
            title = "✅ Dispatch Confirmed",
            message = "${user.name} accepted request #$requestId ($offerType, ETA: $eta).",
            type = NotificationType.VOLUNTEER_ASSIGNMENT,
            requestId = requestId,
            timestamp = System.currentTimeMillis()
        )
        addNotification(notif)
        appContext?.let { ctx ->
            com.example.util.NotificationHelper.showStatusNotification(
                ctx,
                requestId,
                "Responder Dispatched: ${user.name}",
                "Assistance on the way. ETA: $eta ($notes)",
                "Accepted"
            )
        }
        return true
    }

    fun updateRequestStatus(requestId: String, newStatus: String): Boolean {
        val target = _helpRequests.value.firstOrNull { it.id == requestId } ?: return false
        if (target.status in listOf("Cancelled", "Rejected") && newStatus !in listOf("Pending", "Available")) {
            return false
        }

        val updatedHistory = target.statusHistory + if (target.statusHistory.lastOrNull() != newStatus) listOf(newStatus) else emptyList()
        val updated = target.copy(status = newStatus, statusHistory = updatedHistory)
        _helpRequests.value = _helpRequests.value.map { if (it.id == requestId) updated else it }
        firestoreRepo?.updateRequestStatus(requestId, newStatus, updatedHistory)

        if (_selectedTrackingRequestId.value == requestId) {
            syncTrackingStagesForRequest(updated)
        }

        // Update volunteer completed task count if marked completed/resolved
        if ((newStatus == "Completed" || newStatus == "Resolved") && !target.assignedVolunteerId.isNullOrBlank()) {
            _volunteers.value = _volunteers.value.map { vol ->
                if (vol.id == target.assignedVolunteerId || vol.userId == target.assignedVolunteerId) {
                    val v = vol.copy(
                        completedTasksCount = vol.completedTasksCount + 1,
                        activeTasksCount = maxOf(0, vol.activeTasksCount - 1)
                    )
                    firestoreRepo?.saveVolunteer(v)
                    v
                } else vol
            }
        }
        recomputeAnalytics()

        val notif = AppNotification(
            id = "NOTIF-" + System.currentTimeMillis(),
            title = "📢 Status Update: $newStatus",
            message = "Request #$requestId has been marked as $newStatus.",
            type = NotificationType.STATUS_UPDATE,
            requestId = requestId,
            timestamp = System.currentTimeMillis()
        )
        addNotification(notif)
        appContext?.let { ctx ->
            com.example.util.NotificationHelper.showStatusNotification(
                ctx,
                requestId,
                "Request #$requestId Status Update",
                "Assistance status updated to $newStatus.",
                newStatus
            )
        }
        return true
    }

    fun approveHelpRequest(requestId: String): Boolean {
        if (!isUserAdmin()) return false
        val ok = updateRequestStatus(requestId, "Available")
        if (ok) recordAuditLog("Approved Request", requestId, "AVAILABLE")
        return ok
    }

    fun rejectHelpRequest(requestId: String, reason: String = "Did not meet verification criteria"): Boolean {
        if (!isUserAdmin()) return false
        val target = _helpRequests.value.firstOrNull { it.id == requestId } ?: return false
        val history = target.statusHistory + "Rejected"
        val updated = target.copy(status = "Rejected", volunteerNotes = reason, statusHistory = history)
        _helpRequests.value = _helpRequests.value.map { if (it.id == requestId) updated else it }
        firestoreRepo?.saveHelpRequest(updated)
        recomputeAnalytics()
        recordAuditLog("Rejected Request", requestId, "REJECTED")
        addNotification(
            AppNotification(
                id = "NOTIF-" + System.currentTimeMillis(),
                title = "⚠️ Request Rejected",
                message = "Request #$requestId was rejected: $reason",
                type = NotificationType.STATUS_UPDATE,
                requestId = requestId
            )
        )
        return true
    }

    fun cancelHelpRequest(requestId: String, reason: String) {
        _helpRequests.value = _helpRequests.value.map { req ->
            if (req.id == requestId) {
                req.copy(status = "Cancelled", statusHistory = req.statusHistory + "Cancelled")
            } else req
        }
        firestoreRepo?.cancelHelpRequest(requestId, reason)
        recomputeAnalytics()

        val notif = AppNotification(
            id = "NOTIF-" + System.currentTimeMillis(),
            title = "❌ Request Cancelled",
            message = "Request #$requestId was cancelled: $reason",
            type = NotificationType.STATUS_UPDATE,
            requestId = requestId,
            timestamp = System.currentTimeMillis()
        )
        addNotification(notif)
        appContext?.let { ctx ->
            com.example.util.NotificationHelper.showStatusNotification(
                ctx,
                requestId,
                "Request #$requestId Cancelled",
                reason,
                "Cancelled"
            )
        }
    }

    fun reassignHelpRequest(requestId: String, newVolunteerId: String, newVolunteerName: String) {
        _helpRequests.value = _helpRequests.value.map { req ->
            if (req.id == requestId) {
                req.copy(
                    status = "Accepted",
                    assignedVolunteerId = newVolunteerId,
                    assignedVolunteerName = newVolunteerName,
                    statusHistory = (req.statusHistory + "Accepted").distinct()
                )
            } else req
        }
        firestoreRepo?.reassignHelpRequest(requestId, newVolunteerId, newVolunteerName)
        recomputeAnalytics()

        val notif = AppNotification(
            id = "NOTIF-" + System.currentTimeMillis(),
            title = "🔄 Responder Reassigned",
            message = "Request #$requestId has been reassigned to $newVolunteerName.",
            type = NotificationType.VOLUNTEER_ASSIGNMENT,
            requestId = requestId,
            timestamp = System.currentTimeMillis()
        )
        addNotification(notif)
        appContext?.let { ctx ->
            com.example.util.NotificationHelper.showStatusNotification(
                ctx,
                requestId,
                "Responder Reassigned",
                "Request #$requestId is now assigned to $newVolunteerName.",
                "Accepted"
            )
        }
    }

    // Category CRUD (Admin)
    fun addCategory(name: String, description: String): Boolean {
        if (!isUserAdmin() || name.isBlank()) return false
        val newCat = CategoryItem(name = name.trim(), description = description.trim().ifBlank { "Community support category" })
        _categories.value = _categories.value + newCat
        firestoreRepo?.saveCategory(newCat)
        recordAuditLog("Added Category", newCat.name, "CREATED")
        return true
    }

    fun updateCategory(id: String, name: String, description: String, isActive: Boolean): Boolean {
        if (!isUserAdmin() || name.isBlank()) return false
        _categories.value = _categories.value.map {
            if (it.id == id) {
                val updated = it.copy(name = name.trim(), description = description.trim(), isActive = isActive)
                firestoreRepo?.saveCategory(updated)
                updated
            } else it
        }
        recordAuditLog("Updated Category", name, "UPDATED")
        return true
    }

    fun deleteCategory(id: String): Boolean {
        if (!isUserAdmin()) return false
        _categories.value = _categories.value.filterNot { it.id == id }
        firestoreRepo?.deleteCategory(id)
        recordAuditLog("Deleted Category", id, "DELETED")
        return true
    }

    // Private Messaging between Help Seeker and Assigned Volunteer
    private fun ensureConversationExists(req: HelpRequest): Conversation? {
        val volId = req.assignedVolunteerId ?: return null
        val volName = req.assignedVolunteerName ?: "Assigned Volunteer"
        val existing = _conversations.value.firstOrNull { it.requestId == req.id }
        if (existing != null) return existing

        val conv = Conversation(
            id = "CONV-${req.id}",
            requestId = req.id,
            requestTitle = req.title.ifBlank { req.category.displayName },
            seekerId = req.userId,
            seekerName = req.requesterName,
            volunteerId = volId,
            volunteerName = volName,
            lastMessage = "Assigned $volName to assist with ${req.id}"
        )
        _conversations.value = listOf(conv) + _conversations.value
        firestoreRepo?.saveConversation(conv)
        return conv
    }

    fun openOrCreateConversation(requestId: String): Conversation? {
        val req = _helpRequests.value.firstOrNull { it.id == requestId } ?: return null
        val user = _currentUser.value
        val isParticipant = user.id == req.userId || user.id == req.assignedVolunteerId || isUserAdmin()
        if (!isParticipant || req.assignedVolunteerId.isNullOrBlank()) return null

        val conv = ensureConversationExists(req) ?: return null
        _selectedConversationId.value = conv.id
        markConversationRead(conv.id)
        return conv
    }

    fun selectConversation(conversationId: String?) {
        _selectedConversationId.value = conversationId
        if (conversationId != null) markConversationRead(conversationId)
    }

    fun getAccessibleConversations(): List<Conversation> {
        val user = _currentUser.value
        if (isUserAdmin()) return _conversations.value
        return _conversations.value.filter { it.seekerId == user.id || it.volunteerId == user.id }
    }

    fun markConversationRead(conversationId: String) {
        val user = _currentUser.value
        _conversations.value = _conversations.value.map { conv ->
            if (conv.id == conversationId) {
                val updated = when (user.id) {
                    conv.seekerId -> conv.copy(unreadBySeeker = 0)
                    conv.volunteerId -> conv.copy(unreadByVolunteer = 0)
                    else -> conv
                }
                firestoreRepo?.saveConversation(updated)
                updated
            } else conv
        }
        _directMessages.value = _directMessages.value.map { msg ->
            if (msg.conversationId == conversationId && msg.receiverId == user.id && !msg.isRead) {
                val updated = msg.copy(isRead = true)
                firestoreRepo?.saveDirectMessage(updated)
                updated
            } else msg
        }
    }

    fun sendDirectMessage(conversationId: String, text: String): Boolean {
        val trimmed = text.trim()
        if (trimmed.isBlank()) return false
        val conv = _conversations.value.firstOrNull { it.id == conversationId } ?: return false
        val user = _currentUser.value

        // Enforce participant-only authorization
        if (user.id != conv.seekerId && user.id != conv.volunteerId && !isUserAdmin()) {
            return false
        }

        val receiverId = if (user.id == conv.seekerId) conv.volunteerId else conv.seekerId
        val msg = DirectMessage(
            conversationId = conv.id,
            requestId = conv.requestId,
            senderId = user.id,
            senderName = user.name,
            receiverId = receiverId,
            text = trimmed,
            timestamp = System.currentTimeMillis(),
            isRead = false
        )
        _directMessages.value = _directMessages.value + msg
        firestoreRepo?.saveDirectMessage(msg)

        val updatedConv = conv.copy(
            lastMessage = trimmed,
            lastTimestamp = msg.timestamp,
            unreadBySeeker = if (receiverId == conv.seekerId) conv.unreadBySeeker + 1 else conv.unreadBySeeker,
            unreadByVolunteer = if (receiverId == conv.volunteerId) conv.unreadByVolunteer + 1 else conv.unreadByVolunteer
        )
        _conversations.value = _conversations.value.map { if (it.id == conv.id) updatedConv else it }
        firestoreRepo?.saveConversation(updatedConv)

        addNotification(
            AppNotification(
                id = "NOTIF-" + System.currentTimeMillis(),
                title = "💬 New Message from ${user.name}",
                message = "${conv.requestTitle}: $trimmed",
                type = NotificationType.NEW_MESSAGE,
                requestId = conv.requestId
            )
        )
        return true
    }

    // Volunteer Feedback & Ratings
    fun submitVolunteerFeedback(requestId: String, rating: Int, comment: String): Pair<Boolean, String> {
        if (rating !in 1..5) return false to "Rating must be between 1 and 5 stars."
        val req = _helpRequests.value.firstOrNull { it.id == requestId }
            ?: return false to "Request not found."
        if (req.status !in listOf("Completed", "Resolved")) {
            return false to "Feedback can only be submitted after the request is completed."
        }
        val volId = req.assignedVolunteerId ?: return false to "No volunteer assigned to this request."
        val user = _currentUser.value
        if (req.userId != user.id && !isUserAdmin()) {
            return false to "Only the request creator can rate this request."
        }
        if (_feedbackList.value.any { it.requestId == requestId }) {
            return false to "Feedback has already been submitted for request $requestId."
        }

        val fb = VolunteerFeedback(
            requestId = requestId,
            requestSummary = req.title.ifBlank { req.category.displayName },
            seekerId = user.id,
            seekerName = user.name,
            volunteerId = volId,
            volunteerName = req.assignedVolunteerName ?: "Volunteer",
            rating = rating,
            comment = comment.trim().ifBlank { "Helpful and prompt assistance." }
        )
        _feedbackList.value = listOf(fb) + _feedbackList.value
        firestoreRepo?.saveFeedback(fb)

        // Recompute volunteer average rating
        val volFeedback = _feedbackList.value.filter { it.volunteerId == volId }
        val avgRating = if (volFeedback.isNotEmpty()) {
            ((volFeedback.sumOf { it.rating }.toDouble() / volFeedback.size) * 10.0).toInt() / 10.0
        } else 5.0
        _volunteers.value = _volunteers.value.map { vol ->
            if (vol.id == volId || vol.userId == volId) {
                val updatedVol = vol.copy(rating = avgRating)
                firestoreRepo?.saveVolunteer(updatedVol)
                updatedVol
            } else vol
        }

        addNotification(
            AppNotification(
                id = "NOTIF-" + System.currentTimeMillis(),
                title = "⭐ New $rating-Star Feedback",
                message = "${user.name} rated ${fb.volunteerName} on #$requestId",
                type = NotificationType.FEEDBACK_RECEIVED,
                requestId = requestId
            )
        )
        return true to "Thank you! Rating and feedback recorded."
    }

    // Complaint Management
    fun submitComplaint(subject: String, description: String, relatedRequestId: String = ""): Complaint {
        val user = _currentUser.value
        val cmp = Complaint(
            userId = user.id,
            userName = user.name,
            userRole = user.role.displayName,
            subject = subject.trim(),
            description = description.trim(),
            relatedRequestId = relatedRequestId.trim(),
            status = "Open"
        )
        _complaints.value = listOf(cmp) + _complaints.value
        firestoreRepo?.saveComplaint(cmp)
        addNotification(
            AppNotification(
                id = "NOTIF-" + System.currentTimeMillis(),
                title = "📝 Complaint Logged (${cmp.id})",
                message = cmp.subject,
                type = NotificationType.COMPLAINT_UPDATE,
                requestId = relatedRequestId.ifBlank { null }
            )
        )
        return cmp
    }

    fun updateComplaintStatus(complaintId: String, newStatus: String, adminResponse: String): Boolean {
        if (!isUserAdmin()) return false
        _complaints.value = _complaints.value.map { cmp ->
            if (cmp.id == complaintId) {
                val updated = cmp.copy(
                    status = newStatus,
                    adminResponse = adminResponse.trim(),
                    updatedAt = System.currentTimeMillis()
                )
                firestoreRepo?.updateComplaintStatus(complaintId, newStatus, adminResponse.trim())
                updated
            } else cmp
        }
        recordAuditLog("Updated Complaint", complaintId, newStatus.uppercase())
        addNotification(
            AppNotification(
                id = "NOTIF-" + System.currentTimeMillis(),
                title = "🛡️ Complaint $complaintId: $newStatus",
                message = adminResponse.ifBlank { "Status updated by Administrator." },
                type = NotificationType.COMPLAINT_UPDATE
            )
        )
        return true
    }

    // Phase 6: NGO Actions
    fun registerNgo(name: String, services: List<String>, location: String, phone: String, email: String) {
        val newNgo = Ngo(
            id = "NGO-" + (400..999).random(),
            name = name,
            services = services,
            location = location,
            latitude = 12.9800,
            longitude = 77.5900,
            phone = phone,
            email = email,
            verified = true,
            capacity = 2000
        )
        _ngos.value = listOf(newNgo) + _ngos.value
        firestoreRepo?.saveNgo(newNgo)
        recomputeAnalytics()
    }

    fun addResourceStock(type: String, category: HelpCategory, quantity: Int, unit: String, location: String) {
        val newRes = ResourceItem(
            id = "RES-" + (500..999).random(),
            resourceType = type,
            category = category,
            organization = _currentUser.value.name,
            location = location,
            latitude = 12.9716,
            longitude = 77.5946,
            quantity = quantity,
            unit = unit,
            availability = true
        )
        _resources.value = listOf(newRes) + _resources.value
        firestoreRepo?.saveResourceItem(newRes)
    }

    // Phase 12: Chatbot message flow
    fun sendChatbotMessage(query: String) {
        if (query.isBlank()) return
        val userMsg = ChatMessage(sender = "user", text = query)
        _chatMessages.value = _chatMessages.value + userMsg

        viewModelScope.launch {
            _isAiLoading.value = true
            val langCode = _currentLanguage.value.code
            val lowerQuery = query.lowercase()
            val isEmergencyOrHelp = lowerQuery.contains("help") || lowerQuery.contains("food") || lowerQuery.contains("water") ||
                    lowerQuery.contains("medic") || lowerQuery.contains("emergency") || lowerQuery.contains("rescue") ||
                    lowerQuery.contains("helpbridge") || lowerQuery.contains("volunteer") || lowerQuery.contains("shelter") ||
                    lowerQuery.contains("ஆಹಾರ") || lowerQuery.contains("ತುರ್ತು") || lowerQuery.contains("भोजन") || lowerQuery.contains("आपातकाल")

            val promptPrefix = if (isEmergencyOrHelp) {
                when (langCode) {
                    "kn" -> "[ಕನ್ನಡ ತುರ್ತು ನೆರವು] "
                    "hi" -> "[हिंदी आपदा सहायता] "
                    else -> "[HelpBridge Relief AI] "
                }
            } else {
                ""
            }

            val history = _chatMessages.value.dropLast(1)
            val reply = try {
                geminiService.getDisasterAssistance(
                    userMessage = query,
                    languageCode = langCode,
                    history = history,
                    activeZone = _currentUser.value.location
                )
            } catch (e: Exception) {
                getQuickChatbotAnswer(query, _currentLanguage.value)
            }

            _chatMessages.value = _chatMessages.value + ChatMessage(sender = "ai", text = promptPrefix + reply)
            _isAiLoading.value = false
        }
    }

    fun clearChat() {
        val initialGreeting = when (_currentLanguage.value) {
            SupportedLanguage.KANNADA -> "ನಮಸ್ಕಾರ! ಹೆಲ್ಪ್‌ಬ್ರಿಡ್ಜ್‌ಗೆ ಸ್ವಾಗತ. ನಾನು ನಿಮ್ಮ 24/7 AI ಸಹಾಯಕ. ಗಣಿತ, ವಿಜ್ಞಾನ, ಪ್ರೋಗ್ರಾಮಿಂಗ್ ಅಥವಾ ವಿಪತ್ತು ಪರಿಹಾರದ ಬಗ್ಗೆ ಕೇಳಿ."
            SupportedLanguage.HINDI -> "HelpBridge में आपका स्वागत है! मैं आपका 24/7 AI सहायक हूँ। गणित, विज्ञान, कोडिंग या आपदा राहत के बारे में पूछें।"
            SupportedLanguage.ENGLISH -> "Welcome to HelpBridge! I am your general-purpose AI assistant, ready to help with coding, math, science, history, writing, and emergency relief."
        }
        _chatMessages.value = listOf(ChatMessage(sender = "ai", text = initialGreeting))
    }

    fun regenerateLastMessage() {
        val messages = _chatMessages.value
        val lastUserMsg = messages.lastOrNull { it.sender == "user" }
        if (lastUserMsg != null && !_isAiLoading.value) {
            if (messages.isNotEmpty() && messages.last().sender == "ai") {
                _chatMessages.value = messages.dropLast(1)
            }
            sendChatbotMessage(lastUserMsg.text)
        }
    }

    private fun getQuickChatbotAnswer(q: String, lang: SupportedLanguage): String {
        val lower = q.lowercase()
        return when (lang) {
            SupportedLanguage.KANNADA -> when {
                lower.contains("food") || lower.contains("ಆಹಾರ") -> "ಅಕ್ಷಯಪಾತ್ರ ಮತ್ತು ಇಂದಿರಾ ಕ್ಯಾಂಟೀನ್ ಕೇಂದ್ರಗಳಲ್ಲಿ ದಿನಕ್ಕೆ 10,000+ ಊಟದ ಪ್ಯಾಕೆಟ್‌ಗಳು ಲಭ್ಯವಿವೆ."
                lower.contains("medic") || lower.contains("ಔಷಧ") -> "ವಿಕ್ಟೋರಿಯಾ ಆಸ್ಪತ್ರೆ ಮತ್ತು ರೆಡ್ ಕ್ರಾಸ್ ಮೊಬೈಲ್ ಕ್ಲಿನಿಕ್ 24/7 ಲಭ್ಯವಿದೆ. ತುರ್ತು ಕರೆ: 108."
                lower.contains("shelter") || lower.contains("ಆಶ್ರಯ") -> "ಕಂಠೀರವ ಕ್ರೀಡಾಂಗಣ ಹಾಗೂ ಸಮುದಾಯ ಭವನಗಳಲ್ಲಿ ಸುರಕ್ಷಿತ ಆಶ್ರಯ ಮತ್ತು ಹೊದಿಕೆಗಳು ಲಭ್ಯ."
                else -> "ನಿಮ್ಮ ವಿನಂತಿಯನ್ನು ವಿಪತ್ತು ನಿರ್ವಹಣಾ ತಂಡಕ್ಕೆ ಕಳುಹಿಸಲಾಗಿದೆ. ತಕ್ಷಣವೇ ಸಂಪರ್ಕಿಸಲಾಗುವುದು."
            }
            SupportedLanguage.HINDI -> when {
                lower.contains("food") || lower.contains("भोजन") || lower.contains("राशन") -> "अक्षय पात्र रिलीफ सेंटर से ताज़ा भोजन पैकेट और पीने का पानी उपलब्ध कराया जा रहा है।"
                lower.contains("medic") || lower.contains("दवा") || lower.contains("अस्पताल") -> "रेड क्रॉस और सरकारी मेडिकल टीम 24/7 सक्रिय हैं। एम्बुलेंस के लिए 108 पर कॉल करें।"
                lower.contains("shelter") || lower.contains("आश्रय") -> "निकटतम सुरक्षित राहत शिविर और रेन बसेरे कांतीरवा स्टेडियम में स्थापित किए गए हैं।"
                else -> "आपकी आवश्यकता दर्ज कर ली गई है। निकटतम स्वयंसेवक जल्द आपसे संपर्क करेंगे।"
            }
            SupportedLanguage.ENGLISH -> when {
                lower.contains("food") -> "Food distribution camps are active at Rajajinagar and Koramangala. Over 1,500 hot meal packs available right now."
                lower.contains("medic") -> "Critical medical camps & ambulances are staged at Victoria Hospital and Red Cross Base. Direct hotline: 108."
                lower.contains("shelter") -> "Emergency weather-proof family tents and dry blankets are ready at Kanteerava Indoor Stadium."
                else -> "Your distress query has been routed to the live dispatch queue. Volunteers are reviewing it."
            }
        }
    }

    private fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest("HB-Salt-2026::$password".toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
