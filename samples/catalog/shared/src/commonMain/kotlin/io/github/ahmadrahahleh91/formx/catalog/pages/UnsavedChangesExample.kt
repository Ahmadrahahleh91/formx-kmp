package io.github.ahmadrahahleh91.formx.catalog.pages

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.ahmadrahahleh91.formx.ValidationTrigger
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.material3.FormOutlinedTextField
import io.github.ahmadrahahleh91.formx.material3.FormUnsavedChangesDialog
import io.github.ahmadrahahleh91.formx.required

private val submissionTitleKey = formKey<String>("submission.title")
private val submissionDefinition = formDefinition {
    field(submissionTitleKey, initial = "") {
        validators(required())
        validateOn(ValidationTrigger.Submit)
    }
}

@Composable
internal fun UnsavedChangesExample() {
    val form = rememberSaveableFormState(submissionDefinition)
    var exitAttempted by rememberSaveable { mutableStateOf(false) }
    ExampleCard("Edit draft") {
        FormOutlinedTextField(form.rememberFieldState(submissionTitleKey), Modifier.fillMaxWidth())
        TextButton(onClick = { exitAttempted = true }) { Text("Leave screen") }
    }
    if (exitAttempted)
        FormUnsavedChangesDialog(
            form,
            {
                form.reset()
                exitAttempted = false
            },
            { exitAttempted = false },
        )
}
