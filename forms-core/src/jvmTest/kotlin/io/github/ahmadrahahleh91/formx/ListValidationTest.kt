package io.github.ahmadrahahleh91.formx

import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test

class ListValidationTest {
    private val attachments = listKey<String>("attachments")

    @Test
    fun list_validators_apply_to_collection_structure_on_submit_and_change() {
        val form =
            FormState(
                formDefinition {
                    list(attachments) {
                        listValidators(minItems(1), maxItems(2), uniqueBy { it })
                        validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
                    }
                }
            )

        assertFalse(form[attachments].isValid)
        assertEquals("minItems", form[attachments].validation.errors.values.single().code)

        form[attachments].add("one")
        assertTrue(form[attachments].isValid)
        form[attachments].add("one")
        assertEquals("duplicateItem", form[attachments].validation.errors.values.single().code)
        form[attachments].add("two")
        assertFalse(form[attachments].isValid)
        assertEquals("maxItems", form[attachments].validation.errors.values.first().code)
    }
}
