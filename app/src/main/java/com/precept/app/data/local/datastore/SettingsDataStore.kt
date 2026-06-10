package com.precept.app.data.local.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "precept_settings")

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LAST_AUTO_BACKFILL_DATE = stringPreferencesKey("last_auto_backfill_date")
        val ICON_STYLE = stringPreferencesKey("icon_style")
        val WEBDAV_URL = stringPreferencesKey("webdav_url")
        val WEBDAV_USERNAME = stringPreferencesKey("webdav_username")
        val WEBDAV_PASSWORD = stringPreferencesKey("webdav_password")
        val PRIVACY_LOCK_ENABLED = booleanPreferencesKey("privacy_lock_enabled")
    }

    val themeMode: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.THEME_MODE] ?: "SYSTEM"
    }

    val lastAutoBackfillDate: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[Keys.LAST_AUTO_BACKFILL_DATE]
    }

    val iconStyle: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.ICON_STYLE] ?: "A"
    }

    val webdavUrl: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.WEBDAV_URL] ?: ""
    }

    val webdavUsername: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.WEBDAV_USERNAME] ?: ""
    }

    val webdavPassword: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.WEBDAV_PASSWORD] ?: ""
    }

    val privacyLockEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.PRIVACY_LOCK_ENABLED] ?: false
    }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { prefs -> prefs[Keys.THEME_MODE] = mode }
    }

    suspend fun setLastAutoBackfillDate(date: String?) {
        context.dataStore.edit { prefs ->
            if (date != null) prefs[Keys.LAST_AUTO_BACKFILL_DATE] = date
            else prefs.remove(Keys.LAST_AUTO_BACKFILL_DATE)
        }
    }

    suspend fun setIconStyle(style: String) {
        context.dataStore.edit { prefs -> prefs[Keys.ICON_STYLE] = style }
    }

    suspend fun setWebdavConfig(url: String, username: String, password: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.WEBDAV_URL] = url
            prefs[Keys.WEBDAV_USERNAME] = username
            prefs[Keys.WEBDAV_PASSWORD] = password
        }
    }

    suspend fun setPrivacyLockEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.PRIVACY_LOCK_ENABLED] = enabled }
    }
}