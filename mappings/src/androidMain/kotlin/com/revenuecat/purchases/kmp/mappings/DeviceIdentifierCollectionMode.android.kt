package com.revenuecat.purchases.kmp.mappings

import com.revenuecat.purchases.kmp.InternalRevenueCatApi
import com.revenuecat.purchases.kmp.models.DeviceIdentifierCollectionMode
import com.revenuecat.purchases.DeviceIdentifierCollectionMode as AndroidDeviceIdentifierCollectionMode

@OptIn(InternalRevenueCatApi::class)
public fun DeviceIdentifierCollectionMode.toAndroidDeviceIdentifierCollectionMode(): AndroidDeviceIdentifierCollectionMode =
    when (this) {
        DeviceIdentifierCollectionMode.AUTOMATIC -> AndroidDeviceIdentifierCollectionMode.AUTOMATIC
        DeviceIdentifierCollectionMode.FUNCTIONAL,
        DeviceIdentifierCollectionMode.MANUAL_ONLY -> AndroidDeviceIdentifierCollectionMode.MANUAL_ONLY
        else -> error("Unknown DeviceIdentifierCollectionMode: $value")
    }
