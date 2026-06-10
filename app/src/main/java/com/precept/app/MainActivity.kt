package com.precept.app

import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.precept.app.data.local.datastore.SettingsDataStore
import com.precept.app.ui.navigation.PreceptNavigation
import com.precept.app.ui.settings.SettingsViewModel
import com.precept.app.ui.theme.PreceptTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var settingsDataStore: SettingsDataStore

    private var pendingExportJson: String? = null

    private val createDocumentLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        uri?.let {
            contentResolver.openOutputStream(it)?.use { os ->
                os.write((pendingExportJson ?: "").toByteArray())
            }
            pendingExportJson = null
        }
    }

    private val openDocumentLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            val json = contentResolver.openInputStream(it)?.bufferedReader()?.readText() ?: ""
            val settingsViewModel: SettingsViewModel by viewModels()
            settingsViewModel.importData(json)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val settingsViewModel: SettingsViewModel by viewModels()

        lifecycleScope.launch {
            // 直接从 DataStore 读取，不依赖 ViewModel 的 StateFlow
            val iconStyle = withContext(Dispatchers.IO) {
                settingsDataStore.iconStyle.first()
            }
            applyIconStyle(iconStyle)

            val privacyLockEnabled = withContext(Dispatchers.IO) {
                settingsDataStore.privacyLockEnabled.first()
            }

            if (privacyLockEnabled) {
                showBiometricPrompt {
                    setupContent(settingsViewModel)
                }
            } else {
                setupContent(settingsViewModel)
            }
        }
    }

    private fun setupContent(settingsViewModel: SettingsViewModel) {
        setContent {
            val uiState by settingsViewModel.uiState.collectAsState()

            PreceptTheme(themeMode = uiState.themeMode) {
                PreceptNavigation(
                    onExportData = { json ->
                        pendingExportJson = json
                        createDocumentLauncher.launch("precept_backup_${System.currentTimeMillis()}.json")
                    },
                    onImportData = {
                        openDocumentLauncher.launch(arrayOf("application/json"))
                    }
                )
            }
        }
    }

    private fun showBiometricPrompt(onSuccess: () -> Unit) {
        val biometricManager = BiometricManager.from(this)
        val canAuthenticate = biometricManager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
        )
        if (canAuthenticate != BiometricManager.BIOMETRIC_SUCCESS) {
            onSuccess()
            return
        }

        val executor = ContextCompat.getMainExecutor(this)
        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                finish()
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
            }
        }

        val biometricPrompt = BiometricPrompt(this, executor, callback)
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("验证身份")
            .setSubtitle("请验证指纹或密码以继续")
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
            .build()

        biometricPrompt.authenticate(promptInfo)
    }

    private fun applyIconStyle(style: String) {
        val aliases = mapOf(
            "A" to ComponentName(this, packageName + ".IconAliasA"),
            "B" to ComponentName(this, packageName + ".IconAliasB"),
            "C" to ComponentName(this, packageName + ".IconAliasC")
        )
        aliases.forEach { (key, componentName) ->
            val state = if (key == style) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            else PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            packageManager.setComponentEnabledSetting(componentName, state, PackageManager.DONT_KILL_APP)
        }
    }

    fun restartApp() {
        val intent = packageManager.getLaunchIntentForPackage(packageName)
        intent?.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
        Runtime.getRuntime().exit(0)
    }
}