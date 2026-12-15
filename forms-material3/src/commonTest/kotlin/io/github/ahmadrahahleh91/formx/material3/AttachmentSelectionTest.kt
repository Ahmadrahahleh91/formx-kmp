package io.github.ahmadrahahleh91.formx.material3

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AttachmentSelectionTest {
    private fun doc(uri: String) = FormAttachment(uri, uri.substringAfterLast('/'))

    @Test
    fun filters_previously_selected_documents_and_duplicates() {
        val decision = planAttachmentSelection(
            existingUris = setOf("content://a"),
            selection = AttachmentPickerSelection(listOf(doc("content://a"), doc("content://b"), doc("content://b"))),
            availableSlots = 1,
        )
        assertEquals(listOf("content://b"), decision.accepted.map { it.uri })
        assertEquals(1, decision.selectedCount)
        assertFalse(decision.limitReached)
    }

    @Test
    fun limits_selected_documents_to_the_remaining_slots() {
        val decision = planAttachmentSelection(
            existingUris = emptySet(),
            selection = AttachmentPickerSelection(listOf(doc("file:///one"), doc("file:///two"), doc("file:///three"))),
            availableSlots = 2,
        )
        assertEquals(2, decision.accepted.size)
        assertEquals(3, decision.selectedCount)
        assertTrue(decision.limitReached)
    }

    @Test
    fun reports_apple_selection_limit_even_when_excess_files_were_not_copied() {
        val decision = planAttachmentSelection(
            existingUris = emptySet(),
            selection = AttachmentPickerSelection(listOf(doc("file:///one")), selectedCount = 4, cappedAtSource = true),
            availableSlots = 1,
        )
        assertEquals(1, decision.accepted.size)
        assertEquals(4, decision.selectedCount)
        assertTrue(decision.limitReached)
    }
}
