package com.slot.androidpermissions.ui.lab

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.PermissionInfo
import androidx.core.content.pm.PermissionInfoCompat

/**
 * Real (non-simulated) inspection of the Android permission model via PackageManager:
 * classifies a permission's protection level and reads whether it is currently granted.
 * This is the technical "investigate" counterpart to the narrative Cybergame simulation.
 */
enum class ProtectionLevel { NORMAL, DANGEROUS, SIGNATURE, SPECIAL_OR_UNKNOWN }

data class PermissionAudit(
    val fullName: String,
    val shortName: String,
    val protection: ProtectionLevel,
    val granted: Boolean
)

data class AppPermissionSummary(
    val appName: String,
    val packageName: String,
    val isSystemApp: Boolean,
    val dangerousGrantedCount: Int,
    val permissions: List<PermissionAudit>
)

fun classifyProtection(pm: PackageManager, permissionName: String): ProtectionLevel {
    return try {
        val info: PermissionInfo = pm.getPermissionInfo(permissionName, 0)
        when (PermissionInfoCompat.getProtection(info)) {
            PermissionInfo.PROTECTION_DANGEROUS -> ProtectionLevel.DANGEROUS
            PermissionInfo.PROTECTION_SIGNATURE -> ProtectionLevel.SIGNATURE
            PermissionInfo.PROTECTION_NORMAL -> ProtectionLevel.NORMAL
            else -> ProtectionLevel.SPECIAL_OR_UNKNOWN
        }
    } catch (e: PackageManager.NameNotFoundException) {
        // Permission not defined on this device / OEM permission -> treat as special/unknown
        ProtectionLevel.SPECIAL_OR_UNKNOWN
    }
}

private fun auditPackage(pm: PackageManager, pkg: PackageInfo): List<PermissionAudit>? {
    val requested = pkg.requestedPermissions ?: return null
    if (requested.isEmpty()) return null
    val flags = pkg.requestedPermissionsFlags ?: IntArray(requested.size)
    return requested.mapIndexed { index, name ->
        val granted = (flags.getOrElse(index) { 0 } and PackageInfo.REQUESTED_PERMISSION_GRANTED) != 0
        PermissionAudit(
            fullName = name,
            shortName = name.substringAfterLast('.'),
            protection = classifyProtection(pm, name),
            granted = granted
        )
    }.sortedWith(
        compareByDescending<PermissionAudit> { it.protection == ProtectionLevel.DANGEROUS }
            .thenBy { it.shortName }
    )
}

/** Inspects every other app installed on the device (requires QUERY_ALL_PACKAGES). */
fun auditInstalledApps(context: Context, includeSystemApps: Boolean): List<AppPermissionSummary> {
    val pm = context.packageManager
    @Suppress("DEPRECATION")
    val packages = pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
    return packages.mapNotNull { pkg ->
        val appInfo = pkg.applicationInfo ?: return@mapNotNull null
        val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
        if (isSystem && !includeSystemApps) return@mapNotNull null
        val perms = auditPackage(pm, pkg) ?: return@mapNotNull null
        AppPermissionSummary(
            appName = appInfo.loadLabel(pm).toString(),
            packageName = pkg.packageName,
            isSystemApp = isSystem,
            dangerousGrantedCount = perms.count { it.protection == ProtectionLevel.DANGEROUS && it.granted },
            permissions = perms
        )
    }.sortedWith(compareByDescending<AppPermissionSummary> { it.dangerousGrantedCount }.thenBy { it.appName.lowercase() })
}
