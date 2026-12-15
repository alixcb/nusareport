package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.BrandThemePreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.nusaPrefs by preferencesDataStore(name = "nusareport_prefs")

data class UserSettings(
    val darkMode: Boolean = false,
    val fontScale: Float = 1.0f,
    val brandPreset: BrandThemePreset = BrandThemePreset.NAVY_CRIMSON,
    val breakingAlertsEnabled: Boolean = true,
    val lastSeenArticleId: String = ""
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val BRAND_PRESET = stringPreferencesKey("brand_preset")
        val BREAKING_ALERTS = booleanPreferencesKey("breaking_alerts")
        val LAST_SEEN_ARTICLE_ID = stringPreferencesKey("last_seen_article_id")
    }

    val settingsFlow: Flow<UserSettings> = context.nusaPrefs.data.map { prefs ->
        UserSettings(
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            fontScale = prefs[Keys.FONT_SCALE] ?: 1.0f,
            brandPreset = BrandThemePreset.fromId(prefs[Keys.BRAND_PRESET] ?: BrandThemePreset.NAVY_CRIMSON.id),
            breakingAlertsEnabled = prefs[Keys.BREAKING_ALERTS] ?: true,
            lastSeenArticleId = prefs[Keys.LAST_SEEN_ARTICLE_ID] ?: ""
        )
    }

    suspend fun getSettings(): UserSettings = settingsFlow.first()

    suspend fun setDarkMode(enabled: Boolean) {
        context.nusaPrefs.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setFontScale(scale: Float) {
        context.nusaPrefs.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.35f) }
    }

    suspend fun setBrandPreset(preset: BrandThemePreset) {
        context.nusaPrefs.edit { it[Keys.BRAND_PRESET] = preset.id }
    }

    suspend fun setBreakingAlerts(enabled: Boolean) {
        context.nusaPrefs.edit { it[Keys.BREAKING_ALERTS] = enabled }
    }

    suspend fun setLastSeenArticleId(articleId: String) {
        context.nusaPrefs.edit { it[Keys.LAST_SEEN_ARTICLE_ID] = articleId }
    }
}
