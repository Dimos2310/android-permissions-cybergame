# Android Permissions — Cybergame + Permissions Lab

An Android app (Jetpack Compose) built for the topic **"Android Permissions — investigate how applications request and use sensitive device permissions."**

It combines two complementary halves:

1. **Cybergame: Permissions Protocol** — an educational visual-novel simulation with scripted scenarios, fake permission dialogs and scoring, teaching the **principle of least privilege**.
2. **Permissions Lab + App Auditor** — real, working code that requests and uses actual Android runtime permissions, and inspects the permissions of the real apps installed on your device.

Fully bilingual (Greek / English) with text-to-speech narration.

> 🇬🇷 Greek version of this document: [README.el.md](README.el.md)

---

## 1. Features

### 1.1 Cybergame: Permissions Protocol (simulation)

- Disclaimer screen and a short theory intro (3 slides): what permissions are, Normal vs Dangerous protection levels, and the principle of least privilege.
- 4 levels, each with dialogue, a fake Android permission dialog, feedback based on your Allow/Deny choice, and a score:

  | # | Level | The trap |
  | --- | --- | --- |
  | 1 | **The Flashlight Trap** | A flashlight app asks for `READ_CONTACTS` and `SEND_SMS` |
  | 2 | **The Social Game** | An AR game asks for `ACCESS_BACKGROUND_LOCATION` |
  | 3 | **The Custom Keyboard** | A keyboard app asks for `RECORD_AUDIO` |
  | 4 | **The PDF Reader** | Asks for `MANAGE_EXTERNAL_STORAGE` instead of using the System File Picker |

- Final evaluation screen (Secure / Warning / Breach) depending on the score.

The game itself **requests no real permissions** — every permission dialog there is staged UI for educational purposes.

### 1.2 Permissions Lab (`ui/lab/PermissionsLabScreen.kt`)

Real, non-staged permission requests, implementing the full Android runtime-permissions lifecycle (`ActivityResultContracts.RequestPermission`, `shouldShowRequestPermissionRationale`, and handling permanent denial by redirecting to system Settings):

| Permission | Protection level | What actually happens once granted |
|---|---|---|
| `ACCESS_FINE_LOCATION` | Dangerous | Reads a real GPS/network fix via `LocationManager` |
| `READ_CONTACTS` | Dangerous | Real `ContentResolver` query (count + 3 names only) |
| `RECORD_AUDIO` | Dangerous | Records ~1.5s, measures the audio level, deletes the file immediately |
| `POST_NOTIFICATIONS` | Dangerous (Android 13+ only) | Posts a real local notification |
| `VIBRATE` | **Normal** | Vibrates the device — demonstrating that normal permissions never show a prompt |

### 1.3 App Auditor (`ui/lab/AppAuditorScreen.kt`, `PermissionAudit.kt`)

Real static investigation: reads, through `PackageManager`, the declared permissions of **every installed app** on the device, ranks them by the number of granted dangerous permissions, and shows the full permission list + protection level per app (with a toggle to include or exclude system apps).

---

## 2. Requirements

- **Android Studio** (Ladybug or newer) with the Android SDK installed
- **compileSdk / targetSdk 36**, **minSdk 24**
- A device or emulator running **Android 7.0 (API 24) or newer**
- JDK 17+ (the JBR bundled with Android Studio is enough — no separate Java install needed)

> ⚠️ Android Studio (or at least the Android SDK + an emulator) is required either way. There is no way to run the app on a plain macOS/Windows machine without it.

---

## 3. How to run

### Option A — Android Studio (recommended)

1. **File → Open…** and select the `Android_Permissions_v2` folder
2. Wait for the Gradle sync to finish (automatic)
3. Connect a device (USB debugging enabled) or start an emulator (API 24+)
4. Hit **Run ▶** (Shift+F10)

### Option B — Pre-built APK, drag & drop onto an emulator

No build required — a debug APK is committed to the repo:

```text
release/app-debug.apk
```

1. Start an **Android Virtual Device** (Device Manager → Run ▶), API 24+
2. **Drag & drop** `release/app-debug.apk` onto the emulator window
3. It installs automatically and appears in the app drawer

The same APK installs on a physical device too (copy the file over, then install with "unknown sources" enabled).

You can also grab it from the **[Releases](../../releases)** page instead of cloning the repo.

> This is a **debug-signed** APK, intended for coursework/demo use only — not for distribution through an app store.

### Building the APK yourself

```bash
./gradlew assembleDebug     # output: app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug      # build + install onto a connected device/emulator
```

On Windows use `gradlew.bat` instead of `./gradlew`. This still needs the Android SDK, so in practice it means having Android Studio installed.

---

## 4. How the voice narration works (Text-to-Speech)

The voice is **not pre-recorded audio** — it is synthesized at runtime by the built-in **Android TTS engine** (`android.speech.tts.TextToSpeech`). That means no audio assets in the APK, and the same text can be spoken in either language.

All of it lives in [`ui/SpeechManager.kt`](app/src/main/java/com/slot/androidpermissions/ui/SpeechManager.kt):

- **One instance for the whole app.** `SpeechManager` is created in `MainActivity.onCreate()` and shared with every screen through `CompositionLocalProvider(LocalSpeechManager provides speechManager)`, so narration is never cut off or duplicated when the screen changes.
- **Initialization.** The class implements `TextToSpeech.OnInitListener`. Once the engine is ready (`onInit` → `SUCCESS`), it performs a **silent warm-up** (`speak(" ")`) so the voice libraries and audio buffers are loaded before the first real line — otherwise the first sentence is noticeably delayed.
- **Bilingual speech.** `speak(text, language)` sets the locale dynamically — `el-GR` for Greek, `Locale.US` for English. The lines come from the same `Bilingual` strings in `GameData.kt` that are rendered on screen, so audio and text can never drift apart.
- **Karaoke-style highlighting.** `UtteranceProgressListener.onRangeStart()` reports the (start, end) character range of the word currently being spoken. The `rememberHighlightedText()` composable builds an `AnnotatedString` and paints exactly that word **bold cyan**, so the user can read along with the voice.
- **Sync with the UI.** Each screen calls `speak()` inside a `LaunchedEffect` (keyed on the dialogue step, the language and `isInitialized`), with a small 200 ms delay so recomposition can settle first. `QUEUE_FLUSH` automatically cancels the previous line when the user taps "next".
- **User control.** The sound button calls `toggleSound()`, which immediately stops the current utterance (`stop()`) and blocks subsequent ones. State (`isSoundEnabled`, `currentTextBeingSpoken`, `currentWordRange`) is held in Compose `mutableStateOf`, so the UI updates automatically; TTS callbacks arrive on a background thread and are therefore `post`ed to the main `Handler`.

> Prerequisite: the device/emulator needs a Greek voice installed in its TTS engine (Settings → Languages → Text-to-speech). If it's missing, Greek narration may stay silent, while English works out of the box.

---

## 5. Permissions declared by the app (AndroidManifest.xml)

| Permission | Protection level | Purpose |
|---|---|---|
| `ACCESS_FINE_LOCATION` | Dangerous | Permissions Lab |
| `READ_CONTACTS` | Dangerous | Permissions Lab |
| `RECORD_AUDIO` | Dangerous | Permissions Lab |
| `POST_NOTIFICATIONS` | Dangerous (API 33+) | Permissions Lab |
| `VIBRATE` | Normal | Permissions Lab (normal-permission demo) |
| `QUERY_ALL_PACKAGES` | Special (Play policy applies only when publishing) | App Auditor — not published to Play, so no policy declaration needed |

---

## 6. Project structure

```text
app/src/main/java/com/slot/androidpermissions/
├── MainActivity.kt              # Navigation across all screens
└── ui/
    ├── StartScreen.kt, LevelsScreen.kt, GameScreen.kt,
    │   IntroScreens.kt, LevelTransitionScreen.kt, EndingScreen.kt   # Cybergame simulation
    ├── GameData.kt              # Content of the 4 levels (scenarios, feedback, scoring)
    ├── LanguageManager.kt       # Bilingual strings (EL/EN)
    ├── SpeechManager.kt         # Text-to-Speech narration + word highlighting
    └── lab/
        ├── PermissionsLabScreen.kt   # Real runtime permission requests
        ├── AppAuditorScreen.kt       # Investigate installed apps
        └── PermissionAudit.kt        # Reads/ranks permissions via PackageManager
```

**Tech stack:** Kotlin 2.0.21 · Jetpack Compose (BOM 2024.09) · Material 3 · AGP 8.12.3 · Gradle 8.13

---

## 7. Privacy & disclaimer

This app was built **purely for educational purposes** (Wireless & Mobile Network Security course).

The Permissions Lab requests **real permissions** from your device. Nothing is stored and nothing ever leaves the device:

- Contacts: only counted, plus 3 names shown on screen — never persisted or transmitted.
- Audio: recorded for ~1.5 s to measure a sound level, then the file is deleted immediately.
- Location: displayed on screen only.
- App Auditor: reads publicly available package metadata locally; it does not read any other app's data.

There is no network code, no analytics and no telemetry in this project.

---

## 8. License

[MIT](LICENSE) — free to use, modify and share with attribution.
