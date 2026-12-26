package com.shivansh.settings

import android.app.Application
import androidx.room.Room
import com.shivansh.settings.core.capabilities.CapabilityEngine
import com.shivansh.settings.core.common.BuildFlavorInfo
import com.shivansh.settings.core.common.DefaultDispatcherProvider
import com.shivansh.settings.core.common.DispatcherProvider
import com.shivansh.settings.core.data.local.DataStorePreferencesRepository
import com.shivansh.settings.core.data.local.PreferencesRepository
import com.shivansh.settings.core.data.local.SettingsDatabase
import com.shivansh.settings.core.data.repository.AccessibilityRepository
import com.shivansh.settings.core.data.repository.ApplicationsRepository
import com.shivansh.settings.core.data.repository.BatteryRepository
import com.shivansh.settings.core.data.repository.ConnectivityRepository
import com.shivansh.settings.core.data.repository.DeviceInfoRepository
import com.shivansh.settings.core.data.repository.DisplayRepository
import com.shivansh.settings.core.data.repository.GeneralRepository
import com.shivansh.settings.core.data.repository.NotificationRepository
import com.shivansh.settings.core.data.repository.PrivacySecurityRepository
import com.shivansh.settings.core.data.repository.SoundRepository
import com.shivansh.settings.core.data.repository.StorageRepository
import com.shivansh.settings.core.domain.ManageIdentityProfileUseCase
import com.shivansh.settings.core.domain.SearchSettingsUseCase
import com.shivansh.settings.core.model.PermissionChecker
import com.shivansh.settings.core.permissions.AndroidPermissionChecker

class AppContainer(application: Application) {
    private val context = application.applicationContext

    val buildFlavorInfo = BuildFlavorInfo(
        isPrivilegedVariant = BuildConfig.IS_PRIVILEGED_VARIANT,
        versionName = BuildConfig.VERSION_NAME,
        versionCode = BuildConfig.VERSION_CODE,
    )

    val dispatchers: DispatcherProvider = DefaultDispatcherProvider()
    val permissionChecker: PermissionChecker = AndroidPermissionChecker(context)
    val capabilityEngine = CapabilityEngine(permissionChecker)

    val database: SettingsDatabase = Room.databaseBuilder(
        context,
        SettingsDatabase::class.java,
        "settings_db",
    ).build()

    val preferencesRepository: PreferencesRepository = DataStorePreferencesRepository(context)

    val connectivityRepository = ConnectivityRepository(context, permissionChecker, dispatchers)
    val displayRepository =
        DisplayRepository(context, permissionChecker, preferencesRepository, dispatchers)
    val soundRepository = SoundRepository(context, permissionChecker, dispatchers)
    val notificationRepository = NotificationRepository(
        context,
        permissionChecker,
        database.settingsDao(),
        dispatchers,
    )
    val privacySecurityRepository =
        PrivacySecurityRepository(context, permissionChecker, dispatchers)
    val batteryRepository = BatteryRepository(context, permissionChecker, dispatchers)
    val storageRepository = StorageRepository(context, permissionChecker, dispatchers)
    val applicationsRepository = ApplicationsRepository(context, permissionChecker, dispatchers)
    val accessibilityRepository = AccessibilityRepository(context, dispatchers)
    val generalRepository = GeneralRepository(context, dispatchers)
    val deviceInfoRepository = DeviceInfoRepository(context, preferencesRepository, dispatchers)

    val searchSettingsUseCase = SearchSettingsUseCase(capabilityEngine, database.settingsDao())
    val manageIdentityProfileUseCase = ManageIdentityProfileUseCase(preferencesRepository)
}

class SettingsApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
