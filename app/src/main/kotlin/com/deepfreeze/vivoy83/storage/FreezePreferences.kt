package com.deepfreeze.vivoy83.storage

import android.content.Context
import com.deepfreeze.vivoy83.model.AppRestrictions
import com.deepfreeze.vivoy83.model.RestrictionState

class FreezePreferences(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveRestrictions(packageName: String, r: AppRestrictions) {
        prefs.edit()
            .putString("${packageName}_bg", r.backgroundActivity.name)
            .putString("${packageName}_mob", r.mobileDataBackground.name)
            .putString("${packageName}_wifi", r.wifiBackground.name)
            .putString("${packageName}_notif", r.notifications.name)
            .putBoolean("${packageName}_mp", r.managedProfileSuspended)
            .apply()
    }

    fun loadRestrictions(packageName: String): AppRestrictions {
        return AppRestrictions(
            backgroundActivity = parseState(prefs.getString("${packageName}_bg", null)),
            mobileDataBackground = parseState(prefs.getString("${packageName}_mob", null)),
            wifiBackground = parseState(prefs.getString("${packageName}_wifi", null), RestrictionState.UNSUPPORTED),
            notifications = parseState(prefs.getString("${packageName}_notif", null)),
            managedProfileSuspended = prefs.getBoolean("${packageName}_mp", false)
        )
    }

    fun deleteAllData() {
        prefs.edit().clear().apply()
    }

    private fun parseState(
        raw: String?,
        fallback: RestrictionState = RestrictionState.UNKNOWN
    ): RestrictionState {
        return raw?.let {
            runCatching { RestrictionState.valueOf(it) }.getOrDefault(fallback)
        } ?: fallback
    }

    companion object {
        private const val PREFS_NAME = "deep_freeze_local_state"
    }
}
