package com.personal.vaultlauncher.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import com.personal.vaultlauncher.utils.DrawableUtils

enum class AppCategory(val label: String) {
    ALL("All"),
    SOCIAL("Social"),
    MEDIA("Media"),
    TOOLS("Tools"),
    FINANCE("Finance"),
    GAMES("Games"),
    OTHER("Other")
}

/**
 * Represents a launchable installed application on the device.
 */
data class AppInfo(
    val name: String,
    val packageName: String,
    val icon: ImageBitmap?,
    val launchIntent: Intent?,
    val category: AppCategory = AppCategory.OTHER
)

object AppRepository {
    /**
     * Queries all launchable apps installed on the device, excluding this launcher itself,
     * and returns them sorted alphabetically by display label.
     */
    fun loadInstalledApps(context: Context): List<AppInfo> {
        val packageManager = context.packageManager
        val selfPackage = context.packageName

        val mainIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                mainIntent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(mainIntent, PackageManager.MATCH_ALL)
        }

        val seenPackages = HashSet<String>()
        val apps = ArrayList<AppInfo>(resolveInfos.size)

        for (info in resolveInfos) {
            val activityInfo = info.activityInfo ?: continue
            val pkgName = activityInfo.packageName ?: continue

            if (pkgName == selfPackage || !seenPackages.add(pkgName)) {
                continue
            }

            val label = try {
                info.loadLabel(packageManager)?.toString()?.trim().orEmpty()
                    .ifEmpty { pkgName }
            } catch (_: Throwable) {
                pkgName
            }

            val iconBitmap = try {
                val drawable = info.loadIcon(packageManager)
                DrawableUtils.drawableToImageBitmap(drawable)
            } catch (_: Throwable) {
                null
            }

            val launchIntent = packageManager.getLaunchIntentForPackage(pkgName)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }

            if (launchIntent != null) {
                val category = inferCategory(activityInfo.applicationInfo, pkgName, label)
                apps.add(
                    AppInfo(
                        name = label,
                        packageName = pkgName,
                        icon = iconBitmap,
                        launchIntent = launchIntent,
                        category = category
                    )
                )
            }
        }

        return apps.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
    }

    private fun inferCategory(
        appInfo: ApplicationInfo?,
        pkgName: String,
        label: String
    ): AppCategory {
        val haystack = "$pkgName $label".lowercase()

        if (haystack.contains("bkash") || haystack.contains("nagad") || haystack.contains("rocket") ||
            haystack.contains("cellfin") || haystack.contains("bank") || haystack.contains("pay") ||
            haystack.contains("wallet") || haystack.contains("finance")
        ) {
            return AppCategory.FINANCE
        }

        if (appInfo != null) {
            when (appInfo.category) {
                ApplicationInfo.CATEGORY_GAME -> return AppCategory.GAMES
                ApplicationInfo.CATEGORY_SOCIAL -> return AppCategory.SOCIAL
                ApplicationInfo.CATEGORY_AUDIO,
                ApplicationInfo.CATEGORY_VIDEO,
                ApplicationInfo.CATEGORY_IMAGE -> return AppCategory.MEDIA
                ApplicationInfo.CATEGORY_PRODUCTIVITY -> return AppCategory.TOOLS
            }
        }

        return when {
            haystack.contains("whatsapp") || haystack.contains("telegram") ||
                haystack.contains("instagram") || haystack.contains("facebook") ||
                haystack.contains("messenger") || haystack.contains("discord") ||
                haystack.contains("twitter") || haystack.contains("snapchat") ||
                haystack.contains("linkedin") || haystack.contains("chat") -> AppCategory.SOCIAL

            haystack.contains("youtube") || haystack.contains("spotify") ||
                haystack.contains("netflix") || haystack.contains("camera") ||
                haystack.contains("gallery") || haystack.contains("music") ||
                haystack.contains("video") || haystack.contains("photos") -> AppCategory.MEDIA

            haystack.contains("game") || haystack.contains("driving") ||
                haystack.contains("pubg") || haystack.contains("chess") -> AppCategory.GAMES

            haystack.contains("calc") || haystack.contains("clock") ||
                haystack.contains("calendar") || haystack.contains("settings") ||
                haystack.contains("files") || haystack.contains("notes") ||
                haystack.contains("chrome") || haystack.contains("drive") ||
                haystack.contains("classroom") || haystack.contains("mail") ||
                haystack.contains("docs") -> AppCategory.TOOLS

            else -> AppCategory.OTHER
        }
    }
}
