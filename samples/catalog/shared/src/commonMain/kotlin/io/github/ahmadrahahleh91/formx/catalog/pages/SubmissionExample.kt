package io.github.ahmadrahahleh91.formx.catalog.pages

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.ahmadrahahleh91.formx.ValidationTrigger
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberFormSubmissionState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.material3.FormOutlinedTextField
import io.github.ahmadrahahleh91.formx.required
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val submissionTitleKey = formKey<String>("submission.title")
private val submissionDefinition = formDefinition {
    field(submissionTitleKey, initial = "") {
        validators(required())
        validateOn(ValidationTrigger.Submit)
    }
}

@Composable
internal fun SubmissionExample() {
    val form = rememberSaveableFormState(submissionDefinition)
    val submission = rememberFormSubmissionState(form)
    val scope = rememberCoroutineScope()
    ExampleCard("Submit once") {
        FormOutlinedTextField(form.rememberFieldState(submissionTitleKey), Modifier.fillMaxWidth())
        Button(
            enabled = !submission.isSubmitting,
            onClick = { scope.launch { submission.submit { delay(350) } } },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (submission.isSubmitting) "Saving…" else "Save request")
        }
    }
}
