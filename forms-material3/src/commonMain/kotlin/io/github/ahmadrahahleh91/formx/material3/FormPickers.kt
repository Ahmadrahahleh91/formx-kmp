@file:JvmName("FormPickersKt")
@file:JvmMultifileClass

package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Button
import androidx.compose.foundation.layout.height
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.Alignment
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.key
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.ahmadrahahleh91.formx.compose.ComposeFieldState
import kotlin.time.Clock
import kotlin.jvm.JvmMultifileClass
import kotlin.jvm.JvmName
internal expect fun platformFormatFormDate(epochMillis: Long): String
internal expect fun platformFormatFormTime(minutesSinceMidnight: Int): String

/**
 * A date picker bound to a read-only field. On iOS, Platform Compact/Automatic displays the
 * actual native control in the form and commits changes immediately; Inline/Wheels commits on Apply.
 * Native controls format their own displayed value according to iOS; [dateFormatter] formats
 * the Material field and the outlined field used for expanded picker styles.
 *
 * The bound value is UTC epoch milliseconds, matching Material 3's [DatePicker] state and making it
 * directly saveable by [io.github.ahmadrahahleh91.formx.compose.rememberSaveableFormState].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun FormDatePickerField(
    field: ComposeFieldState<Long?>,
    modifier: Modifier = Modifier,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    dateFormatter: (Long) -> String = ::platformFormatFormDate,
    style: FormControlStyle = FormControlStyle.Material,
    appleStyle: FormAppleDatePickerStyle = FormAppleDatePickerStyle.Compact,
) {
    var isPickerOpen by rememberSaveable(style, appleStyle) { mutableStateOf(false) }
    val textState = rememberReadOnlyTextFieldState(field.value?.let(dateFormatter).orEmpty())
    val error = field.validation.errors.values.firstOrNull()
    val showError = field.isTouched && error != null
    val metadata = field.metadata

    val native = style == FormControlStyle.Platform && formSupportsAppleNativePicker()
    if (native && appleStyle.isDirectNativeStyle()) {
        val shownDate = field.value ?: todayUtcMillis()
        DirectNativePickerField(
            modifier = modifier,
            label = label ?: { Text(metadata.label ?: formXString("date")) },
            supportingText = supportingText ?: if (showError) {
                { Text(formXErrorMessage(error)) }
            } else metadata.description?.let { text -> { Text(text) } },
            error = showError,
            enabled = field.isEnabled,
            isEmpty = field.value == null,
            emptyText = formXString("selectDate"),
            placeholder = placeholder ?: metadata.placeholder?.let { text -> { Text(text) } },
            acceptDefault = { field.update(shownDate); field.markTouched() },
            appleStyle = appleStyle,
        ) { nativeModifier, resolved ->
            FormPlatformDatePicker(
                valueMillis = shownDate,
                style = appleStyle,
                onValueChange = { field.update(it); field.markTouched() },
                modifier = nativeModifier,
                enabled = field.isEnabled,
                onResolvedStyle = resolved,
            )
        }
        return
    }

    Column(modifier = modifier) {
        OutlinedTextField(
            state = textState,
            readOnly = true,
            enabled = field.isEnabled,
            modifier =
                Modifier.fillMaxWidth().clickable(enabled = field.isEnabled) {
                    isPickerOpen = true
                },
            isError = showError,
            label = textFieldLabel(label, metadata.label),
            placeholder = placeholder ?: metadata.placeholder?.let { text -> { Text(text) } },
            supportingText =
                supportingText
                    ?: if (showError) {
                        { Text(formXErrorMessage(error)) }
                    } else {
                        metadata.description?.let { text -> { Text(text) } }
                    },
            trailingIcon = {
                IconButton(onClick = { isPickerOpen = true }, enabled = field.isEnabled) {
                    FormIcon(FormGlyph.Calendar, formXString("selectDate"))
                }
            },
            lineLimits = TextFieldLineLimits.SingleLine,
        )
    }

    if (isPickerOpen && native && field.isEnabled) {
        // UIDatePicker does not emit ValueChanged just because it first shows the
        // current date. Start with today's valid UTC date to keep Apply enabled.
        var draftDate by rememberSaveable(isPickerOpen) {
            mutableStateOf(field.value ?: todayUtcMillis())
        }
        PlatformPickerDialog(
            title = formXString("selectDate"),
            onDismiss = { isPickerOpen = false },
            onApply = {
                field.update(draftDate)
                field.markTouched()
                isPickerOpen = false
            },
        ) {
            FormPlatformDatePicker(
                valueMillis = draftDate,
                style = appleStyle,
                onValueChange = { draftDate = it },
                modifier = Modifier.fillMaxWidth().height(applePickerHeight(appleStyle)),
                enabled = field.isEnabled,
                onResolvedStyle = {},
            )
        }
    } else if (isPickerOpen && field.isEnabled) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = field.value)
        DatePickerDialog(
            onDismissRequest = { isPickerOpen = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let(field::update)
                        field.markTouched()
                        isPickerOpen = false
                    },
                    enabled = pickerState.selectedDateMillis != null,
                ) {
                    Text(formXString("done"))
                }
            },
            dismissButton = { TextButton(onClick = { isPickerOpen = false }) { Text(formXString("cancel")) } },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

/**
 * A time picker bound to a read-only field. On iOS, Platform Compact/Automatic commits native
 * changes immediately; Wheels (including the time-only fallback for Inline) commits on Apply.
 * [timeFormatter] applies to the outlined field, not the system-owned compact time display.
 *
 * The bound value is minutes since midnight. It is platform-neutral, directly saveable, and avoids
 * forcing an Android-only date/time type into an application's form schema.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun FormTimePickerField(
    field: ComposeFieldState<Int?>,
    modifier: Modifier = Modifier,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    timeFormatter: (Int) -> String = ::platformFormatFormTime,
    is24Hour: Boolean = false,
    style: FormControlStyle = FormControlStyle.Material,
    appleStyle: FormAppleDatePickerStyle = FormAppleDatePickerStyle.Wheels,
) {
    var isPickerOpen by rememberSaveable(style, appleStyle) { mutableStateOf(false) }
    val textState = rememberReadOnlyTextFieldState(field.value?.let(timeFormatter).orEmpty())
    val error = field.validation.errors.values.firstOrNull()
    val showError = field.isTouched && error != null
    val metadata = field.metadata

    val native = style == FormControlStyle.Platform && formSupportsAppleNativePicker()
    val nativeTimeStyle = appleTimePickerStyle(appleStyle)
    if (native && nativeTimeStyle.isDirectNativeStyle()) {
        val shownMinutes = field.value ?: 9 * MINUTES_PER_HOUR
        DirectNativePickerField(
            modifier = modifier,
            label = label ?: { Text(metadata.label ?: formXString("time")) },
            supportingText = supportingText ?: if (showError) {
                { Text(formXErrorMessage(error)) }
            } else metadata.description?.let { text -> { Text(text) } },
            error = showError,
            enabled = field.isEnabled,
            isEmpty = field.value == null,
            emptyText = formXString("selectTime"),
            placeholder = placeholder ?: metadata.placeholder?.let { text -> { Text(text) } },
            acceptDefault = { field.update(shownMinutes); field.markTouched() },
            appleStyle = nativeTimeStyle,
        ) { nativeModifier, resolved ->
            FormPlatformTimePicker(
                minutes = shownMinutes,
                style = nativeTimeStyle,
                is24Hour = is24Hour,
                onValueChange = { field.update(it); field.markTouched() },
                modifier = nativeModifier,
                enabled = field.isEnabled,
                onResolvedStyle = resolved,
            )
        }
        return
    }

    Column(modifier = modifier) {
        OutlinedTextField(
            state = textState,
            readOnly = true,
            enabled = field.isEnabled,
            modifier =
                Modifier.fillMaxWidth().clickable(enabled = field.isEnabled) {
                    isPickerOpen = true
                },
            isError = showError,
            label = textFieldLabel(label, metadata.label),
            placeholder = placeholder ?: metadata.placeholder?.let { text -> { Text(text) } },
            supportingText =
                supportingText
                    ?: if (showError) {
                        { Text(formXErrorMessage(error)) }
                    } else {
                        metadata.description?.let { text -> { Text(text) } }
                    },
            trailingIcon = {
                IconButton(onClick = { isPickerOpen = true }, enabled = field.isEnabled) {
                    FormIcon(FormGlyph.Clock, formXString("selectTime"))
                }
            },
            lineLimits = TextFieldLineLimits.SingleLine,
        )
    }

    if (isPickerOpen && native && field.isEnabled) {
        var draftMinutes by rememberSaveable(isPickerOpen) {
            mutableStateOf(field.value ?: 9 * MINUTES_PER_HOUR)
        }
        PlatformPickerDialog(
            title = formXString("selectTime"),
            onDismiss = { isPickerOpen = false },
            onApply = {
                field.update(draftMinutes)
                field.markTouched()
                isPickerOpen = false
            },
        ) {
            FormPlatformTimePicker(
                minutes = draftMinutes,
                style = nativeTimeStyle,
                is24Hour = is24Hour,
                onValueChange = { draftMinutes = it },
                modifier = Modifier.fillMaxWidth().height(applePickerHeight(nativeTimeStyle)),
                enabled = field.isEnabled,
                onResolvedStyle = {},
            )
        }
    } else if (isPickerOpen && field.isEnabled) {
        val currentMinutes = field.value ?: 9 * MINUTES_PER_HOUR
        val pickerState =
            rememberTimePickerState(
                initialHour = currentMinutes / MINUTES_PER_HOUR,
                initialMinute = currentMinutes % MINUTES_PER_HOUR,
                is24Hour = is24Hour,
            )
        AlertDialog(
            onDismissRequest = { isPickerOpen = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        field.update(pickerState.hour * MINUTES_PER_HOUR + pickerState.minute)
                        field.markTouched()
                        isPickerOpen = false
                    }
                ) {
                    Text(formXString("done"))
                }
            },
            dismissButton = { TextButton(onClick = { isPickerOpen = false }) { Text(formXString("cancel")) } },
            text = { TimePicker(state = pickerState) },
        )
    }
}

private const val MINUTES_PER_HOUR: Int = 60
private const val MINUTES_PER_DAY: Int = 24 * MINUTES_PER_HOUR

/** Compact is itself a trigger, so it must not be nested inside a second dialog. */
internal fun FormAppleDatePickerStyle.isDirectNativeStyle(): Boolean =
    this == FormAppleDatePickerStyle.Compact || this == FormAppleDatePickerStyle.Automatic

/** UIKit has no inline calendar for a time-only picker. */
internal fun appleTimePickerStyle(style: FormAppleDatePickerStyle): FormAppleDatePickerStyle =
    if (style == FormAppleDatePickerStyle.Inline) FormAppleDatePickerStyle.Wheels else style

/**
 * Display the real UIDatePicker in the form. The native date/time pill opens Apple's
 * popup on the first tap; no intermediate Compose dialog or synthetic click.
 * A null field stays null until a change or explicit acceptance of the displayed default.
 * Automatic may resolve to an expanded native control: give it the appropriate height.
 */
@Composable
private fun DirectNativePickerField(
    modifier: Modifier,
    label: @Composable () -> Unit,
    supportingText: @Composable (() -> Unit)?,
    error: Boolean,
    enabled: Boolean,
    isEmpty: Boolean,
    emptyText: String,
    placeholder: @Composable (() -> Unit)?,
    acceptDefault: () -> Unit,
    appleStyle: FormAppleDatePickerStyle,
    picker: @Composable (Modifier, (FormAppleDatePickerStyle) -> Unit) -> Unit,
) {
    var resolvedStyle by remember(appleStyle) { mutableStateOf(FormAppleDatePickerStyle.Compact) }
    val colors = MaterialTheme.colorScheme
    Column(modifier = modifier) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraSmall,
            color = colors.surface,
            border = BorderStroke(1.dp, if (error) colors.error else colors.outline),
        ) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.material3.LocalContentColor provides
                        if (error) colors.error else if (enabled) colors.onSurfaceVariant
                        else colors.onSurface.copy(alpha = 0.38f),
                ) { label() }
                key(appleStyle) {
                    picker(
                        Modifier.fillMaxWidth().height(applePickerHeight(resolvedStyle)),
                        { if (resolvedStyle != it) resolvedStyle = it },
                    )
                }
                if (isEmpty) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            androidx.compose.runtime.CompositionLocalProvider(
                                androidx.compose.material3.LocalContentColor provides colors.onSurfaceVariant,
                            ) {
                                androidx.compose.material3.ProvideTextStyle(MaterialTheme.typography.bodySmall) {
                                    if (placeholder != null) placeholder() else Text(emptyText)
                                }
                            }
                        }
                        TextButton(onClick = acceptDefault, enabled = enabled) { Text(formXString("apply")) }
                    }
                }
            }
        }
        if (supportingText != null) {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.material3.LocalContentColor provides if (error) colors.error else colors.onSurfaceVariant,
            ) { Column(Modifier.padding(start = 12.dp, top = 4.dp)) { supportingText() } }
        }
    }
}

private fun applePickerHeight(style: FormAppleDatePickerStyle) = when (style) {
    FormAppleDatePickerStyle.Compact -> 52.dp
    FormAppleDatePickerStyle.Wheels -> 220.dp
    FormAppleDatePickerStyle.Inline -> 340.dp
    FormAppleDatePickerStyle.Automatic -> 340.dp
}

/**
 * Host native UIKit controls on a real, theme-coloured Compose surface.
 * The platform interop uses overlay placement: it no longer punches a black
 * transparent hole through the Compose card. We also avoid AlertDialog's
 * intrinsic width, which clipped the inline calendar on narrow iPhones.
 */
@Composable
private fun PlatformPickerDialog(
    title: String,
    onDismiss: () -> Unit,
    onApply: () -> Unit,
    content: @Composable () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                content()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = onDismiss) { Text(formXString("cancel")) }
                    Button(onClick = onApply) { Text(formXString("apply")) }
                }
            }
        }
    }
}

private fun todayUtcMillis(): Long {
    val now = Clock.System.now().toEpochMilliseconds()
    return (now / 86_400_000L) * 86_400_000L
}
