package io.github.ahmadrahahleh91.formx

/**
 * Identifies a field and carries its value type at the call site.
 *
 * Keys are identity tokens. Create one with [formKey], retain that instance, and use it for both
 * the definition and every lookup.
 */
public class FormKey<T> internal constructor(public val id: String) {
    init {
        require(id.isNotBlank()) { "A form key id cannot be blank." }
    }
}

/** Creates a typed [FormKey] for use in a [FormDefinition]. */
public fun <T> formKey(id: String): FormKey<T> = FormKey(id)

/** Identifies a logical nested group in a form definition. Keys use object identity. */
public class GroupKey internal constructor(public val id: String) {
    init {
        require(id.isNotBlank()) { "A group key id cannot be blank." }
    }
}

/** Creates a [GroupKey] for use in a [FormDefinition]. */
public fun groupKey(id: String): GroupKey = GroupKey(id)

/** Identifies a dynamic list whose items have type [T]. Keys use object identity. */
public class ListKey<T> internal constructor(public val id: String) {
    init {
        require(id.isNotBlank()) { "A list key id cannot be blank." }
    }
}

/** Creates a typed [ListKey] for use in a [FormDefinition]. */
public fun <T> listKey(id: String): ListKey<T> = ListKey(id)

/** Identifies a dynamic list whose items are logical groups of fields. Keys use object identity. */
public class GroupListKey internal constructor(public val id: String) {
    init {
        require(id.isNotBlank()) { "A group list key id cannot be blank." }
    }
}

/** Creates a [GroupListKey] for use in a [FormDefinition]. */
public fun groupListKey(id: String): GroupListKey = GroupListKey(id)
