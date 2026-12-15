package io.github.ahmadrahahleh91.formx.catalog.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.groupKey
import io.github.ahmadrahahleh91.formx.material3.FormNumberCounter
import io.github.ahmadrahahleh91.formx.min

private val reservationGuestsGroupKey = groupKey("reservation.guests")
private val reservationAdultsKey = formKey<Int>("reservation.adults")
private val reservationChildrenKey = formKey<Int>("reservation.children")
private val reservationHighChairsKey = formKey<Int>("reservation.highChairs")
private val reservationDefinition = formDefinition {
    group(reservationGuestsGroupKey) {
        metadata(
            GroupMetadata("Guest count", "Choose seating requirements for this dinner reservation.")
        )
        field(reservationAdultsKey, initial = 2) {
            metadata(
                FieldMetadata(label = "Adults", description = "At least one adult is required.")
            )
            validators(min(1))
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        field(reservationChildrenKey, initial = 0) {
            metadata(FieldMetadata(label = "Children", description = "Ages 2–12."))
            validators(min(0))
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        field(reservationHighChairsKey, initial = 0) {
            metadata(
                FieldMetadata(label = "High chairs", description = "Reserve only what you need.")
            )
            validators(min(0))
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
    }
}

@Composable
internal fun TableReservationExample() {
    val form = rememberSaveableFormState(reservationDefinition)
    val guests = form.rememberGroupState(reservationGuestsGroupKey)
    val adults = form.rememberFieldState(reservationAdultsKey)
    val children = form.rememberFieldState(reservationChildrenKey)
    val highChairs = form.rememberFieldState(reservationHighChairsKey)
    var submitted by rememberSaveable { mutableStateOf(false) }

    CatalogGroupCard(guests, Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            FormGroup(guests) {
                FormNumberCounter(adults, minimum = 1, maximum = 12)
                FormNumberCounter(children, minimum = 0, maximum = 12)
                FormNumberCounter(highChairs, minimum = 0, maximum = 4)
            }
            SubmitButton("Reserve table") { submitted = form.validateForSubmit().isValid }
            if (submitted)
                SuccessMessage(
                    "Your request for ${adults.value + children.value} guests is ready. No table has been booked."
                )
        }
    }
}
