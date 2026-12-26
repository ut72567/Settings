package com.shivansh.settings.feature.identity

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.shivansh.settings.core.data.local.ModelCatalog
import com.shivansh.settings.core.designsystem.LocalSettingsExtendedColors
import com.shivansh.settings.core.designsystem.SettingsColors
import com.shivansh.settings.core.designsystem.SettingsGroupedCard
import com.shivansh.settings.core.designsystem.SettingsHairlineDivider
import com.shivansh.settings.core.designsystem.SettingsInfoRow
import com.shivansh.settings.core.designsystem.SettingsScaffold
import com.shivansh.settings.core.designsystem.SettingsSectionHeader
import com.shivansh.settings.core.domain.ManageIdentityProfileUseCase
import com.shivansh.settings.core.model.DeviceModelSpec
import com.shivansh.settings.core.model.IdentityProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class IdentityEditorState(
    val selectedModel: DeviceModelSpec = ModelCatalog.models.first(),
    val deviceName: String = ModelCatalog.models.first().displayName,
    val modelNumberLabel: String = ModelCatalog.models.first().defaultModelNumber,
    val selectedStorage: String = ModelCatalog.models.first().storageOptions.first(),
    val osDisplayLabel: String = ModelCatalog.models.first().defaultOsLabel,
    val softwareVersionLabel: String = ModelCatalog.models.first().defaultSoftwareVersion,
    val isCurrentlyActive: Boolean = false,
)

class IdentityViewModel(
    private val manageIdentityProfileUseCase: ManageIdentityProfileUseCase,
) : ViewModel() {

    private val _editorState = MutableStateFlow(IdentityEditorState())
    val editorState: StateFlow<IdentityEditorState> = _editorState.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = manageIdentityProfileUseCase.profileFlow.first()
            if (saved.enabled) {
                val matchedModel = ModelCatalog.findById(saved.modelId) ?: ModelCatalog.models.first()
                val storage = if (saved.storageLabel in matchedModel.storageOptions) {
                    saved.storageLabel
                } else {
                    matchedModel.storageOptions.first()
                }
                _editorState.value = IdentityEditorState(
                    selectedModel = matchedModel,
                    deviceName = saved.deviceName.ifBlank { matchedModel.displayName },
                    modelNumberLabel = saved.modelNumberLabel.ifBlank { matchedModel.defaultModelNumber },
                    selectedStorage = storage,
                    osDisplayLabel = saved.osDisplayLabel.ifBlank { matchedModel.defaultOsLabel },
                    softwareVersionLabel = saved.softwareVersionLabel.ifBlank { matchedModel.defaultSoftwareVersion },
                    isCurrentlyActive = true,
                )
            }
        }
    }

    fun selectModel(spec: DeviceModelSpec) {
        val current = _editorState.value
        val validStorage = if (current.selectedStorage in spec.storageOptions) {
            current.selectedStorage
        } else {
            spec.storageOptions.first()
        }
        _editorState.value = current.copy(
            selectedModel = spec,
            deviceName = spec.displayName,
            modelNumberLabel = spec.defaultModelNumber,
            selectedStorage = validStorage,
            osDisplayLabel = spec.defaultOsLabel,
            softwareVersionLabel = spec.defaultSoftwareVersion,
        )
    }

    fun updateDeviceName(name: String) {
        _editorState.value = _editorState.value.copy(deviceName = name)
    }

    fun updateModelNumber(label: String) {
        _editorState.value = _editorState.value.copy(modelNumberLabel = label)
    }

    fun selectStorage(storage: String) {
        val model = _editorState.value.selectedModel
        if (storage in model.storageOptions) {
            _editorState.value = _editorState.value.copy(selectedStorage = storage)
        }
    }

    fun updateOsLabel(os: String) {
        _editorState.value = _editorState.value.copy(osDisplayLabel = os)
    }

    fun updateSoftwareVersion(version: String) {
        _editorState.value = _editorState.value.copy(softwareVersionLabel = version)
    }

    fun saveAndFinish(onSaved: () -> Unit) {
        val s = _editorState.value
        viewModelScope.launch {
            manageIdentityProfileUseCase.saveProfile(
                IdentityProfile(
                    enabled = true,
                    modelId = s.selectedModel.id,
                    deviceName = s.deviceName.trim().ifBlank { s.selectedModel.displayName },
                    modelDisplayName = s.selectedModel.displayName,
                    modelNumberLabel = s.modelNumberLabel.trim().ifBlank { s.selectedModel.defaultModelNumber },
                    storageLabel = s.selectedStorage,
                    osDisplayLabel = s.osDisplayLabel.trim().ifBlank { s.selectedModel.defaultOsLabel },
                    softwareVersionLabel = s.softwareVersionLabel.trim().ifBlank { s.selectedModel.defaultSoftwareVersion },
                ),
            )
            _editorState.value = s.copy(isCurrentlyActive = true)
            onSaved()
        }
    }

    fun resetProfile(onReset: () -> Unit) {
        viewModelScope.launch {
            manageIdentityProfileUseCase.resetProfile()
            _editorState.value = IdentityEditorState(isCurrentlyActive = false)
            onReset()
        }
    }

    class Factory(
        private val manageIdentityProfileUseCase: ManageIdentityProfileUseCase,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return IdentityViewModel(manageIdentityProfileUseCase) as T
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IdentityCustomizationScreen(
    viewModel: IdentityViewModel,
    onBack: () -> Unit,
    onSaveAndCloseApp: () -> Unit,
) {
    val state by viewModel.editorState.collectAsStateWithLifecycle()
    val ext = LocalSettingsExtendedColors.current

    SettingsScaffold(
        title = "Identity Presentation",
        onBack = onBack,
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = ext.warningContainer,
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = ext.warningContent,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "In-App Visual Presentation Only",
                            style = MaterialTheme.typography.titleMedium,
                            color = ext.warningContent,
                        )
                        Text(
                            text = "Saving a profile customizes how device info is shown inside this Settings app only. It never modifies Android system properties, hardware identifiers, other apps, websites, or device integrity.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.secondaryLabel,
                        )
                    }
                }
            }
        }

        item {
            SettingsSectionHeader("Select Device Model")
            SettingsGroupedCard {
                ModelCatalog.models.forEachIndexed { idx, spec ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectModel(spec) }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = spec.displayName, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = "${spec.defaultOsLabel} • ${spec.storageOptions.joinToString(", ")}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.secondaryLabel,
                            )
                        }
                        RadioButton(
                            selected = state.selectedModel.id == spec.id,
                            onClick = { viewModel.selectModel(spec) },
                        )
                    }
                    if (idx < ModelCatalog.models.lastIndex) {
                        SettingsHairlineDivider(hasLeadingIcon = false)
                    }
                }
            }
        }

        item {
            SettingsSectionHeader("Storage Variant (${state.selectedModel.displayName})")
            SettingsGroupedCard {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.selectedModel.storageOptions.forEach { option ->
                        FilterChip(
                            selected = state.selectedStorage == option,
                            onClick = { viewModel.selectStorage(option) },
                            label = { Text(option) },
                        )
                    }
                }
            }
        }

        item {
            SettingsSectionHeader("Presentation Labels")
            SettingsGroupedCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedTextField(
                        value = state.deviceName,
                        onValueChange = viewModel::updateDeviceName,
                        label = { Text("Custom Device Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = state.modelNumberLabel,
                        onValueChange = viewModel::updateModelNumber,
                        label = { Text("Model Number Label") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = state.osDisplayLabel,
                        onValueChange = viewModel::updateOsLabel,
                        label = { Text("Operating System Display Label") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = state.softwareVersionLabel,
                        onValueChange = viewModel::updateSoftwareVersion,
                        label = { Text("Software Version Display Label") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        item {
            SettingsSectionHeader("Model Preview")
            SettingsGroupedCard {
                SettingsInfoRow(
                    label = "Device Name",
                    value = state.deviceName.ifBlank { state.selectedModel.displayName },
                    icon = Icons.Rounded.PhoneIphone,
                    iconColor = SettingsColors.Blue,
                )
                SettingsHairlineDivider()
                SettingsInfoRow("Model", state.selectedModel.displayName)
                SettingsHairlineDivider(hasLeadingIcon = false)
                SettingsInfoRow("Model Number", state.modelNumberLabel.ifBlank { state.selectedModel.defaultModelNumber })
                SettingsHairlineDivider(hasLeadingIcon = false)
                SettingsInfoRow("Storage", state.selectedStorage)
                SettingsHairlineDivider(hasLeadingIcon = false)
                SettingsInfoRow("OS", state.osDisplayLabel.ifBlank { state.selectedModel.defaultOsLabel })
                SettingsHairlineDivider(hasLeadingIcon = false)
                SettingsInfoRow("Software Version", state.softwareVersionLabel.ifBlank { state.selectedModel.defaultSoftwareVersion })
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = { viewModel.saveAndFinish(onSaveAndCloseApp) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Save Profile & Close Settings", fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = { viewModel.resetProfile(onBack) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Reset to Actual Android Device Info")
                }
            }
        }
    }
}
