package io.github.ahmadrahahleh91.formx.catalog.pages

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.ahmadrahahleh91.formx.ValidationError
import io.github.ahmadrahahleh91.formx.compose.FormGroupState
import io.github.ahmadrahahleh91.formx.material3.FormXLocalization
import io.github.ahmadrahahleh91.formx.material3.formXErrorMessage
import io.github.ahmadrahahleh91.formx.catalog.theme.CatalogDesign
import io.github.ahmadrahahleh91.formx.catalog.theme.CatalogSectionSurface

internal fun exampleValidationMessage(code: String): String = FormXLocalization.errorMessage(ValidationError(code), "en")

@Composable
internal fun ExampleCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    CatalogSectionSurface(title = title, content = content)
}

@Composable
internal fun CatalogGroupCard(group: FormGroupState, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    CatalogSectionSurface(group.metadata.title.orEmpty(), modifier = modifier) {
        content()
        group.validation.errors.values.forEach { Text(formXErrorMessage(it), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
    }
}

@Composable
internal fun RealFormSection(title: String, description: String? = null, content: @Composable ColumnScope.() -> Unit) {
    CatalogSectionSurface(title, description, content = content)
}

@Composable
internal fun FormSummaryRow(label: String, value: String) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value.ifBlank { "—" }, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
internal fun SubmitButton(label: String, onClick: () -> Unit) {
    Button(onClick, Modifier.fillMaxWidth().heightIn(min = CatalogDesign.touch), shape = CatalogDesign.fieldShape) { Text(label, fontWeight = FontWeight.SemiBold) }
}

@Composable
internal fun SuccessMessage(message: String) {
    Surface(Modifier.fillMaxWidth(), shape = CatalogDesign.fieldShape, color = MaterialTheme.colorScheme.secondaryContainer) {
        Column(Modifier.padding(CatalogDesign.inset), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Ready", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSecondaryContainer)
            Text(message, color = MaterialTheme.colorScheme.onSecondaryContainer, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
