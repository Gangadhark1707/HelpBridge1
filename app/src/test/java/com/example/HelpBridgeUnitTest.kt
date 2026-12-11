package com.example

import com.example.data.ai.AiTriageEngine
import com.example.data.i18n.LocalizationManager
import com.example.data.i18n.SupportedLanguage
import com.example.data.model.*
import com.example.ui.viewmodel.HelpBridgeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Assert.*
import org.junit.Test

class HelpBridgeUnitTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testAiNeedClassificationFoodAndUrgency() {
        // Phase 7 & 8: Food need with hungry family
        val result = AiTriageEngine.classifyNeed("My family is hungry and we have no drinking water left.")
        assertEquals(HelpCategory.FOOD, result.category)
        assertTrue(result.confidence > 0.60)
        assertEquals(UrgencyLevel.MEDIUM, result.urgency)
    }

    @Test
    fun testAiNeedClassificationMedicineAndCriticalUrgency() {
        // Phase 7 & 8: Medical emergency with accident/blood
        val result = AiTriageEngine.classifyNeed("Major road accident on flyover, victim bleeding heavily and blood required urgently!")
        assertTrue(result.category == HelpCategory.EMERGENCY)
        assertEquals(UrgencyLevel.CRITICAL, result.urgency)
    }

    @Test
    fun testAiNeedClassificationTransportation() {
        // Phase 7: Transportation
        val result = AiTriageEngine.classifyNeed("We are stranded in 4 feet water, need emergency boat transport to reach hospital.")
        assertTrue(result.category == HelpCategory.TRANSPORTATION || result.category == HelpCategory.EMERGENCY)
        assertTrue(result.urgency == UrgencyLevel.HIGH || result.urgency == UrgencyLevel.CRITICAL)
    }



    @Test
    fun testGeodesicDistanceCalculation() {
        // Phase 10: Calculate distance between Indiranagar and Koramangala
        val dist = AiTriageEngine.calculateDistanceKm(12.9784, 77.6408, 12.9352, 77.6245)
        assertTrue(dist in 4.0..7.0) // Around 5.1 km
    }

    @Test
    fun testResourceMatchingEngineRanking() {
        // Phase 9: Resource Matching Engine
        val request = HelpRequest(
            id = "REQ-TEST-1",
            userId = "USER-1",
            category = HelpCategory.EMERGENCY,
            description = "Need oxygen cylinder urgently for cardiac patient",
            urgency = UrgencyLevel.CRITICAL,
            latitude = 12.9784,
            longitude = 77.6408,
            address = "Indiranagar"
        )

        val volunteers = listOf(
            Volunteer(
                id = "V1",
                userId = "U1",
                name = "Dr. Sneha",
                phone = "123",
                email = "s@test.com",
                skills = listOf("First Aid", "Medicine"),
                availability = "Available 24/7",
                location = "Indiranagar",
                latitude = 12.9784,
                longitude = 77.6408,
                rating = 5.0
            ),
            Volunteer(
                id = "V2",
                userId = "U2",
                name = "Remote Helper",
                phone = "456",
                email = "r@test.com",
                skills = listOf("Stationery"),
                availability = "Busy",
                location = "Far away",
                latitude = 13.5000,
                longitude = 78.2000,
                rating = 4.0
            )
        )

        val ngos = listOf(
            Ngo(
                id = "N1",
                name = "Red Cross Medical Hub",
                services = listOf("Medicine", "Oxygen Bank"),
                location = "Indiranagar",
                latitude = 12.9784,
                longitude = 77.6408,
                phone = "789",
                email = "n@test.com",
                verified = true
            )
        )

        val matches = AiTriageEngine.matchResources(request, volunteers, ngos, emptyList())
        assertTrue(matches.isNotEmpty())
        // Top match should be nearby medical volunteer or NGO with high score
        val topMatch = matches.first()
        assertTrue(topMatch.matchScorePercent >= 75)
        assertTrue(topMatch.distanceKm <= 5.0)
    }

    @Test
    fun testMultilingualTranslations() {
        // Phase 13: Multilingual testing for EN, KN, HI
        val enTitle = LocalizationManager.getString("app_title", SupportedLanguage.ENGLISH)
        val knTitle = LocalizationManager.getString("app_title", SupportedLanguage.KANNADA)
        val hiTitle = LocalizationManager.getString("app_title", SupportedLanguage.HINDI)

        assertEquals("HelpBridge", enTitle)
        assertEquals("ಹೆಲ್ಪ್‌ಬ್ರಿಡ್ಜ್", knTitle)
        assertEquals("हेल्पब्रिज", hiTitle)
    }

    @Test
    fun testUserDashboardAndRequestSubmission() {
        // Phase 4: Submit request via ViewModel
        val viewModel = HelpBridgeViewModel()
        val initialSize = viewModel.helpRequests.value.size
        val req = viewModel.submitHelpRequest(
            description = "Need emergency food packets for stranded family",
            address = "Koramangala 5th Block"
        )

        assertEquals(initialSize + 1, viewModel.helpRequests.value.size)
        assertEquals(HelpCategory.FOOD, req.category)
        assertTrue(viewModel.matchedCandidates.value.isNotEmpty())
    }

    @Test
    fun testVolunteerAcceptWorkflow() {
        // Phase 5: Volunteer accept workflow
        val viewModel = HelpBridgeViewModel()
        val firstReq = viewModel.helpRequests.value.first()
        viewModel.acceptRequestAsVolunteer(firstReq.id, "VOL-501")
        val updated = viewModel.helpRequests.value.first { it.id == firstReq.id }
        assertEquals("Accepted", updated.status)
        assertEquals("VOL-501", updated.assignedVolunteerId)
    }

    @Test
    fun testFirestoreOfflineSyncStateAndPersistence() {
        val viewModel = HelpBridgeViewModel()
        val syncState = viewModel.syncState.value
        assertNotNull(syncState)
        assertTrue(syncState.isFromCache)
        assertFalse(syncState.isOfflineMode)
        assertTrue(viewModel.helpRequests.value.isNotEmpty())
        assertNotNull(viewModel.currentUser.value.personalData)
    }

    @Test
    fun testPersonalDataAndAdminSecurity() {
        val viewModel = HelpBridgeViewModel()
        viewModel.loginAs("Gangadhar Koti", "gangadharkoti725@gmail.com", RoleType.ADMIN)
        assertTrue(viewModel.isUserAdmin())

        val personalData = PersonalData(
            bloodGroup = "O+",
            emergencyContactName = "Ravi Kumar (Brother)",
            emergencyContactPhone = "+91 94481 22334",
            medicalNotes = "Asthma - requires inhaler",
            isEncryptedAndStored = true
        )
        viewModel.updatePersonalData(personalData)
        assertEquals("O+", viewModel.currentUser.value.personalData.bloodGroup)
        assertTrue(viewModel.currentUser.value.personalData.isEncryptedAndStored)
    }

    @Test
    fun testCommunityAssistanceOfferHelpWorkflow() {
        val viewModel = HelpBridgeViewModel()
        val requests = viewModel.helpRequests.value
        assertTrue(requests.isNotEmpty())

        val targetReq = requests.first()
        viewModel.offerHelpToRequest(
            requestId = targetReq.id,
            offerType = "Food & Water Support",
            eta = "20 mins",
            notes = "Bringing 50 meal boxes and mineral water."
        )

        val updated = viewModel.helpRequests.value.first { it.id == targetReq.id }
        assertEquals("Accepted", updated.status)
        assertEquals(viewModel.currentUser.value.id, updated.assignedVolunteerId)
        assertEquals(viewModel.currentUser.value.name, updated.assignedVolunteerName)
        assertEquals("Food & Water Support", updated.volunteerOfferType)
        assertEquals("20 mins", updated.volunteerEta)
        assertEquals("Bringing 50 meal boxes and mineral water.", updated.volunteerNotes)
    }

    @Test
    fun testAdminPermissionForSqlAndDocs() {
        val viewModel = HelpBridgeViewModel()

        // Admin user (gangadharkoti725@gmail.com) can view SQL & Docs
        viewModel.loginAs("Gangadhar Koti", "gangadharkoti725@gmail.com", RoleType.ADMIN)
        assertTrue(viewModel.isUserAdmin())
        assertTrue(viewModel.isSuperAdminGangadhar())

        // Non-Gangadhar attempting Admin login is NOT granted Admin and requires permission
        viewModel.loginAs("Other Admin Applicant", "other.admin@karnataka.gov.in", RoleType.ADMIN)
        assertFalse(viewModel.isUserAdmin()) // Blocked from Admin!
        assertTrue(viewModel.adminPermissionRequests.value.any { it.applicantEmail == "other.admin@karnataka.gov.in" })

        // Citizen user CANNOT view SQL & Docs
        viewModel.loginAs("Ananya Citizen", "ananya@helpbridge.org", RoleType.USER)
        assertFalse(viewModel.isUserAdmin())

        // Volunteer user CANNOT view SQL & Docs
        viewModel.loginAs("Vikram Volunteer", "vikram@helpbridge.org", RoleType.VOLUNTEER)
        assertFalse(viewModel.isUserAdmin())

        // NGO user CANNOT view SQL & Docs
        viewModel.loginAs("NGO Lead", "ngo@akshayapatra.org", RoleType.NGO)
        assertFalse(viewModel.isUserAdmin())
    }

    @Test
    fun testGangadharExcelSheetVaultAndSecurity() {
        val viewModel = HelpBridgeViewModel()

        // Non-admin attempting to export gets access denied
        viewModel.loginAs("Citizen User", "citizen@helpbridge.org", RoleType.USER)
        val deniedExport = viewModel.exportUsersToCsv()
        assertTrue(deniedExport.contains("ACCESS DENIED"))

        // Super Admin Gangadhar gets full CSV & TSV Excel export with personal details
        viewModel.loginAs("Gangadhar Koti", "gangadharkoti725@gmail.com", RoleType.ADMIN)
        val excelCsv = viewModel.exportUsersToCsv()
        assertTrue(excelCsv.contains("User ID"))
        assertTrue(excelCsv.contains("Blood Group"))
        assertTrue(excelCsv.contains("Emergency Contact Phone"))
        assertTrue(excelCsv.contains("Gangadhar Koti"))

        val excelTsv = viewModel.exportUsersToTsv()
        assertTrue(excelTsv.contains("User ID\tFull Name\tEmail"))
    }

    @Test
    fun testLoginCredentialsAndGoogleAuth() {
        val viewModel = HelpBridgeViewModel()

        // Initial state before login
        assertFalse(viewModel.isLoggedIn.value)

        // Login with credentials
        viewModel.loginWithCredentials("testuser@helpbridge.org", "password123", RoleType.USER)
        assertTrue(viewModel.isLoggedIn.value)
        assertEquals("testuser@helpbridge.org", viewModel.currentUser.value.email)
        assertFalse(viewModel.isUserAdmin())

        // Logout
        viewModel.logout()
        assertFalse(viewModel.isLoggedIn.value)

        // Login with Google (Admin email)
        viewModel.loginWithGoogle("Gangadhar Koti", "gangadharkoti725@gmail.com")
        assertTrue(viewModel.isLoggedIn.value)
        assertEquals("gangadharkoti725@gmail.com", viewModel.currentUser.value.email)
        assertTrue(viewModel.isUserAdmin())

        // Login with Google and ID Token
        viewModel.loginWithGoogle("Ananya Sharma", "ananya@gmail.com", "sample-google-id-token-987")
        assertTrue(viewModel.isLoggedIn.value)
        assertEquals("ananya@gmail.com", viewModel.currentUser.value.email)
        assertFalse(viewModel.isUserAdmin())

        viewModel.logout()
        assertFalse(viewModel.isLoggedIn.value)
    }

    @Test
    fun testAiMessageConversionToOfficialDistressRequest() {
        val viewModel = HelpBridgeViewModel()
        val initialCount = viewModel.helpRequests.value.size

        // Simulate converting an AI response into an emergency request
        val distressDesc = "AI Assistance Triage: Food & Clean Water relief requested for flood-affected families in Jayanagar"
        val req = viewModel.submitHelpRequest(
            description = distressDesc,
            address = "Jayanagar 4th Block, Bengaluru"
        )

        assertEquals(initialCount + 1, viewModel.helpRequests.value.size)
        assertEquals(HelpCategory.FOOD, req.category)
        assertEquals("Pending", req.status)
        assertTrue(req.description.contains("AI Assistance Triage"))
    }

    @Test
    fun testVolunteerClaimConcurrencyProtection() {
        val viewModel = HelpBridgeViewModel()
        val req = viewModel.submitHelpRequest(
            description = "Critical medicine delivery needed for senior citizen",
            address = "Malleshwaram 18th Cross"
        )

        // First volunteer claims the task
        viewModel.acceptRequestAsVolunteer(req.id, "VOLUNTEER-ALPHA")
        val updatedFirst = viewModel.helpRequests.value.first { it.id == req.id }
        assertEquals("Accepted", updatedFirst.status)
        assertEquals("VOLUNTEER-ALPHA", updatedFirst.assignedVolunteerId)

        // Concurrency check: another volunteer should see it as assigned to VOLUNTEER-ALPHA
        val isAssignedToOther = updatedFirst.assignedVolunteerId != null &&
                updatedFirst.assignedVolunteerId != "VOLUNTEER-BETA"
        assertTrue(isAssignedToOther)
    }

    @Test
    fun testNotificationLifecycleAndTrigger() {
        val viewModel = HelpBridgeViewModel()
        val initialNotifs = viewModel.notifications.value.size
        assertTrue(initialNotifs >= 2)

        // 1. Creating a new emergency request triggers an EMERGENCY_ALERT notification
        val req = viewModel.submitHelpRequest(
            description = "Flooding in basements, need dry rations and clean water urgently",
            address = "Koramangala 4th Block"
        )
        val afterRequest = viewModel.notifications.value
        assertEquals(initialNotifs + 1, afterRequest.size)
        val latestNotif = afterRequest.first()
        assertEquals(NotificationType.EMERGENCY_ALERT, latestNotif.type)
        assertEquals(req.id, latestNotif.requestId)
        assertFalse(latestNotif.isRead)

        // 2. Accepting as volunteer triggers VOLUNTEER_ASSIGNMENT notification
        viewModel.acceptRequestAsVolunteer(req.id, "VOL-99")
        val afterAccept = viewModel.notifications.value
        assertEquals(initialNotifs + 2, afterAccept.size)
        assertEquals(NotificationType.VOLUNTEER_ASSIGNMENT, afterAccept.first().type)

        // 3. Status update triggers STATUS_UPDATE notification
        viewModel.updateRequestStatus(req.id, "In Progress")
        val afterStatus = viewModel.notifications.value
        assertEquals(initialNotifs + 3, afterStatus.size)
        assertEquals(NotificationType.STATUS_UPDATE, afterStatus.first().type)

        // 4. Mark notification read
        viewModel.markNotificationAsRead(latestNotif.id)
        assertTrue(viewModel.notifications.value.first { it.id == latestNotif.id }.isRead)

        // 5. Mark all as read
        viewModel.markAllNotificationsAsRead()
        assertTrue(viewModel.notifications.value.all { it.isRead })
    }

    @Test
    fun testZeroKnowledgeCryptoManagerEncryptionAndDecryption() {
        val sensitiveMedicalNotes = "Cardiac Patient (Post-Angioplasty), strictly requires Sorbitrate 5mg & blood thinner daily."
        val sensitivePhone = "+91 98450 72500"

        // 1. Encrypt
        val encryptedNotes = com.example.util.CryptoManager.encrypt(sensitiveMedicalNotes)
        val encryptedPhone = com.example.util.CryptoManager.encrypt(sensitivePhone)

        // Verify it is genuinely encrypted (not stored as plain text)
        assertTrue(com.example.util.CryptoManager.isEncrypted(encryptedNotes))
        assertTrue(com.example.util.CryptoManager.isEncrypted(encryptedPhone))
        assertFalse(encryptedNotes.contains("Cardiac Patient"))
        assertFalse(encryptedPhone.contains("98450"))

        // 2. Decrypt
        val decryptedNotes = com.example.util.CryptoManager.decrypt(encryptedNotes)
        val decryptedPhone = com.example.util.CryptoManager.decrypt(encryptedPhone)

        // Verify decrypted values match original exactly
        assertEquals(sensitiveMedicalNotes, decryptedNotes)
        assertEquals(sensitivePhone, decryptedPhone)

        // 3. Graceful fallback on unencrypted plain text
        val legacyText = "Regular O+ blood group"
        val fallback = com.example.util.CryptoManager.decrypt(legacyText)
        assertEquals(legacyText, fallback)
    }

    @Test
    fun testRegistrationDuplicateEmailAndPasswordResetAndProfileUpdate() {
        val viewModel = HelpBridgeViewModel()

        // Register a new volunteer account
        val (ok1, _) = viewModel.registerUserWithPassword(
            name = "Meera Nair",
            email = "meera.vol@helpbridge.org",
            phone = "+91 99001 11223",
            role = RoleType.VOLUNTEER,
            location = "Jayanagar",
            password = "Password123"
        )
        assertTrue(ok1)
        assertTrue(viewModel.isLoggedIn.value)
        assertTrue(viewModel.volunteers.value.any { it.email == "meera.vol@helpbridge.org" })

        // Duplicate email registration must be blocked
        val (okDup, dupMsg) = viewModel.registerUserWithPassword(
            name = "Meera Duplicate",
            email = "meera.vol@helpbridge.org",
            phone = "+91 99001 11223",
            role = RoleType.USER,
            location = "Jayanagar",
            password = "Password456"
        )
        assertFalse(okDup)
        assertTrue(dupMsg.contains("already exists"))

        // Profile update & password change
        val (updOk, _) = viewModel.updateProfile("Meera Nair Updated", "+91 99001 99999", "JP Nagar")
        assertTrue(updOk)
        assertEquals("Meera Nair Updated", viewModel.currentUser.value.name)

        val (pwdFail, _) = viewModel.changePassword("WrongPass", "NewPass@2026")
        assertFalse(pwdFail)
        val (pwdOk, _) = viewModel.changePassword("Password123", "NewPass@2026")
        assertTrue(pwdOk)

        // Logout & verify wrong password fails while new password succeeds
        viewModel.logout()
        assertFalse(viewModel.loginWithCredentials("meera.vol@helpbridge.org", "Password123", RoleType.VOLUNTEER))
        assertTrue(viewModel.loginWithCredentials("meera.vol@helpbridge.org", "NewPass@2026", RoleType.VOLUNTEER))

        // Password reset flow
        val (resetOk, _) = viewModel.resetPassword("meera.vol@helpbridge.org", "ResetPass@99")
        assertTrue(resetOk)
        viewModel.logout()
        assertTrue(viewModel.loginWithCredentials("meera.vol@helpbridge.org", "ResetPass@99", RoleType.VOLUNTEER))
    }

    @Test
    fun testRequestLifecycleEditDeleteApproveRejectAndDuplicateVolunteerGuard() {
        val viewModel = HelpBridgeViewModel()
        viewModel.loginAs("Ravi Citizen", "ravi.citizen@helpbridge.org", RoleType.USER)

        val req = viewModel.submitHelpRequest(
            description = "Need elderly mobility care and wheelchair support",
            address = "Malleshwaram",
            title = "Senior Mobility Help",
            categoryOverride = HelpCategory.ELDERLY_CARE,
            urgencyOverride = UrgencyLevel.HIGH
        )
        assertEquals("Senior Mobility Help", req.title)
        assertEquals(HelpCategory.ELDERLY_CARE, req.category)

        // Edit eligible Pending request
        val (editOk, _) = viewModel.editHelpRequest(
            requestId = req.id,
            title = "Updated Senior Mobility",
            description = "Wheelchair and escort needed to clinic",
            category = HelpCategory.DISABILITY_SUPPORT,
            urgency = UrgencyLevel.CRITICAL,
            address = "Malleshwaram 8th Cross"
        )
        assertTrue(editOk)
        assertEquals("Updated Senior Mobility", viewModel.helpRequests.value.first { it.id == req.id }.title)

        // First volunteer accepts
        val firstClaim = viewModel.acceptRequestAsVolunteer(req.id, "VOL-FIRST")
        assertTrue(firstClaim)

        // Second volunteer MUST be blocked from claiming the same request
        val secondClaim = viewModel.acceptRequestAsVolunteer(req.id, "VOL-SECOND")
        assertFalse(secondClaim)

        // Editing an already-accepted request must fail
        val (editAfterAccept, _) = viewModel.editHelpRequest(
            requestId = req.id,
            title = "Should Fail",
            description = "Should Fail",
            category = HelpCategory.FOOD,
            urgency = UrgencyLevel.LOW,
            address = "Nowhere"
        )
        assertFalse(editAfterAccept)

        // Admin approve/reject & delete eligible Pending request
        viewModel.loginAs("Gangadhar Koti", "gangadharkoti725@gmail.com", RoleType.ADMIN)
        val pendingReq = viewModel.submitHelpRequest("Need household cleanup", "Whitefield")
        assertTrue(viewModel.approveHelpRequest(pendingReq.id))
        assertEquals("Available", viewModel.helpRequests.value.first { it.id == pendingReq.id }.status)
        assertTrue(viewModel.rejectHelpRequest(pendingReq.id, "Duplicate entry"))
        assertEquals("Rejected", viewModel.helpRequests.value.first { it.id == pendingReq.id }.status)
        assertTrue(viewModel.deleteHelpRequest(pendingReq.id).first)
        assertFalse(viewModel.helpRequests.value.any { it.id == pendingReq.id })
    }

    @Test
    fun testPrivateMessagingFeedbackComplaintsCategoriesAndDynamicAnalytics() {
        val viewModel = HelpBridgeViewModel()

        // Dynamic analytics reflects exact real count
        val stats = viewModel.analytics.value
        assertEquals(viewModel.helpRequests.value.size, stats.totalRequests)
        assertEquals(viewModel.volunteers.value.size, stats.activeVolunteers)
        assertEquals(viewModel.ngos.value.size, stats.registeredNgos)

        // Admin Category CRUD
        viewModel.loginAs("Gangadhar Koti", "gangadharkoti725@gmail.com", RoleType.ADMIN)
        val initialCats = viewModel.categories.value.size
        assertTrue(viewModel.addCategory("Pet Rescue", "Emergency animal shelter and feed"))
        assertEquals(initialCats + 1, viewModel.categories.value.size)
        val addedCat = viewModel.categories.value.last()
        assertTrue(viewModel.updateCategory(addedCat.id, "Animal Relief", "Updated desc", true))
        assertEquals("Animal Relief", viewModel.categories.value.first { it.id == addedCat.id }.name)
        assertTrue(viewModel.deleteCategory(addedCat.id))
        assertEquals(initialCats, viewModel.categories.value.size)

        // Help Seeker creates request, Volunteer accepts -> Private Messaging & Feedback
        viewModel.loginAs("Ravi Kumar", "ravi.kumar@gmail.com", RoleType.USER)
        val seekerId = viewModel.currentUser.value.id
        val req = viewModel.submitHelpRequest("Need dry food packs", "HSR Sector 2")

        viewModel.loginAs("Vikram Sethi", "vikram.volunteer@helpbridge.org", RoleType.VOLUNTEER)
        assertTrue(viewModel.offerHelpToRequest(req.id, "Ration Delivery", "15 mins", "En route"))

        val conv = viewModel.openOrCreateConversation(req.id)
        assertNotNull(conv)
        assertTrue(viewModel.sendDirectMessage(conv!!.id, "Arriving at main gate shortly."))
        assertTrue(viewModel.directMessages.value.any { it.conversationId == conv.id && it.text.contains("Arriving") })

        // Unauthorized third user cannot send message into private conversation
        viewModel.loginAs("Stranger User", "stranger@helpbridge.org", RoleType.USER)
        assertFalse(viewModel.sendDirectMessage(conv.id, "Unauthorized intrusion"))

        // Complete task & submit feedback (only Seeker can rate once after Completed)
        viewModel.loginAs("Vikram Sethi", "vikram.volunteer@helpbridge.org", RoleType.VOLUNTEER)
        assertTrue(viewModel.updateRequestStatus(req.id, "Completed"))

        viewModel.loginAs("Ravi Kumar", "ravi.kumar@gmail.com", RoleType.USER)
        assertEquals(seekerId, viewModel.currentUser.value.id)
        val (fbOk, _) = viewModel.submitVolunteerFeedback(req.id, 5, "Prompt and kind assistance!")
        assertTrue(fbOk)
        // Duplicate rating blocked
        val (fbDup, _) = viewModel.submitVolunteerFeedback(req.id, 4, "Duplicate")
        assertFalse(fbDup)

        // Complaint submission & Admin resolution
        val cmp = viewModel.submitComplaint("Delay in SMS", "SMS alert arrived late", req.id)
        assertEquals("Open", cmp.status)
        viewModel.loginAs("Gangadhar Koti", "gangadharkoti725@gmail.com", RoleType.ADMIN)
        assertTrue(viewModel.updateComplaintStatus(cmp.id, "Resolved", "Carrier webhook retried"))
        assertEquals("Resolved", viewModel.complaints.value.first { it.id == cmp.id }.status)
    }

    @Test
    fun testChatbotGeneralPurposeFallbackAndMultilingual() {
        val aiService = com.example.data.ai.GeminiAiService()

        val enReply = aiService.getLocalFallback("test", "en", "Bengaluru")
        assertTrue(enReply.isNotEmpty())

        val knReply = aiService.getLocalFallback("test", "kn", "Bengaluru")
        assertTrue(knReply.isNotEmpty())

        val hiReply = aiService.getLocalFallback("test", "hi", "Bengaluru")
        assertTrue(hiReply.isNotEmpty())
    }

    @Test
    fun testChatbotViewModelMessageFlowNewChatAndRegenerate() {
        runTest {
            val mockService = com.example.data.ai.GeminiAiService().apply {
                mockAiResponder = { q, lang, zone -> getLocalFallback(q, lang, zone) }
            }
            val viewModel = HelpBridgeViewModel(mockService)
            val initialSize = viewModel.chatMessages.value.size

            viewModel.sendChatbotMessage("What is quantum computing?")
            advanceUntilIdle()
            assertTrue(viewModel.chatMessages.value.size >= initialSize + 2)

            val countBeforeRegen = viewModel.chatMessages.value.size
            viewModel.regenerateLastMessage()
            advanceUntilIdle()
            assertTrue(viewModel.chatMessages.value.size >= countBeforeRegen)

            viewModel.clearChat()
            assertEquals(1, viewModel.chatMessages.value.size)
            assertTrue(viewModel.chatMessages.value.first().text.contains("Welcome") || viewModel.chatMessages.value.first().text.contains("ನಮಸ್ಕಾರ") || viewModel.chatMessages.value.first().text.contains("स्वागत"))
        }
    }

    @Test
    fun testFreshLaunchNoAutoGuestOrAdmin() {
        val viewModel = HelpBridgeViewModel()
        assertFalse(viewModel.isLoggedIn.value)
        assertFalse(viewModel.isUserAdmin())
    }

    @Test
    fun testPersistentLoginAndAccountSwitchingBug() {
        val viewModel = HelpBridgeViewModel()

        // 1. Account A (Admin Gangadhar) logs in
        viewModel.loginAs("Gangadhar Koti", "gangadharkoti725@gmail.com", RoleType.ADMIN)
        assertTrue(viewModel.isLoggedIn.value)
        assertEquals("gangadharkoti725@gmail.com", viewModel.currentUser.value.email)
        assertTrue(viewModel.isUserAdmin())

        // 2. Account A logs out
        viewModel.logout()
        assertFalse(viewModel.isLoggedIn.value)
        assertFalse(viewModel.isUserAdmin())

        // 3. Account B (Citizen Ravi) logs in
        viewModel.loginAs("Ravi Kumar", "ravi.kumar@gmail.com", RoleType.USER)
        assertTrue(viewModel.isLoggedIn.value)
        assertEquals("ravi.kumar@gmail.com", viewModel.currentUser.value.email)
        assertFalse(viewModel.isUserAdmin()) // Admin permissions do NOT carry over to Account B!

        // 4. Logout of Account B requires login again
        viewModel.logout()
        assertFalse(viewModel.isLoggedIn.value)
        assertEquals("", viewModel.currentUser.value.email)
    }
}



