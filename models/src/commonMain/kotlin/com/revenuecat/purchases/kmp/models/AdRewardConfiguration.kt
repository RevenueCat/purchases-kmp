package com.revenuecat.purchases.kmp.models

import com.revenuecat.purchases.kmp.InternalRevenueCatApi
import dev.drewhamilton.poko.Poko
import kotlin.time.Duration

/** A configured reward. Future or unmodeled reward shapes are represented by [UnsupportedReward]. */
public abstract class AdRewardConfiguration private constructor() {
    /**
     * A configured virtual currency reward.
     * @property code The virtual currency code defined in the RevenueCat dashboard.
     * @property amount The positive configured amount.
     */
    @Poko
    public class VirtualCurrency @InternalRevenueCatApi public constructor(
        public val code: String,
        public val amount: Int,
    ) : AdRewardConfiguration()

    /**
     * A configured entitlement reward, describing a duration rather than a grant expiration.
     * @property identifier The entitlement identifier.
     * @property duration The positive, finite duration for which access will be granted.
     */
    @Poko
    public class Entitlement @InternalRevenueCatApi public constructor(
        public val identifier: String,
        public val duration: Duration,
    ) : AdRewardConfiguration() {
        /** The configured duration in seconds, also accessible from Java. */
        public val durationInSeconds: Long
            get() = duration.inWholeSeconds
    }

    /** A configured reward shape that this SDK version cannot model. */
    public object UnsupportedReward : AdRewardConfiguration()
}
