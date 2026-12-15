@file:JvmName("FormMoneyFieldKt")
@file:JvmMultifileClass

package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.input.KeyboardType
import io.github.ahmadrahahleh91.formx.FormKey
import io.github.ahmadrahahleh91.formx.ValidationError
import io.github.ahmadrahahleh91.formx.compose.ComposeFieldState
import io.github.ahmadrahahleh91.formx.compose.FormValueSaversBuilder
import kotlin.jvm.JvmMultifileClass
import kotlin.jvm.JvmName

/** A currency amount stored in minor units, avoiding floating-point precision errors. */
public data class FormMoney(
    public val amountMinor: Long,
    public val currencyCode: String,
) {
    init {
        require(currencyCode.length == 3) { "currencyCode must be an ISO 4217 code." }
    }
}

/** Registers save/restore support for [FormMoney] in `rememberSaveableFormState`. */
public fun FormValueSaversBuilder.money(key: FormKey<FormMoney?>) {
    value(
        key = key,
        save = { amount -> amount?.let { listOf(it.amountMinor, it.currencyCode) } },
        restore = { saved ->
            (saved as List<*>?)?.let { FormMoney(it[0] as Long, it[1] as String) }
        },
    )
}


internal expect fun currencyFractionDigits(currencyCode: String): Int

/** A decimal money input that writes exact [FormMoney.amountMinor] values into the form. */
@Composable
public fun FormMoneyField(
    field: ComposeFieldState<FormMoney?>,
    currencyCode: String,
    modifier: Modifier = Modifier,
    minimumMinor: Long? = null,
    maximumMinor: Long? = null,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
) {
    require(minimumMinor == null || maximumMinor == null || minimumMinor <= maximumMinor) {
        "minimumMinor cannot be greater than maximumMinor."
    }
    val fractionDigits = currencyFractionDigits(currencyCode)
    val textState =
        rememberTextFieldState(field.value?.toEditableMoneyText(fractionDigits).orEmpty())
    var parseError by remember(field, currencyCode) { mutableStateOf<ValidationError?>(null) }

    LaunchedEffect(field.value, currencyCode) {
        val external = field.value?.toEditableMoneyText(fractionDigits).orEmpty()
        if (
            textState.text.toString() != external &&
                parseFormMoney(textState.text.toString(), currencyCode) != field.value
        ) {
            textState.edit { replace(0, length, external) }
        }
    }
    LaunchedEffect(textState, field, currencyCode, minimumMinor, maximumMinor) {
        snapshotFlow { textState.text.toString() }
            .collect { candidate ->
                val parsed = parseFormMoney(candidate, currencyCode)
                parseError =
                    when {
                        candidate.isBlank() -> null
                        parsed == null -> ValidationError("invalidAmount")
                        minimumMinor != null && parsed.amountMinor < minimumMinor ->
                            ValidationError("minAmount", mapOf("minimum" to "${FormMoney(minimumMinor, currencyCode).toEditableMoneyText(fractionDigits)} $currencyCode"))
                        maximumMinor != null && parsed.amountMinor > maximumMinor ->
                            ValidationError("maxAmount", mapOf("maximum" to "${FormMoney(maximumMinor, currencyCode).toEditableMoneyText(fractionDigits)} $currencyCode"))
                        else -> null
                    }
                if (parseError == null) {
                    field.clearInputErrors()
                    if (parsed != field.value) field.update(parsed)
                } else {
                    field.setInputErrors(requireNotNull(parseError))
                }
            }
    }

    val error = parseError ?: field.validation.errors.values.firstOrNull()
    val metadata = field.metadata
    Box(modifier = modifier, propagateMinConstraints = true) {
        OutlinedTextField(
            state = textState,
            enabled = field.isEnabled,
            modifier = Modifier.onFocusChanged { field.setFocused(it.isFocused) },
            isError = field.isTouched && error != null,
            label = textFieldLabel(label, metadata.label),
            placeholder = placeholder ?: metadata.placeholder?.let { text -> { Text(text) } },
            prefix = { Text(currencyCode) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            supportingText =
                supportingText
                    ?: if (field.isTouched && error != null) {
                        { Text(formXErrorMessage(error)) }
                    } else {
                        metadata.description?.let { text -> { Text(text) } }
                    },
            lineLimits = TextFieldLineLimits.SingleLine,
        )
    }
}


private fun FormMoney.toEditableMoneyText(fractionDigits: Int): String {
    val string = amountMinor.toString()
    if (fractionDigits == 0) return string
    val negative = string.startsWith('-')
    val digits = string.removePrefix("-").padStart(fractionDigits + 1, '0')
    val whole = digits.dropLast(fractionDigits)
    val decimals = digits.takeLast(fractionDigits).trimEnd('0')
    return (if (negative) "-" else "") + whole + if (decimals.isEmpty()) "" else ".$decimals"
}

/** Parses a decimal amount into exact minor units, rejecting overflow and excessive precision. */
public fun parseFormMoney(value: String, currencyCode: String): FormMoney? {
    val digits = currencyFractionDigits(currencyCode)
    val normalized = value.trim().replace(',', '.')
    if (normalized.isEmpty()) return null
    val negative = normalized.startsWith('-')
    val unsigned = normalized.removePrefix("-").removePrefix("+")
    val parts = unsigned.split('.')
    if (parts.size > 2 || parts.any { it.any { char -> !char.isDigit() } }) return null
    if (parts.all { it.isEmpty() }) return null
    val integer = parts[0].ifEmpty { "0" }
    val fractional = parts.getOrElse(1) { "" }
    if (fractional.drop(digits).any { it != '0' }) return null
    val allDigits = integer + fractional.take(digits).padEnd(digits, '0')
    val signed = (if (negative) "-" else "") + allDigits.trimStart('0').ifEmpty { "0" }
    return signed.toLongOrNull()?.let { FormMoney(it, currencyCode) }
}
