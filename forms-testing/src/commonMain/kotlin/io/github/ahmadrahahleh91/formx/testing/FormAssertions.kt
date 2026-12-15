package io.github.ahmadrahahleh91.formx.testing

import io.github.ahmadrahahleh91.formx.FieldState
import io.github.ahmadrahahleh91.formx.FormState
import io.github.ahmadrahahleh91.formx.GroupListState
import io.github.ahmadrahahleh91.formx.GroupState
import io.github.ahmadrahahleh91.formx.ListState

/** Fails unless every field validated by [FormState.validateForSubmit] is valid. */
public fun FormState.assertFormValid() {
    check(validateForSubmit().isValid) { "Expected the form to be valid." }
}

/** Fails unless the aggregate form state is currently invalid. */
public fun FormState.assertFormInvalid() {
    check(!isValid) { "Expected the form to be invalid." }
}

/** Fails unless the aggregate form state is currently validating asynchronously. */
public fun FormState.assertFormPending() {
    check(isPending) { "Expected the form to have pending validation." }
}

/** Fails unless this field has [expected] as its current value. */
public fun <T> FieldState<T>.assertValue(expected: T) {
    check(value == expected) { "Expected value <$expected>, but was <$value>." }
}

/** Fails unless this field contains a validation error with [code]. */
public fun FieldState<*>.assertHasError(code: String) {
    check(validation.errors.values.any { it.code == code }) {
        "Expected an error with code '$code', but was ${validation.errors.values.map { it.code }}."
    }
}

/** Fails unless this field is disabled. */
public fun FieldState<*>.assertDisabled() {
    check(!isEnabled) { "Expected field to be disabled." }
}

/** Fails unless this logical group contains a validation error with [code]. */
public fun GroupState.assertHasError(code: String) {
    check(validation.errors.values.any { it.code == code }) {
        "Expected group error '$code', but was ${validation.errors.values.map { it.code }}."
    }
}

/** Fails unless this list's values equal [expected] in the same order. */
public fun <T> ListState<T>.assertValues(expected: List<T>) {
    val actual = items.map { it.value }
    check(actual == expected) { "Expected list values <$expected>, but was <$actual>." }
}

/** Fails unless the group-list item count equals [expected]. */
public fun GroupListState.assertSize(expected: Int) {
    check(items.size == expected) { "Expected $expected group-list items, but was ${items.size}." }
}
