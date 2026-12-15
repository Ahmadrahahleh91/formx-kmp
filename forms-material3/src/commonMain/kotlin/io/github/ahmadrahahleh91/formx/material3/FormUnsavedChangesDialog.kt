package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import io.github.ahmadrahahleh91.formx.FormState
import io.github.ahmadrahahleh91.formx.compose.rememberFormStatus

/** A confirmation dialog for leaving an edit screen while [form] contains unsaved changes. */
@Composable
public fun FormUnsavedChangesDialog(
    form: FormState,
    onDiscard: () -> Unit,
    onKeepEditing: () -> Unit,
    title: String = formXString("discardTitle"),
    message: String = formXString("discardMessage"),
    discardLabel: String = formXString("discard"),
    keepEditingLabel: String = formXString("keepEditing"),
) {
    if (!form.rememberFormStatus().isDirty) return
    AlertDialog(
        onDismissRequest = onKeepEditing,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onDiscard) { Text(discardLabel) } },
        dismissButton = { TextButton(onClick = onKeepEditing) { Text(keepEditingLabel) } },
    )
}
