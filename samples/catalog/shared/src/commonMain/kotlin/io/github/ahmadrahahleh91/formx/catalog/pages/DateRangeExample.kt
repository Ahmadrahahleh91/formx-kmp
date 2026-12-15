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
import io.github.ahmadrahahleh91.formx.GroupValidator
import io.github.ahmadrahahleh91.formx.ValidationError
import io.github.ahmadrahahleh91.formx.ValidationTrigger
import io.github.ahmadrahahleh91.formx.Validator
import io.github.ahmadrahahleh91.formx.compose.FormGroup
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberGroupState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.groupKey
import io.github.ahmadrahahleh91.formx.material3.FormDatePickerField

private val bookingDatesGroupKey = groupKey("booking.dates")
private val bookingStartDateKey = formKey<Long?>("booking.startDate")
private val bookingEndDateKey = formKey<Long?>("booking.endDate")
private val bookingDatesDefinition = formDefinition {
    group(bookingDatesGroupKey) {
        metadata(GroupMetadata("Stay dates", "The checkout date must be after the check-in date."))
        field(bookingStartDateKey, initial = null) {
            metadata(FieldMetadata(label = "Check-in date"))
            validators(
                Validator { value -> if (value == null) ValidationError("required") else null }
            )
            validateOn(ValidationTrigger.Blur, ValidationTrigger.Submit)
        }
        field(bookingEndDateKey, initial = null) {
            metadata(FieldMetadata(label = "Check-out date"))
            validators(
                Validator { value -> if (value == null) ValidationError("required") else null }
            )
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        validators(
            GroupValidator { values ->
                val start = values[bookingStartDateKey].value
                val end = values[bookingEndDateKey].value
                if (start != null && end != null && end <= start)
                    ValidationError("endMustBeAfterStart")

                else null
            }
        )
        validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
    }
}

@Composable
internal fun DateRangeExample() {
    val form = rememberSaveableFormState(bookingDatesDefinition)
    val dates = form.rememberGroupState(bookingDatesGroupKey)
    val startDate = form.rememberFieldState(bookingStartDateKey)
    val endDate = form.rememberFieldState(bookingEndDateKey)
    var submitted by rememberSaveable { mutableStateOf(false) }

    CatalogGroupCard(dates, Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            FormGroup(dates) {
                FormDatePickerField(startDate, Modifier.fillMaxWidth())
                FormDatePickerField(endDate, Modifier.fillMaxWidth())

            }
            SubmitButton("Continue booking") { submitted = form.validateForSubmit().isValid }
            if (submitted) SuccessMessage("The date range is valid and the booking can continue.")
        }
    }
}
