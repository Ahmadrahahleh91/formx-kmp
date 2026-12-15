package io.github.ahmadrahahleh91.formx.testing

import io.github.ahmadrahahleh91.formx.AsyncGroupValidator
import io.github.ahmadrahahleh91.formx.AsyncValidator
import io.github.ahmadrahahleh91.formx.GroupValidationScope
import io.github.ahmadrahahleh91.formx.ValidationError
import kotlinx.coroutines.CompletableDeferred

/**
 * A deterministic [AsyncValidator] for tests.
 *
 * Each call appends a [Request]. Tests can inspect its value and complete it with `null` or a
 * [ValidationError], without relying on delays or a fake network implementation.
 */
public class TestAsyncValidator<T> : AsyncValidator<T> {
    private val pending: MutableList<Request<T>> = mutableListOf()

    /** Requests in invocation order, including cancelled requests until removed explicitly. */
    public val requests: List<Request<T>>
        get() = pending.toList()

    override suspend fun validate(value: T): ValidationError? {
        val request = Request(value)
        pending += request
        return request.result.await()
    }

    /** Completes and removes the oldest pending request. */
    public fun completeNext(validationError: ValidationError? = null) {
        val request =
            pending.removeFirstOrNull()
                ?: throw IllegalStateException("No async validation request is pending.")
        request.result.complete(validationError)
    }

    /** One controllable validation invocation. */
    public class Request<T>
    internal constructor(
        /** Value supplied to the validator. */
        public val value: T
    ) {
        internal val result: CompletableDeferred<ValidationError?> = CompletableDeferred()

        /** Completes this request with success (`null`) or [error]. */
        public fun complete(error: ValidationError? = null) {
            result.complete(error)
        }
    }
}

/** Deterministic controllable async validator for cross-field/group validation tests. */
public class TestAsyncGroupValidator : AsyncGroupValidator {
    private val pending: MutableList<Request> = mutableListOf()

    /** Pending group-validation requests in invocation order. */
    public val requests: List<Request>
        get() = pending.toList()

    override suspend fun validate(values: GroupValidationScope): ValidationError? {
        val request = Request(values)
        pending += request
        return request.result.await()
    }

    /** Completes and removes the oldest pending request. */
    public fun completeNext(validationError: ValidationError? = null) {
        val request =
            pending.removeFirstOrNull()
                ?: throw IllegalStateException("No group validation request is pending.")
        request.result.complete(validationError)
    }

    /** One controllable group-validation invocation. */
    public class Request
    internal constructor(
        /** Read-only field/list access at the point the validation was started. */
        public val values: GroupValidationScope
    ) {
        internal val result: CompletableDeferred<ValidationError?> = CompletableDeferred()

        /** Completes this request with success (`null`) or [error]. */
        public fun complete(error: ValidationError? = null) {
            result.complete(error)
        }
    }
}
