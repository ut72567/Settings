package com.shivansh.settings

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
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
    fun homeScreen_rendersCoreSections_inDarkTheme() {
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
        composeRule.onNodeWithTag("settings_lazy_list").performScrollToNode(hasText("Sound & Haptics"))
        composeRule.onNodeWithText("Sound & Haptics").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_lazy_list").performScrollToNode(hasText("General"))
        composeRule.onNodeWithText("General").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_lazy_list").performScrollToNode(hasText("About Device"))
        composeRule.onNodeWithText("About Device").assertIsDisplayed()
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
        composeRule.onNodeWithTag("settings_search_input").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_search_input").performTextInput("Dark mode")

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Dark Mode & Theme").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Dark Mode & Theme").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Display & Appearance").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Display & Appearance").assertIsDisplayed()
    }

    @Test
    fun sevenConsecutiveTapsOnModelNumber_opensIdentityAndSavesProfile() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val container = AppContainer(app)
        runBlocking { container.preferencesRepository.resetIdentityProfile() }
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
        composeRule.onNodeWithTag("settings_lazy_list").performScrollToNode(hasText("General"))
        composeRule.onNodeWithText("General").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("About").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("About").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Model Number").fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithText("Device Presentation").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("settings_lazy_list").performScrollToNode(hasText("Model Number"))

        val modelRow = composeRule.onNodeWithTag("model_number_row")
        repeat(7) {
            modelRow.performClick()
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Identity Presentation").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("iPhone 16 Pro").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_lazy_list").performScrollToNode(hasText("256 GB"))
        composeRule.onNodeWithText("256 GB").performClick()
        composeRule.onNodeWithTag("settings_lazy_list")
            .performScrollToNode(hasText("Save Profile & Close Settings"))
        composeRule.onNodeWithText("Save Profile & Close Settings").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) { closeTriggered }
        assertTrue(closeTriggered)

        val saved = runBlocking { container.preferencesRepository.identityProfile.first() }
        assertTrue(saved.enabled)
        assertEquals("iPhone 16 Pro", saved.modelDisplayName)
        assertEquals("256 GB", saved.storageLabel)
    }
}
