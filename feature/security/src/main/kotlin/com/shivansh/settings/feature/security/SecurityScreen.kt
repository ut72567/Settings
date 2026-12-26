package com.shivansh.settings.feature.security

import android.provider.Settings
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.EnhancedEncryption
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.shivansh.settings.core.common.SystemIntentLauncher
import com.shivansh.settings.core.common.UiState
import com.shivansh.settings.core.data.repository.PrivacySecurityRepository
import com.shivansh.settings.core.designsystem.EmptyStateCard
import com.shivansh.settings.core.designsystem.ErrorStateCard
import com.shivansh.settings.core.designsystem.LoadingStateCard
import com.shivansh.settings.core.designsystem.SettingsColors
import com.shivansh.settings.core.designsystem.SettingsGroupedCard
import com.shivansh.settings.core.designsystem.SettingsHairlineDivider
import com.shivansh.settings.core.designsystem.SettingsInfoRow
import com.shivansh.settings.core.designsystem.SettingsNavigationRow
import com.shivansh.settings.core.designsystem.SettingsScaffold
import com.shivansh.settings.core.designsystem.SettingsSectionHeader
import com.shivansh.settings.core.model.SecurityOverview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SecurityViewModel(
    private val repository: PrivacySecurityRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<SecurityOverview>>(UiState.Loading)
    val uiState: StateFlow<UiState<SecurityOverview>> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            runCatching { repository.getSecurityOverview() }
                .onSuccess { _uiState.value = UiState.Success(it) }
                .onFailure { _uiState.value = UiState.Error(it.message ?: "Unable to inspect security state.") }
        }
    }

    class Factory(
        private val repository: PrivacySecurityRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SecurityViewModel(repository) as T
        }
    }
}

@Composable
fun SecurityScreen(
    viewModel: SecurityViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var biometricTestResult by remember { mutableStateOf<String?>(null) }

    fun triggerBiometricCheck() {
        val activity = context as? FragmentActivity
        if (activity == null) {
            biometricTestResult = "Biometric prompt requires a FragmentActivity host."
            return
        }
        val executor = ContextCompat.getMainExecutor(activity)
        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    biometricTestResult = "Biometric verification succeeded."
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    biometricTestResult = errString.toString()
                }

                override fun onAuthenticationFailed() {
                    biometricTestResult = "Biometric check did not match."
                }
            },
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Verify Biometrics")
            .setSubtitle("Test device biometric authentication")
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.BIOMETRIC_WEAK or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL,
            )
            .build()
        prompt.authenticate(info)
    }

    SettingsScaffold(
        title = "Security",
        onBack = onBack,
        actions = {
            IconButton(onClick = viewModel::refresh) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
            }
        },
    ) {
        when (val current = state) {
            is UiState.Loading -> item { LoadingStateCard("Checking device security...") }
            is UiState.Error -> item { ErrorStateCard(current.message, onRetry = viewModel::refresh) }
            is UiState.Success -> {
                val sec = current.data

                item {
                    SettingsSectionHeader("Lock & Biometrics")
                    SettingsGroupedCard {
                        SettingsNavigationRow(
                            title = "Screen Lock",
                            subtitle = if (sec.isDeviceSecure) {
                                "PIN, Pattern, or Password is set"
                            } else {
                                "No secure screen lock configured"
                            },
                            value = if (sec.isDeviceSecure) "Secured" else "Unsecured",
                            icon = Icons.Rounded.Lock,
                            iconColor = if (sec.isDeviceSecure) SettingsColors.Green else SettingsColors.Red,
                            onClick = {
                                SystemIntentLauncher.launchAction(context, Settings.ACTION_SECURITY_SETTINGS)
                            },
                        )
                        SettingsHairlineDivider()
                        SettingsNavigationRow(
                            title = "Biometric Authentication",
                            subtitle = biometricTestResult ?: sec.biometricStatusLabel,
                            value = if (sec.canAuthenticateBiometrics) "Test" else "Configure",
                            icon = Icons.Rounded.Fingerprint,
                            iconColor = SettingsColors.Blue,
                            onClick = {
                                if (sec.canAuthenticateBiometrics) {
                                    triggerBiometricCheck()
                                } else {
                                    SystemIntentLauncher.launchAction(context, Settings.ACTION_SECURITY_SETTINGS)
                                }
                            },
                        )
                    }
                }

                item {
                    SettingsSectionHeader("Encryption & System Integrity")
                    SettingsGroupedCard {
                        SettingsInfoRow(
                            label = "Storage Encryption",
                            value = sec.encryptionStatusLabel,
                            icon = Icons.Rounded.EnhancedEncryption,
                            iconColor = SettingsColors.Teal,
                        )
                        SettingsHairlineDivider()
                        SettingsInfoRow(
                            label = "Developer Mode / ADB",
                            value = buildString {
                                append(if (sec.isDeveloperOptionsEnabled) "Dev On" else "Dev Off")
                                append(" • ")
                                append(if (sec.isUsbDebuggingEnabled) "USB Debug On" else "USB Debug Off")
                            },
                            icon = Icons.Rounded.DeveloperMode,
                            iconColor = SettingsColors.Slate,
                        )
                    }
                }

                item {
                    SettingsSectionHeader("Device Administrators")
                    if (sec.activeDeviceAdmins.isEmpty()) {
                        EmptyStateCard(
                            title = "No Active Device Admins",
                            message = "No third-party or enterprise device administrator apps are currently active.",
                        )
                    } else {
                        SettingsGroupedCard {
                            sec.activeDeviceAdmins.forEachIndexed { idx, admin ->
                                SettingsInfoRow(
                                    label = admin,
                                    value = "Active",
                                    icon = Icons.Rounded.AdminPanelSettings,
                                    iconColor = SettingsColors.Orange,
                                )
                                if (idx < sec.activeDeviceAdmins.lastIndex) {
                                    SettingsHairlineDivider()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
