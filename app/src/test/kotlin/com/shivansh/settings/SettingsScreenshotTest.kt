package com.shivansh.settings

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.shivansh.settings.core.designsystem.SettingsTheme
import com.shivansh.settings.core.model.ThemeModeOption
import java.io.File
import java.io.FileOutputStream
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w412dp-h915dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SettingsScreenshotTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun appContainer(): AppContainer {
        return ApplicationProvider.getApplicationContext<SettingsApplication>().container
    }

    private fun saveScreenshot(name: String) {
        composeRule.waitForIdle()
        ShadowLooper.idleMainLooper()
        val rootView = composeRule.activity.findViewById<View>(android.R.id.content)
        val width = rootView.width.coerceAtLeast(1)
        val height = rootView.height.coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        composeRule.runOnUiThread {
            rootView.draw(canvas)
        }
        val outDir = File("build/reports/screenshots")
        outDir.mkdirs()
        val file = File(outDir, "$name.png")
        FileOutputStream(file).use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        }
        bitmap.recycle()
        assertTrue("Expected screenshot $file to be non-empty", file.exists() && file.length() > 0L)
    }

    @Test
    fun captureHomeGeneralAboutAndDisplayScreenshots() {
        val container = appContainer()
        composeRule.setContent {
            SettingsTheme(themeMode = ThemeModeOption.DARK, useDynamicColor = false) {
                SettingsNavHost(container = container, onSaveAndCloseApp = {})
            }
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithText("Settings").fetchSemanticsNodes().isNotEmpty()
        }
        saveScreenshot("01_home_dark")

        // General
        composeRule.onNodeWithTag("settings_lazy_list").performScrollToNode(hasText("General"))
        composeRule.onNodeWithText("General").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithText("About").fetchSemanticsNodes().isNotEmpty()
        }
        saveScreenshot("02_general_dark")

        // About Device
        composeRule.onNodeWithText("About").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithText("Model Number").fetchSemanticsNodes().isNotEmpty()
        }
        saveScreenshot("03_about_dark")
    }

    @Test
    fun captureHomeLightAndDisplayDarkScreenshots() {
        val container = appContainer()
        composeRule.setContent {
            SettingsTheme(themeMode = ThemeModeOption.LIGHT, useDynamicColor = false) {
                SettingsNavHost(container = container, onSaveAndCloseApp = {})
            }
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithText("Settings").fetchSemanticsNodes().isNotEmpty()
        }
        saveScreenshot("04_home_light")

        // Display & Appearance
        composeRule.onNodeWithTag("settings_lazy_list").performScrollToNode(hasText("Display & Appearance"))
        composeRule.onNodeWithText("Display & Appearance").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            ShadowLooper.idleMainLooper()
            composeRule.onAllNodesWithText("Dynamic Color").fetchSemanticsNodes().isNotEmpty()
        }
        saveScreenshot("05_display_light")
    }
}
