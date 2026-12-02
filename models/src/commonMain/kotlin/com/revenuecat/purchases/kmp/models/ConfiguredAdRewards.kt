package com.revenuecat.purchases.kmp.models

import com.revenuecat.purchases.kmp.InternalRevenueCatApi
import dev.drewhamilton.poko.Poko

/**
 * Rewards configured before an ad is watched, rather than rewards granted after verification.
 *
 * A null accessor result means configuration is unavailable or malformed. [NO_CONFIGURED_REWARD]
 * means configuration resolved successfully and no reward is configured for the ad unit.
 *
 * SDK callers must supply an independently owned [moreRewards] list and not mutate it after construction.
 *
 * @property reward The primary reward, or null when no reward is configured.
 * @property moreRewards Additional rewards in configured order. Empty when [reward] is null.
 */
@Poko
public class ConfiguredAdRewards @InternalRevenueCatApi public constructor(
    public val reward: AdRewardConfiguration?,
    public val moreRewards: List<AdRewardConfiguration>,
) {
    public companion object {
        /** Configuration resolved successfully with no reward configured for this ad unit. */
        @OptIn(InternalRevenueCatApi::class)
        public val NO_CONFIGURED_REWARD: ConfiguredAdRewards = ConfiguredAdRewards(
            reward = null,
            moreRewards = emptyList(),
        )
    }
}
