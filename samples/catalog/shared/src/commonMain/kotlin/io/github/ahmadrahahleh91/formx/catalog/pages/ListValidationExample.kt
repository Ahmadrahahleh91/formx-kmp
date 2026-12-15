package io.github.ahmadrahahleh91.formx.catalog.pages

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import io.github.ahmadrahahleh91.formx.material3.formXErrorMessage
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import io.github.ahmadrahahleh91.formx.ListMetadata
import io.github.ahmadrahahleh91.formx.ValidationTrigger
import io.github.ahmadrahahleh91.formx.compose.FormList
import io.github.ahmadrahahleh91.formx.compose.rememberListState
import io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.listKey
import io.github.ahmadrahahleh91.formx.maxItems
import io.github.ahmadrahahleh91.formx.minItems
import io.github.ahmadrahahleh91.formx.uniqueBy

private val evidenceFilesKey = listKey<String>("listValidation.files")
private val listValidationDefinition = formDefinition {
    list(evidenceFilesKey) {
        metadata(ListMetadata(label = "Evidence files"))
        listValidators(minItems(1), maxItems(3), uniqueBy { it })
        validateOn(ValidationTrigger.Change, ValidationTrigger.Submit)
    }
}

@Composable
internal fun ListValidationExample() {
    val form = rememberSaveableFormState(listValidationDefinition)
    val files = form.rememberListState(evidenceFilesKey)
    ExampleCard("Supporting evidence") {
        Text("Add one to three unique file names.")
        FormList(files) {
            list.items.forEach { item ->
                Text("• ${item.value}")
            }
            TextButton(onClick = { list.add("evidence-${list.items.size + 1}.pdf") }) {
                Text("Add file")
            }
            TextButton(onClick = { list.add("evidence-1.pdf") }) { Text("Add duplicate") }
        }
        files.validation.errors.values.firstOrNull()?.let { error ->
            Text(formXErrorMessage(error), color = MaterialTheme.colorScheme.error)
        }
        SubmitButton("Validate files") { form.validateForSubmit() }
    }
}
