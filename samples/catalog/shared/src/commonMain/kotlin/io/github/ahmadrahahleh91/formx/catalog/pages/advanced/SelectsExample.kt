package io.github.ahmadrahahleh91.formx.catalog.pages.advanced

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.ahmadrahahleh91.formx.FieldMetadata
import io.github.ahmadrahahleh91.formx.ListMetadata
import io.github.ahmadrahahleh91.formx.ValidationError
import io.github.ahmadrahahleh91.formx.ValidationTrigger
import io.github.ahmadrahahleh91.formx.Validator
import io.github.ahmadrahahleh91.formx.compose.rememberFieldState
import io.github.ahmadrahahleh91.formx.compose.rememberListState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import io.github.ahmadrahahleh91.formx.listKey
import io.github.ahmadrahahleh91.formx.material3.FormMultiSelectField
import io.github.ahmadrahahleh91.formx.material3.FormSelectField
import io.github.ahmadrahahleh91.formx.material3.FormSelectOption
import io.github.ahmadrahahleh91.formx.minItems

private val departmentKey = formKey<String?>("advanced.department")
private val tagsKey = listKey<String>("advanced.tags")
private val selectDefinition = formDefinition {
    field(departmentKey, initial = null) {
        metadata(FieldMetadata(label = "Department"))
        validators(Validator { if (it == null) ValidationError("required") else null })
        validateOn(ValidationTrigger.Submit)
    }
    list(tagsKey) {
        metadata(ListMetadata(label = "Project tags"))
        listValidators(minItems(1))
        validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
    }
}

private val departments =
    listOf(
        FormSelectOption("operations", "Operations"),
        FormSelectOption("finance", "Finance"),
        FormSelectOption("engineering", "Engineering"),
    )

private val projectTags =
    listOf(
        FormSelectOption("urgent", "Urgent"),
        FormSelectOption("external", "External"),
        FormSelectOption("renewal", "Renewal"),
        FormSelectOption("internal", "Internal"),
    )

@Composable
internal fun SelectsExample() {
    val form = rememberSaveableFormState(selectDefinition)
    val department = form.rememberFieldState(departmentKey)
    val tags = form.rememberListState(tagsKey)
    var submitted by rememberSaveable { mutableStateOf(false) }

    AdvancedExampleCard("Project classification") {
        FormSelectField(department, departments, modifier = Modifier.fillMaxWidth())
        FormMultiSelectField(
            selection = tags,
            options = projectTags,
            modifier = Modifier.fillMaxWidth(),
            maximumSelections = 3,
        )
        SubmitAction { submitted = form.validateForSubmit().isValid }
        if (submitted)
            Text("Selection is ready: ${form.values()}", color = MaterialTheme.colorScheme.primary)
    }
}
