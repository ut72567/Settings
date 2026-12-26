package com.shivansh.settings.core.capabilities

import com.shivansh.settings.core.model.CapabilityId
import com.shivansh.settings.core.model.CapabilityState
import com.shivansh.settings.core.model.SpecialPermission
import com.shivansh.settings.core.permissions.PermissionChecker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CapabilityEngineTest {

    private class FakePermissionChecker(
        private val sdk: Int = 34,
        private val grantedPermissions: Set<String> = emptySet(),
        private val grantedSpecial: Set<SpecialPermission> = emptySet(),
        private val hardware: Set<String> = setOf(
            "android.hardware.wifi",
            "android.hardware.bluetooth",
            "android.hardware.telephony",
        ),
        private val privileged: Boolean = false,
    ) : PermissionChecker {
        override fun hasPermission(permission: String): Boolean = permission in grantedPermissions
        override fun hasSpecialPermission(specialPermission: SpecialPermission): Boolean =
            specialPermission in grantedSpecial
        override fun hasHardwareFeature(feature: String): Boolean = feature in hardware
        override fun isSystemPrivilegedApp(): Boolean = privileged
        override fun currentSdkInt(): Int = sdk
    }

    @Test
    fun `every CapabilityId is registered`() {
        val registered = CapabilityRegistry.descriptors.keys
        assertEquals(CapabilityId.entries.toSet(), registered)
    }

    @Test
    fun `wifi toggle requires privileged access in standalone mode`() {
        val engine = CapabilityEngine(FakePermissionChecker(privileged = false))
        val status = engine.evaluate(CapabilityId.WIFI_TOGGLE)
        assertEquals(CapabilityState.PRIVILEGED_REQUIRED, status.state)
    }

    @Test
    fun `wifi toggle is available when privileged and change wifi permission granted`() {
        val engine = CapabilityEngine(
            FakePermissionChecker(
                privileged = true,
                grantedPermissions = setOf("android.permission.CHANGE_WIFI_STATE"),
            ),
        )
        val status = engine.evaluate(CapabilityId.WIFI_TOGGLE)
        assertEquals(CapabilityState.AVAILABLE, status.state)
    }

    @Test
    fun `brightness requires WRITE_SETTINGS special permission`() {
        val withoutPerm = CapabilityEngine(FakePermissionChecker())
        assertEquals(
            CapabilityState.PERMISSION_REQUIRED,
            withoutPerm.evaluate(CapabilityId.BRIGHTNESS_CONTROL).state,
        )

        val withPerm = CapabilityEngine(
            FakePermissionChecker(grantedSpecial = setOf(SpecialPermission.WRITE_SETTINGS)),
        )
        assertEquals(
            CapabilityState.AVAILABLE,
            withPerm.evaluate(CapabilityId.BRIGHTNESS_CONTROL).state,
        )
    }

    @Test
    fun `notification history is unsupported on Android 10 API 29`() {
        val engine = CapabilityEngine(
            FakePermissionChecker(
                sdk = 29,
                grantedSpecial = setOf(SpecialPermission.NOTIFICATION_LISTENER),
            ),
        )
        val status = engine.evaluate(CapabilityId.NOTIFICATION_HISTORY)
        assertEquals(CapabilityState.UNSUPPORTED, status.state)
        assertTrue(status.reason.contains("30"))
    }

    @Test
    fun `missing hardware produces UNSUPPORTED state`() {
        val engine = CapabilityEngine(
            FakePermissionChecker(hardware = emptySet()),
        )
        assertEquals(
            CapabilityState.UNSUPPORTED,
            engine.evaluate(CapabilityId.BLUETOOTH_STATE).state,
        )
    }
}
