package com.revenuecat.purchases.kmp

import com.revenuecat.purchases.kmp.models.DeviceIdentifierCollectionMode
import com.revenuecat.purchases.kmp.models.EntitlementVerificationMode
import com.revenuecat.purchases.kmp.models.PurchasesAreCompletedBy
import com.revenuecat.purchases.kmp.models.StoreKitVersion
import com.revenuecat.purchases.kn.core.additional.AppleApiAvailability
import kotlinx.cinterop.ExperimentalForeignApi
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull


class PurchasesConfigurationTests {

    @Test
    fun `storeKitVersion provides the correct result if the provided values are matching`() {
        val config = PurchasesConfiguration(apiKey = "abc123") {
            purchasesAreCompletedBy = PurchasesAreCompletedBy.RevenueCat
            storeKitVersion = StoreKitVersion.DEFAULT
        }

        assertEquals(StoreKitVersion.DEFAULT, config.storeKitVersion)
    }

    @Test
    fun `storeKitVersion provides the correct result if storeKitVersion is missing`() {
        val config = PurchasesConfiguration(apiKey = "abc123") {
            purchasesAreCompletedBy = PurchasesAreCompletedBy.RevenueCat
        }

        assertEquals(StoreKitVersion.DEFAULT, config.storeKitVersion)
    }

    @Test
    fun `storeKitVersion provides the correct result if PurchasesAreCompletedBy is missing`() {
        val config = PurchasesConfiguration(apiKey = "abc123") {
            storeKitVersion = StoreKitVersion.STOREKIT_1
        }

        assertEquals(StoreKitVersion.STOREKIT_1, config.storeKitVersion)
    }

    @Test
    fun `storeKitVersion provides the DEFAULT value if StoreKitVersion is not provided`() {
        val config = PurchasesConfiguration(apiKey = "abc123")

        assertEquals(StoreKitVersion.DEFAULT, config.storeKitVersion)
    }

    @Test
    fun `storeKitVersion provides the value from PurchasesAreCompletedBy if conflicting values are provided`() {
        Purchases.logHandler = PrintLnLogHandler
        val config = PurchasesConfiguration(apiKey = "abc123") {
            purchasesAreCompletedBy = PurchasesAreCompletedBy.MyApp(StoreKitVersion.STOREKIT_2)
            storeKitVersion = StoreKitVersion.STOREKIT_1
        }

        assertEquals(StoreKitVersion.STOREKIT_2, config.storeKitVersion)
    }

    @Test
    fun `preferredUILocaleOverride is null by default`() {
        val config = PurchasesConfiguration(apiKey = "abc123")

        assertEquals(null, config.preferredUILocaleOverride)
    }

    @Test
    fun `preferredUILocaleOverride provides the configured value`() {
        val config = PurchasesConfiguration(apiKey = "abc123") {
            preferredUILocaleOverride = "de_DE"
        }

        assertEquals("de_DE", config.preferredUILocaleOverride)
    }

    @OptIn(ExperimentalRevenueCatApi::class)
    @Test
    fun `useExternalPurchaseCustomLinks is false by default`() {
        val config = PurchasesConfiguration(apiKey = "abc123")

        assertEquals(false, config.useExternalPurchaseCustomLinks)
    }

    @OptIn(ExperimentalRevenueCatApi::class)
    @Test
    fun `useExternalPurchaseCustomLinks can be configured with the fluent builder`() {
        val config = PurchasesConfiguration.Builder(apiKey = "abc123")
            .useExternalPurchaseCustomLinks(true)
            .build()

        assertEquals(true, config.useExternalPurchaseCustomLinks)
    }

    @OptIn(ExperimentalRevenueCatApi::class)
    @Test
    fun `enableExternalPurchasesInSimulator is true by default`() {
        val config = PurchasesConfiguration(apiKey = "abc123")

        assertEquals(true, config.enableExternalPurchasesInSimulator)
    }

    @OptIn(ExperimentalRevenueCatApi::class)
    @Test
    fun `enableExternalPurchasesInSimulator can be configured with the fluent builder`() {
        val config = PurchasesConfiguration.Builder(apiKey = "abc123")
            .enableExternalPurchasesInSimulator(false)
            .build()

        assertEquals(false, config.enableExternalPurchasesInSimulator)
    }

    @Test
    fun `adTrackingEnabled is true by default`() {
        assertEquals(true, PurchasesConfiguration(apiKey = "abc123").adTrackingEnabled)
    }

    @Test
    fun `ad tracking can be disabled with the DSL and fluent builder`() {
        val dslConfig = PurchasesConfiguration(apiKey = "abc123") { adTrackingEnabled = false }
        val fluentConfig = PurchasesConfiguration.Builder("abc123").adTrackingEnabled(false).build()

        assertEquals(false, dslConfig.adTrackingEnabled)
        assertEquals(false, fluentConfig.adTrackingEnabled)
    }

    @OptIn(ExperimentalForeignApi::class)
    @Test
    fun `configuration disables the native tracker and runtime writes follow Apple availability`() {
        val purchases = Purchases.configure(PurchasesConfiguration(apiKey = "test_api_key") {
            adTrackingEnabled = false
        })
        val tracker = purchases.adTracker

        assertEquals(false, tracker.isEnabled)
        tracker.isEnabled = true
        assertEquals(AppleApiAvailability().isAdTrackingAPIAvailable(), tracker.isEnabled)
    }

    @Test
    fun `verificationMode is INFORMATIONAL by default`() {
        val config = PurchasesConfiguration(apiKey = "abc123")

        assertEquals(EntitlementVerificationMode.INFORMATIONAL, config.verificationMode)
    }

    @Test
    fun `deviceIdentifierCollectionMode is null by default`() {
        val config = PurchasesConfiguration(apiKey = "abc123")

        assertNull(config.deviceIdentifierCollectionMode)
    }

    @Test
    fun `deviceIdentifierCollectionMode can be configured with the fluent builder`() {
        val config = PurchasesConfiguration.Builder(apiKey = "abc123")
            .deviceIdentifierCollectionMode(DeviceIdentifierCollectionMode.FUNCTIONAL)
            .build()

        assertEquals(DeviceIdentifierCollectionMode.FUNCTIONAL, config.deviceIdentifierCollectionMode)
    }
}
