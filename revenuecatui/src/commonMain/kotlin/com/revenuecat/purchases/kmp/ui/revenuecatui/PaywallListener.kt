package com.revenuecat.purchases.kmp.ui.revenuecatui

import com.revenuecat.purchases.kmp.models.CustomerInfo
import com.revenuecat.purchases.kmp.models.Package
import com.revenuecat.purchases.kmp.models.PurchasesError
import com.revenuecat.purchases.kmp.models.StoreTransaction

/**
 * Provide an implementation of this interface to [PaywallOptions] to listen for Paywall events.
 * Every function has a default no-op implementation.
 */
public interface PaywallListener {
    /**
     * Callback that gets called when a purchase is started.
     *
     * @param rcPackage The package being purchased.
     */
    public fun onPurchaseStarted(rcPackage: Package) {}

    /**
     * Callback that gets called when a purchase is completed.
     */
    public fun onPurchaseCompleted(
        customerInfo: CustomerInfo,
        storeTransaction: StoreTransaction
    ) {
    }

    /**
     * Callback that gets called when a purchase fails.
     */
    public fun onPurchaseError(error: PurchasesError) {}

    /**
     * Callback that gets called when a purchase is cancelled.
     */
    public fun onPurchaseCancelled() {}

    /**
     * Callback that gets called when a restore is started.
     */
    public fun onRestoreStarted() {}

    /**
     * Callback that gets called when a restore is completed. Note that this may get called even
     * if no entitlements have been granted in case no relevant purchases were found.
     */
    public fun onRestoreCompleted(customerInfo: CustomerInfo) {}

    /**
     * Callback that gets called when a restore fails.
     */
    public fun onRestoreError(error: PurchasesError) {}

    /**
     * Callback that gets called when the user taps a web checkout CTA and leaves the app to
     * complete payment externally.
     */
    public fun onWebCheckoutOpened() {}

    /**
     * Callback that gets called when the paywall successfully opens a URL, either from a button
     * with a URL destination or from a link inside a text component. Not called for web checkout
     * URLs; use [onWebCheckoutOpened] for those.
     *
     * @param url The URL that was opened.
     */
    public fun onUrlOpened(url: String) {}

    /**
     * Callback that gets called when the user interacts with a paywall control, such as a tab,
     * a package or the purchase button. Route these to your analytics tools if you want to. See
     * [PaywallInteractionEvent.Keys] for the available properties.
     */
    public fun onInteraction(event: PaywallInteractionEvent) {}

    /**
     * Callback that gets called when the user starts or completes a flow step, closes the flow, or
     * interacts with a control on any step, or when a paywall step is shown or closed. See
     * [FlowEvent.Keys] for the available properties.
     */
    public fun onFlowEvent(event: FlowEvent) {}
}
