package com.revenuecat.maestro.e2e

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.revenuecat.purchases.kmp.Purchases
import com.revenuecat.purchases.kmp.models.Offering
import com.revenuecat.purchases.kmp.ui.revenuecatui.FlowEvent
import com.revenuecat.purchases.kmp.ui.revenuecatui.Paywall
import com.revenuecat.purchases.kmp.ui.revenuecatui.PaywallListener
import com.revenuecat.purchases.kmp.ui.revenuecatui.PaywallOptions
import kotlinx.coroutines.delay

@Composable
fun EmbeddedFlowDismissalScreen() {
    var offering by remember { mutableStateOf<Offering?>(null) }
    var setupError by remember { mutableStateOf<String?>(null) }
    var showPaywall by remember { mutableStateOf(false) }
    var sawFlowStep by remember { mutableStateOf(false) }
    var sawImpression by remember { mutableStateOf(false) }
    var removed by remember { mutableStateOf(false) }
    var settled by remember { mutableStateOf(false) }
    var flowCloses by remember { mutableStateOf(0) }
    var paywallCloses by remember { mutableStateOf(0) }
    val flowListener = remember {
        object : PaywallListener {
            override fun onFlowEvent(event: FlowEvent) {
                val type = event.getProperty(FlowEvent.Keys.EVENT_TYPE)
                when (type) {
                    FlowEvent.EventTypes.FLOW_STEP_STARTED -> sawFlowStep = true
                    FlowEvent.EventTypes.PAYWALL_IMPRESSION -> sawImpression = true
                    FlowEvent.EventTypes.FLOW_CLOSE -> flowCloses++
                    FlowEvent.EventTypes.PAYWALL_CLOSE -> paywallCloses++
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        Purchases.sharedInstance.getOfferings(
            onError = { setupError = "Flow setup failed: ${it.message}" },
            onSuccess = { offerings ->
                offering = offerings["default_workflows"]
                if (offering == null) {
                    setupError = "Flow setup failed: default_workflows offering unavailable"
                }
            },
        )
    }

    LaunchedEffect(removed) {
        if (removed) {
            delay(1_000)
            settled = true
        }
    }

    Column(Modifier.fillMaxSize()) {
        val flowOffering = offering
        when {
            setupError != null -> Text(setupError.orEmpty())
            settled -> Text("Flow close: $flowCloses, paywall close: $paywallCloses")
            removed -> Text("Embedded Flow removed")
            showPaywall && flowOffering != null -> {
                if (sawFlowStep) {
                    Text("Flow step started")
                }
                if (sawFlowStep && sawImpression) {
                    Button(onClick = {
                        showPaywall = false
                        removed = true
                    }) { Text("Remove embedded Flow") }
                }
                Box(Modifier.weight(1f)) {
                    val options = remember(flowOffering) {
                        PaywallOptions(dismissRequest = { showPaywall = false }) {
                            this.offering = flowOffering
                            listener = flowListener
                        }
                    }
                    Paywall(options)
                }
            }
            flowOffering != null -> Button(onClick = { showPaywall = true }) { Text("Open embedded Flow") }
            else -> Text("Loading Flow offering")
        }
    }
}
