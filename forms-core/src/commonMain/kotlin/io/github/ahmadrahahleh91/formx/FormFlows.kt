package io.github.ahmadrahahleh91.formx

import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate

/**
 * Emits the current value immediately and then subsequent value changes.
 *
 * This is an interoperability adapter for non-Compose consumers; it does not create a second source
 * of truth or replace the field-level Compose binding APIs.
 */
public fun <T> FieldState<T>.valueFlow(): Flow<T> = callbackFlow {
    val subscription = observe { trySend(value) }
    trySend(value)
    awaitClose(subscription::close)
}
    .conflate()

/** Emits the current validation state immediately and then subsequent validation changes. */
public fun FieldState<*>.validationFlow(): Flow<ValidationState> = callbackFlow {
    val subscription = observe { trySend(validation) }
    trySend(validation)
    awaitClose(subscription::close)
}
    .conflate()

/** Immutable aggregate status emitted by [FormState.statusFlow]. */
public data class FormStatus(
    public val isValid: Boolean,
    public val isPending: Boolean,
    public val isDirty: Boolean,
)

/** Emits aggregate form status immediately and after any registered form-node change. */
public fun FormState.statusFlow(): Flow<FormStatus> = callbackFlow {
    fun current(): FormStatus =
        FormStatus(isValid = isValid, isPending = isPending, isDirty = isDirty)
    val subscription = observe { trySend(current()) }
    trySend(current())
    awaitClose(subscription::close)
}
    .conflate()
