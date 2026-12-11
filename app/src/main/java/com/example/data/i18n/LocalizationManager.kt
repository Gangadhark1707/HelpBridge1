package com.example.data.i18n

enum class SupportedLanguage(val code: String, val displayName: String, val nativeName: String) {
    ENGLISH("en", "English", "English"),
    KANNADA("kn", "Kannada", "ಕನ್ನಡ"),
    HINDI("hi", "Hindi", "हिन्दी")
}

object LocalizationManager {

    private val translations = mapOf(
        // English
        "en" to mapOf(
            "app_title" to "HelpBridge",
            "app_tagline" to "AI-Powered Disaster Relief & Resource Coordination",
            "home" to "Home",
            "request_help" to "Request Help",
            "volunteer" to "Volunteer",
            "ngo" to "NGO Portal",
            "admin" to "Admin Panel",
            "dashboard" to "Dashboard",
            "more" to "Deliverables & SQL",
            "sos_button" to "1-TAP EMERGENCY SOS",
            "emergency_alert" to "EMERGENCY ALERT BROADCAST",
            "urgency_critical" to "Critical",
            "urgency_high" to "High",
            "urgency_medium" to "Medium",
            "urgency_low" to "Low",
            "category_food" to "Food",
            "category_transport" to "Transportation",
            "category_shelter" to "Shelter",
            "category_emergency" to "Emergency",
            "ai_classifier" to "AI Need Classification & Urgency",
            "matching_engine" to "Resource Matching Radar",
            "chatbot" to "AI Assistant",
            "submit_request" to "Submit Help Request",
            "status_pending" to "Pending",
            "status_accepted" to "Accepted",
            "status_dispatched" to "Dispatched",
            "status_resolved" to "Resolved"
        ),
        // Kannada
        "kn" to mapOf(
            "app_title" to "ಹೆಲ್ಪ್‌ಬ್ರಿಡ್ಜ್",
            "app_tagline" to "ವಿಪತ್ತು ಪರಿಹಾರ ಮತ್ತು ಸಂಪನ್ಮೂಲ ಸಮನ್ವಯ ವೇದಿಕೆ",
            "home" to "ಮುಖಪುಟ",
            "request_help" to "ಸಹಾಯ ಕೋರಿ",
            "volunteer" to "ಸ್ವಯಂಸೇವಕ",
            "ngo" to "ಎನ್‌ಜಿಒ ಪೋರ್ಟಲ್",
            "admin" to "ನಿರ್ವಾಹಕ (Admin)",
            "dashboard" to "ಡ್ಯಾಶ್‌ಬೋರ್ಡ್",
            "more" to "ವರದಿಗಳು & SQL",
            "sos_button" to "1-ಟ್ಯಾಪ್ SOS ತುರ್ತು ಕರೆ",
            "emergency_alert" to "ತುರ್ತು ಎಚ್ಚರಿಕೆ ಪ್ರಸಾರ",
            "urgency_critical" to "ತೀವ್ರ ತುರ್ತು",
            "urgency_high" to "ಹೆಚ್ಚಿನ ಆದ್ಯತೆ",
            "urgency_medium" to "ಮಧ್ಯಮ ಆದ್ಯತೆ",
            "urgency_low" to "ಸಾಮಾನ್ಯ",
            "category_food" to "ಆಹಾರ",
            "category_transport" to "ಸಾರಿಗೆ",
            "category_shelter" to "ಆಶ್ರಯ",
            "category_emergency" to "ತುರ್ತು ಪರಿಸ್ಥಿತಿ",
            "ai_classifier" to "AI ಅಗತ್ಯ ವರ್ಗೀಕರಣ ಮತ್ತು ತೀವ್ರತೆ",
            "matching_engine" to "ಸಂಪನ್ಮೂಲ ಹೊಂದಾಣಿಕೆ ರಾಡಾರ್",
            "chatbot" to "AI ಸಹಾಯಕ",
            "submit_request" to "ವಿನಂತಿ ಸಲ್ಲಿಸಿ",
            "status_pending" to "ಬಾಕಿ ಉಳಿದಿದೆ",
            "status_accepted" to "ಸ್ವೀಕರಿಸಲಾಗಿದೆ",
            "status_dispatched" to "ರವಾನಿಸಲಾಗಿದೆ",
            "status_resolved" to "ಪರಿಹರಿಸಲಾಗಿದೆ"
        ),
        // Hindi
        "hi" to mapOf(
            "app_title" to "हेल्पब्रिज",
            "app_tagline" to "आपदा राहत और संसाधन समन्वय मंच",
            "home" to "होम",
            "request_help" to "मदद मांगें",
            "volunteer" to "स्वयंसेवक",
            "ngo" to "एनजीओ पोर्टल",
            "admin" to "व्यवस्थापक (Admin)",
            "dashboard" to "डैशबोर्ड",
            "more" to "डिलीवरेबल्स & SQL",
            "sos_button" to "1-टैप आपातकालीन SOS",
            "emergency_alert" to "आपातकालीन चेतावनी प्रसारण",
            "urgency_critical" to "अति आवश्यक",
            "urgency_high" to "उच्च प्राथमिकता",
            "urgency_medium" to "मध्यम",
            "urgency_low" to "सामान्य",
            "category_food" to "भोजन / राशन",
            "category_transport" to "परिवहन / एम्बुलेंस",
            "category_shelter" to "आश्रय / राहत शिविर",
            "category_emergency" to "आपात स्थिति",
            "ai_classifier" to "AI आवश्यकता वर्गीकरण और गंभीरता",
            "matching_engine" to "संसाधन मिलान रडार",
            "chatbot" to "AI सहायक",
            "submit_request" to "अनुरोध सबमिट करें",
            "status_pending" to "लंबित",
            "status_accepted" to "स्वीकृत",
            "status_dispatched" to "भेज दिया गया",
            "status_resolved" to "हल किया गया"
        )
    )

    fun getString(key: String, lang: SupportedLanguage): String {
        return translations[lang.code]?.get(key)
            ?: translations["en"]?.get(key)
            ?: key
    }
}
