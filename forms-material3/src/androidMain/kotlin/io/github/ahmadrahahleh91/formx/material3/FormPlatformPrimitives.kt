package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.TimePicker
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier

@Composable
internal actual fun FormPlatformBoolean(
    checked: Boolean, onCheckedChange: (Boolean) -> Unit, enabled: Boolean,
    checkbox: Boolean, accessibilityLabel: String?, modifier: Modifier,
) {
    if (checkbox) Checkbox(checked, onCheckedChange, modifier = modifier, enabled = enabled)
    else Switch(checked, onCheckedChange, modifier = modifier, enabled = enabled)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal actual fun FormPlatformDatePicker(
    valueMillis: Long?, style: FormAppleDatePickerStyle,
    onValueChange: (Long) -> Unit, modifier: Modifier,
    enabled: Boolean, onResolvedStyle: (FormAppleDatePickerStyle) -> Unit,
) {
    val state = rememberDatePickerState(initialSelectedDateMillis = valueMillis)
    LaunchedEffect(state.selectedDateMillis) {
        val selected = state.selectedDateMillis
        if (selected != null && selected != valueMillis) onValueChange(selected)
    }
    DatePicker(state = state, modifier = modifier)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal actual fun FormPlatformTimePicker(
    minutes: Int, style: FormAppleDatePickerStyle, is24Hour: Boolean,
    onValueChange: (Int) -> Unit, modifier: Modifier,
    enabled: Boolean, onResolvedStyle: (FormAppleDatePickerStyle) -> Unit,
) {
    val state = rememberTimePickerState(
        initialHour = minutes / 60, initialMinute = minutes % 60, is24Hour = is24Hour
    )
    LaunchedEffect(state.hour, state.minute) {
        val selected = state.hour * 60 + state.minute
        if (selected != minutes) onValueChange(selected)
    }
    TimePicker(state = state, modifier = modifier)
}

@Composable
internal actual fun FormPlatformSlider(
    value: Float, range: ClosedFloatingPointRange<Float>, steps: Int,
    enabled: Boolean, onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit, modifier: Modifier,
) {
    Slider(value = value, onValueChange = onValueChange, modifier = modifier,
        enabled = enabled, valueRange = range, steps = steps,
        onValueChangeFinished = onValueChangeFinished)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal actual fun FormPlatformSegmented(
    labels: List<String>, selectedIndex: Int, enabled: List<Boolean>,
    onSelected: (Int) -> Unit, modifier: Modifier,
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier) {
        labels.forEachIndexed { index, label ->
            SegmentedButton(
                selected = selectedIndex == index,
                onClick = { onSelected(index) },
                enabled = enabled.getOrElse(index) { false },
                shape = SegmentedButtonDefaults.itemShape(index, labels.size),
                label = { Text(label) },
            )
        }
    }
}

@Composable
internal actual fun FormPlatformStepper(
    value: Int, minimum: Int, maximum: Int, step: Int, enabled: Boolean,
    onValueChange: (Int) -> Unit, modifier: Modifier,
) {
    androidx.compose.foundation.layout.Row(modifier = modifier) {
        androidx.compose.material3.TextButton(
            onClick = { onValueChange((value.toLong() - step).coerceAtLeast(minimum.toLong()).toInt()) },
            enabled = enabled && value > minimum,
        ) { Text("−") }
        androidx.compose.material3.TextButton(
            onClick = { onValueChange((value.toLong() + step).coerceAtMost(maximum.toLong()).toInt()) },
            enabled = enabled && value < maximum,
        ) { Text("+") }
    }
}

internal actual fun formSupportsAppleNativePicker(): Boolean = false
