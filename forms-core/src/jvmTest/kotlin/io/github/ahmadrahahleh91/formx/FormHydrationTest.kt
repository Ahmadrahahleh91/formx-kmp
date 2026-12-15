package io.github.ahmadrahahleh91.formx

import kotlin.test.assertEquals
import kotlin.test.assertFalse
import org.junit.jupiter.api.Test

class FormHydrationTest {
    private val title = formKey<String>("title")
    private val attachments = listKey<String>("attachments")

    @Test
    fun hydrate_replaces_values_and_list_items_as_pristine_state() {
        val form =
            FormState(
                formDefinition {
                    field(title, initial = "")
                    list(attachments)
                }
            )

        form.hydrate(
            values = mapOf(title.id to "Existing service request"),
            lists = mapOf(attachments.id to listOf("photo.jpg", "estimate.pdf")),
        )

        assertEquals("Existing service request", form[title].value)
        assertFalse(form[title].isDirty)
        assertFalse(form[title].isTouched)
        assertEquals(listOf("photo.jpg", "estimate.pdf"), form[attachments].items.map { it.value })
        assertFalse(form[attachments].isDirty)
    }
}
