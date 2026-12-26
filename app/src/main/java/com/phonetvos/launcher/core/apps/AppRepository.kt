package com.phonetvos.launcher.core.apps

import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.view.Display
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Discovers real installed Android applications via [PackageManager] and launches them
 * using standard Android [Intent]s (targeting the external display when supported and allowed).
 */
class AppRepository(context: Context) {

    private val appContext = context.applicationContext
    private val packageManager: PackageManager = appContext.packageManager

    suspend fun loadInstalledApps(): List<InstalledApp> = withContext(Dispatchers.IO) {
        val selfPkg = appContext.packageName
        val leanbackPackages = queryCategoryPackages(Intent.CATEGORY_LEANBACK_LAUNCHER)
        val launcherPackages = queryCategoryPackages(Intent.CATEGORY_LAUNCHER)

        val seen = LinkedHashMap<String, InstalledApp>()

        val allResolveInfos = (leanbackPackages.values + launcherPackages.values)
            .distinctBy { it.activityInfo.packageName }

        for (info in allResolveInfos) {
            val pkg = info.activityInfo.packageName
            if (pkg == selfPkg) continue
            if (seen.containsKey(pkg)) continue

            val known = KnownApps.byPackage[pkg]
            val rawLabel = runCatching { info.loadLabel(packageManager).toString() }
                .getOrDefault(known?.displayName ?: pkg)
            val icon = runCatching { info.loadIcon(packageManager) }.getOrNull()

            val category = when {
                known != null -> known.category
                isLikelyMediaApp(pkg, rawLabel) -> AppCategory.MEDIA
                isLikelyBrowserApp(pkg, rawLabel) -> AppCategory.WEB
                isLikelySystemApp(pkg) -> AppCategory.SYSTEM
                else -> AppCategory.ALL
            }

            seen[pkg] = InstalledApp(
                packageName = pkg,
                label = rawLabel.ifBlank { known?.displayName ?: pkg },
                icon = icon,
                category = category,
                isLeanbackTvApp = leanbackPackages.containsKey(pkg),
                isKnownFeatured = known != null,
                drmWarning = known?.drmWarning
            )
        }

        // Sort: featured known apps first, then Leanback TV apps, then alphabetical.
        seen.values.sortedWith(
            compareByDescending<InstalledApp> { it.isKnownFeatured }
                .thenByDescending { it.isLeanbackTvApp }
                .thenBy { it.label.lowercase() }
        )
    }

    private fun queryCategoryPackages(category: String): Map<String, android.content.pm.ResolveInfo> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(category)
        val results = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                intent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        return results.associateBy { it.activityInfo.packageName }
    }

    /**
     * Launches a real installed app. When an external display ID is provided (API 26+),
     * attempts to open it on that display via [ActivityOptions.setLaunchDisplayId];
     * if the OS or app refuses multi-display launching, falls back cleanly to normal launch.
     */
    fun launchApp(packageName: String, targetDisplayId: Int? = null): LaunchResult {
        val launchIntent = packageManager.getLeanbackLaunchIntentForPackage(packageName)
            ?: packageManager.getLaunchIntentForPackage(packageName)
            ?: return LaunchResult.NotFound

        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)

        return tryStartOnDisplay(launchIntent, targetDisplayId)
    }

    fun openSystemSettings(targetDisplayId: Int? = null): LaunchResult {
        val intent = Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return tryStartOnDisplay(intent, targetDisplayId)
    }

    fun openDisplaySettings(): LaunchResult {
        val intent = Intent(Settings.ACTION_DISPLAY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return tryStartOnDisplay(intent, null)
    }

    fun openFileManager(targetDisplayId: Int? = null): LaunchResult {
        val candidates = listOf(
            "com.google.android.apps.nbu.files",
            "com.android.documentsui",
            "com.sec.android.app.myfiles",
            "com.mi.android.globalFileexplorer",
            "com.coloros.filemanager"
        )
        for (pkg in candidates) {
            if (packageManager.getLaunchIntentForPackage(pkg) != null) {
                return launchApp(pkg, targetDisplayId)
            }
        }
        val generic = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return tryStartOnDisplay(generic, targetDisplayId)
    }

    private fun tryStartOnDisplay(intent: Intent, targetDisplayId: Int?): LaunchResult {
        if (targetDisplayId != null && targetDisplayId != Display.DEFAULT_DISPLAY &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
        ) {
            val launchedOnExternal = runCatching {
                val options = ActivityOptions.makeBasic()
                options.launchDisplayId = targetDisplayId
                appContext.startActivity(intent, options.toBundle())
            }.isSuccess
            if (launchedOnExternal) return LaunchResult.LaunchedOnTv
        }

        return runCatching {
            appContext.startActivity(intent)
            LaunchResult.LaunchedOnPhone
        }.getOrElse { LaunchResult.Failed(it.message ?: "Unable to launch app") }
    }

    private fun isLikelyMediaApp(pkg: String, label: String): Boolean {
        val key = "$pkg $label".lowercase()
        return key.contains("video") || key.contains("music") || key.contains("player") ||
            key.contains("photo") || key.contains("gallery") || key.contains("file") ||
            key.contains("vlc") || key.contains("kodi") || key.contains("plex")
    }

    private fun isLikelyBrowserApp(pkg: String, label: String): Boolean {
        val key = "$pkg $label".lowercase()
        return key.contains("browser") || key.contains("chrome") || key.contains("firefox") ||
            key.contains("edge") || key.contains("store") || key.contains("vending")
    }

    private fun isLikelySystemApp(pkg: String): Boolean {
        return pkg.startsWith("com.android.settings") ||
            pkg.startsWith("com.google.android.gms") ||
            pkg.startsWith("com.android.systemui")
    }
}

sealed interface LaunchResult {
    data object LaunchedOnTv : LaunchResult
    data object LaunchedOnPhone : LaunchResult
    data object NotFound : LaunchResult
    data class Failed(val reason: String) : LaunchResult
}
