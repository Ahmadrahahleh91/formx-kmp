package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isNotEnabled
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import io.github.ahmadrahahleh91.formx.AsyncValidator
import io.github.ahmadrahahleh91.formx.ExperimentalFormXApi
import io.github.ahmadrahahleh91.formx.FieldMetadata
import io.github.ahmadrahahleh91.formx.FormState
import io.github.ahmadrahahleh91.formx.ValidationTrigger
import io.github.ahmadrahahleh91.formx.compose.DynamicForm
import io.github.ahmadrahahleh91.formx.compose.FormComponents
import io.github.ahmadrahahleh91.formx.compose.FormErrors
import io.github.ahmadrahahleh91.formx.compose.FormField
import io.github.ahmadrahahleh91.formx.compose.FormGroup
import io.github.ahmadrahahleh91.formx.compose.FormGroupList
import io.github.ahmadrahahleh91.formx.compose.ReactiveFormTheme
import io.github.ahmadrahahleh91.formx.compose.fieldElement
import io.github.ahmadrahahleh91.formx.compose.formValueSavers
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberFormStatus
import io.github.ahmadrahahleh91.formx.compose.rememberGroupListState
import io.github.ahmadrahahleh91.formx.compose.rememberListState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.composetesting.onFormError
import io.github.ahmadrahahleh91.formx.email
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.groupKey
import io.github.ahmadrahahleh91.formx.groupListKey
import io.github.ahmadrahahleh91.formx.listKey
import io.github.ahmadrahahleh91.formx.required
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.delay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class FormOutlinedTextFieldTest {
    @get:Rule val composeRule = createComposeRule()

    private val email = formKey<String>("email")
    private val phones = listKey<String>("phones")
    private val marketing = formKey<Boolean>("marketing")
    private val delivery = formKey<String>("delivery")
    private val addresses = groupListKey("addresses")
    private val city = formKey<String>("city")
    private val postalCode = formKey<PostalCode>("postalCode")

    @Test
    fun typing_updates_the_bound_core_field() {
        val form =
            FormState(
                formDefinition {
                    field(email, initial = "") { validators(required(), email()) }
                }
            )

        composeRule.setContent {
            MaterialTheme {
                FormOutlinedTextField(field = form.rememberFieldState(email))
            }
        }

        composeRule.onNode(hasSetTextAction()).performTextInput("person@example.com")

        composeRule.runOnIdle {
            assertEquals("person@example.com", form[email].value)
            assertTrue(form[email].validation.isValid)
        }
    }

    @Test
    fun text_field_uses_presentation_neutral_metadata_as_material_defaults() {
        val form =
            FormState(
                formDefinition {
                    field(email, initial = "") {
                        metadata(
                            FieldMetadata(
                                label = "Email address",
                                description = "We use this for sign in",
                                placeholder = "person@example.com",
                            )
                        )
                    }
                }
            )

        composeRule.setContent {
            MaterialTheme { FormOutlinedTextField(form.rememberFieldState(email)) }
        }

        composeRule.onNodeWithText("Email address").assertExists()
        composeRule.onNodeWithText("We use this for sign in").assertExists()
    }

    @Test
    fun mounting_an_unfocused_field_does_not_mark_it_touched() {
        val form =
            FormState(
                formDefinition {
                    field(email, initial = "") {
                        validators(required())
                        validateOn(ValidationTrigger.Blur)
                    }
                }
            )

        composeRule.setContent {
            MaterialTheme { FormOutlinedTextField(field = form.rememberFieldState(email)) }
        }

        composeRule.runOnIdle {
            assertTrue(!form[email].isTouched)
            assertTrue(form[email].validation.errors.isNotEmpty())
        }
    }

    @Test
    fun text_field_renders_optional_leading_and_trailing_icon_slots() {
        val form = FormState(formDefinition { field(email, initial = "") })

        composeRule.setContent {
            MaterialTheme {
                FormOutlinedTextField(
                    field = form.rememberFieldState(email),
                    leadingIcon = { Text("Leading action") },
                    trailingIcon = { Text("Trailing action") },
                )
            }
        }

        composeRule.onNodeWithText("Leading action").assertExists()
        composeRule.onNodeWithText("Trailing action").assertExists()
    }

    @Test
    fun disabled_core_field_is_exposed_as_disabled_semantics() {
        val form = FormState(formDefinition { field(email, initial = "") })
        form[email].setEnabled(false)

        composeRule.setContent {
            MaterialTheme {
                FormOutlinedTextField(field = form.rememberFieldState(email))
            }
        }

        composeRule.onNode(isNotEnabled()).assertExists()
    }

    @Test
    fun dynamic_list_add_and_remove_recompose_custom_content() {
        val form = FormState(formDefinition { list(phones, initial = listOf("111")) })

        composeRule.setContent {
            val list = form.rememberListState(phones)
            MaterialTheme {
                Column {
                    Text(list.items.joinToString(separator = ",") { it.value })
                    Button(onClick = { list.add("222") }) { Text("Add") }
                    Button(onClick = { list.remove(list.items.first().id) }) {
                        Text("Remove first")
                    }
                }
            }
        }

        composeRule.onNodeWithText("111").assertExists()
        composeRule.onNodeWithText("Add").performClick()
        composeRule.runOnIdle { assertEquals(2, form[phones].items.size) }
        composeRule.onNodeWithText("222", substring = true).assertExists()
        composeRule.onNodeWithText("Remove first").performClick()
        composeRule.onNodeWithText("222").assertExists()
    }

    @Test
    fun checkbox_updates_the_bound_boolean_field() {
        val form = FormState(formDefinition { field(marketing, initial = false) })

        composeRule.setContent {
            MaterialTheme {
                FormCheckbox(
                    field = form.rememberFieldState(marketing),
                    label = { Text("Marketing") },
                )
            }
        }

        composeRule.onNode(hasClickAction()).performClick()

        composeRule.runOnIdle {
            assertTrue(form[marketing].value)
            assertTrue(form[marketing].isTouched)
        }
    }

    @Test
    fun headless_slots_apply_a_subtree_error_presentation_to_a_custom_field() {
        val form =
            FormState(
                formDefinition {
                    field(email, initial = "") {
                        validators(required())
                        validateOn(ValidationTrigger.Blur)
                    }
                }
            )
        form[email].setFocused(true)
        form[email].setFocused(false)

        composeRule.setContent {
            MaterialTheme {
                ReactiveFormTheme(
                    components =
                        FormComponents(
                            fieldContainer = { _, content ->
                                Column {
                                    Text("Custom field wrapper")
                                    content()
                                }
                            },
                            error = { error -> Text("Validation: ${error.errors.single().code}") },
                        )
                ) {
                    val field = form.rememberFieldState(email)
                    FormField(field) {
                        FormOutlinedTextField(field = field)
                    }
                }
            }
        }

        composeRule.onNodeWithText("Custom field wrapper").assertExists()
        composeRule.onFormError("Validation: required").assertExists()
    }

    @Test
    fun focus_loss_marks_the_field_touched_and_displays_its_blur_error() {
        val form =
            FormState(
                formDefinition {
                    field(email, initial = "") {
                        validators(required())
                        validateOn(ValidationTrigger.Blur)
                    }
                }
            )

        composeRule.setContent {
            val focusManager = LocalFocusManager.current
            MaterialTheme {
                ReactiveFormTheme(
                    components =
                        FormComponents(
                            error = { error -> Text("Blur error: ${error.errors.single().code}") }
                        )
                ) {
                    val field = form.rememberFieldState(email)
                    Column {
                        FormField(field) { FormOutlinedTextField(field) }
                        Button(onClick = focusManager::clearFocus) { Text("Clear focus") }
                    }
                }
            }
        }

        composeRule.onNode(hasSetTextAction()).performClick()
        composeRule.onNodeWithText("Clear focus").performClick()

        composeRule.onFormError("Blur error: required").assertExists()
        composeRule.runOnIdle { assertTrue(form[email].isTouched) }
    }

    @Test
    fun element_container_overrides_the_form_component_container() {
        val form = FormState(formDefinition { field(email, initial = "") })

        composeRule.setContent {
            MaterialTheme {
                ReactiveFormTheme(
                    components =
                        FormComponents(
                            fieldContainer = { _, content ->
                                Column {
                                    Text("Form default container")
                                    content()
                                }
                            }
                        )
                ) {
                    val field = form.rememberFieldState(email)
                    FormField(
                        field = field,
                        container = { _, content ->
                            Column {
                                Text("Element container")
                                content()
                            }
                        },
                    ) {
                        FormOutlinedTextField(field)
                    }
                }
            }
        }

        composeRule.onNodeWithText("Element container").assertExists()
        composeRule.onNodeWithText("Form default container").assertDoesNotExist()
    }

    @Test
    fun headless_form_errors_render_server_failures_with_the_configured_error_slot() {
        val form = FormState(formDefinition { field(email, initial = "") })
        form.setServerErrors(io.github.ahmadrahahleh91.formx.ValidationError("submissionRejected"))

        composeRule.setContent {
            MaterialTheme {
                ReactiveFormTheme(
                    components =
                        FormComponents(
                            error = { error ->
                                Text("Form failure: ${error.errors.single().code}")
                            }
                        )
                ) {
                    FormErrors(form)
                }
            }
        }

        composeRule.onFormError("Form failure: submissionRejected").assertExists()
    }

    @Test
    fun form_errors_recompose_when_a_server_failure_arrives_after_composition() {
        val form = FormState(formDefinition { field(email, initial = "") })

        composeRule.setContent {
            MaterialTheme {
                ReactiveFormTheme(
                    components =
                        FormComponents(
                            error = { error ->
                                Text("Form failure: ${error.errors.single().code}")
                            }
                        )
                ) {
                    FormErrors(form)
                }
            }
        }

        composeRule.runOnIdle {
            form.setServerErrors(
                io.github.ahmadrahahleh91.formx.ValidationError("submissionRejected")
            )
        }

        composeRule.onFormError("Form failure: submissionRejected").assertExists()
    }

    @Test
    fun radio_group_updates_the_typed_field() {
        val form = FormState(formDefinition { field(delivery, initial = "standard") })

        composeRule.setContent {
            MaterialTheme {
                FormRadioGroup(
                    field = form.rememberFieldState(delivery),
                    options =
                        listOf(
                            FormRadioOption("standard", "Standard"),
                            FormRadioOption("express", "Express"),
                        ),
                )
            }
        }

        composeRule.onNodeWithText("Express").performClick()
        composeRule.runOnIdle {
            assertEquals("express", form[delivery].value)
            assertTrue(form[delivery].isTouched)
        }
    }

    @Test
    fun aggregate_form_status_recomposes_without_subscribing_to_a_specific_field() {
        val form =
            FormState(
                formDefinition {
                    field(email, initial = "") { validators(required()) }
                }
            )

        composeRule.setContent {
            val status = form.rememberFormStatus()
            MaterialTheme {
                Column {
                    Text(if (status.isValid) "Valid" else "Invalid")
                    Button(onClick = { form[email].update("person@example.com") }) {
                        Text("Make valid")
                    }
                }
            }
        }

        composeRule.onNodeWithText("Invalid").assertExists()
        composeRule.onNodeWithText("Make valid").performClick()
        composeRule.onNodeWithText("Valid").assertExists()
    }

    @Test
    fun saveable_form_state_restores_a_field_value_after_recreation() {
        val restoration = StateRestorationTester(composeRule)
        val definition = formDefinition { field(email, initial = "") }

        restoration.setContent {
            val form = rememberSaveableFormState(definition)
            MaterialTheme {
                FormOutlinedTextField(field = form.rememberFieldState(email))
            }
        }
        composeRule.onNode(hasSetTextAction()).performTextInput("restored@example.com")

        restoration.emulateSavedInstanceStateRestore()

        composeRule.onNodeWithText("restored@example.com").assertExists()
    }

    @Test
    fun saveable_form_state_restores_dynamic_scalar_list_structure() {
        val restoration = StateRestorationTester(composeRule)
        val definition = formDefinition { list(phones, initial = listOf("111")) }

        restoration.setContent {
            val form = rememberSaveableFormState(definition)
            val list = form.rememberListState(phones)
            MaterialTheme {
                Column {
                    Text(list.items.joinToString { it.value })
                    Button(onClick = { list.add("222") }) { Text("Add saved phone") }
                }
            }
        }
        composeRule.onNodeWithText("Add saved phone").performClick()
        restoration.emulateSavedInstanceStateRestore()

        composeRule.onNodeWithText("111, 222").assertExists()
    }

    @Test
    fun saveable_form_state_restores_an_empty_dynamic_list() {
        val restoration = StateRestorationTester(composeRule)
        val definition = formDefinition { list(phones, initial = listOf("111")) }

        restoration.setContent {
            val form = rememberSaveableFormState(definition)
            val list = form.rememberListState(phones)
            MaterialTheme {
                Column {
                    Text("Phone count: ${list.items.size}")
                    Button(onClick = { list.remove(list.items.single().id) }) {
                        Text("Remove saved phone")
                    }
                }
            }
        }
        composeRule.onNodeWithText("Remove saved phone").performClick()
        restoration.emulateSavedInstanceStateRestore()

        composeRule.onNodeWithText("Phone count: 0").assertExists()
    }

    @Test
    fun saveable_form_state_restores_dynamic_group_list_structure() {
        val restoration = StateRestorationTester(composeRule)
        val definition = formDefinition {
            groupList(addresses, initialSize = 1) { field(city, initial = "") }
        }

        restoration.setContent {
            val form = rememberSaveableFormState(definition)
            val list = form.rememberGroupListState(addresses)
            MaterialTheme {
                Column {
                    Text("Address count: ${list.items.size}")
                    Button(onClick = list::add) { Text("Add saved address") }
                }
            }
        }
        composeRule.onNodeWithText("Add saved address").performClick()
        restoration.emulateSavedInstanceStateRestore()

        composeRule.onNodeWithText("Address count: 2").assertExists()
    }

    @Test
    fun group_list_pending_state_recomposes_when_an_item_validates_asynchronously() {
        val form =
            FormState(
                formDefinition {
                    groupList(addresses, initialSize = 1) {
                        field(city, initial = "") {
                            asyncValidators(
                                AsyncValidator {
                                    delay(10_000)
                                    null
                                }
                            )
                        }
                    }
                }
            )

        composeRule.setContent {
            val list = form.rememberGroupListState(addresses)
            MaterialTheme {
                Column {
                    Text(if (list.isPending) "Group list pending" else "Group list settled")
                    Button(onClick = { form[addresses].items.single()[city].update("Amman") }) {
                        Text("Start group list validation")
                    }
                }
            }
        }

        composeRule.onNodeWithText("Start group list validation").performClick()
        composeRule.onNodeWithText("Group list pending").assertExists()
        form.close()
    }

    @Test
    fun group_list_item_exposes_compose_bindings_for_nested_groups_and_lists() {
        val details = groupKey("details")
        val aliases = listKey<String>("aliases")
        val form =
            FormState(
                formDefinition {
                    groupList(addresses, initialSize = 1) {
                        group(details) { field(city, initial = "") }
                        list(aliases, initial = listOf("home"))
                    }
                }
            )

        composeRule.setContent {
            val addressList = form.rememberGroupListState(addresses)
            MaterialTheme {
                FormGroupList(addressList) {
                    items.forEach { item ->
                        val detailsGroup = item.rememberGroupState(details)
                        val aliasesList = item.rememberListState(aliases)
                        val cityField = item.rememberFieldState(city)
                        FormGroup(detailsGroup) {
                            Text(metadata.title ?: "Nested details")
                            FormOutlinedTextField(cityField)
                        }
                        Text(aliasesList.items.joinToString { it.value })
                        Button(onClick = { aliasesList.add("work") }) { Text("Add nested alias") }
                    }
                }
            }
        }

        composeRule.onNode(hasSetTextAction()).performTextInput("Amman")
        composeRule.onNodeWithText("Add nested alias").performClick()

        composeRule.runOnIdle {
            val item = form[addresses].items.single()
            assertEquals("Amman", item[details][city].value)
            assertEquals(listOf("home", "work"), item[aliases].items.map { it.value })
        }
    }

    @Test
    fun saveable_form_state_restores_nested_group_list_item_descendants() {
        val details = groupKey("savedDetails")
        val aliases = listKey<String>("savedAliases")
        val restoration = StateRestorationTester(composeRule)
        val restoredCity = AtomicReference<String>()
        val restoredForm = AtomicReference<FormState>()
        val definition = formDefinition {
            groupList(addresses, initialSize = 1) {
                group(details) { field(city, initial = "") }
                list(aliases, initial = listOf("home"))
            }
        }

        restoration.setContent {
            val form = rememberSaveableFormState(definition)
            SideEffect { restoredForm.set(form) }
            val list = form.rememberGroupListState(addresses)
            MaterialTheme {
                FormGroupList(list) {
                    val item = items.single()
                    val nestedGroup = item.rememberGroupState(details)
                    val nestedList = item.rememberListState(aliases)
                    val cityField = item.rememberFieldState(city)
                    SideEffect { restoredCity.set(cityField.value) }
                    Text("Saved city: ${cityField.value}")
                    Text("Saved aliases: ${nestedList.items.joinToString { it.value }}")
                    FormGroup(nestedGroup) { Text(metadata.title ?: "Saved details") }
                    Button(onClick = { nestedList.add("work") }) { Text("Add saved nested alias") }
                }
            }
        }
        composeRule.runOnIdle {
            restoredForm.get()[addresses].items.single()[details][city].update("Amman")
        }
        composeRule.onNodeWithText("Add saved nested alias").performClick()
        composeRule.runOnIdle {
            assertEquals(
                "Amman",
                restoredForm
                    .get()
                    .snapshot()
                    .groupLists
                    .getValue(addresses.id)
                    .items
                    .single()
                    .fields[city.id]
                    ?.value,
            )
        }
        restoration.emulateSavedInstanceStateRestore()

        composeRule.runOnIdle {
            assertEquals("Amman", restoredCity.get())
            assertEquals("Amman", restoredForm.get()[addresses].items.single()[details][city].value)
        }
        composeRule.onNodeWithText("Saved city: Amman").assertExists()
        composeRule.onNodeWithText("Saved aliases: home, work").assertExists()
    }

    @Test
    fun saveable_form_state_uses_a_registered_custom_value_saver() {
        val restoration = StateRestorationTester(composeRule)
        val definition = formDefinition { field(postalCode, initial = PostalCode("00000")) }
        val savers = formValueSavers {
            value(
                key = postalCode,
                save = PostalCode::value,
                restore = { PostalCode(it as String) },
            )
        }

        restoration.setContent {
            val form = rememberSaveableFormState(definition, savers)
            val field = form.rememberFieldState(postalCode)
            MaterialTheme {
                Column {
                    Text(field.value.value)
                    Button(onClick = { field.update(PostalCode("11953")) }) {
                        Text("Set postal code")
                    }
                }
            }
        }
        composeRule.onNodeWithText("Set postal code").performClick()
        restoration.emulateSavedInstanceStateRestore()

        composeRule.onNodeWithText("11953").assertExists()
    }

    @Test
    @OptIn(ExperimentalFormXApi::class)
    fun runtime_configured_field_element_binds_to_the_typed_form_field() {
        val form = FormState(formDefinition { field(email, initial = "") })
        val elements = listOf(fieldElement(email) { FormOutlinedTextField(field) })

        composeRule.setContent {
            MaterialTheme {
                DynamicForm(state = form, elements = elements) { dynamicContent ->
                    Column { dynamicContent() }
                }
            }
        }
        composeRule.onNode(hasSetTextAction()).performTextInput("dynamic@example.com")

        composeRule.runOnIdle { assertEquals("dynamic@example.com", form[email].value) }
    }

    @Test
    fun updating_one_field_does_not_recompose_an_unrelated_field_binding() {
        val other = formKey<String>("other")
        val form =
            FormState(
                formDefinition {
                    field(email, initial = "")
                    field(other, initial = "")
                }
            )
        val emailCompositions = AtomicInteger()
        val otherCompositions = AtomicInteger()

        composeRule.setContent {
            val emailState = form.rememberFieldState(email)
            val otherState = form.rememberFieldState(other)
            Column {
                CountedField(emailState, emailCompositions)
                CountedField(otherState, otherCompositions)
            }
        }
        composeRule.waitForIdle()
        val initialEmail = emailCompositions.get()
        val initialOther = otherCompositions.get()

        composeRule.runOnIdle { form[email].update("changed") }
        composeRule.waitForIdle()

        assertTrue(emailCompositions.get() > initialEmail)
        assertEquals(initialOther, otherCompositions.get())
    }

    @Test
    fun updating_one_field_does_not_recompose_other_bindings_in_a_hundred_field_form() {
        val keys = List(100) { index -> formKey<String>("field$index") }
        val form = FormState(formDefinition { keys.forEach { field(it, initial = "") } })
        val compositions = List(100) { AtomicInteger() }

        composeRule.setContent {
            Column {
                keys.forEachIndexed { index, key ->
                    CountedField(form.rememberFieldState(key), compositions[index])
                }
            }
        }
        composeRule.waitForIdle()
        val initialCompositions = compositions.map(AtomicInteger::get)

        composeRule.runOnIdle { form[keys[42]].update("changed") }
        composeRule.waitForIdle()

        compositions.forEachIndexed { index, count ->
            if (index == 42) {
                assertTrue(count.get() > initialCompositions[index])
            } else {
                assertEquals(initialCompositions[index], count.get())
            }
        }
    }
}

@Composable
private fun CountedField(
    field: io.github.ahmadrahahleh91.formx.compose.ComposeFieldState<String>,
    count: AtomicInteger,
) {
    SideEffect { count.incrementAndGet() }
    Text(field.value)
}

private data class PostalCode(val value: String)
