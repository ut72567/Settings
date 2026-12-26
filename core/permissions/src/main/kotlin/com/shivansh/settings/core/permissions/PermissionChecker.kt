package com.shivansh.settings.core.permissions

import com.shivansh.settings.core.model.SpecialPermission

interface PermissionChecker {
    fun hasPermission(permission: String): Boolean
    fun hasSpecialPermission(specialPermission: SpecialPermission): Boolean
    fun hasHardwareFeature(feature: String): Boolean
    fun isSystemPrivilegedApp(): Boolean
    fun currentSdkInt(): Int
}
