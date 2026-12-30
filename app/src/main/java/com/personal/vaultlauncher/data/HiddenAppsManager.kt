package com.personal.vaultlauncher.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray

/**
 * Persists hidden app package names using SharedPreferences.
 * Uses a JSON array string instead of StringSet to avoid OEM SharedPreferences StringSet caching quirks.
 */
class HiddenAppsManager(context: Context) {

    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun getHiddenApps(): Set<String> {
        val rawJson = prefs.getString(KEY_HIDDEN_PACKAGES_JSON, null)
        if (!rawJson.isNullOrBlank()) {
            return try {
                val array = JSONArray(rawJson)
                val result = HashSet<String>(array.length())
                for (i in 0 until array.length()) {
                    val pkg = array.optString(i)
                    if (pkg.isNotBlank()) result.add(pkg)
                }
                result
            } catch (_: Throwable) {
                emptySet()
            }
        }

        // Migrate legacy StringSet if present
        val legacy = prefs.getStringSet(KEY_LEGACY_HIDDEN_PACKAGES, null)
        return legacy?.toSet() ?: emptySet()
    }

    fun isHidden(packageName: String): Boolean {
        return getHiddenApps().contains(packageName)
    }

    fun setAppHidden(packageName: String, hidden: Boolean): Set<String> {
        val updated = HashSet(getHiddenApps())
        if (hidden) {
            updated.add(packageName)
        } else {
            updated.remove(packageName)
        }
        val jsonArray = JSONArray()
        updated.forEach { jsonArray.put(it) }
        prefs.edit()
            .putString(KEY_HIDDEN_PACKAGES_JSON, jsonArray.toString())
            .apply()
        return updated.toSet()
    }

    fun hideApp(packageName: String): Set<String> = setAppHidden(packageName, true)

    fun unhideApp(packageName: String): Set<String> = setAppHidden(packageName, false)

    companion object {
        private const val PREFS_NAME = "vault_launcher_prefs"
        private const val KEY_HIDDEN_PACKAGES_JSON = "hidden_package_names_json"
        private const val KEY_LEGACY_HIDDEN_PACKAGES = "hidden_package_names"
    }
}
