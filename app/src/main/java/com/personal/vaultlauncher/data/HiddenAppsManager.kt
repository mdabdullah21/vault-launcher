package com.personal.vaultlauncher.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/**
 * Persists hidden app package names, custom Home Screen app order, custom Dock apps,
 * and LauncherSettings using SharedPreferences with JSON serialization.
 */
class HiddenAppsManager(context: Context) {

    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun getHiddenApps(): Set<String> = readStringList(KEY_HIDDEN_PACKAGES_JSON)?.toSet()
        ?: prefs.getStringSet(KEY_LEGACY_HIDDEN_PACKAGES, null)?.toSet()
        ?: emptySet()

    fun isHidden(packageName: String): Boolean = getHiddenApps().contains(packageName)

    fun setAppHidden(packageName: String, hidden: Boolean): Set<String> {
        val updated = HashSet(getHiddenApps())
        if (hidden) updated.add(packageName) else updated.remove(packageName)
        writeStringList(KEY_HIDDEN_PACKAGES_JSON, updated.toList())
        return updated.toSet()
    }

    fun hideApp(packageName: String): Set<String> = setAppHidden(packageName, true)

    fun unhideApp(packageName: String): Set<String> = setAppHidden(packageName, false)

    // ==================== HOME SCREEN CUSTOMIZATION ====================

    fun getHomePackages(): List<String>? = readStringList(KEY_HOME_PACKAGES_JSON)

    fun saveHomePackages(packages: List<String>): List<String> {
        val deduplicated = packages.distinct()
        writeStringList(KEY_HOME_PACKAGES_JSON, deduplicated)
        return deduplicated
    }

    fun getDockPackages(): List<String>? = readStringList(KEY_DOCK_PACKAGES_JSON)

    fun saveDockPackages(packages: List<String>): List<String> {
        val deduplicated = packages.distinct().take(MAX_DOCK_APPS)
        writeStringList(KEY_DOCK_PACKAGES_JSON, deduplicated)
        return deduplicated
    }

    // ==================== LAUNCHER SETTINGS ====================

    fun getSettings(): LauncherSettings {
        val raw = prefs.getString(KEY_SETTINGS_JSON, null) ?: return LauncherSettings()
        return try {
            val obj = JSONObject(raw)
            val themeName = obj.optString("themeMode", ThemeMode.WALLPAPER.name)
            val shapeName = obj.optString("iconShape", IconShape.SQUIRCLE.name)
            LauncherSettings(
                themeMode = ThemeMode.entries.firstOrNull { it.name == themeName } ?: ThemeMode.WALLPAPER,
                iconShape = IconShape.entries.firstOrNull { it.name == shapeName } ?: IconShape.SQUIRCLE,
                gridColumns = obj.optInt("gridColumns", 4).coerceIn(4, 5),
                showAppLabels = obj.optBoolean("showAppLabels", true),
                wallpaperDimAlpha = obj.optDouble("wallpaperDimAlpha", 0.42).toFloat().coerceIn(0.1f, 0.85f),
                vaultEnabled = obj.optBoolean("vaultEnabled", true),
                hasSeenOnboarding = obj.optBoolean("hasSeenOnboarding", false)
            )
        } catch (_: Throwable) {
            LauncherSettings()
        }
    }

    fun saveSettings(settings: LauncherSettings): LauncherSettings {
        val obj = JSONObject().apply {
            put("themeMode", settings.themeMode.name)
            put("iconShape", settings.iconShape.name)
            put("gridColumns", settings.gridColumns)
            put("showAppLabels", settings.showAppLabels)
            put("wallpaperDimAlpha", settings.wallpaperDimAlpha.toDouble())
            put("vaultEnabled", settings.vaultEnabled)
            put("hasSeenOnboarding", settings.hasSeenOnboarding)
        }
        prefs.edit().putString(KEY_SETTINGS_JSON, obj.toString()).apply()
        return settings
    }

    // ==================== BACKUP & RESTORE ====================

    fun exportBackupJson(): String {
        val root = JSONObject()
        root.put("version", 1)
        root.put("hidden", JSONArray(getHiddenApps().toList()))
        root.put("home", JSONArray(getHomePackages() ?: emptyList<String>()))
        root.put("dock", JSONArray(getDockPackages() ?: emptyList<String>()))
        val s = getSettings()
        root.put(
            "settings",
            JSONObject().apply {
                put("themeMode", s.themeMode.name)
                put("iconShape", s.iconShape.name)
                put("gridColumns", s.gridColumns)
                put("showAppLabels", s.showAppLabels)
                put("wallpaperDimAlpha", s.wallpaperDimAlpha.toDouble())
                put("vaultEnabled", s.vaultEnabled)
            }
        )
        return root.toString(2)
    }

    fun importBackupJson(rawJson: String): Boolean {
        return try {
            val root = JSONObject(rawJson)
            root.optJSONArray("hidden")?.let { arr ->
                val list = (0 until arr.length()).mapNotNull { arr.optString(it).takeIf(String::isNotBlank) }
                writeStringList(KEY_HIDDEN_PACKAGES_JSON, list.distinct())
            }
            root.optJSONArray("home")?.let { arr ->
                val list = (0 until arr.length()).mapNotNull { arr.optString(it).takeIf(String::isNotBlank) }
                saveHomePackages(list)
            }
            root.optJSONArray("dock")?.let { arr ->
                val list = (0 until arr.length()).mapNotNull { arr.optString(it).takeIf(String::isNotBlank) }
                saveDockPackages(list)
            }
            root.optJSONObject("settings")?.let { obj ->
                val current = getSettings()
                val themeName = obj.optString("themeMode", current.themeMode.name)
                val shapeName = obj.optString("iconShape", current.iconShape.name)
                saveSettings(
                    current.copy(
                        themeMode = ThemeMode.entries.firstOrNull { it.name == themeName } ?: current.themeMode,
                        iconShape = IconShape.entries.firstOrNull { it.name == shapeName } ?: current.iconShape,
                        gridColumns = obj.optInt("gridColumns", current.gridColumns).coerceIn(4, 5),
                        showAppLabels = obj.optBoolean("showAppLabels", current.showAppLabels),
                        wallpaperDimAlpha = obj.optDouble("wallpaperDimAlpha", current.wallpaperDimAlpha.toDouble())
                            .toFloat()
                            .coerceIn(0.1f, 0.85f),
                        vaultEnabled = obj.optBoolean("vaultEnabled", current.vaultEnabled)
                    )
                )
            }
            true
        } catch (_: Throwable) {
            false
        }
    }

    private fun readStringList(key: String): List<String>? {
        val rawJson = prefs.getString(key, null) ?: return null
        return try {
            val array = JSONArray(rawJson)
            val result = ArrayList<String>(array.length())
            for (i in 0 until array.length()) {
                val item = array.optString(i)
                if (item.isNotBlank()) result.add(item)
            }
            result
        } catch (_: Throwable) {
            null
        }
    }

    private fun writeStringList(key: String, items: List<String>) {
        val jsonArray = JSONArray()
        items.forEach { jsonArray.put(it) }
        prefs.edit().putString(key, jsonArray.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "vault_launcher_prefs"
        private const val KEY_HIDDEN_PACKAGES_JSON = "hidden_package_names_json"
        private const val KEY_LEGACY_HIDDEN_PACKAGES = "hidden_package_names"
        private const val KEY_HOME_PACKAGES_JSON = "home_package_names_json"
        private const val KEY_DOCK_PACKAGES_JSON = "dock_package_names_json"
        private const val KEY_SETTINGS_JSON = "launcher_settings_json"
        const val MAX_DOCK_APPS = 4
    }
}
