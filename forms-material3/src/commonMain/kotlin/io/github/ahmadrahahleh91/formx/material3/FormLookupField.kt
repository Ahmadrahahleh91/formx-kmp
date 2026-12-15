package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.ahmadrahahleh91.formx.compose.ComposeFieldState

/** A typed lookup field that presents application-provided choices in a Material bottom sheet. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun <T> FormLookupField(
    field: ComposeFieldState<T?>,
    items: List<T>,
    itemLabel: (T) -> String,
    modifier: Modifier = Modifier,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    emptyContent: @Composable (() -> Unit)? = null,
) {
    var isOpen by rememberSaveable { mutableStateOf(false) }
    val textState = rememberReadOnlyTextFieldState(field.value?.let(itemLabel).orEmpty())
    val error = field.validation.errors.values.firstOrNull()
    val metadata = field.metadata
    Column(modifier = modifier) {
        OutlinedTextField(
            state = textState,
            readOnly = true,
            enabled = field.isEnabled,
            modifier =
                Modifier.fillMaxWidth().clickable(enabled = field.isEnabled) { isOpen = true },
            isError = field.isTouched && error != null,
            label = textFieldLabel(label, metadata.label),
            placeholder = placeholder ?: metadata.placeholder?.let { value -> { Text(value) } },
            supportingText =
                if (field.isTouched && error != null) {
                    { Text(formXErrorMessage(error)) }
                } else null,
            trailingIcon = {
                IconButton(onClick = { isOpen = true }, enabled = field.isEnabled) {
                    FormIcon(FormGlyph.Search, formXString("select"))
                }
            },
            lineLimits = TextFieldLineLimits.SingleLine,
        )
    }
    if (isOpen) {
        ModalBottomSheet(onDismissRequest = { isOpen = false }) {
            if (items.isEmpty()) {
                emptyContent?.invoke() ?: Text(formXString("noChoices"))
            } else {
                items.forEach { item ->
                    ListItem(
                        headlineContent = { Text(itemLabel(item)) },
                        modifier =
                            Modifier.fillMaxWidth().clickable {
                                field.update(item)
                                field.markTouched()
                                isOpen = false
                            },
                    )
                }
            }
        }
    }
}
