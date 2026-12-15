package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import io.github.ahmadrahahleh91.formx.compose.FormErrorScope

private val defaultCodeMessage: (String) -> String = { it }

/** An accessible form-error summary that announces new failures to screen readers. */
@Composable
public fun FormErrorSummary(
    errors: FormErrorScope,
    modifier: Modifier = Modifier,
    title: String = formXString("errorSummary"),
    messageForCode: (String) -> String = defaultCodeMessage,
) {
    Column(modifier = modifier.semantics { liveRegion = LiveRegionMode.Assertive }) {
        Text(
            title,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.titleSmall,
        )
        errors.errors.forEach { error ->
            Text("• ${if (messageForCode === defaultCodeMessage) formXErrorMessage(error) else messageForCode(error.code)}", color = MaterialTheme.colorScheme.error)
        }
        if (errors.isPending) Text(formXString("checking"), color = MaterialTheme.colorScheme.error)
    }
}
