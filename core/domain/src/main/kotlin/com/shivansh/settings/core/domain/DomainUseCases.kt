package com.shivansh.settings.core.domain

import com.shivansh.settings.core.capabilities.CapabilityEngine
import com.shivansh.settings.core.data.local.PreferencesRepository
import com.shivansh.settings.core.data.local.RecentSearchEntity
import com.shivansh.settings.core.data.local.SettingsDao
import com.shivansh.settings.core.data.search.SettingsSearchRegistry
import com.shivansh.settings.core.model.IdentityProfile
import com.shivansh.settings.core.model.SearchResultItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SearchSettingsUseCase(
    private val capabilityEngine: CapabilityEngine,
    private val dao: SettingsDao,
) {
    fun search(query: String): List<SearchResultItem> {
        val matches = SettingsSearchRegistry.search(query)
        val statuses = capabilityEngine.evaluateAll()
        return matches.mapIndexed { index, setting ->
            val capState = setting.capabilityId?.let { statuses[it]?.state }
            SearchResultItem(
                setting = setting,
                score = 100 - index,
                capabilityState = capState,
            )
        }
    }

    fun observeRecentQueries(): Flow<List<String>> {
        return dao.observeRecentSearches().map { list -> list.map { it.queryText } }
    }

    suspend fun recordSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isNotEmpty()) {
            dao.insertRecentSearch(
                RecentSearchEntity(
                    queryText = trimmed,
                    timestampMs = System.currentTimeMillis(),
                ),
            )
        }
    }

    suspend fun clearHistory() {
        dao.clearRecentSearches()
    }
}

class ManageIdentityProfileUseCase(
    private val preferencesRepository: PreferencesRepository,
) {
    val profileFlow: Flow<IdentityProfile> = preferencesRepository.identityProfile

    suspend fun saveProfile(profile: IdentityProfile) {
        preferencesRepository.saveIdentityProfile(profile)
    }

    suspend fun resetProfile() {
        preferencesRepository.resetIdentityProfile()
    }
}
