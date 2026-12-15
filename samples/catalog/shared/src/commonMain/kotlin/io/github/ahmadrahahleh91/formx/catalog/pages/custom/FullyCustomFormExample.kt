package io.github.ahmadrahahleh91.formx.catalog.pages.custom

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import io.github.ahmadrahahleh91.formx.material3.formXErrorMessage
import io.github.ahmadrahahleh91.formx.catalog.theme.CatalogSectionSurface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import io.github.ahmadrahahleh91.formx.FieldMetadata
import io.github.ahmadrahahleh91.formx.GroupMetadata
import io.github.ahmadrahahleh91.formx.ListMetadata
import io.github.ahmadrahahleh91.formx.ValidationTrigger
import io.github.ahmadrahahleh91.formx.Validator
import io.github.ahmadrahahleh91.formx.compose.ComposeFieldState
import io.github.ahmadrahahleh91.formx.compose.ComposeListState
import io.github.ahmadrahahleh91.formx.compose.FormErrorScope
import io.github.ahmadrahahleh91.formx.compose.FormErrors
import io.github.ahmadrahahleh91.formx.compose.FormField
import io.github.ahmadrahahleh91.formx.compose.FormFieldScope
import io.github.ahmadrahahleh91.formx.compose.FormGroup
import io.github.ahmadrahahleh91.formx.compose.FormList
import io.github.ahmadrahahleh91.formx.compose.ReactiveForm
import io.github.ahmadrahahleh91.formx.compose.formValueSavers
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberGroupState
import io.github.ahmadrahahleh91.formx.compose.rememberListState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.email
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.groupKey
import io.github.ahmadrahahleh91.formx.listKey
import io.github.ahmadrahahleh91.formx.material3.FormAttachment
import io.github.ahmadrahahleh91.formx.material3.FormAttachmentPicker
import io.github.ahmadrahahleh91.formx.material3.attachments
import io.github.ahmadrahahleh91.formx.min
import io.github.ahmadrahahleh91.formx.minItems
import io.github.ahmadrahahleh91.formx.minLength
import io.github.ahmadrahahleh91.formx.required

private data class CustomAssignee(val id: String, val name: String)

private val customDetailsGroup = groupKey("custom.details")
private val customAssignmentGroup = groupKey("custom.assignment")
private val customTitle = formKey<String>("custom.title")
private val customEmail = formKey<String>("custom.email")
private val customPassword = formKey<String>("custom.password")
private val customDescription = formKey<String>("custom.description")
private val customPhone = formKey<String>("custom.phone")
private val customBudget = formKey<Int?>("custom.budget")
private val customPriority = formKey<Int>("custom.priority")
private val customUpdates = formKey<Boolean>("custom.updates")
private val customDelivery = formKey<String>("custom.delivery")
private val customDate = formKey<Long?>("custom.date")
private val customTime = formKey<Int?>("custom.time")
private val customLookup = formKey<CustomAssignee?>("custom.lookup")
private val customSearch = formKey<CustomAssignee?>("custom.search")
private val customTags = listKey<String>("custom.tags")
private val customAttachments = listKey<FormAttachment>("custom.attachments")

private val customAssignees =
    listOf(
        CustomAssignee("usr-1", "Amina Hassan"),
        CustomAssignee("usr-2", "Omar Saleh"),
        CustomAssignee("usr-3", "Lina Nasser"),
    )

private val fullyCustomDefinition = formDefinition {
    group(customDetailsGroup) {
        metadata(GroupMetadata("Request details", "Every field below is a custom UI control."))
        field(customTitle, initial = "") {
            metadata(FieldMetadata(label = "Request title"))
            validators(required(), minLength(3))
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        field(customEmail, initial = "") {
            metadata(FieldMetadata(label = "Contact email"))
            validators(required(), email())
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        field(customPassword, initial = "") {
            metadata(FieldMetadata(label = "Approval password"))
            validators(required(), minLength(8))
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        field(customDescription, initial = "") {
            metadata(FieldMetadata(label = "Description"))
            validators(required(), minLength(12))
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        field(customPhone, initial = "") {
            metadata(FieldMetadata(label = "Mobile number"))
            validators(required(), minLength(10))
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        field(customBudget, initial = null) {
            metadata(FieldMetadata(label = "Budget"))
            validators(min(0))
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        field(customPriority, initial = 1) {
            metadata(FieldMetadata(label = "Priority"))
            validators(min(1))
        }
        field(customUpdates, initial = false) { metadata(FieldMetadata(label = "Send updates")) }
        field(customDelivery, initial = "standard") {
            metadata(FieldMetadata(label = "Delivery speed"))
        }
    }
    group(customAssignmentGroup) {
        metadata(GroupMetadata("Schedule and assignment", "Custom selectors update typed values."))
        field(customDate, initial = null) {
            metadata(FieldMetadata(label = "Requested date"))
            validators(
                Validator { value ->
                    if (value == null) io.github.ahmadrahahleh91.formx.ValidationError("required")
                    else null
                }
            )
            validateOn(ValidationTrigger.Submit)
        }
        field(customTime, initial = null) {
            metadata(FieldMetadata(label = "Requested time"))
            validators(
                Validator { value ->
                    if (value == null) io.github.ahmadrahahleh91.formx.ValidationError("required")
                    else null
                }
            )
            validateOn(ValidationTrigger.Submit)
        }
        field(customLookup, initial = null) {
            metadata(FieldMetadata(label = "Primary assignee"))
            validateOn(ValidationTrigger.Submit)
        }
        field(customSearch, initial = null) {
            metadata(FieldMetadata(label = "Backup assignee"))
            validateOn(ValidationTrigger.Submit)
        }
        list(customTags, initial = listOf("urgent")) {
            metadata(ListMetadata(label = "Tags"))
            listValidators(minItems(1))
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        list(customAttachments) {
            metadata(ListMetadata(label = "Evidence files"))
            listValidators(minItems(1))
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
    }
}

private val fullyCustomSavers = formValueSavers {
    attachments(customAttachments)
    value(
        customLookup,
        save = { assignee -> assignee?.let { listOf(it.id, it.name) } },
        restore = { saved ->
            (saved as? List<*>)?.let { CustomAssignee(it[0] as String, it[1] as String) }
        },
    )
    value(
        customSearch,
        save = { assignee -> assignee?.let { listOf(it.id, it.name) } },
        restore = { saved ->
            (saved as? List<*>)?.let { CustomAssignee(it[0] as String, it[1] as String) }
        },
    )
}

/**
 * A full form that uses only application-rendered controls. The form library supplies state,
 * validation, grouping, errors, list operations, and persistence, not the visual controls.
 */
@Composable
internal fun FullyCustomFormExample() {
    val form = rememberSaveableFormState(fullyCustomDefinition, fullyCustomSavers)
    val details = form.rememberGroupState(customDetailsGroup)
    val assignment = form.rememberGroupState(customAssignmentGroup)
    val title = form.rememberFieldState(customTitle)
    val email = form.rememberFieldState(customEmail)
    val password = form.rememberFieldState(customPassword)
    val description = form.rememberFieldState(customDescription)
    val phone = form.rememberFieldState(customPhone)
    val budget = form.rememberFieldState(customBudget)
    val priority = form.rememberFieldState(customPriority)
    val updates = form.rememberFieldState(customUpdates)
    val delivery = form.rememberFieldState(customDelivery)
    val date = form.rememberFieldState(customDate)
    val time = form.rememberFieldState(customTime)
    val lookup = form.rememberFieldState(customLookup)
    val search = form.rememberFieldState(customSearch)
    val tags = form.rememberListState(customTags)
    val attachments = form.rememberListState(customAttachments)
    var submitted by rememberSaveable { mutableStateOf(false) }

    ReactiveForm(state = form) {
        FormErrors(form) { errors -> CustomFormSummary(errors) }
        CustomSection(details.metadata.title ?: "Request details") {
            FormGroup(details) {
                CustomTextField(title)
                CustomTextField(email, keyboardType = KeyboardType.Email)
                CustomPasswordField(password)
                CustomTextArea(description)
                CustomMaskedPhoneField(phone)
                CustomNumberField(budget)
                CustomCounter(priority, minimum = 1, maximum = 5)
                CustomToggle(updates)
                CustomRadioSelector(delivery)
            }
        }
        CustomSection(assignment.metadata.title ?: "Schedule and assignment") {
            FormGroup(assignment) {
                CustomDateSelector(date)
                CustomTimeSelector(time)
                CustomLookupSelector(lookup)
                CustomAutocompleteSelector(search)
                CustomTagList(tags)
                CustomAttachmentField(attachments)
            }
        }
        CustomAction(label = "Submit custom form", modifier = Modifier.fillMaxWidth()) {
            submitted = form.validateForSubmit().isValid
        }
        if (submitted) {
            SelectionContainer {
                Text(
                    "Valid custom payload: ${form.values().keys.joinToString()}",
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun CustomSection(title: String, content: @Composable () -> Unit) {
    CatalogSectionSurface(title = title) { content() }
}

@Composable
private fun CustomFormSummary(errors: FormErrorScope) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.errorContainer,
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                "This request needs attention",
                color = MaterialTheme.colorScheme.onErrorContainer,
                fontWeight = FontWeight.Bold,
            )
            errors.errors.forEach { error ->
                Text(
                    "• ${formXErrorMessage(error)}",
                    color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
            if (errors.isPending)
                Text("• Checking…", color = MaterialTheme.colorScheme.onErrorContainer)
        }
    }
}

@Composable
private fun CustomTextField(
    field: ComposeFieldState<String>,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    CustomFormField(field) {
        CustomInputFrame(
            label = field.metadata.label ?: "Field",
            value = field.value,
            onValueChange = field::update,
            enabled = field.isEnabled,
            singleLine = true,
            keyboardType = keyboardType,
            onFocused = field::setFocused,
        )
    }
}

@Composable
private fun CustomPasswordField(field: ComposeFieldState<String>) {
    var revealed by rememberSaveable { mutableStateOf(false) }
    CustomFormField(field) {
        CustomInputFrame(
            label = field.metadata.label ?: "Password",
            value = field.value,
            onValueChange = field::update,
            enabled = field.isEnabled,
            singleLine = true,
            keyboardType = KeyboardType.Password,
            visualTransformation =
                if (revealed) VisualTransformation.None else PasswordVisualTransformation(),
            onFocused = field::setFocused,
            trailing = {
                CustomTextAction(if (revealed) "Hide" else "Show") { revealed = !revealed }
            },
        )
    }
}

@Composable
private fun CustomTextArea(field: ComposeFieldState<String>) {
    CustomFormField(field) {
        CustomInputFrame(
            label = field.metadata.label ?: "Description",
            value = field.value,
            onValueChange = field::update,
            enabled = field.isEnabled,
            singleLine = false,
            minLines = 3,
            onFocused = field::setFocused,
        )
    }
}

@Composable
private fun CustomMaskedPhoneField(field: ComposeFieldState<String>) {
    fun clean(value: String): String = value.filter(Char::isDigit).take(10)
    fun display(value: String): String = clean(value).chunked(3).joinToString(" ")
    CustomFormField(field) {
        CustomInputFrame(
            label = field.metadata.label ?: "Mobile number",
            value = display(field.value),
            onValueChange = { field.update(clean(it)) },
            enabled = field.isEnabled,
            singleLine = true,
            keyboardType = KeyboardType.Phone,
            onFocused = field::setFocused,
        )
    }
}

@Composable
private fun CustomNumberField(field: ComposeFieldState<Int?>) {
    var rawValue by remember(field) { mutableStateOf(field.value?.toString().orEmpty()) }
    CustomFormField(field) {
        CustomInputFrame(
            label = field.metadata.label ?: "Number",
            value = rawValue,
            onValueChange = { candidate ->
                rawValue = candidate
                candidate.toIntOrNull()?.let(field::update)
                if (candidate.isBlank()) field.update(null)
            },
            enabled = field.isEnabled,
            singleLine = true,
            keyboardType = KeyboardType.Number,
            onFocused = field::setFocused,
        )
    }
}

@Composable
private fun CustomCounter(field: ComposeFieldState<Int>, minimum: Int, maximum: Int) {
    CustomFormField(field) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(field.metadata.label ?: "Counter", fontWeight = FontWeight.Medium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                CustomAction("−", enabled = field.isEnabled && field.value > minimum) {
                    field.update(field.value - 1)
                    field.markTouched()
                }
                AnimatedContent(targetState = field.value, label = "customCounter") { value ->
                    Text(
                        value.toString(),
                        modifier = Modifier.width(56.dp),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                }
                CustomAction("+", enabled = field.isEnabled && field.value < maximum) {
                    field.update(field.value + 1)
                    field.markTouched()
                }
            }
        }
    }
}

@Composable
private fun CustomToggle(field: ComposeFieldState<Boolean>) {
    CustomFormField(field) {
        Surface(
            modifier =
                Modifier.fillMaxWidth().clickable(enabled = field.isEnabled) {
                    field.update(!field.value)
                    field.markTouched()
                },
            shape = MaterialTheme.shapes.medium,
            color =
                if (field.value) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(field.metadata.label ?: "Toggle", modifier = Modifier.weight(1f))
                Text(if (field.value) "ON" else "OFF", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CustomRadioSelector(field: ComposeFieldState<String>) {
    CustomFormField(field) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(field.metadata.label ?: "Choice", fontWeight = FontWeight.Medium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("standard" to "Standard", "express" to "Express").forEach { (value, label) ->
                    CustomChoice(
                        label = label,
                        selected = field.value == value,
                        enabled = field.isEnabled,
                    ) {
                        field.update(value)
                        field.markTouched()
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomDateSelector(field: ComposeFieldState<Long?>) {
    CustomFormField(field) {
        CustomTypedSelector(
            label = field.metadata.label ?: "Date",
            value = field.value?.let { "Tomorrow" } ?: "Choose a date",
            enabled = field.isEnabled,
        ) {
            field.update(CUSTOM_DATE)
            field.markTouched()
        }
    }
}

@Composable
private fun CustomTimeSelector(field: ComposeFieldState<Int?>) {
    CustomFormField(field) {
        CustomTypedSelector(
            label = field.metadata.label ?: "Time",
            value = field.value?.let { "10:30 AM" } ?: "Choose a time",
            enabled = field.isEnabled,
        ) {
            field.update(10 * 60 + 30)
            field.markTouched()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomLookupSelector(field: ComposeFieldState<CustomAssignee?>) {
    var open by rememberSaveable { mutableStateOf(false) }
    CustomFormField(field) {
        CustomTypedSelector(
            label = field.metadata.label ?: "Assignee",
            value = field.value?.name ?: "Choose an assignee",
            enabled = field.isEnabled,
        ) {
            open = true
        }
    }
    if (open) {
        ModalBottomSheet(onDismissRequest = { open = false }) {
            customAssignees.forEach { assignee ->
                CustomSheetRow(assignee.name) {
                    field.update(assignee)
                    field.markTouched()
                    open = false
                }
            }
        }
    }
}

@Composable
private fun CustomAutocompleteSelector(field: ComposeFieldState<CustomAssignee?>) {
    var query by rememberSaveable { mutableStateOf("") }
    CustomFormField(field) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CustomInputFrame(
                label = field.metadata.label ?: "Search",
                value = query,
                onValueChange = { query = it },
                enabled = field.isEnabled,
                singleLine = true,
                onFocused = field::setFocused,
            )
            if (query.isNotBlank()) {
                customAssignees
                    .filter { it.name.contains(query, ignoreCase = true) }
                    .forEach { assignee ->
                        CustomChoice(label = assignee.name, selected = field.value == assignee) {
                            field.update(assignee)
                            field.markTouched()
                            query = assignee.name
                        }
                    }
            }
        }
    }
}

@Composable
private fun CustomTagList(tags: ComposeListState<String>) {
    var nextTag by rememberSaveable { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(tags.metadata.label ?: "Tags", fontWeight = FontWeight.Medium)
        FormList(tags) {
            list.items.forEach { item ->
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Text(item.value, modifier = Modifier.weight(1f))
                        CustomTextAction("Remove") { list.remove(item.id) }
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                BasicTextField(
                    value = nextTag,
                    onValueChange = { nextTag = it },
                    modifier = Modifier.weight(1f).background(MaterialTheme.colorScheme.surface),
                    singleLine = true,
                )
                Spacer(Modifier.width(8.dp))
                CustomAction("Add") {
                    nextTag.takeIf(String::isNotBlank)?.let {
                        list.add(it)
                        nextTag = ""
                    }
                }
            }
        }
        CustomListErrors(tags)
    }
}

/**
 * The custom fields remain headless. File acquisition itself is delegated to FormX's
 * multiplatform native picker, so this page can exercise document selection on iOS too.
 */
@Composable
private fun CustomAttachmentField(attachments: ComposeListState<FormAttachment>) {
    FormAttachmentPicker(
        attachments = attachments,
        maxAttachments = 5,
        mimeTypes = arrayOf("application/pdf", "image/*"),
        addLabel = "Choose evidence files",
    )
}

@Composable
private fun CustomTypedSelector(
    label: String,
    value: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, fontWeight = FontWeight.Medium)
        Surface(
            modifier = Modifier.fillMaxWidth().clickable(enabled = enabled, onClick = onClick),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Text(value, Modifier.padding(14.dp), color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun CustomInputFrame(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    singleLine: Boolean,
    onFocused: (Boolean) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    minLines: Int = 1,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailing: @Composable (() -> Unit)? = null,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, fontWeight = FontWeight.Medium)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.weight(1f).onFocusChanged { onFocused(it.isFocused) },
                    enabled = enabled,
                    singleLine = singleLine,
                    minLines = minLines,
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    textStyle =
                        MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    visualTransformation = visualTransformation,
                    decorationBox = { inner ->
                        if (value.isBlank()) {
                            Text("Enter $label", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        inner()
                    },
                )
                trailing?.invoke()
            }
        }
    }
}

@Composable
private fun CustomChoice(
    label: String,
    selected: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Surface(
        modifier =
            Modifier.clip(MaterialTheme.shapes.small)
                .clickable(enabled = enabled, onClick = onClick),
        shape = MaterialTheme.shapes.small,
        color =
            if (selected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface,
        border =
            BorderStroke(
                1.dp,
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outline,
            ),
    ) {
        Text(label, Modifier.padding(horizontal = 12.dp, vertical = 9.dp))
    }
}

@Composable
private fun CustomSheetRow(label: String, onClick: () -> Unit) {
    Text(
        label,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(20.dp),
        style = MaterialTheme.typography.titleMedium,
    )
}

/** Gives headless [FormField] its application-owned vertical layout: input first, error second. */
@Composable
private fun <T> CustomFormField(
    field: ComposeFieldState<T>,
    content: @Composable FormFieldScope<T>.() -> Unit,
) {
    FormField(
        field = field,
        container = { _, placedContent ->
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) { placedContent() }
        },
        error = { errors -> CustomInlineErrors(errors) },
        content = content,
    )
}

@Composable
private fun CustomAction(
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Surface(
        modifier =
            modifier
                .clip(MaterialTheme.shapes.medium)
                .clickable(enabled = enabled, onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color =
            if (enabled) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            color =
                if (enabled) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun CustomTextAction(label: String, onClick: () -> Unit) {
    Text(
        label,
        modifier = Modifier.clickable(onClick = onClick).padding(6.dp),
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Medium,
    )
}

@Composable
private fun CustomInlineErrors(errors: FormErrorScope) {
    errors.errors.forEach { error ->
        Text(formXErrorMessage(error), color = MaterialTheme.colorScheme.error)
    }
}

@Composable
private fun CustomListErrors(list: ComposeListState<*>) {
    list.validation.errors.values.forEach { error ->
        Text(formXErrorMessage(error), color = MaterialTheme.colorScheme.error)
    }
}

private const val CUSTOM_DATE: Long = 1_800_000_000_000L
