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
import io.github.ahmadrahahleh91.formx.material3.FormRadioGroup
import io.github.ahmadrahahleh91.formx.material3.FormRadioOption
import io.github.ahmadrahahleh91.formx.material3.FormSwitch
import io.github.ahmadrahahleh91.formx.required

private val checkoutCustomerKey = groupKey("checkout.customer")
private val checkoutNameKey = formKey<String>("checkout.name")
private val checkoutEmailKey = formKey<String>("checkout.email")
private val checkoutDeliveryKey = formKey<String>("checkout.delivery")
private val checkoutSmsKey = formKey<Boolean>("checkout.sms")
private val checkoutGiftKey = formKey<Boolean>("checkout.gift")
private val checkoutDefinition = formDefinition {
    group(checkoutCustomerKey) {
        metadata(GroupMetadata("Delivery details", "A checkout-style form with choices."))
        field(checkoutNameKey, initial = "") {
            metadata(FieldMetadata(label = "Full name"))
            validators(required())
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        field(checkoutEmailKey, initial = "") {
            metadata(FieldMetadata(label = "Receipt email"))
            validators(required(), email())
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        field(checkoutDeliveryKey, initial = "standard")
        field(checkoutSmsKey, initial = false)
        field(checkoutGiftKey, initial = false)
    }
}

@Composable
internal fun CheckoutExample() {
    val form = rememberSaveableFormState(checkoutDefinition)
    val customer = form.rememberGroupState(checkoutCustomerKey)
    val name = form.rememberFieldState(checkoutNameKey)
    val email = form.rememberFieldState(checkoutEmailKey)
    val delivery = form.rememberFieldState(checkoutDeliveryKey)
    val sms = form.rememberFieldState(checkoutSmsKey)
    val gift = form.rememberFieldState(checkoutGiftKey)
    var submitted by rememberSaveable { mutableStateOf(false) }
    CatalogGroupCard(customer, Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            FormGroup(customer) {
                FormOutlinedTextField(name, Modifier.fillMaxWidth())
                FormOutlinedTextField(email, Modifier.fillMaxWidth())
                Text("Delivery speed", style = MaterialTheme.typography.titleSmall)
                FormRadioGroup(
                    delivery,
                    listOf(
                        FormRadioOption("standard", "Standard — arrives in 3–5 days"),
                        FormRadioOption("express", "Express — arrives tomorrow"),
                        FormRadioOption("pickup", "Store pickup — ready today"),
                    ),
                )
                FormSwitch(sms, label = { Text("Send SMS delivery updates") })
                FormCheckbox(gift, label = { Text("This is a gift") })
            }
            SubmitButton("Place order") { submitted = form.validateForSubmit().isValid }
            if (submitted) SuccessMessage("Checkout details are valid. Proceed to payment.")
        }
    }
}
