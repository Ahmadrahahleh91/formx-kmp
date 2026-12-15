package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.ahmadrahahleh91.formx.compose.ComposeFieldState

/** A state-based one-time-password input rendered as individual digit slots. */
@Composable
public fun FormOtpField(
    field: ComposeFieldState<String>,
    modifier: Modifier = Modifier,
    length: Int = 6,
    label: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
) {
    require(length in 4..8) { "length must be between 4 and 8." }
    val textState = rememberTextFieldState(field.value)
    val error = field.validation.errors.values.firstOrNull()
    val metadata = field.metadata

    LaunchedEffect(field.value) {
        if (textState.text.toString() != field.value) {
            textState.edit { replace(0, this.length, field.value.take(length)) }
        }
    }
    LaunchedEffect(textState, field) {
        snapshotFlow { textState.text.toString() }
            .collect { value ->
                if (value != field.value) field.update(value)
            }
    }

    androidx.compose.foundation.layout.Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        (label ?: metadata.label?.let { text -> { Text(text) } })?.invoke()
        Box {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                repeat(length) { index ->
                    val digit = textState.text.getOrNull(index)?.toString().orEmpty()
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surface,
                        border =
                            BorderStroke(
                                1.dp,
                                if (field.isTouched && error != null)
                                    MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.outline,
                            ),
                    ) {
                        Text(
                            text = digit,
                            modifier =
                                Modifier.defaultMinSize(minHeight = 52.dp).padding(top = 14.dp),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
            // Keep a single state-based editable control over the slots, so tapping any slot
            // consistently focuses the input while the row remains purely presentational.
            BasicTextField(
                state = textState,
                enabled = field.isEnabled,
                modifier =
                    Modifier.fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .alpha(0f)
                        .onFocusChanged { field.setFocused(it.isFocused) },
                inputTransformation =
                    InputTransformation {
                        val digits = asCharSequence().filter(Char::isDigit).take(length)
                        if (digits != asCharSequence().toString()) replace(0, this.length, digits)
                    },
                lineLimits = TextFieldLineLimits.SingleLine,
            )
        }
        (supportingText
                ?: if (field.isTouched && error != null) {
                    { Text(formXErrorMessage(error), color = MaterialTheme.colorScheme.error) }
                } else {
                    metadata.description?.let { text -> { Text(text) } }
                })
            ?.invoke()
    }
}
