package com.shivansh.settings.core.capabilities

import com.shivansh.settings.core.model.CapabilityDescriptor
import com.shivansh.settings.core.model.CapabilityId
import com.shivansh.settings.core.model.CapabilityState
import com.shivansh.settings.core.model.CapabilityStatus
import com.shivansh.settings.core.model.SpecialPermission
import com.shivansh.settings.core.permissions.PermissionChecker

class CapabilityEngine(
    private val permissionChecker: PermissionChecker,
) {
    fun evaluate(id: CapabilityId): CapabilityStatus {
        val sdk = permissionChecker.currentSdkInt()
        val descriptor = CapabilityRegistry.descriptorsForSdk(sdk)[id]
            ?: error("Unregistered capability: $id")
        return evaluateDescriptor(descriptor)
    }

    fun evaluateAll(): Map<CapabilityId, CapabilityStatus> {
        val sdk = permissionChecker.currentSdkInt()
        return CapabilityRegistry.descriptorsForSdk(sdk)
            .mapValues { (_, descriptor) -> evaluateDescriptor(descriptor) }
    }

    fun evaluateDescriptor(descriptor: CapabilityDescriptor): CapabilityStatus {
        val sdk = permissionChecker.currentSdkInt()

        if (sdk < descriptor.minSdk) {
            return CapabilityStatus(
                descriptor = descriptor,
                state = CapabilityState.UNSUPPORTED,
                reason = "Requires Android API ${descriptor.minSdk} or higher (current API $sdk).",
            )
        }

        val missingHardware = descriptor.requiredHardware.firstOrNull {
            !permissionChecker.hasHardwareFeature(it)
        }
        if (missingHardware != null) {
            return CapabilityStatus(
                descriptor = descriptor,
                state = CapabilityState.UNSUPPORTED,
                reason = "Required hardware feature is absent ($missingHardware).",
            )
        }

        if (descriptor.requiresSystemPrivilege && !permissionChecker.isSystemPrivilegedApp()) {
            return CapabilityStatus(
                descriptor = descriptor,
                state = CapabilityState.PRIVILEGED_REQUIRED,
                reason = "Direct control requires privileged AOSP system integration.",
                actionHint = "Install as /system/priv-app with platform signature, or use system Settings.",
            )
        }

        val special = descriptor.requiredSpecialPermission
        if (special != null && !permissionChecker.hasSpecialPermission(special)) {
            return CapabilityStatus(
                descriptor = descriptor,
                state = CapabilityState.PERMISSION_REQUIRED,
                reason = specialPermissionReason(special),
                actionHint = "Grant ${specialPermissionTitle(special)}",
            )
        }

        val missingPerm = descriptor.requiredPermissions.firstOrNull {
            !permissionChecker.hasPermission(it)
        }
        if (missingPerm != null) {
            return CapabilityStatus(
                descriptor = descriptor,
                state = CapabilityState.PERMISSION_REQUIRED,
                reason = "Missing runtime permission: ${missingPerm.substringAfterLast('.')}",
                actionHint = "Grant permission",
            )
        }

        return CapabilityStatus(
            descriptor = descriptor,
            state = CapabilityState.AVAILABLE,
            reason = "Available on this device.",
        )
    }

    private fun specialPermissionReason(special: SpecialPermission): String = when (special) {
        SpecialPermission.WRITE_SETTINGS ->
            "Requires Modify System Settings access to change this value directly."
        SpecialPermission.PACKAGE_USAGE_STATS ->
            "Requires Usage Access permission to read app storage and battery usage."
        SpecialPermission.NOTIFICATION_POLICY_ACCESS ->
            "Requires Do Not Disturb access to modify interruption rules."
        SpecialPermission.NOTIFICATION_LISTENER ->
            "Requires Notification Access permission."
        SpecialPermission.MANAGE_EXTERNAL_STORAGE ->
            "Requires All Files Access permission for deeper storage inspection."
    }

    private fun specialPermissionTitle(special: SpecialPermission): String = when (special) {
        SpecialPermission.WRITE_SETTINGS -> "Modify System Settings"
        SpecialPermission.PACKAGE_USAGE_STATS -> "Usage Access"
        SpecialPermission.NOTIFICATION_POLICY_ACCESS -> "Do Not Disturb Access"
        SpecialPermission.NOTIFICATION_LISTENER -> "Notification Access"
        SpecialPermission.MANAGE_EXTERNAL_STORAGE -> "All Files Access"
    }
}
