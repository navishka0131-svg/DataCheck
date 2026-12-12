package com.example.datacheck

import android.content.Context
import android.telephony.SubscriptionManager

data class SimInfo(
    val carrierName: String,
    val displayName: String,
    val slotNumber: Int,
    val subscriptionId: Int
)

fun getActiveSims(context: Context): List<SimInfo> {
    val manager = context.getSystemService(
        Context.TELEPHONY_SUBSCRIPTION_SERVICE
    ) as SubscriptionManager

    return try {
        manager.activeSubscriptionInfoList.orEmpty().map { subscription ->
            SimInfo(
                carrierName = subscription.carrierName?.toString()
                    ?.takeIf { it.isNotBlank() } ?: "Unknown network",
                displayName = subscription.displayName?.toString()
                    ?.takeIf { it.isNotBlank() } ?: "SIM",
                slotNumber = subscription.simSlotIndex + 1,
                subscriptionId = subscription.subscriptionId
            )
        }.sortedBy { it.slotNumber }
    } catch (_: SecurityException) {
        emptyList()
    } catch (_: UnsupportedOperationException) {
        emptyList()
    }
}
