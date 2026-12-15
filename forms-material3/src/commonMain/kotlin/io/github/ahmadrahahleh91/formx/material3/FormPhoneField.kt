package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.ahmadrahahleh91.formx.FormKey
import io.github.ahmadrahahleh91.formx.ValidationError
import io.github.ahmadrahahleh91.formx.Validator
import io.github.ahmadrahahleh91.formx.compose.ComposeFieldState
import io.github.ahmadrahahleh91.formx.compose.FormValueSaversBuilder

/** A country identity and dialing code displayed by [FormPhoneField]. */
public data class FormPhoneCountry(
    public val isoCode: String,
    public val dialingCode: String,
    public val label: String,
) {
    init {
        require(isoCode.length == 2) { "isoCode must use ISO 3166-1 alpha-2 format." }
        require(dialingCode.startsWith('+')) { "dialingCode must start with '+'." }
    }
}

/** A typed phone number, stored without visual mask characters. */
public data class FormPhoneNumber(
    public val countryIsoCode: String,
    public val dialingCode: String,
    public val nationalNumber: String,
) {
    init {
        require(countryIsoCode.length == 2) { "countryIsoCode must use ISO 3166-1 alpha-2 format." }
        require(dialingCode.startsWith('+')) { "dialingCode must start with '+'." }
        require(nationalNumber.all(Char::isDigit)) { "nationalNumber must contain only digits." }
    }

    /** E.164-style representation suitable for an application API mapping. */
    public val internationalNumber: String
        get() = "$dialingCode$nationalNumber"
}

/** A compact default country list; applications may pass their own complete list. */
public val DefaultFormPhoneCountries: List<FormPhoneCountry> =
    listOf(
        FormPhoneCountry("JO", "+962", "Jordan (+962)"),
        FormPhoneCountry("SA", "+966", "Saudi Arabia (+966)"),
        FormPhoneCountry("AE", "+971", "United Arab Emirates (+971)"),
        FormPhoneCountry("US", "+1", "United States (+1)"),
        FormPhoneCountry("GB", "+44", "United Kingdom (+44)"),
    )

/** Registers save/restore support for nullable [FormPhoneNumber] values. */
public fun FormValueSaversBuilder.phoneNumber(key: FormKey<FormPhoneNumber?>) {
    value(
        key = key,
        save = { phone ->
            phone?.let { listOf(it.countryIsoCode, it.dialingCode, it.nationalNumber) }
        },
        restore = { saved ->
            (saved as List<*>?)?.let {
                FormPhoneNumber(it[0] as String, it[1] as String, it[2] as String)
            }
        },
    )
}

/** Produces a synchronous phone-number validator that keeps country-specific policy app-owned. */
public fun phoneNumber(minimumNationalDigits: Int = 7): Validator<FormPhoneNumber?> {
    require(minimumNationalDigits > 0) { "minimumNationalDigits must be greater than zero." }
    return Validator { number ->
        if (number == null || number.nationalNumber.length < minimumNationalDigits) {
            ValidationError("invalidPhoneNumber")
        } else null
    }
}

/** A typed phone field with custom country selection and digit-only national-number input. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun FormPhoneField(
    field: ComposeFieldState<FormPhoneNumber?>,
    modifier: Modifier = Modifier,
    countries: List<FormPhoneCountry> = DefaultFormPhoneCountries,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
) {
    require(countries.isNotEmpty()) { "countries must not be empty." }
    var isCountryPickerOpen by rememberSaveable { mutableStateOf(false) }
    var country by
        remember(field, countries) {
            mutableStateOf(
                countries.firstOrNull { it.isoCode == field.value?.countryIsoCode }
                    ?: countries.first()
            )
        }
    val textState = rememberTextFieldState(field.value?.nationalNumber.orEmpty())
    val error = field.validation.errors.values.firstOrNull()
    val metadata = field.metadata

    LaunchedEffect(field.value) {
        val value = field.value
        countries.firstOrNull { it.isoCode == value?.countryIsoCode }?.let { country = it }
        if (textState.text.toString() != value?.nationalNumber.orEmpty()) {
            textState.edit { replace(0, length, value?.nationalNumber.orEmpty()) }
        }
    }
    LaunchedEffect(textState, country, field) {
        snapshotFlow { textState.text.toString() }
            .collect { number ->
                if (number.isNotEmpty()) {
                    val phone = FormPhoneNumber(country.isoCode, country.dialingCode, number)
                    if (phone != field.value) field.update(phone)
                } else if (field.value != null) {
                    field.update(null)
                }
            }
    }

    Column(modifier = modifier) {
        OutlinedTextField(
            state = textState,
            enabled = field.isEnabled,
            modifier = Modifier.fillMaxWidth().onFocusChanged { field.setFocused(it.isFocused) },
            label = textFieldLabel(label, metadata.label),
            placeholder = placeholder ?: metadata.placeholder?.let { text -> { Text(text) } },
            prefix = {
                Text(
                    country.dialingCode,
                    modifier =
                        Modifier.clickable { isCountryPickerOpen = true }.padding(end = 4.dp),
                )
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            inputTransformation =
                InputTransformation {
                    val digits = asCharSequence().filter(Char::isDigit)
                    if (digits != asCharSequence().toString()) replace(0, length, digits)
                },
            isError = field.isTouched && error != null,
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
    if (isCountryPickerOpen) {
        ModalBottomSheet(onDismissRequest = { isCountryPickerOpen = false }) {
            countries.forEach { option ->
                ListItem(
                    headlineContent = { Text(option.label) },
                    modifier =
                        Modifier.fillMaxWidth().clickable {
                            country = option
                            textState.text.toString().takeIf(String::isNotEmpty)?.let { number ->
                                field.update(
                                    FormPhoneNumber(option.isoCode, option.dialingCode, number)
                                )
                            }
                            field.markTouched()
                            isCountryPickerOpen = false
                        },
                )
            }
        }
    }
}
