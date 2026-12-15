package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.unit.dp
import io.github.ahmadrahahleh91.formx.FormKey
import io.github.ahmadrahahleh91.formx.compose.ComposeFieldState
import io.github.ahmadrahahleh91.formx.compose.FormValueSaversBuilder

/** A Material 3 star-rating field that stores an optional integer score. */
@Composable
public fun FormRatingField(
    field: ComposeFieldState<Int?>,
    modifier: Modifier = Modifier,
    maximum: Int = 5,
    label: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
) {
    require(maximum > 0) { "maximum must be greater than zero." }
    val metadata = field.metadata
    val error = field.validation.errors.values.firstOrNull()

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        (label ?: metadata.label?.let { value -> { Text(value) } })?.invoke()
        Row(verticalAlignment = Alignment.CenterVertically) {
            repeat(maximum) { index ->
                val score = index + 1
                val selected = score <= (field.value ?: 0)
                val ratingDescription = "${formXString("rating")} $score/$maximum"
                IconButton(
                    onClick = {
                        field.update(score)
                        field.markTouched()
                    },
                    enabled = field.isEnabled,
                    modifier =
                        Modifier.semantics { contentDescription = ratingDescription },
                ) {
                    FormIcon(
                        glyph = if (selected) FormGlyph.StarFilled else FormGlyph.Star,
                        tint = if (!field.isEnabled) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                        else if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outline,
                    )
                }
            }
            field.value?.let { Text("$it/$maximum", style = MaterialTheme.typography.labelLarge) }
        }
        (supportingText
                ?: if (field.isTouched && error != null) {
                    { Text(formXErrorMessage(error), color = MaterialTheme.colorScheme.error) }
                } else {
                    metadata.description?.let { value -> { Text(value) } }
                })
            ?.invoke()
    }
}

/** A typed continuous value backed by Material 3's [Slider]. */
@Composable
public fun FormSliderField(
    field: ComposeFieldState<Float>,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..100f,
    steps: Int = 0,
    valueLabel: (Float) -> String = { it.toInt().toString() },
    label: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    style: FormControlStyle = FormControlStyle.Material,
) {
    require(valueRange.start < valueRange.endInclusive) { "valueRange must not be empty." }
    require(steps >= 0) { "steps must not be negative." }
    val metadata = field.metadata
    val error = field.validation.errors.values.firstOrNull()
    val sliderDescription = metadata.label ?: formXString("slider")

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.weight(1f)) {
                (label ?: metadata.label?.let { value -> { Text(value) } })?.invoke()
            }
            Text(valueLabel(field.value), style = MaterialTheme.typography.labelLarge)
        }
        if (style == FormControlStyle.Platform) {
            FormPlatformSlider(
                value = field.value.coerceIn(valueRange.start, valueRange.endInclusive),
                range = valueRange,
                steps = steps,
                enabled = field.isEnabled,
                onValueChange = field::update,
                onValueChangeFinished = field::markTouched,
                modifier = Modifier.fillMaxWidth(),
            )
        } else Slider(
            value = field.value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = { value -> field.update(value) },
            onValueChangeFinished = field::markTouched,
            enabled = field.isEnabled,
            valueRange = valueRange,
            steps = steps,
            modifier =
                Modifier.fillMaxWidth().semantics {
                    contentDescription = sliderDescription
                },
        )
        (supportingText
                ?: if (field.isTouched && error != null) {
                    { Text(formXErrorMessage(error), color = MaterialTheme.colorScheme.error) }
                } else {
                    metadata.description?.let { value -> { Text(value) } }
                })
            ?.invoke()
    }
}

/** A compact, portable ARGB color value for a form payload. */
public data class FormColorValue(public val argb: Long) {
    init {
        require(argb in 0L..0xFFFF_FFFFL) { "argb must be an unsigned 32-bit color." }
    }

    internal fun toComposeColor(): Color = Color(argb.toInt())
}

/** One named swatch rendered by [FormColorPickerField]. */
public data class FormColorOption(public val value: FormColorValue, public val label: String)

/** Saves a nullable [FormColorValue] into Android saved state. */
public fun FormValueSaversBuilder.colorValue(key: FormKey<FormColorValue?>) {
    value(key = key, save = { it?.argb }, restore = { (it as? Long)?.let(::FormColorValue) })
}

/** A small palette picker that stores an ARGB value, not a display label. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun FormColorPickerField(
    field: ComposeFieldState<FormColorValue?>,
    options: List<FormColorOption>,
    modifier: Modifier = Modifier,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
) {
    var isOpen by rememberSaveable { mutableStateOf(false) }
    val metadata = field.metadata
    val error = field.validation.errors.values.firstOrNull()
    val selected = options.firstOrNull { it.value == field.value }
    val textState = rememberReadOnlyTextFieldState(selected?.label.orEmpty())

    Column(modifier = modifier) {
        OutlinedTextField(
            state = textState,
            readOnly = true,
            enabled = field.isEnabled,
            modifier =
                Modifier.fillMaxWidth().clickable(enabled = field.isEnabled) { isOpen = true },
            label = textFieldLabel(label, metadata.label),
            placeholder = placeholder ?: metadata.placeholder?.let { value -> { Text(value) } },
            isError = field.isTouched && error != null,
            supportingText =
                if (field.isTouched && error != null) {
                    { Text(formXErrorMessage(error), color = MaterialTheme.colorScheme.error) }
                } else {
                    metadata.description?.let { value -> { Text(value) } }
                },
            trailingIcon = {
                IconButton(onClick = { isOpen = true }, enabled = field.isEnabled) {
                    selected?.let {
                        val colorDescription = "${formXString("selected")}: ${it.label}"
                        Box(
                            Modifier.size(22.dp)
                                .drawBehind { drawCircle(it.value.toComposeColor()) }
                                .semantics { contentDescription = colorDescription }
                        )
                    } ?: FormIcon(FormGlyph.Palette, formXString("selectColor"))
                }
            },
        )
    }
    if (isOpen) {
        ModalBottomSheet(onDismissRequest = { isOpen = false }) {
            options.forEach { option ->
                ListItem(
                    headlineContent = { Text(option.label) },
                    leadingContent = {
                        Box(
                            Modifier.size(28.dp)
                                .drawBehind { drawCircle(option.value.toComposeColor()) }
                                .semantics { contentDescription = option.label }
                        )
                    },
                    supportingContent =
                        if (option.value == field.value) {
                            { Text(formXString("selected")) }
                        } else null,
                    modifier =
                        Modifier.fillMaxWidth().clickable {
                            field.update(option.value)
                            field.markTouched()
                            isOpen = false
                        },
                )
            }
        }
    }
}

/** One normalized point in a [FormSignatureStroke]. */
public data class FormSignaturePoint(public val x: Float, public val y: Float) {
    init {
        require(x in 0f..1f && y in 0f..1f) {
            "Signature points must be normalized between zero and one."
        }
    }
}

/** A continuous line in a portable [FormSignature]. */
public data class FormSignatureStroke(public val points: List<FormSignaturePoint>)

/** A portable vector-like signature. Persist or upload it according to application policy. */
public data class FormSignature(public val strokes: List<FormSignatureStroke>) {
    init {
        require(strokes.isNotEmpty()) { "A signature must contain at least one stroke." }
    }
}

/** Saves a nullable [FormSignature] using primitive values only. */
public fun FormValueSaversBuilder.signature(key: FormKey<FormSignature?>) {
    value(
        key = key,
        save = { signature ->
            signature?.strokes?.map { stroke -> stroke.points.flatMap { listOf(it.x, it.y) } }
        },
        restore = { saved ->
            (saved as List<*>?)
                ?.mapNotNull { encoded ->
                    (encoded as List<*>?)
                        ?.chunked(2)
                        ?.takeIf { points -> points.all { it.size == 2 } }
                        ?.map { (x, y) -> FormSignaturePoint(x as Float, y as Float) }
                        ?.let(::FormSignatureStroke)
                }
                ?.takeIf(List<*>::isNotEmpty)
                ?.let(::FormSignature)
        },
    )
}

/** A touch signature pad that binds normalized strokes to a typed form field. */
@Composable
public fun FormSignatureField(
    field: ComposeFieldState<FormSignature?>,
    modifier: Modifier = Modifier,
    label: @Composable (() -> Unit)? = null,
    clearLabel: String = formXString("clearSignature"),
    padContentDescription: String = formXString("signaturePad"),
) {
    val metadata = field.metadata
    val error = field.validation.errors.values.firstOrNull()
    val inkColor = MaterialTheme.colorScheme.onSurface

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        (label ?: metadata.label?.let { value -> { Text(value) } })?.invoke()
        Surface(
            modifier = Modifier.fillMaxWidth().height(180.dp),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            border =
                BorderStroke(
                    1.dp,
                    if (field.isTouched && error != null) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.outline,
                ),
        ) {
            Canvas(
                modifier =
                    Modifier.fillMaxWidth()
                        .semantics {
                            contentDescription = padContentDescription
                            testTag = "FormSignaturePad"
                        }
                        .pointerInput(field.isEnabled) {
                            var activePoints: MutableList<FormSignaturePoint>? = null
                            detectDragGestures(
                                onDragStart = { point ->
                                    if (!field.isEnabled) return@detectDragGestures
                                    val normalized =
                                        point.normalize(size.width.toFloat(), size.height.toFloat())
                                    val newPoints = mutableListOf(normalized)
                                    activePoints = newPoints
                                    val strokes =
                                        field.value?.strokes.orEmpty() +
                                            FormSignatureStroke(newPoints)
                                    field.update(FormSignature(strokes))
                                    field.markTouched()
                                },
                                onDrag = { change, _ ->
                                    if (!field.isEnabled) return@detectDragGestures
                                    change.consume()
                                    val points = activePoints ?: return@detectDragGestures
                                    points +=
                                        change.position.normalize(
                                            size.width.toFloat(),
                                            size.height.toFloat(),
                                        )
                                    val previous = field.value?.strokes.orEmpty().dropLast(1)
                                    field.update(
                                        FormSignature(
                                            previous + FormSignatureStroke(points.toList())
                                        )
                                    )
                                },
                            )
                        }
            ) {
                field.value?.strokes.orEmpty().forEach { stroke ->
                    val points = stroke.points
                    if (points.size == 1) {
                        drawCircle(
                            color = inkColor,
                            radius = 2.5.dp.toPx(),
                            center =
                                Offset(
                                    points.first().x * size.width,
                                    points.first().y * size.height,
                                ),
                        )
                    } else if (points.size > 1) {
                        val path =
                            Path().apply {
                                moveTo(
                                    points.first().x * size.width,
                                    points.first().y * size.height,
                                )
                                points.drop(1).forEach {
                                    lineTo(it.x * size.width, it.y * size.height)
                                }
                            }
                        drawPath(
                            path = path,
                            color = inkColor,
                            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }
                }
            }
        }
        if (field.value != null) {
            OutlinedButton(
                onClick = {
                    field.update(null)
                    field.markTouched()
                },
                enabled = field.isEnabled,
            ) {
                Text(clearLabel)
            }
        }
        if (field.isTouched && error != null)
            Text(formXErrorMessage(error), color = MaterialTheme.colorScheme.error)
        else metadata.description?.let { Text(it) }
    }
}

private fun Offset.normalize(width: Float, height: Float): FormSignaturePoint =
    FormSignaturePoint(
        x = (x / width).coerceIn(0f, 1f),
        y = (y / height).coerceIn(0f, 1f),
    )

/** A map/provider-independent place value. Applications supply the choices or map result. */
public data class FormLocation(
    public val id: String,
    public val label: String,
    public val latitude: Double,
    public val longitude: Double,
) {
    init {
        require(latitude in -90.0..90.0) { "latitude must be between -90 and 90." }
        require(longitude in -180.0..180.0) { "longitude must be between -180 and 180." }
    }
}

/** Saves a nullable [FormLocation] into Android saved state. */
public fun FormValueSaversBuilder.location(key: FormKey<FormLocation?>) {
    value(
        key = key,
        save = { location -> location?.let { listOf(it.id, it.label, it.latitude, it.longitude) } },
        restore = { saved ->
            (saved as List<*>?)?.let {
                FormLocation(it[0] as String, it[1] as String, it[2] as Double, it[3] as Double)
            }
        },
    )
}

/** A location chooser with app-owned choices, permissions, maps, and geocoding. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun FormLocationPickerField(
    field: ComposeFieldState<FormLocation?>,
    locations: List<FormLocation>,
    modifier: Modifier = Modifier,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    emptyContent: @Composable (() -> Unit)? = null,
) {
    var isOpen by rememberSaveable { mutableStateOf(false) }
    val metadata = field.metadata
    val error = field.validation.errors.values.firstOrNull()
    val textState = rememberReadOnlyTextFieldState(field.value?.label.orEmpty())

    Column(modifier = modifier) {
        OutlinedTextField(
            state = textState,
            readOnly = true,
            enabled = field.isEnabled,
            modifier =
                Modifier.fillMaxWidth().clickable(enabled = field.isEnabled) { isOpen = true },
            label = textFieldLabel(label, metadata.label),
            placeholder = placeholder ?: metadata.placeholder?.let { value -> { Text(value) } },
            isError = field.isTouched && error != null,
            supportingText =
                if (field.isTouched && error != null) {
                    { Text(formXErrorMessage(error), color = MaterialTheme.colorScheme.error) }
                } else {
                    metadata.description?.let { value -> { Text(value) } }
                },
            trailingIcon = {
                IconButton(onClick = { isOpen = true }, enabled = field.isEnabled) {
                    FormIcon(FormGlyph.Location, formXString("selectLocation"))
                }
            },
        )
    }
    if (isOpen) {
        ModalBottomSheet(onDismissRequest = { isOpen = false }) {
            if (locations.isEmpty()) {
                emptyContent?.invoke() ?: Text(formXString("noLocations"), Modifier.padding(24.dp))
            } else {
                locations.forEach { location ->
                    ListItem(
                        headlineContent = { Text(location.label) },
                        supportingContent = { Text("${location.latitude}, ${location.longitude}") },
                        modifier =
                            Modifier.fillMaxWidth().clickable {
                                field.update(location)
                                field.markTouched()
                                isOpen = false
                            },
                    )
                }
            }
        }
    }
}
