package com.revenuecat.purchases.kmp.apitester

import com.revenuecat.purchases.kmp.models.CustomerInfo
import com.revenuecat.purchases.kmp.models.Package
import com.revenuecat.purchases.kmp.models.PurchasesError
import com.revenuecat.purchases.kmp.models.StoreTransaction
import com.revenuecat.purchases.kmp.ui.revenuecatui.FlowEvent
import com.revenuecat.purchases.kmp.ui.revenuecatui.PaywallInteractionEvent
import com.revenuecat.purchases.kmp.ui.revenuecatui.PaywallListener


@Suppress("unused", "UNUSED_VARIABLE", "EmptyFunctionBlock", "RedundantOverride")
private class PaywallListenerAPI {
    fun check() {
        val listener = object : PaywallListener {
            override fun onPurchaseStarted(rcPackage: Package) {
                super.onPurchaseStarted(rcPackage)
            }

            override fun onPurchaseCompleted(
                customerInfo: CustomerInfo,
                storeTransaction: StoreTransaction
            ) {
                super.onPurchaseCompleted(customerInfo, storeTransaction)
            }

            override fun onPurchaseError(error: PurchasesError) {
                super.onPurchaseError(error)
            }

            override fun onPurchaseCancelled() {
                super.onPurchaseCancelled()
            }

            override fun onRestoreStarted() {
                super.onRestoreStarted()
            }

            override fun onRestoreCompleted(customerInfo: CustomerInfo) {
                super.onRestoreCompleted(customerInfo)
            }

            override fun onRestoreError(error: PurchasesError) {
                super.onRestoreError(error)
            }

            override fun onWebCheckoutOpened() {
                super.onWebCheckoutOpened()
            }

            override fun onUrlOpened(url: String) {
                super.onUrlOpened(url)
            }

            override fun onFlowEvent(event: FlowEvent) {
                super.onFlowEvent(event)
                val rawProperties: Map<String, Any> = event.rawProperties
                val eventType: String? = event.getProperty(FlowEvent.Keys.EVENT_TYPE)
                val eventId: String? = event.getProperty(FlowEvent.Keys.EVENT_ID)
                val screenTypes: List<String>? = event.getProperty(FlowEvent.Keys.SCREEN_TYPE)
                val componentValue: String? = event.getProperty(FlowEvent.Keys.COMPONENT_VALUE)
                val destinationIndex: Int? = event.getProperty(FlowEvent.Keys.DESTINATION_INDEX)
                val started: String = FlowEvent.EventTypes.FLOW_STEP_STARTED
                val interacted: String = FlowEvent.EventTypes.FLOW_COMPONENT_INTERACTED
            }

            override fun onInteraction(event: PaywallInteractionEvent) {
                super.onInteraction(event)
                val rawProperties: Map<String, Any> = event.rawProperties
                val eventId: String? = event.getProperty(PaywallInteractionEvent.Keys.EVENT_ID)
                val componentType: String? = event.getProperty(PaywallInteractionEvent.Keys.COMPONENT_TYPE)
                val revision: Int? = event.getProperty(PaywallInteractionEvent.Keys.PAYWALL_REVISION)
                val timestamp: Long? = event.getProperty(PaywallInteractionEvent.Keys.TIMESTAMP)
                val darkMode: Boolean? = event.getProperty(PaywallInteractionEvent.Keys.DARK_MODE)
                val tab: String = PaywallInteractionEvent.ComponentTypes.TAB
            }
        }
    }
}
