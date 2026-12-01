package com.revenuecat.purchases.kmp.models

import com.revenuecat.purchases.kmp.InternalRevenueCatApi
import dev.drewhamilton.poko.Poko

/**
 * Which device identifiers the SDK collects without an explicit call to collect them.
 */
@Poko
public class DeviceIdentifierCollectionMode internal constructor(@property:InternalRevenueCatApi public val value: String) {
    public companion object {
        /**
         * The SDK collects device identifiers when setting the identifier for an attribution network.
         * On iOS, it also sends the `identifierForVendor` in a header of its requests.
         */
        public val AUTOMATIC: DeviceIdentifierCollectionMode = DeviceIdentifierCollectionMode("AUTOMATIC")

        /**
         * On iOS, the SDK only sends the `identifierForVendor` in a header of its requests, which
         * RevenueCat needs to validate StoreKit 1 receipts created with a StoreKit Configuration file.
         * Behaves like [MANUAL_ONLY] on Android.
         */
        public val FUNCTIONAL: DeviceIdentifierCollectionMode = DeviceIdentifierCollectionMode("FUNCTIONAL")

        /**
         * The SDK collects no device identifiers on its own.
         */
        public val MANUAL_ONLY: DeviceIdentifierCollectionMode = DeviceIdentifierCollectionMode("MANUAL_ONLY")
    }
}
