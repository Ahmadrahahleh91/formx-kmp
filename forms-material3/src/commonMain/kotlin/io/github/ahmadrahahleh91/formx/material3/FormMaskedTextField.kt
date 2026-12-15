package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import io.github.ahmadrahahleh91.formx.compose.ComposeFieldState

/**
 * A reusable mask whose `#` positions accept digits and whose remaining characters are literals.
 */
public data class FormInputMask(public val pattern: String) {
    init {
        require('#' in pattern) { "A mask must contain at least one '#' placeholder." }
    }

    /** Removes mask literals and retains at most the supported number of digits. */
    public fun normalize(value: String): String = value.filter(Char::isDigit).take(slotCount)

    /**
     * Formats a normalized value for presentation without changing the value stored in form state.
     */
    public fun format(value: String): String {
        val digits = normalize(value)
        var digitIndex = 0
        return buildString {
            pattern.forEach { character ->
                if (character == '#') {
                    if (digitIndex < digits.length) append(digits[digitIndex++]) else return@forEach
                } else if (digitIndex > 0 && digitIndex < digits.length) {
                    append(character)
                }
            }
        }
    }

    private val slotCount: Int
        get() = pattern.count { it == '#' }
}

/** An outlined text field that stores an unformatted string while presenting [mask] to the user. */
@Composable
public fun FormMaskedTextField(
    field: ComposeFieldState<String>,
    mask: FormInputMask,
    modifier: Modifier = Modifier,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
) {
    val textState = rememberBoundTextFieldState(field)
    val error = field.validation.errors.values.firstOrNull()
    val showError = field.isTouched && error != null
    val metadata = field.metadata
    Box(modifier = modifier, propagateMinConstraints = true) {
        OutlinedTextField(
            state = textState,
            enabled = field.isEnabled,
            modifier = Modifier.onFocusChanged { focus -> field.setFocused(focus.isFocused) },
            isError = showError,
            label = textFieldLabel(label, metadata.label),
            placeholder = placeholder ?: metadata.placeholder?.let { value -> { Text(value) } },
            supportingText =
                supportingText
                    ?: if (showError) {
                        { Text(formXErrorMessage(error)) }
                    } else {
                        metadata.description?.let { value -> { Text(value) } }
                    },
            inputTransformation =
                InputTransformation {
                    val normalized = mask.normalize(asCharSequence().toString())
                    if (normalized != asCharSequence().toString()) replace(0, length, normalized)
                },
            outputTransformation =
                OutputTransformation {
                    val formatted = mask.format(asCharSequence().toString())
                    if (formatted != asCharSequence().toString()) replace(0, length, formatted)
                },
            lineLimits = TextFieldLineLimits.SingleLine,
        )
    }
}
