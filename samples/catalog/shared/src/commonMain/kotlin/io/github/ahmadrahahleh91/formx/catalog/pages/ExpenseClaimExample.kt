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

private val purposeKey = formKey<String>("expense.purpose")
private val costKey = formKey<FormMoney?>("expense.cost")
private val categoryKey = formKey<String?>("expense.category")
private val incurredKey = formKey<Long?>("expense.date")
private val receiptsKey = listKey<FormAttachment>("expense.receipts")
private val approvalKey = formKey<FormSignature?>("expense.signature")
private val policyKey = formKey<Boolean>("expense.policy")
private val expenseDefinition = formDefinition {
    field(purposeKey, "") { metadata(FieldMetadata(label = "Expense description", placeholder = "e.g. Client visit transport")); validators(required(), minLength(5)); validateOn(ValidationTrigger.Change, ValidationTrigger.Submit) }
    field(costKey, null) { metadata(FieldMetadata(label = "Amount", description = "1.000 to 2,000.000 JOD")); validators(Validator { if (it == null || it.amountMinor !in 1000L..2000000L) ValidationError("amountOutOfRange") else null }); validateOn(ValidationTrigger.Change, ValidationTrigger.Submit) }
    field(categoryKey, null) { metadata(FieldMetadata(label = "Expense category")); validators(Validator { if (it == null) ValidationError("required") else null }); validateOn(ValidationTrigger.Change, ValidationTrigger.Submit) }
    field(incurredKey, null) { metadata(FieldMetadata(label = "Expense date")); validators(Validator { if (it == null) ValidationError("required") else null }); validateOn(ValidationTrigger.Change, ValidationTrigger.Submit) }
    list(receiptsKey) {
        metadata(ListMetadata(label = "Receipts", description = "PDF, JPEG or PNG · up to 3 files, 10 MB each"))
        validators(allowedAttachmentMimeTypes("application/pdf", "image/jpeg", "image/png"), maximumAttachmentSize(10L * 1024 * 1024))
        listValidators(minItems(1), maxItems(3))
        validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
    }
    field(approvalKey, null) { metadata(FieldMetadata(label = "Your signature")); validators(Validator { if (it == null) ValidationError("required") else null }); validateOn(ValidationTrigger.Change, ValidationTrigger.Submit) }
    field(policyKey, false) { validators(Validator { if (!it) ValidationError("consentRequired") else null }); validateOn(ValidationTrigger.Change, ValidationTrigger.Submit) }
}
private val expenseSavers = formValueSavers { money(costKey); attachments(receiptsKey); signature(approvalKey) }
private val expenseOptions = listOf(FormSelectOption("travel", "Travel & transport"), FormSelectOption("office", "Office supplies"), FormSelectOption("meals", "Business meals"), FormSelectOption("other", "Other"))

@Composable
internal fun ExpenseClaimExample() {
    val form = rememberSaveableFormState(expenseDefinition, expenseSavers)
    val purpose = form.rememberFieldState(purposeKey)
    val cost = form.rememberFieldState(costKey)
    val category = form.rememberFieldState(categoryKey)
    val date = form.rememberFieldState(incurredKey)
    val receipts = form.rememberListState(receiptsKey)
    val approval = form.rememberFieldState(approvalKey)
    val policy = form.rememberFieldState(policyKey)
    val status = form.rememberFormStatus()
    var submitted by rememberSaveable { mutableStateOf(false) }
    val scroll = LocalCatalogScrollState.current
    LaunchedEffect(submitted) { if (submitted) scroll?.scrollTo(0) }
    var attempted by rememberSaveable { mutableStateOf(false) }
    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.primaryContainer) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("CLAIM TOTAL", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Text(cost.value?.let { "${it.amountMinor / 1000}.${(it.amountMinor % 1000).toString().padStart(3, '0')} JOD" } ?: "0.000 JOD", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Text(if (submitted) "Ready for submission" else if (status.isDirty) "Draft · changes in progress" else "New claim", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
    }
    if (submitted) {
        ExampleCard("Claim ready") {
            FormSummaryRow("Expense", purpose.value)
            FormSummaryRow("Category", expenseOptions.firstOrNull { it.value == category.value }?.label.orEmpty())
            FormSummaryRow("Receipts", receipts.items.size.toString())
            Text("Preview only — no data or files have been uploaded.", style = MaterialTheme.typography.bodySmall)
        }
        SubmitButton("Create another claim") { form.reset(); submitted = false; attempted = false }
    } else {
        RealFormSection("Expense details", "Enter the amount and the reason for your claim.") {
            FormOutlinedTextField(purpose, Modifier.fillMaxWidth())
            FormMoneyField(cost, "JOD", Modifier.fillMaxWidth(), minimumMinor = 1000, maximumMinor = 2000000)
            FormSelectField(category, expenseOptions, Modifier.fillMaxWidth())
            FormDatePickerField(date, Modifier.fillMaxWidth())
        }
        RealFormSection("Receipts", "Attach proof of payment for your expenses.") {
            FormAttachmentPicker(receipts, Modifier.fillMaxWidth(), maxAttachments = 3, mimeTypes = arrayOf("application/pdf", "image/jpeg", "image/png"))
            Text("${receipts.items.size} of 3 files added", style = MaterialTheme.typography.bodySmall)
        }
        RealFormSection("Declaration", "Sign and confirm the details are correct.") {
            FormSignatureField(approval, Modifier.fillMaxWidth())
            FormCheckbox(policy, label = { Text("I confirm this expense is accurate.") })

        }
        if (attempted && !status.isValid) Text("Please resolve the errors before submitting.", color = MaterialTheme.colorScheme.error)
        SubmitButton("Review reimbursement") { attempted = true; submitted = form.validateForSubmit().isValid }
        TextButton(onClick = { form.reset(); attempted = false }) { Text("Reset claim") }
    }
}
