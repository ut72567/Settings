package com.shivansh.settings.core.data

import com.shivansh.settings.core.data.local.ModelCatalog
import com.shivansh.settings.core.data.repository.DeviceInfoRepository
import com.shivansh.settings.core.data.search.SettingsSearchRegistry
import com.shivansh.settings.core.model.DeviceHardwareInfo
import com.shivansh.settings.core.model.IdentityProfile
import com.shivansh.settings.core.model.SettingsCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsDataTests {

    @Test
    fun `search finds Bluetooth settings`() {
        val results = SettingsSearchRegistry.search("Bluetooth")
        assertTrue(results.isNotEmpty())
        assertEquals(SettingsCategory.CONNECTIVITY, results.first().category)
        assertEquals("bluetooth", results.first().id)
    }

    @Test
    fun `search finds Battery percentage via alias and keyword`() {
        val results = SettingsSearchRegistry.search("Battery percentage")
        assertTrue(results.isNotEmpty())
        assertEquals(SettingsCategory.BATTERY, results.first().category)
    }

    @Test
    fun `search finds Dark mode`() {
        val results = SettingsSearchRegistry.search("Dark mode")
        assertTrue(results.isNotEmpty())
        assertEquals(SettingsCategory.DISPLAY, results.first().category)
        assertEquals("dark_mode", results.first().id)
    }

    @Test
    fun `custom identity profile overrides presentation without altering real hardware`() {
        val real = DeviceHardwareInfo(
            manufacturer = "Google",
            brand = "google",
            model = "Pixel 8",
            deviceName = "Pixel 8",
            board = "shiba",
            hardware = "shiba",
            androidVersion = "15",
            sdkInt = 35,
            buildNumber = "AP3A.241005.015",
            securityPatch = "2024-10-05",
            kernelVersion = "5.15.148",
            cpuArchitecture = "arm64-v8a",
            processorInfo = "Tensor G3",
            totalRamBytes = 8_000_000_000L,
            availableRamBytes = 4_000_000_000L,
            totalStorageBytes = 128_000_000_000L,
            freeStorageBytes = 64_000_000_000L,
            displayResolution = "1080 × 2400",
            displayRefreshRateHz = 120f,
            batteryLevelPercent = 82,
            batteryHealthLabel = "Good",
        )

        val custom = IdentityProfile(
            enabled = true,
            modelId = "iphone_16_pro",
            deviceName = "Shivansh's Phone",
            modelDisplayName = "iPhone 16 Pro",
            modelNumberLabel = "A3083",
            storageLabel = "256 GB",
            osDisplayLabel = "iOS 27",
            softwareVersionLabel = "27.0",
        )

        val presentation = DeviceInfoRepository.resolvePresentation(real, custom)
        assertTrue(presentation.isCustomProfileActive)
        assertEquals("iPhone 16 Pro", presentation.displayModelName)
        assertEquals("256 GB", presentation.displayStorageLabel)
        assertEquals("iOS 27", presentation.displayOsLabel)
        assertEquals("A3083", presentation.displayModelNumber)
        // Real hardware info must remain completely unchanged
        assertEquals("Pixel 8", presentation.realHardwareInfo.model)
        assertEquals("Google", presentation.realHardwareInfo.manufacturer)
        assertEquals(35, presentation.realHardwareInfo.sdkInt)

        // Reset restores real presentation
        val reset = DeviceInfoRepository.resolvePresentation(real, IdentityProfile())
        assertFalse(reset.isCustomProfileActive)
        assertEquals("Google Pixel 8", reset.displayModelName)
        assertEquals("Pixel 8", reset.displayModelNumber)
        assertEquals("Android 15", reset.displayOsLabel)
    }

    @Test
    fun `model catalog entries have valid storage variants`() {
        val iphone16Pro = ModelCatalog.findById("iphone_16_pro")!!
        assertEquals(listOf("128 GB", "256 GB", "512 GB", "1 TB"), iphone16Pro.storageOptions)
        ModelCatalog.models.forEach { spec ->
            assertTrue(spec.storageOptions.isNotEmpty())
            assertTrue(spec.displayName.isNotBlank())
        }
    }
}
