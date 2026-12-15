package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import io.github.ahmadrahahleh91.formx.compose.ComposeFieldState

/**
 * A typed autocomplete field whose query and remote suggestions remain owned by the application.
 */
@Composable
public fun <T> FormAutocompleteField(
    field: ComposeFieldState<T?>,
    query: String,
    suggestions: List<T>,
    onQueryChange: (String) -> Unit,
    itemLabel: (T) -> String,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
    label: @Composable (() -> Unit)? = null,
) {
    var expanded by remember(field) { mutableStateOf(false) }
    val currentOnQueryChange by rememberUpdatedState(onQueryChange)
    val textState = rememberTextFieldState()
    val displayedText = if (expanded) query else field.value?.let(itemLabel).orEmpty()
    var lastProgrammaticText by remember { mutableStateOf(displayedText) }
    LaunchedEffect(displayedText) {
        if (textState.text.toString() != displayedText) {
            lastProgrammaticText = displayedText
            textState.edit { replace(0, length, displayedText) }
        }
    }
    LaunchedEffect(textState) {
        snapshotFlow { textState.text.toString() }
            .collect { candidate ->
                if (candidate != lastProgrammaticText) {
                    expanded = true
                    if (field.value != null) field.update(null)
                    currentOnQueryChange(candidate)
                }
            }
    }
    val metadata = field.metadata
    val error = field.validation.errors.values.firstOrNull()
    Column(modifier = modifier) {
        OutlinedTextField(
            state = textState,
            enabled = field.isEnabled,
            modifier = Modifier.fillMaxWidth(),
            label = textFieldLabel(label, metadata.label),
            isError = field.isTouched && error != null,
            supportingText = if (field.isTouched && error != null) {
                { Text(formXErrorMessage(error)) }
            } else metadata.description?.let { description -> { Text(description) } },
            trailingIcon =
                if (isLoading) {
                    { CircularProgressIndicator() }
                } else null,
            lineLimits = TextFieldLineLimits.SingleLine,
        )
        if (expanded) {
            if (query.isNotBlank() && suggestions.isEmpty() && !isLoading) Text(formXString("noChoices"))
            suggestions.forEach { suggestion ->
                ListItem(
                    headlineContent = { Text(itemLabel(suggestion)) },
                    modifier =
                        Modifier.fillMaxWidth().clickable(enabled = field.isEnabled) {
                            field.update(suggestion)
                            field.markTouched()
                            expanded = false
                        },
                )
            }
        }
    }
}
