package com.revenuecat.purchases.kmp.mappings;

import com.revenuecat.purchases.ads.AdRewardConfiguration;
import com.revenuecat.purchases.ads.ConfiguredAdRewards;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

public class ConfiguredAdRewardsMappingTest {
    @Test
    public void mapsAndSnapshotsNativePrimaryAndOrderedAdditionalRewards() {
        // Native model constructors are internal to Kotlin, but are accessible to Java test fixtures.
        List<AdRewardConfiguration> nativeValues = new ArrayList<>(
            Arrays.asList(
                new AdRewardConfiguration.VirtualCurrency("coins", 10),
                AdRewardConfiguration.UnsupportedReward.INSTANCE,
                new AdRewardConfiguration.VirtualCurrency("gems", 2)
            )
        );
        ConfiguredAdRewards nativeRewards = new ConfiguredAdRewards(nativeValues);
        com.revenuecat.purchases.kmp.models.ConfiguredAdRewards result =
            ConfiguredAdRewards_androidKt.toConfiguredAdRewards(nativeRewards);
        int originalHashCode = result.hashCode();
        nativeValues.clear();

        assertEquals(
            new com.revenuecat.purchases.kmp.models.AdRewardConfiguration.VirtualCurrency("coins", 10),
            result.getReward()
        );
        assertSame(
            com.revenuecat.purchases.kmp.models.AdRewardConfiguration.UnsupportedReward.INSTANCE,
            result.getMoreRewards().get(0)
        );
        assertEquals(
            new com.revenuecat.purchases.kmp.models.AdRewardConfiguration.VirtualCurrency("gems", 2),
            result.getMoreRewards().get(1)
        );
        assertEquals(2, result.getMoreRewards().size());
        assertEquals(originalHashCode, result.hashCode());
    }

    @Test
    public void preservesResolvedAbsence() {
        assertSame(
            com.revenuecat.purchases.kmp.models.ConfiguredAdRewards.Companion.getNO_CONFIGURED_REWARD(),
            ConfiguredAdRewards_androidKt.toConfiguredAdRewards(new ConfiguredAdRewards(Collections.emptyList()))
        );
    }

    @Test
    public void preservesInvalidRewardPositionsWithoutThrowing() {
        ConfiguredAdRewards nativeRewards = new ConfiguredAdRewards(
            Arrays.asList(
                new AdRewardConfiguration.VirtualCurrency("", 10),
                new AdRewardConfiguration.VirtualCurrency("coins", 0),
                new AdRewardConfiguration.VirtualCurrency("coins", -1),
                new AdRewardConfiguration.VirtualCurrency("gems", 2)
            )
        );
        com.revenuecat.purchases.kmp.models.ConfiguredAdRewards result =
            ConfiguredAdRewards_androidKt.toConfiguredAdRewards(nativeRewards);

        assertSame(
            com.revenuecat.purchases.kmp.models.AdRewardConfiguration.UnsupportedReward.INSTANCE,
            result.getReward()
        );
        assertEquals(
            Arrays.asList(
                com.revenuecat.purchases.kmp.models.AdRewardConfiguration.UnsupportedReward.INSTANCE,
                com.revenuecat.purchases.kmp.models.AdRewardConfiguration.UnsupportedReward.INSTANCE,
                new com.revenuecat.purchases.kmp.models.AdRewardConfiguration.VirtualCurrency("gems", 2)
            ),
            result.getMoreRewards()
        );
    }
}
