package com.deepfreeze.vivoy83.core

import android.app.ActivityManager
import android.content.Context
import android.os.Build

data class DeviceCapabilities(
    val manufacturer: String,
    val model: String,
    val androidVersion: String,
    val sdkInt: Int,
    val primaryAbi: String,
    val totalRamMb: Long,
    val isVivoDevice: Boolean,
    val isPrimaryOreoTarget: Boolean,
    val supportsAppSizeQuery: Boolean,
    val supportsChannelNotifications: Boolean
)

object DeviceCapabilityInspector {

    fun inspect(context: Context): DeviceCapabilities {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)
        val ramMb = memInfo.totalMem / (1024L * 1024L)

        val manufacturer = Build.MANUFACTURER.orEmpty()
        val sdk = Build.VERSION.SDK_INT
        val abi = Build.SUPPORTED_ABIS.firstOrNull() ?: "unknown"

        return DeviceCapabilities(
            manufacturer = manufacturer,
            model = Build.MODEL.orEmpty(),
            androidVersion = Build.VERSION.RELEASE.orEmpty(),
            sdkInt = sdk,
            primaryAbi = abi,
            totalRamMb = ramMb,
            isVivoDevice = manufacturer.equals("vivo", ignoreCase = true) ||
                Build.BRAND.equals("vivo", ignoreCase = true),
            isPrimaryOreoTarget = sdk == Build.VERSION_CODES.O_MR1,
            supportsAppSizeQuery = sdk >= Build.VERSION_CODES.O,
            supportsChannelNotifications = sdk >= Build.VERSION_CODES.O
        )
    }
}
