package com.revenuecat.purchases.kmp.models

import com.revenuecat.purchases.kmp.InternalRevenueCatApi
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@OptIn(InternalRevenueCatApi::class)
class ConfiguredAdRewardsTest {
    @Test
    fun `resolved absence has no primary or additional rewards`() {
        val rewards = ConfiguredAdRewards.NO_CONFIGURED_REWARD
        assertNull(rewards.reward)
        assertEquals(emptyList(), rewards.moreRewards)
        assertEquals(ConfiguredAdRewards(null, emptyList()), rewards)
    }

    @Test
    fun `value equality includes primary and ordered additional rewards`() {
        val rewards = ConfiguredAdRewards(
            AdRewardConfiguration.VirtualCurrency("coins", 10),
            listOf(AdRewardConfiguration.Entitlement("pro", 30.minutes), AdRewardConfiguration.UnsupportedReward),
        )
        val sameRewards = ConfiguredAdRewards(
            AdRewardConfiguration.VirtualCurrency("coins", 10),
            listOf(AdRewardConfiguration.Entitlement("pro", 1800.seconds), AdRewardConfiguration.UnsupportedReward),
        )
        assertEquals(rewards, sameRewards)
        assertEquals(rewards.hashCode(), sameRewards.hashCode())
        assertNotEquals(
            rewards,
            ConfiguredAdRewards(AdRewardConfiguration.VirtualCurrency("coins", 20), rewards.moreRewards),
        )
        assertNotEquals(rewards, ConfiguredAdRewards(rewards.reward, rewards.moreRewards.reversed()))
        assertNotEquals(rewards, ConfiguredAdRewards(rewards.reward, emptyList()))
    }

    @Test
    fun `duration composes with Kotlin time and exposes seconds`() {
        val reward = AdRewardConfiguration.Entitlement("pro", 30.minutes)
        assertEquals(30.minutes, reward.duration)
        assertEquals(1800L, reward.durationInSeconds)
    }
}
