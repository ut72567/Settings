package com.shivansh.settings.core.common

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

sealed interface ActionResult {
    data object Success : ActionResult
    data class Error(val message: String) : ActionResult
}

object SystemIntentLauncher {
    fun launchAction(
        context: Context,
        action: String,
        packageUri: Boolean = false,
        extras: (Intent.() -> Unit)? = null,
    ): ActionResult {
        val intent = Intent(action).apply {
            if (packageUri) {
                data = Uri.fromParts("package", context.packageName, null)
            }
            if (context !is Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            extras?.invoke(this)
        }
        return launchIntent(context, intent)
    }

    fun launchIntent(context: Context, intent: Intent): ActionResult {
        return try {
            if (context !is Activity) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            ActionResult.Success
        } catch (_: ActivityNotFoundException) {
            ActionResult.Error("This screen is not supported on your device.")
        } catch (e: SecurityException) {
            ActionResult.Error(e.message ?: "System permission denied for this action.")
        } catch (e: Exception) {
            ActionResult.Error(e.message ?: "Unable to open requested system screen.")
        }
    }

    fun openAppSystemSettings(context: Context, targetPackage: String): ActionResult {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", targetPackage, null)
        }
        return launchIntent(context, intent)
    }

    fun openWriteSettingsScreen(context: Context): ActionResult {
        return launchAction(context, Settings.ACTION_MANAGE_WRITE_SETTINGS, packageUri = true)
    }

    fun openUsageAccessSettings(context: Context): ActionResult {
        return launchAction(context, Settings.ACTION_USAGE_ACCESS_SETTINGS)
    }

    fun openNotificationPolicyAccessSettings(context: Context): ActionResult {
        return launchAction(context, Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
    }
}
