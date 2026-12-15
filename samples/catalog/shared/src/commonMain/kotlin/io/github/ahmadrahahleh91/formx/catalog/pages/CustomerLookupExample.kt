package io.github.ahmadrahahleh91.formx.catalog.pages

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.ahmadrahahleh91.formx.compose.formValueSavers
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.material3.FormLookupField

private data class CatalogCustomer(val id: String, val name: String)

private val customerLookupKey = formKey<CatalogCustomer?>("lookup.customer")
private val lookupDefinition = formDefinition { field(customerLookupKey, initial = null) }
private val lookupSavers = formValueSavers {
    value(
        customerLookupKey,
        save = { customer -> customer?.let { listOf(it.id, it.name) } },
        restore = { saved ->
            (saved as? List<*>)?.let { CatalogCustomer(it[0] as String, it[1] as String) }
        },
    )
}
private val catalogCustomers =
    listOf(
        CatalogCustomer("cus-100", "Aster Trading"),
        CatalogCustomer("cus-101", "Northstar Clinic"),
        CatalogCustomer("cus-102", "Rayan Services"),
    )

@Composable
internal fun CustomerLookupExample() {
    val form = rememberSaveableFormState(lookupDefinition, lookupSavers)
    val customer = form.rememberFieldState(customerLookupKey)
    ExampleCard("Assign customer") {
        FormLookupField(
            field = customer,
            items = catalogCustomers,
            itemLabel = CatalogCustomer::name,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Customer") },
        )
        customer.value?.let { selected ->
            Text("Stored API value: ${selected.id}", style = MaterialTheme.typography.bodySmall)
        }
    }
}
