package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.ahmadrahahleh91.formx.FormState
import io.github.ahmadrahahleh91.formx.compose.rememberListState
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.listKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class FormAttachmentsTest {
    @get:Rule val composeRule = createComposeRule()

    private val attachments = listKey<FormAttachment>("attachments")

    @Test
    fun attachment_validators_report_size_and_mime_type_failures() {
        val attachment =
            FormAttachment(
                uri = "content://example/photo.jpg",
                displayName = "photo.jpg",
                mimeType = "image/jpeg",
                sizeBytes = 1_024L,
            )

        assertEquals("attachmentTooLarge", maximumAttachmentSize(1_000L).validate(attachment)?.code)
        assertEquals(
            "attachmentTypeNotAllowed",
            allowedAttachmentMimeTypes("application/pdf").validate(attachment)?.code,
        )
        assertNull(allowedAttachmentMimeTypes("image/jpeg").validate(attachment))
    }

    @Test
    fun picker_renders_bound_attachments_and_removes_the_selected_item() {
        val attachment =
            FormAttachment(
                uri = "content://example/invoice.pdf",
                displayName = "invoice.pdf",
                mimeType = "application/pdf",
                sizeBytes = 2_048L,
            )
        val form = FormState(formDefinition { list(attachments, initial = listOf(attachment)) })

        composeRule.setContent { AttachmentPickerContent(form) }

        composeRule.onNodeWithText("invoice.pdf").assertExists()
        composeRule.onNodeWithText("Remove").performClick()
        composeRule.runOnIdle { assertTrue(form[attachments].items.isEmpty()) }
    }

    @Composable
    private fun AttachmentPickerContent(form: FormState) {
        MaterialTheme { FormAttachmentPicker(form.rememberListState(attachments)) }
    }
}
