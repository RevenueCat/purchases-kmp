package com.revenuecat.purchases.kmp.sample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.revenuecat.purchases.kmp.Purchases
import com.revenuecat.purchases.kmp.ktx.awaitAdRewards
import com.revenuecat.purchases.kmp.models.AdRewardConfiguration
import com.revenuecat.purchases.kmp.models.ConfiguredAdRewards

@Composable
internal fun ConfiguredAdRewardsCard(adUnitId: String) {
    var lookup by remember(adUnitId) { mutableIntStateOf(0) }
    var isLoading by remember(adUnitId) { mutableStateOf(true) }
    var rewards by remember(adUnitId) { mutableStateOf<ConfiguredAdRewards?>(null) }

    LaunchedEffect(adUnitId, lookup) {
        isLoading = true
        rewards = Purchases.sharedInstance.awaitAdRewards(adUnitId)
        isLoading = false
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Expected rewards", style = MaterialTheme.typography.subtitle2)
            Text(adUnitId, style = MaterialTheme.typography.body2)
            Text(
                text = if (isLoading) "Looking up rewards…" else rewards.description(),
                style = MaterialTheme.typography.body1,
            )
            Text(
                "Configured rewards are for display. Earned rewards are reported separately.",
                style = MaterialTheme.typography.body2,
            )
            TextButton(onClick = { lookup++ }, enabled = !isLoading) {
                Text("Look up again")
            }
        }
    }
}

private fun ConfiguredAdRewards?.description(): String {
    val primary = this?.reward
    return when {
        this == null -> "Reward configuration unavailable. You can still load and show an ad."
        primary == null -> "No rewards configured for this ad unit."
        else -> buildList {
            add("Primary: ${primary.description()}")
            moreRewards.forEachIndexed { index, reward ->
                add("Additional ${index + 1}: ${reward.description()}")
            }
        }.joinToString("\n")
    }
}

private fun AdRewardConfiguration.description(): String = when (this) {
    is AdRewardConfiguration.VirtualCurrency -> "$amount $code"
    is AdRewardConfiguration.Entitlement -> "$identifier for $durationInSeconds seconds"
    else -> "Unsupported reward"
}
