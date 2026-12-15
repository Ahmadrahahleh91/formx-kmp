package io.github.ahmadrahahleh91.formx.material3

import io.github.ahmadrahahleh91.formx.ListKey
import io.github.ahmadrahahleh91.formx.ValidationError
import io.github.ahmadrahahleh91.formx.Validator
import io.github.ahmadrahahleh91.formx.compose.FormValueSaversBuilder

/**
 * A persistable description of one user-selected document. The application owns upload transport.
 */
public data class FormAttachment(
    public val uri: String,
    public val displayName: String,
    public val mimeType: String? = null,
    public val sizeBytes: Long? = null,
) {
    init {
        require(uri.isNotBlank()) { "An attachment URI cannot be blank." }
        require(displayName.isNotBlank()) { "An attachment display name cannot be blank." }
        require(sizeBytes == null || sizeBytes >= 0) { "An attachment size cannot be negative." }
    }
}

/** Fails an attachment whose available byte size exceeds [maximumBytes]. */
public fun maximumAttachmentSize(maximumBytes: Long): Validator<FormAttachment> {
    require(maximumBytes >= 0) { "maximumBytes must not be negative." }
    return Validator { attachment ->
        if (attachment.sizeBytes != null && attachment.sizeBytes > maximumBytes) {
            ValidationError("attachmentTooLarge", mapOf("maximumBytes" to maximumBytes))
        } else {
            null
        }
    }
}

/** Fails an attachment whose MIME type is known and not included in [allowedMimeTypes]. */
public fun allowedAttachmentMimeTypes(vararg allowedMimeTypes: String): Validator<FormAttachment> {
    require(allowedMimeTypes.isNotEmpty()) { "At least one MIME type is required." }
    require(allowedMimeTypes.none(String::isBlank)) { "MIME types cannot be blank." }
    val allowed = allowedMimeTypes.toSet()
    return Validator { attachment ->
        val mimeType = attachment.mimeType
        if (mimeType != null && mimeType !in allowed) ValidationError("attachmentTypeNotAllowed")
        else null
    }
}

/**
 * Registers save/restore support for a [FormAttachment] list used with `rememberSaveableFormState`.
 */
public fun FormValueSaversBuilder.attachments(key: ListKey<FormAttachment>) {
    value(
        key = key,
        save = { attachment ->
            listOf(
                attachment.uri,
                attachment.displayName,
                attachment.mimeType,
                attachment.sizeBytes,
            )
        },
        restore = { saved ->
            val values = saved as List<*>
            FormAttachment(
                uri = values[0] as String,
                displayName = values[1] as String,
                mimeType = values[2] as String?,
                sizeBytes = values[3] as Long?,
            )
        },
    )
}


/**
 * Releases a file the iOS picker imported into the app's private Application Support directory.
 * Android and desktop return false because their pickers reference user-owned files.
 * Call after successful upload, and only if the attachment is no longer referenced.
 */
public expect fun deleteImportedFormAttachment(attachment: FormAttachment): Boolean
