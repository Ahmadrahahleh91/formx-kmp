package io.github.ahmadrahahleh91.formx.catalog.pages.advanced

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.ahmadrahahleh91.formx.FieldMetadata
import io.github.ahmadrahahleh91.formx.ValidationTrigger
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.material3.FormSliderField

private val priorityKey = formKey<Float>("advanced.priority")
private val priorityDefinition = formDefinition {
    field(priorityKey, initial = 40f) {
        metadata(
            FieldMetadata(
                label = "Request priority",
                description = "Higher values receive earlier review.",
            )
        )
        validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
    }
}

@Composable
internal fun SliderInputExample() {
    val form = rememberSaveableFormState(priorityDefinition)
    val priority = form.rememberFieldState(priorityKey)

    AdvancedExampleCard("Triage preference") {
        FormSliderField(
            field = priority,
            modifier = Modifier.fillMaxWidth(),
            valueRange = 0f..100f,
            steps = 4,
            valueLabel = { "$it%" },
        )
        Text("Stored Float: ${priority.value}")
        SubmitAction { form.validateForSubmit() }
    }
}
