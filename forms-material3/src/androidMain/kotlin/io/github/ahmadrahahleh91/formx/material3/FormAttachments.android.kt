@file:JvmName("FormAttachmentsKt")
@file:JvmMultifileClass

package io.github.ahmadrahahleh91.formx.material3

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext

@Composable
internal actual fun rememberPlatformAttachmentPicker(
    onSelected: (AttachmentPickerSelection) -> Unit,
    onError: (String) -> Unit,
): (Array<String>, Int) -> Unit {
    val context = LocalContext.current
    val selectedCallback = rememberUpdatedState(onSelected)
    val errorCallback = rememberUpdatedState(onError)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        val unique = uris.distinctBy(Uri::toString)
        val failures = mutableListOf<String>()
        val files = unique.mapNotNull { uri ->
            runCatching { context.toFormAttachment(uri) }
                .onFailure { failures += it.message ?: "Could not access the selected file." }
                .getOrNull()
        }
        selectedCallback.value(AttachmentPickerSelection(files, unique.size))
        if (failures.isNotEmpty()) {
            errorCallback.value("Could not read ${failures.size} selected file(s).")
        }
    }
    return { mimeTypes, _ -> launcher.launch(mimeTypes) }
}

private fun Context.toFormAttachment(uri: Uri): FormAttachment {
    runCatching {
        contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val metadata =
        contentResolver
            .query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null,
                null,
                null,
            )
            ?.use { cursor ->
                if (!cursor.moveToFirst()) null
                else {
                    val name =
                        cursor.getString(cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME))
                    val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                    name to sizeIndex.takeIf { it >= 0 && !cursor.isNull(it) }?.let(cursor::getLong)
                }
            }
    return FormAttachment(
        uri = uri.toString(),
        displayName = metadata?.first ?: uri.lastPathSegment ?: "Attachment",
        mimeType = contentResolver.getType(uri),
        sizeBytes = metadata?.second,
    )
}

/** Android document URIs belong to external providers, not FormX. */
public actual fun deleteImportedFormAttachment(attachment: FormAttachment): Boolean = false
