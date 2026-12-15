package io.github.ahmadrahahleh91.formx.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.ahmadrahahleh91.formx.FieldSnapshot
import io.github.ahmadrahahleh91.formx.FieldState
import io.github.ahmadrahahleh91.formx.FormDefinition
import io.github.ahmadrahahleh91.formx.FormKey
import io.github.ahmadrahahleh91.formx.FormSnapshot
import io.github.ahmadrahahleh91.formx.FormState
import io.github.ahmadrahahleh91.formx.FormSubscription
import io.github.ahmadrahahleh91.formx.GroupListItemId
import io.github.ahmadrahahleh91.formx.GroupListItemSnapshot
import io.github.ahmadrahahleh91.formx.GroupListKey
import io.github.ahmadrahahleh91.formx.GroupListSnapshot
import io.github.ahmadrahahleh91.formx.GroupListState
import io.github.ahmadrahahleh91.formx.ListItemId
import io.github.ahmadrahahleh91.formx.ListItemSnapshot
import io.github.ahmadrahahleh91.formx.ListItemState
import io.github.ahmadrahahleh91.formx.ListKey
import io.github.ahmadrahahleh91.formx.ListSnapshot
import io.github.ahmadrahahleh91.formx.ListState
import io.github.ahmadrahahleh91.formx.ValidationState

/** Creates a [FormState] that survives recomposition while [definition] is unchanged. */
@Composable
public fun rememberFormState(definition: FormDefinition): FormState =
    rememberFormStateWithScope(definition, rememberCoroutineScope())

/**
 * Returns a Compose-observable view of aggregate form status without observing individual values.
 */
@Composable
public fun FormState.rememberFormStatus(): ComposeFormStatus {
    val status = remember(this) { ComposeFormStatus(this) }
    DisposableEffect(status) {
        status.startObserving()
        onDispose(status::stopObserving)
    }
    return status
}

/**
 * Creates a [FormState] that survives Activity recreation when every field value is saveable.
 *
 * Configuration, validators, errors, pending work, and presentation lambdas are rebuilt from
 * [definition]. Use [FormValueSavers] for values that Compose cannot save by default.
 */
@Composable
public fun rememberSaveableFormState(
    definition: FormDefinition,
    valueSavers: FormValueSavers = FormValueSavers.Empty,
): FormState {
    val scope = rememberCoroutineScope()
    val form =
        rememberSaveable(definition, saver = formStateSaver(definition, valueSavers, scope)) {
            FormState(definition, scope)
        }
    DisposableEffect(form) {
        onDispose(form::close)
    }
    return form
}

/** A custom encoder/decoder for one field value type used by [rememberSaveableFormState]. */
public class FormValueSaver<T>
internal constructor(
    private val saveValue: (T) -> Any?,
    private val restoreValue: (Any?) -> T,
) {
    internal fun save(value: Any?): Any? {
        @Suppress("UNCHECKED_CAST")
        return saveValue(value as T)
    }

    internal fun restore(value: Any?): Any? = restoreValue(value)
}

/** Registry of custom field-value encoders used by a saveable form. */
public class FormValueSavers
internal constructor(private val values: Map<String, FormValueSaver<*>>) {
    internal fun save(key: String, value: Any?): Any? {
        val saver = values[key] ?: return value
        return saver.save(value)
    }

    internal fun restore(key: String, value: Any?): Any? {
        val saver = values[key] ?: return value
        return saver.restore(value)
    }

    public companion object {
        /** A registry that relies only on values Compose can save by default. */
        public val Empty: FormValueSavers = FormValueSavers(emptyMap())
    }
}

/** Creates a registry of custom value encoders keyed by typed form keys. */
public fun formValueSavers(block: FormValueSaversBuilder.() -> Unit): FormValueSavers =
    FormValueSaversBuilder().apply(block).build()

/** DSL receiver for [formValueSavers]. */
public class FormValueSaversBuilder internal constructor() {
    private val values: MutableMap<String, FormValueSaver<*>> = linkedMapOf()

    /** Registers a custom encoder/decoder for [key]. */
    public fun <T> value(
        key: FormKey<T>,
        save: (T) -> Any?,
        restore: (Any?) -> T,
    ) {
        check(values.put(key.id, FormValueSaver(save, restore)) == null) {
            "A value saver is already registered for '${key.id}'."
        }
    }

    /** Registers a custom encoder/decoder for values stored in [key]'s dynamic items. */
    public fun <T> value(
        key: ListKey<T>,
        save: (T) -> Any?,
        restore: (Any?) -> T,
    ) {
        check(values.put(key.id, FormValueSaver(save, restore)) == null) {
            "A value saver is already registered for '${key.id}'."
        }
    }

    internal fun build(): FormValueSavers = FormValueSavers(values.toMap())
}

@Composable
private fun rememberFormStateWithScope(
    definition: FormDefinition,
    scope: kotlinx.coroutines.CoroutineScope,
): FormState {
    val form = remember(definition, scope) { FormState(definition, scope) }
    DisposableEffect(form) {
        onDispose(form::close)
    }
    return form
}

private fun formStateSaver(
    definition: FormDefinition,
    valueSavers: FormValueSavers,
    scope: kotlinx.coroutines.CoroutineScope,
): Saver<FormState, List<Any?>> =
    Saver(
        save = { form ->
            val savedValues = encodeSnapshot(form.snapshot(), valueSavers)
            check(isSaveable(savedValues, ::canBeSaved)) {
                "FormX Compose snapshot contains a value that Android SavedState cannot save."
            }
            savedValues
        },
        restore = { saved ->
            decodeSnapshot(saved, valueSavers)?.let { snapshot ->
                FormState(definition, scope).also { it.restore(snapshot) }
            }
        },
    )

private fun encodeSnapshot(snapshot: FormSnapshot, savers: FormValueSavers): List<Any?> =
    buildList {
        add("composeFormsSnapshotV4")
        encodeFields(snapshot.fields, savers)
        encodeLists(snapshot.lists, savers)
        encodeGroupLists(snapshot.groupLists, savers)
    }

private fun MutableList<Any?>.encodeFields(
    fields: Map<String, FieldSnapshot>,
    savers: FormValueSavers,
) {
    add(fields.size)
    fields.forEach { (key, field) ->
        add(key)
        add(savers.save(key, field.value))
        add(field.isDirty)
        add(field.isTouched)
        add(field.isEnabled)
    }
}

private fun MutableList<Any?>.encodeLists(
    lists: Map<String, ListSnapshot>,
    savers: FormValueSavers,
) {
    add(lists.size)
    lists.forEach { (key, list) ->
        add(key)
        add(list.isDirty)
        add(list.items.size)
        list.items.forEach { item ->
            add(item.id.value)
            add(savers.save(key, item.value))
            add(item.isDirty)
            add(item.isTouched)
            add(item.isEnabled)
        }
    }
}

private fun MutableList<Any?>.encodeGroupLists(
    groupLists: Map<String, GroupListSnapshot>,
    savers: FormValueSavers,
) {
    add(groupLists.size)
    groupLists.forEach { (key, groupList) ->
        add(key)
        add(groupList.items.size)
        groupList.items.forEach { item ->
            add(item.id.value)
            encodeFields(item.fields, savers)
            encodeLists(item.lists, savers)
            encodeGroupLists(item.groupLists, savers)
        }
    }
}

private fun decodeSnapshot(
    saved: List<Any?>,
    savers: FormValueSavers,
): FormSnapshot? {
    val decoder = FlatSnapshotDecoder(saved, savers)
    return when (decoder.nextString()) {
        "composeFormsSnapshotV4" -> decoder.decode(hasListDirtyFlag = true)
        "composeFormsSnapshotV3" -> decoder.decode(hasListDirtyFlag = false)
        else -> null
    }
}

private class FlatSnapshotDecoder(
    private val values: List<Any?>,
    private val savers: FormValueSavers,
) {
    private var index: Int = 0

    fun nextString(): String? = if (index < values.size) values[index++] as? String else null

    fun decode(hasListDirtyFlag: Boolean): FormSnapshot? {
        val snapshot =
            FormSnapshot(
                fields = decodeFields() ?: return null,
                lists = decodeLists(hasListDirtyFlag) ?: return null,
                groupLists = decodeGroupLists(hasListDirtyFlag) ?: return null,
            )
        return snapshot.takeIf { index == values.size }
    }

    private fun decodeFields(): Map<String, FieldSnapshot>? = buildMap {
        repeat(nextCount() ?: return null) {
            val key = nextString() ?: return null
            if (index >= this@FlatSnapshotDecoder.values.size) return null
            val value = this@FlatSnapshotDecoder.values[index++]
            val isDirty = nextBoolean() ?: return null
            val isTouched = nextBoolean() ?: return null
            val isEnabled = nextBoolean() ?: return null
            put(key, FieldSnapshot(savers.restore(key, value), isDirty, isTouched, isEnabled))
        }
    }

    private fun decodeLists(hasListDirtyFlag: Boolean): Map<String, ListSnapshot>? = buildMap {
        repeat(nextCount() ?: return null) {
            val key = nextString() ?: return null
            val listIsDirty = if (hasListDirtyFlag) nextBoolean() ?: return null else false
            val items = buildList {
                repeat(nextCount() ?: return null) {
                    val id = nextString() ?: return null
                    if (index >= this@FlatSnapshotDecoder.values.size) return null
                    val value = this@FlatSnapshotDecoder.values[index++]
                    val isDirty = nextBoolean() ?: return null
                    val isTouched = nextBoolean() ?: return null
                    val isEnabled = nextBoolean() ?: return null
                    add(
                        ListItemSnapshot(
                            ListItemId(id),
                            savers.restore(key, value),
                            isDirty,
                            isTouched,
                            isEnabled,
                        )
                    )
                }
            }
            put(key, ListSnapshot(items, listIsDirty))
        }
    }

    private fun decodeGroupLists(hasListDirtyFlag: Boolean): Map<String, GroupListSnapshot>? =
        buildMap {
            repeat(nextCount() ?: return null) {
                val key = nextString() ?: return null
                val items = buildList {
                    repeat(nextCount() ?: return null) {
                        val id = nextString() ?: return null
                        add(
                            GroupListItemSnapshot(
                                id = GroupListItemId(id),
                                fields = decodeFields() ?: return null,
                                lists = decodeLists(hasListDirtyFlag) ?: return null,
                                groupLists = decodeGroupLists(hasListDirtyFlag) ?: return null,
                            )
                        )
                    }
                }
                put(key, GroupListSnapshot(items))
            }
        }

    private fun nextCount(): Int? =
        (if (index < values.size) values[index++] as? Int else null)?.takeIf { it >= 0 }

    private fun nextBoolean(): Boolean? =
        if (index < values.size) values[index++] as? Boolean else null
}

private fun isSaveable(value: Any?, canBeSaved: (Any) -> Boolean): Boolean =
    when (value) {
        null -> true
        is List<*> -> value.all { isSaveable(it, canBeSaved) }
        else -> canBeSaved(value)
    }

/**
 * Returns a Compose-observable binding for [FormKey].
 *
 * This is the preferred binding API for custom Compose controls. It observes one field only, so
 * updating another field does not invalidate readers of this binding.
 */
@Composable
public fun <T> FormState.rememberFieldState(key: FormKey<T>): ComposeFieldState<T> {
    return this[key].rememberFieldState()
}

/**
 * Returns a Compose-observable binding for any scalar field state, including a dynamic list item.
 *
 * It observes only this field, so callers can render repeated custom controls without subscribing
 * to the entire list.
 */
@Composable
public fun <T> FieldState<T>.rememberFieldState(): ComposeFieldState<T> {
    val composeField = remember(this) { ComposeFieldState(this) }
    DisposableEffect(composeField) {
        composeField.startObserving()
        onDispose(composeField::stopObserving)
    }
    return composeField
}

/** Returns a Compose-observable binding for a dynamic list. */
@Composable
public fun <T> FormState.rememberListState(key: ListKey<T>): ComposeListState<T> {
    val list = this[key]
    val composeList = remember(list) { ComposeListState(list) }
    DisposableEffect(composeList) {
        composeList.startObserving()
        onDispose(composeList::stopObserving)
    }
    return composeList
}

/** Returns a Compose-observable binding for a dynamic list of logical groups. */
@Composable
public fun FormState.rememberGroupListState(key: GroupListKey): ComposeGroupListState {
    val list = this[key]
    val composeList = remember(list) { ComposeGroupListState(list) }
    DisposableEffect(composeList) {
        composeList.startObserving()
        onDispose(composeList::stopObserving)
    }
    return composeList
}

/** Compose-observable facade over one core [FieldState]. */
@Stable
public class ComposeFieldState<T> internal constructor(private val delegate: FieldState<T>) :
    FieldState<T> by delegate {
    private var version: Int by mutableIntStateOf(0)
    private var subscription: FormSubscription? = null

    override val metadata: io.github.ahmadrahahleh91.formx.FieldMetadata
        get() = observeVersion { delegate.metadata }

    override val initialValue: T
        get() = observeVersion { delegate.initialValue }

    override val value: T
        get() = observeVersion { delegate.value }

    override val isDirty: Boolean
        get() = observeVersion { delegate.isDirty }

    override val isTouched: Boolean
        get() = observeVersion { delegate.isTouched }

    override val isEnabled: Boolean
        get() = observeVersion { delegate.isEnabled }

    override val validation: ValidationState
        get() = observeVersion { delegate.validation }

    internal fun startObserving() {
        if (subscription == null) {
            subscription = delegate.observe { version++ }
        }
    }

    internal fun stopObserving() {
        subscription?.close()
        subscription = null
    }

    private inline fun <R> observeVersion(read: () -> R): R {
        return version.let { read() }
    }
}

/** Compose-observable aggregate status for a [FormState]. */
@Stable
public class ComposeFormStatus internal constructor(private val delegate: FormState) {
    private var version: Int by mutableIntStateOf(0)
    private var subscription: FormSubscription? = null

    public val isValid: Boolean
        get() = observeVersion { delegate.isValid }

    public val isPending: Boolean
        get() = observeVersion { delegate.isPending }

    public val isDirty: Boolean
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

/** Compose-observable facade over one core [ListState]. */
@Stable
public class ComposeListState<T> internal constructor(private val delegate: ListState<T>) :
    ListState<T> by delegate {
    private var version: Int by mutableIntStateOf(0)
    private var subscription: FormSubscription? = null

    override val metadata: io.github.ahmadrahahleh91.formx.ListMetadata
        get() = observeVersion { delegate.metadata }

    override val items: List<ListItemState<T>>
        get() = observeVersion { delegate.items }

    override val isValid: Boolean
        get() = observeVersion { delegate.isValid }

    override val isDirty: Boolean
        get() = observeVersion { delegate.isDirty }

    override val isPending: Boolean
        get() = observeVersion { delegate.isPending }

    override val validation: ValidationState
        get() = observeVersion { delegate.validation }

    override fun add(value: T): ListItemState<T> =
        delegate.add(value).also { invalidateWhenNotObserving() }

    override fun remove(id: io.github.ahmadrahahleh91.formx.ListItemId): Boolean =
        delegate.remove(id).also { removed ->
            if (removed) invalidateWhenNotObserving()
        }

    override fun move(fromIndex: Int, toIndex: Int) {
        delegate.move(fromIndex, toIndex)
        invalidateWhenNotObserving()
    }

    override fun reset() {
        delegate.reset()
        invalidateWhenNotObserving()
    }

    internal fun startObserving() {
        if (subscription == null) subscription = delegate.observe { version++ }
    }

    internal fun stopObserving() {
        subscription?.close()
        subscription = null
    }

    private fun invalidateWhenNotObserving() {
        if (subscription == null) version++
    }

    private inline fun <R> observeVersion(read: () -> R): R = version.let { read() }
}

/** Compose-observable facade over a dynamic list of logical groups. */
@Stable
public class ComposeGroupListState internal constructor(private val delegate: GroupListState) :
    GroupListState by delegate {
    private var version: Int by mutableIntStateOf(0)
    private var subscription: FormSubscription? = null

    override val metadata: io.github.ahmadrahahleh91.formx.ListMetadata
        get() = observeVersion { delegate.metadata }

    override val items: List<io.github.ahmadrahahleh91.formx.GroupListItemState>
        get() = observeVersion { delegate.items }

    override val isValid: Boolean
        get() = observeVersion { delegate.isValid }

    override val isDirty: Boolean
        get() = observeVersion { delegate.isDirty }

    override val isPending: Boolean
        get() = observeVersion { delegate.isPending }

    override fun add(): io.github.ahmadrahahleh91.formx.GroupListItemState =
        delegate.add().also { invalidateWhenNotObserving() }

    override fun remove(id: GroupListItemId): Boolean =
        delegate.remove(id).also { removed ->
            if (removed) invalidateWhenNotObserving()
        }

    override fun move(fromIndex: Int, toIndex: Int) {
        delegate.move(fromIndex, toIndex)
        invalidateWhenNotObserving()
    }

    override fun reset() {
        delegate.reset()
        invalidateWhenNotObserving()
    }

    internal fun startObserving() {
        if (subscription == null) subscription = delegate.observe { version++ }
    }

    internal fun stopObserving() {
        subscription?.close()
        subscription = null
    }

    private fun invalidateWhenNotObserving() {
        if (subscription == null) version++
    }

    private inline fun <R> observeVersion(read: () -> R): R = version.let { read() }
}
