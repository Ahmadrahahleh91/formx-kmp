package io.github.ahmadrahahleh91.formx.catalog.pages.advanced

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.ahmadrahahleh91.formx.FieldMetadata
import io.github.ahmadrahahleh91.formx.ValidationError
import io.github.ahmadrahahleh91.formx.ValidationTrigger
import io.github.ahmadrahahleh91.formx.Validator
import io.github.ahmadrahahleh91.formx.compose.formValueSavers
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.material3.FormLocation
import io.github.ahmadrahahleh91.formx.material3.FormLocationPickerField
import io.github.ahmadrahahleh91.formx.material3.location

private val locationKey = formKey<FormLocation?>("advanced.location")
private val locationDefinition = formDefinition {
    field(locationKey, initial = null) {
        metadata(FieldMetadata(label = "Site location", placeholder = "Choose a site"))
        validators(Validator { if (it == null) ValidationError("required") else null })
        validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
    }
}
private val locationSavers = formValueSavers { location(locationKey) }
private val officeLocations =
    listOf(
        FormLocation("amman-hq", "Amman headquarters", 31.9454, 35.9284),
        FormLocation("irbid-office", "Irbid office", 32.5568, 35.8469),
        FormLocation("aqaba-branch", "Aqaba branch", 29.5321, 35.0063),
    )

@Composable
internal fun LocationPickerExample() {
    val form = rememberSaveableFormState(locationDefinition, locationSavers)
    val location = form.rememberFieldState(locationKey)

    AdvancedExampleCard("Schedule an on-site visit") {
        FormLocationPickerField(location, officeLocations, Modifier.fillMaxWidth())
        location.value?.let { Text("API value: ${it.id} (${it.latitude}, ${it.longitude})") }
        SubmitAction { form.validateForSubmit() }
    }
}
