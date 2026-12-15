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
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.material3.FormOtpField

private val otpKey = formKey<String>("advanced.otp")
private val otpDefinition = formDefinition {
    field(otpKey, initial = "") {
        metadata(
            FieldMetadata(label = "Verification code", description = "Enter the six-digit code.")
        )
        validators(
            Validator { code -> if (code.length != 6) ValidationError("invalidOtp") else null }
        )
        validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
    }
}

@Composable
internal fun OtpInputExample() {
    val form = rememberSaveableFormState(otpDefinition)
    val otp = form.rememberFieldState(otpKey)
    var submitted by rememberSaveable { mutableStateOf(false) }

    AdvancedExampleCard("Verify sign-in") {
        FormOtpField(otp, Modifier.fillMaxWidth(), length = 6)
        SubmitAction { submitted = form.validateForSubmit().isValid }
        if (submitted)
            Text("Verification code accepted.", color = MaterialTheme.colorScheme.primary)
    }
}
