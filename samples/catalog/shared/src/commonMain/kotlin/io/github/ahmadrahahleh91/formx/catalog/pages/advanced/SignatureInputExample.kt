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
import io.github.ahmadrahahleh91.formx.material3.FormSignature
import io.github.ahmadrahahleh91.formx.material3.FormSignatureField
import io.github.ahmadrahahleh91.formx.material3.signature

private val signatureKey = formKey<FormSignature?>("advanced.signature")
private val signatureDefinition = formDefinition {
    field(signatureKey, initial = null) {
        metadata(
            FieldMetadata(
                label = "Approval signature",
                description = "Sign with your finger or stylus.",
            )
        )
        validators(Validator { if (it == null) ValidationError("required") else null })
        validateOn(ValidationTrigger.Submit)
    }
}
private val signatureSavers = formValueSavers { signature(signatureKey) }

@Composable
internal fun SignatureInputExample() {
    val form = rememberSaveableFormState(signatureDefinition, signatureSavers)
    val signature = form.rememberFieldState(signatureKey)

    AdvancedExampleCard("Authorize the request") {
        FormSignatureField(signature, Modifier.fillMaxWidth())
        signature.value?.let { Text("Stored strokes: ${it.strokes.size}") }
        SubmitAction { form.validateForSubmit() }
    }
}
