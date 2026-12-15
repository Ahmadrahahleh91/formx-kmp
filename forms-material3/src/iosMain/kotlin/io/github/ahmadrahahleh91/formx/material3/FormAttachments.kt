package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileSize
import platform.Foundation.NSURLIsExcludedFromBackupKey
import platform.Foundation.NSNumber
import platform.darwin.NSObject
import platform.Foundation.NSUUID
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask
import platform.UIKit.UIApplication
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.UIKit.UISceneActivationStateForegroundActive
import platform.UIKit.UIViewController
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene
import platform.UniformTypeIdentifiers.UTType
import platform.UniformTypeIdentifiers.UTTypeAudio
import platform.UniformTypeIdentifiers.UTTypeData
import platform.UniformTypeIdentifiers.UTTypeImage
import platform.UniformTypeIdentifiers.UTTypeItem
import platform.UniformTypeIdentifiers.UTTypeText
import platform.UniformTypeIdentifiers.UTTypeVideo

/**
 * The picker always imports a COPY into FormX's private Application Support directory.
 * The returned file:// URL can be read after the picker is dismissed and across app launches.
 * Call [deleteImportedFormAttachment] explicitly after a successful upload if no longer needed.
 */
@OptIn(ExperimentalForeignApi::class)
@Composable
internal actual fun rememberPlatformAttachmentPicker(
    onSelected: (AttachmentPickerSelection) -> Unit,
    onError: (String) -> Unit,
): (Array<String>, Int) -> Unit {
    val currentSelected = rememberUpdatedState(onSelected)
    val currentError = rememberUpdatedState(onError)
    val bridge = remember { IosDocumentPickerBridge() }
    SideEffect {
        bridge.onSelected = { currentSelected.value(it) }
        bridge.onError = { currentError.value(it) }
    }
    DisposableEffect(bridge) {
        onDispose { bridge.dispose() }
    }
    return remember(bridge) { { mimeTypes, maxNewFiles -> bridge.show(mimeTypes, maxNewFiles) } }
}

/** Retains the delegate during the entire UIKit picker presentation (delegate is weak in UIKit). */
@OptIn(ExperimentalForeignApi::class)
private class IosDocumentPickerBridge : NSObject(), UIDocumentPickerDelegateProtocol {
    var onSelected: (AttachmentPickerSelection) -> Unit = {}
    var onError: (String) -> Unit = {}

    private var picker: UIDocumentPickerViewController? = null
    private var maxNewFiles: Int = 0

    fun show(mimeTypes: Array<String>, maxNewFiles: Int) {
        if (picker != null || maxNewFiles <= 0) return
        val presenter = topMostViewController()
        if (presenter == null) {
            onError("Cannot open Files: no active iOS window was found.")
            return
        }
        val types = toAppleContentTypes(mimeTypes)
        if (types.isEmpty()) {
            onError("Unsupported file types: ${mimeTypes.joinToString()}")
            return
        }
        val controller = UIDocumentPickerViewController(
            forOpeningContentTypes = types,
            asCopy = true,
        ).apply {
            allowsMultipleSelection = true
            delegate = this@IosDocumentPickerBridge
        }
        this.maxNewFiles = maxNewFiles
        picker = controller
        presenter.presentViewController(controller, animated = true, completion = null)
    }

    override fun documentPicker(
        controller: UIDocumentPickerViewController,
        didPickDocumentsAtURLs: List<*>,
    ) {
        picker = null
        // Only persist files which fit the form's current remaining capacity.
        // The full count still reaches the UI to trigger onLimitReached.
        val selectedUrls = didPickDocumentsAtURLs.filterIsInstance<NSURL>().distinctBy { it.absoluteString }
        val imported = mutableListOf<FormAttachment>()
        var failureCount = 0
        for (url in selectedUrls.take(maxNewFiles)) {
            try {
                imported += importDocumentIntoSandbox(url)
            } catch (error: Throwable) {
                failureCount++
            }
        }
        onSelected(AttachmentPickerSelection(
            attachments = imported,
            selectedCount = selectedUrls.size,
            cappedAtSource = selectedUrls.size > maxNewFiles,
        ))
        if (failureCount > 0) {
            onError("Could not import $failureCount selected file(s). Please try again.")
        }
    }

    override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) {
        picker = null
    }

    fun dispose() {
        picker?.delegate = null
        picker?.dismissViewControllerAnimated(false, completion = null)
        picker = null
        onSelected = {}
        onError = {}
    }
}

private fun toAppleContentTypes(mimeTypes: Array<String>): List<UTType> =
    mimeTypes.mapNotNull { mime ->
        when (mime.lowercase().trim()) {
            "*/*" -> UTTypeItem
            "image/*" -> UTTypeImage
            "audio/*" -> UTTypeAudio
            "video/*" -> UTTypeVideo
            "text/*" -> UTTypeText
            "application/*" -> UTTypeData
            else -> UTType.typeWithMIMEType(mime.lowercase().trim())
        }
    }.distinctBy { it.identifier }

private fun topMostViewController(): UIViewController? {
    val app = UIApplication.sharedApplication
    val activeScenes = app.connectedScenes.filterIsInstance<UIWindowScene>()
        .filter { it.activationState == UISceneActivationStateForegroundActive }
    val keyWindow = activeScenes.flatMap { it.windows.filterIsInstance<UIWindow>() }
        .firstOrNull { it.isKeyWindow() }
        ?: activeScenes.flatMap { it.windows.filterIsInstance<UIWindow>() }.firstOrNull()
        ?: app.keyWindow
    var top = keyWindow?.rootViewController ?: return null
    while (top.presentedViewController != null) {
        top = top.presentedViewController ?: break
    }
    return top
}

/** Persistent storage: Files import URLs are temporary and may expire after process termination. */
@OptIn(ExperimentalForeignApi::class)
private fun importDocumentIntoSandbox(source: NSURL): FormAttachment {
    val manager = NSFileManager.defaultManager
    val supportDirectory = manager.URLsForDirectory(NSApplicationSupportDirectory, NSUserDomainMask)
        .firstOrNull() as? NSURL ?: error("Application Support directory is unavailable")
    val attachmentDirectory = supportDirectory.URLByAppendingPathComponent("FormXAttachments", isDirectory = true)
        ?: error("Could not resolve the attachment directory")
    if (!manager.createDirectoryAtURL(
            attachmentDirectory,
            withIntermediateDirectories = true,
            attributes = null,
            error = null,
        )
    ) error("Could not create the attachment directory")
    // Documents are potentially sensitive. Do not back up temporary upload copies to iCloud.
    attachmentDirectory.setResourceValue(
        NSNumber(bool = true),
        forKey = NSURLIsExcludedFromBackupKey,
        error = null,
    )

    val originalName = source.lastPathComponent?.takeIf(String::isNotBlank) ?: "Attachment"
    val safeName = originalName.replace('/', '_').replace('\\', '_')
    // A UUID prevents overwriting unrelated files with the same original name.
    val destination = attachmentDirectory.URLByAppendingPathComponent("${NSUUID().UUIDString}-$safeName")
        ?: error("Could not resolve the destination file")
    val scoped = source.startAccessingSecurityScopedResource()
    try {
        if (!manager.copyItemAtURL(source, toURL = destination, error = null)) {
            error("Could not persist the selected file")
        }
        val fileSize = (manager.attributesOfItemAtPath(destination.path ?: "", error = null)
            ?.get(NSFileSize) as? NSNumber)?.longLongValue
        val extension = originalName.substringAfterLast('.', "")
        val mimeType = extension.takeIf { it.isNotBlank() }
            ?.let { UTType.typeWithFilenameExtension(it)?.preferredMIMEType }
        return FormAttachment(
            uri = destination.absoluteString ?: error("Could not access the imported file URL"),
            displayName = originalName,
            mimeType = mimeType,
            sizeBytes = fileSize,
        )
    } catch (failure: Throwable) {
        // Avoid leaving half-copied files behind when the provider fails or metadata is invalid.
        manager.removeItemAtURL(destination, error = null)
        throw failure
    } finally {
        if (scoped) source.stopAccessingSecurityScopedResource()
    }
}

/**
 * Delete a previously imported iOS attachment after the host app finishes uploading it.
 * Never deletes external documents or URLs outside the FormX private attachment directory.
 * This does NOT automatically run when a row is removed; the app owns the file lifecycle.
 */
@OptIn(ExperimentalForeignApi::class)
public actual fun deleteImportedFormAttachment(attachment: FormAttachment): Boolean {
    val manager = NSFileManager.defaultManager
    val supportDirectory = manager.URLsForDirectory(NSApplicationSupportDirectory, NSUserDomainMask)
        .firstOrNull() as? NSURL ?: return false
    val directory = supportDirectory.URLByAppendingPathComponent("FormXAttachments", isDirectory = true)
        ?: return false
    val candidate = NSURL.URLWithString(attachment.uri) ?: return false
    if (!candidate.isFileURL()) return false
    val parent = candidate.URLByDeletingLastPathComponent?.path ?: return false
    if (parent != directory.path) return false
    return manager.removeItemAtURL(candidate, error = null)
}
