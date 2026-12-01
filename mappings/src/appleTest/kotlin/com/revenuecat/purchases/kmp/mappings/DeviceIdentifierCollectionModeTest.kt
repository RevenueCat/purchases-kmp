package com.revenuecat.purchases.kmp.mappings

import com.revenuecat.purchases.kmp.models.DeviceIdentifierCollectionMode
import com.revenuecat.purchases.kn.core.RCDeviceIdentifierCollectionMode
import kotlin.test.Test
import kotlin.test.assertEquals

class DeviceIdentifierCollectionModeTest {

    @Test
    fun `maps every mode to iOS`() {
        assertEquals(
            RCDeviceIdentifierCollectionMode.automatic(),
            DeviceIdentifierCollectionMode.AUTOMATIC.toIosDeviceIdentifierCollectionMode(),
        )
        assertEquals(
            RCDeviceIdentifierCollectionMode.functional(),
            DeviceIdentifierCollectionMode.FUNCTIONAL.toIosDeviceIdentifierCollectionMode(),
        )
        assertEquals(
            RCDeviceIdentifierCollectionMode.manualOnly(),
            DeviceIdentifierCollectionMode.MANUAL_ONLY.toIosDeviceIdentifierCollectionMode(),
        )
    }
}
