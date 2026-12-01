package com.revenuecat.purchases.kmp.mappings

import com.revenuecat.purchases.kmp.models.DeviceIdentifierCollectionMode
import kotlin.test.Test
import kotlin.test.assertEquals
import com.revenuecat.purchases.DeviceIdentifierCollectionMode as AndroidDeviceIdentifierCollectionMode

class DeviceIdentifierCollectionModeTest {

    @Test
    fun `maps every mode to Android`() {
        assertEquals(
            AndroidDeviceIdentifierCollectionMode.AUTOMATIC,
            DeviceIdentifierCollectionMode.AUTOMATIC.toAndroidDeviceIdentifierCollectionMode(),
        )
        assertEquals(
            AndroidDeviceIdentifierCollectionMode.MANUAL_ONLY,
            DeviceIdentifierCollectionMode.FUNCTIONAL.toAndroidDeviceIdentifierCollectionMode(),
        )
        assertEquals(
            AndroidDeviceIdentifierCollectionMode.MANUAL_ONLY,
            DeviceIdentifierCollectionMode.MANUAL_ONLY.toAndroidDeviceIdentifierCollectionMode(),
        )
    }
}
