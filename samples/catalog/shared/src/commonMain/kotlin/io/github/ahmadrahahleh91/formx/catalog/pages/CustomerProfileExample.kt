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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.ahmadrahahleh91.formx.FieldMetadata
import io.github.ahmadrahahleh91.formx.GroupMetadata
import io.github.ahmadrahahleh91.formx.ValidationTrigger
import io.github.ahmadrahahleh91.formx.compose.FormGroup
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberGroupState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.email
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.groupKey
import io.github.ahmadrahahleh91.formx.material3.FormCheckbox
import io.github.ahmadrahahleh91.formx.material3.FormOutlinedTextField
import io.github.ahmadrahahleh91.formx.material3.FormSwitch
import io.github.ahmadrahahleh91.formx.minLength
import io.github.ahmadrahahleh91.formx.required

private val customerIdentityGroupKey = groupKey("customerProfile.identity")
private val customerAddressGroupKey = groupKey("customerProfile.address")
private val customerPreferencesGroupKey = groupKey("customerProfile.preferences")
private val customerFullNameKey = formKey<String>("customerProfile.fullName")
private val customerEmailKey = formKey<String>("customerProfile.email")
private val customerCompanyKey = formKey<String>("customerProfile.company")
private val customerStreetKey = formKey<String>("customerProfile.street")
private val customerCityKey = formKey<String>("customerProfile.city")
private val customerPostalCodeKey = formKey<String>("customerProfile.postalCode")
private val customerUpdatesKey = formKey<Boolean>("customerProfile.updates")
private val customerInvoiceKey = formKey<Boolean>("customerProfile.invoice")
private val customerProfileDefinition = formDefinition {
    group(customerIdentityGroupKey) {
        metadata(
            GroupMetadata("Contact details", "Who should we contact about this customer account?")
        )
        field(customerFullNameKey, initial = "") {
            metadata(FieldMetadata(label = "Full name"))
            validators(required())
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        field(customerEmailKey, initial = "") {
            metadata(FieldMetadata(label = "Business email"))
            validators(required(), email())
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        field(customerCompanyKey, initial = "") {
            metadata(FieldMetadata(label = "Company name"))
            validators(required())
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
    }
    group(customerAddressGroupKey) {
        metadata(GroupMetadata("Billing address", "Used for invoices and account verification."))
        field(customerStreetKey, initial = "") {
            metadata(FieldMetadata(label = "Street address"))
            validators(required())
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        field(customerCityKey, initial = "") {
            metadata(FieldMetadata(label = "City"))
            validators(required())
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        field(customerPostalCodeKey, initial = "") {
            metadata(FieldMetadata(label = "Postal code"))
            validators(required(), minLength(4))
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
    }
    group(customerPreferencesGroupKey) {
        metadata(
            GroupMetadata(
                "Account preferences",
                "Choose how this customer receives account information.",
            )
        )
        field(customerUpdatesKey, initial = true)
        field(customerInvoiceKey, initial = true)
    }
}

@Composable
internal fun CustomerProfileExample() {
    val form = rememberSaveableFormState(customerProfileDefinition)
    val identity = form.rememberGroupState(customerIdentityGroupKey)
    val address = form.rememberGroupState(customerAddressGroupKey)
    val preferences = form.rememberGroupState(customerPreferencesGroupKey)
    val fullName = form.rememberFieldState(customerFullNameKey)
    val email = form.rememberFieldState(customerEmailKey)
    val company = form.rememberFieldState(customerCompanyKey)
    val street = form.rememberFieldState(customerStreetKey)
    val city = form.rememberFieldState(customerCityKey)
    val postalCode = form.rememberFieldState(customerPostalCodeKey)
    val updates = form.rememberFieldState(customerUpdatesKey)
    val invoices = form.rememberFieldState(customerInvoiceKey)
    var submitted by rememberSaveable { mutableStateOf(false) }

    CatalogGroupCard(identity, Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            FormGroup(identity) {
                FormOutlinedTextField(fullName, Modifier.fillMaxWidth())
                FormOutlinedTextField(email, Modifier.fillMaxWidth())
                FormOutlinedTextField(company, Modifier.fillMaxWidth())
            }
        }
    }
    CatalogGroupCard(address, Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            FormGroup(address) {
                FormOutlinedTextField(street, Modifier.fillMaxWidth())
                FormOutlinedTextField(city, Modifier.fillMaxWidth())
                FormOutlinedTextField(postalCode, Modifier.fillMaxWidth())
            }
        }
    }
    CatalogGroupCard(preferences, Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            FormGroup(preferences) {
                FormSwitch(updates, label = { Text("Send account updates by email") })
                FormCheckbox(invoices, label = { Text("Email invoices automatically") })
            }
        }
    }
    SubmitButton("Save customer profile") { submitted = form.validateForSubmit().isValid }
    if (submitted)
        SuccessMessage("Every group is valid. The complete customer profile can now be saved.")
}
