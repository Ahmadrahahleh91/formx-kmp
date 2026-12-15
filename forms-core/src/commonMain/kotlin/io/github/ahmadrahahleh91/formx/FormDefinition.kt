package io.github.ahmadrahahleh91.formx

/** Immutable schema used to create a [FormState]. */
public class FormDefinition
internal constructor(
    internal val rootFields: Map<String, FieldDefinition<*>>,
    internal val rootGroups: Map<String, GroupDefinition>,
    internal val rootLists: Map<String, ListDefinition<*>>,
    internal val rootGroupLists: Map<String, GroupListDefinition>,
) {
    internal val fields: Map<String, FieldDefinition<*>> = buildMap {
        putAll(rootFields)
        rootGroups.values.forEach { group -> putAll(group.allFields) }
    }

    internal val groups: Map<String, GroupDefinition> = buildMap {
        rootGroups.values.forEach { group ->
            put(group.key.id, group)
            putAll(group.allGroups)
        }
    }

    internal val lists: Map<String, ListDefinition<*>> = buildMap {
        putAll(rootLists)
        rootGroups.values.forEach { group -> putAll(group.allLists) }
    }

    internal val groupLists: Map<String, GroupListDefinition> = buildMap {
        putAll(rootGroupLists)
        rootGroups.values.forEach { group -> putAll(group.allGroupLists) }
    }
}

/** Immutable configuration for one scalar field. */
public class FieldDefinition<T>
internal constructor(
    public val key: FormKey<T>,
    public val initialValue: T,
    public val metadata: FieldMetadata,
    internal val validators: List<Validator<T>>,
    internal val asyncValidators: List<AsyncValidator<T>>,
    internal val validationTriggers: Set<ValidationTrigger>,
)

/** Immutable configuration for a dynamic list of scalar values. */
public class ListDefinition<T>
internal constructor(
    public val key: ListKey<T>,
    public val initialItems: List<T>,
    public val metadata: ListMetadata,
    internal val validators: List<Validator<T>>,
    internal val listValidators: List<ListValidator<T>>,
    internal val asyncValidators: List<AsyncValidator<T>>,
    internal val validationTriggers: Set<ValidationTrigger>,
)

/** Immutable schema for each item of a dynamic list of logical groups. */
public class GroupListDefinition
internal constructor(
    public val key: GroupListKey,
    public val initialSize: Int,
    public val metadata: ListMetadata,
    internal val fields: Map<String, FieldDefinition<*>>,
    internal val groups: Map<String, GroupDefinition>,
    internal val lists: Map<String, ListDefinition<*>>,
    internal val groupLists: Map<String, GroupListDefinition>,
) {
    internal val allFields: Map<String, FieldDefinition<*>> = buildMap {
        putAll(fields)
        groups.values.forEach { group -> putAll(group.allFields) }
    }

    internal val allGroups: Map<String, GroupDefinition> = buildMap {
        groups.values.forEach { group ->
            put(group.key.id, group)
            putAll(group.allGroups)
        }
    }

    internal val allLists: Map<String, ListDefinition<*>> = buildMap {
        putAll(lists)
        groups.values.forEach { group -> putAll(group.allLists) }
    }

    internal val allGroupLists: Map<String, GroupListDefinition> = buildMap {
        putAll(groupLists)
        groups.values.forEach { group -> putAll(group.allGroupLists) }
    }
}

/** Immutable logical grouping of nested fields and groups. It has no UI behavior. */
public class GroupDefinition
internal constructor(
    public val key: GroupKey,
    public val metadata: GroupMetadata,
    internal val fields: Map<String, FieldDefinition<*>>,
    internal val groups: Map<String, GroupDefinition>,
    internal val lists: Map<String, ListDefinition<*>>,
    internal val groupLists: Map<String, GroupListDefinition>,
    internal val validators: List<GroupValidator>,
    internal val asyncValidators: List<AsyncGroupValidator>,
    internal val validationTriggers: Set<ValidationTrigger>,
) {
    internal val allFields: Map<String, FieldDefinition<*>> = buildMap {
        putAll(fields)
        groups.values.forEach { group -> putAll(group.allFields) }
    }

    internal val allGroups: Map<String, GroupDefinition> = buildMap {
        groups.values.forEach { group ->
            put(group.key.id, group)
            putAll(group.allGroups)
        }
    }

    internal val allLists: Map<String, ListDefinition<*>> = buildMap {
        putAll(lists)
        groups.values.forEach { group -> putAll(group.allLists) }
    }

    internal val allGroupLists: Map<String, GroupListDefinition> = buildMap {
        putAll(groupLists)
        groups.values.forEach { group -> putAll(group.allGroupLists) }
    }

    internal fun containsField(key: FormKey<*>): Boolean = allFields[key.id]?.key === key

    internal fun containsGroup(key: GroupKey): Boolean = allGroups[key.id]?.key === key

    internal fun containsList(key: ListKey<*>): Boolean = allLists[key.id]?.key === key

    internal fun containsGroupList(key: GroupListKey): Boolean = allGroupLists[key.id]?.key === key
}

/** Creates an immutable form definition with typed scalar fields and logical groups. */
public fun formDefinition(block: FormDefinitionBuilder.() -> Unit): FormDefinition =
    FormDefinitionBuilder().apply(block).build()

/** DSL receiver for a root [FormDefinition]. */
@FormDefinitionDsl
public class FormDefinitionBuilder
internal constructor(private val registeredIds: MutableSet<String> = linkedSetOf()) {
    private val fields: LinkedHashMap<String, FieldDefinition<*>> = linkedMapOf()
    private val groups: LinkedHashMap<String, GroupDefinition> = linkedMapOf()
    private val lists: LinkedHashMap<String, ListDefinition<*>> = linkedMapOf()
    private val groupLists: LinkedHashMap<String, GroupListDefinition> = linkedMapOf()

    /** Adds a typed scalar field to this definition. */
    public fun <T> field(
        key: FormKey<T>,
        initial: T,
        block: FieldDefinitionBuilder<T>.() -> Unit = {},
    ) {
        register(key.id)
        val builder = FieldDefinitionBuilder(key, initial).apply(block)
        fields[key.id] = builder.build()
    }

    /** Adds a logical group whose fields remain independently bindable. */
    public fun group(
        key: GroupKey,
        block: FormGroupDefinitionBuilder.() -> Unit,
    ) {
        register(key.id)
        val builder = FormGroupDefinitionBuilder(registeredIds).apply(block)
        groups[key.id] = builder.build(key)
    }

    /** Adds a dynamic list of typed scalar values. */
    public fun <T> list(
        key: ListKey<T>,
        initial: List<T> = emptyList(),
        block: ListDefinitionBuilder<T>.() -> Unit = {},
    ) {
        register(key.id)
        lists[key.id] = ListDefinitionBuilder(key, initial).apply(block).build()
    }

    /** Adds a dynamic list whose items are independently stateful groups of fields. */
    public fun groupList(
        key: GroupListKey,
        initialSize: Int = 0,
        block: GroupListDefinitionBuilder.() -> Unit,
    ) {
        register(key.id)
        groupLists[key.id] =
            GroupListDefinitionBuilder(key, initialSize, registeredIds).apply(block).build()
    }

    private fun register(id: String) {
        check(registeredIds.add(id)) { "Duplicate form node key '$id'." }
    }

    internal fun build(): FormDefinition =
        FormDefinition(
            rootFields = fields.toMap(),
            rootGroups = groups.toMap(),
            rootLists = lists.toMap(),
            rootGroupLists = groupLists.toMap(),
        )
}

/** DSL receiver for fields and nested groups inside a [GroupDefinition]. */
@FormDefinitionDsl
public class FormGroupDefinitionBuilder
internal constructor(private val registeredIds: MutableSet<String>) {
    private val fields: LinkedHashMap<String, FieldDefinition<*>> = linkedMapOf()
    private val groups: LinkedHashMap<String, GroupDefinition> = linkedMapOf()
    private val lists: LinkedHashMap<String, ListDefinition<*>> = linkedMapOf()
    private val groupLists: LinkedHashMap<String, GroupListDefinition> = linkedMapOf()
    private val validators: MutableList<GroupValidator> = mutableListOf()
    private val asyncValidators: MutableList<AsyncGroupValidator> = mutableListOf()
    private var validationTriggers: Set<ValidationTrigger> = setOf(ValidationTrigger.Change)
    private var metadata: GroupMetadata = GroupMetadata()

    /** Adds a typed scalar field to this group. */
    public fun <T> field(
        key: FormKey<T>,
        initial: T,
        block: FieldDefinitionBuilder<T>.() -> Unit = {},
    ) {
        register(key.id)
        val builder = FieldDefinitionBuilder(key, initial).apply(block)
        fields[key.id] = builder.build()
    }

    /** Adds a nested logical group. */
    public fun group(
        key: GroupKey,
        block: FormGroupDefinitionBuilder.() -> Unit,
    ) {
        register(key.id)
        val builder = FormGroupDefinitionBuilder(registeredIds).apply(block)
        groups[key.id] = builder.build(key)
    }

    /** Adds a dynamic list of typed scalar values to this group. */
    public fun <T> list(
        key: ListKey<T>,
        initial: List<T> = emptyList(),
        block: ListDefinitionBuilder<T>.() -> Unit = {},
    ) {
        register(key.id)
        lists[key.id] = ListDefinitionBuilder(key, initial).apply(block).build()
    }

    /** Adds a dynamic list of logical groups to this group. */
    public fun groupList(
        key: GroupListKey,
        initialSize: Int = 0,
        block: GroupListDefinitionBuilder.() -> Unit,
    ) {
        register(key.id)
        groupLists[key.id] =
            GroupListDefinitionBuilder(key, initialSize, registeredIds).apply(block).build()
    }

    /** Adds cross-field validation rules for this logical group. */
    public fun validators(vararg rules: GroupValidator) {
        validators += rules
    }

    /** Adds cancellable asynchronous cross-field rules for this logical group. */
    public fun asyncValidators(vararg rules: AsyncGroupValidator) {
        asyncValidators += rules
    }

    /** Replaces the triggers that evaluate this group's cross-field validators. */
    public fun validateOn(vararg triggers: ValidationTrigger) {
        require(triggers.isNotEmpty()) { "At least one validation trigger is required." }
        validationTriggers = triggers.toSet()
    }

    /** Sets presentation-neutral descriptive text for this group. */
    public fun metadata(value: GroupMetadata) {
        metadata = value
    }

    private fun register(id: String) {
        check(registeredIds.add(id)) { "Duplicate form node key '$id'." }
    }

    internal fun build(key: GroupKey): GroupDefinition =
        GroupDefinition(
            key = key,
            metadata = metadata,
            fields = fields.toMap(),
            groups = groups.toMap(),
            lists = lists.toMap(),
            groupLists = groupLists.toMap(),
            validators = validators.toList(),
            asyncValidators = asyncValidators.toList(),
            validationTriggers = validationTriggers,
        )
}

/** DSL receiver for validation configuration of one field. */
@FormDefinitionDsl
public class FieldDefinitionBuilder<T>
internal constructor(
    private val key: FormKey<T>,
    private val initialValue: T,
) {
    private val validators: MutableList<Validator<T>> = mutableListOf()
    private val asyncValidators: MutableList<AsyncValidator<T>> = mutableListOf()
    private var validationTriggers: Set<ValidationTrigger> = setOf(ValidationTrigger.Change)
    private var metadata: FieldMetadata = FieldMetadata()

    /** Sets presentation-neutral descriptive text for this field. */
    public fun metadata(value: FieldMetadata) {
        metadata = value
    }

    /** Adds validation rules in display/evaluation order. */
    public fun validators(vararg rules: Validator<in T>) {
        validators += rules
    }

    /** Adds cancellable asynchronous rules evaluated after synchronous validation. */
    public fun asyncValidators(vararg rules: AsyncValidator<T>) {
        asyncValidators += rules
    }

    /** Replaces the triggers that evaluate this field's validators. */
    public fun validateOn(vararg triggers: ValidationTrigger) {
        require(triggers.isNotEmpty()) { "At least one validation trigger is required." }
        validationTriggers = triggers.toSet()
    }

    internal fun build(): FieldDefinition<T> =
        FieldDefinition(
            key = key,
            initialValue = initialValue,
            metadata = metadata,
            validators = validators.toList(),
            asyncValidators = asyncValidators.toList(),
            validationTriggers = validationTriggers,
        )
}

/** DSL receiver for validation configuration of dynamic list items. */
@FormDefinitionDsl
public class ListDefinitionBuilder<T>
internal constructor(
    private val key: ListKey<T>,
    private val initialItems: List<T>,
) {
    private val validators: MutableList<Validator<T>> = mutableListOf()
    private val listValidators: MutableList<ListValidator<T>> = mutableListOf()
    private val asyncValidators: MutableList<AsyncValidator<T>> = mutableListOf()
    private var validationTriggers: Set<ValidationTrigger> = setOf(ValidationTrigger.Change)
    private var metadata: ListMetadata = ListMetadata()

    /** Sets presentation-neutral descriptive text for this dynamic scalar list. */
    public fun metadata(value: ListMetadata) {
        metadata = value
    }

    /** Adds rules evaluated independently for every item. */
    public fun validators(vararg rules: Validator<in T>) {
        validators += rules
    }

    /** Adds rules evaluated against the complete dynamic list rather than each individual item. */
    public fun listValidators(vararg rules: ListValidator<in T>) {
        listValidators += rules
    }

    /** Adds cancellable asynchronous rules evaluated for every list item. */
    public fun asyncValidators(vararg rules: AsyncValidator<T>) {
        asyncValidators += rules
    }

    /** Replaces the triggers that evaluate validators for every item. */
    public fun validateOn(vararg triggers: ValidationTrigger) {
        require(triggers.isNotEmpty()) { "At least one validation trigger is required." }
        validationTriggers = triggers.toSet()
    }

    internal fun build(): ListDefinition<T> =
        ListDefinition(
            key = key,
            initialItems = initialItems.toList(),
            metadata = metadata,
            validators = validators.toList(),
            listValidators = listValidators.toList(),
            asyncValidators = asyncValidators.toList(),
            validationTriggers = validationTriggers,
        )
}

/** DSL receiver for the field schema of every item in a group list. */
@FormDefinitionDsl
public class GroupListDefinitionBuilder
internal constructor(
    private val key: GroupListKey,
    private val initialSize: Int,
    private val registeredIds: MutableSet<String>,
) {
    private val fields: LinkedHashMap<String, FieldDefinition<*>> = linkedMapOf()
    private val groups: LinkedHashMap<String, GroupDefinition> = linkedMapOf()
    private val lists: LinkedHashMap<String, ListDefinition<*>> = linkedMapOf()
    private val groupLists: LinkedHashMap<String, GroupListDefinition> = linkedMapOf()
    private var metadata: ListMetadata = ListMetadata()

    init {
        require(initialSize >= 0) { "initialSize must not be negative." }
    }

    /** Adds a typed field to every group-list item. */
    public fun <T> field(
        key: FormKey<T>,
        initial: T,
        block: FieldDefinitionBuilder<T>.() -> Unit = {},
    ) {
        register(key.id)
        fields[key.id] = FieldDefinitionBuilder(key, initial).apply(block).build()
    }

    /** Adds a logical nested group to every group-list item. */
    public fun group(
        key: GroupKey,
        block: FormGroupDefinitionBuilder.() -> Unit,
    ) {
        register(key.id)
        groups[key.id] = FormGroupDefinitionBuilder(registeredIds).apply(block).build(key)
    }

    /** Adds a dynamic scalar list to every group-list item. */
    public fun <T> list(
        key: ListKey<T>,
        initial: List<T> = emptyList(),
        block: ListDefinitionBuilder<T>.() -> Unit = {},
    ) {
        register(key.id)
        lists[key.id] = ListDefinitionBuilder(key, initial).apply(block).build()
    }

    /** Adds a nested dynamic list of groups to every group-list item. */
    public fun groupList(
        key: GroupListKey,
        initialSize: Int = 0,
        block: GroupListDefinitionBuilder.() -> Unit,
    ) {
        register(key.id)
        groupLists[key.id] =
            GroupListDefinitionBuilder(key, initialSize, registeredIds).apply(block).build()
    }

    /** Sets presentation-neutral descriptive text for this dynamic group list. */
    public fun metadata(value: ListMetadata) {
        metadata = value
    }

    internal fun build(): GroupListDefinition =
        GroupListDefinition(
            key = key,
            initialSize = initialSize,
            metadata = metadata,
            fields = fields.toMap(),
            groups = groups.toMap(),
            lists = lists.toMap(),
            groupLists = groupLists.toMap(),
        )

    private fun register(id: String) {
        check(registeredIds.add(id)) { "Duplicate group-list item node key '$id'." }
    }
}

/** Marks receivers that belong to a form-definition DSL. */
@DslMarker public annotation class FormDefinitionDsl
