package io.github.ahmadrahahleh91.formx.catalog.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.ahmadrahahleh91.formx.FieldMetadata
import io.github.ahmadrahahleh91.formx.ValidationTrigger
import io.github.ahmadrahahleh91.formx.catalog.theme.PartnerPortalTheme
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.email
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.material3.FormOutlinedTextField
import io.github.ahmadrahahleh91.formx.material3.FormPasswordField
import io.github.ahmadrahahleh91.formx.material3.FormTextArea
import io.github.ahmadrahahleh91.formx.minLength
import io.github.ahmadrahahleh91.formx.required

private val themedEmailKey = formKey<String>("themed.email")
private val themedPasswordKey = formKey<String>("themed.password")
private val themedNotesKey = formKey<String>("themed.notes")
private val themedDefinition = formDefinition {
    field(themedEmailKey, initial = "") {
        metadata(FieldMetadata(label = "Work email", placeholder = "you@partner.com"))
        validators(required(), email())
        validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
    }
    field(themedPasswordKey, initial = "") {
        metadata(FieldMetadata(label = "Password"))
        validators(required(), minLength(8))
        validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
    }
    field(themedNotesKey, initial = "") {
        metadata(
            FieldMetadata(label = "Message", description = "Optional context for your request.")
        )
    }
}

@Composable
internal fun CustomThemeExample() {
    val form = rememberSaveableFormState(themedDefinition)
    val email = form.rememberFieldState(themedEmailKey)
    val password = form.rememberFieldState(themedPasswordKey)
    val notes = form.rememberFieldState(themedNotesKey)
    var submitted by rememberSaveable { mutableStateOf(false) }

    PartnerPortalTheme {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text("Partner Portal", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "This color system and typography belong to the host application. " +
                        "FormX Compose receives them through MaterialTheme.",
                    style = MaterialTheme.typography.bodyLarge,
                )
                FormOutlinedTextField(email, Modifier.fillMaxWidth())
                FormPasswordField(password, Modifier.fillMaxWidth())
                FormTextArea(notes, Modifier.fillMaxWidth(), minLines = 3, maxLines = 5)
                Button(
                    onClick = { submitted = form.validateForSubmit().isValid },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Continue")
                }
                if (submitted) {
                    Text(
                        "The library controls kept this app's custom colors and fonts.",
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}
