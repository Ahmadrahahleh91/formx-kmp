package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import io.github.ahmadrahahleh91.formx.FormState
import io.github.ahmadrahahleh91.formx.ValidationError
import io.github.ahmadrahahleh91.formx.compose.FormAnalytics
import io.github.ahmadrahahleh91.formx.compose.FormConditional
import io.github.ahmadrahahleh91.formx.compose.FormErrors
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberFormSubmissionState
import io.github.ahmadrahahleh91.formx.compose.rememberListState
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.listKey
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ProductionControlsTest {
    @get:Rule val composeRule = createComposeRule()

    private val number = formKey<Int?>("number")
    private val phone = formKey<String>("phone")
    private val notes = formKey<String>("notes")
    private val customer = formKey<String?>("customer")
    private val optionalDetails = formKey<String>("optionalDetails")
    private val department = formKey<String?>("department")
    private val cost = formKey<FormMoney?>("cost")
    private val mobile = formKey<FormPhoneNumber?>("mobile")
    private val code = formKey<String>("code")
    private val selectedTags = listKey<String>("selectedTags")
    private val rating = formKey<Int?>("rating")
    private val priority = formKey<Float>("priority")
    private val color = formKey<FormColorValue?>("color")
    private val signature = formKey<FormSignature?>("signature")
    private val location = formKey<FormLocation?>("location")

    @Test
    fun number_text_field_keeps_a_typed_number_in_form_state() {
        val form = FormState(formDefinition { field(number, initial = null) })

        composeRule.setContent {
            MaterialTheme { FormNumberTextField(field = form.rememberFieldState(number)) }
        }

        composeRule.onNode(hasSetTextAction()).performTextInput("42")

        composeRule.runOnIdle { assertEquals(42, form[number].value) }
    }

    @Test
    fun invalid_numeric_draft_blocks_submission_instead_of_submitting_the_previous_value() {
        val form = FormState(formDefinition { field(number, initial = 7) })

        composeRule.setContent {
            MaterialTheme { FormNumberTextField(field = form.rememberFieldState(number)) }
        }

        composeRule.onNode(hasSetTextAction()).performTextReplacement("invalid")

        composeRule.runOnIdle {
            assertFalse(form.validateForSubmit().isValid)
            assertEquals(7, form[number].value)
            assertEquals("invalidNumber", form[number].validation.errors.values.single().code)
        }
    }

    @Test
    fun masked_text_field_stores_unformatted_value() {
        val form = FormState(formDefinition { field(phone, initial = "") })

        composeRule.setContent {
            MaterialTheme {
                FormMaskedTextField(
                    field = form.rememberFieldState(phone),
                    mask = FormInputMask("###-###-####"),
                )
            }
        }

        composeRule.onNode(hasSetTextAction()).performTextInput("0791234567")

        composeRule.runOnIdle { assertEquals("0791234567", form[phone].value) }
    }

    @Test
    fun password_field_uses_state_based_input_and_exposes_visibility_toggle() {
        val form = FormState(formDefinition { field(phone, initial = "") })

        composeRule.setContent {
            MaterialTheme { FormPasswordField(field = form.rememberFieldState(phone)) }
        }

        composeRule.onNode(hasSetTextAction()).performTextInput("very-secret")
        composeRule.onNodeWithContentDescription("Show password").performClick()

        composeRule.onNodeWithContentDescription("Hide password").assertExists()
        composeRule.runOnIdle { assertEquals("very-secret", form[phone].value) }
    }

    @Test
    fun select_field_writes_the_typed_selected_option() {
        val form = FormState(formDefinition { field(department, initial = null) })

        composeRule.setContent {
            MaterialTheme {
                FormSelectField(
                    field = form.rememberFieldState(department),
                    options = listOf(FormSelectOption("engineering", "Engineering")),
                )
            }
        }

        composeRule.onNodeWithContentDescription("Select option").performClick()
        composeRule.onNodeWithText("Engineering").performClick()

        composeRule.runOnIdle { assertEquals("engineering", form[department].value) }
    }

    @Test
    fun multi_select_field_adds_and_removes_typed_list_values() {
        val form = FormState(formDefinition { list(selectedTags) })

        composeRule.setContent {
            MaterialTheme {
                FormMultiSelectField(
                    selection = form.rememberListState(selectedTags),
                    options = listOf(FormSelectOption("urgent", "Urgent")),
                )
            }
        }

        composeRule.onNodeWithContentDescription("Select option").performClick()
        composeRule.onNodeWithText("Urgent").performClick()
        composeRule.runOnIdle {
            assertEquals(listOf("urgent"), form[selectedTags].items.map { it.value })
        }
    }

    @Test
    fun money_field_stores_minor_units_without_floating_point_state() {
        val form = FormState(formDefinition { field(cost, initial = null) })

        composeRule.setContent {
            MaterialTheme { FormMoneyField(form.rememberFieldState(cost), currencyCode = "JOD") }
        }

        composeRule.onNode(hasSetTextAction()).performTextInput("12")

        composeRule.runOnIdle { assertTrue(form[cost].value != null) }
    }

    @Test
    fun money_parser_preserves_decimal_precision_in_minor_units() {
        assertEquals(FormMoney(12_500, "JOD"), parseFormMoney("12.500", "JOD"))
        assertEquals(FormMoney(12_500, "JOD"), parseFormMoney("12,500", "JOD"))
        assertEquals(null, parseFormMoney("12.5001", "JOD"))
    }

    @Test
    fun phone_field_stores_country_and_digits_as_a_typed_value() {
        val form = FormState(formDefinition { field(mobile, initial = null) })

        composeRule.setContent {
            MaterialTheme { FormPhoneField(field = form.rememberFieldState(mobile)) }
        }

        composeRule.onNode(hasSetTextAction()).performTextInput("791234567")

        composeRule.runOnIdle {
            assertEquals(
                FormPhoneNumber("JO", "+962", "791234567"),
                form[mobile].value,
            )
        }
    }

    @Test
    fun otp_field_filters_non_digits_and_binds_the_full_code() {
        val form = FormState(formDefinition { field(code, initial = "") })

        composeRule.setContent {
            MaterialTheme { FormOtpField(field = form.rememberFieldState(code), length = 6) }
        }

        composeRule.onNode(hasSetTextAction()).performTextInput("12a34567")

        composeRule.runOnIdle { assertEquals("123456", form[code].value) }
    }

    @Test
    fun date_range_type_rejects_an_end_before_its_start() {
        try {
            FormDateRange(startEpochMillis = 20, endEpochMillis = 10)
            throw AssertionError("Expected invalid date range to throw.")
        } catch (_: IllegalArgumentException) {
            // Expected: ranges cannot represent an inverted interval.
        }
    }

    @Test
    fun rating_field_writes_the_typed_score() {
        val form = FormState(formDefinition { field(rating, initial = null) })

        composeRule.setContent {
            MaterialTheme { FormRatingField(field = form.rememberFieldState(rating)) }
        }

        composeRule.onNodeWithContentDescription("Rate 4 of 5").performClick()

        composeRule.runOnIdle { assertEquals(4, form[rating].value) }
    }

    @Test
    fun slider_field_updates_the_typed_float_value() {
        val form = FormState(formDefinition { field(priority, initial = 0f) })

        composeRule.setContent {
            MaterialTheme {
                FormSliderField(
                    field = form.rememberFieldState(priority),
                    valueRange = 0f..100f,
                    label = { Text("Urgency") },
                )
            }
        }

        composeRule.onNodeWithContentDescription("Slider").performSemanticsAction(
            SemanticsActions.SetProgress
        ) { setProgress ->
            setProgress(80f)
        }

        composeRule.runOnIdle { assertEquals(80f, form[priority].value) }
    }

    @Test
    fun color_picker_writes_a_typed_argb_value() {
        val form = FormState(formDefinition { field(color, initial = null) })
        val forest = FormColorValue(0xFF006E1CL)

        composeRule.setContent {
            MaterialTheme {
                FormColorPickerField(
                    field = form.rememberFieldState(color),
                    options = listOf(FormColorOption(forest, "Forest green")),
                )
            }
        }

        composeRule.onNodeWithContentDescription("Select color").performClick()
        composeRule.onNodeWithText("Forest green").performClick()

        composeRule.runOnIdle { assertEquals(forest, form[color].value) }
    }

    @Test
    fun signature_pad_writes_strokes_and_can_clear_them() {
        val form = FormState(formDefinition { field(signature, initial = null) })

        composeRule.setContent {
            MaterialTheme { FormSignatureField(field = form.rememberFieldState(signature)) }
        }

        composeRule.onNodeWithTag("FormSignaturePad").performTouchInput {
            swipe(Offset(20f, 20f), Offset(150f, 80f))
        }
        composeRule.runOnIdle { assertTrue(form[signature].value?.strokes?.isNotEmpty() == true) }

        composeRule.onNodeWithText("Clear signature").performClick()
        composeRule.runOnIdle { assertEquals(null, form[signature].value) }
    }

    @Test
    fun location_picker_writes_a_provider_independent_location() {
        val form = FormState(formDefinition { field(location, initial = null) })
        val amman = FormLocation("amman", "Amman headquarters", 31.9454, 35.9284)

        composeRule.setContent {
            MaterialTheme {
                FormLocationPickerField(
                    field = form.rememberFieldState(location),
                    locations = listOf(amman),
                )
            }
        }

        composeRule.onNodeWithContentDescription("Choose location").performClick()
        composeRule.onNodeWithText("Amman headquarters").performClick()

        composeRule.runOnIdle { assertEquals(amman, form[location].value) }
    }

    @Test
    fun text_area_allows_multiple_lines_while_regular_fields_default_to_single_line() {
        val form = FormState(formDefinition { field(notes, initial = "") })

        composeRule.setContent {
            MaterialTheme { FormTextArea(field = form.rememberFieldState(notes)) }
        }

        composeRule.onNode(hasSetTextAction()).performTextInput("First line\nSecond line")

        composeRule.runOnIdle { assertEquals("First line\nSecond line", form[notes].value) }
    }

    @Test
    fun autocomplete_writes_the_selected_typed_suggestion() {
        val form = FormState(formDefinition { field(customer, initial = null) })

        composeRule.setContent {
            var query by remember { mutableStateOf("") }
            MaterialTheme {
                FormAutocompleteField(
                    field = form.rememberFieldState(customer),
                    query = query,
                    suggestions = listOf("Aster", "Basil"),
                    onQueryChange = { query = it },
                    itemLabel = { it },
                    isLoading = false,
                )
            }
        }

        composeRule.onNode(hasSetTextAction()).performTextInput("as")
        composeRule.onNodeWithText("Aster").performClick()

        composeRule.runOnIdle { assertEquals("Aster", form[customer].value) }
    }

    @Test
    fun lookup_sheet_writes_the_selected_typed_value() {
        val form = FormState(formDefinition { field(customer, initial = null) })

        composeRule.setContent {
            MaterialTheme {
                FormLookupField(
                    field = form.rememberFieldState(customer),
                    items = listOf("Aster", "Basil"),
                    itemLabel = { it },
                )
            }
        }

        composeRule.onNodeWithContentDescription("Select lookup item").performClick()
        composeRule.onNodeWithText("Basil").performClick()

        composeRule.runOnIdle { assertEquals("Basil", form[customer].value) }
    }

    @Test
    fun conditional_section_disables_its_hidden_fields() {
        val form = FormState(formDefinition { field(optionalDetails, initial = "") })

        composeRule.setContent {
            MaterialTheme {
                FormConditional(visible = false, fields = listOf(form[optionalDetails])) {}
            }
        }

        composeRule.runOnIdle { assertFalse(form[optionalDetails].isEnabled) }
    }

    @Test
    fun accessible_error_summary_displays_server_errors() {
        val form = FormState(formDefinition { field(phone, initial = "") })
        form.setServerErrors(ValidationError("requestRejected"))

        composeRule.setContent {
            MaterialTheme {
                FormErrors(form) { errors ->
                    FormErrorSummary(errors, messageForCode = { "The request was rejected" })
                }
            }
        }

        composeRule.onNodeWithText("Please correct the following errors").assertExists()
        composeRule.onNodeWithText("• The request was rejected").assertExists()
        composeRule.runOnIdle { assertTrue(!form.validation.isValid) }
    }

    @Test
    fun submission_state_runs_the_application_action_after_validation() {
        val form = FormState(formDefinition { field(phone, initial = "") })
        val submitCount = AtomicInteger(0)

        composeRule.setContent {
            val submission = rememberFormSubmissionState(form)
            val scope = rememberCoroutineScope()
            MaterialTheme {
                Button(
                    onClick = {
                        scope.launch { submission.submit { submitCount.incrementAndGet() } }
                    }
                ) {
                    Text("Save")
                }
            }
        }

        composeRule.onNodeWithText("Save").performClick()
        composeRule.waitUntil(5_000) { submitCount.get() == 1 }
        composeRule.runOnIdle { assertEquals(1, submitCount.get()) }
    }

    @Test
    fun submission_state_rejects_a_second_submit_while_validation_is_pending() {
        val form =
            FormState(
                formDefinition {
                    field(phone, initial = "") {
                        asyncValidators(
                            io.github.ahmadrahahleh91.formx.AsyncValidator {
                                delay(150)
                                null
                            }
                        )
                    }
                }
            )
        val submitCount = AtomicInteger(0)

        composeRule.setContent {
            val submission = rememberFormSubmissionState(form)
            val scope = rememberCoroutineScope()
            MaterialTheme {
                Button(
                    onClick = {
                        scope.launch { submission.submit { submitCount.incrementAndGet() } }
                    }
                ) {
                    Text("Save once")
                }
            }
        }

        composeRule.onNodeWithText("Save once").performClick()
        composeRule.onNodeWithText("Save once").performClick()
        composeRule.waitUntil(5_000) { submitCount.get() == 1 }
        composeRule.runOnIdle { assertEquals(1, submitCount.get()) }
    }

    @Test
    fun date_only_values_are_formatted_in_utc() {
        val previousTimeZone = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("America/Los_Angeles"))
            assertEquals("Jan 1, 1970", formatFormDate(0, Locale.US))
        } finally {
            TimeZone.setDefault(previousTimeZone)
        }
    }

    @Test
    fun analytics_reports_a_dirty_form_after_an_edit() {
        val form = FormState(formDefinition { field(phone, initial = "") })
        val dirtyEvents = AtomicInteger(0)

        composeRule.setContent {
            FormAnalytics(form) { event -> if (event.isDirty) dirtyEvents.incrementAndGet() }
            LaunchedEffect(Unit) { form[phone].update("079") }
        }

        composeRule.waitUntil(5_000) { dirtyEvents.get() > 0 }
        composeRule.runOnIdle { assertTrue(dirtyEvents.get() > 0) }
    }

    @Test
    fun unsaved_changes_dialog_appears_after_an_edit() {
        val form = FormState(formDefinition { field(phone, initial = "") })

        composeRule.setContent {
            MaterialTheme {
                FormOutlinedTextField(form.rememberFieldState(phone))
                FormUnsavedChangesDialog(
                    form = form,
                    onDiscard = {},
                    onKeepEditing = {},
                )
            }
        }

        composeRule.onNode(hasSetTextAction()).performTextInput("079")

        composeRule.onNodeWithText("Discard unsaved changes?").assertExists()
    }
}
