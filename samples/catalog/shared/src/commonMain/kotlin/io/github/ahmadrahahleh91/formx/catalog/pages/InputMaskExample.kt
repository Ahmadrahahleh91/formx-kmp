package io.github.ahmadrahahleh91.formx.catalog.pages

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.material3.FormInputMask
import io.github.ahmadrahahleh91.formx.material3.FormMaskedTextField

private val mobileNumberKey = formKey<String>("masked.mobile")
private val maskedDefinition = formDefinition { field(mobileNumberKey, initial = "") }

@Composable
internal fun InputMaskExample() {
    val form = rememberSaveableFormState(maskedDefinition)
    val phone = form.rememberFieldState(mobileNumberKey)
    ExampleCard("Mobile number") {
        FormMaskedTextField(phone, FormInputMask("### ### ####"), Modifier.fillMaxWidth())
        Text("Stored digits: ${phone.value}", style = MaterialTheme.typography.bodySmall)
    }
}
