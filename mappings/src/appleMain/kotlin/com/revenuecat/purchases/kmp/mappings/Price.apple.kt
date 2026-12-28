package com.revenuecat.purchases.kmp.mappings

import com.revenuecat.purchases.kmp.models.Price
import platform.Foundation.NSDecimalNumber
import platform.Foundation.NSDecimalNumberHandler
import platform.Foundation.NSRoundingMode
import com.revenuecat.purchases.kn.core.RCStoreProduct
import com.revenuecat.purchases.kn.core.RCStoreProductDiscount
import com.revenuecat.purchases.kn.core.price

internal fun RCStoreProduct.toPrice(): Price =
    Price(
        formatted = localizedPriceString(),
        amountMicros = price().toMicros(),
        currencyCode = currencyCodeOrUsd(),
    )

internal fun RCStoreProduct.currencyCodeOrUsd(): String =
    currencyCode() ?: priceFormatter()?.currencyCode() ?: "USD" // FIXME revisit

internal fun RCStoreProductDiscount.toPrice(): Price =
    Price(
        formatted = localizedPriceString(),
        amountMicros = price().toMicros(),
        currencyCode = currencyCodeOrUsd(),
    )

internal fun RCStoreProductDiscount.currencyCodeOrUsd(): String =
    currencyCode() ?: "USD" // FIXME revisit


/**
 * Returns a non-null Price only if all provided arguments are non-null.
 */
internal fun priceOrNull(
    currencyCode: String,
    formatted: String?,
    amountDecimal: NSDecimalNumber?
): Price? = priceOrNull(
    currencyCode = currencyCode,
    formatted = formatted,
    amountMicros = amountDecimal?.toMicros()
)

/**
 * Returns a non-null Price only if all provided arguments are non-null.
 */
internal fun priceOrNull(
    currencyCode: String,
    formatted: String?,
    amountMicros: Long?
): Price? =
    formatted?.let {
        amountMicros?.let {
            Price(
                formatted = formatted,
                amountMicros = amountMicros,
                currencyCode = currencyCode,
            )
        }
    }

// longLongValue returns garbage for decimals with many digits, such as 119989999.99999997952.
private fun NSDecimalNumber.toMicros(): Long =
    decimalNumberByMultiplyingByPowerOf10(6)
        .decimalNumberByRoundingAccordingToBehavior(wholeNumberRounding)
        .longLongValue

private val wholeNumberRounding = NSDecimalNumberHandler(
    roundingMode = NSRoundingMode.NSRoundPlain,
    scale = 0,
    raiseOnExactness = false,
    raiseOnOverflow = false,
    raiseOnUnderflow = false,
    raiseOnDivideByZero = false,
)
