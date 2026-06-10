package com.precept.app.data.repository

import com.precept.app.data.local.datastore.SettingsDataStore
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    private val settingsDataStore: SettingsDataStore
) {
    val themeMode: Flow<String> = settingsDataStore.themeMode
    val lastAutoBackfillDate: Flow<String?> = settingsDataStore.lastAutoBackfillDate
    val iconStyle: Flow<String> = settingsDataStore.iconStyle
    val webdavUrl: Flow<String> = settingsDataStore.webdavUrl
    val webdavUsername: Flow<String> = settingsDataStore.webdavUsername
    val webdavPassword: Flow<String> = settingsDataStore.webdavPassword
    val privacyLockEnabled: Flow<Boolean> = settingsDataStore.privacyLockEnabled

    suspend fun setThemeMode(mode: String) = settingsDataStore.setThemeMode(mode)
    suspend fun setLastAutoBackfillDate(date: String?) = settingsDataStore.setLastAutoBackfillDate(date)
    suspend fun setIconStyle(style: String) = settingsDataStore.setIconStyle(style)
    suspend fun setWebdavConfig(url: String, username: String, password: String) = settingsDataStore.setWebdavConfig(url, username, password)
    suspend fun setPrivacyLockEnabled(enabled: Boolean) = settingsDataStore.setPrivacyLockEnabled(enabled)
}