package io.github.ahmadrahahleh91.formx.catalog.pages

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.material3.FormNumberTextField

private val budgetKey = formKey<Int?>("numeric.budget")
private val numericDefinition = formDefinition { field(budgetKey, initial = null) }

@Composable
internal fun NumericInputExample() {
    val form = rememberSaveableFormState(numericDefinition)
    ExampleCard("Budget") {
        FormNumberTextField(form.rememberFieldState(budgetKey), Modifier.fillMaxWidth(), 0, 100_000)
    }
}
