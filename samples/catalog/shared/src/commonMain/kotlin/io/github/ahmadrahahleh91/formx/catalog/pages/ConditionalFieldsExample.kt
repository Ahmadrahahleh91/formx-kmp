package io.github.ahmadrahahleh91.formx.catalog.pages

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.ahmadrahahleh91.formx.FieldMetadata
import io.github.ahmadrahahleh91.formx.ValidationTrigger
import io.github.ahmadrahahleh91.formx.compose.FormConditional
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.material3.FormOutlinedTextField
import io.github.ahmadrahahleh91.formx.material3.FormRadioGroup
import io.github.ahmadrahahleh91.formx.material3.FormRadioOption
import io.github.ahmadrahahleh91.formx.minLength
import io.github.ahmadrahahleh91.formx.required

private val accountTypeKey = formKey<String>("conditional.accountType")
private val vatNumberKey = formKey<String>("conditional.vatNumber")
private val conditionalDefinition = formDefinition {
    field(accountTypeKey, initial = "individual")
    field(vatNumberKey, initial = "") {
        metadata(FieldMetadata(label = "VAT number"))
        validators(required(), minLength(8))
        validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
    }
}

@Composable
internal fun ConditionalFieldsExample() {
    val form = rememberSaveableFormState(conditionalDefinition)
    val accountType = form.rememberFieldState(accountTypeKey)
    val vatNumber = form.rememberFieldState(vatNumberKey)
    var submitted by rememberSaveable { mutableStateOf(false) }

    ExampleCard("Account type") {
        FormRadioGroup(
            accountType,
            listOf(
                FormRadioOption("individual", "Individual"),
                FormRadioOption("company", "Company"),
            ),
        )
        FormConditional(
            visible = accountType.value == "company",
            fields = listOf(vatNumber),
        ) {
            FormOutlinedTextField(vatNumber, Modifier.fillMaxWidth())
        }
        SubmitButton("Save account") { submitted = form.validateForSubmit().isValid }
        if (submitted) SuccessMessage("Submitted values: ${form.values().keys.joinToString()}")
    }
}
