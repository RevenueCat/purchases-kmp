package com.revenuecat.purchases.kmp.models

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DangerousSettingsTest {

    @Test
    fun `default settings auto sync purchases and do not force allow the Test Store`() {
        val settings = DangerousSettings()

        assertTrue(settings.autoSyncPurchases)
        assertFalse(settings.forceAllowTestStoreInReleaseBuilds)
    }

    @Test
    fun `single argument constructor does not force allow the Test Store`() {
        val settings = DangerousSettings(autoSyncPurchases = false)

        assertFalse(settings.autoSyncPurchases)
        assertFalse(settings.forceAllowTestStoreInReleaseBuilds)
    }

    @Test
    fun `two argument constructor keeps both values`() {
        val settings = DangerousSettings(
            autoSyncPurchases = false,
            forceAllowTestStoreInReleaseBuilds = true,
        )

        assertFalse(settings.autoSyncPurchases)
        assertTrue(settings.forceAllowTestStoreInReleaseBuilds)
    }
}
