package com.revenuecat.purchases.kmp.models

import kotlin.jvm.JvmOverloads

/**
 * Only use a Dangerous Setting if suggested by RevenueCat support team.
 */
public class DangerousSettings(
    /**
     * Disable or enable syncing purchases automatically. If this is disabled, RevenueCat will not
     * sync any purchase automatically, and you will have to call [syncPurchases] whenever a new
     * purchase is completed in order to send it to the RevenueCat's backend. Auto syncing of
     * purchases is enabled by default.
     */
    public val autoSyncPurchases: Boolean,
    /**
     * Forces the SDK to allow using a Test Store API key in release builds. By default,
     * configuring the SDK with a Test Store API key in a release build crashes the app to prevent
     * submitting it to the stores.
     *
     * Avoid enabling this except when necessary (e.g. internal builds compiled in release mode
     * that are never uploaded to the stores), to make sure no builds using the Test Store reach
     * the stores.
     *
     * This currently only applies to Android. On Apple platforms, using a Test Store API key in
     * release builds is always allowed.
     */
    public val forceAllowTestStoreInReleaseBuilds: Boolean,
) {
    @JvmOverloads
    public constructor(autoSyncPurchases: Boolean = true) : this(
        autoSyncPurchases = autoSyncPurchases,
        forceAllowTestStoreInReleaseBuilds = false,
    )
}
