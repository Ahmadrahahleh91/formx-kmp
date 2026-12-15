package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.ahmadrahahleh91.formx.compose.ComposeFieldState

/** Typed single-choice segmented input, backed by FormX validation and touched state.
 * iOS Platform uses UISegmentedControl, while Android/JVM uses Material 3 buttons.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun <T> FormSegmentedField(
    field: ComposeFieldState<T>,
    options: List<FormSelectOption<T>>,
    modifier: Modifier = Modifier,
    style: FormControlStyle = FormControlStyle.Material,
    label: @Composable (() -> Unit)? = null,
) {
    val selected = options.indexOfFirst { it.value == field.value }
    val choose: (Int) -> Unit = { index ->
        if (field.isEnabled && index in options.indices && options[index].enabled) {
            field.update(options[index].value)
            field.markTouched()
        }
    }
    Column(modifier = modifier) {
        (label ?: field.metadata.label?.let { text -> { Text(text) } })?.invoke()
        if (options.isNotEmpty()) {
            if (style == FormControlStyle.Platform) {
                FormPlatformSegmented(
                    labels = options.map { it.label },
                    selectedIndex = selected,
                    enabled = options.map { field.isEnabled && it.enabled },
                    onSelected = choose,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    options.forEachIndexed { index, option ->
                        SegmentedButton(
                            selected = index == selected,
                            onClick = { choose(index) },
                            enabled = field.isEnabled && option.enabled,
                            shape = SegmentedButtonDefaults.itemShape(index, options.size),
                            label = { Text(option.label) },
                        )
                    }
                }
            }
        }
        val error = field.validation.errors.values.firstOrNull()
        if (field.isTouched && error != null) Text(formXErrorMessage(error), color = androidx.compose.material3.MaterialTheme.colorScheme.error)
    }
}
