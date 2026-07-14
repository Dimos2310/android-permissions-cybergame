# Android Permissions — Cybergame + Permissions Lab | KYRIAKIDIS DIMOSTHENIS MTE25024

Εφαρμογή Android (Jetpack Compose) για το θέμα **"Android Permissions — investigate how applications request and use sensitive device permissions"**.

Συνδυάζει δύο συμπληρωματικά κομμάτια:

1. **Cybergame: Permissions Protocol** — εκπαιδευτική προσομοίωση (visual novel) με σενάρια, ψεύτικα permission dialogs και σκορ, που διδάσκει την **αρχή των ελάχιστων δικαιωμάτων**.
2. **Permissions Lab + App Auditor** — πραγματικός, λειτουργικός κώδικας που ζητά και χρησιμοποιεί πραγματικά Android runtime permissions, και διερευνά τα δικαιώματα πραγματικών εγκατεστημένων εφαρμογών στη συσκευή.

---

## 1. Τι έχει υλοποιηθεί

### 1.1 Cybergame: Permissions Protocol (προσομοίωση)
- Οθόνη αποποίησης ευθυνών (disclaimer) και σύντομη θεωρία (3 slides): τι είναι τα δικαιώματα, κατηγορίες Normal/Dangerous, αρχή ελάχιστων δικαιωμάτων.
- 4 επίπεδα, κάθε ένα με διαλόγους, ψεύτικο Android permission dialog, feedback ανάλογα με την επιλογή Allow/Deny, και σκορ:
  1. **Η Παγίδα του Φακού** — εφαρμογή φακού ζητά `READ_CONTACTS` & `SEND_SMS`
  2. **Το Κοινωνικό Παιχνίδι** — AR game ζητά `ACCESS_BACKGROUND_LOCATION`
  3. **Το Custom Πληκτρολόγιο** — keyboard app ζητά `RECORD_AUDIO`
  4. **PDF Reader** — ζητά `MANAGE_EXTERNAL_STORAGE` αντί να χρησιμοποιήσει τον System File Picker
- Τελική οθόνη αξιολόγησης (Ασφαλής / Προειδοποίηση / Παραβίαση) ανάλογα με το σκορ.
- Πλήρως δίγλωσση (Ελληνικά/English) με text-to-speech αφήγηση.

### 1.2 Permissions Lab (`ui/lab/PermissionsLabScreen.kt`)
Πραγματικά, όχι σκηνοθετημένα, αιτήματα δικαιωμάτων με το πλήρες lifecycle του Android runtime permissions API (`ActivityResultContracts.RequestPermission`, `shouldShowRequestPermissionRationale`, χειρισμός μόνιμης απόρριψης με ανακατεύθυνση στις Ρυθμίσεις):

| Δικαίωμα | Protection level | Τι κάνει μόλις εγκριθεί |
|---|---|---|
| `ACCESS_FINE_LOCATION` | Dangerous | Διαβάζει πραγματικό GPS/δικτυακό fix μέσω `LocationManager` |
| `READ_CONTACTS` | Dangerous | Πραγματικό query στο `ContentResolver` (μόνο πλήθος + 3 ονόματα) |
| `RECORD_AUDIO` | Dangerous | Ηχογραφεί ~1.5s, μετρά στάθμη ήχου, διαγράφει αμέσως το αρχείο |
| `POST_NOTIFICATIONS` | Dangerous (μόνο Android 13+) | Στέλνει πραγματική τοπική ειδοποίηση |
| `VIBRATE` | **Normal** | Δονεί τη συσκευή — δείχνει ότι δεν εμφανίζεται ποτέ popup για normal permissions |

### 1.3 App Auditor (`ui/lab/AppAuditorScreen.kt`, `PermissionAudit.kt`)
Πραγματική στατική διερεύνηση: διαβάζει μέσω `PackageManager` τα δηλωμένα δικαιώματα **όλων των εγκατεστημένων εφαρμογών** στη συσκευή, τα κατατάσσει βάσει πλήθους εγκεκριμένων dangerous permissions, και δείχνει πλήρη λίστα δικαιωμάτων + protection level ανά εφαρμογή (toggle για να συμπεριληφθούν ή όχι system apps).

---

## 2. Απαιτήσεις

- **Android Studio** (Ladybug ή νεότερο) με εγκατεστημένο Android SDK
- **compileSdk / targetSdk 36**, **minSdk 24**
- Συσκευή ή emulator με **Android 7.0 (API 24) ή νεότερο**
- JDK 17+ (αρκεί το JBR που έρχεται ενσωματωμένο με το Android Studio — δεν χρειάζεται ξεχωριστή εγκατάσταση Java)

---

## 3. Πώς τρέχει

### Επιλογή Α — Android Studio (προτεινόμενο)
1. **File → Open…** και επίλεξε τον φάκελο `Android_Permissions_v2`
2. Περίμενε να ολοκληρωθεί το Gradle Sync (αυτόματο)
3. Σύνδεσε συσκευή (USB debugging ενεργό) ή ξεκίνα έναν emulator (API 24+)
4. Πάτα **Run ▶** (Shift+F10)

### Επιλογή Β — Έτοιμο APK με drag & drop σε emulator στο Android Studio

Δεν χρειάζεται build: το APK είναι ήδη μέσα στο project.

```text
app/build/outputs/apk/debug/app-debug.apk
```

1. Άνοιξε ένα **Android Virtual Device** (Device Manager → Run ▶) με API 24+
2. Κάνε **drag & drop** το `app-debug.apk` πάνω στο παράθυρο του emulator
3. Η εγκατάσταση γίνεται αυτόματα — η εφαρμογή εμφανίζεται στο app drawer

Το ίδιο APK εγκαθίσταται και σε πραγματική συσκευή (μεταφορά αρχείου + install, με ενεργοποιημένη την εγκατάσταση από άγνωστες πηγές).

> **Σημείωση:** τόσο για την Επιλογή Α όσο και για την Επιλογή Β χρειάζεται **Android Studio** (για τον emulator ή/και το SDK) — σε καθαρό macOS/Windows χωρίς Android Studio η εφαρμογή δεν μπορεί να τρέξει.

---

## 4. Πώς υλοποιήθηκε η αφήγηση με φωνή (Text-to-Speech)

Η φωνή **δεν είναι ηχογραφημένα αρχεία** — παράγεται σε πραγματικό χρόνο από το ενσωματωμένο **Android TTS engine** (`android.speech.tts.TextToSpeech`), οπότε δεν υπάρχουν audio assets στο APK και το ίδιο κείμενο μπορεί να εκφωνηθεί σε δύο γλώσσες.

Όλη η λογική βρίσκεται στο [`ui/SpeechManager.kt`](app/src/main/java/com/slot/androidpermissions/ui/SpeechManager.kt):

- **Ένα instance για όλη την εφαρμογή:** το `SpeechManager` δημιουργείται στο `MainActivity.onCreate()` και μοιράζεται σε όλες τις οθόνες μέσω `CompositionLocalProvider(LocalSpeechManager provides speechManager)` — έτσι η αφήγηση δεν κόβεται/διπλασιάζεται όταν αλλάζει οθόνη.
- **Αρχικοποίηση:** η κλάση υλοποιεί το `TextToSpeech.OnInitListener`. Μόλις το engine είναι έτοιμο (`onInit` → `SUCCESS`), γίνεται ένα **silent warm-up** (`speak(" ")`) ώστε να φορτωθούν οι φωνές και τα audio buffers και η πρώτη πραγματική ατάκα να μην έχει καθυστέρηση.
- **Δίγλωσση εκφώνηση:** στο `speak(text, language)` ορίζεται δυναμικά το locale — `el-GR` για Ελληνικά, `Locale.US` για Αγγλικά. Οι ατάκες δίνονται από τα ίδια `Bilingual` strings του `GameData.kt` που εμφανίζονται και στην οθόνη, άρα εικόνα και ήχος μένουν πάντα συγχρονισμένα.
- **Karaoke-style highlighting:** με `UtteranceProgressListener.onRangeStart()` το TTS επιστρέφει το range (start, end) της λέξης που εκφωνείται εκείνη τη στιγμή. Το composable `rememberHighlightedText()` χτίζει ένα `AnnotatedString` και χρωματίζει **bold cyan** ακριβώς αυτή τη λέξη, ώστε ο χρήστης να διαβάζει μαζί με τη φωνή.
- **Συγχρονισμός με το UI:** κάθε οθόνη καλεί το `speak()` μέσα σε `LaunchedEffect` (με key το βήμα του διαλόγου + τη γλώσσα + το `isInitialized`), με μικρή καθυστέρηση 200 ms ώστε να προλάβει να ολοκληρωθεί το recomposition. Το `QUEUE_FLUSH` σταματά αυτόματα την προηγούμενη ατάκα όταν ο χρήστης πατάει «επόμενο».
- **Έλεγχος από τον χρήστη:** το κουμπί ήχου καλεί `toggleSound()`, που σταματά άμεσα την τρέχουσα εκφώνηση (`stop()`) και μπλοκάρει τις επόμενες. Οι καταστάσεις (`isSoundEnabled`, `currentTextBeingSpoken`, `currentWordRange`) είναι Compose `mutableStateOf`, άρα το UI ανανεώνεται αυτόματα· τα callbacks του TTS έρχονται από background thread και γι' αυτό γίνονται `post` στο main `Handler`.

> Προϋπόθεση: η συσκευή/emulator να έχει εγκατεστημένη ελληνική φωνή στο TTS engine (Ρυθμίσεις → Γλώσσες → Text-to-speech). Αν λείπει, η αφήγηση στα Ελληνικά μπορεί να μην ακουστεί, ενώ η αγγλική δουλεύει out-of-the-box.

---

## 5. Δικαιώματα που δηλώνει η εφαρμογή (AndroidManifest.xml)

| Permission | Protection level | Σκοπός |
|---|---|---|
| `ACCESS_FINE_LOCATION` | Dangerous | Permissions Lab |
| `READ_CONTACTS` | Dangerous | Permissions Lab |
| `RECORD_AUDIO` | Dangerous | Permissions Lab |
| `POST_NOTIFICATIONS` | Dangerous (API 33+) | Permissions Lab |
| `VIBRATE` | Normal | Permissions Lab (demo normal permission) |
| `QUERY_ALL_PACKAGES` | Ειδικό (Play policy μόνο κατά τη δημοσίευση) | App Auditor — δεν δημοσιεύεται στο Play Store, οπότε δεν χρειάζεται δήλωση πολιτικής |

Το ίδιο το παιχνίδι (Cybergame) **δεν ζητά κανένα πραγματικό δικαίωμα** — όλα τα permission dialogs εκεί είναι σκηνοθετημένα UI για εκπαιδευτικούς σκοπούς.

---

## 6. Δομή project

```text
app/src/main/java/com/slot/androidpermissions/
├── MainActivity.kt              # Navigation μεταξύ όλων των οθονών
└── ui/
    ├── StartScreen.kt, LevelsScreen.kt, GameScreen.kt, ...   # Cybergame simulation
    ├── GameData.kt              # Περιεχόμενο των 4 επιπέδων (σενάρια, feedback, σκορ)
    ├── SpeechManager.kt         # Text-to-Speech αφήγηση + word highlighting
    └── lab/
        ├── PermissionsLabScreen.kt   # Πραγματικά runtime permission requests
        ├── AppAuditorScreen.kt       # Investigate Installed Apps
        └── PermissionAudit.kt        # Λογική ανάγνωσης/ταξινόμησης permissions μέσω PackageManager
```

---

## 7. Σημείωση

Η εφαρμογή αναπτύχθηκε αποκλειστικά για εκπαιδευτικούς σκοπούς (μάθημα Ασφάλειας Ασύρματων και Κινητών Δικτύων). Το Permissions Lab ζητά πραγματικά δικαιώματα από τη συσκευή σου — κανένα δεδομένο δεν αποθηκεύεται ή μεταδίδεται πουθενά εκτός συσκευής.
