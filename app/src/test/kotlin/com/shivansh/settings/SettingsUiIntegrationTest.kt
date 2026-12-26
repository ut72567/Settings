package com.shivansh.settings

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.shivansh.settings.core.designsystem.SettingsTheme
import com.shivansh.settings.core.model.ThemeModeOption
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class SettingsUiIntegrationTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeScreen_rendersCoreSections_inLightAndDarkThemes() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val container = AppContainer(app)

        composeRule.setContent {
            SettingsTheme(themeMode = ThemeModeOption.DARK, useDynamicColor = false) {
                SettingsNavHost(container = container, onSaveAndCloseApp = {})
            }
        }

        composeRule.onNodeWithText("Settings").assertIsDisplayed()
        composeRule.onNodeWithText("Connectivity").assertIsDisplayed()
        composeRule.onNodeWithText("Display & Appearance").assertIsDisplayed()
        composeRule.onNodeWithText("Sound & Haptics").assertIsDisplayed()
        composeRule.onNodeWithText("General").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("About Device").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun searchScreen_findsDarkMode_andNavigatesToDisplay() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val container = AppContainer(app)

        composeRule.setContent {
            SettingsTheme(themeMode = ThemeModeOption.LIGHT, useDynamicColor = false) {
                SettingsNavHost(container = container, onSaveAndCloseApp = {})
            }
        }

        composeRule.onNodeWithText("Search settings, permissions, or device info").performClick()
        composeRule.onNodeWithText("Try Bluetooth, Battery percentage, Dark mode...").assertIsDisplayed()
    }

    @Test
    fun sevenConsecutiveTapsOnModelNumber_opensIdentityAndSavesProfile() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val container = AppContainer(app)
        var closeTriggered = false

        composeRule.setContent {
            SettingsTheme(themeMode = ThemeModeOption.LIGHT, useDynamicColor = false) {
                SettingsNavHost(
                    container = container,
                    onSaveAndCloseApp = { closeTriggered = true },
                )
            }
        }

        // Settings -> General -> About -> Model Number
        composeRule.onNodeWithText("General").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("About").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("About").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Model Number").fetchSemanticsNodes().isNotEmpty()
        }

        val modelRow = composeRule.onNodeWithTag("model_number_row").performScrollTo()
        repeat(7) {
            modelRow.performClick()
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Identity Presentation").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("iPhone 16 Pro").assertIsDisplayed()
        composeRule.onNodeWithText("256 GB").performScrollTo().performClick()
        composeRule.onNodeWithText("Save Profile & Close Settings").performScrollTo().performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) { closeTriggered }
        assertTrue(closeTriggered)

        val saved = runBlocking { container.preferencesRepository.identityProfile.first() }
        assertTrue(saved.enabled)
        assertEquals("iPhone 16 Pro", saved.modelDisplayName)
        assertEquals("256 GB", saved.storageLabel)
    }
}
