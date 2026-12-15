package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.ahmadrahahleh91.formx.compose.ComposeFieldState

/**
 * A bounded Material 3 number counter with decrement/increment controls and an animated value.
 *
 * The value remains owned by [field]. The component marks the field touched only when the user
 * changes it, and disables controls at [minimum] and [maximum].
 */
@Composable
public fun FormNumberCounter(
    field: ComposeFieldState<Int>,
    modifier: Modifier = Modifier,
    minimum: Int = Int.MIN_VALUE,
    maximum: Int = Int.MAX_VALUE,
    step: Int = 1,
    label: @Composable (() -> Unit)? = null,
    description: @Composable (() -> Unit)? = null,
    decrementContentDescription: String = formXString("decrease"),
    incrementContentDescription: String = formXString("increase"),
    style: FormControlStyle = FormControlStyle.Material,
) {
    require(minimum <= maximum) { "minimum cannot be greater than maximum." }
    require(step > 0) { "step must be greater than zero." }
    val metadata = field.metadata
    val error = field.validation.errors.values.firstOrNull()
    val showError = field.isTouched && error != null
    val canDecrement = field.isEnabled && field.value > minimum
    val canIncrement = field.isEnabled && field.value < maximum

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        (label ?: metadata.label?.let { text -> { Text(text) } })?.invoke()
        if (style == FormControlStyle.Platform) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = field.value.toString(),
                    modifier = Modifier.defaultMinSize(minWidth = 40.dp).padding(horizontal = 8.dp),
                    style = MaterialTheme.typography.titleMedium,
                )
                FormPlatformStepper(
                    value = field.value, minimum = minimum, maximum = maximum, step = step,
                    enabled = field.isEnabled,
                    onValueChange = { next -> field.update(next); field.markTouched() },
                    modifier = Modifier,
                )
            }
        } else Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = {
                    field.update(
                        (field.value.toLong() - step).coerceAtLeast(minimum.toLong()).toInt()
                    )
                    field.markTouched()
                },
                enabled = canDecrement,
                modifier = Modifier.semantics { contentDescription = decrementContentDescription },
            ) {
                FormIcon(FormGlyph.Minus)
            }
            AnimatedContent(
                targetState = field.value,
                transitionSpec = {
                    (fadeIn(tween(120)) + scaleIn(initialScale = 0.84f, animationSpec = tween(120)))
                        .togetherWith(
                            fadeOut(tween(90)) +
                                scaleOut(targetScale = 1.08f, animationSpec = tween(90))
                        )
                },
                label = "numberCounterValue",
            ) { value ->
                Text(
                    text = value.toString(),
                    modifier = Modifier.defaultMinSize(minWidth = 40.dp).padding(horizontal = 8.dp),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            IconButton(
                onClick = {
                    field.update(
                        (field.value.toLong() + step).coerceAtMost(maximum.toLong()).toInt()
                    )
                    field.markTouched()
                },
                enabled = canIncrement,
                modifier = Modifier.semantics { contentDescription = incrementContentDescription },
            ) {
                FormIcon(FormGlyph.Plus)
            }
        }
        if (showError) {
            Text(formXErrorMessage(error), color = MaterialTheme.colorScheme.error)
        } else {
            (description ?: metadata.description?.let { text -> { Text(text) } })?.invoke()
        }
    }
}
