package com.revenuecat.purchases.kmp.mappings

import com.revenuecat.purchases.kmp.InternalRevenueCatApi
import com.revenuecat.purchases.kmp.models.AdRewardConfiguration
import com.revenuecat.purchases.kmp.models.ConfiguredAdRewards
import com.revenuecat.purchases.ads.AdRewardConfiguration as AndroidAdRewardConfiguration
import com.revenuecat.purchases.ads.ConfiguredAdRewards as AndroidConfiguredAdRewards

/** Maps native Android configured rewards without maintaining another configuration cache. */
@InternalRevenueCatApi
public fun AndroidConfiguredAdRewards.toConfiguredAdRewards(): ConfiguredAdRewards? {
    val primary = reward
    val additional = moreRewards
    if (primary == null) return ConfiguredAdRewards.NO_CONFIGURED_REWARD.takeIf { additional.isEmpty() }
    return ConfiguredAdRewards(primary.toAdRewardConfiguration(), additional.map { it.toAdRewardConfiguration() })
}

@OptIn(InternalRevenueCatApi::class)
private fun AndroidAdRewardConfiguration.toAdRewardConfiguration(): AdRewardConfiguration = when (this) {
    is AndroidAdRewardConfiguration.VirtualCurrency -> {
        if (code.isNotEmpty() && amount > 0) {
            AdRewardConfiguration.VirtualCurrency(code, amount)
        } else {
            AdRewardConfiguration.UnsupportedReward
        }
    }
    is AndroidAdRewardConfiguration.Entitlement -> {
        if (identifier.isNotEmpty() && duration.isPositive() && duration.isFinite()) {
            AdRewardConfiguration.Entitlement(identifier, duration)
        } else {
            AdRewardConfiguration.UnsupportedReward
        }
    }
    else -> AdRewardConfiguration.UnsupportedReward
}
