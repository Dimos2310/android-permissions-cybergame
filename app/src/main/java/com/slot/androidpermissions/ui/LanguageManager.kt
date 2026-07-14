package com.slot.androidpermissions.ui

import androidx.compose.runtime.compositionLocalOf

enum class Language(val code: String, val displayName: String, val flag: String) {
    EN("en", "English", "🇬🇧"),
    EL("el", "Ελληνικά", "🇬🇷")
}

val LocalLanguage = compositionLocalOf { Language.EN }

object Strings {
    private val translations = mapOf(
        // Start Screen
        "app_title" to mapOf(
            Language.EN to "ANDROID\nPERMISSIONS",
            Language.EL to "ΔΙΚΑΙΩΜΑΤΑ\nANDROID"
        ),
        "app_subtitle" to mapOf(
            Language.EN to "",
            Language.EL to ""
        ),
        "start_button" to mapOf(
            Language.EN to "START GAME",
            Language.EL to "ΕΝΑΡΞΗ"
        ),
        "levels" to mapOf(
            Language.EN to "LEVELS",
            Language.EL to "ΕΠΙΠΕΔΑ"
        ),
        "language" to mapOf(
            Language.EN to "Language",
            Language.EL to "Γλώσσα"
        ),
        "tagline" to mapOf(
            Language.EN to "Learn to protect your privacy.",
            Language.EL to "Μάθε να προστατεύεις την ιδιωτικότητά σου."
        ),
        "version" to mapOf(
            Language.EN to "v1.0 • University of Piraeus",
            Language.EL to "v1.0 • Πανεπιστήμιο Πειραιώς"
        ),
        "dept" to mapOf(
            Language.EN to "",
            Language.EL to ""
        )
    )

    fun get(key: String, language: Language): String {
        return translations[key]?.get(language) ?: translations[key]?.get(Language.EN) ?: key
    }
}
