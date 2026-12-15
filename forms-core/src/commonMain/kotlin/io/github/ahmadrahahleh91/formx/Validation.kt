package io.github.ahmadrahahleh91.formx

import kotlinx.coroutines.delay

/** The point at which a validation rule is evaluated. */
public enum class ValidationTrigger {
    Change,
    Blur,
    Submit,
    Manual,
}

/** A machine-readable validation failure. UI layers own localization and presentation. */
public data class ValidationError(
    public val code: String,
    public val arguments: Map<String, Any?> = emptyMap(),
) {
    init {
        require(code.isNotBlank()) { "A validation error code cannot be blank." }
    }
}

/** A pure synchronous validation rule. Returning `null` indicates success. */
public fun interface Validator<in T> {
    public fun validate(value: T): ValidationError?
}

/** A synchronous rule evaluated against the complete value collection of one dynamic list. */
public fun interface ListValidator<in T> {
    public fun validate(values: List<T>): ValidationError?
}

/** Requires at least [minimum] values in a dynamic list. */
public fun <T> minItems(minimum: Int): ListValidator<T> {
    require(minimum >= 0) { "minimum must not be negative." }
    return ListValidator { values ->
        if (values.size < minimum) ValidationError("minItems", mapOf("minimum" to minimum))
        else null
    }
}

/** Allows at most [maximum] values in a dynamic list. */
public fun <T> maxItems(maximum: Int): ListValidator<T> {
    require(maximum >= 0) { "maximum must not be negative." }
    return ListValidator { values ->
        if (values.size > maximum) ValidationError("maxItems", mapOf("maximum" to maximum))
        else null
    }
}

/** Rejects a list when multiple values resolve to the same key. */
public fun <T, K> uniqueBy(selector: (T) -> K): ListValidator<T> = ListValidator { values ->
    if (values.map(selector).distinct().size != values.size) ValidationError("duplicateItem")
    else null
}

/** A cancellable asynchronous validation rule. Returning `null` indicates success. */
public fun interface AsyncValidator<T> {
    public suspend fun validate(value: T): ValidationError?
}

/** Delays [validator] while preserving the form's cancellation and latest-value-wins behavior. */
public fun <T> debounced(
    delayMillis: Long,
    validator: AsyncValidator<T>,
): AsyncValidator<T> {
    require(delayMillis >= 0) { "delayMillis must not be negative." }
    return AsyncValidator { value ->
        delay(delayMillis)
        validator.validate(value)
    }
}

/**
 * A synchronous validation rule evaluated against the values in one logical group.
 *
 * Group validators are intended for cross-field rules such as password confirmation or a date
 * range. They remain independent from any UI hierarchy.
 */
public fun interface GroupValidator {
    public fun validate(values: GroupValidationScope): ValidationError?
}

/** A cancellable asynchronous validation rule evaluated against one logical group. */
public fun interface AsyncGroupValidator {
    public suspend fun validate(values: GroupValidationScope): ValidationError?
}

/** Immutable value exposed to a group validator for one declared scalar field. */
public interface ValidationField<T> {
    /** Value captured when this validation pass began. */
    public val value: T
}

/** Immutable value collection exposed to a group validator for one declared scalar list. */
public interface ValidationList<T> {
    /** Enabled item values captured in display order when this validation pass began. */
    public val items: List<T>
}

/** Immutable structural view exposed to a group validator for a declared group list. */
public interface ValidationGroupList {
    /** Number of items captured when this validation pass began. */
    public val size: Int

    /** True when no items were present when this validation pass began. */
    public val isEmpty: Boolean
        get() = size == 0
}

/** Typed, immutable values captured for one group-validation pass. */
public interface GroupValidationScope {
    /** Returns a field that belongs to the group being validated. */
    public operator fun <T> get(key: FormKey<T>): ValidationField<T>

    /** Returns a dynamic scalar list that belongs to the group being validated. */
    public operator fun <T> get(key: ListKey<T>): ValidationList<T>

    /** Returns a dynamic group list that belongs to the group being validated. */
    public operator fun get(key: GroupListKey): ValidationGroupList
}

internal class CapturedGroupValidationScope(
    private val fields: Map<FormKey<*>, CapturedValidationField<*>>,
    private val lists: Map<ListKey<*>, CapturedValidationList<*>>,
    private val groupLists: Map<GroupListKey, CapturedValidationGroupList>,
) : GroupValidationScope {
    override fun <T> get(key: FormKey<T>): ValidationField<T> {
        val field = fields[key] ?: error("No field is captured for key '${key.id}'.")
        @Suppress("UNCHECKED_CAST")
        return field as CapturedValidationField<T>
    }

    override fun <T> get(key: ListKey<T>): ValidationList<T> {
        val list = lists[key] ?: error("No list is captured for key '${key.id}'.")
        @Suppress("UNCHECKED_CAST")
        return list as CapturedValidationList<T>
    }

    override fun get(key: GroupListKey): ValidationGroupList =
        groupLists[key] ?: error("No group list is captured for key '${key.id}'.")
}

internal data class CapturedValidationField<T>(override val value: T) : ValidationField<T>

internal data class CapturedValidationList<T>(override val items: List<T>) : ValidationList<T>

internal data class CapturedValidationGroupList(override val size: Int) : ValidationGroupList

/** The immutable validation view exposed by a field. */
public data class ValidationState(
    public val errors: Map<String, ValidationError> = emptyMap(),
    public val isPending: Boolean = false,
) {
    public val isValid: Boolean
        get() = errors.isEmpty() && !isPending
}

/** Fails when a nullable character sequence is empty or blank. */
public fun required(): Validator<CharSequence?> = Validator { value ->
    if (value.isNullOrBlank()) ValidationError(code = "required") else null
}

/** Fails when [CharSequence.length] is less than [minimum]. */
public fun minLength(minimum: Int): Validator<CharSequence?> {
    require(minimum >= 0) { "minimum must not be negative." }
    return Validator { value ->
        if (value != null && value.length < minimum) {
            ValidationError(code = "minLength", arguments = mapOf("minimum" to minimum))
        } else {
            null
        }
    }
}

/** Fails when [CharSequence.length] is greater than [maximum]. */
public fun maxLength(maximum: Int): Validator<CharSequence?> {
    require(maximum >= 0) { "maximum must not be negative." }
    return Validator { value ->
        if (value != null && value.length > maximum) {
            ValidationError(code = "maxLength", arguments = mapOf("maximum" to maximum))
        } else {
            null
        }
    }
}

/** Fails when a non-null comparable value is less than [minimum]. */
public fun <T : Comparable<T>> min(minimum: T): Validator<T?> = Validator { value ->
    if (value != null && value < minimum) {
        ValidationError(code = "min", arguments = mapOf("minimum" to minimum))
    } else {
        null
    }
}

/** Fails when a non-null comparable value is greater than [maximum]. */
public fun <T : Comparable<T>> max(maximum: T): Validator<T?> = Validator { value ->
    if (value != null && value > maximum) {
        ValidationError(code = "max", arguments = mapOf("maximum" to maximum))
    } else {
        null
    }
}

/** Fails when a non-empty character sequence does not match [expression]. */
public fun pattern(expression: Regex): Validator<CharSequence?> = Validator { value ->
    if (value.isNullOrEmpty() || expression.matches(value)) null
    else
        ValidationError(
            code = "pattern",
            arguments = mapOf("pattern" to expression.pattern),
        )
}

/** A deliberately small, presentation-independent email format check. */
public fun email(): Validator<CharSequence?> = Validator { value ->
    if (value.isNullOrEmpty() || EMAIL_PATTERN.matches(value)) null
    else ValidationError(code = "email")
}

private val EMAIL_PATTERN: Regex = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

/** Prevents application validation failures from leaving form transitions half-applied. */
internal inline fun validationErrorOrFailure(block: () -> ValidationError?): ValidationError? =
    try {
        block()
    } catch (_: Throwable) {
        ValidationError("validationFailed")
    }
