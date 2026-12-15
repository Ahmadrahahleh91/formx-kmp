package io.github.ahmadrahahleh91.formx.catalog.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.ahmadrahahleh91.formx.FieldMetadata
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.material3.FormAppleDatePickerStyle
import io.github.ahmadrahahleh91.formx.material3.FormCheckbox
import io.github.ahmadrahahleh91.formx.material3.FormControlStyle
import io.github.ahmadrahahleh91.formx.material3.FormNumberCounter
import io.github.ahmadrahahleh91.formx.material3.FormDatePickerField
import io.github.ahmadrahahleh91.formx.material3.FormSegmentedField
import io.github.ahmadrahahleh91.formx.material3.FormSelectOption
import io.github.ahmadrahahleh91.formx.material3.FormSliderField
import io.github.ahmadrahahleh91.formx.material3.FormSwitch
import io.github.ahmadrahahleh91.formx.material3.FormTimePickerField

private val switchKey = formKey<Boolean>("adaptive.switch")
private val checkKey = formKey<Boolean>("adaptive.checkbox")
private val dateKey = formKey<Long?>("adaptive.date")
private val timeKey = formKey<Int?>("adaptive.time")
private val sliderKey = formKey<Float>("adaptive.slider")
private val stepperKey = formKey<Int>("adaptive.stepper")
private val segmentKey = formKey<String>("adaptive.segment")

private val adaptiveForm = formDefinition {
    field(switchKey, initial = true)
    field(checkKey, initial = false)
    field(dateKey, initial = null) { metadata(FieldMetadata(label = "Visit date")) }
    field(timeKey, initial = null) { metadata(FieldMetadata(label = "Visit time")) }
    field(stepperKey, initial = 2) { metadata(FieldMetadata(label = "Guests (Stepper)")) }
    field(sliderKey, initial = 35f) { metadata(FieldMetadata(label = "Volume")) }
    field(segmentKey, initial = "standard") { metadata(FieldMetadata(label = "Delivery")) }
}

/** Same FormX form state on both platforms; only the appearance changes. */
@Composable
internal fun AdaptiveControlsExample() {
    val form = rememberSaveableFormState(adaptiveForm)
    val toggle = form.rememberFieldState(switchKey)
    val checkbox = form.rememberFieldState(checkKey)
    val date = form.rememberFieldState(dateKey)
    val time = form.rememberFieldState(timeKey)
    val slider = form.rememberFieldState(sliderKey)
    val segment = form.rememberFieldState(segmentKey)
    val stepper = form.rememberFieldState(stepperKey)
    var styleName by rememberSaveable { mutableStateOf(FormControlStyle.Platform.name) }
    var dateStyleName by rememberSaveable { mutableStateOf(FormAppleDatePickerStyle.Compact.name) }
    val style = FormControlStyle.valueOf(styleName)
    val dateStyle = FormAppleDatePickerStyle.valueOf(dateStyleName)

    Text("Choose a control renderer", style = MaterialTheme.typography.titleMedium)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FormControlStyle.entries.forEach { option ->
            FilterChip(
                selected = style == option,
                onClick = { styleName = option.name },
                label = { Text(option.name) },
            )
        }
    }
    Text(
        "Platform uses real iOS controls on Apple devices; Android keeps Material 3. Material uses the original Compose control on both platforms.",
        style = MaterialTheme.typography.bodySmall,
    )
    HorizontalDivider()

    FormSwitch(toggle, style = style, label = { Text("Notifications (Switch)") })
    FormCheckbox(checkbox, style = style, label = { Text("Agree to terms (Checkbox)") })
    FormSliderField(slider, style = style, modifier = Modifier.fillMaxWidth(),
        valueRange = 0f..100f, steps = 4, valueLabel = { "${it.toInt()}%" })
    FormNumberCounter(stepper, style = style, minimum = 0, maximum = 10)
    FormSegmentedField(
        segment,
        options = listOf(
            FormSelectOption("standard", "Standard"),
            FormSelectOption("express", "Express"),
            FormSelectOption("pickup", "Pickup"),
        ),
        style = style,
        modifier = Modifier.fillMaxWidth(),
    )
    HorizontalDivider()

    Text("iOS Date Picker style", style = MaterialTheme.typography.titleMedium)
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        FormAppleDatePickerStyle.entries.chunked(2).forEach { options ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                options.forEach { option ->
                    FilterChip(
                        selected = dateStyle == option,
                        onClick = { dateStyleName = option.name },
                        label = { Text(option.name) },
                    )
                }
            }
        }
    }
    Text(
        "On iOS, tap the native date or time directly for Compact/Automatic. Inline/Wheels open the expanded picker immediately, with Apply and Cancel. Android keeps Material.",
        style = MaterialTheme.typography.bodySmall,
    )
    FormDatePickerField(
        field = date, modifier = Modifier.fillMaxWidth(),
        style = style, appleStyle = dateStyle,
    )
    FormTimePickerField(
        field = time, modifier = Modifier.fillMaxWidth(),
        style = style, appleStyle = dateStyle,
    )
    if (dateStyle == FormAppleDatePickerStyle.Inline) Text("Time-only controls use Wheels because Inline is a calendar style.", style = MaterialTheme.typography.bodySmall)
    HorizontalDivider()
    Text(
        "Live values: switch=${toggle.value}, checkbox=${checkbox.value}, date=${date.value}, " +
            "time=${time.value}, slider=${slider.value}, guests=${stepper.value}, delivery=${segment.value}",
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.padding(bottom = 12.dp),
    )
}
