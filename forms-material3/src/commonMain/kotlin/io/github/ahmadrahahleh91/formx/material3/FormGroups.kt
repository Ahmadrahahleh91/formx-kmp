package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Card
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import io.github.ahmadrahahleh91.formx.compose.ComposeFieldState
import io.github.ahmadrahahleh91.formx.compose.FormGroupState

/** One Material3 radio option. The application retains ownership of the option values. */
public data class FormRadioOption<T>(
    public val value: T,
    public val label: String,
)

/**
 * Optional Material3 radio-group adapter for a typed [field]. Selecting an option marks it touched.
 */
@Composable
public fun <T> FormRadioGroup(
    field: ComposeFieldState<T>,
    options: List<FormRadioOption<T>>,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        options.forEach { option ->
            val selected = field.value == option.value
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier =
                    Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        .selectable(
                            selected = selected,
                            enabled = field.isEnabled,
                            role = Role.RadioButton,
                            onClick = {
                                field.update(option.value)
                                field.markTouched()
                            },
                        )
            ) {
                RadioButton(
                    selected = selected,
                    onClick = null,
                    enabled = field.isEnabled,
                )
                Text(option.label, modifier = Modifier.weight(1f))
            }
        }
        FormErrorText(field)
    }
}

/**
 * Optional Material3 presentation for a logical group. The group remains layout-neutral in core.
 */
@Composable
public fun FormGroupCard(
    group: FormGroupState,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Card(modifier = modifier) {
        Column {
            group.metadata.title?.let { Text(it) }
            group.metadata.description?.let { Text(it) }
            content()
            group.validation.errors.values.firstOrNull()?.let { Text(formXErrorMessage(it), color = androidx.compose.material3.MaterialTheme.colorScheme.error) }
        }
    }
}
