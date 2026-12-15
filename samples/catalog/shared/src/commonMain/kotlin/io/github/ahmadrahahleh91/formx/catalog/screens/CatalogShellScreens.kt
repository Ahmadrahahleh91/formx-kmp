package io.github.ahmadrahahleh91.formx.catalog.screens

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.ahmadrahahleh91.formx.catalog.pages.CatalogDestination
import io.github.ahmadrahahleh91.formx.catalog.pages.CatalogExamplePage
import io.github.ahmadrahahleh91.formx.catalog.theme.CatalogDesign
import io.github.ahmadrahahleh91.formx.catalog.theme.CatalogFormHeading
import io.github.ahmadrahahleh91.formx.material3.FormXLocalization

internal val LocalCatalogScrollState = staticCompositionLocalOf<ScrollState?> { null }

private enum class CatalogSection(val label: String, val subtitle: String) {
    COMPONENTS("Components", "Individual controls, interactive states and configuration."),
    FORMS("Real-world forms", "Complete journeys that combine controls and form logic."),
    ENGINE("Form engine", "Validation, state, customization and architecture."),
}

private fun CatalogDestination.section(): CatalogSection = when {
    name.startsWith("LAB_") -> CatalogSection.COMPONENTS
    this in setOf(CatalogDestination.VISIT_BOOKING, CatalogDestination.EXPENSE_CLAIM, CatalogDestination.SIGN_IN, CatalogDestination.REGISTRATION,
        CatalogDestination.CHECKOUT, CatalogDestination.ADDRESSES, CatalogDestination.CONTACTS,
        CatalogDestination.CUSTOMER_PROFILE, CatalogDestination.SERVICE_REQUEST, CatalogDestination.EDIT_SERVICE_REQUEST,
        CatalogDestination.TABLE_RESERVATION, CatalogDestination.DATE_RANGE, CatalogDestination.PREFERENCES,
        CatalogDestination.FULLY_CUSTOM_FORM) -> CatalogSection.FORMS
    else -> CatalogSection.ENGINE
}

private fun CatalogDestination.group(): String = when (this) {
    CatalogDestination.LAB_TEXT, CatalogDestination.LAB_TEXTAREA, CatalogDestination.LAB_PASSWORD,
    CatalogDestination.LAB_MASK, CatalogDestination.LAB_NUMBER, CatalogDestination.LAB_PHONE,
    CatalogDestination.LAB_MONEY, CatalogDestination.LAB_OTP -> "Text & typed input"
    CatalogDestination.LAB_CHECKBOX, CatalogDestination.LAB_SWITCH, CatalogDestination.LAB_RADIO,
    CatalogDestination.LAB_SEGMENT, CatalogDestination.LAB_SELECT, CatalogDestination.LAB_MULTI,
    CatalogDestination.LAB_LOOKUP, CatalogDestination.LAB_AUTO -> "Selection & choices"
    CatalogDestination.LAB_DATE, CatalogDestination.LAB_TIME, CatalogDestination.LAB_RANGE -> "Date & time"
    CatalogDestination.LAB_SLIDER, CatalogDestination.LAB_STEPPER, CatalogDestination.LAB_RATING -> "Numeric controls"
    CatalogDestination.LAB_COLOR, CatalogDestination.LAB_SIGNATURE, CatalogDestination.LAB_LOCATION,
    CatalogDestination.LAB_ATTACHMENT -> "Specialized inputs"
    else -> if (section() == CatalogSection.FORMS) "Form scenarios" else "Capabilities & recipes"
}

private fun CatalogDestination.supportsPlatform(): Boolean = this in setOf(
    CatalogDestination.LAB_SWITCH, CatalogDestination.LAB_CHECKBOX, CatalogDestination.LAB_SEGMENT,
    CatalogDestination.LAB_DATE, CatalogDestination.LAB_TIME, CatalogDestination.LAB_SLIDER, CatalogDestination.LAB_STEPPER)

@Composable
@OptIn(ExperimentalMaterial3Api::class)
internal fun CatalogHomeScreen(
    pages: List<CatalogExamplePage>,
    locale: String?,
    onLocaleChange: (String?) -> Unit,
    onOpen: (CatalogExamplePage) -> Unit,
) {
    var sectionName by rememberSaveable { mutableStateOf(CatalogSection.COMPONENTS.name) }
    var query by rememberSaveable { mutableStateOf("") }
    var languageOpen by remember { mutableStateOf(false) }
    val section = CatalogSection.valueOf(sectionName)
    val matches = pages.filter { page ->
        val d = page.destination
        if (query.isBlank()) d.section() == section else "${d.title} ${d.description} ${d.capability} ${d.group()}".contains(query.trim(), ignoreCase = true)
    }
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    LaunchedEffect(sectionName, query) { listState.scrollToItem(0) }
    Scaffold(topBar = {
        TopAppBar(title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(shape = CatalogDesign.fieldShape, color = MaterialTheme.colorScheme.primary) {
                    Text("Fx", Modifier.padding(horizontal = 10.dp, vertical = 8.dp), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                }
                Text("FormX", fontWeight = FontWeight.Bold)
            }
        }, actions = {
            TextButton(onClick = { languageOpen = true }) { Text(locale?.uppercase() ?: "Language") }
        })
    }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(Modifier.widthIn(max = CatalogDesign.readableWidth).fillMaxSize(), state = listState,
                contentPadding = PaddingValues(horizontal = CatalogDesign.page, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (query.isBlank()) item {
                    Surface(Modifier.fillMaxWidth(), shape = CatalogDesign.cardShape, color = MaterialTheme.colorScheme.primaryContainer) {
                        Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("KOTLIN MULTIPLATFORM", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text("Better forms.\nLess boilerplate.", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text("Build a form once and explore its behavior on Android and iOS.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text("${pages.count { it.destination.section() == CatalogSection.COMPONENTS }} components  ·  40 locales", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                }
                item {
                    OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                        shape = CatalogDesign.fieldShape, placeholder = { Text("Find a component or form") }, leadingIcon = { CatalogIcon(CatalogGlyph.Search) },
                        trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { CatalogIcon(CatalogGlyph.Close, "Clear search") } })
                }
                if (query.isBlank()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Explore FormX", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            CatalogSection.entries.forEach { option ->
                                val selected = section == option
                                val glyph = when(option) { CatalogSection.COMPONENTS -> CatalogGlyph.List; CatalogSection.FORMS -> CatalogGlyph.Document; CatalogSection.ENGINE -> CatalogGlyph.Code }
                                OutlinedCard(onClick = { sectionName = option.name }, modifier = Modifier.fillMaxWidth(), shape = CatalogDesign.fieldShape,
                                    colors = CardDefaults.outlinedCardColors(containerColor = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow)) {
                                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        CatalogIcon(glyph, tint = MaterialTheme.colorScheme.primary)
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text(option.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                            Text(option.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Text(pages.count { it.destination.section() == option }.toString(), style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                    if (section == CatalogSection.FORMS) item {
                        Text("Try a complete journey", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
                    }
                }
                if (matches.isEmpty()) item {
                    Surface(Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surfaceContainerLow, shape = CatalogDesign.cardShape) {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("No matches", style = MaterialTheme.typography.titleMedium)
                            Text("Try another component name.", style = MaterialTheme.typography.bodyMedium)
                            TextButton(onClick = { query = "" }) { Text("Clear search") }
                        }
                    }
                }
                matches.groupBy { it.destination.group() }.forEach { (group, groupPages) ->
                    item(key = "heading.$group") {
                        Text(group, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 12.dp))
                    }
                    items(groupPages, key = { it.destination.name }) { page ->
                        val destination = page.destination
                        OutlinedCard(onClick = { onOpen(page) }, modifier = Modifier.fillMaxWidth(), shape = CatalogDesign.fieldShape,
                            colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                            Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(shape = CatalogDesign.fieldShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                                    Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) { CatalogIcon(destination.glyph(), tint = MaterialTheme.colorScheme.onSecondaryContainer) }
                                }
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(destination.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Text(if (destination.section() == CatalogSection.FORMS) destination.formIntro() else destination.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                CatalogIcon(CatalogGlyph.ChevronRight, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
                item { Text("FormX · Android & iOS", modifier = Modifier.padding(vertical = 16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium) }
            }
        }
    }
    if (languageOpen) {
        ModalBottomSheet(onDismissRequest = { languageOpen = false }) {
            LazyColumn(Modifier.fillMaxWidth().heightIn(max = 480.dp), contentPadding = PaddingValues(16.dp)) {
                item { Text("FormX language", style = MaterialTheme.typography.titleLarge); Text("Changes library messages and layout direction; example content remains English.", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 8.dp)) }
                item { TextButton(onClick = { onLocaleChange(null); languageOpen = false }) { Text(if (locale == null) "System default ✓" else "System default") } }
                items(FormXLocalization.supportedLocales.sorted()) { tag ->
                    TextButton(onClick = { onLocaleChange(tag); languageOpen = false }, modifier = Modifier.fillMaxWidth()) { Text("${localeNames[tag] ?: tag} · $tag${if (tag == locale) " ✓" else ""}") }
                }
            }
        }
    }
}

private val localeNames = mapOf(
    "en" to "English", "ar" to "العربية", "tr" to "Türkçe", "fa" to "فارسی", "he" to "עברית", "fr" to "Français", "de" to "Deutsch", "es" to "Español", "it" to "Italiano", "pt" to "Português", "nl" to "Nederlands", "ru" to "Русский", "uk" to "Українська", "pl" to "Polski", "el" to "Ελληνικά", "ro" to "Română", "cs" to "Čeština", "hu" to "Magyar", "sv" to "Svenska", "da" to "Dansk", "nb" to "Norsk", "fi" to "Suomi", "sk" to "Slovenčina", "bg" to "Български", "hr" to "Hrvatski", "sr" to "Српски", "zh-hans" to "简体中文", "zh-hant" to "繁體中文", "ja" to "日本語", "ko" to "한국어", "hi" to "हिन्दी", "ur" to "اردو", "bn" to "বাংলা", "ta" to "தமிழ்", "id" to "Indonesia", "ms" to "Melayu", "th" to "ไทย", "vi" to "Tiếng Việt", "fil" to "Filipino", "sw" to "Kiswahili",
)

private fun CatalogDestination.formIntro(): String = when(this) {
    CatalogDestination.VISIT_BOOKING -> "Choose a service and a convenient time for your appointment."
    CatalogDestination.EXPENSE_CLAIM -> "Submit expenses, receipts and your declaration."
    CatalogDestination.SIGN_IN -> "Access your workspace with your email and password."
    CatalogDestination.REGISTRATION -> "Set up your profile and secure your account."
    CatalogDestination.CHECKOUT -> "Enter contact details and choose how to receive your order."
    CatalogDestination.ADDRESSES -> "Manage addresses and delivery instructions."
    CatalogDestination.CONTACTS -> "Add the people we can reach in an emergency."
    CatalogDestination.CUSTOMER_PROFILE -> "Keep your personal and billing information up to date."
    CatalogDestination.SERVICE_REQUEST -> "Tell us what you need and attach supporting documents."
    CatalogDestination.EDIT_SERVICE_REQUEST -> "Review and update your existing request."
    CatalogDestination.TABLE_RESERVATION -> "Plan a table for adults and children."
    CatalogDestination.DATE_RANGE -> "Choose your arrival and departure dates."
    CatalogDestination.PREFERENCES -> "Manage your personal settings and communication choices."
    CatalogDestination.FULLY_CUSTOM_FORM -> "Create a service request with a tailored visual experience."
    else -> description
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
internal fun CatalogExampleScreen(page: CatalogExamplePage, onBack: () -> Unit) {
    val destination = page.destination
    val realForm = destination.section() == CatalogSection.FORMS
    val scrollState = rememberScrollState()
    Scaffold(topBar = {
        TopAppBar(title = { Text(destination.section().label, style = MaterialTheme.typography.titleMedium) }, navigationIcon = {
            IconButton(onClick = onBack) { CatalogIcon(CatalogGlyph.Back, "Back to catalog") }
        })
    }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = CatalogDesign.readableWidth).fillMaxSize().imePadding().verticalScroll(scrollState).padding(horizontal = CatalogDesign.page, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(if (realForm) CatalogDesign.section else CatalogDesign.field)) {
                if (realForm) {
                    CatalogFormHeading(destination.title, destination.formIntro())
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(destination.group().uppercase(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        CatalogFormHeading(destination.title, destination.description)
                        Text(destination.capability, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                CompositionLocalProvider(LocalCatalogScrollState provides scrollState) { page.Content() }
                if (realForm) Text("FormX preview · No data is sent to a server.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

private fun CatalogDestination.glyph(): CatalogGlyph = when (this) {
    CatalogDestination.LAB_TEXT, CatalogDestination.LAB_TEXTAREA, CatalogDestination.LAB_MASK -> CatalogGlyph.Text
    CatalogDestination.LAB_PASSWORD -> CatalogGlyph.Lock
    CatalogDestination.LAB_NUMBER, CatalogDestination.LAB_OTP -> CatalogGlyph.Number
    CatalogDestination.LAB_PHONE -> CatalogGlyph.Phone
    CatalogDestination.LAB_MONEY, CatalogDestination.EXPENSE_CLAIM -> CatalogGlyph.Money
    CatalogDestination.LAB_CHECKBOX, CatalogDestination.LAB_MULTI -> CatalogGlyph.CheckBox
    CatalogDestination.LAB_SWITCH, CatalogDestination.ADAPTIVE_CONTROLS -> CatalogGlyph.Toggle
    CatalogDestination.LAB_RADIO -> CatalogGlyph.Radio
    CatalogDestination.LAB_SEGMENT -> CatalogGlyph.Segment
    CatalogDestination.LAB_SELECT -> CatalogGlyph.List
    CatalogDestination.LAB_LOOKUP, CatalogDestination.LAB_AUTO, CatalogDestination.CUSTOMER_LOOKUP, CatalogDestination.CUSTOMER_SEARCH -> CatalogGlyph.Search
    CatalogDestination.LAB_DATE, CatalogDestination.LAB_RANGE, CatalogDestination.VISIT_BOOKING, CatalogDestination.DATE_RANGE, CatalogDestination.TABLE_RESERVATION -> CatalogGlyph.Calendar
    CatalogDestination.LAB_TIME -> CatalogGlyph.Clock
    CatalogDestination.LAB_SLIDER -> CatalogGlyph.Slider
    CatalogDestination.LAB_STEPPER -> CatalogGlyph.Plus
    CatalogDestination.LAB_RATING -> CatalogGlyph.Star
    CatalogDestination.LAB_COLOR -> CatalogGlyph.Palette
    CatalogDestination.LAB_SIGNATURE -> CatalogGlyph.Signature
    CatalogDestination.LAB_LOCATION, CatalogDestination.ADDRESSES -> CatalogGlyph.Location
    CatalogDestination.LAB_ATTACHMENT -> CatalogGlyph.Attachment
    CatalogDestination.SIGN_IN, CatalogDestination.REGISTRATION, CatalogDestination.CUSTOMER_PROFILE, CatalogDestination.CONTACTS -> CatalogGlyph.Person
    else -> if (section() == CatalogSection.FORMS) CatalogGlyph.Document else CatalogGlyph.Code
}
