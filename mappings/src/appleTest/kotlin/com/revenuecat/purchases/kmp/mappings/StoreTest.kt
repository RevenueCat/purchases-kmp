package com.revenuecat.purchases.kmp.mappings

import com.revenuecat.purchases.kmp.models.Store
import com.revenuecat.purchases.kn.core.RCAmazon
import com.revenuecat.purchases.kn.core.RCAppStore
import com.revenuecat.purchases.kn.core.RCBilling
import com.revenuecat.purchases.kn.core.RCExternal
import com.revenuecat.purchases.kn.core.RCGalaxy
import com.revenuecat.purchases.kn.core.RCMacAppStore
import com.revenuecat.purchases.kn.core.RCPaddle
import com.revenuecat.purchases.kn.core.RCPayPal
import com.revenuecat.purchases.kn.core.RCPlayStore
import com.revenuecat.purchases.kn.core.RCPromotional
import com.revenuecat.purchases.kn.core.RCRoku
import com.revenuecat.purchases.kn.core.RCStripe
import com.revenuecat.purchases.kn.core.RCTestStore
import com.revenuecat.purchases.kn.core.RCUnknownStore
import kotlin.test.Test
import kotlin.test.assertEquals

class StoreTest {

    @Test
    fun `maps every iOS store`() {
        assertEquals(Store.APP_STORE, RCAppStore.toStore())
        assertEquals(Store.MAC_APP_STORE, RCMacAppStore.toStore())
        assertEquals(Store.PLAY_STORE, RCPlayStore.toStore())
        assertEquals(Store.STRIPE, RCStripe.toStore())
        assertEquals(Store.PROMOTIONAL, RCPromotional.toStore())
        assertEquals(Store.UNKNOWN_STORE, RCUnknownStore.toStore())
        assertEquals(Store.AMAZON, RCAmazon.toStore())
        assertEquals(Store.RC_BILLING, RCBilling.toStore())
        assertEquals(Store.EXTERNAL, RCExternal.toStore())
        assertEquals(Store.PADDLE, RCPaddle.toStore())
        assertEquals(Store.TEST_STORE, RCTestStore.toStore())
        assertEquals(Store.GALAXY, RCGalaxy.toStore())
        assertEquals(Store.ROKU, RCRoku.toStore())
        assertEquals(Store.PAYPAL, RCPayPal.toStore())
    }
}
