package io.github.ahmadrahahleh91.formx.catalog.pages.advanced

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.ahmadrahahleh91.formx.FieldMetadata
import io.github.ahmadrahahleh91.formx.ValidationTrigger
import io.github.ahmadrahahleh91.formx.compose.formValueSavers
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.material3.FormPhoneField
import io.github.ahmadrahahleh91.formx.material3.FormPhoneNumber
import io.github.ahmadrahahleh91.formx.material3.phoneNumber as phoneNumberSaver
import io.github.ahmadrahahleh91.formx.material3.phoneNumber

private val phoneKey = formKey<FormPhoneNumber?>("advanced.phone")
private val phoneDefinition = formDefinition {
    field(phoneKey, initial = null) {
        metadata(FieldMetadata(label = "Mobile number"))
        validators(phoneNumber())
        validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
    }
}
private val phoneSavers = formValueSavers { phoneNumberSaver(phoneKey) }

@Composable
internal fun PhoneInputExample() {
    val form = rememberSaveableFormState(phoneDefinition, phoneSavers)
    val phone = form.rememberFieldState(phoneKey)
    var submitted by rememberSaveable { mutableStateOf(false) }

    AdvancedExampleCard("Contact verification") {
        FormPhoneField(field = phone, modifier = Modifier.fillMaxWidth())
        phone.value?.let { Text("API value: ${it.internationalNumber}") }
        SubmitAction { submitted = form.validateForSubmit().isValid }
        if (submitted) Text("Phone number accepted.", color = MaterialTheme.colorScheme.primary)
    }
}
