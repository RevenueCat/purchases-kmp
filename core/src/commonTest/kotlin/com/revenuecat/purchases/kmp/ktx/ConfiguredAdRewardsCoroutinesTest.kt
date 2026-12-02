package com.revenuecat.purchases.kmp.ktx

import com.revenuecat.purchases.kmp.models.ConfiguredAdRewards
import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine
import kotlin.test.Test
import kotlin.test.assertSame
import kotlin.test.assertTrue

class ConfiguredAdRewardsCoroutinesTest {
    @Test
    fun `native callback preserves unavailable versus confirmed absence`() {
        val lookup: suspend () -> Unit = {
            listOf(null, ConfiguredAdRewards.NO_CONFIGURED_REWARD).forEach { result ->
                assertSame(result, awaitAdRewardsResult { callback -> callback(result) })
            }
        }
        var completed = false
        lookup.startCoroutine(Continuation(EmptyCoroutineContext) { result ->
            result.getOrThrow()
            completed = true
        })
        assertTrue(completed)
    }
}
