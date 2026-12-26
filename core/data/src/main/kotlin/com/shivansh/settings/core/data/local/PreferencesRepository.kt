package com.shivansh.settings.core.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import com.shivansh.settings.core.model.DeviceModelSpec
import com.shivansh.settings.core.model.IdentityProfile
import com.shivansh.settings.core.model.ThemeModeOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val dataStoreLock = Any()
private val dataStoreCache = mutableMapOf<String, DataStore<Preferences>>()

private fun Context.settingsDataStore(): DataStore<Preferences> {
    val appContext = applicationContext ?: this
    val file = appContext.preferencesDataStoreFile("settings_preferences")
    val key = file.canonicalPath
    return synchronized(dataStoreLock) {
        dataStoreCache.getOrPut(key) {
            PreferenceDataStoreFactory.create(produceFile = { file })
        }
    }
}

object ModelCatalog {
    val models: List<DeviceModelSpec> = listOf(
        DeviceModelSpec(
            id = "iphone_16_pro",
            displayName = "iPhone 16 Pro",
            defaultModelNumber = "A3083",
            defaultOsLabel = "iOS 27",
            defaultSoftwareVersion = "27.0",
            storageOptions = listOf("128 GB", "256 GB", "512 GB", "1 TB"),
        ),
        DeviceModelSpec(
            id = "iphone_16_pro_max",
            displayName = "iPhone 16 Pro Max",
            defaultModelNumber = "A3084",
            defaultOsLabel = "iOS 27",
            defaultSoftwareVersion = "27.0",
            storageOptions = listOf("256 GB", "512 GB", "1 TB"),
        ),
        DeviceModelSpec(
            id = "iphone_16",
            displayName = "iPhone 16",
            defaultModelNumber = "A3081",
            defaultOsLabel = "iOS 27",
            defaultSoftwareVersion = "27.0",
            storageOptions = listOf("128 GB", "256 GB", "512 GB"),
        ),
        DeviceModelSpec(
            id = "iphone_15_pro",
            displayName = "iPhone 15 Pro",
            defaultModelNumber = "A2848",
            defaultOsLabel = "iOS 27",
            defaultSoftwareVersion = "27.0",
            storageOptions = listOf("128 GB", "256 GB", "512 GB", "1 TB"),
        ),
        DeviceModelSpec(
            id = "pixel_9_pro",
            displayName = "Pixel 9 Pro",
            defaultModelNumber = "GR83Y",
            defaultOsLabel = "Android 15",
            defaultSoftwareVersion = "15.0",
            storageOptions = listOf("128 GB", "256 GB", "512 GB", "1 TB"),
        ),
        DeviceModelSpec(
            id = "galaxy_s24_ultra",
            displayName = "Galaxy S24 Ultra",
            defaultModelNumber = "SM-S928B",
            defaultOsLabel = "One UI 7",
            defaultSoftwareVersion = "7.0",
            storageOptions = listOf("256 GB", "512 GB", "1 TB"),
        ),
    )

    fun findById(id: String): DeviceModelSpec? = models.firstOrNull { it.id == id }
}

interface PreferencesRepository {
    val themeMode: Flow<ThemeModeOption>
    val useDynamicColor: Flow<Boolean>
    val identityProfile: Flow<IdentityProfile>

    suspend fun setThemeMode(mode: ThemeModeOption)
    suspend fun setUseDynamicColor(enabled: Boolean)
    suspend fun saveIdentityProfile(profile: IdentityProfile)
    suspend fun resetIdentityProfile()
}

class DataStorePreferencesRepository(
    private val context: Context,
) : PreferencesRepository {

    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val IDENTITY_PROFILE = stringPreferencesKey("identity_profile_json")
    }

    override val themeMode: Flow<ThemeModeOption> = context.settingsDataStore().data.map { prefs ->
        val raw = prefs[Keys.THEME_MODE] ?: ThemeModeOption.SYSTEM.name
        runCatching { ThemeModeOption.valueOf(raw) }.getOrDefault(ThemeModeOption.SYSTEM)
    }

    override val useDynamicColor: Flow<Boolean> = context.settingsDataStore().data.map { prefs ->
        prefs[Keys.DYNAMIC_COLOR] ?: true
    }

    override val identityProfile: Flow<IdentityProfile> = context.settingsDataStore().data.map { prefs ->
        val raw = prefs[Keys.IDENTITY_PROFILE]
        if (raw.isNullOrBlank()) {
            IdentityProfile()
        } else {
            runCatching { json.decodeFromString<IdentityProfile>(raw) }
                .getOrDefault(IdentityProfile())
        }
    }

    override suspend fun setThemeMode(mode: ThemeModeOption) {
        context.settingsDataStore().edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    override suspend fun setUseDynamicColor(enabled: Boolean) {
        context.settingsDataStore().edit { prefs ->
            prefs[Keys.DYNAMIC_COLOR] = enabled
        }
    }

    override suspend fun saveIdentityProfile(profile: IdentityProfile) {
        context.settingsDataStore().edit { prefs ->
            prefs[Keys.IDENTITY_PROFILE] = json.encodeToString(profile.copy(enabled = true))
        }
    }

    override suspend fun resetIdentityProfile() {
        context.settingsDataStore().edit { prefs ->
            prefs.remove(Keys.IDENTITY_PROFILE)
        }
    }
}
