package com.personal.vaultlauncher.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray

/**
 * Persists hidden app package names, custom Home Screen app order, and custom Dock apps
 * using SharedPreferences with JSON arrays.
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
        const val MAX_DOCK_APPS = 4
    }
}
