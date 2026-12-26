package com.shivansh.settings.feature.identity

import com.shivansh.settings.core.data.local.ModelCatalog
import com.shivansh.settings.core.data.local.PreferencesRepository
import com.shivansh.settings.core.domain.ManageIdentityProfileUseCase
import com.shivansh.settings.core.model.IdentityProfile
import com.shivansh.settings.core.model.ThemeModeOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class IdentityViewModelTest {

    private class FakePreferencesRepository : PreferencesRepository {
        private val theme = MutableStateFlow(ThemeModeOption.SYSTEM)
        private val dynamic = MutableStateFlow(true)
        private val profile = MutableStateFlow(IdentityProfile())

        override val themeMode: Flow<ThemeModeOption> = theme
        override val useDynamicColor: Flow<Boolean> = dynamic
        override val identityProfile: Flow<IdentityProfile> = profile

        override suspend fun setThemeMode(mode: ThemeModeOption) {
            theme.value = mode
        }

        override suspend fun setUseDynamicColor(enabled: Boolean) {
            dynamic.value = enabled
        }

        override suspend fun saveIdentityProfile(profile: IdentityProfile) {
            this.profile.value = profile.copy(enabled = true)
        }

        override suspend fun resetIdentityProfile() {
            this.profile.value = IdentityProfile(enabled = false)
        }

        fun currentProfile(): IdentityProfile = profile.value
    }

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `selecting model constrains storage options to verified variants`() = runTest {
        val repo = FakePreferencesRepository()
        val vm = IdentityViewModel(ManageIdentityProfileUseCase(repo))

        val proMax = ModelCatalog.findById("iphone_16_pro_max")!!
        vm.selectModel(proMax)
        assertFalse(proMax.storageOptions.contains("128 GB"))
        assertEquals("256 GB", vm.editorState.value.selectedStorage)

        // Attempting invalid storage for selected model is ignored
        vm.selectStorage("128 GB")
        assertEquals("256 GB", vm.editorState.value.selectedStorage)

        vm.selectStorage("512 GB")
        assertEquals("512 GB", vm.editorState.value.selectedStorage)
    }

    @Test
    fun `save persists profile and triggers close callback while reset restores default`() = runTest {
        val repo = FakePreferencesRepository()
        val vm = IdentityViewModel(ManageIdentityProfileUseCase(repo))

        val iphone16Pro = ModelCatalog.findById("iphone_16_pro")!!
        vm.selectModel(iphone16Pro)
        vm.selectStorage("256 GB")
        vm.updateOsLabel("iOS 27")

        var closed = false
        vm.saveAndFinish { closed = true }

        assertTrue(closed)
        assertTrue(repo.currentProfile().enabled)
        assertEquals("iPhone 16 Pro", repo.currentProfile().modelDisplayName)
        assertEquals("256 GB", repo.currentProfile().storageLabel)
        assertEquals("iOS 27", repo.currentProfile().osDisplayLabel)

        var resetCalled = false
        vm.resetProfile { resetCalled = true }
        assertTrue(resetCalled)
        assertFalse(repo.currentProfile().enabled)
    }
}
