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
import io.github.ahmadrahahleh91.formx.compose.ComposeListState

/** One typed option rendered by [FormSelectField] and [FormMultiSelectField]. */
public data class FormSelectOption<T>(
    public val value: T,
    public val label: String,
    public val enabled: Boolean = true,
)

/** A typed, application-owned single selection presented in a Material bottom sheet. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun <T> FormSelectField(
    field: ComposeFieldState<T?>,
    options: List<FormSelectOption<T>>,
    modifier: Modifier = Modifier,
    label: @Composable (() -> Unit)? = null,
    placeholderContent: @Composable (() -> Unit)? = null,
    emptyContent: @Composable (() -> Unit)? = null,
) {
    var isOpen by rememberSaveable { mutableStateOf(false) }
    val selectedLabel = options.firstOrNull { it.value == field.value }?.label.orEmpty()
    val textState = rememberReadOnlyTextFieldState(selectedLabel)
    val error = field.validation.errors.values.firstOrNull()
    val metadata = field.metadata

    Column(modifier = modifier) {
        OutlinedTextField(
            state = textState,
            readOnly = true,
            enabled = field.isEnabled,
            modifier =
                Modifier.fillMaxWidth().clickable(enabled = field.isEnabled) { isOpen = true },
            label = textFieldLabel(label, metadata.label),
            placeholder =
                placeholderContent ?: metadata.placeholder?.let { text -> { Text(text) } },
            isError = field.isTouched && error != null,
            supportingText =
                if (field.isTouched && error != null) {
                    { Text(formXErrorMessage(error)) }
                } else {
                    metadata.description?.let { text -> { Text(text) } }
                },
            trailingIcon = {
                IconButton(onClick = { isOpen = true }, enabled = field.isEnabled) {
                    FormIcon(FormGlyph.ChevronDown, formXString("select"))
                }
            },
            lineLimits = TextFieldLineLimits.SingleLine,
        )
    }
    if (isOpen) {
        ModalBottomSheet(onDismissRequest = { isOpen = false }) {
            if (options.isEmpty()) {
                emptyContent?.invoke() ?: Text(formXString("noChoices"))
            } else {
                options.forEach { option ->
                    ListItem(
                        headlineContent = { Text(option.label) },
                        supportingContent =
                            if (option.value == field.value) {
                                { Text(formXString("selected")) }
                            } else null,
                        modifier =
                            Modifier.fillMaxWidth().clickable(enabled = option.enabled) {
                                field.update(option.value)
                                field.markTouched()
                                isOpen = false
                            },
                    )
                }
            }
        }
    }
}

/** A typed multi-selection stored in a dynamic [ComposeListState] with bottom-sheet selection. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun <T> FormMultiSelectField(
    selection: ComposeListState<T>,
    options: List<FormSelectOption<T>>,
    modifier: Modifier = Modifier,
    label: @Composable (() -> Unit)? = null,
    placeholderContent: @Composable (() -> Unit)? = null,
    maximumSelections: Int? = null,
) {
    require(maximumSelections == null || maximumSelections > 0) {
        "maximumSelections must be greater than zero."
    }
    var isOpen by rememberSaveable { mutableStateOf(false) }
    val selectedValues = selection.items.map { it.value }
    val selectedLabels = options.filter { it.value in selectedValues }.joinToString { it.label }
    val textState = rememberReadOnlyTextFieldState(selectedLabels)
    val error = selection.validation.errors.values.firstOrNull()
    val metadata = selection.metadata
    val atLimit = maximumSelections != null && selection.items.size >= maximumSelections
    val placeholderSlot: @Composable (() -> Unit)? = placeholderContent
    val supportingSlot: @Composable (() -> Unit)? =
        if (error != null) {
            { Text(formXErrorMessage(error)) }
        } else {
            metadata.description?.let { text -> { Text(text) } }
        }

    Column(modifier = modifier) {
        OutlinedTextField(
            state = textState,
            readOnly = true,
            enabled = true,
            modifier = Modifier.fillMaxWidth().clickable { isOpen = true },
            label = textFieldLabel(label, metadata.label),
            placeholder = placeholderSlot,
            isError = error != null,
            supportingText = supportingSlot,
            trailingIcon = { IconButton(onClick = { isOpen = true }) { FormIcon(FormGlyph.ChevronDown, formXString("select")) } },
            lineLimits = TextFieldLineLimits.SingleLine,
        )
    }
    if (isOpen) {
        ModalBottomSheet(onDismissRequest = { isOpen = false }) {
            options.forEach { option ->
                val selectedItem = selection.items.firstOrNull { it.value == option.value }
                ListItem(
                    headlineContent = { Text(option.label) },
                    supportingContent = {
                        Text(if (selectedItem == null) formXString("add") else formXString("remove"))
                    },
                    modifier =
                        Modifier.fillMaxWidth().clickable(
                            enabled = option.enabled && (selectedItem != null || !atLimit)
                        ) {
                            if (selectedItem == null) selection.add(option.value)
                            else selection.remove(selectedItem.id)
                        },
                )
            }
            if (atLimit) Text(formXErrorMessage(io.github.ahmadrahahleh91.formx.ValidationError("maxItems", mapOf("maximum" to maximumSelections))), modifier = Modifier)
        }
    }
}
