package com.revenuecat.purchases.kmp.mappings

import com.revenuecat.purchases.kmp.InternalRevenueCatApi
import com.revenuecat.purchases.kmp.models.DeviceIdentifierCollectionMode
import com.revenuecat.purchases.kn.core.RCDeviceIdentifierCollectionMode

@OptIn(InternalRevenueCatApi::class)
public fun DeviceIdentifierCollectionMode.toIosDeviceIdentifierCollectionMode(): RCDeviceIdentifierCollectionMode =
    when (this) {
        DeviceIdentifierCollectionMode.AUTOMATIC -> RCDeviceIdentifierCollectionMode.automatic()
        DeviceIdentifierCollectionMode.FUNCTIONAL -> RCDeviceIdentifierCollectionMode.functional()
        DeviceIdentifierCollectionMode.MANUAL_ONLY -> RCDeviceIdentifierCollectionMode.manualOnly()
        else -> error("Unknown DeviceIdentifierCollectionMode: $value")
    }
