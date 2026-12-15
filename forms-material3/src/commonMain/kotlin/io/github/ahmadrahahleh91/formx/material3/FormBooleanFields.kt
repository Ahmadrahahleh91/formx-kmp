package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.ahmadrahahleh91.formx.FieldState
import io.github.ahmadrahahleh91.formx.compose.ComposeFieldState

/** Optional Material 3 checkbox adapter for a boolean [field]. A user toggle marks it touched. */
@Composable
public fun FormCheckbox(
    field: ComposeFieldState<Boolean>,
    modifier: Modifier = Modifier,
    label: @Composable (() -> Unit)? = null,
    style: FormControlStyle = FormControlStyle.Material,
) {
    Column(modifier = modifier) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        if (style == FormControlStyle.Platform) {
            FormPlatformBoolean(
                checked = field.value,
                onCheckedChange = { value -> field.update(value); field.markTouched() },
                enabled = field.isEnabled, checkbox = true,
                accessibilityLabel = field.metadata.label, modifier = Modifier,
            )
        } else Checkbox(
            checked = field.value,
            onCheckedChange = { value ->
                field.update(value)
                field.markTouched()
            },
            enabled = field.isEnabled,
        )
        if (label != null) {
            Spacer(Modifier.width(12.dp))
            Box(Modifier.weight(1f, fill = false)) { label() }
        }
      }
      FormErrorText(field)
    }
}

/** Optional Material 3 switch adapter for a boolean [field]. A user toggle marks it touched. */
@Composable
public fun FormSwitch(
    field: ComposeFieldState<Boolean>,
    modifier: Modifier = Modifier,
    label: @Composable (() -> Unit)? = null,
    style: FormControlStyle = FormControlStyle.Material,
) {
    Column(modifier = modifier) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        if (style == FormControlStyle.Platform) {
            FormPlatformBoolean(
                checked = field.value,
                onCheckedChange = { value -> field.update(value); field.markTouched() },
                enabled = field.isEnabled, checkbox = false,
                accessibilityLabel = field.metadata.label, modifier = Modifier,
            )
        } else Switch(
            checked = field.value,
            onCheckedChange = { value ->
                field.update(value)
                field.markTouched()
            },
            enabled = field.isEnabled,
        )
        if (label != null) {
            Spacer(Modifier.width(12.dp))
            Box(Modifier.weight(1f, fill = false)) { label() }
        }
      }
      FormErrorText(field)
    }
}

/** Displays the first localized validation error; custom text callbacks still receive the original code for [field] when it is touched. */
@Composable
public fun FormErrorText(
    field: FieldState<*>,
    modifier: Modifier = Modifier,
    text: @Composable (code: String) -> Unit = { code ->
        val error = field.validation.errors.values.firstOrNull { it.code == code }
        if (error != null) Text(text = formXErrorMessage(error), modifier = modifier, color = androidx.compose.material3.MaterialTheme.colorScheme.error)
    },
) {
    if (field.isTouched) {
        field.validation.errors.values.firstOrNull()?.let { error -> text(error.code) }
    }
}
