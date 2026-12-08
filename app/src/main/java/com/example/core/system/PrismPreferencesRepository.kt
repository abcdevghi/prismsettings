package com.example.core.system

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.prismDataStore by preferencesDataStore(name = "prism_settings_prefs")

data class PrismUserPreferences(
    val themeMode: String = "SYSTEM", // SYSTEM, DARK, LIGHT
    val dynamicColor: Boolean = true,
    val recentSearches: List<String> = emptyList(),
    val activeKernelProfile: String = KernelProfile.STOCK_BALANCED.name
)

class PrismPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val RECENT_SEARCHES = stringPreferencesKey("recent_searches")
        val KERNEL_PROFILE = stringPreferencesKey("kernel_profile")
    }

    val preferences: Flow<PrismUserPreferences> = context.prismDataStore.data.map { prefs ->
        val rawRecent = prefs[Keys.RECENT_SEARCHES].orEmpty()
        PrismUserPreferences(
            themeMode = prefs[Keys.THEME_MODE] ?: "SYSTEM",
            dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: true,
            recentSearches = rawRecent.split("||").filter { it.isNotBlank() }.take(8),
            activeKernelProfile = prefs[Keys.KERNEL_PROFILE] ?: KernelProfile.STOCK_BALANCED.name
        )
    }

    suspend fun setThemeMode(mode: String) {
        context.prismDataStore.edit { it[Keys.THEME_MODE] = mode }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.prismDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun addRecentSearch(query: String) {
        val clean = query.trim()
        if (clean.length < 2) return
        context.prismDataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_SEARCHES].orEmpty()
                .split("||")
                .filter { it.isNotBlank() && !it.equals(clean, ignoreCase = true) }
            prefs[Keys.RECENT_SEARCHES] = (listOf(clean) + current).take(8).joinToString("||")
        }
    }

    suspend fun clearRecentSearches() {
        context.prismDataStore.edit { it.remove(Keys.RECENT_SEARCHES) }
    }

    suspend fun setKernelProfile(profile: KernelProfile) {
        context.prismDataStore.edit { it[Keys.KERNEL_PROFILE] = profile.name }
    }
}
