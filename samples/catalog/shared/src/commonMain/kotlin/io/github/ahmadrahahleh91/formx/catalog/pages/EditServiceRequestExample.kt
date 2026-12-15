package io.github.ahmadrahahleh91.formx.catalog.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.ahmadrahahleh91.formx.FieldMetadata
import io.github.ahmadrahahleh91.formx.FieldSnapshot
import io.github.ahmadrahahleh91.formx.FormSnapshot
import io.github.ahmadrahahleh91.formx.GroupMetadata
import io.github.ahmadrahahleh91.formx.GroupValidator
import io.github.ahmadrahahleh91.formx.ListItemId
import io.github.ahmadrahahleh91.formx.ListItemSnapshot
import io.github.ahmadrahahleh91.formx.ListMetadata
import io.github.ahmadrahahleh91.formx.ListSnapshot
import io.github.ahmadrahahleh91.formx.ValidationError
import io.github.ahmadrahahleh91.formx.ValidationTrigger
import io.github.ahmadrahahleh91.formx.Validator
import io.github.ahmadrahahleh91.formx.compose.FormGroup
import io.github.ahmadrahahleh91.formx.compose.formValueSavers
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberGroupState
import io.github.ahmadrahahleh91.formx.compose.rememberListState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.groupKey
import io.github.ahmadrahahleh91.formx.listKey
import io.github.ahmadrahahleh91.formx.material3.FormAttachment
import io.github.ahmadrahahleh91.formx.material3.FormAttachmentPicker
import io.github.ahmadrahahleh91.formx.material3.FormDatePickerField
import io.github.ahmadrahahleh91.formx.material3.FormOutlinedTextField
import io.github.ahmadrahahleh91.formx.material3.FormTimePickerField
import io.github.ahmadrahahleh91.formx.material3.allowedAttachmentMimeTypes
import io.github.ahmadrahahleh91.formx.material3.attachments
import io.github.ahmadrahahleh91.formx.material3.maximumAttachmentSize
import io.github.ahmadrahahleh91.formx.minLength
import io.github.ahmadrahahleh91.formx.required

private val serviceRequestDetailsGroupKey = groupKey("serviceRequest.details")
private val serviceRequestEvidenceGroupKey = groupKey("serviceRequest.evidence")
private val serviceRequestTitleKey = formKey<String>("serviceRequest.title")
private val serviceRequestDateKey = formKey<Long?>("serviceRequest.date")
private val serviceRequestTimeKey = formKey<Int?>("serviceRequest.time")
private val serviceRequestAttachmentsKey = listKey<FormAttachment>("serviceRequest.attachments")
private val serviceRequestDefinition = formDefinition {
    group(serviceRequestDetailsGroupKey) {
        metadata(GroupMetadata("Appointment details", "Schedule a technician visit."))
        field(serviceRequestTitleKey, initial = "") {
            metadata(FieldMetadata(label = "What do you need help with?"))
            validators(required(), minLength(10))
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        field(serviceRequestDateKey, initial = null) {
            metadata(
                FieldMetadata(
                    label = "Preferred date",
                    description = "Select a date from the calendar.",
                )
            )
            validators(
                Validator { value -> if (value == null) ValidationError("required") else null }
            )
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        field(serviceRequestTimeKey, initial = null) {
            metadata(
                FieldMetadata(label = "Preferred time", description = "Select an arrival window.")
            )
            validators(
                Validator { value -> if (value == null) ValidationError("required") else null }
            )
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
    }
    group(serviceRequestEvidenceGroupKey) {
        metadata(
            GroupMetadata(
                "Photos and documents",
                "Attach up to five files that help the technician prepare.",
            )
        )
        list(serviceRequestAttachmentsKey) {
            metadata(
                ListMetadata(
                    label = "Attachments",
                    description = "PDF, JPEG, or PNG. Maximum 10 MB per file.",
                )
            )
            validators(
                allowedAttachmentMimeTypes("application/pdf", "image/jpeg", "image/png"),
                maximumAttachmentSize(10L * 1024L * 1024L),
            )
            validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
        }
        validators(
            GroupValidator { values ->
                if (values[serviceRequestAttachmentsKey].items.isEmpty())
                    ValidationError("attachmentRequired")
                else null
            }
        )
        validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
    }
}
private val serviceRequestValueSavers = formValueSavers {
    attachments(serviceRequestAttachmentsKey)
}

private data class ServiceRequestEditPayload(
    val id: String,
    val title: String,
    val preferredDate: Long,
    val preferredTime: Int,
    val attachments: List<FormAttachment>,
)

private val existingServiceRequest =
    ServiceRequestEditPayload(
        id = "SR-1042",
        title = "Air conditioner leaks water in the living room",
        preferredDate = 1_789_171_200_000L,
        preferredTime = 10 * 60 + 30,
        attachments =
            listOf(
                FormAttachment(
                    uri = "content://example.service.requests/SR-1042/leak-photo.jpg",
                    displayName = "living-room-leak.jpg",
                    mimeType = "image/jpeg",
                    sizeBytes = 1_824_000L,
                ),
                FormAttachment(
                    uri = "content://example.service.requests/SR-1042/estimate.pdf",
                    displayName = "previous-estimate.pdf",
                    mimeType = "application/pdf",
                    sizeBytes = 242_000L,
                ),
            ),
    )

private fun ServiceRequestEditPayload.toFormSnapshot(): FormSnapshot =
    FormSnapshot(
        fields =
            mapOf(
                serviceRequestTitleKey.id to FieldSnapshot(title, false, false, true),
                serviceRequestDateKey.id to FieldSnapshot(preferredDate, false, false, true),
                serviceRequestTimeKey.id to FieldSnapshot(preferredTime, false, false, true),
            ),
        lists =
            mapOf(
                serviceRequestAttachmentsKey.id to
                    ListSnapshot(
                        attachments.mapIndexed { index, attachment ->
                            ListItemSnapshot(
                                id = ListItemId("server-$id-attachment-$index"),
                                value = attachment,
                                isDirty = false,
                                isTouched = false,
                                isEnabled = true,
                            )
                        }
                    )
            ),
    )

@Composable
internal fun EditServiceRequestExample() {
    val form = rememberSaveableFormState(serviceRequestDefinition, serviceRequestValueSavers)
    val details = form.rememberGroupState(serviceRequestDetailsGroupKey)
    val evidence = form.rememberGroupState(serviceRequestEvidenceGroupKey)
    val title = form.rememberFieldState(serviceRequestTitleKey)
    val date = form.rememberFieldState(serviceRequestDateKey)
    val time = form.rememberFieldState(serviceRequestTimeKey)
    val attachments = form.rememberListState(serviceRequestAttachmentsKey)
    var submitted by rememberSaveable { mutableStateOf(false) }

    // In an MVI screen, invoke this from the LoadSucceeded effect using the ViewModel's payload.
    LaunchedEffect(existingServiceRequest.id) {
        form.restore(existingServiceRequest.toFormSnapshot())
    }

    Text(
        "Request ${existingServiceRequest.id} was loaded from a server payload. Hydration keeps the values pristine, so validation messages stay hidden until the user edits or saves.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    CatalogGroupCard(details, Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            FormGroup(details) {
                FormOutlinedTextField(title, Modifier.fillMaxWidth())
                FormDatePickerField(date, Modifier.fillMaxWidth())
                FormTimePickerField(time, Modifier.fillMaxWidth())
            }
        }
    }
    CatalogGroupCard(evidence, Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            FormGroup(evidence) {
                FormAttachmentPicker(
                    attachments = attachments,
                    modifier = Modifier.fillMaxWidth(),
                    maxAttachments = 5,
                    mimeTypes = arrayOf("application/pdf", "image/jpeg", "image/png"),
                )
            }
        }
    }
    TextButton(onClick = { form.restore(existingServiceRequest.toFormSnapshot()) }) {
        Text("Reload server values")
    }
    SubmitButton("Save changes") { submitted = form.validateForSubmit().isValid }
    if (submitted) SuccessMessage("Only the edited values need to be sent in the update request.")
}
