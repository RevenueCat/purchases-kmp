package com.revenuecat.purchases.kmp.mappings

import com.revenuecat.purchases.kmp.models.Store
import kotlin.test.Test
import kotlin.test.assertEquals
import com.revenuecat.purchases.Store as AndroidStore

class StoreTest {

    @Test
    fun `maps every Android store`() {
        AndroidStore.entries.forEach { androidStore ->
            val store = androidStore.toStore()
            assertEquals(androidStore.name, store.name)
            assertEquals(androidStore, store.toAndroidStore())
        }
    }

    @Test
    fun `all Android stores are covered`() {
        assertEquals(Store.entries.size, AndroidStore.entries.size)
    }
}
