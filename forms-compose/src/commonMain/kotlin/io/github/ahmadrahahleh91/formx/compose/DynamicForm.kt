package io.github.ahmadrahahleh91.formx.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.key
import io.github.ahmadrahahleh91.formx.ExperimentalFormXApi
import io.github.ahmadrahahleh91.formx.FormKey
import io.github.ahmadrahahleh91.formx.FormState

/**
 * One runtime-configurable form element.
 *
 * Implement this in an application or a separate design-system artifact to add a custom field
 * without changing the form engine. The element owns rendering only; typed state, validation,
 * enabled state, reset, and saved state remain owned by [FormState].
 */
@Stable
@ExperimentalFormXApi
public interface DynamicFormElement {
    /** Stable composition identity for this element. */
    public val id: Any

    /** Renders this element using explicit form state from [scope]. */
    @Composable public fun Render(scope: FormScope)
}

/** Creates a dynamic element for a typed scalar form field. */
@ExperimentalFormXApi
public fun <T> fieldElement(
    key: FormKey<T>,
    content: @Composable FormFieldScope<T>.() -> Unit,
): DynamicFormElement = FieldDynamicFormElement(key, content)

/** Creates a dynamic element with application-owned rendering. */
@ExperimentalFormXApi
public fun customElement(
    id: Any,
    content: @Composable FormScope.() -> Unit,
): DynamicFormElement = CustomDynamicFormElement(id, content)

/**
 * Hosts runtime-configured elements while leaving layout to [container].
 *
 * This does not assume a column, list, card, or renderer registry. For example, a caller may put
 * [elements] in a `LazyColumn`, filter them from a business feature flag, or render them in a
 * custom design-system section.
 */
@Composable
@ExperimentalFormXApi
public fun DynamicForm(
    state: FormState,
    elements: List<DynamicFormElement>,
    components: FormComponents = LocalFormComponents.current,
    style: FormStyle = LocalFormStyle.current,
    container: @Composable FormScope.(@Composable () -> Unit) -> Unit,
) {
    ReactiveForm(state = state, components = components, style = style) {
        container {
            elements.forEach { element ->
                key(element.id) { element.Render(this@ReactiveForm) }
            }
        }
    }
}

@OptIn(ExperimentalFormXApi::class)
private class FieldDynamicFormElement<T>(
    private val key: FormKey<T>,
    private val content: @Composable FormFieldScope<T>.() -> Unit,
) : DynamicFormElement {
    override val id: Any = key

    @Composable
    override fun Render(scope: FormScope) {
        val field = scope.state.rememberFieldState(key)
        FormField(field, content = content)
    }
}

@OptIn(ExperimentalFormXApi::class)
private class CustomDynamicFormElement(
    override val id: Any,
    private val content: @Composable FormScope.() -> Unit,
) : DynamicFormElement {
    @Composable
    override fun Render(scope: FormScope) {
        scope.content()
    }
}
