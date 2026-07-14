package com.slot.androidpermissions.ui.lab

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.ContactsContract
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.slot.androidpermissions.ui.Language
import com.slot.androidpermissions.ui.theme.CyberCyan
import com.slot.androidpermissions.ui.theme.CyberDarkBg
import com.slot.androidpermissions.ui.theme.CyberDarkCard
import com.slot.androidpermissions.ui.theme.CyberGreenDark
import com.slot.androidpermissions.ui.theme.CyberOrange
import com.slot.androidpermissions.ui.theme.CyberPurple
import com.slot.androidpermissions.ui.theme.CyberRed
import com.slot.androidpermissions.ui.theme.CyberTextMuted
import com.slot.androidpermissions.ui.theme.CyberTextPrimary
import com.slot.androidpermissions.ui.theme.CyberTextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

private fun tr(language: Language, en: String, el: String) = if (language == Language.EN) en else el

private fun openAppSettings(context: Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null)
    )
    context.startActivity(intent)
}

@Composable
fun PermissionsLabScreen(
    language: Language,
    onBackClick: () -> Unit,
    onOpenAuditor: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(CyberDarkBg, Color(0xFF0F172A), CyberDarkBg)
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(24.dp, 24.dp, 24.dp, 0.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .background(CyberDarkCard, RoundedCornerShape(12.dp))
                        .border(1.dp, CyberCyan.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CyberCyan)
                }
                Spacer(Modifier.width(16.dp))
                Text(
                    text = tr(language, "PERMISSIONS LAB", "ΕΡΓΑΣΤΗΡΙΟ ΔΙΚΑΙΩΜΑΤΩΝ"),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = CyberDarkCard.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = tr(
                                language,
                                "Unlike the simulation, every request below is real: your phone's actual system dialogs will appear, and granted permissions are actually used against real device APIs.",
                                "Σε αντίθεση με την προσομοίωση, κάθε αίτημα εδώ είναι πραγματικό: θα εμφανιστούν τα πραγματικά system dialogs του κινητού σου και τα δικαιώματα που θα δώσεις χρησιμοποιούνται πραγματικά."
                            ),
                            modifier = Modifier.padding(14.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberTextSecondary
                        )
                    }
                }

                item { LocationLabCard(language) }
                item { ContactsLabCard(language) }
                item { MicrophoneLabCard(language) }
                item { NotificationLabCard(language) }
                item { VibrateNormalCard(language) }

                item {
                    Button(
                        onClick = onOpenAuditor,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberPurple)
                    ) {
                        Icon(Icons.Filled.Search, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(tr(language, "INVESTIGATE INSTALLED APPS", "ΔΙΕΡΕΥΝΗΣΗ ΕΓΚΑΤΕΣΤΗΜΕΝΩΝ ΕΦΑΡΜΟΓΩΝ"))
                    }
                }
                item { Spacer(Modifier.height(8.dp)) }
            }
        }
    }
}

private fun protectionColor(level: ProtectionLevel): Color = when (level) {
    ProtectionLevel.DANGEROUS -> CyberRed
    ProtectionLevel.NORMAL -> CyberGreenDark
    ProtectionLevel.SIGNATURE -> CyberPurple
    ProtectionLevel.SPECIAL_OR_UNKNOWN -> CyberOrange
}

private fun protectionLabel(level: ProtectionLevel, language: Language): String = when (level) {
    ProtectionLevel.DANGEROUS -> tr(language, "DANGEROUS", "ΕΠΙΚΙΝΔΥΝΟ")
    ProtectionLevel.NORMAL -> tr(language, "NORMAL", "ΑΠΛΟ")
    ProtectionLevel.SIGNATURE -> tr(language, "SIGNATURE", "ΥΠΟΓΡΑΦΗΣ")
    ProtectionLevel.SPECIAL_OR_UNKNOWN -> tr(language, "SPECIAL ACCESS", "ΕΙΔΙΚΗ ΠΡΟΣΒΑΣΗ")
}

@Composable
private fun LocationLabCard(language: Language) {
    val context = LocalContext.current
    val activity = context as? Activity
    var granted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED)
    }
    var deniedOnce by remember { mutableStateOf(false) }
    var resultText by remember { mutableStateOf<String?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        granted = isGranted
        if (!isGranted) deniedOnce = true
    }

    LabCardShell(
        icon = Icons.Filled.LocationOn,
        title = "ACCESS_FINE_LOCATION",
        protectionLabel = protectionLabel(ProtectionLevel.DANGEROUS, language),
        protectionColor = protectionColor(ProtectionLevel.DANGEROUS),
        description = tr(
            language,
            "Once granted, fetches one real GPS/network fix via LocationManager. Note: background location on Android 10+ requires a second, separate grant.",
            "Μόλις εγκριθεί, λαμβάνει μία πραγματική θέση GPS/δικτύου μέσω LocationManager. Σημείωση: η πρόσβαση στο υπόβαθρο στο Android 10+ απαιτεί δεύτερη, ξεχωριστή έγκριση."
        )
    ) {
        RequestOrUseRow(
            language = language,
            granted = granted,
            deniedOnce = deniedOnce,
            activity = activity,
            permission = Manifest.permission.ACCESS_FINE_LOCATION,
            onRequest = { launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION) }
        ) {
            Button(onClick = { resultText = fetchLastLocation(context) }, colors = ButtonDefaults.buttonColors(containerColor = CyberGreenDark)) {
                Text(tr(language, "Get Location", "Λήψη Τοποθεσίας"))
            }
            resultText?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, style = MaterialTheme.typography.bodySmall, color = CyberTextPrimary)
            }
        }
    }
}

@SuppressLint("MissingPermission")
private fun fetchLastLocation(context: Context): String {
    val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val providers = lm.getProviders(true)
    for (provider in providers) {
        try {
            val loc = lm.getLastKnownLocation(provider)
            if (loc != null) {
                return "%s: %.5f, %.5f".format(provider, loc.latitude, loc.longitude)
            }
        } catch (e: SecurityException) {
            return "SecurityException"
        }
    }
    return "No cached fix yet — move outdoors or enable Location and try again."
}

@Composable
private fun ContactsLabCard(language: Language) {
    val context = LocalContext.current
    val activity = context as? Activity
    var granted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED)
    }
    var deniedOnce by remember { mutableStateOf(false) }
    var resultText by remember { mutableStateOf<String?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        granted = isGranted
        if (!isGranted) deniedOnce = true
    }

    LabCardShell(
        icon = Icons.Filled.Contacts,
        title = "READ_CONTACTS",
        protectionLabel = protectionLabel(ProtectionLevel.DANGEROUS, language),
        protectionColor = protectionColor(ProtectionLevel.DANGEROUS),
        description = tr(
            language,
            "This is exactly the permission the flashlight app abused in Level 1 of the simulation — here it queries your real ContentResolver (only a count + first names are shown, nothing is stored).",
            "Ακριβώς το δικαίωμα που καταχράστηκε η εφαρμογή φακού στο Επίπεδο 1 της προσομοίωσης — εδώ κάνει πραγματικό ερώτημα στο ContentResolver (εμφανίζεται μόνο πλήθος + ονόματα, τίποτα δεν αποθηκεύεται)."
        )
    ) {
        RequestOrUseRow(
            language = language,
            granted = granted,
            deniedOnce = deniedOnce,
            activity = activity,
            permission = Manifest.permission.READ_CONTACTS,
            onRequest = { launcher.launch(Manifest.permission.READ_CONTACTS) }
        ) {
            Button(onClick = { resultText = readContactsSummary(context, language) }, colors = ButtonDefaults.buttonColors(containerColor = CyberGreenDark)) {
                Text(tr(language, "Read Contacts", "Ανάγνωση Επαφών"))
            }
            resultText?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, style = MaterialTheme.typography.bodySmall, color = CyberTextPrimary)
            }
        }
    }
}

private fun readContactsSummary(context: Context, language: Language): String {
    val cursor = context.contentResolver.query(
        ContactsContract.Contacts.CONTENT_URI,
        arrayOf(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY),
        null, null,
        "${ContactsContract.Contacts.DISPLAY_NAME_PRIMARY} ASC"
    ) ?: return tr(language, "Could not query contacts.", "Αδύνατη η ανάγνωση επαφών.")
    cursor.use { c ->
        val total = c.count
        val names = mutableListOf<String>()
        while (c.moveToNext() && names.size < 3) {
            c.getString(0)?.let { names.add(it) }
        }
        return tr(language, "Total contacts: $total. First: ${names.joinToString(", ")}", "Σύνολο επαφών: $total. Πρώτες: ${names.joinToString(", ")}")
    }
}

@Composable
private fun MicrophoneLabCard(language: Language) {
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()
    var granted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
    }
    var deniedOnce by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    var resultText by remember { mutableStateOf<String?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        granted = isGranted
        if (!isGranted) deniedOnce = true
    }

    LabCardShell(
        icon = Icons.Filled.Mic,
        title = "RECORD_AUDIO",
        protectionLabel = protectionLabel(ProtectionLevel.DANGEROUS, language),
        protectionColor = protectionColor(ProtectionLevel.DANGEROUS),
        description = tr(
            language,
            "Records ~1.5s to a temp file to measure real input level, then deletes it immediately — nothing is kept or transmitted.",
            "Ηχογραφεί ~1.5s σε προσωρινό αρχείο για μέτρηση πραγματικής στάθμης ήχου και το διαγράφει αμέσως — τίποτα δεν αποθηκεύεται ή μεταδίδεται."
        )
    ) {
        RequestOrUseRow(
            language = language,
            granted = granted,
            deniedOnce = deniedOnce,
            activity = activity,
            permission = Manifest.permission.RECORD_AUDIO,
            onRequest = { launcher.launch(Manifest.permission.RECORD_AUDIO) }
        ) {
            Button(
                enabled = !isRecording,
                onClick = {
                    scope.launch {
                        isRecording = true
                        resultText = tr(language, "Recording…", "Ηχογράφηση…")
                        resultText = recordSampleAndMeasure(context)
                        isRecording = false
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyberGreenDark)
            ) {
                Text(if (isRecording) tr(language, "Recording…", "Ηχογράφηση…") else tr(language, "Test Microphone", "Δοκιμή Μικροφώνου"))
            }
            resultText?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, style = MaterialTheme.typography.bodySmall, color = CyberTextPrimary)
            }
        }
    }
}

@SuppressLint("MissingPermission")
private suspend fun recordSampleAndMeasure(context: Context): String {
    val file = File(context.cacheDir, "permissions_lab_mic_test.3gp")
    val recorder = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(context) else @Suppress("DEPRECATION") MediaRecorder()
    return try {
        recorder.setAudioSource(MediaRecorder.AudioSource.MIC)
        recorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
        recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
        recorder.setOutputFile(file.absolutePath)
        recorder.prepare()
        recorder.start()
        var maxAmplitude = 0
        repeat(10) {
            delay(150)
            maxAmplitude = maxOf(maxAmplitude, recorder.maxAmplitude)
        }
        recorder.stop()
        "Microphone active. Peak input level: $maxAmplitude / 32767"
    } catch (e: Exception) {
        "Recording failed: ${e.message}"
    } finally {
        recorder.release()
        file.delete()
    }
}

@Composable
private fun NotificationLabCard(language: Language) {
    val context = LocalContext.current
    val activity = context as? Activity
    val needsRuntimePermission = Build.VERSION.SDK_INT >= 33
    var granted by remember {
        mutableStateOf(
            if (needsRuntimePermission)
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            else true
        )
    }
    var deniedOnce by remember { mutableStateOf(false) }
    var sentCount by remember { mutableStateOf(0) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        granted = isGranted
        if (!isGranted) deniedOnce = true
    }

    LabCardShell(
        icon = Icons.Filled.Notifications,
        title = "POST_NOTIFICATIONS",
        protectionLabel = protectionLabel(ProtectionLevel.DANGEROUS, language),
        protectionColor = protectionColor(ProtectionLevel.DANGEROUS),
        description = tr(
            language,
            "Dangerous only since Android 13 (API 33) — on older versions apps could post notifications with no prompt at all.",
            "Επικίνδυνο μόνο από το Android 13 (API 33) — σε παλαιότερες εκδόσεις οι εφαρμογές έστελναν ειδοποιήσεις χωρίς κανένα ερώτημα."
        )
    ) {
        RequestOrUseRow(
            language = language,
            granted = granted,
            deniedOnce = deniedOnce,
            activity = activity,
            permission = Manifest.permission.POST_NOTIFICATIONS,
            onRequest = { launcher.launch(Manifest.permission.POST_NOTIFICATIONS) }
        ) {
            Button(
                onClick = {
                    sendTestNotification(context, language, sentCount + 1)
                    sentCount++
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyberGreenDark)
            ) {
                Text(tr(language, "Send Test Notification", "Αποστολή Δοκιμαστικής Ειδοποίησης"))
            }
            if (sentCount > 0) {
                Spacer(Modifier.height(8.dp))
                Text(tr(language, "Sent $sentCount time(s) — check your notification shade.", "Στάλθηκε $sentCount φορά/ές — δες τις ειδοποιήσεις σου."), style = MaterialTheme.typography.bodySmall, color = CyberTextPrimary)
            }
        }
    }
}

@SuppressLint("MissingPermission")
private fun sendTestNotification(context: Context, language: Language, id: Int) {
    val channelId = "permissions_lab_test"
    val manager = NotificationManagerCompat.from(context)
    val channel = NotificationChannelCompat.Builder(channelId, NotificationManagerCompat.IMPORTANCE_DEFAULT)
        .setName(tr(language, "Permissions Lab", "Εργαστήριο Δικαιωμάτων"))
        .build()
    manager.createNotificationChannel(channel)
    val notification = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle(tr(language, "Real notification #$id", "Πραγματική ειδοποίηση #$id"))
        .setContentText(tr(language, "Sent using NotificationManagerCompat after a real permission grant.", "Στάλθηκε με NotificationManagerCompat μετά από πραγματική έγκριση δικαιώματος."))
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setAutoCancel(true)
        .build()
    try {
        manager.notify(id, notification)
    } catch (e: SecurityException) {
        // permission revoked between check and notify — ignore for this demo
    }
}

@Composable
private fun VibrateNormalCard(language: Language) {
    val context = LocalContext.current

    LabCardShell(
        icon = Icons.Filled.Vibration,
        title = "VIBRATE",
        protectionLabel = protectionLabel(ProtectionLevel.NORMAL, language),
        protectionColor = protectionColor(ProtectionLevel.NORMAL),
        description = tr(
            language,
            "A NORMAL permission: declaring it in the manifest is enough — Android grants it automatically at install time, no dialog ever appears. checkSelfPermission() below already returns GRANTED.",
            "Ένα ΑΠΛΟ (normal) δικαίωμα: αρκεί η δήλωση στο manifest — το Android το παραχωρεί αυτόματα κατά την εγκατάσταση, χωρίς κανένα παράθυρο. Το checkSelfPermission() παρακάτω επιστρέφει ήδη GRANTED."
        )
    ) {
        val alreadyGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.VIBRATE) == PackageManager.PERMISSION_GRANTED
        Badge(
            text = if (alreadyGranted) tr(language, "GRANTED (no prompt was ever shown)", "GRANTED (δεν εμφανίστηκε ποτέ παράθυρο)") else "DENIED",
            color = CyberGreenDark
        )
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = {
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= 26) {
                    vibrator?.vibrate(VibrationEffect.createOneShot(300, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(300)
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = CyberGreenDark)
        ) {
            Text(tr(language, "Vibrate", "Δόνηση"))
        }
    }
}

@Composable
private fun RequestOrUseRow(
    language: Language,
    granted: Boolean,
    deniedOnce: Boolean,
    activity: Activity?,
    permission: String,
    onRequest: () -> Unit,
    useContent: @Composable ColumnScope.() -> Unit
) {
    val context = LocalContext.current
    val canShowRationale = activity != null &&
        androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)

    when {
        granted -> Column { useContent() }
        deniedOnce && !canShowRationale -> Column {
            Text(
                tr(
                    language,
                    "Permanently denied. Android will no longer show the dialog — enable it manually from Settings.",
                    "Απορρίφθηκε μόνιμα. Το Android δεν θα ξαναδείξει το παράθυρο — ενεργοποίησέ το χειροκίνητα από τις Ρυθμίσεις."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = CyberOrange
            )
            Spacer(Modifier.height(8.dp))
            Button(onClick = { openAppSettings(context) }, colors = ButtonDefaults.buttonColors(containerColor = CyberOrange)) {
                Text(tr(language, "Open App Settings", "Άνοιγμα Ρυθμίσεων Εφαρμογής"))
            }
        }
        else -> Column {
            if (deniedOnce) {
                Text(
                    tr(
                        language,
                        "Denied once — this is exactly where shouldShowRequestPermissionRationale() lets an app explain why, before asking again.",
                        "Απορρίφθηκε μία φορά — εδώ ακριβώς το shouldShowRequestPermissionRationale() επιτρέπει σε μια εφαρμογή να εξηγήσει τον λόγο, πριν ξαναρωτήσει."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = CyberOrange
                )
                Spacer(Modifier.height(8.dp))
            }
            Button(onClick = onRequest) {
                Text(tr(language, "Request Permission", "Αίτημα Δικαιώματος"))
            }
        }
    }
}

@Composable
private fun LabCardShell(
    icon: ImageVector,
    title: String,
    protectionLabel: String,
    protectionColor: Color,
    description: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = CyberDarkCard.copy(alpha = 0.85f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, protectionColor.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = protectionColor, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Badge(text = protectionLabel, color = protectionColor)
            }
            Spacer(Modifier.height(8.dp))
            Text(description, style = MaterialTheme.typography.bodySmall, color = CyberTextSecondary)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun Badge(text: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.15f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
