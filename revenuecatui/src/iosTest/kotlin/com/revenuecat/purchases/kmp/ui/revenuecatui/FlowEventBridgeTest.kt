package com.revenuecat.purchases.kmp.ui.revenuecatui

import platform.Foundation.NSJSONSerialization
import platform.Foundation.NSMutableArray
import platform.Foundation.NSNumber
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.dataUsingEncoding
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotSame

internal class FlowEventBridgeTest {
    @Test
    fun `Foundation arrays and numbers are readable as typed properties`() {
        val screenTypes = NSMutableArray()
        screenTypes.addObject("paywall")
        screenTypes.addObject("survey")
        val native = mapOf<Any?, Any?>(
            "screen_type" to screenTypes,
            "is_first_step" to NSNumber(bool = true),
            "timestamp" to NSNumber(longLong = 123L),
        )
        val event = FlowEvent(native.toKotlinValues())
        assertEquals(listOf("paywall", "survey"), event.getProperty(FlowEvent.Keys.SCREEN_TYPE))
        assertEquals(true, event.getProperty(FlowEvent.Keys.IS_FIRST_STEP))
        assertEquals(123L, event.getProperty(FlowEvent.Keys.TIMESTAMP))
    }

    @Test
    fun `Foundation numbers are readable as interaction indices`() {
        val native = mapOf<Any?, Any?>(
            "origin_index" to NSNumber(integer = 0),
            "destination_index" to NSNumber(integer = 1),
        )
        val event = FlowEvent(native.toKotlinValues())
        assertEquals(0, event.getProperty(FlowEvent.Keys.ORIGIN_INDEX))
        assertEquals(1, event.getProperty(FlowEvent.Keys.DESTINATION_INDEX))
    }

    @Test
    fun `typed screen types copy a Foundation array`() {
        val json = """{"screen_type":["paywall","survey"]}"""
        @Suppress("CAST_NEVER_SUCCEEDS")
        val data = checkNotNull((json as NSString).dataUsingEncoding(NSUTF8StringEncoding))
        @Suppress("UNCHECKED_CAST")
        val properties = NSJSONSerialization.JSONObjectWithData(data, 0u, null) as Map<Any?, *>
        val event = FlowEvent(properties.toKotlinValues())

        val screenTypes = event.getProperty(FlowEvent.Keys.SCREEN_TYPE)
        assertEquals(listOf("paywall", "survey"), screenTypes)
        assertNotSame(event.rawProperties["screen_type"], screenTypes)
    }
}
