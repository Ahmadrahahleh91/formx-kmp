package io.github.ahmadrahahleh91.formx.catalog.pages

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.ahmadrahahleh91.formx.FieldMetadata
import io.github.ahmadrahahleh91.formx.ValidationTrigger
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.email
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.material3.FormOutlinedTextField
import io.github.ahmadrahahleh91.formx.material3.FormPasswordField
import io.github.ahmadrahahleh91.formx.minLength
import io.github.ahmadrahahleh91.formx.required

private val signInEmailKey = formKey<String>("signIn.email")
private val signInPasswordKey = formKey<String>("signIn.password")
private val signInDefinition = formDefinition {
    field(signInEmailKey, initial = "") {
        metadata(FieldMetadata(label = "Work email", placeholder = "name@company.com"))
        validators(required(), email())
        validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
    }
    field(signInPasswordKey, initial = "") {
        metadata(FieldMetadata(label = "Password", description = "At least 8 characters"))
        validators(required(), minLength(8))
        validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
    }
}

@Composable
internal fun SignInExample() {
    val form = rememberSaveableFormState(signInDefinition)
    val email = form.rememberFieldState(signInEmailKey)
    val password = form.rememberFieldState(signInPasswordKey)
    var submitted by rememberSaveable { mutableStateOf(false) }
    RealFormSection("Welcome back", "Enter your account details to continue.") {
        FormOutlinedTextField(email, Modifier.fillMaxWidth())
        FormPasswordField(password, Modifier.fillMaxWidth())
        SubmitButton("Sign in") { submitted = form.validateForSubmit().isValid }
        if (submitted) SuccessMessage("Your details are ready. This preview does not sign you in.")
    }
}
