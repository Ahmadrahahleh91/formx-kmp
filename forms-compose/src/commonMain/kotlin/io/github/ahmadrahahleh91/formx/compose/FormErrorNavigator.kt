package io.github.ahmadrahahleh91.formx.compose

import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import io.github.ahmadrahahleh91.formx.FieldState
import io.github.ahmadrahahleh91.formx.FormState

/**
 * Registers visible form targets in composition order and moves to the first error on request.
 *
 * This lives in the Compose layer because core form state does not know the order or position of
 * controls on an application's screen. It works with Material adapters and custom controls alike.
 */
@Stable
internal class FormErrorNavigator {
    internal val fieldTargets: LinkedHashMap<FieldState<*>, ErrorTarget> = linkedMapOf()
    internal var formErrorTarget: ErrorTarget? = null

    suspend fun scrollToFirstError(state: FormState): Boolean {
        val target =
            if (state.validation.errors.isNotEmpty()) {
                formErrorTarget
            } else {
                fieldTargets.entries
                    .firstOrNull { (field, _) ->
                        field.isEnabled && field.validation.errors.isNotEmpty()
                    }
                    ?.value
            }
        target ?: return false
        target.bringIntoViewRequester.bringIntoView()
        return true
    }
}

internal val LocalFormErrorNavigator = staticCompositionLocalOf<FormErrorNavigator?> { null }

internal class ErrorTarget {
    val bringIntoViewRequester: BringIntoViewRequester = BringIntoViewRequester()
    val modifier: Modifier = Modifier.bringIntoViewRequester(bringIntoViewRequester)
}

@Composable
internal fun Modifier.formFieldErrorTarget(
    navigator: FormErrorNavigator,
    field: FieldState<*>,
): Modifier {
    val target = remember(field) { ErrorTarget() }
    DisposableEffect(navigator, field) {
        navigator.fieldTargets[field] = target
        onDispose { navigator.fieldTargets.remove(field) }
    }
    return this.then(target.modifier)
}

@Composable
internal fun Modifier.formErrorTarget(navigator: FormErrorNavigator): Modifier {
    val target = remember { ErrorTarget() }
    DisposableEffect(navigator) {
        navigator.formErrorTarget = target
        onDispose {
            if (navigator.formErrorTarget === target) navigator.formErrorTarget = null
        }
    }
    return this.then(target.modifier)
}
