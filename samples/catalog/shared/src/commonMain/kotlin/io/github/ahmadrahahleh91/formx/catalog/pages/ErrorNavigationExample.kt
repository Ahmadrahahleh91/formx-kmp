package io.github.ahmadrahahleh91.formx.catalog.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import io.github.ahmadrahahleh91.formx.material3.formXErrorMessage
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.ahmadrahahleh91.formx.FieldMetadata
import io.github.ahmadrahahleh91.formx.GroupMetadata
import io.github.ahmadrahahleh91.formx.ValidationError
import io.github.ahmadrahahleh91.formx.ValidationTrigger
import io.github.ahmadrahahleh91.formx.compose.FormErrors
import io.github.ahmadrahahleh91.formx.compose.FormField
import io.github.ahmadrahahleh91.formx.compose.FormGroup
import io.github.ahmadrahahleh91.formx.compose.ReactiveForm
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberGroupState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.email
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.groupKey
import io.github.ahmadrahahleh91.formx.material3.FormGroupCard
import io.github.ahmadrahahleh91.formx.material3.FormOutlinedTextField
import io.github.ahmadrahahleh91.formx.material3.FormTextArea
import io.github.ahmadrahahleh91.formx.minLength
import io.github.ahmadrahahleh91.formx.required

private val errorDemoContactGroupKey = groupKey("errorDemo.contact")
private val errorDemoAddressGroupKey = groupKey("errorDemo.address")
private val errorDemoNameKey = formKey<String>("errorDemo.name")
private val errorDemoCompanyKey = formKey<String>("errorDemo.company")
private val errorDemoDepartmentKey = formKey<String>("errorDemo.department")
private val errorDemoEmailKey = formKey<String>("errorDemo.email")
private val errorDemoPhoneKey = formKey<String>("errorDemo.phone")
private val errorDemoStreetKey = formKey<String>("errorDemo.street")
private val errorDemoCityKey = formKey<String>("errorDemo.city")
private val errorDemoPostalCodeKey = formKey<String>("errorDemo.postalCode")
private val errorDemoBuildingKey = formKey<String>("errorDemo.building")
private val errorDemoUnitKey = formKey<String>("errorDemo.unit")
private val errorDemoAccessKey = formKey<String>("errorDemo.access")
private val errorDemoDefinition = formDefinition {
    group(errorDemoContactGroupKey) {
        metadata(
            GroupMetadata("Contact details", "The first invalid field should be brought into view.")
        )
        field(errorDemoNameKey, initial = "") {
            metadata(FieldMetadata(label = "Full name"))
            validators(required())
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        field(errorDemoCompanyKey, initial = "") {
            metadata(FieldMetadata(label = "Company"))
            validators(required())
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        field(errorDemoDepartmentKey, initial = "") {
            metadata(FieldMetadata(label = "Department"))
            validators(required())
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        field(errorDemoEmailKey, initial = "") {
            metadata(FieldMetadata(label = "Email address"))
            validators(required(), email())
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        field(errorDemoPhoneKey, initial = "") {
            metadata(FieldMetadata(label = "Phone number"))
            validators(required(), minLength(7))
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
    }
    group(errorDemoAddressGroupKey) {
        metadata(GroupMetadata("Service address", "These fields deliberately make the form long."))
        field(errorDemoStreetKey, initial = "") {
            metadata(FieldMetadata(label = "Street address"))
            validators(required())
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        field(errorDemoCityKey, initial = "") {
            metadata(FieldMetadata(label = "City"))
            validators(required())
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        field(errorDemoPostalCodeKey, initial = "") {
            metadata(FieldMetadata(label = "Postal code"))
            validators(required(), minLength(4))
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        field(errorDemoBuildingKey, initial = "") {
            metadata(FieldMetadata(label = "Building"))
            validators(required())
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        field(errorDemoUnitKey, initial = "") {
            metadata(FieldMetadata(label = "Unit or floor"))
            validators(required())
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        field(errorDemoAccessKey, initial = "") {
            metadata(FieldMetadata(label = "Access instructions"))
            validators(required(), minLength(10))
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
    }
}

@Composable
internal fun ErrorNavigationExample() {
    val form = rememberSaveableFormState(errorDemoDefinition)
    val contact = form.rememberGroupState(errorDemoContactGroupKey)
    val address = form.rememberGroupState(errorDemoAddressGroupKey)
    val name = form.rememberFieldState(errorDemoNameKey)
    val company = form.rememberFieldState(errorDemoCompanyKey)
    val department = form.rememberFieldState(errorDemoDepartmentKey)
    val email = form.rememberFieldState(errorDemoEmailKey)
    val phone = form.rememberFieldState(errorDemoPhoneKey)
    val street = form.rememberFieldState(errorDemoStreetKey)
    val city = form.rememberFieldState(errorDemoCityKey)
    val postalCode = form.rememberFieldState(errorDemoPostalCodeKey)
    val building = form.rememberFieldState(errorDemoBuildingKey)
    val unit = form.rememberFieldState(errorDemoUnitKey)
    val access = form.rememberFieldState(errorDemoAccessKey)
    val fieldSummary =
        listOf(
                "Full name" to name,
                "Company" to company,
                "Department" to department,
                "Email address" to email,
                "Phone number" to phone,
                "Street address" to street,
                "City" to city,
                "Postal code" to postalCode,
                "Building" to building,
                "Unit or floor" to unit,
                "Access instructions" to access,
            )
            .flatMap { (label, field) ->
                field.validation.errors.values.map { error ->
                    "$label — ${formXErrorMessage(error)}"
                }
            }

    ReactiveForm(state = form) {
        FormErrors(form) { errors ->
            Column {
                Text(
                    text = "This request cannot be saved yet",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.titleSmall,
                )
                errors.errors.forEach { error ->
                    Text(
                        text = "• ${formXErrorMessage(error)}",
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
        //    if (fieldSummary.isNotEmpty()) {
        //        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        //            Text(
        //                "Please correct the following fields",
        //                color = MaterialTheme.colorScheme.error,
        //                style = MaterialTheme.typography.titleSmall,
        //            )
        //            fieldSummary.forEach { message ->
        //                Text("• $message", color = MaterialTheme.colorScheme.error)
        //            }
        //        }
        //    }
        Text(
            "Try the actions at the bottom. The form scrolls to the correct target even when it is outside the viewport.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FormGroupCard(contact, Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FormGroup(contact) {
                    ErrorNavigationTextField(name)
                    ErrorNavigationTextField(company)
                    ErrorNavigationTextField(department)
                    ErrorNavigationTextField(email)
                    ErrorNavigationTextField(phone)
                }
            }
        }
        FormGroupCard(address, Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FormGroup(address) {
                    ErrorNavigationTextField(street)
                    ErrorNavigationTextField(city)
                    ErrorNavigationTextField(postalCode)
                    ErrorNavigationTextField(building)
                    ErrorNavigationTextField(unit)
                    FormField(access) { FormTextArea(access, Modifier.fillMaxWidth()) }
                }
            }
        }
        SubmitButton("Validate and scroll to first field error") {
            form.validateForSubmit()
        }
        TextButton(
            onClick = {
                email.setServerErrors(ValidationError("emailAlreadyRegistered"))
            }
        ) {
            Text("Simulate server error on email")
        }
        TextButton(
            onClick = {
                form.setServerErrors(ValidationError("requestTemporarilyLocked"))
            }
        ) {
            Text("Simulate form-wide server error")
        }
    }
}

@Composable
private fun ErrorNavigationTextField(
    field: io.github.ahmadrahahleh91.formx.compose.ComposeFieldState<String>
) {
    FormField(field) { FormOutlinedTextField(field, Modifier.fillMaxWidth()) }
}
