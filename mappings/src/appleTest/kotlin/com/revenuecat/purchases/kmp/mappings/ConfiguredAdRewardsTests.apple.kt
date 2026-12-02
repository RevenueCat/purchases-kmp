package com.revenuecat.purchases.kmp.mappings

import com.revenuecat.purchases.kmp.InternalRevenueCatApi
import com.revenuecat.purchases.kmp.models.AdRewardConfiguration
import com.revenuecat.purchases.kmp.models.ConfiguredAdRewards
import com.revenuecat.purchases.kn.core.additional.ConfiguredRewardKindEntitlement
import com.revenuecat.purchases.kn.core.additional.ConfiguredRewardKindUnsupportedReward
import com.revenuecat.purchases.kn.core.additional.ConfiguredRewardKindVirtualCurrency
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.time.Duration.Companion.seconds
import com.revenuecat.purchases.kn.core.additional.AdRewardConfiguration as AppleAdRewardConfiguration
import com.revenuecat.purchases.kn.core.additional.ConfiguredAdRewards as AppleConfiguredAdRewards

@OptIn(InternalRevenueCatApi::class)
class ConfiguredAdRewardsTests {
    @Test
    fun `maps and snapshots primary and ordered additional rewards across Swift interop`() {
        val primary = AppleAdRewardConfiguration(ConfiguredRewardKindVirtualCurrency, "coins", 10, null, 0.0)
        val entitlement = AppleAdRewardConfiguration(ConfiguredRewardKindEntitlement, null, 0, "pro", 1800.0)
        val unknown = AppleAdRewardConfiguration(ConfiguredRewardKindUnsupportedReward, null, 0, null, 0.0)
        val additional = mutableListOf(entitlement, unknown)
        val result = assertNotNull(
            AppleConfiguredAdRewards(primary, additional).toConfiguredAdRewards(),
        )
        val originalHashCode = result.hashCode()
        additional.clear()
        assertEquals(AdRewardConfiguration.VirtualCurrency("coins", 10), result.reward)
        assertEquals(AdRewardConfiguration.Entitlement("pro", 1800.seconds), result.moreRewards[0])
        assertSame(AdRewardConfiguration.UnsupportedReward, result.moreRewards[1])
        assertEquals(2, result.moreRewards.size)
        assertEquals(originalHashCode, result.hashCode())
    }

    @Test
    fun `preserves resolved absence`() {
        assertSame(
            ConfiguredAdRewards.NO_CONFIGURED_REWARD,
            AppleConfiguredAdRewards(null, emptyList<AppleAdRewardConfiguration>()).toConfiguredAdRewards(),
        )
    }

    @Test
    fun `unrepresentable Apple currency amount stays unsupported without wrapping`() {
        val reward = AppleAdRewardConfiguration(
            ConfiguredRewardKindVirtualCurrency, "coins", Int.MAX_VALUE.toLong() + 1, null, 0.0,
        )
        assertSame(
            AdRewardConfiguration.UnsupportedReward,
            AppleConfiguredAdRewards(reward, emptyList<AppleAdRewardConfiguration>()).toConfiguredAdRewards()?.reward,
        )
    }

    @Test
    fun `invalid duration stays unsupported without throwing`() {
        val durations = listOf(
            Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, 0.0, -1.0, Double.MAX_VALUE, 1e-20,
        )
        durations.forEach { duration ->
            val reward = AppleAdRewardConfiguration(ConfiguredRewardKindEntitlement, null, 0, "pro", duration)
            val result = AppleConfiguredAdRewards(reward, emptyList<AppleAdRewardConfiguration>())
                .toConfiguredAdRewards()
            assertSame(AdRewardConfiguration.UnsupportedReward, result?.reward)
        }
    }

    @Test
    fun `invalid reward fields stay unsupported in their original positions`() {
        val primary = AppleAdRewardConfiguration(ConfiguredRewardKindVirtualCurrency, "coins", 10, null, 0.0)
        val invalidRewards = listOf(
            AppleAdRewardConfiguration(ConfiguredRewardKindVirtualCurrency, null, 10, null, 0.0),
            AppleAdRewardConfiguration(ConfiguredRewardKindVirtualCurrency, "", 10, null, 0.0),
            AppleAdRewardConfiguration(ConfiguredRewardKindVirtualCurrency, "coins", 0, null, 0.0),
            AppleAdRewardConfiguration(ConfiguredRewardKindVirtualCurrency, "coins", -1, null, 0.0),
            AppleAdRewardConfiguration(ConfiguredRewardKindEntitlement, null, 0, null, 1.0),
            AppleAdRewardConfiguration(ConfiguredRewardKindEntitlement, null, 0, "", 1.0),
        )
        val result = assertNotNull(AppleConfiguredAdRewards(primary, invalidRewards + primary).toConfiguredAdRewards())
        val expectedPrimary = AdRewardConfiguration.VirtualCurrency("coins", 10)
        assertEquals(expectedPrimary, result.reward)
        assertEquals(
            invalidRewards.map { AdRewardConfiguration.UnsupportedReward } + expectedPrimary,
            result.moreRewards,
        )
    }

    @Test
    fun `additional rewards without a primary are unavailable`() {
        val additional = AppleAdRewardConfiguration(ConfiguredRewardKindVirtualCurrency, "coins", 10, null, 0.0)
        assertNull(AppleConfiguredAdRewards(null, listOf(additional)).toConfiguredAdRewards())
    }
}
