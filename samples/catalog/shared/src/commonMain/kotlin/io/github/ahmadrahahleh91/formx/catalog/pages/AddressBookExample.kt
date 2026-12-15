package io.github.ahmadrahahleh91.formx.catalog.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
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
import io.github.ahmadrahahleh91.formx.FieldMetadata
import io.github.ahmadrahahleh91.formx.GroupMetadata
import io.github.ahmadrahahleh91.formx.ListMetadata
import io.github.ahmadrahahleh91.formx.ValidationTrigger
import io.github.ahmadrahahleh91.formx.compose.FormGroup
import io.github.ahmadrahahleh91.formx.compose.FormGroupList
import io.github.ahmadrahahleh91.formx.compose.FormList
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberGroupListState
import io.github.ahmadrahahleh91.formx.compose.rememberGroupState
import io.github.ahmadrahahleh91.formx.compose.rememberListState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.groupKey
import io.github.ahmadrahahleh91.formx.groupListKey
import io.github.ahmadrahahleh91.formx.listKey
import io.github.ahmadrahahleh91.formx.material3.FormOutlinedTextField
import io.github.ahmadrahahleh91.formx.required

private val addressBookKey = groupKey("addressBook")
private val deliveryAddressesKey = groupListKey("addressBook.addresses")
private val addressLabelKey = formKey<String>("address.label")
private val addressCityKey = formKey<String>("address.city")
private val addressStreetKey = formKey<String>("address.street")
private val addressTagsKey = listKey<String>("address.tags")
private val addressBookDefinition = formDefinition {
    group(addressBookKey) {
        metadata(
            GroupMetadata(
                "Saved delivery addresses",
                "Each address is an independently validated group.",
            )
        )
        groupList(deliveryAddressesKey, initialSize = 1) {
            metadata(ListMetadata("Addresses", "Add home, office, or pickup locations."))
            field(addressLabelKey, initial = "Home") {
                metadata(FieldMetadata(label = "Address label"))
                validators(required())
                validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
            }
            field(addressCityKey, initial = "") {
                metadata(FieldMetadata(label = "City"))
                validators(required())
                validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
            }
            field(addressStreetKey, initial = "") {
                metadata(FieldMetadata(label = "Street address"))
                validators(required())
                validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
            }
            list(addressTagsKey, initial = listOf("Default")) {
                metadata(ListMetadata("Delivery notes"))
            }
        }
    }
}

@Composable
internal fun AddressBookExample() {
    val form = rememberSaveableFormState(addressBookDefinition)
    val addressBook = form.rememberGroupState(addressBookKey)
    val addresses = form.rememberGroupListState(deliveryAddressesKey)
    var submitted by rememberSaveable { mutableStateOf(false) }
    CatalogGroupCard(addressBook, Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            FormGroup(addressBook) {
                Text(
                    addresses.metadata.label.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    addresses.metadata.description.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                )
                FormGroupList(addresses) {
                    items.forEachIndexed { index, itemScope ->
                        val label = itemScope.rememberFieldState(addressLabelKey)
                        val city = itemScope.rememberFieldState(addressCityKey)
                        val street = itemScope.rememberFieldState(addressStreetKey)
                        val tags = itemScope.rememberListState(addressTagsKey)
                        Card(Modifier.fillMaxWidth()) {
                            Column(
                                Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    "Address ${index + 1}",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                FormOutlinedTextField(label, Modifier.fillMaxWidth())
                                FormOutlinedTextField(city, Modifier.fillMaxWidth())
                                FormOutlinedTextField(street, Modifier.fillMaxWidth())
                                FormList(tags) {
                                    Text(
                                        "Notes: ${list.items.joinToString { it.value }}",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    TextButton(onClick = { list.add("Ring the bell") }) {
                                        Text("Add delivery note")
                                    }
                                }
                                if (addresses.items.size > 1)
                                    TextButton(onClick = { addresses.remove(itemScope.item.id) }) {
                                        Text("Remove address")
                                    }
                            }
                        }
                    }
                    TextButton(onClick = addresses::add) { Text("Add another address") }
                }
            }
            SubmitButton("Save addresses") { submitted = form.validateForSubmit().isValid }
            if (submitted) SuccessMessage("Every saved address is ready for delivery.")
        }
    }
}
