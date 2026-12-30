package com.revenuecat.purchases.kmp.ui.revenuecatui

import kotlin.reflect.KClass
import kotlin.reflect.safeCast

/**
 * A flow step or paywall lifecycle event, or a control interaction, as passed to [PaywallListener.onFlowEvent].
 *
 * A flow is the whole paywall experience, from one step to many. A paywall shown without a flow reports only
 * [EventTypes.PAYWALL_IMPRESSION], [EventTypes.PAYWALL_CLOSE] and [EventTypes.FLOW_COMPONENT_INTERACTED].
 */
public class FlowEvent internal constructor(
    /** The event as snake_case keys ([Key.name]) for analytics SDKs; keys that do not apply are absent. */
    public val rawProperties: Map<String, Any>,
) {

    /** The value for [key], or null when it does not apply to this event. */
    public fun <T : Any> getProperty(key: Key<T>): T? {
        val value = rawProperties[key.name] ?: return null
        val converted: Any? = when (key.type) {
            Int::class -> (value as? Number)?.toInt()
            Long::class -> (value as? Number)?.toLong()
            List::class -> (value as? List<*>)?.map { item ->
                item as? String ?: return null
            }
            else -> value
        }
        return key.type.safeCast(converted)
    }

    override fun equals(other: Any?): Boolean =
        this === other || (other is FlowEvent && other.rawProperties == rawProperties)

    override fun hashCode(): Int = rawProperties.hashCode()

    override fun toString(): String = "FlowEvent($rawProperties)"

    /** A typed property of a [FlowEvent]; see [Keys]. */
    public class Key<T : Any> internal constructor(
        public val name: String,
        internal val type: KClass<T>,
    )

    /** Properties that may be present in an event. */
    public object Keys {
        public val EVENT_TYPE: Key<String> = Key("event_type", String::class)

        /**
         * A UUID string that identifies this event. For one tap, it has the same value as
         * [PaywallInteractionEvent.Keys.EVENT_ID].
         */
        public val EVENT_ID: Key<String> = Key("event_id", String::class)

        public val TIMESTAMP: Key<Long> = Key("timestamp", Long::class)
        public val FLOW_ID: Key<String> = Key("flow_id", String::class)
        public val FLOW_NAME: Key<String> = Key("flow_name", String::class)
        public val STEP_ID: Key<String> = Key("step_id", String::class)
        public val STEP_TYPE: Key<String> = Key("step_type", String::class)
        @Suppress("UNCHECKED_CAST")
        public val SCREEN_TYPE: Key<List<String>> = Key("screen_type", List::class as KClass<List<String>>)
        public val SCREEN_NAME: Key<String> = Key("screen_name", String::class)
        public val TRACE_ID: Key<String> = Key("trace_id", String::class)
        public val LOCALE: Key<String> = Key("locale", String::class)
        public val EXPERIMENT_ID: Key<String> = Key("experiment_id", String::class)
        public val EXPERIMENT_VARIANT: Key<String> = Key("experiment_variant", String::class)
        public val FROM_STEP_ID: Key<String> = Key("from_step_id", String::class)
        public val TO_STEP_ID: Key<String> = Key("to_step_id", String::class)
        public val ENTRY_REASON: Key<String> = Key("entry_reason", String::class)
        public val IS_FIRST_STEP: Key<Boolean> = Key("is_first_step", Boolean::class)
        public val IS_LAST_STEP: Key<Boolean> = Key("is_last_step", Boolean::class)
        public val PAYWALL_ID: Key<String> = Key("paywall_id", String::class)
        public val OFFERING_ID: Key<String> = Key("offering_id", String::class)
        public val PAYWALL_REVISION: Key<Int> = Key("paywall_revision", Int::class)
        public val SESSION_ID: Key<String> = Key("session_id", String::class)
        public val DISPLAY_MODE: Key<String> = Key("display_mode", String::class)
        public val DARK_MODE: Key<Boolean> = Key("dark_mode", Boolean::class)
        public val COMPONENT_TYPE: Key<String> = Key("component_type", String::class)
        public val COMPONENT_VALUE: Key<String> = Key("component_value", String::class)
        public val COMPONENT_NAME: Key<String> = Key("component_name", String::class)
        public val COMPONENT_URL: Key<String> = Key("component_url", String::class)
        public val ORIGIN_INDEX: Key<Int> = Key("origin_index", Int::class)
        public val DESTINATION_INDEX: Key<Int> = Key("destination_index", Int::class)
        public val ORIGIN_CONTEXT_NAME: Key<String> = Key("origin_context_name", String::class)
        public val DESTINATION_CONTEXT_NAME: Key<String> = Key("destination_context_name", String::class)
        public val DEFAULT_INDEX: Key<Int> = Key("default_index", Int::class)
        public val ORIGIN_PACKAGE_ID: Key<String> = Key("origin_package_id", String::class)
        public val DESTINATION_PACKAGE_ID: Key<String> = Key("destination_package_id", String::class)
        public val DEFAULT_PACKAGE_ID: Key<String> = Key("default_package_id", String::class)
        public val CURRENT_PACKAGE_ID: Key<String> = Key("current_package_id", String::class)
        public val RESULTING_PACKAGE_ID: Key<String> = Key("resulting_package_id", String::class)
        public val ORIGIN_PRODUCT_ID: Key<String> = Key("origin_product_id", String::class)
        public val DESTINATION_PRODUCT_ID: Key<String> = Key("destination_product_id", String::class)
        public val DEFAULT_PRODUCT_ID: Key<String> = Key("default_product_id", String::class)
        public val CURRENT_PRODUCT_ID: Key<String> = Key("current_product_id", String::class)
        public val RESULTING_PRODUCT_ID: Key<String> = Key("resulting_product_id", String::class)
    }

    /** Known values of [Keys.EVENT_TYPE]. */
    public object EventTypes {
        public const val FLOW_STEP_STARTED: String = "flow_step_started"
        public const val FLOW_STEP_COMPLETED: String = "flow_step_completed"
        public const val FLOW_CLOSE: String = "flow_close"
        public const val FLOW_COMPONENT_INTERACTED: String = "flow_component_interacted"
        public const val PAYWALL_IMPRESSION: String = "paywall_impression"
        public const val PAYWALL_CLOSE: String = "paywall_close"
    }
}
