# HelpBridge — Community Help & Volunteer Management Platform

HelpBridge is a role-based Community Help, Disaster Relief & Volunteer Management Android application built with **Kotlin**, **Jetpack Compose (Material 3)**, **Firebase Authentication**, and **Cloud Firestore** with offline-first LevelDB disk persistence.

## Key Features
- **3 Core Portals + NGO Support (`RoleType`)**:
  - **Normal User / Help Seeker**: Register, log in, edit profile/password, create help requests across all 9 categories (`Food Assistance`, `Education Support`, `Medical Assistance`, `Transportation`, `Elderly Care`, `Disability Support`, `Emergency Community Support`, `Household Assistance`, `Other Community Needs`), attach photos via zero-permission `PickVisualMedia`, track 8-stage progress, edit/cancel/delete eligible requests, message assigned volunteers privately, submit complaints, and rate completed volunteer assistance (1–5 stars).
  - **Volunteer**: Register as volunteer, manage persistent availability (`Available 24/7`, `On Call`, `Busy`) and skills, browse/search/filter requests by keyword/category/location, claim tasks with duplicate-claim prevention, update status (`Accepted` → `In Progress` → `Completed`), view completed history & ratings, and message help seekers.
  - **Administrator (`gangadharkoti725@gmail.com`)**: Live database analytics & distribution bar chart, search/filter/sort/paginated request moderation (Approve/Reject/Remove), volunteer verification, Category CRUD, Complaint & Feedback governance, User Vault with CSV/TSV Excel export, and account activation controls.
- **AI Triage & Multilingual Support**: Real-time NLP category & urgency classification, Resource Matching Radar (`AiTriageEngine`), Gemini AI relief copilot (`GeminiAiService`), and English / Kannada / Hindi UI support.
- **Security**: SHA-256 credential hashing for local vault verification, AES-256 `CryptoManager` encryption for personal health records, participant-only messaging authorization, and Firestore schema validation in `firestore.rules`.

## Architecture & Tech Stack
- **UI**: Jetpack Compose + Material 3 (`HeroNavyStart`, `TealPrimary`, `ModernBlue`, `EmergencyRed`, `AppCanvasLight`)
- **State Management**: `HelpBridgeViewModel` (`StateFlow` / `collectAsState`)
- **Navigation**: Jetpack Navigation Compose (`MainActivity.kt`)
- **Database & Auth**: Cloud Firestore (`PersistentCacheSettings.CACHE_SIZE_UNLIMITED`) + Firebase Auth + Credential Manager Google Sign-In

## Setup & Configuration
1. **Secrets**: Set `GEMINI_API_KEY` in the **AI Studio Secrets panel** (see `.env.example`).
2. **Firebase**: `app/google-services.json` and `firestore.rules` connect Cloud Firestore collections (`users`, `emergency_requests`, `volunteers`, `ngos`, `resources`, `categories`, `conversations`, `messages`, `feedback`, `complaints`, `admin_access_requests`).
3. **Build & Run Unit Tests**:
   ```bash
   gradle :app:testDebugUnitTest
   gradle assembleDebug
   ```

## Sample Demo Accounts
- **Super Admin**: `gangadharkoti725@gmail.com` / `AdminSecure@2026`
- **Citizen (Help Seeker)**: `ravi.kumar@gmail.com` / `Citizen@2026`
- **Volunteer**: `vikram.volunteer@helpbridge.org` / `Volunteer@2026`
- *(Or use the 1-Tap Quick Access Profiles on the Login screen.)*
