package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldLabelScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.input.KeyboardType
import io.github.ahmadrahahleh91.formx.compose.ComposeFieldState

/**
 * Creates a state-based Material text state synchronized with a string form field.
 *
 * `TextFieldState` owns text selection, composition, and IME edits, while [field] remains the
 * source of truth for validation, submission, persistence, and MVI integration.
 */
@Composable
internal fun rememberBoundTextFieldState(field: ComposeFieldState<String>): TextFieldState {
    val textState = rememberTextFieldState(initialText = field.value)

    LaunchedEffect(field.value) {
        if (textState.text.toString() != field.value) {
            textState.edit { replace(0, length, field.value) }
        }
    }
    LaunchedEffect(textState, field) {
        snapshotFlow { textState.text.toString() }
            .collect { text ->
                if (text != field.value) field.update(text)
            }
    }
    return textState
}

/**
 * Remembers a read-only state-based field whose displayed value comes from a non-text form type.
 */
@Composable
internal fun rememberReadOnlyTextFieldState(text: String): TextFieldState {
    val textState = rememberTextFieldState(initialText = text)
    LaunchedEffect(text) {
        if (textState.text.toString() != text) textState.edit { replace(0, length, text) }
    }
    return textState
}

internal fun textFieldLabel(
    content: (@Composable (() -> Unit))?,
    fallback: String?,
): (@Composable TextFieldLabelScope.() -> Unit)? =
    content?.let { provided -> { provided() } } ?: fallback?.let { text -> { Text(text) } }

/**
 * A Material 3 state-based outlined text field bound to [field].
 *
 * Inputs are single line by default. Pass [lineLimits] explicitly for another line policy, or use
 * [FormTextArea] for the standard multi-line form control.
 */
@Composable
public fun FormOutlinedTextField(
    field: ComposeFieldState<String>,
    modifier: Modifier = Modifier,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    lineLimits: TextFieldLineLimits = TextFieldLineLimits.SingleLine,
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
            placeholder = placeholder ?: metadata.placeholder?.let { text -> { Text(text) } },
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            supportingText =
                supportingText
                    ?: if (showError) {
                        { Text(text = formXErrorMessage(error)) }
                    } else {
                        metadata.description?.let { text -> { Text(text) } }
                    },
            lineLimits = lineLimits,
        )
    }
}

/** A multi-line outlined form field for descriptions, notes, and other text-area input. */
@Composable
public fun FormTextArea(
    field: ComposeFieldState<String>,
    modifier: Modifier = Modifier,
    minLines: Int = 3,
    maxLines: Int = 6,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
) {
    require(minLines > 0) { "minLines must be greater than zero." }
    require(maxLines >= minLines) { "maxLines must be at least minLines." }
    FormOutlinedTextField(
        field = field,
        modifier = modifier,
        label = label,
        placeholder = placeholder,
        supportingText = supportingText,
        lineLimits =
            TextFieldLineLimits.MultiLine(
                minHeightInLines = minLines,
                maxHeightInLines = maxLines,
            ),
    )
}

/** A state-based secure Material password input with an accessible show/hide action. */
@Composable
public fun FormPasswordField(
    field: ComposeFieldState<String>,
    modifier: Modifier = Modifier,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    initiallyVisible: Boolean = false,
) {
    val textState = rememberBoundTextFieldState(field)
    var isVisible by rememberSaveable { mutableStateOf(initiallyVisible) }
    val error = field.validation.errors.values.firstOrNull()
    val showError = field.isTouched && error != null
    val metadata = field.metadata
    val toggleLabel = if (isVisible) formXString("hidePassword") else formXString("showPassword")

    Box(modifier = modifier, propagateMinConstraints = true) {
        OutlinedSecureTextField(
            state = textState,
            enabled = field.isEnabled,
            modifier = Modifier.onFocusChanged { focus -> field.setFocused(focus.isFocused) },
            isError = showError,
            label = textFieldLabel(label, metadata.label),
            placeholder = placeholder ?: metadata.placeholder?.let { text -> { Text(text) } },
            supportingText =
                supportingText
                    ?: if (showError) {
                        { Text(text = formXErrorMessage(error)) }
                    } else {
                        metadata.description?.let { text -> { Text(text) } }
                    },
            textObfuscationMode =
                if (isVisible) TextObfuscationMode.Visible else TextObfuscationMode.RevealLastTyped,
            keyboardOptions =
                KeyboardOptions(
                    autoCorrectEnabled = false,
                    keyboardType = KeyboardType.Password,
                ),
            trailingIcon = {
                IconButton(onClick = { isVisible = !isVisible }) {
                    PasswordVisibilityIcon(isVisible, toggleLabel)
                }
            },
        )
    }
}
