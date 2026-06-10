package com.precept.app.ui.settings

import android.content.ComponentName
import android.content.pm.PackageManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.precept.app.data.remote.webdav.WebDavClient
import com.precept.app.data.repository.RecordRepository
import com.precept.app.data.repository.SettingsRepository
import com.precept.app.domain.usecase.AutoBackfillUseCase
import com.precept.app.domain.usecase.BackupUseCase
import com.precept.app.domain.usecase.RestoreUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val recordRepository: RecordRepository,
    private val backupUseCase: BackupUseCase,
    private val restoreUseCase: RestoreUseCase,
    private val autoBackfillUseCase: AutoBackfillUseCase,
    private val webDavClient: WebDavClient
) : ViewModel() {

    data class SettingsUiState(
        val themeMode: String = "SYSTEM",
        val iconStyle: String = "A",
        val showClearDialog: Boolean = false,
        val message: String? = null,
        val webdavUrl: String = "",
        val webdavUsername: String = "",
        val webdavPassword: String = "",
        val webdavTestResult: String? = null,
        val webdavTesting: Boolean = false,
        val webdavBacking: Boolean = false,
        val webdavRestoring: Boolean = false,
        val privacyLockEnabled: Boolean = false,
        val showPrivacyPolicy: Boolean = false,
        val showAboutAuthor: Boolean = false,
        val passwordSaved: Boolean = true
    )

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch { settingsRepository.themeMode.collect { mode -> _uiState.update { it.copy(themeMode = mode) } } }
        viewModelScope.launch { settingsRepository.iconStyle.collect { style -> _uiState.update { it.copy(iconStyle = style) } } }
        viewModelScope.launch { settingsRepository.webdavUrl.collect { url -> _uiState.update { it.copy(webdavUrl = url) } } }
        viewModelScope.launch { settingsRepository.webdavUsername.collect { user -> _uiState.update { it.copy(webdavUsername = user) } } }
        viewModelScope.launch {
            settingsRepository.webdavPassword.collect { pass ->
                _uiState.update { it.copy(webdavPassword = pass, passwordSaved = pass.isNotBlank()) }
            }
        }
        viewModelScope.launch { settingsRepository.privacyLockEnabled.collect { enabled -> _uiState.update { it.copy(privacyLockEnabled = enabled) } } }
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
            _uiState.update { it.copy(themeMode = mode) }
        }
    }

    fun setIconStyle(style: String) {
        viewModelScope.launch {
            settingsRepository.setIconStyle(style)
            _uiState.update { it.copy(iconStyle = style) }
        }
    }

    fun applyIconStyle(context: android.content.Context, style: String) {
        val aliases = mapOf(
            "A" to ComponentName(context, context.packageName + ".IconAliasA"),
            "B" to ComponentName(context, context.packageName + ".IconAliasB"),
            "C" to ComponentName(context, context.packageName + ".IconAliasC")
        )
        aliases.forEach { (key, componentName) ->
            val state = if (key == style) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            else PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            context.packageManager.setComponentEnabledSetting(componentName, state, PackageManager.DONT_KILL_APP)
        }
    }

    fun setPrivacyLockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setPrivacyLockEnabled(enabled)
            _uiState.update { it.copy(privacyLockEnabled = enabled) }
        }
    }

    fun showPrivacyPolicy() { _uiState.update { it.copy(showPrivacyPolicy = true) } }
    fun hidePrivacyPolicy() { _uiState.update { it.copy(showPrivacyPolicy = false) } }
    fun showAboutAuthor() { _uiState.update { it.copy(showAboutAuthor = true) } }
    fun hideAboutAuthor() { _uiState.update { it.copy(showAboutAuthor = false) } }

    fun updateWebdavUrl(url: String) { _uiState.update { it.copy(webdavUrl = url) } }
    fun updateWebdavUsername(username: String) { _uiState.update { it.copy(webdavUsername = username) } }
    fun updateWebdavPassword(password: String) { _uiState.update { it.copy(webdavPassword = password, passwordSaved = false) } }

    fun saveWebdavConfig() {
        val s = _uiState.value
        viewModelScope.launch {
            settingsRepository.setWebdavConfig(s.webdavUrl, s.webdavUsername, s.webdavPassword)
            _uiState.update { it.copy(passwordSaved = true, message = "配置已保存") }
        }
    }

    fun testWebdavConnection() {
        viewModelScope.launch {
            _uiState.update { it.copy(webdavTesting = true, webdavTestResult = null) }
            val s = _uiState.value
            if (s.webdavUrl.isBlank()) {
                _uiState.update { it.copy(webdavTesting = false, webdavTestResult = "请输入 WebDAV 服务器地址") }
                return@launch
            }
            val result = withContext(Dispatchers.IO) {
                webDavClient.testConnection(s.webdavUrl, s.webdavUsername, s.webdavPassword)
            }
            _uiState.update { it.copy(webdavTesting = false, webdavTestResult = result.message) }
        }
    }

    fun webdavBackup() {
        viewModelScope.launch {
            _uiState.update { it.copy(webdavBacking = true, message = null) }
            val s = _uiState.value
            try {
                val json = backupUseCase()
                val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
                val remotePath = "precept/precept_backup_$timestamp.json"
                val result = withContext(Dispatchers.IO) {
                    webDavClient.upload(s.webdavUrl, s.webdavUsername, s.webdavPassword, remotePath, json.toByteArray())
                }
                _uiState.update { it.copy(webdavBacking = false, message = if (result.success) "已备份到 WebDAV ✓" else result.message) }
            } catch (e: Exception) {
                _uiState.update { it.copy(webdavBacking = false, message = "备份失败: ${e.message}") }
            }
        }
    }

    fun webdavRestore() {
        viewModelScope.launch {
            _uiState.update { it.copy(webdavRestoring = true, message = null) }
            val s = _uiState.value
            try {
                val files = withContext(Dispatchers.IO) {
                    webDavClient.listFiles(s.webdavUrl, s.webdavUsername, s.webdavPassword, "precept/")
                }

                val backupFiles = files.filter { name ->
                    name.contains("precept_backup") && name.endsWith(".json")
                }

                val backupFile = backupFiles.sorted().lastOrNull()

                if (backupFile == null) {
                    _uiState.update { it.copy(webdavRestoring = false, message = "未找到备份文件 (共 ${files.size} 个文件)") }
                    return@launch
                }
                val (result, data) = withContext(Dispatchers.IO) {
                    webDavClient.download(s.webdavUrl, s.webdavUsername, s.webdavPassword, "precept/$backupFile")
                }
                if (data != null) {
                    val count = restoreUseCase(data)
                    _uiState.update { it.copy(webdavRestoring = false, message = "已从 WebDAV 恢复 $count 条记录 ✓") }
                } else {
                    _uiState.update { it.copy(webdavRestoring = false, message = result.message) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(webdavRestoring = false, message = "恢复失败: ${e.message}") }
            }
        }
    }

    fun exportData(onResult: (String) -> Unit) {
        viewModelScope.launch {
            try { val json = backupUseCase(); onResult(json) }
            catch (e: Exception) { _uiState.update { it.copy(message = "导出失败: ${e.message}") } }
        }
    }

    fun importData(json: String) {
        viewModelScope.launch {
            try { val count = restoreUseCase(json); _uiState.update { it.copy(message = "成功导入 $count 条记录") } }
            catch (e: Exception) { _uiState.update { it.copy(message = "导入失败: ${e.message}") } }
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            recordRepository.deleteAll()
            _uiState.update { it.copy(showClearDialog = false, message = "数据已清空") }
        }
    }

    fun autoBackfill() {
        viewModelScope.launch {
            when (val result = autoBackfillUseCase()) {
                is AutoBackfillUseCase.BackfillResult.Success -> _uiState.update { it.copy(message = if (result.count > 0) "已自动补签 ${result.count} 条" else "无需补签") }
                is AutoBackfillUseCase.BackfillResult.Error -> _uiState.update { it.copy(message = result.message) }
            }
        }
    }

    fun showClearDialog() { _uiState.update { it.copy(showClearDialog = true) } }
    fun hideClearDialog() { _uiState.update { it.copy(showClearDialog = false) } }
    fun dismissMessage() { _uiState.update { it.copy(message = null) } }
    fun dismissWebdavTestResult() { _uiState.update { it.copy(webdavTestResult = null) } }
}