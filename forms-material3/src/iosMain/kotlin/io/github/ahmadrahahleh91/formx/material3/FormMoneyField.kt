package io.github.ahmadrahahleh91.formx.material3

import platform.Foundation.NSDecimalNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterCurrencyStyle

internal actual fun currencyFractionDigits(currencyCode: String): Int {
    require(currencyCode.length == 3) { "currencyCode must be an ISO 4217 code." }
    val formatter = NSNumberFormatter().apply {
        numberStyle = NSNumberFormatterCurrencyStyle
        this.currencyCode = currencyCode
    }
    return formatter.maximumFractionDigits.toInt().coerceIn(0, 9)
}

/** Formats a money amount in the current Apple locale without converting it to a Double. */
public fun formatFormMoney(money: FormMoney): String {
    val decimals = currencyFractionDigits(money.currencyCode)
    val digits = money.amountMinor.toString().removePrefix("-").padStart(decimals + 1, '0')
    val numeric = if (decimals == 0) digits else digits.dropLast(decimals) + "." + digits.takeLast(decimals)
    val signed = if (money.amountMinor < 0) "-" + numeric else numeric
    val formatter = NSNumberFormatter().apply {
        numberStyle = NSNumberFormatterCurrencyStyle
        currencyCode = money.currencyCode
        minimumFractionDigits = decimals.toULong()
        maximumFractionDigits = decimals.toULong()
    }
    return formatter.stringFromNumber(NSDecimalNumber(string = signed)) ?: "${money.currencyCode} $signed"
}
