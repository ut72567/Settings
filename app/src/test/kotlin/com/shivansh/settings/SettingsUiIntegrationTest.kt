package com.shivansh.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.shivansh.settings.core.designsystem.SettingsTheme
import com.shivansh.settings.core.model.ThemeModeOption
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w412dp-h915dp-xxhdpi")
class SettingsUiIntegrationTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun appContainer(): AppContainer {
        return ApplicationProvider.getApplicationContext<SettingsApplication>().container
    }

    @Test
    fun homeScreen_rendersCoreSections_inDarkTheme() {
        val container = appContainer()

        composeRule.setContent {
            SettingsTheme(themeMode = ThemeModeOption.DARK, useDynamicColor = false) {
                SettingsNavHost(container = container, onSaveAndCloseApp = {})
            }
        }

        composeRule.onNodeWithText("Settings").assertIsDisplayed()
        composeRule.onNodeWithText("Connectivity").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_lazy_list").performScrollToNode(hasText("Display & Appearance"))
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
        val container = appContainer()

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
        val container = appContainer()
        runBlocking { container.preferencesRepository.resetIdentityProfile() }
        val closeTriggered = AtomicBoolean(false)

        composeRule.setContent {
            SettingsTheme(themeMode = ThemeModeOption.LIGHT, useDynamicColor = false) {
                SettingsNavHost(
                    container = container,
                    onSaveAndCloseApp = { closeTriggered.set(true) },
                )
            }
        }

        // Settings -> General -> About -> Model Number
        composeRule.onNodeWithTag("settings_lazy_list").performScrollToNode(hasText("General"))
        composeRule.onNodeWithText("General").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithText("About").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("About").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithText("Model Number").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("settings_lazy_list").performScrollToNode(hasText("Model Number"))

        val modelRow = composeRule.onNodeWithTag("model_number_row")
        repeat(7) {
            modelRow.performClick()
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithText("Identity Presentation").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onAllNodesWithText("iPhone 16 Pro").onFirst().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_lazy_list").performScrollToNode(hasText("256 GB"))
        composeRule.onNodeWithText("256 GB").performClick()
        composeRule.onNodeWithTag("settings_lazy_list")
            .performScrollToNode(hasText("Save Profile & Close Settings"))
        composeRule.onNodeWithText("Save Profile & Close Settings").performClick()

        val deadline = System.currentTimeMillis() + 5_000
        while (!closeTriggered.get() && System.currentTimeMillis() < deadline) {
            ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()
            Thread.sleep(25)
        }
        if (!closeTriggered.get()) {
            val savedNow = runBlocking { container.preferencesRepository.identityProfile.first() }
            val saveVisible = composeRule
                .onAllNodesWithText("Save Profile & Close Settings")
                .fetchSemanticsNodes()
                .size
            throw AssertionError(
                "closeTriggered remained false after 5s; saveButtonNodes=$saveVisible, savedProfile=$savedNow",
            )
        }
        assertTrue(closeTriggered.get())

        val saved = runBlocking { container.preferencesRepository.identityProfile.first() }
        assertTrue(saved.enabled)
        assertEquals("iPhone 16 Pro", saved.modelDisplayName)
        assertEquals("256 GB", saved.storageLabel)
    }
}
