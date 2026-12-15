package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Encapsulates UI interop; public FormX components remain entirely in commonMain. */
@Composable
internal expect fun FormPlatformBoolean(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean,
    checkbox: Boolean,
    accessibilityLabel: String?,
    modifier: Modifier,
)

@Composable
internal expect fun FormPlatformDatePicker(
    valueMillis: Long?,
    style: FormAppleDatePickerStyle,
    onValueChange: (Long) -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    onResolvedStyle: (FormAppleDatePickerStyle) -> Unit,
)

@Composable
internal expect fun FormPlatformTimePicker(
    minutes: Int,
    style: FormAppleDatePickerStyle,
    is24Hour: Boolean,
    onValueChange: (Int) -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    onResolvedStyle: (FormAppleDatePickerStyle) -> Unit,
)

@Composable
internal expect fun FormPlatformSlider(
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    enabled: Boolean,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    modifier: Modifier,
)

@Composable
internal expect fun FormPlatformSegmented(
    labels: List<String>,
    selectedIndex: Int,
    enabled: List<Boolean>,
    onSelected: (Int) -> Unit,
    modifier: Modifier,
)

@Composable
internal expect fun FormPlatformStepper(
    value: Int,
    minimum: Int,
    maximum: Int,
    step: Int,
    enabled: Boolean,
    onValueChange: (Int) -> Unit,
    modifier: Modifier,
)

internal expect fun formSupportsAppleNativePicker(): Boolean
