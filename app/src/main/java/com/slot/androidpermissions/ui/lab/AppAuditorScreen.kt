package com.slot.androidpermissions.ui.lab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private fun tr(language: Language, en: String, el: String) = if (language == Language.EN) en else el

@Composable
fun AppAuditorScreen(
    language: Language,
    onBackClick: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var includeSystemApps by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    var apps by remember { mutableStateOf<List<AppPermissionSummary>>(emptyList()) }
    var selectedApp by remember { mutableStateOf<AppPermissionSummary?>(null) }

    LaunchedEffect(includeSystemApps) {
        loading = true
        apps = withContext(Dispatchers.Default) { auditInstalledApps(context, includeSystemApps) }
        loading = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = listOf(CyberDarkBg, Color(0xFF0F172A), CyberDarkBg)))
    ) {
        Column(modifier = Modifier.fillMaxSize().systemBarsPadding().padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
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
                    text = tr(language, "INSTALLED APPS AUDIT", "ΕΛΕΓΧΟΣ ΕΓΚΑΤΕΣΤΗΜΕΝΩΝ ΕΦΑΡΜΟΓΩΝ"),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = tr(
                    language,
                    "Real, on-device investigation: reads every installed app's declared permissions via PackageManager and ranks them by how many granted DANGEROUS permissions they hold.",
                    "Πραγματική διερεύνηση πάνω στη συσκευή: διαβάζει τα δηλωμένα δικαιώματα κάθε εγκατεστημένης εφαρμογής μέσω PackageManager και τις κατατάσσει βάσει του πλήθους εγκεκριμένων ΕΠΙΚΙΝΔΥΝΩΝ δικαιωμάτων."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = CyberTextSecondary
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = tr(language, "Include system apps", "Συμπερίληψη εφαρμογών συστήματος"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CyberTextPrimary
                )
                Switch(
                    checked = includeSystemApps,
                    onCheckedChange = { includeSystemApps = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = CyberCyan)
                )
            }

            Spacer(Modifier.height(12.dp))

            if (loading) {
                Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = CyberCyan)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(apps) { app ->
                        AppRow(app = app, language = language, onClick = { selectedApp = app })
                    }
                }
            }
        }

        selectedApp?.let { app ->
            AppDetailDialog(app = app, language = language, onDismiss = { selectedApp = null })
        }
    }
}

@Composable
private fun AppRow(app: AppPermissionSummary, language: Language, onClick: () -> Unit) {
    val riskColor = when {
        app.dangerousGrantedCount >= 4 -> CyberRed
        app.dangerousGrantedCount >= 1 -> CyberOrange
        else -> CyberGreenDark
    }
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        color = CyberDarkCard.copy(alpha = 0.85f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, riskColor.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(36.dp).background(riskColor.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Android, contentDescription = null, tint = riskColor, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(app.appName, style = MaterialTheme.typography.bodyMedium, color = Color.White, fontWeight = FontWeight.Bold)
                Text(app.packageName, style = MaterialTheme.typography.labelSmall, color = CyberTextMuted)
            }
            Surface(color = riskColor.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp), border = BorderStroke(1.dp, riskColor.copy(alpha = 0.5f))) {
                Text(
                    text = "${app.dangerousGrantedCount} " + tr(language, "dangerous", "επικίνδυνα"),
                    color = riskColor,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun AppDetailDialog(app: AppPermissionSummary, language: Language, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = CyberDarkCard,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(20.dp).fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(app.appName, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(app.packageName, style = MaterialTheme.typography.labelSmall, color = CyberTextMuted)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = CyberTextSecondary)
                    }
                }
                Spacer(Modifier.height(12.dp))
                LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                    items(app.permissions) { p ->
                        val color = when (p.protection) {
                            ProtectionLevel.DANGEROUS -> CyberRed
                            ProtectionLevel.NORMAL -> CyberGreenDark
                            ProtectionLevel.SIGNATURE -> CyberPurple
                            ProtectionLevel.SPECIAL_OR_UNKNOWN -> CyberOrange
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(8.dp).background(color, CircleShape))
                            Spacer(Modifier.width(8.dp))
                            Text(p.shortName, style = MaterialTheme.typography.bodySmall, color = CyberTextPrimary, modifier = Modifier.weight(1f))
                            Text(
                                text = if (p.granted) tr(language, "granted", "εγκρίθηκε") else tr(language, "denied", "απορρίφθηκε"),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (p.granted) color else CyberTextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}
