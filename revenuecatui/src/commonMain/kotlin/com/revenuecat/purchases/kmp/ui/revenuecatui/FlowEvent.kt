package com.revenuecat.purchases.kmp.ui.revenuecatui

import kotlin.reflect.KClass
import kotlin.reflect.safeCast

/**
 * A Flow step or paywall lifecycle event, as passed to [PaywallListener.onFlowEvent].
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
    }

    /** Known values of [Keys.EVENT_TYPE]. */
    public object EventTypes {
        public const val FLOW_STEP_STARTED: String = "flow_step_started"
        public const val FLOW_STEP_COMPLETED: String = "flow_step_completed"
        public const val FLOW_CLOSE: String = "flow_close"
        public const val PAYWALL_IMPRESSION: String = "paywall_impression"
        public const val PAYWALL_CLOSE: String = "paywall_close"
    }
}
