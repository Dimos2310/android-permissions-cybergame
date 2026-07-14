package com.slot.androidpermissions.ui

import com.slot.androidpermissions.R

data class Translatable(val en: String, val el: String) {
    fun get(language: Language): String = if (language == Language.EN) en else el
}

data class DialogueLine(
    val speaker: String, // e.g. "Nyx", "Zero", "Player", "Guide"
    val text: Translatable,
    val characterResId: Int? = null // Custom character sprite for this line if needed
)

enum class ChoiceType {
    GRANT, DENY
}

data class GameScene(
    val id: Int,
    val title: Translatable,
    val backgroundResId: Int,
    val defaultCharacterResId: Int,
    
    // Initial dialog leading up to the permission decision
    val introDialogues: List<DialogueLine>,
    
    // Permission Dialog details
    val appName: Translatable,
    val appIconResId: Int, // drawable resource ID
    val permissionName: Translatable, // e.g. "READ_CONTACTS"
    val permissionDescription: Translatable, // e.g. "Access your contact list"
    val permissionReason: Translatable, // e.g. "This app wants to view your contacts to help you invite friends."
    
    // Correct choices & outcome
    val correctChoice: ChoiceType,
    
    // Feedback dialogue that shows immediately after choice is made
    val grantFeedback: Translatable,
    val denyFeedback: Translatable,
    
    val grantScoreDelta: Int, // e.g., -20 for wrong choice, +20 for correct
    val denyScoreDelta: Int,
    
    // Outro dialogue wrapping up this level before moving to the next
    val outroDialogues: List<DialogueLine>,
    
    // General educational justification for the security recommendation of this level
    val generalJustification: Translatable
)

object GameData {
    val levels = listOf(
        // Level 1: Flashlight Trap
        GameScene(
            id = 1,
            title = Translatable(en = "Level 1: The Flashlight Trap", el = "Επίπεδο 1: Η Παγίδα του Φακού"),
            backgroundResId = R.drawable.bedroom_1,
            defaultCharacterResId = R.drawable.guide_neutral,
            introDialogues = listOf(
                DialogueLine(
                    speaker = "Nyx",
                    text = Translatable(
                        en = "Hello, agent. I am Nyx, your AI cybersecurity consultant. Let's see how secure your system really is.",
                        el = "Γεια σου, πράκτορα. Είμαι η Nyx, η AI σύμβουλός σου σε θέματα κυβερνοασφάλειας. Ας δούμε πόσο προστατευμένο είναι το σύστημά σου."
                    ),
                    characterResId = R.drawable.nyx
                ),
                DialogueLine(
                    speaker = "Nyx",
                    text = Translatable(
                        en = "Your phone is ringing with notifications. Let's see what's happening.",
                        el = "Το τηλέφωνό σου χτυπάει από ειδοποιήσεις. Ας δούμε τι συμβαίνει."
                    ),
                    characterResId = R.drawable.nyx
                ),
                DialogueLine(
                    speaker = "Nyx",
                    text = Translatable(
                        en = "You just downloaded a free flashlight widget to navigate in the dark park. But wait... it's asking for permissions.",
                        el = "Μόλις κατέβασες ένα δωρεάν widget φακού για να βρεις τον δρόμο σου στο σκοτάδι. Αλλά μισό λεπτό... ζητάει δικαιώματα."
                    ),
                    characterResId = R.drawable.guide_neutral
                )
            ),
            appName = Translatable(en = "Super Flashlight Widget", el = "Φακός Widget Super"),
            appIconResId = R.drawable.ic_launcher_foreground,
            permissionName = Translatable(en = "READ_CONTACTS & SEND_SMS", el = "ΑΝΑΓΝΩΣΗ ΕΠΑΦΩΝ & ΑΠΟΣΤΟΛΗ SMS"),
            permissionDescription = Translatable(
                en = "Allows the app to read your contact list and send SMS messages on your behalf.",
                el = "Επιτρέπει στην εφαρμογή να διαβάζει τις επαφές σας και να στέλνει μηνύματα SMS εκ μέρους σας."
            ),
            permissionReason = Translatable(
                en = "Super Flashlight wants to access your contacts and SMS to share the app with your friends easily.",
                el = "Ο Φακός Widget Super ζητά πρόσβαση στις επαφές και στα SMS σας για να μπορείτε εύκολα να μοιραστείτε την εφαρμογή με φίλους."
            ),
            correctChoice = ChoiceType.DENY,
            grantFeedback = Translatable(
                en = "Danger! You granted SMS and Contacts permissions to a simple flashlight app! It can now send expensive premium SMS and steal your contacts' details.",
                el = "Κίνδυνος! Έδωσες πρόσβαση στα SMS και τις Επαφές σου σε έναν απλό φακό! Τώρα μπορεί να στείλει κρυφά χρεώσιμα SMS και να υποκλέψει τα τηλέφωνα των φίλων σου."
            ),
            denyFeedback = Translatable(
                en = "Excellent decision! A flashlight app has absolutely no technical reason to access your contact list or send SMS. You blocked a cyber-threat.",
                el = "Εξαιρετική απόφαση! Μια εφαρμογή φακού δεν έχει κανέναν τεχνικό λόγο να διαβάζει τις επαφές σου ή να στέλνει SMS. Μπλόκαρες μια απειλή."
            ),
            grantScoreDelta = -20,
            denyScoreDelta = 20,
            outroDialogues = listOf(
                DialogueLine(
                    speaker = "Nyx",
                    text = Translatable(
                        en = "Rule number one: Always practice the Principle of Least Privilege. Apps should only get permissions they absolutely need to perform their primary function.",
                        el = "Κανόνας πρώτος: Ακολούθα πάντα την Αρχή των Ελάχιστων Δικαιωμάτων. Οι εφαρμογές πρέπει να παίρνουν μόνο τα δικαιώματα που χρειάζονται για την κύρια λειτουργία τους."
                    ),
                    characterResId = R.drawable.nyx
                )
            ),
            generalJustification = Translatable(
                en = "General Rule: A flashlight app only needs camera access (for the LED flash). It should never access contacts or SMS.",
                el = "Μια εφαρμογή φακού χρειάζεται μόνο πρόσβαση στην κάμερα (για το LED φλας). Δεν πρέπει ποτέ να ζητάει επαφές ή SMS."
            )
        ),
        
        // Level 2: The Social Game
        GameScene(
            id = 2,
            title = Translatable(en = "Level 2: The Social Game", el = "Επίπεδο 2: Το Κοινωνικό Παιχνίδι"),
            backgroundResId = R.drawable.park_1,
            defaultCharacterResId = R.drawable.guide_neutral,
            introDialogues = listOf(
                DialogueLine(
                    speaker = "Nyx",
                    text = Translatable(
                        en = "You are hanging out at the park. Your friends are playing CyberBeasts Go, a cool new augmented reality game.",
                        el = "Κάθεσαι στο πάρκο. Οι φίλοι σου παίζουν το CyberBeasts Go, ένα νέο viral παιχνίδι επαυξημένης πραγματικότητας."
                    ),
                    characterResId = R.drawable.guide_neutral
                ),
                DialogueLine(
                    speaker = "Nyx",
                    text = Translatable(
                        en = "You install it to join them. But as soon as you open it, a system popup interrupts you.",
                        el = "Το εγκαθιστάς για να παίξεις μαζί τους. Αλλά μόλις το ανοίγεις, ένα παράθυρο του συστήματος σε διακόπτει."
                    ),
                    characterResId = R.drawable.nyx
                )
            ),
            appName = Translatable(en = "CyberBeasts Go", el = "CyberBeasts Go"),
            appIconResId = R.drawable.ic_launcher_foreground,
            permissionName = Translatable(en = "ACCESS_BACKGROUND_LOCATION", el = "ΠΡΟΣΒΑΣΗ ΣΤΗΝ ΤΟΠΟΘΕΣΙΑ ΣΤΟ ΥΠΟΒΑΘΡΟ"),
            permissionDescription = Translatable(
                en = "Allows the app to track your location at all times, even when the app is closed or not in use.",
                el = "Επιτρέπει στην εφαρμογή να εντοπίζει την τοποθεσία σας ανά πάσα στιγμή, ακόμα και όταν η εφαρμογή είναι κλειστή."
            ),
            permissionReason = Translatable(
                en = "CyberBeasts Go needs background location access to discover virtual monsters near you even when your phone is in your pocket.",
                el = "Το CyberBeasts Go χρειάζεται πρόσβαση τοποθεσίας στο υπόβαθρο για να ανακαλύπτει εικονικά τέρατα κοντά σας ακόμα και όταν το κινητό είναι στην τσέπη σας."
            ),
            correctChoice = ChoiceType.DENY, // or ONLY_WHILE_USING in standard android, here we model it as Denying the broad "Always" permission
            grantFeedback = Translatable(
                en = "Warning! Background location access allows developers (or hackers) to build a detailed history of your daily movements. Limit location access when possible.",
                el = "Προσοχή! Η πρόσβαση τοποθεσίας στο υπόβαθρο επιτρέπει στους δημιουργούς (ή σε hackers) να χτίσουν ένα λεπτομερές ιστορικό των καθημερινών σου κινήσεων."
            ),
            denyFeedback = Translatable(
                en = "Perfect! By denying background access, the app will only track your location while you are actively playing (foreground). This saves battery and protects privacy.",
                el = "Τέλεια! Απορρίπτοντας την πρόσβαση στο υπόβαθρο, το παιχνίδι θα βλέπει την τοποθεσία σου μόνο όταν το παίζεις ενεργά. Έτσι γλυτώνεις μπαταρία και προστατεύεις την ιδιωτικότητά σου."
            ),
            grantScoreDelta = -10,
            denyScoreDelta = 20,
            outroDialogues = listOf(
                DialogueLine(
                    speaker = "Nyx",
                    text = Translatable(
                        en = "Great job. Remember, foreground location (While Using the App) is usually more than enough for games.",
                        el = "Πολύ καλή δουλειά. Να θυμάσαι, η πρόσβαση τοποθεσίας κατά τη χρήση της εφαρμογής είναι υπεραρκετή για παιχνίδια."
                    ),
                    characterResId = R.drawable.nyx
                )
            ),
            generalJustification = Translatable(
                en = "General Rule: Foreground location access is sufficient for games. Background location should be denied to prevent constant tracking.",
                el = "Η πρόσβαση στην τοποθεσία κατά τη χρήση είναι αρκετή για παιχνίδια. Η πρόσβαση στο υπόβαθρο πρέπει να απορρίπτεται για αποφυγή συνεχούς παρακολούθησης."
            )
        ),
        
        // Level 3: Custom Keyboard
        GameScene(
            id = 3,
            title = Translatable(en = "Level 3: Custom Keyboard", el = "Επίπεδο 3: Το Custom Πληκτρολόγιο"),
            backgroundResId = R.drawable.office_1,
            defaultCharacterResId = R.drawable.guide_neutral,
            introDialogues = listOf(
                DialogueLine(
                    speaker = "Nyx",
                    text = Translatable(
                        en = "You found a cool app called NeonType that gives your keyboard glowing colors.",
                        el = "Βρήκες μια τέλεια εφαρμογή με όνομα NeonType που κάνει το πληκτρολόγιό σου να φωσφορίζει."
                    ),
                    characterResId = R.drawable.guide_neutral
                ),
                DialogueLine(
                    speaker = "Nyx",
                    text = Translatable(
                        en = "During installation, it prompts you for an unusual permission for a keyboard.",
                        el = "Κατά την εγκατάσταση, σου ζητάει ένα ασυνήθιστο δικαίωμα για ένα πληκτρολόγιο."
                    ),
                    characterResId = R.drawable.nyx
                )
            ),
            appName = Translatable(en = "NeonType Keyboard", el = "NeonType Πληκτρολόγιο"),
            appIconResId = R.drawable.ic_launcher_foreground,
            permissionName = Translatable(en = "RECORD_AUDIO", el = "ΕΓΓΡΑΦΗ ΗΧΟΥ"),
            permissionDescription = Translatable(
                en = "Allows the app to record audio with the microphone at any time.",
                el = "Επιτρέπει στην εφαρμογή να ηχογραφεί με το μικρόφωνο ανά πάσα στιγμή."
            ),
            permissionReason = Translatable(
                en = "NeonType needs microphone access to provide voice-typing features.",
                el = "Το NeonType χρειάζεται πρόσβαση στο μικρόφωνο για τη λειτουργία φωνητικής πληκτρολόγησης."
            ),
            correctChoice = ChoiceType.DENY,
            grantFeedback = Translatable(
                en = "Danger! A keyboard with audio access could be a keylogger that also records your private conversations.",
                el = "Κίνδυνος! Ένα πληκτρολόγιο με πρόσβαση στο μικρόφωνο θα μπορούσε να καταγράφει κρυφά τις ιδιωτικές σου συζητήσεις."
            ),
            denyFeedback = Translatable(
                en = "Good catch! While voice-typing is a valid feature, a simple aesthetic keyboard app shouldn't require microphone access to function.",
                el = "Πολύ σωστά! Αν και η φωνητική πληκτρολόγηση υπάρχει, ένα απλό πληκτρολόγιο εμφάνισης δεν πρέπει να απαιτεί μικρόφωνο για να λειτουργήσει."
            ),
            grantScoreDelta = -20,
            denyScoreDelta = 20,
            outroDialogues = listOf(
                DialogueLine(
                    speaker = "Nyx",
                    text = Translatable(
                        en = "Always question 'Why does this app need this?'. If it doesn't match the core functionality, deny it.",
                        el = "Πάντα να αναρωτιέσαι 'Γιατί χρειάζεται αυτό το δικαίωμα;'. Αν δεν ταιριάζει με τη βασική λειτουργία, απόρριψέ το."
                    ),
                    characterResId = R.drawable.nyx
                )
            ),
            generalJustification = Translatable(
                en = "General Rule: Keyboards do not need microphone access to type. Deny microphone permission unless you actively use voice-to-text features.",
                el = "Τα πληκτρολόγια δεν χρειάζονται πρόσβαση στο μικρόφωνο για να γράψουν. Απορρίψτε το εκτός αν χρησιμοποιείτε ενεργά τη φωνητική πληκτρολόγηση."
            )
        ),
        
        // Level 4: PDF Reader
        GameScene(
            id = 4,
            title = Translatable(en = "Level 4: PDF Reader", el = "Επίπεδο 4: PDF Reader"),
            backgroundResId = R.drawable.office_1,
            defaultCharacterResId = R.drawable.guide_neutral,
            introDialogues = listOf(
                DialogueLine(
                    speaker = "Nyx",
                    text = Translatable(
                        en = "You need to open an important university document. You download PDF Reader.",
                        el = "Πρέπει να ανοίξεις ένα σημαντικό έγγραφο του πανεπιστημίου. Κατεβάζεις το PDF Reader."
                    ),
                    characterResId = R.drawable.guide_neutral
                )
            ),
            appName = Translatable(en = "PDF Reader", el = "PDF Reader"),
            appIconResId = R.drawable.ic_launcher_foreground,
            permissionName = Translatable(en = "MANAGE_EXTERNAL_STORAGE", el = "ΔΙΑΧΕΙΡΙΣΗ ΕΞΩΤΕΡΙΚΟΥ ΧΩΡΟΥ (ΟΛΩΝ ΤΩΝ ΑΡΧΕΙΩΝ)"),
            permissionDescription = Translatable(
                en = "Allows the app to read, modify, and delete all files on this device or any connected storage volumes.",
                el = "Επιτρέπει στην εφαρμογή να διαβάζει, να τροποποιεί και να διαγράφει όλα τα αρχεία σε αυτή τη συσκευή."
            ),
            permissionReason = Translatable(
                en = "PDF Reader needs broad storage access to find all PDF files everywhere on your phone.",
                el = "Το PDF Reader χρειάζεται ευρεία πρόσβαση στον χώρο αποθήκευσης για να βρίσκει όλα τα PDF παντού στο κινητό σου."
            ),
            correctChoice = ChoiceType.DENY,
            grantFeedback = Translatable(
                en = "Danger! You granted full storage access to a PDF reader! Legitimate PDF apps use the System File Picker to access only the files you open. By granting this, the scam app can now steal or encrypt all your private documents and photos.",
                el = "Κίνδυνος! Έδωσες πρόσβαση σε όλα τα αρχεία στον PDF Reader! Οι πραγματικές εφαρμογές PDF χρησιμοποιούν τον Επιλογέα Αρχείων Συστήματος για να διαβάζουν μόνο το έγγραφο που ανοίγεις. Δίνοντας αυτό το δικαίωμα, το σκαμ μπορεί τώρα να κλέψει ή να κρυπτογραφήσει όλα τα αρχεία και τις φωτογραφίες σου."
            ),
            denyFeedback = Translatable(
                en = "Excellent decision! You recognized the scam. A real PDF Reader only needs access to the specific document you choose via the System File Picker. Requesting access to all files is a major red flag for ransomware or spyware.",
                el = "Εξαιρετική απόφαση! Αναγνώρισες την απάτη (scam). Ένας πραγματικός PDF Reader χρειάζεται πρόσβαση μόνο στο έγγραφο που επιλέγεις μέσω του Επιλογέα Αρχείων Συστήματος. Το να ζητάει πρόσβαση σε όλα τα αρχεία σου είναι κλασικό σημάδι κακόβουλου λογισμικού (ransomware/spyware)."
            ),
            grantScoreDelta = -15,
            denyScoreDelta = 20,
            outroDialogues = listOf(
                DialogueLine(
                    speaker = "Nyx",
                    text = Translatable(
                        en = "You have successfully completed the simulation. Let's review your final assessment.",
                        el = "Ολοκλήρωσες επιτυχώς την προσομοίωση. Ας δούμε την τελική σου αξιολόγηση."
                    ),
                    characterResId = R.drawable.nyx
                )
            ),
            generalJustification = Translatable(
                en = "General Rule: A real PDF Reader uses the system file picker to select individual files safely. Deny broad storage access (Manage Files) to prevent malicious apps from reading all your files.",
                el = "Κανόνας: Ένας πραγματικός PDF Reader χρησιμοποιεί τον επιλογέα αρχείων του συστήματος για ασφαλή επιλογή αρχείων. Απορρίψτε την πλήρη πρόσβαση στα αρχεία (Manage Files) για να αποτρέψετε την υποκλοπή τους."
            )
        )
    )
}
