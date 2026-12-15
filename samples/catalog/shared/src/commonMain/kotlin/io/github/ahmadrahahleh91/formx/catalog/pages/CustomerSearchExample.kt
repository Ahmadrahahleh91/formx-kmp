package io.github.ahmadrahahleh91.formx.catalog.pages

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.ahmadrahahleh91.formx.compose.formValueSavers
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.material3.FormAutocompleteField

private data class SearchCustomer(val id: String, val name: String)

private val customerLookupKey = formKey<SearchCustomer?>("lookup.customer")
private val lookupDefinition = formDefinition { field(customerLookupKey, initial = null) }
private val lookupSavers = formValueSavers {
    value(
        customerLookupKey,
        save = { customer -> customer?.let { listOf(it.id, it.name) } },
        restore = { saved ->
            (saved as? List<*>)?.let { SearchCustomer(it[0] as String, it[1] as String) }
        },
    )
}
private val catalogCustomers =
    listOf(
        SearchCustomer("cus-100", "Aster Trading"),
        SearchCustomer("cus-101", "Northstar Clinic"),
        SearchCustomer("cus-102", "Rayan Services"),
    )

@Composable
internal fun CustomerSearchExample() {
    val form = rememberSaveableFormState(lookupDefinition, lookupSavers)
    val customer = form.rememberFieldState(customerLookupKey)
    var query by rememberSaveable { mutableStateOf("") }
    ExampleCard("Search customer") {
        FormAutocompleteField(
            field = customer,
            query = query,
            suggestions = catalogCustomers.filter { it.name.contains(query, true) },
            onQueryChange = { query = it },
            itemLabel = SearchCustomer::name,
            isLoading = false,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
