package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.ahmadrahahleh91.formx.FormState
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class FormNumberCounterTest {
    @get:Rule val composeRule = createComposeRule()

    private val guests = formKey<Int>("guests")

    @Test
    fun increment_and_decrement_update_the_bound_field_and_respect_bounds() {
        val form = FormState(formDefinition { field(guests, initial = 2) })

        composeRule.setContent {
            MaterialTheme {
                FormNumberCounter(
                    field = form.rememberFieldState(guests),
                    minimum = 1,
                    maximum = 3,
                )
            }
        }

        composeRule.onNodeWithContentDescription("Increase value").performClick()
        composeRule.runOnIdle {
            assertEquals(3, form[guests].value)
            assertTrue(form[guests].isTouched)
        }
        composeRule.onNodeWithText("3").assertExists()
        composeRule.onNodeWithContentDescription("Increase value").assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("Decrease value").performClick()
        composeRule.runOnIdle { assertEquals(2, form[guests].value) }
    }
}
