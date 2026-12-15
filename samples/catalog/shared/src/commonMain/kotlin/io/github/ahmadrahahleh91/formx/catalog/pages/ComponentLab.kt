package io.github.ahmadrahahleh91.formx.catalog.pages

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import io.github.ahmadrahahleh91.formx.*
import io.github.ahmadrahahleh91.formx.compose.*
import io.github.ahmadrahahleh91.formx.material3.*
import io.github.ahmadrahahleh91.formx.catalog.screens.CatalogIcon
import io.github.ahmadrahahleh91.formx.catalog.screens.CatalogGlyph

private const val DemoDate = 1795737600000L
private val demoOptions = listOf(FormSelectOption("standard", "Standard"), FormSelectOption("express", "Express"), FormSelectOption("pickup", "Pickup", enabled = false))
private val demoColors = listOf(FormColorOption(FormColorValue(0xFF176B5BL), "Jade"), FormColorOption(FormColorValue(0xFF345AC4L), "Ocean"), FormColorOption(FormColorValue(0xFFB75040L), "Terracotta"))
private val demoLocations = listOf(FormLocation("am-hq", "Amman office", 31.9454, 35.9284), FormLocation("ir-office", "Irbid office", 32.5568, 35.8469))
private data class DemoCustomer(val id: String, val name: String)
private val customers = listOf(DemoCustomer("C-101", "Aster Studio"), DemoCustomer("C-102", "Northstar Clinic"), DemoCustomer("C-103", "Rayan Services"))

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> LabChoices(title: String, options: List<T>, selected: T, label: (T) -> String = { it.toString() }, choose: (T) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            options.forEach { option -> FilterChip(selected = selected == option, onClick = { choose(option) }, label = { Text(label(option)) }) }
        }
    }
}

@Composable
private fun RendererChoice(style: FormControlStyle, onChange: (FormControlStyle) -> Unit) {
    LabChoices("Renderer", FormControlStyle.entries, style, choose = onChange)
    Text("Platform uses UIKit on iOS and Material on Android.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/** The preview is bound to a real FormX field, not an imitation of its state. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> FieldLab(
    name: String,
    empty: T,
    sample: T,
    invalid: (T) -> Boolean = { it == empty },
    format: (T) -> String = { it?.toString() ?: "null" },
    render: @Composable (ComposeFieldState<T>) -> Unit,
) {
    val fieldKey = remember(name) { formKey<T>("lab.$name") }
    val definition = remember(fieldKey, empty) {
        formDefinition {
            field(fieldKey, initial = empty) {
                metadata(FieldMetadata(label = name, description = "Try editing, validating or resetting this field."))
                validators(Validator { value -> if (invalid(value)) ValidationError("requiredOrInvalid") else null })
                validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
            }
        }
    }
    // Labs are intentionally ephemeral; full scenarios retain their existing saveable state.
    val form = rememberFormState(definition)
    val field = form.rememberFieldState(fieldKey)
    ExampleCard("Live preview") {
        render(field)
    }
    ExampleCard("Explore states") {
        Text("Use the same field state to inspect each condition.", style = MaterialTheme.typography.bodySmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = { field.setEnabled(true); field.reset() }) { Text("Reset") }
            OutlinedButton(onClick = { field.setEnabled(true); field.update(empty); field.clearServerErrors() }) { Text("Empty / default") }
            OutlinedButton(onClick = { field.setEnabled(true); field.update(sample); field.clearServerErrors() }) { Text("Prefill") }
            OutlinedButton(onClick = { field.setEnabled(true); form.validateForSubmit() }) { Text("Validate") }
            OutlinedButton(onClick = { field.setEnabled(true); field.markTouched(); field.setServerErrors(ValidationError("demoServerError")) }) { Text("Server error") }
            OutlinedButton(onClick = { field.clearServerErrors() }) { Text("Clear server error") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Switch(checked = !field.isEnabled, onCheckedChange = { field.setEnabled(!it) })
            Text("Disabled", modifier = Modifier.padding(top = 14.dp))
        }
    }
    ExampleCard("State inspector") {
        Text(format(field.value), style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace))
        Text("Enabled: ${field.isEnabled}  ·  Touched: ${field.isTouched}", style = MaterialTheme.typography.bodySmall)
        Text("Dirty: ${field.isDirty}  ·  Errors: ${field.validation.errors.size}", style = MaterialTheme.typography.bodySmall)
        field.validation.errors.values.forEach { Text(it.code, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        Text("Some controls expose validation through the inspector rather than drawing an inline error.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
internal fun ComponentLab(destination: CatalogDestination) {
    var style by remember { mutableStateOf(FormControlStyle.Material) }
    var appleStyle by remember { mutableStateOf(FormAppleDatePickerStyle.Compact) }
    var alternate by rememberSaveable { mutableStateOf(false) }
    var length by rememberSaveable { mutableStateOf(6) }
    var emptyOptions by rememberSaveable { mutableStateOf(false) }
    val full = Modifier.fillMaxWidth()
    if (destination in setOf(CatalogDestination.LAB_SWITCH, CatalogDestination.LAB_CHECKBOX, CatalogDestination.LAB_DATE, CatalogDestination.LAB_TIME, CatalogDestination.LAB_SEGMENT, CatalogDestination.LAB_SLIDER, CatalogDestination.LAB_STEPPER)) {
        RendererChoice(style) { style = it }
    }
    when (destination) {
        CatalogDestination.LAB_TEXT -> {
            LabChoices("Decoration", listOf(false, true), alternate, { if (it) "With icons" else "Standard" }) { alternate = it }
            FieldLab("Full name", "", "Jordan Lee", invalid = { it.isBlank() }) { field ->
                FormOutlinedTextField(field, full, placeholder = { Text("Enter your name") }, leadingIcon = if (alternate) { { CatalogIcon(CatalogGlyph.Person) } } else null)
            }
        }
        CatalogDestination.LAB_TEXTAREA -> {
            LabChoices("Height", listOf(false, true), alternate, { if (it) "5–8 lines" else "2–4 lines" }) { alternate = it }
            FieldLab("Notes", "", "Please call before arrival.") { FormTextArea(it, full, minLines = if (alternate) 5 else 2, maxLines = if (alternate) 8 else 4) }
        }
        CatalogDestination.LAB_PASSWORD -> {
            FieldLab("Password", "", "DemoPass2026!", invalid = { it.length < 8 }, format = { "${it.length} characters (masked)" }) { FormPasswordField(it, full, placeholder = { Text("At least 8 characters") }) }
        }
        CatalogDestination.LAB_MASK -> {
            LabChoices("Mask", listOf(false, true), alternate, { if (it) "ID: ####-####" else "Phone: ### ### ####" }) { alternate = it }
            key(alternate) { FieldLab("Reference", "", if (alternate) "12345678" else "791234567") { FormMaskedTextField(it, FormInputMask(if (alternate) "####-####" else "### ### ####"), full) } }
        }
        CatalogDestination.LAB_NUMBER -> {
            LabChoices("Bounds", listOf(false, true), alternate, { if (it) "1–10" else "0–100" }) { alternate = it }
            key(alternate) { FieldLab<Int?>("Quantity", null, 5, invalid = { it == null || it !in (if (alternate) 1..10 else 0..100) }) { FormNumberTextField(it, full, minimum = if (alternate) 1 else 0, maximum = if (alternate) 10 else 100) } }
        }
        CatalogDestination.LAB_PHONE -> FieldLab<FormPhoneNumber?>("Mobile number", null, FormPhoneNumber("JO", "+962", "791234567"), invalid = { it == null || it.nationalNumber.length < 7 }, format = { it?.internationalNumber ?: "null" }) { FormPhoneField(it, full) }
        CatalogDestination.LAB_MONEY -> {
            LabChoices("Currency", listOf(false, true), alternate, { if (it) "USD" else "JOD" }) { alternate = it }
            val currency = if (alternate) "USD" else "JOD"
            key(currency) { FieldLab<FormMoney?>("Estimated cost", null, FormMoney(12500, currency), invalid = { it == null || it.amountMinor !in 100L..500000L }, format = { it?.let { m -> "${m.currencyCode} · ${m.amountMinor} minor units" } ?: "null" }) { FormMoneyField(it, currency, full, minimumMinor = 100, maximumMinor = 500000) } }
        }
        CatalogDestination.LAB_OTP -> {
            LabChoices("Code length", listOf(4, 6, 8), length) { length = it }
            key(length) { FieldLab("Verification code", "", "12345678".take(length), invalid = { it.length != length }, format = { "${it.length}/$length digits" }) { FormOtpField(it, full, length = length) } }
        }
        CatalogDestination.LAB_CHECKBOX -> FieldLab("Accept terms", false, true) { FormCheckbox(it, label = { Text("I accept the terms") }, style = style) }
        CatalogDestination.LAB_SWITCH -> FieldLab("Notifications", false, true, invalid = { false }) { FormSwitch(it, label = { Text("Enable notifications") }, style = style) }
        CatalogDestination.LAB_RADIO -> FieldLab("Delivery method", "", "express") { FormRadioGroup(it, listOf(FormRadioOption("standard", "Standard delivery"), FormRadioOption("express", "Express delivery"), FormRadioOption("pickup", "Store pickup")), full) }
        CatalogDestination.LAB_SEGMENT -> FieldLab("Delivery", "standard", "express", invalid = { false }) { FormSegmentedField(it, demoOptions, full, style = style) }
        CatalogDestination.LAB_SELECT -> {
            LabChoices("Options", listOf(false, true), emptyOptions, { if (it) "Empty" else "Available" }) { emptyOptions = it }
            FieldLab<String?>("Delivery method", null, "express") { FormSelectField(it, if (emptyOptions) emptyList() else demoOptions, full, emptyContent = { Text("No delivery methods available") }) }
        }
        CatalogDestination.LAB_MULTI -> MultiSelectLab()
        CatalogDestination.LAB_LOOKUP -> {
            LabChoices("Data source", listOf(false, true), emptyOptions, { if (it) "Empty" else "Available" }) { emptyOptions = it }
            FieldLab<DemoCustomer?>("Customer", null, customers.first(), format = { it?.let { c -> "${c.id} · ${c.name}" } ?: "null" }) { FormLookupField(it, if (emptyOptions) emptyList() else customers, DemoCustomer::name, full, emptyContent = { Text("No customers available") }) }
        }
        CatalogDestination.LAB_AUTO -> {
            var query by rememberSaveable { mutableStateOf("") }
            LabChoices("Network state (demo)", listOf(false, true), alternate, { if (it) "Loading" else "Ready" }) { alternate = it }
            FieldLab<DemoCustomer?>("Search customer", null, customers.first()) { field -> FormAutocompleteField(field, query, customers.filter { !alternate && it.name.contains(query, ignoreCase = true) }, { query = it }, DemoCustomer::name, alternate, full) }
        }
        CatalogDestination.LAB_DATE, CatalogDestination.LAB_TIME -> {
            if (style == FormControlStyle.Platform) {
                LabChoices("Apple presentation", if (destination == CatalogDestination.LAB_TIME) FormAppleDatePickerStyle.entries.filter { it != FormAppleDatePickerStyle.Inline } else FormAppleDatePickerStyle.entries, appleStyle) { appleStyle = it }
                Text("Inline is date-only on iOS; time mode offers Automatic, Compact and Wheels.", style = MaterialTheme.typography.bodySmall)
            }
            if (destination == CatalogDestination.LAB_DATE) {
                FieldLab<Long?>("Appointment date", null, DemoDate, format = { it?.let { "Epoch millis: $it" } ?: "null" }) { FormDatePickerField(it, full, style = style, appleStyle = appleStyle) }
            } else {
                LabChoices("Clock format", listOf(false, true), alternate, { if (it) "24-hour" else "12-hour" }) { alternate = it }
                FieldLab<Int?>("Appointment time", null, 570, format = { it?.let { "$it minutes since midnight" } ?: "null" }) { FormTimePickerField(it, full, is24Hour = alternate, style = style, appleStyle = appleStyle) }
            }
        }
        CatalogDestination.LAB_RANGE -> FieldLab<FormDateRange?>("Travel dates", null, FormDateRange(DemoDate, DemoDate + 3 * 86400000L)) { FormDateRangePickerField(it, full) }
        CatalogDestination.LAB_SLIDER -> {
            LabChoices("Precision", listOf(false, true), alternate, { if (it) "4 intermediate steps" else "Continuous" }) { alternate = it }
            FieldLab("Volume", 0f, 60f, invalid = { false }) { FormSliderField(it, full, steps = if (alternate) 4 else 0, valueLabel = { v -> "${v.toInt()}%" }, style = style) }
        }
        CatalogDestination.LAB_STEPPER -> {
            LabChoices("Increment", listOf(false, true), alternate, { if (it) "2 guests" else "1 guest" }) { alternate = it }
            FieldLab("Guests", 0, 6, invalid = { false }) { FormNumberCounter(it, full, minimum = 0, maximum = 10, step = if (alternate) 2 else 1, style = style) }
        }
        CatalogDestination.LAB_RATING -> {
            LabChoices("Scale", listOf(false, true), alternate, { if (it) "3 stars" else "5 stars" }) { alternate = it }
            key(alternate) { FieldLab<Int?>("Satisfaction", null, 3) { FormRatingField(it, full, maximum = if (alternate) 3 else 5) } }
        }
        CatalogDestination.LAB_COLOR -> FieldLab<FormColorValue?>("Brand color", null, demoColors.first().value, format = { it?.let { c -> "#${c.argb.toString(16).uppercase()}" } ?: "null" }) { FormColorPickerField(it, demoColors, full) }
        CatalogDestination.LAB_SIGNATURE -> FieldLab<FormSignature?>("Approval signature", null, FormSignature(listOf(FormSignatureStroke(listOf(FormSignaturePoint(.15f, .6f), FormSignaturePoint(.35f, .2f), FormSignaturePoint(.55f, .7f), FormSignaturePoint(.85f, .4f))))), format = { "${it?.strokes?.size ?: 0} strokes" }) { FormSignatureField(it, full) }
        CatalogDestination.LAB_LOCATION -> {
            LabChoices("Locations", listOf(false, true), emptyOptions, { if (it) "Empty" else "Available" }) { emptyOptions = it }
            FieldLab<FormLocation?>("Office location", null, demoLocations.first()) { FormLocationPickerField(it, if (emptyOptions) emptyList() else demoLocations, full) }
        }
        CatalogDestination.LAB_ATTACHMENT -> AttachmentLab()
        else -> error("Not a component destination: $destination")
    }
}

private val multiKey = listKey<String>("lab.multi")
private val multiDefinition = formDefinition { list(multiKey) { metadata(ListMetadata(label = "Project tags")); listValidators(minItems(1)); validateOn(ValidationTrigger.Change, ValidationTrigger.Submit) } }
@Composable
private fun MultiSelectLab() {
    val form = rememberFormState(multiDefinition)
    val list = form.rememberListState(multiKey)
    var limit by rememberSaveable { mutableStateOf(2) }
    LabChoices("Maximum selections", listOf(1, 2, 3), limit) { new -> limit = new; list.reset() }
    ExampleCard("Live preview") { FormMultiSelectField(list, listOf(FormSelectOption("urgent", "Urgent"), FormSelectOption("internal", "Internal"), FormSelectOption("renewal", "Renewal"), FormSelectOption("closed", "Unavailable", false)), Modifier.fillMaxWidth(), maximumSelections = limit) }
    ExampleCard("Explore states") {
        OutlinedButton(onClick = { list.reset() }) { Text("Clear selections") }
        OutlinedButton(onClick = { list.reset(); list.add("urgent") }) { Text("Prefill") }
        Button(onClick = { form.validateForSubmit() }) { Text("Validate list") }
    }
    ExampleCard("State inspector") { Text(list.items.joinToString { it.value }.ifEmpty { "[]" }); Text("${list.items.size} / $limit selected · Dirty: ${list.isDirty}"); list.validation.errors.values.forEach { Text(it.code, color = MaterialTheme.colorScheme.error) } }
}

private val filesKey = listKey<FormAttachment>("lab.files")
private val filesDefinition = formDefinition { list(filesKey) { metadata(ListMetadata(label = "Supporting documents")); listValidators(minItems(1)); validateOn(ValidationTrigger.Change, ValidationTrigger.Submit) } }
@Composable
private fun AttachmentLab() {
    val form = rememberFormState(filesDefinition)
    val files = form.rememberListState(filesKey)
    var limit by rememberSaveable { mutableStateOf(3) }
    var pdfOnly by rememberSaveable { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf("") }
    LabChoices("Maximum files", listOf(1, 3, 5), limit) { limit = it; files.reset(); message = "" }
    LabChoices("Allowed types", listOf(false, true), pdfOnly, { if (it) "PDF only" else "All files" }) { pdfOnly = it; files.reset(); message = "" }
    ExampleCard("Live preview") {
        FormAttachmentPicker(files, Modifier.fillMaxWidth(), maxAttachments = limit, mimeTypes = if (pdfOnly) arrayOf("application/pdf") else arrayOf("*/*"), onLimitReached = { selected, accepted -> message = "$accepted of $selected selected files accepted" })
        if (message.isNotEmpty()) Text(message)
    }
    ExampleCard("Explore states") {
        Text("Open the system file picker, remove a file or reach the configured limit. On iOS this opens Files, not Photos.")
        OutlinedButton(onClick = { files.reset(); message = "" }) { Text("Remove all") }
        Button(onClick = { form.validateForSubmit() }) { Text("Validate attachments") }
    }
    ExampleCard("State inspector") {
        Text("${files.items.size} / $limit files · Dirty: ${files.isDirty}")
        files.items.forEach { Text("${it.value.displayName} · ${it.value.mimeType ?: "Unknown type"} · ${it.value.sizeBytes ?: 0} bytes") }
        files.validation.errors.values.forEach { Text(it.code, color = MaterialTheme.colorScheme.error) }
    }
}
