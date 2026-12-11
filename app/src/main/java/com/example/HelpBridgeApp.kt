package com.example

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings

class HelpBridgeApp : Application() {
    companion object {
        lateinit var instance: HelpBridgeApp
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        FirebaseApp.initializeApp(this)

        try {
            val databaseId = getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(FirebaseApp.getInstance(), databaseId)
            val settings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(
                    PersistentCacheSettings.newBuilder()
                        .setSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
                        .build()
                )
                .build()
            db.firestoreSettings = settings
        } catch (e: Exception) {
            // Fallback or already applied
        }

        // Initialize Android Notification Channels
        try {
            com.example.util.NotificationHelper.createNotificationChannels(this)
        } catch (e: Exception) {
            // Notification channels fallback
        }
    }
}
