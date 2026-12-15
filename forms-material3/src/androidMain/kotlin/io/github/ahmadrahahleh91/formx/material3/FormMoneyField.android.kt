@file:JvmName("FormMoneyFieldKt")
@file:JvmMultifileClass

package io.github.ahmadrahahleh91.formx.material3

import java.math.BigDecimal
import java.util.Currency
import java.util.Locale

/** Formats a money value using the default locale while retaining exact minor-unit storage. */
public fun formatFormMoney(money: FormMoney, locale: Locale = Locale.getDefault()): String {
    val currency = Currency.getInstance(money.currencyCode)
    val fractionDigits = currency.defaultFractionDigits.coerceAtLeast(0)
    val scale = BigDecimal.TEN.pow(fractionDigits)
    return java.text.NumberFormat.getCurrencyInstance(locale)
        .apply { this.currency = currency }
        .format(BigDecimal.valueOf(money.amountMinor).divide(scale))
}


internal actual fun currencyFractionDigits(currencyCode: String): Int =
    Currency.getInstance(currencyCode).defaultFractionDigits.coerceAtLeast(0)
