@file:JvmName("FormAttachmentsKt")
@file:JvmMultifileClass

package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.ahmadrahahleh91.formx.compose.ComposeListState
import io.github.ahmadrahahleh91.formx.ValidationError
import kotlin.jvm.JvmMultifileClass
import kotlin.jvm.JvmName

/** The number of distinct files the user selected and the locally accessible files returned. */
internal data class AttachmentPickerSelection(
    val attachments: List<FormAttachment>,
    val selectedCount: Int = attachments.size,
    /** The native picker has already limited copies to the available slots. */
    val cappedAtSource: Boolean = false,
)

/**
 * Platform file pickers convert selected files into a URI usable by that platform.
 * On iOS the URI points to a permanent private copy; it is not the temporary Files-picker URL.
 * Implementations must never copy more than [maxNewFiles] files into private storage.
 */
@Composable
internal expect fun rememberPlatformAttachmentPicker(
    onSelected: (AttachmentPickerSelection) -> Unit,
    onError: (String) -> Unit,
): (mimeTypes: Array<String>, maxNewFiles: Int) -> Unit

/**
 * Opens Android's native document picker and binds up to [maxAttachments] selected files to
 * [attachments]. The selected URI, name, MIME type, and size stay in the library's typed list
 * state; call `FormState.values()` to hand the list to an upload use case.
 */
@Composable
public fun FormAttachmentPicker(
    attachments: ComposeListState<FormAttachment>,
    modifier: Modifier = Modifier,
    label: String = attachments.metadata.label ?: formXString("attachments"),
    description: String? = attachments.metadata.description,
    maxAttachments: Int = DEFAULT_MAX_ATTACHMENTS,
    mimeTypes: Array<String> = arrayOf("*/*"),
    addLabel: String = formXString("addFiles"),
    onLimitReached: ((selectedCount: Int, acceptedCount: Int) -> Unit)? = null,
) {
    require(maxAttachments > 0) { "maxAttachments must be greater than zero." }
    require(mimeTypes.isNotEmpty()) { "mimeTypes cannot be empty." }
    var limitReached by rememberSaveable { mutableStateOf(false) }
    var pickerError by rememberSaveable { mutableStateOf<String?>(null) }
    val launchPicker = rememberPlatformAttachmentPicker(
        onSelected = { selection ->
            val availableSlots = (maxAttachments - attachments.items.size).coerceAtLeast(0)
            val existing = attachments.items.map { it.value.uri }.toSet()
            val decision = planAttachmentSelection(
                existingUris = existing,
                selection = selection,
                availableSlots = availableSlots,
            )
            decision.accepted.forEach(attachments::add)
            if (decision.limitReached) {
                limitReached = true
                onLimitReached?.invoke(decision.selectedCount, availableSlots)
            } else {
                limitReached = false
            }
            pickerError = null
        },
        onError = { message -> pickerError = message },
    )

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = MaterialTheme.typography.titleSmall)
        description?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        if (limitReached) Text(formXErrorMessage(ValidationError("maxItems", mapOf("maximum" to maxAttachments))), color = MaterialTheme.colorScheme.error)
        if (pickerError != null) Text(formXErrorMessage(ValidationError("attachmentImportFailed")), color = MaterialTheme.colorScheme.error)
        attachments.validation.errors.values.forEach { Text(formXErrorMessage(it), color = MaterialTheme.colorScheme.error) }
        attachments.items.forEach { item ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.value.displayName)
                    attachmentDetail(item.value)?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall)
                    }
                    FormErrorText(item)
                }
                TextButton(onClick = { attachments.remove(item.id) }, enabled = item.isEnabled) {
                    Text(formXString("remove"))
                }
            }
        }
        Button(
            onClick = {
                pickerError = null
                launchPicker(mimeTypes, (maxAttachments - attachments.items.size).coerceAtLeast(0))
            },
            enabled = attachments.items.size < maxAttachments,
        ) {
            Text("$addLabel (${attachments.items.size}/$maxAttachments)")
        }
    }
}

private fun attachmentDetail(attachment: FormAttachment): String? =
    listOfNotNull(
            attachment.mimeType,
            attachment.sizeBytes?.let(::formatAttachmentSize),
        )
        .takeIf(List<String>::isNotEmpty)
        ?.joinToString(" · ")

private fun formatAttachmentSize(bytes: Long): String =
    when {
        bytes < BYTES_PER_KIB -> "$bytes B"
        bytes < BYTES_PER_MIB -> "${bytes / BYTES_PER_KIB} KB"
        else -> "${bytes / BYTES_PER_MIB} MB"
    }


private const val BYTES_PER_KIB: Long = 1024
private const val BYTES_PER_MIB: Long = BYTES_PER_KIB * BYTES_PER_KIB
private const val DEFAULT_MAX_ATTACHMENTS: Int = 5

/** Pure selection planning, used on all targets and covered by common unit tests. */
internal data class AttachmentSelectionDecision(
    val accepted: List<FormAttachment>,
    val selectedCount: Int,
    val limitReached: Boolean,
)

internal fun planAttachmentSelection(
    existingUris: Set<String>,
    selection: AttachmentPickerSelection,
    availableSlots: Int,
): AttachmentSelectionDecision {
    require(availableSlots >= 0)
    val newFiles = selection.attachments.distinctBy(FormAttachment::uri)
        .filterNot { it.uri in existingUris }
    val requested = if (selection.cappedAtSource) selection.selectedCount else newFiles.size
    return AttachmentSelectionDecision(
        accepted = newFiles.take(availableSlots),
        selectedCount = requested,
        limitReached = requested > availableSlots,
    )
}
