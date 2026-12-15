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
import io.github.ahmadrahahleh91.formx.ValidationError
import io.github.ahmadrahahleh91.formx.ValidationTrigger
import io.github.ahmadrahahleh91.formx.Validator
import io.github.ahmadrahahleh91.formx.compose.formValueSavers
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.material3.FormDateRange
import io.github.ahmadrahahleh91.formx.material3.FormDateRangePickerField
import io.github.ahmadrahahleh91.formx.material3.dateRange

private val travelDatesKey = formKey<FormDateRange?>("advanced.travelDates")
private val dateRangeDefinition = formDefinition {
    field(travelDatesKey, initial = null) {
        metadata(FieldMetadata(label = "Travel dates"))
        validators(Validator { if (it == null) ValidationError("required") else null })
        validateOn(ValidationTrigger.Submit)
    }
}
private val dateRangeSavers = formValueSavers { dateRange(travelDatesKey) }

@Composable
internal fun DateRangePickerExample() {
    val form = rememberSaveableFormState(dateRangeDefinition, dateRangeSavers)
    val dates = form.rememberFieldState(travelDatesKey)
    var submitted by rememberSaveable { mutableStateOf(false) }

    AdvancedExampleCard("Business travel") {
        FormDateRangePickerField(dates, Modifier.fillMaxWidth())
        SubmitAction { submitted = form.validateForSubmit().isValid }
        if (submitted)
            Text(
                "The typed date range can now be submitted.",
                color = MaterialTheme.colorScheme.primary,
            )
    }
}
