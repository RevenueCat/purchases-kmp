package com.revenuecat.purchases.kmp.mappings

import com.revenuecat.purchases.kmp.models.Store
import com.revenuecat.purchases.Store as AndroidStore

public fun AndroidStore.toStore(): Store =
    when (this) {
        AndroidStore.APP_STORE -> Store.APP_STORE
        AndroidStore.MAC_APP_STORE -> Store.MAC_APP_STORE
        AndroidStore.PLAY_STORE -> Store.PLAY_STORE
        AndroidStore.STRIPE -> Store.STRIPE
        AndroidStore.PROMOTIONAL -> Store.PROMOTIONAL
        AndroidStore.UNKNOWN_STORE -> Store.UNKNOWN_STORE
        AndroidStore.AMAZON -> Store.AMAZON
        AndroidStore.RC_BILLING -> Store.RC_BILLING
        AndroidStore.EXTERNAL -> Store.EXTERNAL
        AndroidStore.PADDLE -> Store.PADDLE
        AndroidStore.TEST_STORE -> Store.TEST_STORE
        AndroidStore.GALAXY -> Store.GALAXY
        AndroidStore.ROKU -> Store.ROKU
        AndroidStore.PAYPAL -> Store.PAYPAL
    }

public fun Store.toAndroidStore(): AndroidStore =
    when (this) {
        Store.APP_STORE -> AndroidStore.APP_STORE
        Store.MAC_APP_STORE -> AndroidStore.MAC_APP_STORE
        Store.PLAY_STORE -> AndroidStore.PLAY_STORE
        Store.STRIPE -> AndroidStore.STRIPE
        Store.PROMOTIONAL -> AndroidStore.PROMOTIONAL
        Store.UNKNOWN_STORE -> AndroidStore.UNKNOWN_STORE
        Store.AMAZON -> AndroidStore.AMAZON
        Store.RC_BILLING -> AndroidStore.RC_BILLING
        Store.EXTERNAL -> AndroidStore.EXTERNAL
        Store.PADDLE -> AndroidStore.PADDLE
        Store.TEST_STORE -> AndroidStore.TEST_STORE
        Store.GALAXY -> AndroidStore.GALAXY
        Store.ROKU -> AndroidStore.ROKU
        Store.PAYPAL -> AndroidStore.PAYPAL
    }
