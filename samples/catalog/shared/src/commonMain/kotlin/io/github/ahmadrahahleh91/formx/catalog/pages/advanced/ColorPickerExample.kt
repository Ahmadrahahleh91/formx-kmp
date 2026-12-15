package io.github.ahmadrahahleh91.formx.catalog.pages.advanced

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.ahmadrahahleh91.formx.FieldMetadata
import io.github.ahmadrahahleh91.formx.ValidationError
import io.github.ahmadrahahleh91.formx.ValidationTrigger
import io.github.ahmadrahahleh91.formx.Validator
import io.github.ahmadrahahleh91.formx.compose.formValueSavers
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.material3.FormColorOption
import io.github.ahmadrahahleh91.formx.material3.FormColorPickerField
import io.github.ahmadrahahleh91.formx.material3.FormColorValue
import io.github.ahmadrahahleh91.formx.material3.colorValue

private val colorKey = formKey<FormColorValue?>("advanced.color")
private val colorDefinition = formDefinition {
    field(colorKey, initial = null) {
        metadata(FieldMetadata(label = "Project color", placeholder = "Choose a color"))
        validators(Validator { if (it == null) ValidationError("required") else null })
        validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
    }
}
private val colorSavers = formValueSavers { colorValue(colorKey) }
private val projectColors =
    listOf(
        FormColorOption(FormColorValue(0xFF005AC1L), "Ocean blue"),
        FormColorOption(FormColorValue(0xFF006E1CL), "Forest green"),
        FormColorOption(FormColorValue(0xFFB3261EL), "Signal red"),
        FormColorOption(FormColorValue(0xFF6B4EFFL), "Indigo"),
    )

@Composable
internal fun ColorPickerExample() {
    val form = rememberSaveableFormState(colorDefinition, colorSavers)
    val color = form.rememberFieldState(colorKey)

    AdvancedExampleCard("Brand the workspace") {
        FormColorPickerField(color, projectColors, Modifier.fillMaxWidth())
        color.value?.let { Text("Stored ARGB: #${it.argb.toString(16).uppercase()}") }
        SubmitAction { form.validateForSubmit() }
    }
}
