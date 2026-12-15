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
import io.github.ahmadrahahleh91.formx.ValidationError
import io.github.ahmadrahahleh91.formx.compose.ComposeFieldState

/**
 * An outlined numeric text field backed by a typed nullable [Int] form value.
 *
 * Invalid intermediate text stays in the input while the form keeps its last valid value. The
 * component exposes `invalidNumber`, `min`, and `max` errors alongside normal field validators.
 */
@Composable
public fun FormNumberTextField(
    field: ComposeFieldState<Int?>,
    modifier: Modifier = Modifier,
    minimum: Int? = null,
    maximum: Int? = null,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
) {
    require(minimum == null || maximum == null || minimum <= maximum) {
        "minimum cannot be greater than maximum."
    }
    var parseError by remember(field) { mutableStateOf<ValidationError?>(null) }
    val textState = rememberTextFieldState(field.value?.toString().orEmpty())

    LaunchedEffect(field.value) {
        val externalValue = field.value?.toString().orEmpty()
        if (
            textState.text.toString().toIntOrNull() != field.value &&
                textState.text.toString() != externalValue
        ) {
            textState.edit { replace(0, length, externalValue) }
        }
    }
    LaunchedEffect(textState, field, minimum, maximum) {
        snapshotFlow { textState.text.toString() }
            .collect { candidate ->
                val parsed = candidate.toIntOrNull()
                parseError =
                    when {
                        candidate.isBlank() -> null
                        parsed == null -> ValidationError("invalidNumber")
                        minimum != null && parsed < minimum -> ValidationError("min", mapOf("minimum" to minimum))
                        maximum != null && parsed > maximum -> ValidationError("max", mapOf("maximum" to maximum))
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
    val validationError = field.validation.errors.values.firstOrNull()
    val error = parseError ?: validationError
    val showError = field.isTouched && error != null
    val metadata = field.metadata

    Box(modifier = modifier, propagateMinConstraints = true) {
        OutlinedTextField(
            state = textState,
            enabled = field.isEnabled,
            modifier = Modifier.onFocusChanged { focus -> field.setFocused(focus.isFocused) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = showError,
            label = textFieldLabel(label, metadata.label),
            placeholder = placeholder ?: metadata.placeholder?.let { text -> { Text(text) } },
            supportingText =
                supportingText
                    ?: if (showError) {
                        { Text(formXErrorMessage(error)) }
                    } else {
                        metadata.description?.let { text -> { Text(text) } }
                    },
            lineLimits = TextFieldLineLimits.SingleLine,
        )
    }
}
