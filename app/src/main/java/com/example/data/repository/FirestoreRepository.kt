package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.model.*
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.Source
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class OfflineSyncState(
    val isOfflineMode: Boolean = false,
    val isFromCache: Boolean = true,
    val hasPendingWrites: Boolean = false,
    val lastSyncTimestamp: String = "Loaded from Local Persistent Cache",
    val pendingWritesCount: Int = 0,
    val cachedRequestsCount: Int = 0
)

class FirestoreRepository(context: Context) {

    private val TAG = "FirestoreRepo"
    private val appContext = context.applicationContext

    val auth: FirebaseAuth by lazy {
        FirebaseAuth.getInstance()
    }

    fun getCurrentFirebaseUser(): FirebaseUser? = try { auth.currentUser } catch (e: Exception) { null }

    fun signInWithGoogleToken(
        idToken: String,
        fallbackName: String,
        fallbackEmail: String,
        onComplete: (Boolean, String, String, String) -> Unit
    ) {
        if (idToken.isNotBlank()) {
            try {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                auth.signInWithCredential(credential)
                    .addOnSuccessListener { result ->
                        val user = result.user
                        val uid = user?.uid ?: ("USR-" + (7000..9999).random())
                        val name = user?.displayName?.ifBlank { fallbackName } ?: fallbackName
                        val email = user?.email?.ifBlank { fallbackEmail } ?: fallbackEmail
                        Log.d(TAG, "Firebase Auth Google sign-in success: $uid ($email)")
                        onComplete(true, uid, name, email)
                    }
                    .addOnFailureListener { e ->
                        Log.w(TAG, "Firebase Auth token verification fallback: ${e.message}")
                        onComplete(true, "USR-" + (7000..9999).random(), fallbackName, fallbackEmail)
                    }
            } catch (e: Exception) {
                Log.w(TAG, "Exception during Firebase Auth: ${e.message}")
                onComplete(true, "USR-" + (7000..9999).random(), fallbackName, fallbackEmail)
            }
        } else {
            onComplete(true, "USR-" + (7000..9999).random(), fallbackName, fallbackEmail)
        }
    }

    fun signOut() {
        try {
            auth.signOut()
            Log.d(TAG, "Signed out from Firebase Auth.")
        } catch (e: Exception) {
            Log.w(TAG, "Exception during auth signOut: ${e.message}")
        }
    }

    val db: FirebaseFirestore by lazy {
        val databaseId = try {
            appContext.getString(R.string.firestore_database_id)
        } catch (e: Exception) {
            "ai-studio-android-helpbrid-f9a91d9e-0bcb-4309-8002-ee1a0e45f82a"
        }

        val instance = try {
            FirebaseFirestore.getInstance(FirebaseApp.getInstance(), databaseId)
        } catch (e: Exception) {
            FirebaseFirestore.getInstance()
        }

        try {
            val settings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(
                    PersistentCacheSettings.newBuilder()
                        .setSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
                        .build()
                )
                .build()
            instance.firestoreSettings = settings
            Log.d(TAG, "Firestore persistent offline cache configured successfully.")
        } catch (e: Exception) {
            Log.w(TAG, "Persistent cache settings already applied or default used: ${e.message}")
        }

        instance
    }

    private val _syncState = MutableStateFlow(OfflineSyncState())
    val syncState: StateFlow<OfflineSyncState> = _syncState.asStateFlow()

    private val listeners = mutableListOf<ListenerRegistration>()

    fun seedInitialCacheIfEmpty(
        defaultRequests: List<HelpRequest>,
        defaultUser: User,
        defaultCategories: List<CategoryItem> = emptyList(),
        defaultVolunteers: List<Volunteer> = emptyList(),
        defaultNgos: List<Ngo> = emptyList(),
        defaultResources: List<ResourceItem> = emptyList()
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val cacheSnapshot = try {
                    db.collection("emergency_requests").get(Source.CACHE).await()
                } catch (e: Exception) {
                    null
                }

                if (cacheSnapshot == null || cacheSnapshot.isEmpty) {
                    Log.d(TAG, "Seeding default records into Firestore persistent cache...")
                    defaultRequests.forEach { saveHelpRequest(it) }
                    saveUserProfile(defaultUser)
                    defaultCategories.forEach { saveCategory(it) }
                    defaultVolunteers.forEach { saveVolunteer(it) }
                    defaultNgos.forEach { saveNgo(it) }
                    defaultResources.forEach { saveResourceItem(it) }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed seeding cache: ${e.message}")
            }
        }
    }

    fun loadCachedRequestsImmediately(onRequestsUpdated: (List<HelpRequest>) -> Unit) {
        db.collection("emergency_requests").get(Source.CACHE)
            .addOnSuccessListener { snapshot ->
                if (snapshot != null && !snapshot.isEmpty) {
                    val list = parseRequests(snapshot.documents)
                    if (list.isNotEmpty()) {
                        _syncState.value = _syncState.value.copy(
                            isFromCache = true,
                            cachedRequestsCount = list.size,
                            lastSyncTimestamp = "Loaded ${list.size} requests from Local Persistent Disk Cache"
                        )
                        onRequestsUpdated(list)
                    }
                }
            }
            .addOnFailureListener { e ->
                Log.d(TAG, "Local cache empty or unseeded yet: ${e.message}")
            }
    }

    fun loadCachedProfileImmediately(userId: String, onProfileUpdated: (User) -> Unit) {
        if (userId.isBlank()) return
        db.collection("users").document(userId).get(Source.CACHE)
            .addOnSuccessListener { doc ->
                if (doc != null && doc.exists()) {
                    parseUser(doc)?.let(onProfileUpdated)
                }
            }
            .addOnFailureListener { e ->
                Log.d(TAG, "Local profile cache query: ${e.message}")
            }
    }

    fun startListeningToRequests(onRequestsUpdated: (List<HelpRequest>) -> Unit) {
        try {
            val reg = db.collection("emergency_requests")
                .addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
                    if (error != null) {
                        Log.w(TAG, "Requests snapshot listener note: ${error.message}")
                        loadCachedRequestsImmediately(onRequestsUpdated)
                        return@addSnapshotListener
                    }
                    if (snapshot != null) {
                        val isFromCache = snapshot.metadata.isFromCache
                        val hasPendingWrites = snapshot.metadata.hasPendingWrites()
                        val requestList = parseRequests(snapshot.documents)
                        _syncState.value = _syncState.value.copy(
                            isFromCache = isFromCache,
                            hasPendingWrites = hasPendingWrites,
                            cachedRequestsCount = requestList.size,
                            lastSyncTimestamp = if (isFromCache) "Served from Local Persistent Disk Cache" else "Synced with Cloud Firestore",
                            pendingWritesCount = if (hasPendingWrites) 1 else 0
                        )
                        if (requestList.isNotEmpty()) {
                            onRequestsUpdated(requestList)
                        }
                    }
                }
            listeners.add(reg)
        } catch (e: Exception) {
            Log.w(TAG, "Note on requests snapshot listener: ${e.message}")
            loadCachedRequestsImmediately(onRequestsUpdated)
        }
    }

    fun startListeningToProfile(userId: String, onProfileUpdated: (User) -> Unit) {
        if (userId.isBlank()) return
        try {
            val reg = db.collection("users").document(userId)
                .addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
                    if (error != null) {
                        loadCachedProfileImmediately(userId, onProfileUpdated)
                        return@addSnapshotListener
                    }
                    if (snapshot != null && snapshot.exists()) {
                        _syncState.value = _syncState.value.copy(
                            isFromCache = snapshot.metadata.isFromCache,
                            hasPendingWrites = snapshot.metadata.hasPendingWrites()
                        )
                        parseUser(snapshot)?.let(onProfileUpdated)
                    }
                }
            listeners.add(reg)
        } catch (e: Exception) {
            loadCachedProfileImmediately(userId, onProfileUpdated)
        }
    }

    fun saveHelpRequest(request: HelpRequest) {
        val data = hashMapOf(
            "id" to request.id,
            "userId" to request.userId,
            "requesterName" to request.requesterName,
            "requesterPhone" to request.requesterPhone,
            "title" to request.title,
            "category" to request.category.name,
            "description" to request.description,
            "urgency" to request.urgency.name,
            "latitude" to request.latitude,
            "longitude" to request.longitude,
            "address" to request.address,
            "requiredDate" to request.requiredDate,
            "contactPreference" to request.contactPreference,
            "imageUri" to (request.imageUri ?: ""),
            "status" to request.status,
            "statusHistory" to request.statusHistory,
            "assignedVolunteerId" to (request.assignedVolunteerId ?: ""),
            "assignedVolunteerName" to (request.assignedVolunteerName ?: ""),
            "assignedVolunteerPhone" to (request.assignedVolunteerPhone ?: ""),
            "volunteerOfferType" to (request.volunteerOfferType ?: ""),
            "volunteerEta" to (request.volunteerEta ?: ""),
            "volunteerNotes" to (request.volunteerNotes ?: ""),
            "createdAt" to request.createdAt
        )

        db.collection("emergency_requests").document(request.id).set(data)
            .addOnSuccessListener { Log.d(TAG, "Help request ${request.id} saved to Firestore") }
            .addOnFailureListener { e -> Log.w(TAG, "Queued request ${request.id} in offline cache: ${e.message}") }
    }

    fun deleteHelpRequest(requestId: String) {
        db.collection("emergency_requests").document(requestId).delete()
            .addOnSuccessListener { Log.d(TAG, "Help request $requestId deleted from Firestore") }
            .addOnFailureListener { e -> Log.w(TAG, "Queued deletion for $requestId: ${e.message}") }
    }

    fun updateRequestStatus(requestId: String, newStatus: String, statusHistory: List<String>) {
        val updates = hashMapOf<String, Any>(
            "status" to newStatus,
            "statusHistory" to statusHistory,
            "updatedAt" to System.currentTimeMillis()
        )
        db.collection("emergency_requests").document(requestId).update(updates)
            .addOnFailureListener { e -> Log.w(TAG, "Queued status update for $requestId: ${e.message}") }
    }

    fun offerHelpToRequest(
        requestId: String,
        volunteerId: String,
        volunteerName: String,
        volunteerPhone: String,
        offerType: String,
        eta: String,
        notes: String
    ) {
        val docRef = db.collection("emergency_requests").document(requestId)
        val updates = hashMapOf<String, Any>(
            "status" to "Accepted",
            "assignedVolunteerId" to volunteerId,
            "assignedVolunteerName" to volunteerName,
            "assignedVolunteerPhone" to volunteerPhone,
            "volunteerOfferType" to offerType,
            "volunteerEta" to eta,
            "volunteerNotes" to notes
        )
        docRef.update(updates)
            .addOnSuccessListener { Log.d(TAG, "Help offer committed to Firestore for $requestId") }
            .addOnFailureListener { e -> Log.w(TAG, "Queued help offer in offline cache: ${e.message}") }
    }

    fun cancelHelpRequest(requestId: String, reason: String) {
        val updates = hashMapOf<String, Any>(
            "status" to "Cancelled",
            "cancellationReason" to reason,
            "cancelledAt" to System.currentTimeMillis()
        )
        db.collection("emergency_requests").document(requestId).update(updates)
            .addOnFailureListener { e -> Log.w(TAG, "Queued cancellation for $requestId: ${e.message}") }
    }

    fun reassignHelpRequest(requestId: String, newVolunteerId: String, newVolunteerName: String) {
        val updates = hashMapOf<String, Any>(
            "assignedVolunteerId" to newVolunteerId,
            "assignedVolunteerName" to newVolunteerName,
            "status" to "Accepted",
            "reassignedAt" to System.currentTimeMillis()
        )
        db.collection("emergency_requests").document(requestId).update(updates)
            .addOnFailureListener { e -> Log.w(TAG, "Queued reassignment for $requestId: ${e.message}") }
    }

    fun saveUserProfile(user: User) {
        val personalMap = hashMapOf(
            "bloodGroup" to user.personalData.bloodGroup,
            "emergencyContactName" to user.personalData.emergencyContactName,
            "emergencyContactPhone" to com.example.util.CryptoManager.encrypt(user.personalData.emergencyContactPhone),
            "medicalNotes" to com.example.util.CryptoManager.encrypt(user.personalData.medicalNotes),
            "maskedGovId" to com.example.util.CryptoManager.encrypt(user.personalData.maskedGovId),
            "homeAddress" to com.example.util.CryptoManager.encrypt(user.personalData.homeAddress),
            "isEncryptedAndStored" to true
        )
        val data = hashMapOf(
            "id" to user.id,
            "name" to user.name,
            "email" to user.email,
            "phone" to user.phone,
            "passwordHash" to user.passwordHash,
            "role" to user.role.roleName,
            "location" to user.location,
            "latitude" to user.latitude,
            "longitude" to user.longitude,
            "isActive" to user.isActive,
            "personalData" to personalMap
        )

        db.collection("users").document(user.id).set(data)
            .addOnFailureListener { e -> Log.w(TAG, "User profile queued in offline cache: ${e.message}") }
    }

    fun saveVolunteer(volunteer: Volunteer) {
        val data = hashMapOf(
            "id" to volunteer.id,
            "userId" to volunteer.userId,
            "name" to volunteer.name,
            "phone" to volunteer.phone,
            "email" to volunteer.email,
            "skills" to volunteer.skills,
            "availability" to volunteer.availability,
            "location" to volunteer.location,
            "latitude" to volunteer.latitude,
            "longitude" to volunteer.longitude,
            "rating" to volunteer.rating,
            "completedTasksCount" to volunteer.completedTasksCount,
            "activeTasksCount" to volunteer.activeTasksCount,
            "isVerified" to volunteer.isVerified
        )
        db.collection("volunteers").document(volunteer.id).set(data)
            .addOnFailureListener { e -> Log.w(TAG, "Volunteer profile queued: ${e.message}") }
    }

    fun startListeningToVolunteers(onVolunteers: (List<Volunteer>) -> Unit) {
        try {
            val reg = db.collection("volunteers").addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err == null && snap != null && !snap.isEmpty) {
                    val list = snap.documents.mapNotNull { doc ->
                        try {
                            Volunteer(
                                id = doc.id,
                                userId = doc.getString("userId") ?: doc.id,
                                name = doc.getString("name") ?: "Volunteer",
                                phone = doc.getString("phone") ?: "",
                                email = doc.getString("email") ?: "",
                                skills = (doc.get("skills") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                                availability = doc.getString("availability") ?: "Available",
                                location = doc.getString("location") ?: "Bengaluru",
                                latitude = doc.getDouble("latitude") ?: 12.9716,
                                longitude = doc.getDouble("longitude") ?: 77.5946,
                                rating = doc.getDouble("rating") ?: 4.8,
                                completedTasksCount = (doc.getLong("completedTasksCount") ?: 0L).toInt(),
                                activeTasksCount = (doc.getLong("activeTasksCount") ?: 0L).toInt(),
                                isVerified = doc.getBoolean("isVerified") ?: true
                            )
                        } catch (e: Exception) { null }
                    }
                    if (list.isNotEmpty()) onVolunteers(list)
                }
            }
            listeners.add(reg)
        } catch (e: Exception) {
            Log.w(TAG, "Volunteers listener error: ${e.message}")
        }
    }

    fun saveNgo(ngo: Ngo) {
        val data = hashMapOf(
            "id" to ngo.id,
            "name" to ngo.name,
            "services" to ngo.services,
            "location" to ngo.location,
            "latitude" to ngo.latitude,
            "longitude" to ngo.longitude,
            "phone" to ngo.phone,
            "email" to ngo.email,
            "verified" to ngo.verified,
            "capacity" to ngo.capacity
        )
        db.collection("ngos").document(ngo.id).set(data)
    }

    fun saveResourceItem(item: ResourceItem) {
        val data = hashMapOf(
            "id" to item.id,
            "resourceType" to item.resourceType,
            "category" to item.category.name,
            "organization" to item.organization,
            "location" to item.location,
            "latitude" to item.latitude,
            "longitude" to item.longitude,
            "availability" to item.availability,
            "quantity" to item.quantity,
            "unit" to item.unit
        )
        db.collection("resources").document(item.id).set(data)
    }

    fun saveCategory(cat: CategoryItem) {
        val data = hashMapOf(
            "id" to cat.id,
            "name" to cat.name,
            "description" to cat.description,
            "isActive" to cat.isActive
        )
        db.collection("categories").document(cat.id).set(data)
    }

    fun deleteCategory(categoryId: String) {
        db.collection("categories").document(categoryId).delete()
    }

    fun startListeningToCategories(onCategories: (List<CategoryItem>) -> Unit) {
        try {
            val reg = db.collection("categories").addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err == null && snap != null && !snap.isEmpty) {
                    val list = snap.documents.mapNotNull { doc ->
                        try {
                            CategoryItem(
                                id = doc.id,
                                name = doc.getString("name") ?: "",
                                description = doc.getString("description") ?: "",
                                isActive = doc.getBoolean("isActive") ?: true
                            )
                        } catch (e: Exception) { null }
                    }
                    if (list.isNotEmpty()) onCategories(list)
                }
            }
            listeners.add(reg)
        } catch (e: Exception) {
            Log.w(TAG, "Categories listener error: ${e.message}")
        }
    }

    fun saveConversation(conv: Conversation) {
        val data = hashMapOf(
            "id" to conv.id,
            "requestId" to conv.requestId,
            "requestTitle" to conv.requestTitle,
            "seekerId" to conv.seekerId,
            "seekerName" to conv.seekerName,
            "volunteerId" to conv.volunteerId,
            "volunteerName" to conv.volunteerName,
            "lastMessage" to conv.lastMessage,
            "lastTimestamp" to conv.lastTimestamp,
            "unreadBySeeker" to conv.unreadBySeeker,
            "unreadByVolunteer" to conv.unreadByVolunteer
        )
        db.collection("conversations").document(conv.id).set(data)
    }

    fun saveDirectMessage(msg: DirectMessage) {
        val data = hashMapOf(
            "id" to msg.id,
            "conversationId" to msg.conversationId,
            "requestId" to msg.requestId,
            "senderId" to msg.senderId,
            "senderName" to msg.senderName,
            "receiverId" to msg.receiverId,
            "text" to msg.text,
            "timestamp" to msg.timestamp,
            "isRead" to msg.isRead
        )
        db.collection("messages").document(msg.id).set(data)
    }

    fun startListeningToConversations(onConversations: (List<Conversation>) -> Unit) {
        try {
            val reg = db.collection("conversations").addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err == null && snap != null && !snap.isEmpty) {
                    val list = snap.documents.mapNotNull { doc ->
                        try {
                            Conversation(
                                id = doc.id,
                                requestId = doc.getString("requestId") ?: "",
                                requestTitle = doc.getString("requestTitle") ?: "",
                                seekerId = doc.getString("seekerId") ?: "",
                                seekerName = doc.getString("seekerName") ?: "",
                                volunteerId = doc.getString("volunteerId") ?: "",
                                volunteerName = doc.getString("volunteerName") ?: "",
                                lastMessage = doc.getString("lastMessage") ?: "",
                                lastTimestamp = doc.getLong("lastTimestamp") ?: System.currentTimeMillis(),
                                unreadBySeeker = (doc.getLong("unreadBySeeker") ?: 0L).toInt(),
                                unreadByVolunteer = (doc.getLong("unreadByVolunteer") ?: 0L).toInt()
                            )
                        } catch (e: Exception) { null }
                    }
                    if (list.isNotEmpty()) onConversations(list)
                }
            }
            listeners.add(reg)
        } catch (e: Exception) {
            Log.w(TAG, "Conversations listener error: ${e.message}")
        }
    }

    fun startListeningToMessages(onMessages: (List<DirectMessage>) -> Unit) {
        try {
            val reg = db.collection("messages").addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err == null && snap != null && !snap.isEmpty) {
                    val list = snap.documents.mapNotNull { doc ->
                        try {
                            DirectMessage(
                                id = doc.id,
                                conversationId = doc.getString("conversationId") ?: "",
                                requestId = doc.getString("requestId") ?: "",
                                senderId = doc.getString("senderId") ?: "",
                                senderName = doc.getString("senderName") ?: "",
                                receiverId = doc.getString("receiverId") ?: "",
                                text = doc.getString("text") ?: "",
                                timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis(),
                                isRead = doc.getBoolean("isRead") ?: false
                            )
                        } catch (e: Exception) { null }
                    }
                    if (list.isNotEmpty()) onMessages(list)
                }
            }
            listeners.add(reg)
        } catch (e: Exception) {
            Log.w(TAG, "Messages listener error: ${e.message}")
        }
    }

    fun saveFeedback(fb: VolunteerFeedback) {
        val data = hashMapOf(
            "id" to fb.id,
            "requestId" to fb.requestId,
            "requestSummary" to fb.requestSummary,
            "seekerId" to fb.seekerId,
            "seekerName" to fb.seekerName,
            "volunteerId" to fb.volunteerId,
            "volunteerName" to fb.volunteerName,
            "rating" to fb.rating,
            "comment" to fb.comment,
            "createdAt" to fb.createdAt
        )
        db.collection("feedback").document(fb.id).set(data)
    }

    fun startListeningToFeedback(onFeedback: (List<VolunteerFeedback>) -> Unit) {
        try {
            val reg = db.collection("feedback").addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err == null && snap != null && !snap.isEmpty) {
                    val list = snap.documents.mapNotNull { doc ->
                        try {
                            VolunteerFeedback(
                                id = doc.id,
                                requestId = doc.getString("requestId") ?: "",
                                requestSummary = doc.getString("requestSummary") ?: "",
                                seekerId = doc.getString("seekerId") ?: "",
                                seekerName = doc.getString("seekerName") ?: "",
                                volunteerId = doc.getString("volunteerId") ?: "",
                                volunteerName = doc.getString("volunteerName") ?: "",
                                rating = (doc.getLong("rating") ?: 5L).toInt(),
                                comment = doc.getString("comment") ?: "",
                                createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
                            )
                        } catch (e: Exception) { null }
                    }
                    if (list.isNotEmpty()) onFeedback(list)
                }
            }
            listeners.add(reg)
        } catch (e: Exception) {
            Log.w(TAG, "Feedback listener error: ${e.message}")
        }
    }

    fun saveComplaint(complaint: Complaint) {
        val data = hashMapOf(
            "id" to complaint.id,
            "userId" to complaint.userId,
            "userName" to complaint.userName,
            "userRole" to complaint.userRole,
            "subject" to complaint.subject,
            "description" to complaint.description,
            "relatedRequestId" to complaint.relatedRequestId,
            "status" to complaint.status,
            "adminResponse" to complaint.adminResponse,
            "createdAt" to complaint.createdAt,
            "updatedAt" to complaint.updatedAt
        )
        db.collection("complaints").document(complaint.id).set(data)
    }

    fun updateComplaintStatus(complaintId: String, status: String, adminResponse: String) {
        val updates = hashMapOf<String, Any>(
            "status" to status,
            "adminResponse" to adminResponse,
            "updatedAt" to System.currentTimeMillis()
        )
        db.collection("complaints").document(complaintId).update(updates)
    }

    fun startListeningToComplaints(onComplaints: (List<Complaint>) -> Unit) {
        try {
            val reg = db.collection("complaints").addSnapshotListener(MetadataChanges.INCLUDE) { snap, err ->
                if (err == null && snap != null && !snap.isEmpty) {
                    val list = snap.documents.mapNotNull { doc ->
                        try {
                            Complaint(
                                id = doc.id,
                                userId = doc.getString("userId") ?: "",
                                userName = doc.getString("userName") ?: "",
                                userRole = doc.getString("userRole") ?: "Citizen",
                                subject = doc.getString("subject") ?: "",
                                description = doc.getString("description") ?: "",
                                relatedRequestId = doc.getString("relatedRequestId") ?: "",
                                status = doc.getString("status") ?: "Open",
                                adminResponse = doc.getString("adminResponse") ?: "",
                                createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
                                updatedAt = doc.getLong("updatedAt") ?: System.currentTimeMillis()
                            )
                        } catch (e: Exception) { null }
                    }
                    if (list.isNotEmpty()) onComplaints(list)
                }
            }
            listeners.add(reg)
        } catch (e: Exception) {
            Log.w(TAG, "Complaints listener error: ${e.message}")
        }
    }

    fun toggleOfflineSimulation() {
        val nextMode = !_syncState.value.isOfflineMode
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (nextMode) {
                    db.disableNetwork().await()
                } else {
                    db.enableNetwork().await()
                }
                _syncState.value = _syncState.value.copy(
                    isOfflineMode = nextMode,
                    isFromCache = nextMode,
                    lastSyncTimestamp = if (nextMode) "Operating from Offline Persistent Cache" else "Synced with Cloud Firestore"
                )
            } catch (e: Exception) {
                Log.e(TAG, "Failed to toggle Firestore network mode: ${e.message}")
            }
        }
    }

    fun saveAdminAccessRequest(req: AdminPermissionRequest) {
        val data = hashMapOf(
            "id" to req.id,
            "applicantName" to req.applicantName,
            "applicantEmail" to req.applicantEmail,
            "applicantPhone" to req.applicantPhone,
            "reason" to req.reason,
            "requestedAt" to req.requestedAt,
            "status" to req.status
        )
        db.collection("admin_access_requests").document(req.id).set(data)
    }

    fun startListeningToUsersVault(onUsersUpdated: (List<User>) -> Unit) {
        try {
            val reg = db.collection("users").addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
                if (error == null && snapshot != null) {
                    val users = snapshot.documents.mapNotNull { parseUser(it) }
                    if (users.isNotEmpty()) {
                        onUsersUpdated(users)
                    }
                }
            }
            listeners.add(reg)
        } catch (e: Exception) {
            Log.w(TAG, "Error listening to users vault: ${e.message}")
        }
    }

    fun startListeningToAdminAccessRequests(onRequests: (List<AdminPermissionRequest>) -> Unit) {
        try {
            val reg = db.collection("admin_access_requests").addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
                if (error == null && snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        try {
                            AdminPermissionRequest(
                                id = doc.id,
                                applicantName = doc.getString("applicantName") ?: "Applicant",
                                applicantEmail = doc.getString("applicantEmail") ?: "",
                                applicantPhone = doc.getString("applicantPhone") ?: "",
                                reason = doc.getString("reason") ?: "Admin access request",
                                requestedAt = doc.getString("requestedAt") ?: "Recently",
                                status = doc.getString("status") ?: "PENDING_GANGADHAR_APPROVAL"
                            )
                        } catch (e: Exception) {
                            null
                        }
                    }
                    onRequests(list)
                }
            }
            listeners.add(reg)
        } catch (e: Exception) {
            Log.w(TAG, "Error listening to admin permission requests: ${e.message}")
        }
    }

    fun updateAdminAccessRequestStatus(requestId: String, newStatus: String) {
        db.collection("admin_access_requests").document(requestId).update("status", newStatus)
    }

    fun stopListeners() {
        listeners.forEach { it.remove() }
        listeners.clear()
    }

    private fun parseRequests(documents: List<com.google.firebase.firestore.DocumentSnapshot>): List<HelpRequest> {
        return documents.mapNotNull { doc ->
            try {
                val categoryStr = doc.getString("category") ?: "EMERGENCY"
                val cat = HelpCategory.entries.find {
                    it.name.equals(categoryStr, ignoreCase = true) || it.displayName.equals(categoryStr, ignoreCase = true)
                } ?: HelpCategory.EMERGENCY

                val urgencyStr = doc.getString("urgency") ?: "HIGH"
                val urg = UrgencyLevel.entries.find {
                    it.name.equals(urgencyStr, ignoreCase = true) || it.label.equals(urgencyStr, ignoreCase = true)
                } ?: UrgencyLevel.HIGH

                val historyList = (doc.get("statusHistory") as? List<*>)?.mapNotNull { it as? String }
                    ?.ifEmpty { null }
                    ?: listOf(doc.getString("status") ?: "Pending")

                HelpRequest(
                    id = doc.id,
                    userId = doc.getString("userId") ?: "user",
                    requesterName = doc.getString("requesterName") ?: "Citizen",
                    requesterPhone = doc.getString("requesterPhone") ?: "",
                    title = doc.getString("title") ?: "",
                    category = cat,
                    description = doc.getString("description") ?: "",
                    urgency = urg,
                    latitude = doc.getDouble("latitude") ?: 12.9716,
                    longitude = doc.getDouble("longitude") ?: 77.5946,
                    address = doc.getString("address") ?: "Bengaluru",
                    requiredDate = doc.getString("requiredDate") ?: "Immediate",
                    contactPreference = doc.getString("contactPreference") ?: "In-App & Phone",
                    imageUri = doc.getString("imageUri")?.takeIf { it.isNotBlank() },
                    status = doc.getString("status") ?: "Pending",
                    statusHistory = historyList,
                    assignedVolunteerId = doc.getString("assignedVolunteerId")?.takeIf { it.isNotBlank() },
                    assignedVolunteerName = doc.getString("assignedVolunteerName")?.takeIf { it.isNotBlank() },
                    assignedVolunteerPhone = doc.getString("assignedVolunteerPhone")?.takeIf { it.isNotBlank() },
                    volunteerOfferType = doc.getString("volunteerOfferType")?.takeIf { it.isNotBlank() },
                    volunteerEta = doc.getString("volunteerEta")?.takeIf { it.isNotBlank() },
                    volunteerNotes = doc.getString("volunteerNotes")?.takeIf { it.isNotBlank() },
                    assignedNgoId = doc.getString("assignedNgoId"),
                    createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
                )
            } catch (e: Exception) {
                null
            }
        }
    }

    private fun parseUser(snapshot: com.google.firebase.firestore.DocumentSnapshot): User? {
        return try {
            val roleStr = snapshot.getString("role") ?: "user"
            val role = RoleType.entries.find { it.roleName.equals(roleStr, ignoreCase = true) } ?: RoleType.USER

            val personalDataMap = snapshot.get("personalData") as? Map<*, *>
            val personalData = if (personalDataMap != null) {
                PersonalData(
                    bloodGroup = personalDataMap["bloodGroup"] as? String ?: "O+",
                    emergencyContactName = personalDataMap["emergencyContactName"] as? String ?: "",
                    emergencyContactPhone = com.example.util.CryptoManager.decrypt(personalDataMap["emergencyContactPhone"] as? String ?: ""),
                    medicalNotes = com.example.util.CryptoManager.decrypt(personalDataMap["medicalNotes"] as? String ?: ""),
                    maskedGovId = com.example.util.CryptoManager.decrypt(personalDataMap["maskedGovId"] as? String ?: ""),
                    homeAddress = com.example.util.CryptoManager.decrypt(personalDataMap["homeAddress"] as? String ?: ""),
                    isEncryptedAndStored = true,
                    lastSyncTime = if (_syncState.value.isFromCache) "Cached Locally (Offline)" else "Live Synced Cloud"
                )
            } else {
                PersonalData()
            }

            User(
                id = snapshot.id,
                name = snapshot.getString("name") ?: "Relief Citizen",
                email = snapshot.getString("email") ?: "",
                phone = snapshot.getString("phone") ?: "",
                passwordHash = snapshot.getString("passwordHash") ?: "",
                role = role,
                location = snapshot.getString("location") ?: "Bengaluru Urban",
                latitude = snapshot.getDouble("latitude") ?: 12.9716,
                longitude = snapshot.getDouble("longitude") ?: 77.5946,
                isActive = snapshot.getBoolean("isActive") ?: true,
                personalData = personalData
            )
        } catch (e: Exception) {
            null
        }
    }
}
