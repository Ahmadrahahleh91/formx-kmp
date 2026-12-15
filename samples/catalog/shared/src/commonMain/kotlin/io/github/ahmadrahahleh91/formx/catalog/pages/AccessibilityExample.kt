package io.github.ahmadrahahleh91.formx.catalog.pages

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.ahmadrahahleh91.formx.ValidationTrigger
import io.github.ahmadrahahleh91.formx.compose.FormErrors
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.material3.FormErrorSummary
import io.github.ahmadrahahleh91.formx.material3.FormOutlinedTextField
import io.github.ahmadrahahleh91.formx.required

private val submissionTitleKey = formKey<String>("submission.title")
private val submissionDefinition = formDefinition {
    field(submissionTitleKey, initial = "") {
        validators(required())
        validateOn(ValidationTrigger.Submit)
    }
}

@Composable
internal fun AccessibilityExample() {
    val form = rememberSaveableFormState(submissionDefinition)
    ExampleCard("Accessible error summary") {
        FormErrors(form) { FormErrorSummary(it) }
        FormOutlinedTextField(form.rememberFieldState(submissionTitleKey), Modifier.fillMaxWidth())
        SubmitButton("Validate") { form.validateForSubmit() }
    }
}

/**
 * Demonstrates that library controls inherit an application's MaterialTheme without configuration.
 */
