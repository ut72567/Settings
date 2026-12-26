package com.shivansh.settings.feature.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.shivansh.settings.core.designsystem.EmptyStateCard
import com.shivansh.settings.core.designsystem.LocalSettingsExtendedColors
import com.shivansh.settings.core.designsystem.SettingsColors
import com.shivansh.settings.core.designsystem.SettingsGroupedCard
import com.shivansh.settings.core.designsystem.SettingsHairlineDivider
import com.shivansh.settings.core.designsystem.SettingsNavigationRow
import com.shivansh.settings.core.designsystem.SettingsScaffold
import com.shivansh.settings.core.designsystem.SettingsSearchBar
import com.shivansh.settings.core.designsystem.SettingsSectionHeader
import com.shivansh.settings.core.domain.SearchSettingsUseCase
import com.shivansh.settings.core.model.SearchResultItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val results: List<SearchResultItem> = emptyList(),
    val recentQueries: List<String> = emptyList(),
)

class SearchViewModel(
    private val searchSettingsUseCase: SearchSettingsUseCase,
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")

    val uiState: StateFlow<SearchUiState> = combine(
        queryFlow,
        searchSettingsUseCase.observeRecentQueries()
            .onStart { emit(emptyList()) }
            .catch { emit(emptyList()) },
    ) { query, recent ->
        SearchUiState(
            query = query,
            results = if (query.isBlank()) emptyList() else searchSettingsUseCase.search(query),
            recentQueries = recent,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SearchUiState())

    fun updateQuery(newQuery: String) {
        queryFlow.value = newQuery
    }

    fun recordQuery(query: String) {
        viewModelScope.launch {
            searchSettingsUseCase.recordSearch(query)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            searchSettingsUseCase.clearHistory()
        }
    }

    class Factory(
        private val searchSettingsUseCase: SearchSettingsUseCase,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SearchViewModel(searchSettingsUseCase) as T
        }
    }
}

@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    onBack: () -> Unit,
    onNavigateRoute: (String) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ext = LocalSettingsExtendedColors.current

    SettingsScaffold(title = "Search", onBack = onBack) {
        item {
            SettingsSearchBar(
                query = state.query,
                placeholder = "Try Bluetooth, Battery percentage, Dark mode...",
                onQueryChange = viewModel::updateQuery,
                onCancel = onBack,
            )
        }

        if (state.query.isBlank()) {
            if (state.recentQueries.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SettingsSectionHeader("Recent Searches")
                        Text(
                            text = "Clear",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = viewModel::clearHistory)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    SettingsGroupedCard {
                        state.recentQueries.forEachIndexed { index, q ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.updateQuery(q) }
                                    .padding(horizontal = 16.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.History,
                                    contentDescription = null,
                                    tint = ext.secondaryLabel,
                                )
                                Text(text = q, style = MaterialTheme.typography.bodyLarge)
                            }
                            if (index < state.recentQueries.lastIndex) {
                                SettingsHairlineDivider(hasLeadingIcon = false)
                            }
                        }
                    }
                }
            } else {
                item {
                    EmptyStateCard(
                        title = "Search Any Setting",
                        message = "Find settings by name, keyword, or alias such as Bluetooth, Battery percentage, Dark mode, or Model number.",
                    )
                }
            }
        } else if (state.results.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No Matching Settings",
                    message = "No registered settings matched \"${state.query}\". Try broader keywords like Wi-Fi, sound, privacy, or storage.",
                )
            }
        } else {
            item {
                SettingsSectionHeader("Results (${state.results.size})")
                SettingsGroupedCard {
                    state.results.forEachIndexed { index, item ->
                        SettingsNavigationRow(
                            title = item.setting.title,
                            subtitle = "${item.setting.category.title} • ${item.setting.subtitle}",
                            icon = Icons.Rounded.Tune,
                            iconColor = SettingsColors.Blue,
                            capabilityState = item.capabilityState,
                            onClick = {
                                viewModel.recordQuery(state.query)
                                onNavigateRoute(item.setting.route)
                            },
                        )
                        if (index < state.results.lastIndex) {
                            SettingsHairlineDivider()
                        }
                    }
                }
            }
        }
    }
}
