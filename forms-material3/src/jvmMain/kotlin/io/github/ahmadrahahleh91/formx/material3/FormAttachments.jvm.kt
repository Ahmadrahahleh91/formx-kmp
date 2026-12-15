@file:JvmName("FormAttachmentsKt")
@file:JvmMultifileClass

package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import java.nio.file.Files
import javax.swing.JFileChooser
import javax.swing.SwingUtilities
import javax.swing.filechooser.FileFilter

/** A real desktop picker, not a no-op: selected files are not copied or deleted. */
@Composable
internal actual fun rememberPlatformAttachmentPicker(
    onSelected: (AttachmentPickerSelection) -> Unit,
    onError: (String) -> Unit,
): (Array<String>, Int) -> Unit {
    val currentSelected = rememberUpdatedState(onSelected)
    val currentError = rememberUpdatedState(onError)
    return { mimeTypes, _ ->
        SwingUtilities.invokeLater {
            try {
                val chooser = JFileChooser().apply {
                    isMultiSelectionEnabled = true
                    fileSelectionMode = JFileChooser.FILES_ONLY
                    fileFilter = object : FileFilter() {
                        override fun accept(file: java.io.File): Boolean =
                            file.isDirectory || mimeTypes.any { requested ->
                                val actual = Files.probeContentType(file.toPath())
                                requested == "*/*" || (actual != null &&
                                    (requested == actual || (requested.endsWith("/*") &&
                                        actual.startsWith(requested.removeSuffix("*")))))
                            }
                        override fun getDescription(): String = mimeTypes.joinToString(", ")
                    }
                }
                if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                    val files = chooser.selectedFiles.distinctBy { it.absolutePath }
                    currentSelected.value(
                        AttachmentPickerSelection(
                            attachments = files.map { file ->
                                FormAttachment(
                                    uri = file.toURI().toString(),
                                    displayName = file.name,
                                    mimeType = Files.probeContentType(file.toPath()),
                                    sizeBytes = file.length(),
                                )
                            },
                            selectedCount = files.size,
                        ),
                    )
                }
            } catch (error: Exception) {
                currentError.value(error.message ?: "Could not read selected file(s).")
            }
        }
    }
}

public actual fun deleteImportedFormAttachment(attachment: FormAttachment): Boolean = false
