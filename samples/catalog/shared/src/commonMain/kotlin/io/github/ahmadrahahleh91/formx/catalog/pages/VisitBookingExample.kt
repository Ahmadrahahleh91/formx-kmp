package io.github.ahmadrahahleh91.formx.catalog.pages

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.ahmadrahahleh91.formx.catalog.screens.LocalCatalogScrollState
import io.github.ahmadrahahleh91.formx.*
import io.github.ahmadrahahleh91.formx.compose.*
import io.github.ahmadrahahleh91.formx.material3.*

private val nameKey = formKey<String>("visit.name")
private val emailKey = formKey<String>("visit.email")
private val phoneKey = formKey<FormPhoneNumber?>("visit.phone")
private val serviceKey = formKey<String?>("visit.service")
private val dateKey = formKey<Long?>("visit.date")
private val timeKey = formKey<Int?>("visit.time")
private val notesKey = formKey<String>("visit.notes")
private val reminderKey = formKey<Boolean>("visit.reminder")
private val consentKey = formKey<Boolean>("visit.consent")
private val visitDefinition = formDefinition {
    field(nameKey, "") { metadata(FieldMetadata(label = "Full name", placeholder = "Your name")); validators(required()); validateOn(ValidationTrigger.Change, ValidationTrigger.Submit) }
    field(emailKey, "") { metadata(FieldMetadata(label = "Email address")); validators(required(), email()); validateOn(ValidationTrigger.Change, ValidationTrigger.Submit) }
    field(phoneKey, null) { metadata(FieldMetadata(label = "Mobile number")); validators(phoneNumber()); validateOn(ValidationTrigger.Change, ValidationTrigger.Submit) }
    field(serviceKey, null) { metadata(FieldMetadata(label = "Consultation type")); validators(Validator { if (it == null) ValidationError("required") else null }); validateOn(ValidationTrigger.Change, ValidationTrigger.Submit) }
    field(dateKey, null) { metadata(FieldMetadata(label = "Preferred date")); validators(Validator { if (it == null) ValidationError("required") else null }); validateOn(ValidationTrigger.Change, ValidationTrigger.Submit) }
    field(timeKey, null) { metadata(FieldMetadata(label = "Preferred time")); validators(Validator { if (it == null) ValidationError("required") else null }); validateOn(ValidationTrigger.Change, ValidationTrigger.Submit) }
    field(notesKey, "") { metadata(FieldMetadata(label = "Anything we should know?", description = "Optional")) }
    field(reminderKey, true) { metadata(FieldMetadata(label = "Email reminder")) }
    field(consentKey, false) { metadata(FieldMetadata(label = "Consent")); validators(Validator { if (!it) ValidationError("consentRequired") else null }); validateOn(ValidationTrigger.Change, ValidationTrigger.Submit) }
}
private val visitSavers = formValueSavers { phoneNumber(phoneKey) }
private val services = listOf(FormSelectOption("intro", "Introductory consultation"), FormSelectOption("followup", "Follow-up consultation"), FormSelectOption("planning", "Project planning session"))

@Composable
internal fun VisitBookingExample() {
    val form = rememberSaveableFormState(visitDefinition, visitSavers)
    val name = form.rememberFieldState(nameKey)
    val email = form.rememberFieldState(emailKey)
    val phone = form.rememberFieldState(phoneKey)
    val service = form.rememberFieldState(serviceKey)
    val date = form.rememberFieldState(dateKey)
    val time = form.rememberFieldState(timeKey)
    val notes = form.rememberFieldState(notesKey)
    val reminder = form.rememberFieldState(reminderKey)
    val consent = form.rememberFieldState(consentKey)
    var stage by rememberSaveable { mutableStateOf(0) }
    var failed by rememberSaveable { mutableStateOf(false) }
    val scroll = LocalCatalogScrollState.current
    LaunchedEffect(stage) { scroll?.scrollTo(0) }
    var native by rememberSaveable { mutableStateOf(false) }
    val style = if (native) FormControlStyle.Platform else FormControlStyle.Material
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LinearProgressIndicator(progress = { (stage + 1) / 3f }, modifier = Modifier.fillMaxWidth())
        Text("Step ${stage + 1} of 3 · ${listOf("Details", "Review", "Complete")[stage]}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
    }
    if (stage == 0) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !native, onClick = { native = false }, label = { Text("Material") })
            FilterChip(selected = native, onClick = { native = true }, label = { Text("Platform") })
        }
        RealFormSection("Contact details", "We’ll use these details to confirm your request.") {
            FormOutlinedTextField(name, Modifier.fillMaxWidth())
            FormOutlinedTextField(email, Modifier.fillMaxWidth())
            FormPhoneField(phone, Modifier.fillMaxWidth())
        }
        RealFormSection("Your appointment", "Choose a service, date and time.") {
            FormSelectField(service, services, Modifier.fillMaxWidth())
            FormDatePickerField(date, Modifier.fillMaxWidth(), style = style)
            FormTimePickerField(time, Modifier.fillMaxWidth(), style = style)
        }
        RealFormSection("Preferences", "Let us know how we can help.") {
            FormTextArea(notes, Modifier.fillMaxWidth())
            FormSwitch(reminder, label = { Text("Send me a reminder") }, style = style)
            FormCheckbox(consent, label = { Text("I agree to share my details for this request.") }, style = style)

        }
        if (failed) Text("Please complete the required fields before reviewing.", color = MaterialTheme.colorScheme.error)
        SubmitButton("Review request") { failed = !form.validateForSubmit().isValid; if (!failed) { date.setEnabled(false); time.setEnabled(false); stage = 1 } }
        TextButton(onClick = { form.reset(); failed = false }) { Text("Clear form") }
    } else if (stage == 1) {
        ExampleCard("Review your information") {
            FormSummaryRow("Name", name.value)
            FormSummaryRow("Email", email.value)
            FormSummaryRow("Phone", phone.value?.internationalNumber.orEmpty())
            HorizontalDivider()
            FormSummaryRow("Service", services.firstOrNull { it.value == service.value }?.label.orEmpty())
            Text("Preferred date and time", style = MaterialTheme.typography.labelMedium)
            // The preview adapters retain the same state and formatting; no separate date conversion.
            FormDatePickerField(date, Modifier.fillMaxWidth(), style = style)
            FormTimePickerField(time, Modifier.fillMaxWidth(), style = style)
            FormSummaryRow("Reminder", if (reminder.value) "Yes" else "No")
            if (notes.value.isNotBlank()) FormSummaryRow("Notes", notes.value)
        }
        SubmitButton("Confirm request") { date.setEnabled(true); time.setEnabled(true); if (form.validateForSubmit().isValid) stage = 2 else { failed = true; stage = 0 } }
        OutlinedButton(onClick = { date.setEnabled(true); time.setEnabled(true); stage = 0 }, modifier = Modifier.fillMaxWidth()) { Text("Edit details") }
    } else {
        ExampleCard("You're all set") {
            Text("Your appointment request is ready to send.")
            Text("Preview only — no appointment has been booked.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        SubmitButton("Start another request") { form.reset(); failed = false; stage = 0 }
    }
}
