package io.github.ahmadrahahleh91.formx.catalog.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.ahmadrahahleh91.formx.AsyncValidator
import io.github.ahmadrahahleh91.formx.FieldMetadata
import io.github.ahmadrahahleh91.formx.GroupMetadata
import io.github.ahmadrahahleh91.formx.GroupValidator
import io.github.ahmadrahahleh91.formx.ValidationError
import io.github.ahmadrahahleh91.formx.ValidationTrigger
import io.github.ahmadrahahleh91.formx.Validator
import io.github.ahmadrahahleh91.formx.compose.FormGroup
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberGroupState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.email
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.groupKey
import io.github.ahmadrahahleh91.formx.material3.FormCheckbox
import io.github.ahmadrahahleh91.formx.material3.FormErrorText
import io.github.ahmadrahahleh91.formx.material3.FormOutlinedTextField
import io.github.ahmadrahahleh91.formx.material3.FormPasswordField
import io.github.ahmadrahahleh91.formx.minLength
import io.github.ahmadrahahleh91.formx.required
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val registrationAccountKey = groupKey("registration.account")
private val registrationEmailKey = formKey<String>("registration.email")
private val registrationUsernameKey = formKey<String>("registration.username")
private val registrationPasswordKey = formKey<String>("registration.password")
private val registrationConfirmationKey = formKey<String>("registration.confirmation")
private val registrationTermsKey = formKey<Boolean>("registration.terms")
private val registrationDefinition = formDefinition {
    group(registrationAccountKey) {
        metadata(
            GroupMetadata(
                "Create your workspace account",
                "Username availability is checked after each change.",
            )
        )
        field(registrationEmailKey, initial = "") {
            metadata(FieldMetadata(label = "Work email"))
            validators(required(), email())
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        field(registrationUsernameKey, initial = "") {
            metadata(
                FieldMetadata(
                    label = "Username",
                    description = "Try \"taken\" to see async validation.",
                )
            )
            validators(required(), minLength(3))
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
            asyncValidators(
                AsyncValidator { value ->
                    delay(350.milliseconds)
                    if (value.equals("taken", ignoreCase = true)) ValidationError("usernameTaken")
                    else null
                }
            )
        }
        field(registrationPasswordKey, initial = "") {
            metadata(FieldMetadata(label = "Password"))
            validators(required(), minLength(8))
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        field(registrationConfirmationKey, initial = "") {
            metadata(FieldMetadata(label = "Confirm password"))
            validators(required())
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        field(registrationTermsKey, initial = false) {
            validators(
                Validator { accepted -> if (accepted) null else ValidationError("termsRequired") }
            )
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        validators(
            GroupValidator { values ->
                if (
                    values[registrationPasswordKey].value !=
                        values[registrationConfirmationKey].value
                )
                    ValidationError("passwordMismatch")
                else null
            }
        )
        validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
    }
}

@Composable
internal fun RegistrationExample() {
    val form = rememberSaveableFormState(registrationDefinition)
    val account = form.rememberGroupState(registrationAccountKey)
    val email = form.rememberFieldState(registrationEmailKey)
    val username = form.rememberFieldState(registrationUsernameKey)
    val password = form.rememberFieldState(registrationPasswordKey)
    val confirmation = form.rememberFieldState(registrationConfirmationKey)
    val terms = form.rememberFieldState(registrationTermsKey)
    val scope = rememberCoroutineScope()
    var submitted by rememberSaveable { mutableStateOf(false) }
    CatalogGroupCard(account, Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            FormGroup(account) {
                FormOutlinedTextField(email, Modifier.fillMaxWidth())
                FormOutlinedTextField(username, Modifier.fillMaxWidth())
                if (username.validation.isPending)
                    Text("Checking username…", style = MaterialTheme.typography.bodySmall)
                FormPasswordField(password, Modifier.fillMaxWidth())
                FormPasswordField(confirmation, Modifier.fillMaxWidth())
                FormCheckbox(terms, label = { Text("I accept the workspace terms") })

            }
            SubmitButton("Create account") {
                submitted = false
                scope.launch { submitted = form.validateForSubmitAndAwait().isValid }
            }
            if (submitted)
                SuccessMessage("All validation has settled and the account can be created.")
        }
    }
}
