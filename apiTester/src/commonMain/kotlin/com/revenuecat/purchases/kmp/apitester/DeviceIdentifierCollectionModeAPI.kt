package com.revenuecat.purchases.kmp.apitester

import com.revenuecat.purchases.kmp.models.DeviceIdentifierCollectionMode

@Suppress("unused")
private class DeviceIdentifierCollectionModeAPI {
    fun check(mode: DeviceIdentifierCollectionMode) {
        val automatic: DeviceIdentifierCollectionMode = DeviceIdentifierCollectionMode.AUTOMATIC
        val functional: DeviceIdentifierCollectionMode = DeviceIdentifierCollectionMode.FUNCTIONAL
        val manualOnly: DeviceIdentifierCollectionMode = DeviceIdentifierCollectionMode.MANUAL_ONLY
    }
}
