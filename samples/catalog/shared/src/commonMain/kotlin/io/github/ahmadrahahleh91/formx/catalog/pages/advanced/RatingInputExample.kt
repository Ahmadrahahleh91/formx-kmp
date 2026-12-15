package io.github.ahmadrahahleh91.formx.catalog.pages.advanced

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.ahmadrahahleh91.formx.FieldMetadata
import io.github.ahmadrahahleh91.formx.ValidationError
import io.github.ahmadrahahleh91.formx.ValidationTrigger
import io.github.ahmadrahahleh91.formx.Validator
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.material3.FormRatingField

private val ratingKey = formKey<Int?>("advanced.rating")
private val ratingDefinition = formDefinition {
    field(ratingKey, initial = null) {
        metadata(
            FieldMetadata(
                label = "Service satisfaction",
                description = "Select a score from one to five.",
            )
        )
        validators(Validator { if (it == null) ValidationError("required") else null })
        validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
    }
}

@Composable
internal fun RatingInputExample() {
    val form = rememberSaveableFormState(ratingDefinition)
    val rating = form.rememberFieldState(ratingKey)

    AdvancedExampleCard("Close the service request") {
        FormRatingField(rating, Modifier.fillMaxWidth())
        rating.value?.let { Text("Typed API value: $it") }
        SubmitAction { form.validateForSubmit() }
    }
}
