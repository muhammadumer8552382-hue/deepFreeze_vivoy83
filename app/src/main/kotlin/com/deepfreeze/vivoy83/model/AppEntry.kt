package com.deepfreeze.vivoy83.model

enum class FreezeStatus(val label: String) {
    FROZEN("FROZEN"),
    RESTRICTED("RESTRICTED"),
    PARTIALLY_RESTRICTED("PARTIALLY RESTRICTED"),
    ACTIVE("ACTIVE"),
    NOT_SUPPORTED("NOT SUPPORTED")
}

enum class RestrictionState {
    RESTRICTED,
    ALLOWED,
    UNKNOWN,
    UNSUPPORTED
}

data class AppRestrictions(
    val backgroundActivity: RestrictionState = RestrictionState.UNKNOWN,
    val mobileDataBackground: RestrictionState = RestrictionState.UNKNOWN,
    val wifiBackground: RestrictionState = RestrictionState.UNSUPPORTED,
    val notifications: RestrictionState = RestrictionState.UNKNOWN,
    val managedProfileSuspended: Boolean = false
)

data class AppEntry(
    val packageName: String,
    val label: String,
    val sizeBytes: Long?,
    val lastUsedTimestampMs: Long?,
    val isSystemEssential: Boolean,
    val restrictions: AppRestrictions,
    val status: FreezeStatus
) {
    val isEligibleForRestriction: Boolean
        get() = !isSystemEssential
}

object StatusCalculator {
    fun compute(
        isSystemEssential: Boolean,
        restrictions: AppRestrictions
    ): FreezeStatus {
        if (isSystemEssential) return FreezeStatus.NOT_SUPPORTED
        if (restrictions.managedProfileSuspended) return FreezeStatus.FROZEN

        val tracked = listOf(
            restrictions.backgroundActivity,
            restrictions.mobileDataBackground,
            restrictions.wifiBackground,
            restrictions.notifications
        )
        val restrictedCount = tracked.count { it == RestrictionState.RESTRICTED }
        val availableCount = tracked.count { it != RestrictionState.UNSUPPORTED }

        return when {
            restrictedCount == 0 -> FreezeStatus.ACTIVE
            restrictions.backgroundActivity == RestrictionState.RESTRICTED &&
                (restrictedCount == availableCount || restrictedCount >= 3) -> FreezeStatus.RESTRICTED
            else -> FreezeStatus.PARTIALLY_RESTRICTED
        }
    }
}
