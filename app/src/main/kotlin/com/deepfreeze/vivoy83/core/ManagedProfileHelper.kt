package com.deepfreeze.vivoy83.core

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context

class DeepFreezeAdminReceiver : DeviceAdminReceiver()

class ManagedProfileHelper(private val context: Context) {

    private val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
    private val adminComponent = ComponentName(context, DeepFreezeAdminReceiver::class.java)

    /**
     * True only when the user explicitly provisioned Deep Freeze as a Work Profile owner.
     * Standard installs return false and use guided restriction mode instead.
     */
    fun isProfileOwner(): Boolean {
        return dpm?.isProfileOwnerApp(context.packageName) == true
    }

    fun setSuspended(packages: List<String>, suspended: Boolean): Boolean {
        val manager = dpm ?: return false
        if (!isProfileOwner() || packages.isEmpty()) return false
        return try {
            val failed = manager.setPackagesSuspended(
                adminComponent,
                packages.toTypedArray(),
                suspended
            )
            failed.isEmpty()
        } catch (_: SecurityException) {
            false
        }
    }
}
