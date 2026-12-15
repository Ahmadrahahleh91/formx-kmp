@file:JvmName("FormDateRangePickerFieldKt")
@file:JvmMultifileClass

package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.ahmadrahahleh91.formx.FormKey
import io.github.ahmadrahahleh91.formx.compose.ComposeFieldState
import io.github.ahmadrahahleh91.formx.compose.FormValueSaversBuilder
import kotlin.jvm.JvmMultifileClass
import kotlin.jvm.JvmName
/** A valid inclusive date range represented as the UTC values used by Material date pickers. */
public data class FormDateRange(
    public val startEpochMillis: Long,
    public val endEpochMillis: Long,
) {
    init {
        require(endEpochMillis >= startEpochMillis) {
            "The end of a date range must not be before its start."
        }
    }
}

/** Registers save/restore support for nullable [FormDateRange] values. */
public fun FormValueSaversBuilder.dateRange(key: FormKey<FormDateRange?>) {
    value(
        key = key,
        save = { range -> range?.let { listOf(it.startEpochMillis, it.endEpochMillis) } },
        restore = { saved ->
            (saved as List<*>?)?.let { FormDateRange(it[0] as Long, it[1] as Long) }
        },
    )
}

internal expect fun platformFormatFormDateRange(range: FormDateRange): String

/** A typed date-range picker that cannot commit a range whose end is before its start. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun FormDateRangePickerField(
    field: ComposeFieldState<FormDateRange?>,
    modifier: Modifier = Modifier,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    dateRangeFormatter: (FormDateRange) -> String = ::platformFormatFormDateRange,
) {
    var isPickerOpen by rememberSaveable { mutableStateOf(false) }
    val textState = rememberReadOnlyTextFieldState(field.value?.let(dateRangeFormatter).orEmpty())
    val error = field.validation.errors.values.firstOrNull()
    val metadata = field.metadata

    Column(modifier = modifier) {
        OutlinedTextField(
            state = textState,
            readOnly = true,
            enabled = field.isEnabled,
            modifier =
                Modifier.fillMaxWidth().clickable(enabled = field.isEnabled) {
                    isPickerOpen = true
                },
            label = textFieldLabel(label, metadata.label),
            placeholder = placeholder ?: metadata.placeholder?.let { text -> { Text(text) } },
            isError = field.isTouched && error != null,
            supportingText =
                supportingText
                    ?: if (field.isTouched && error != null) {
                        { Text(formXErrorMessage(error)) }
                    } else {
                        metadata.description?.let { text -> { Text(text) } }
                    },
            trailingIcon = {
                IconButton(onClick = { isPickerOpen = true }, enabled = field.isEnabled) {
                    FormIcon(FormGlyph.Calendar, formXString("selectDateRange"))
                }
            },
            lineLimits = TextFieldLineLimits.SingleLine,
        )
    }
    if (isPickerOpen) {
        val pickerState =
            rememberDateRangePickerState(
                initialSelectedStartDateMillis = field.value?.startEpochMillis,
                initialSelectedEndDateMillis = field.value?.endEpochMillis,
            )
        val selectedRange =
            pickerState.selectedStartDateMillis?.let { start ->
                pickerState.selectedEndDateMillis?.let { end ->
                    if (end >= start) FormDateRange(start, end) else null
                }
            }
        DatePickerDialog(
            onDismissRequest = { isPickerOpen = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        field.update(requireNotNull(selectedRange))
                        field.markTouched()
                        isPickerOpen = false
                    },
                    enabled = selectedRange != null,
                ) {
                    Text(formXString("done"))
                }
            },
            dismissButton = { TextButton(onClick = { isPickerOpen = false }) { Text(formXString("cancel")) } },
        ) {
            DateRangePicker(state = pickerState)
        }
    }
}
