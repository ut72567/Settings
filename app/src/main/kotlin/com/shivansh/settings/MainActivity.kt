package com.shivansh.settings

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.shivansh.settings.core.designsystem.SettingsTheme
import com.shivansh.settings.core.model.SettingsCategory
import com.shivansh.settings.core.model.ThemeModeOption
import com.shivansh.settings.feature.about.AboutScreen
import com.shivansh.settings.feature.about.AboutViewModel
import com.shivansh.settings.feature.accessibility.AccessibilityScreen
import com.shivansh.settings.feature.accessibility.AccessibilityViewModel
import com.shivansh.settings.feature.applications.ApplicationsScreen
import com.shivansh.settings.feature.applications.ApplicationsViewModel
import com.shivansh.settings.feature.battery.BatteryScreen
import com.shivansh.settings.feature.battery.BatteryViewModel
import com.shivansh.settings.feature.connectivity.ConnectivityScreen
import com.shivansh.settings.feature.connectivity.ConnectivityViewModel
import com.shivansh.settings.feature.display.DisplayScreen
import com.shivansh.settings.feature.display.DisplayViewModel
import com.shivansh.settings.feature.general.DeveloperOptionsScreen
import com.shivansh.settings.feature.general.GeneralScreen
import com.shivansh.settings.feature.general.GeneralViewModel
import com.shivansh.settings.feature.home.HomeScreen
import com.shivansh.settings.feature.home.HomeViewModel
import com.shivansh.settings.feature.identity.IdentityCustomizationScreen
import com.shivansh.settings.feature.identity.IdentityViewModel
import com.shivansh.settings.feature.notifications.NotificationsScreen
import com.shivansh.settings.feature.notifications.NotificationsViewModel
import com.shivansh.settings.feature.privacy.PrivacyScreen
import com.shivansh.settings.feature.privacy.PrivacyViewModel
import com.shivansh.settings.feature.search.SearchScreen
import com.shivansh.settings.feature.search.SearchViewModel
import com.shivansh.settings.feature.security.SecurityScreen
import com.shivansh.settings.feature.security.SecurityViewModel
import com.shivansh.settings.feature.sound.SoundScreen
import com.shivansh.settings.feature.sound.SoundViewModel
import com.shivansh.settings.feature.storage.StorageScreen
import com.shivansh.settings.feature.storage.StorageViewModel

object Routes {
    const val HOME = "home"
    const val SEARCH = "search"
}

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as SettingsApplication).container
        setContent {
            val themeMode by container.preferencesRepository.themeMode
                .collectAsStateWithLifecycle(initialValue = ThemeModeOption.SYSTEM)
            val useDynamicColor by container.preferencesRepository.useDynamicColor
                .collectAsStateWithLifecycle(initialValue = true)

            SettingsTheme(
                themeMode = themeMode,
                useDynamicColor = useDynamicColor,
            ) {
                SettingsNavHost(
                    container = container,
                    onSaveAndCloseApp = { finishAffinity() },
                )
            }
        }
    }
}

@Composable
fun SettingsNavHost(
    container: AppContainer,
    onSaveAndCloseApp: () -> Unit,
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        enterTransition = {
            slideInHorizontally(
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
                initialOffsetX = { fullWidth -> fullWidth },
            ) + fadeIn(animationSpec = tween(durationMillis = 220))
        },
        exitTransition = {
            slideOutHorizontally(
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
                targetOffsetX = { fullWidth -> -(fullWidth / 4) },
            ) + fadeOut(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing))
        },
        popEnterTransition = {
            slideInHorizontally(
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                initialOffsetX = { fullWidth -> -(fullWidth / 4) },
            ) + fadeIn(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing))
        },
        popExitTransition = {
            slideOutHorizontally(
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                targetOffsetX = { fullWidth -> fullWidth },
            ) + fadeOut(animationSpec = tween(durationMillis = 200))
        },
    ) {
        composable(Routes.HOME) {
            val vm: HomeViewModel = viewModel(
                factory = HomeViewModel.Factory(
                    container.deviceInfoRepository,
                    container.connectivityRepository,
                    container.displayRepository,
                    container.batteryRepository,
                    container.storageRepository,
                ),
            )
            HomeScreen(
                viewModel = vm,
                onSearchClick = { navController.navigate(Routes.SEARCH) },
                onCategoryClick = { category -> navController.navigate(category.route) },
            )
        }

        composable(Routes.SEARCH) {
            val vm: SearchViewModel = viewModel(
                factory = SearchViewModel.Factory(container.searchSettingsUseCase),
            )
            SearchScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onNavigateRoute = { route -> navController.navigate(route) },
            )
        }

        composable(SettingsCategory.CONNECTIVITY.route) {
            val vm: ConnectivityViewModel = viewModel(
                factory = ConnectivityViewModel.Factory(
                    container.connectivityRepository,
                    container.capabilityEngine,
                ),
            )
            ConnectivityScreen(viewModel = vm, onBack = { navController.popBackStack() })
        }

        composable(SettingsCategory.DISPLAY.route) {
            val vm: DisplayViewModel = viewModel(
                factory = DisplayViewModel.Factory(
                    container.displayRepository,
                    container.preferencesRepository,
                    container.capabilityEngine,
                ),
            )
            DisplayScreen(viewModel = vm, onBack = { navController.popBackStack() })
        }

        composable(SettingsCategory.SOUND.route) {
            val vm: SoundViewModel = viewModel(
                factory = SoundViewModel.Factory(
                    container.soundRepository,
                    container.capabilityEngine,
                ),
            )
            SoundScreen(viewModel = vm, onBack = { navController.popBackStack() })
        }

        composable(SettingsCategory.NOTIFICATIONS.route) {
            val vm: NotificationsViewModel = viewModel(
                factory = NotificationsViewModel.Factory(
                    container.notificationRepository,
                    container.capabilityEngine,
                ),
            )
            NotificationsScreen(viewModel = vm, onBack = { navController.popBackStack() })
        }

        composable(SettingsCategory.PRIVACY.route) {
            val vm: PrivacyViewModel = viewModel(
                factory = PrivacyViewModel.Factory(container.privacySecurityRepository),
            )
            PrivacyScreen(viewModel = vm, onBack = { navController.popBackStack() })
        }

        composable(SettingsCategory.SECURITY.route) {
            val vm: SecurityViewModel = viewModel(
                factory = SecurityViewModel.Factory(container.privacySecurityRepository),
            )
            SecurityScreen(viewModel = vm, onBack = { navController.popBackStack() })
        }

        composable(SettingsCategory.BATTERY.route) {
            val vm: BatteryViewModel = viewModel(
                factory = BatteryViewModel.Factory(
                    container.batteryRepository,
                    container.capabilityEngine,
                ),
            )
            BatteryScreen(viewModel = vm, onBack = { navController.popBackStack() })
        }

        composable(SettingsCategory.STORAGE.route) {
            val vm: StorageViewModel = viewModel(
                factory = StorageViewModel.Factory(
                    container.storageRepository,
                    container.capabilityEngine,
                ),
            )
            StorageScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onOpenApplications = { navController.navigate(SettingsCategory.APPLICATIONS.route) },
            )
        }

        composable(SettingsCategory.APPLICATIONS.route) {
            val vm: ApplicationsViewModel = viewModel(
                factory = ApplicationsViewModel.Factory(
                    container.applicationsRepository,
                    container.capabilityEngine,
                ),
            )
            ApplicationsScreen(viewModel = vm, onBack = { navController.popBackStack() })
        }

        composable(SettingsCategory.ACCESSIBILITY.route) {
            val vm: AccessibilityViewModel = viewModel(
                factory = AccessibilityViewModel.Factory(container.accessibilityRepository),
            )
            AccessibilityScreen(viewModel = vm, onBack = { navController.popBackStack() })
        }

        composable(SettingsCategory.GENERAL.route) {
            val vm: GeneralViewModel = viewModel(
                factory = GeneralViewModel.Factory(container.generalRepository),
            )
            GeneralScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onOpenAbout = { navController.navigate(SettingsCategory.ABOUT.route) },
                onOpenDeveloper = { navController.navigate(SettingsCategory.DEVELOPER.route) },
            )
        }

        composable(SettingsCategory.DEVELOPER.route) {
            val vm: GeneralViewModel = viewModel(
                factory = GeneralViewModel.Factory(container.generalRepository),
            )
            DeveloperOptionsScreen(viewModel = vm, onBack = { navController.popBackStack() })
        }

        composable(SettingsCategory.ABOUT.route) {
            val vm: AboutViewModel = viewModel(
                factory = AboutViewModel.Factory(
                    container.deviceInfoRepository,
                    container.preferencesRepository,
                ),
            )
            AboutScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onOpenIdentityCustomization = {
                    navController.navigate(SettingsCategory.IDENTITY.route)
                },
            )
        }

        composable(SettingsCategory.IDENTITY.route) {
            val vm: IdentityViewModel = viewModel(
                factory = IdentityViewModel.Factory(container.manageIdentityProfileUseCase),
            )
            IdentityCustomizationScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onSaveAndCloseApp = onSaveAndCloseApp,
            )
        }
    }
}
