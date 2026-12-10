package com.revenuecat.purchases.kmp.ui.revenuecatui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

internal class FlowEventTest {
    @Test
    fun `typed properties preserve native values and omit absent values`() {
        val event = FlowEvent(mapOf("event_type" to "flow_step_started", "screen_type" to listOf("paywall"),
            "timestamp" to 123, "paywall_revision" to 4L, "is_first_step" to true))
        assertEquals(FlowEvent.EventTypes.FLOW_STEP_STARTED, event.getProperty(FlowEvent.Keys.EVENT_TYPE))
        assertEquals(listOf("paywall"), event.getProperty(FlowEvent.Keys.SCREEN_TYPE))
        assertEquals(123L, event.getProperty(FlowEvent.Keys.TIMESTAMP))
        assertEquals(4, event.getProperty(FlowEvent.Keys.PAYWALL_REVISION))
        assertEquals(true, event.getProperty(FlowEvent.Keys.IS_FIRST_STEP))
        assertNull(event.getProperty(FlowEvent.Keys.FLOW_NAME))
    }

    @Test
    fun `invalid list elements and property types are rejected`() {
        val event = FlowEvent(mapOf("screen_type" to listOf("paywall", 1), "is_first_step" to "yes"))
        assertNull(event.getProperty(FlowEvent.Keys.SCREEN_TYPE))
        assertNull(event.getProperty(FlowEvent.Keys.IS_FIRST_STEP))
    }
}
