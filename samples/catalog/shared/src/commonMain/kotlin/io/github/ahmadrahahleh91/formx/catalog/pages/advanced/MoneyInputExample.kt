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
import io.github.ahmadrahahleh91.formx.material3.FormMoney
import io.github.ahmadrahahleh91.formx.material3.FormMoneyField
import io.github.ahmadrahahleh91.formx.material3.formatFormMoney
import io.github.ahmadrahahleh91.formx.material3.money

private val amountKey = formKey<FormMoney?>("advanced.amount")
private val moneyDefinition = formDefinition {
    field(amountKey, initial = null) {
        metadata(
            FieldMetadata(
                label = "Estimated cost",
                description = "Between 10.000 and 5,000.000 JOD",
            )
        )
        validators(Validator { if (it == null) ValidationError("required") else null })
        validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
    }
}
private val moneySavers = formValueSavers { money(amountKey) }

@Composable
internal fun MoneyInputExample() {
    val form = rememberSaveableFormState(moneyDefinition, moneySavers)
    val amount = form.rememberFieldState(amountKey)
    var submitted by rememberSaveable { mutableStateOf(false) }

    AdvancedExampleCard("Request budget") {
        FormMoneyField(
            field = amount,
            currencyCode = "JOD",
            modifier = Modifier.fillMaxWidth(),
            minimumMinor = 10_000,
            maximumMinor = 5_000_000,
        )
        amount.value?.let { Text("Stored: ${it.amountMinor} minor units · ${formatFormMoney(it)}") }
        SubmitAction { submitted = form.validateForSubmit().isValid }
        if (submitted) Text("Exact amount accepted.", color = MaterialTheme.colorScheme.primary)
    }
}
