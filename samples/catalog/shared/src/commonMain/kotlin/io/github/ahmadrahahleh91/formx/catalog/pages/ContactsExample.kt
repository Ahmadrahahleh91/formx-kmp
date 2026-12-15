package io.github.ahmadrahahleh91.formx.catalog.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.ahmadrahahleh91.formx.FieldMetadata
import io.github.ahmadrahahleh91.formx.ListMetadata
import io.github.ahmadrahahleh91.formx.ValidationTrigger
import io.github.ahmadrahahleh91.formx.compose.FormList
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberListState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.listKey
import io.github.ahmadrahahleh91.formx.material3.FormErrorText
import io.github.ahmadrahahleh91.formx.material3.FormOutlinedTextField
import io.github.ahmadrahahleh91.formx.minLength
import io.github.ahmadrahahleh91.formx.required

private val contactsNameKey = formKey<String>("contacts.name")
private val contactsPhoneKey = listKey<String>("contacts.phones")
private val contactsDefinition = formDefinition {
    field(contactsNameKey, initial = "") {
        metadata(FieldMetadata(label = "Contact name"))
        validators(required())
        validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
    }
    list(contactsPhoneKey, initial = listOf("")) {
        metadata(ListMetadata("Phone numbers", "A repeatable scalar list."))
        validators(required(), minLength(7))
        validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
    }
}

@Composable
internal fun ContactsExample() {
    val form = rememberSaveableFormState(contactsDefinition)
    val name = form.rememberFieldState(contactsNameKey)
    val phones = form.rememberListState(contactsPhoneKey)
    var submitted by rememberSaveable { mutableStateOf(false) }
    RealFormSection("Contact information", "Choose someone we can reach in an emergency.") {
        FormOutlinedTextField(name, Modifier.fillMaxWidth())
        FormList(phones) {
            Text(metadata.label.orEmpty(), style = MaterialTheme.typography.titleSmall)
            Text(metadata.description.orEmpty(), style = MaterialTheme.typography.bodySmall)
            list.items.forEachIndexed { index, phone ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedTextField(
                        phone.value,
                        phone::update,
                        Modifier.weight(1f),
                        label = { Text("Phone ${index + 1}") },
                        isError = phone.isTouched && phone.validation.errors.isNotEmpty(),
                    )
                    if (list.items.size > 1)
                        TextButton(onClick = { list.remove(phone.id) }) { Text("Remove") }
                }
                FormErrorText(phone)
            }
            TextButton(onClick = { list.add("") }) { Text("Add phone number") }
        }
        SubmitButton("Save emergency contact") { submitted = form.validateForSubmit().isValid }
        if (submitted) SuccessMessage("The emergency contact can now be saved.")
    }
}
