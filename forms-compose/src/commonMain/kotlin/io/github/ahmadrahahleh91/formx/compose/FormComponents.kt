package io.github.ahmadrahahleh91.formx.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.ahmadrahahleh91.formx.FieldMetadata
import io.github.ahmadrahahleh91.formx.FieldState
import io.github.ahmadrahahleh91.formx.FormState
import io.github.ahmadrahahleh91.formx.GroupListItemGroupState
import io.github.ahmadrahahleh91.formx.GroupListItemState
import io.github.ahmadrahahleh91.formx.GroupMetadata
import io.github.ahmadrahahleh91.formx.GroupState
import io.github.ahmadrahahleh91.formx.ListMetadata
import io.github.ahmadrahahleh91.formx.ValidationError

/**
 * Presentation slots shared by a Compose subtree.
 *
 * These slots only arrange content and errors; they deliberately do not prescribe a design system.
 * A Material 3 or application-specific module can provide richer implementations.
 */
@Stable
public data class FormComponents(
    public val fieldContainer: @Composable (FormElementScope, @Composable () -> Unit) -> Unit =
        { _, content ->
            content()
        },
    public val groupContainer: @Composable (FormGroupScope, @Composable () -> Unit) -> Unit =
        { _, content ->
            content()
        },
    public val listContainer: @Composable (FormListScope<*>, @Composable () -> Unit) -> Unit =
        { _, content ->
            content()
        },
    public val groupListContainer:
        @Composable
        (FormGroupListScope, @Composable () -> Unit) -> Unit =
        { _, content ->
            content()
        },
    public val error: @Composable (FormErrorScope) -> Unit = {},
)

/** The default headless presentation slots. They add no visual design or error text. */
public val DefaultFormComponents: FormComponents = FormComponents()

/** Cross-cutting presentation defaults; form state itself is always passed explicitly. */
public val LocalFormComponents: ProvidableCompositionLocal<FormComponents> =
    staticCompositionLocalOf {
        DefaultFormComponents
    }

/**
 * Form-specific layout defaults, separate from the application's colors, typography, and shapes.
 */
@Immutable
public data class FormStyle(
    public val fieldSpacing: Dp = 0.dp,
    public val groupSpacing: Dp = 0.dp,
    public val groupPadding: Dp = 0.dp,
)

/** Cross-cutting layout defaults for form renderers that choose to consume them. */
public val LocalFormStyle: ProvidableCompositionLocal<FormStyle> = staticCompositionLocalOf {
    FormStyle()
}

/** Provides default form presentation slots for a subtree. */
@Composable
public fun ReactiveFormTheme(
    components: FormComponents,
    style: FormStyle = LocalFormStyle.current,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalFormComponents provides components,
        LocalFormStyle provides style,
        content = content,
    )
}

/** Provides form-level presentation slots while exposing the explicit [state] to [content]. */
@Composable
public fun ReactiveForm(
    state: io.github.ahmadrahahleh91.formx.FormState,
    components: FormComponents = LocalFormComponents.current,
    style: FormStyle = LocalFormStyle.current,
    content: @Composable FormScope.() -> Unit,
) {
    val navigator = androidx.compose.runtime.remember(state) { FormErrorNavigator() }
    ReactiveFormTheme(components, style) {
        CompositionLocalProvider(LocalFormErrorNavigator provides navigator) {
            FormScope(state, state.rememberFormStatus()).content()
        }
    }
}

/** Explicit form state exposed by [ReactiveForm]. */
@Stable
public class FormScope
internal constructor(
    public val state: FormState,
    public val status: ComposeFormStatus,
) {
    /** Current form-wide validation, including errors mapped from a submission response. */
    public val validation: io.github.ahmadrahahleh91.formx.ValidationState
        get() = status.isValid.let { state.validation }
}

/** Shared presentation data for a field or error container. */
@Immutable
public class FormElementScope
internal constructor(
    public val metadata: FieldMetadata,
    public val isDirty: Boolean,
    public val isTouched: Boolean,
    public val isEnabled: Boolean,
)

/** A typed field binding and its presentation-neutral metadata. */
@Stable
public class FormFieldScope<T> internal constructor(public val field: ComposeFieldState<T>) {
    public val metadata: FieldMetadata = (field as FieldState<T>).metadata
}

/** A logical group binding and its presentation-neutral metadata. */
@Stable
public class FormGroupScope internal constructor(public val group: FormGroupState) {
    public val metadata: GroupMetadata = group.metadata
}

/** A dynamic scalar-list binding. Item layout and controls remain application-owned. */
@Stable
public class FormListScope<T> internal constructor(public val list: ComposeListState<T>) {
    /** Presentation-neutral descriptive text from the scalar-list definition. */
    public val metadata: ListMetadata
        get() = list.metadata
}

/** A dynamic list of logical groups, including a composable binding helper for each item field. */
@Stable
public class FormGroupListScope internal constructor(public val list: ComposeGroupListState) {
    /** Presentation-neutral descriptive text from the group-list definition. */
    public val metadata: ListMetadata
        get() = list.metadata

    /** Current items in display order. */
    public val items: List<FormGroupListItemScope>
        get() = list.items.map(::FormGroupListItemScope)
}

/** One group-list item and composable helpers for its independently observable fields. */
@Stable
public class FormGroupListItemScope internal constructor(public val item: GroupListItemState) {
    /** Returns an independently Compose-observable field binding for this item. */
    @Composable
    public fun <T> rememberFieldState(
        key: io.github.ahmadrahahleh91.formx.FormKey<T>
    ): ComposeFieldState<T> {
        val field = item[key]
        val composeField = androidx.compose.runtime.remember(field) { ComposeFieldState(field) }
        androidx.compose.runtime.DisposableEffect(composeField) {
            composeField.startObserving()
            onDispose(composeField::stopObserving)
        }
        return composeField
    }

    /** Returns an independently Compose-observable nested group binding for this item. */
    @Composable
    public fun rememberGroupState(
        key: io.github.ahmadrahahleh91.formx.GroupKey
    ): ComposeGroupListItemGroupState {
        val group = item[key]
        val composeGroup =
            androidx.compose.runtime.remember(group) {
                ComposeGroupListItemGroupState(group)
            }
        androidx.compose.runtime.DisposableEffect(composeGroup) {
            composeGroup.startObserving()
            onDispose(composeGroup::stopObserving)
        }
        return composeGroup
    }

    /** Returns an independently Compose-observable scalar-list binding for this item. */
    @Composable
    public fun <T> rememberListState(
        key: io.github.ahmadrahahleh91.formx.ListKey<T>
    ): ComposeListState<T> {
        val list = item[key]
        val composeList = androidx.compose.runtime.remember(list) { ComposeListState(list) }
        androidx.compose.runtime.DisposableEffect(composeList) {
            composeList.startObserving()
            onDispose(composeList::stopObserving)
        }
        return composeList
    }

    /** Returns an independently Compose-observable nested group-list binding for this item. */
    @Composable
    public fun rememberGroupListState(
        key: io.github.ahmadrahahleh91.formx.GroupListKey
    ): ComposeGroupListState {
        val list = item[key]
        val composeList = androidx.compose.runtime.remember(list) { ComposeGroupListState(list) }
        androidx.compose.runtime.DisposableEffect(composeList) {
            composeList.startObserving()
            onDispose(composeList::stopObserving)
        }
        return composeList
    }
}

/** Structured validation data passed to an error slot. */
@Immutable
public class FormErrorScope
internal constructor(
    public val errors: List<ValidationError>,
    public val isPending: Boolean,
)

/**
 * Arranges one custom field using element, form, then subtree-level slots in that order.
 *
 * The caller owns the actual input composable so custom fields participate in normal form state
 * without the core engine knowing about their visuals.
 */
@Composable
public fun <T> FormField(
    field: ComposeFieldState<T>,
    components: FormComponents = LocalFormComponents.current,
    container: (@Composable (FormElementScope, @Composable () -> Unit) -> Unit)? = null,
    error: (@Composable (FormErrorScope) -> Unit)? = null,
    content: @Composable FormFieldScope<T>.() -> Unit,
) {
    val scope = FormFieldScope(field)
    val element =
        FormElementScope(
            metadata = (field as FieldState<T>).metadata,
            isDirty = field.isDirty,
            isTouched = field.isTouched,
            isEnabled = field.isEnabled,
        )
    val contentWithError: @Composable () -> Unit = {
        scope.content()
        if (
            field.isTouched && (field.validation.errors.isNotEmpty() || field.validation.isPending)
        ) {
            val errorScope =
                FormErrorScope(field.validation.errors.values.toList(), field.validation.isPending)
            (error ?: components.error).invoke(errorScope)
        }
    }
    val navigator = LocalFormErrorNavigator.current
    if (navigator == null) {
        (container ?: components.fieldContainer)(element, contentWithError)
    } else {
        Box(modifier = Modifier.formFieldErrorTarget(navigator, field)) {
            (container ?: components.fieldContainer)(element, contentWithError)
        }
    }
}

/** Arranges a logical group without prescribing a visual container such as a card or accordion. */
@Composable
public fun FormGroup(
    group: FormGroupState,
    components: FormComponents = LocalFormComponents.current,
    container: (@Composable (FormGroupScope, @Composable () -> Unit) -> Unit)? = null,
    error: (@Composable (FormErrorScope) -> Unit)? = null,
    content: @Composable FormGroupScope.() -> Unit,
) {
    val scope = FormGroupScope(group)
    (container ?: components.groupContainer)(scope) {
        scope.content()
        if (group.validation.errors.isNotEmpty() || group.validation.isPending) {
            (error ?: components.error).invoke(
                FormErrorScope(group.validation.errors.values.toList(), group.validation.isPending)
            )
        }
    }
}

/** Common Compose-observable contract for a root group or a group inside a group-list item. */
@Stable
public interface FormGroupState {
    public val metadata: GroupMetadata
    public val validation: io.github.ahmadrahahleh91.formx.ValidationState
    public val isValid: Boolean
    public val isPending: Boolean
    public val isDirty: Boolean
}

/**
 * Renders form-wide validation with the same error-slot precedence as the other headless nodes.
 *
 * Use this where the application wants submit or server failures to appear. Field and group errors
 * stay next to their respective inputs through [FormField] and [FormGroup].
 */
@Composable
public fun FormErrors(
    state: FormState,
    components: FormComponents = LocalFormComponents.current,
    error: (@Composable (FormErrorScope) -> Unit)? = null,
) {
    val formStatus = state.rememberFormStatus()
    // Reading aggregate status makes server-error replacements observable to this composable.
    val validation = formStatus.isValid.let { state.validation }
    val navigator = LocalFormErrorNavigator.current
    val hasError = validation.errors.isNotEmpty() || validation.isPending
    LaunchedEffect(state, formStatus.isValid, validation.errors, validation.isPending) {
        if ((hasError || !formStatus.isValid) && navigator != null)
            navigator.scrollToFirstError(state)
    }
    if (hasError) {
        val errorContent: @Composable () -> Unit = {
            (error ?: components.error).invoke(
                FormErrorScope(validation.errors.values.toList(), validation.isPending)
            )
        }
        if (navigator == null) errorContent()
        else Box(Modifier.formErrorTarget(navigator)) { errorContent() }
    }
}

/** Arranges a scalar list while preserving control of each item's UI with the application. */
@Composable
public fun <T> FormList(
    list: ComposeListState<T>,
    components: FormComponents = LocalFormComponents.current,
    container: (@Composable (FormListScope<T>, @Composable () -> Unit) -> Unit)? = null,
    content: @Composable FormListScope<T>.() -> Unit,
) {
    val scope = FormListScope(list)
    (container ?: components.listContainer)(scope) { scope.content() }
}

/** Arranges a dynamic list of logical groups without imposing a layout or item component. */
@Composable
public fun FormGroupList(
    list: ComposeGroupListState,
    components: FormComponents = LocalFormComponents.current,
    container: (@Composable (FormGroupListScope, @Composable () -> Unit) -> Unit)? = null,
    content: @Composable FormGroupListScope.() -> Unit,
) {
    val scope = FormGroupListScope(list)
    (container ?: components.groupListContainer)(scope) { scope.content() }
}

/** Returns a Compose-observable binding for a logical group. */
@Composable
public fun io.github.ahmadrahahleh91.formx.FormState.rememberGroupState(
    key: io.github.ahmadrahahleh91.formx.GroupKey
): ComposeGroupState {
    val group = this[key]
    val composeGroup = androidx.compose.runtime.remember(group) { ComposeGroupState(group) }
    androidx.compose.runtime.DisposableEffect(composeGroup) {
        composeGroup.startObserving()
        onDispose(composeGroup::stopObserving)
    }
    return composeGroup
}

/** Compose-observable facade over one core [GroupState]. */
@Stable
public class ComposeGroupState internal constructor(private val delegate: GroupState) :
    FormGroupState {
    private var version: Int by androidx.compose.runtime.mutableIntStateOf(0)
    private var subscription: io.github.ahmadrahahleh91.formx.FormSubscription? = null

    override val metadata: GroupMetadata
        get() = observeVersion { delegate.metadata }

    override val validation: io.github.ahmadrahahleh91.formx.ValidationState
        get() = observeVersion { delegate.validation }

    override val isValid: Boolean
        get() = observeVersion { delegate.isValid }

    override val isPending: Boolean
        get() = observeVersion { delegate.isPending }

    override val isDirty: Boolean
        get() = observeVersion { delegate.isDirty }

    internal fun startObserving() {
        if (subscription == null) subscription = delegate.observe { version++ }
    }

    internal fun stopObserving() {
        subscription?.close()
        subscription = null
    }

    private inline fun <R> observeVersion(read: () -> R): R = version.let { read() }
}

/** Compose-observable facade over a [GroupListItemGroupState]. */
@Stable
public class ComposeGroupListItemGroupState
internal constructor(private val delegate: GroupListItemGroupState) : FormGroupState {
    private var version: Int by androidx.compose.runtime.mutableIntStateOf(0)
    private var subscription: io.github.ahmadrahahleh91.formx.FormSubscription? = null

    override val metadata: GroupMetadata
        get() = observeVersion { delegate.metadata }

    override val validation: io.github.ahmadrahahleh91.formx.ValidationState
        get() = observeVersion { delegate.validation }

    override val isValid: Boolean
        get() = observeVersion { delegate.isValid }

    override val isPending: Boolean
        get() = observeVersion { delegate.isPending }

    override val isDirty: Boolean
        get() = observeVersion { delegate.isDirty }

    /**
     * Evaluates this nested group's rules configured for
     * [io.github.ahmadrahahleh91.formx.ValidationTrigger.Manual].
     */
    public fun validate() {
        delegate.validate()
    }

    /** Replaces server-originated errors for this nested group. */
    public fun setServerErrors(vararg errors: io.github.ahmadrahahleh91.formx.ValidationError) {
        delegate.setServerErrors(*errors)
    }

    /** Removes server-originated errors for this nested group. */
    public fun clearServerErrors() {
        delegate.clearServerErrors()
    }

    internal fun startObserving() {
        if (subscription == null) subscription = delegate.observe { version++ }
    }

    internal fun stopObserving() {
        subscription?.close()
        subscription = null
    }

    private inline fun <R> observeVersion(read: () -> R): R = version.let { read() }
}
