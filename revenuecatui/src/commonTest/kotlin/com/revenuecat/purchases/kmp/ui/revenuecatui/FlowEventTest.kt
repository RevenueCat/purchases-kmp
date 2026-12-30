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
    fun `interaction properties read their values`() {
        val event = FlowEvent(mapOf("event_type" to "flow_component_interacted", "step_id" to "step_1",
            "component_type" to "tab", "component_value" to "tab_2", "origin_index" to 0, "destination_index" to 1L))
        assertEquals(FlowEvent.EventTypes.FLOW_COMPONENT_INTERACTED, event.getProperty(FlowEvent.Keys.EVENT_TYPE))
        assertEquals("step_1", event.getProperty(FlowEvent.Keys.STEP_ID))
        assertEquals("tab", event.getProperty(FlowEvent.Keys.COMPONENT_TYPE))
        assertEquals("tab_2", event.getProperty(FlowEvent.Keys.COMPONENT_VALUE))
        assertEquals(0, event.getProperty(FlowEvent.Keys.ORIGIN_INDEX))
        assertEquals(1, event.getProperty(FlowEvent.Keys.DESTINATION_INDEX))
        assertNull(event.getProperty(FlowEvent.Keys.DEFAULT_INDEX))
    }

    @Test
    fun `invalid list elements and property types are rejected`() {
        val event = FlowEvent(mapOf("screen_type" to listOf("paywall", 1), "is_first_step" to "yes"))
        assertNull(event.getProperty(FlowEvent.Keys.SCREEN_TYPE))
        assertNull(event.getProperty(FlowEvent.Keys.IS_FIRST_STEP))
    }
}
