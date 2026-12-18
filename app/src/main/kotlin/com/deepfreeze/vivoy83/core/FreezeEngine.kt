package com.deepfreeze.vivoy83.core

import android.content.Context
import com.deepfreeze.vivoy83.model.AppRestrictions
import com.deepfreeze.vivoy83.model.FreezeStatus
import com.deepfreeze.vivoy83.model.RestrictionState
import com.deepfreeze.vivoy83.model.StatusCalculator
import com.deepfreeze.vivoy83.storage.FreezePreferences

data class FreezeActionResult(
    val packageName: String,
    val status: FreezeStatus,
    val requiresManualConfirmation: Boolean,
    val message: String
)

class FreezeEngine(
    context: Context,
    private val prefs: FreezePreferences
) {
    private val navigator = VivoSettingsNavigator(context)
    private val managedProfile = ManagedProfileHelper(context)

    fun launchBackgroundBatteryStep(packageName: String): Boolean {
        return navigator.openVivoBackgroundPowerSettings(packageName)
    }

    fun launchMobileDataStep(packageName: String): Boolean {
        // Android 8.1 Oreo standard apps cannot toggle background mobile data silently.
        return navigator.openAppDetails(packageName)
    }

    fun launchNotificationStep(packageName: String): Boolean {
        return navigator.openAppNotificationSettings(packageName)
    }

    fun confirmRestrictions(
        packageName: String,
        isSystemEssential: Boolean,
        restrictions: AppRestrictions
    ): FreezeActionResult {
        if (isSystemEssential) {
            return FreezeActionResult(
                packageName = packageName,
                status = FreezeStatus.NOT_SUPPORTED,
                requiresManualConfirmation = false,
                message = "Essential system app excluded for stability."
            )
        }

        prefs.saveRestrictions(packageName, restrictions)
        val newStatus = StatusCalculator.compute(false, restrictions)
        return FreezeActionResult(
            packageName = packageName,
            status = newStatus,
            requiresManualConfirmation = false,
            message = "Updated confirmed status to ${newStatus.label}."
        )
    }

    fun tryManagedProfileSuspend(packageNames: List<String>, suspend: Boolean): Boolean {
        if (!managedProfile.isProfileOwner()) return false
        return managedProfile.setSuspended(packageNames, suspend)
    }

    fun recordUnfreeze(packageName: String): FreezeActionResult {
        if (managedProfile.isProfileOwner()) {
            managedProfile.setSuspended(listOf(packageName), false)
        }
        val reset = AppRestrictions(
            backgroundActivity = RestrictionState.ALLOWED,
            mobileDataBackground = RestrictionState.ALLOWED,
            wifiBackground = RestrictionState.ALLOWED,
            notifications = RestrictionState.ALLOWED,
            managedProfileSuspended = false
        )
        prefs.saveRestrictions(packageName, reset)
        return FreezeActionResult(
            packageName = packageName,
            status = FreezeStatus.ACTIVE,
            requiresManualConfirmation = true,
            message = "Recorded as ACTIVE. Verify settings in App Info to restore background access."
        )
    }
}
