package com.personal.vaultlauncher.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.ui.graphics.ImageBitmap
import com.personal.vaultlauncher.utils.DrawableUtils

/**
 * Represents a launchable installed application on the device.
 */
data class AppInfo(
    val name: String,
    val packageName: String,
    val icon: ImageBitmap?,
    val launchIntent: Intent?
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
                apps.add(
                    AppInfo(
                        name = label,
                        packageName = pkgName,
                        icon = iconBitmap,
                        launchIntent = launchIntent
                    )
                )
            }
        }

        return apps.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
    }
}
