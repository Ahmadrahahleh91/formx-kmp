package io.github.ahmadrahahleh91.formx.catalog.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.ahmadrahahleh91.formx.ExperimentalFormXApi
import io.github.ahmadrahahleh91.formx.FieldMetadata
import io.github.ahmadrahahleh91.formx.ValidationError
import io.github.ahmadrahahleh91.formx.ValidationTrigger
import io.github.ahmadrahahleh91.formx.compose.DynamicForm
import io.github.ahmadrahahleh91.formx.compose.FormErrors
import io.github.ahmadrahahleh91.formx.compose.customElement
import io.github.ahmadrahahleh91.formx.compose.fieldElement
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.material3.FormOutlinedTextField
import io.github.ahmadrahahleh91.formx.material3.FormSwitch
import io.github.ahmadrahahleh91.formx.material3.formXErrorMessage
import io.github.ahmadrahahleh91.formx.material3.formXString
import io.github.ahmadrahahleh91.formx.minLength
import io.github.ahmadrahahleh91.formx.required

private val preferencesNameKey = formKey<String>("preferences.displayName")
private val preferencesNewsletterKey = formKey<Boolean>("preferences.newsletter")
private val preferencesDefinition = formDefinition {
    field(preferencesNameKey, initial = "") {
        metadata(FieldMetadata("Display name", "This field is rendered through DynamicForm."))
        validators(required(), minLength(2))
        validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
    }
    field(preferencesNewsletterKey, initial = true)
}

@Composable
@OptIn(ExperimentalFormXApi::class)
internal fun PreferencesExample() {
    val form = rememberSaveableFormState(preferencesDefinition)
    val displayName = form.rememberFieldState(preferencesNameKey)
    var submitted by rememberSaveable { mutableStateOf(false) }
    val elements =
        listOf(
            fieldElement(preferencesNameKey) {
                FormOutlinedTextField(field, Modifier.fillMaxWidth())
            },
            customElement("preferences.newsletter") {
                CatalogNewsletterPicker(state.rememberFieldState(preferencesNewsletterKey))
            },
        )
    RealFormSection("Personal preferences", "Manage your display name and communication choices.") {
        DynamicForm(form, elements) { dynamicContent ->
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { dynamicContent() }
        }
        TextButton(
            onClick = { displayName.setServerErrors(ValidationError("displayNameUnavailable")) }
        ) {
            Text("Simulate a server response")
        }
        FormErrors(form) { errors ->
            Text(
                errors.errors.firstOrNull()?.let { formXErrorMessage(it) } ?: formXString("checking"),
                color = MaterialTheme.colorScheme.error,
            )
        }
        SubmitButton("Save preferences") { submitted = form.validateForSubmit().isValid }
        if (submitted) SuccessMessage("The draft is valid and remains saved across recreation.")
    }
}

@Composable
private fun CatalogNewsletterPicker(
    field: io.github.ahmadrahahleh91.formx.compose.ComposeFieldState<Boolean>
) {
    FormSwitch(field, label = { Text("Receive the monthly product newsletter") })
}
