package io.github.ahmadrahahleh91.formx.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import io.github.ahmadrahahleh91.formx.FieldState

/**
 * Shows [content] only when [visible] and synchronizes the enabled state of [fields].
 *
 * Hidden fields no longer contribute validation failures or submitted values, while their current
 * values remain available if the application shows the section again.
 */
@Composable
public fun FormConditional(
    visible: Boolean,
    fields: List<FieldState<*>>,
    content: @Composable () -> Unit,
) {
    LaunchedEffect(visible, fields) {
        fields.forEach { it.setEnabled(visible) }
    }
    if (visible) content()
}
