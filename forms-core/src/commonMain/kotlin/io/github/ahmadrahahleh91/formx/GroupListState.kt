package io.github.ahmadrahahleh91.formx

import kotlin.jvm.JvmInline
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Stable identity of a group item in a [GroupListState]. */
@JvmInline public value class GroupListItemId(public val value: String)

/** Mutable runtime state of a dynamic list whose items are logical groups. */
public interface GroupListState {
    /** Presentation-neutral descriptive text from the group-list definition. */
    public val metadata: ListMetadata

    /** Current group items in display order. */
    public val items: List<GroupListItemState>

    /** True when every field in every current item is valid. */
    public val isValid: Boolean

    /** True when items, their order, or their fields differ from the initial state. */
    public val isDirty: Boolean

    /** True while any item field has asynchronous validation in progress. */
    public val isPending: Boolean

    /** Adds one new item using the item schema's initial values. */
    public fun add(): GroupListItemState

    /** Removes [id], returning false when the item no longer exists. */
    public fun remove(id: GroupListItemId): Boolean

    /** Moves an item while preserving its [GroupListItemId]. */
    public fun move(fromIndex: Int, toIndex: Int)

    /** Restores the original item count, order, values, and interaction state. */
    public fun reset()

    /** Registers a lightweight change observer for platform integration layers. */
    public fun observe(observer: () -> Unit): FormSubscription
}

/** One independently stateful group item in a [GroupListState]. */
public interface GroupListItemState {
    /** Stable identity, suitable for `LazyColumn` keys. */
    public val id: GroupListItemId

    /** True when all fields in this item are valid. */
    public val isValid: Boolean

    /** True when at least one field in this item has changed. */
    public val isDirty: Boolean

    /** True while one of this item's fields is validating asynchronously. */
    public val isPending: Boolean

    /** Returns a typed field declared by the group-list item schema. */
    public operator fun <T> get(key: FormKey<T>): FieldState<T>

    /** Returns a logical nested group declared by the group-list item schema. */
    public operator fun get(key: GroupKey): GroupListItemGroupState

    /** Returns a scalar list declared by the group-list item schema. */
    public operator fun <T> get(key: ListKey<T>): ListState<T>

    /** Returns a nested dynamic group list declared by the group-list item schema. */
    public operator fun get(key: GroupListKey): GroupListState
}

/** Read-only aggregate state of a logical group nested inside a [GroupListItemState]. */
public interface GroupListItemGroupState {
    /** Presentation-neutral descriptive text from the nested group definition. */
    public val metadata: GroupMetadata

    /** Failures produced by this group's cross-field validators or server response mapping. */
    public val validation: ValidationState

    /** True when this group and all descendants are currently valid. */
    public val isValid: Boolean

    /** True when this group or a descendant has asynchronous work in progress. */
    public val isPending: Boolean

    /** True when a descendant value or structure differs from its initial state. */
    public val isDirty: Boolean

    /** Returns a typed descendant field declared below this group. */
    public operator fun <T> get(key: FormKey<T>): FieldState<T>

    /** Returns a descendant scalar list declared below this group. */
    public operator fun <T> get(key: ListKey<T>): ListState<T>

    /** Returns a descendant group list declared below this group. */
    public operator fun get(key: GroupListKey): GroupListState

    /** Returns a nested group declared below this group. */
    public operator fun get(key: GroupKey): GroupListItemGroupState

    /** Evaluates this group's rules configured for [ValidationTrigger.Manual]. */
    public fun validate()

    /** Replaces server-originated errors without removing local validation failures. */
    public fun setServerErrors(vararg errors: ValidationError)

    /** Removes errors previously supplied through [setServerErrors]. */
    public fun clearServerErrors()

    /** Registers a lightweight aggregate observer for platform integration layers. */
    public fun observe(observer: () -> Unit): FormSubscription
}

internal class MutableGroupListState(
    private val definition: GroupListDefinition,
    private val scope: CoroutineScope,
    private val store: FormStore,
) : GroupListState {
    private val initialIds: List<GroupListItemId> = (0 until definition.initialSize).map(::itemId)
    private var nextItemNumber: Long = definition.initialSize.toLong()
    private val observers: MutableSet<() -> Unit> = linkedSetOf()
    private val itemSubscriptions: MutableMap<GroupListItemId, FormSubscription> = linkedMapOf()
    private val mutableItems: MutableList<MutableGroupListItemState> =
        definition.initialSize.let { size ->
            MutableList(size) { index ->
                MutableGroupListItemState(itemId(index), definition, scope, store)
            }
        }

    override val metadata: ListMetadata = definition.metadata

    init {
        mutableItems.forEach(::addItemObserver)
    }

    override val items: List<GroupListItemState>
        get() = mutableItems.toList()

    override val isValid: Boolean
        get() = mutableItems.all { it.isValid }

    override val isDirty: Boolean
        get() = mutableItems.map { it.id } != initialIds || mutableItems.any { it.isDirty }

    override val isPending: Boolean
        get() = mutableItems.any { it.isPending }

    override fun add(): GroupListItemState = store.dispatch(FormAction.GroupListItemAdded(this))

    internal fun reduceAdd(): GroupListItemState =
        MutableGroupListItemState(itemId(nextItemNumber++), definition, scope, store).also {
            mutableItems += it
            addItemObserver(it)
            notifyObservers()
        }

    override fun remove(id: GroupListItemId): Boolean =
        store.dispatch(FormAction.GroupListItemRemoved(this, id))

    internal fun reduceRemove(id: GroupListItemId): Boolean {
        val index = mutableItems.indexOfFirst { it.id == id }
        if (index < 0) return false
        mutableItems.removeAt(index).cancelValidation()
        itemSubscriptions.remove(id)?.close()
        notifyObservers()
        return true
    }

    override fun move(fromIndex: Int, toIndex: Int) {
        store.dispatch(FormAction.GroupListItemsMoved(this, fromIndex, toIndex))
    }

    internal fun reduceMove(fromIndex: Int, toIndex: Int) {
        require(fromIndex in mutableItems.indices) { "fromIndex $fromIndex is outside the list." }
        require(toIndex in mutableItems.indices) { "toIndex $toIndex is outside the list." }
        if (fromIndex != toIndex) {
            mutableItems.add(toIndex, mutableItems.removeAt(fromIndex))
            notifyObservers()
        }
    }

    override fun reset() {
        store.dispatch(FormAction.GroupListReset(this))
    }

    override fun observe(observer: () -> Unit): FormSubscription {
        observers += observer
        return FormSubscription { observers -= observer }
    }

    fun validateForSubmit() {
        mutableItems.forEach { it.validateForSubmit() }
    }

    fun validateManually() {
        mutableItems.forEach { it.validateManually() }
    }

    fun currentAsyncJobs(): List<Job> = mutableItems.flatMap { it.currentAsyncJobs() }

    fun submissionValues(includeDisabled: Boolean): List<Map<String, Any?>> = mutableItems.map {
        it.submissionValues(includeDisabled)
    }

    fun cancelValidation() {
        mutableItems.forEach { it.cancelValidation() }
    }

    fun snapshot(): GroupListSnapshot = GroupListSnapshot(mutableItems.map { it.snapshot() })

    fun restore(snapshot: GroupListSnapshot) {
        mutableItems.forEach { it.cancelValidation() }
        itemSubscriptions.values.forEach { it.close() }
        itemSubscriptions.clear()
        mutableItems.clear()
        snapshot.items.forEach { itemSnapshot ->
            MutableGroupListItemState(itemSnapshot.id, definition, scope, store).also {
                it.restore(itemSnapshot)
                mutableItems += it
                addItemObserver(it)
            }
        }
        nextItemNumber = snapshot.items.maxOfOrNull { itemNumber(it.id) }?.plus(1) ?: 0
        notifyObservers()
    }

    fun resetToInitial() {
        mutableItems.forEach { it.cancelValidation() }
        itemSubscriptions.values.forEach { it.close() }
        itemSubscriptions.clear()
        mutableItems.clear()
        initialIds.forEach { id ->
            MutableGroupListItemState(id, definition, scope, store).also {
                mutableItems += it
                addItemObserver(it)
            }
        }
        nextItemNumber = definition.initialSize.toLong()
        notifyObservers()
    }

    internal fun reduceReset() = resetToInitial()

    private fun itemId(number: Int): GroupListItemId = itemId(number.toLong())

    private fun itemId(number: Long): GroupListItemId =
        GroupListItemId("${definition.key.id}:$number")

    private fun itemNumber(id: GroupListItemId): Long =
        id.value.substringAfterLast(':').toLongOrNull() ?: -1

    private fun addItemObserver(item: MutableGroupListItemState) {
        itemSubscriptions[item.id] = item.observe(::notifyObservers)
    }

    private fun notifyObservers() {
        observers.toList().forEach { observer -> runCatching(observer::invoke) }
    }
}

private interface GroupListItemNodeOwner {
    fun fieldById(id: String): FieldState<Any?>

    fun listById(id: String): ListState<Any?>

    fun groupListById(id: String): GroupListState

    fun groupById(id: String): GroupListItemGroupState
}

private class MutableGroupListItemState(
    override val id: GroupListItemId,
    private val definition: GroupListDefinition,
    private val scope: CoroutineScope,
    private val store: FormStore,
) : GroupListItemState, GroupListItemNodeOwner {
    private val fields: Map<String, MutableFieldState<*>> =
        definition.allFields.mapValues { (_, field) ->
            createFieldState(field)
        }
    private val lists: Map<String, MutableListState<*>> =
        definition.allLists.mapValues { (_, list) -> createListState(list) }
    private val groupLists: Map<String, MutableGroupListState> =
        definition.allGroupLists.mapValues { (_, list) ->
            MutableGroupListState(list, scope, store)
        }
    private val groups: Map<String, MutableGroupListItemGroupState> =
        definition.allGroups.mapValues { (_, group) ->
            MutableGroupListItemGroupState(group, this, scope)
        }

    init {
        groups.values.forEach { it.startObservingDescendants() }
        groups.values.forEach { it.validateInitial() }
    }

    override val isValid: Boolean
        get() =
            definition.fields.keys.all {
                !fields.getValue(it).isEnabled || fields.getValue(it).validation.isValid
            } &&
                definition.lists.keys.all { lists.getValue(it).isValid } &&
                definition.groupLists.keys.all { groupLists.getValue(it).isValid } &&
                definition.groups.values.all { groups.getValue(it.key.id).isValid }

    override val isDirty: Boolean
        get() =
            definition.fields.keys.any { fields.getValue(it).isDirty } ||
                definition.lists.keys.any { lists.getValue(it).isDirty } ||
                definition.groupLists.keys.any { groupLists.getValue(it).isDirty } ||
                definition.groups.values.any { groups.getValue(it.key.id).isDirty }

    override val isPending: Boolean
        get() =
            definition.fields.keys.any {
                fields.getValue(it).isEnabled && fields.getValue(it).validation.isPending
            } ||
                definition.lists.keys.any { lists.getValue(it).isPending } ||
                definition.groupLists.keys.any { groupLists.getValue(it).isPending } ||
                definition.groups.values.any { groups.getValue(it.key.id).isPending }

    override fun <T> get(key: FormKey<T>): FieldState<T> {
        require(definition.allFields[key.id]?.key === key) {
            "Field key '${key.id}' belongs to a different group-list definition or has a different value type."
        }
        val field =
            fields[key.id]
                ?: error("No field is registered for key '${key.id}' in group-list item '$id'.")
        @Suppress("UNCHECKED_CAST")
        return field as FieldState<T>
    }

    override fun get(key: GroupKey): GroupListItemGroupState {
        require(definition.allGroups[key.id]?.key === key) {
            "Group key '${key.id}' belongs to a different group-list definition."
        }
        return groups[key.id]
            ?: error("No group is registered for key '${key.id}' in group-list item '$id'.")
    }

    override fun <T> get(key: ListKey<T>): ListState<T> {
        require(definition.allLists[key.id]?.key === key) {
            "List key '${key.id}' belongs to a different group-list definition or has a different item type."
        }
        val list =
            lists[key.id]
                ?: error("No list is registered for key '${key.id}' in group-list item '$id'.")
        @Suppress("UNCHECKED_CAST")
        return list as ListState<T>
    }

    override fun get(key: GroupListKey): GroupListState {
        require(definition.allGroupLists[key.id]?.key === key) {
            "Group-list key '${key.id}' belongs to a different group-list definition."
        }
        return groupLists[key.id]
            ?: error("No group list is registered for key '${key.id}' in group-list item '$id'.")
    }

    fun validateForSubmit() {
        fields.values.forEach { it.validateForSubmit() }
        lists.values.forEach { it.validateForSubmit() }
        groupLists.values.forEach { it.validateForSubmit() }
        groups.values.forEach { it.validateForSubmit() }
    }

    fun validateManually() {
        fields.values.forEach { it.validateManually() }
        lists.values.forEach { it.validateManually() }
        groupLists.values.forEach { it.validateManually() }
        groups.values.forEach { it.validateManually() }
    }

    fun currentAsyncJobs(): List<Job> =
        fields.values.mapNotNull { it.currentAsyncJob() } +
            lists.values.flatMap { it.currentAsyncJobs() } +
            groupLists.values.flatMap { it.currentAsyncJobs() } +
            groups.values.mapNotNull { it.currentAsyncJob() }

    fun cancelValidation() {
        fields.values.forEach { it.cancelValidation() }
        lists.values.forEach { it.cancelValidation() }
        groupLists.values.forEach { it.cancelValidation() }
        groups.values.forEach { it.close() }
    }

    fun snapshot(): GroupListItemSnapshot =
        GroupListItemSnapshot(
            id = id,
            fields = fields.mapValues { (_, field) -> field.snapshot() },
            lists = lists.mapValues { (_, list) -> list.snapshot() },
            groupLists = groupLists.mapValues { (_, list) -> list.snapshot() },
        )

    fun restore(snapshot: GroupListItemSnapshot) {
        snapshot.fields.forEach { (key, fieldSnapshot) -> fields[key]?.restore(fieldSnapshot) }
        snapshot.lists.forEach { (key, listSnapshot) -> lists[key]?.restore(listSnapshot) }
        snapshot.groupLists.forEach { (key, listSnapshot) ->
            groupLists[key]?.restore(listSnapshot)
        }
        groups.values.forEach { it.resetValidation() }
    }

    fun submissionValues(includeDisabled: Boolean): Map<String, Any?> = buildMap {
        fields.forEach { (key, field) ->
            if (includeDisabled || field.isEnabled) put(key, field.value)
        }
        lists.forEach { (key, list) ->
            put(key, list.items.filter { includeDisabled || it.isEnabled }.map { it.value })
        }
        groupLists.forEach { (key, list) -> put(key, list.submissionValues(includeDisabled)) }
    }

    fun observe(observer: () -> Unit): FormSubscription {
        val subscriptions =
            definition.fields.keys.map { fields.getValue(it).observe(observer) } +
                definition.lists.keys.map { lists.getValue(it).observe(observer) } +
                definition.groupLists.keys.map { groupLists.getValue(it).observe(observer) } +
                definition.groups.keys.map { groups.getValue(it).observe(observer) }
        return FormSubscription { subscriptions.forEach { it.close() } }
    }

    @Suppress("UNCHECKED_CAST")
    override fun fieldById(id: String): FieldState<Any?> = fields.getValue(id) as FieldState<Any?>

    @Suppress("UNCHECKED_CAST")
    override fun listById(id: String): ListState<Any?> = lists.getValue(id) as ListState<Any?>

    override fun groupListById(id: String): GroupListState = groupLists.getValue(id)

    override fun groupById(id: String): GroupListItemGroupState = groups.getValue(id)

    private fun <T> createFieldState(field: FieldDefinition<T>): MutableFieldState<T> =
        MutableFieldState(field, scope, store)

    private fun <T> createListState(list: ListDefinition<T>): MutableListState<T> =
        MutableListState(list, scope, store)
}

private class MutableGroupListItemGroupState(
    private val definition: GroupDefinition,
    private val owner: GroupListItemNodeOwner,
    private val scope: CoroutineScope,
) : GroupListItemGroupState {
    private val observers: MutableSet<() -> Unit> = linkedSetOf()
    private var validationVersion: Long = 0
    private var asyncValidationJob: Job? = null
    private var localErrors: Map<String, ValidationError> = emptyMap()
    private var serverErrors: Map<String, ValidationError> = emptyMap()
    private var descendantSubscriptions: List<FormSubscription> = emptyList()

    fun startObservingDescendants() {
        check(descendantSubscriptions.isEmpty()) { "Descendant observation is already active." }
        descendantSubscriptions = buildList {
            definition.fields.keys.forEach { id ->
                add(owner.fieldById(id).observe(::onDescendantChanged))
            }
            definition.lists.keys.forEach { id ->
                add(owner.listById(id).observe(::onDescendantChanged))
            }
            definition.groupLists.keys.forEach { id ->
                add(owner.groupListById(id).observe(::onDescendantChanged))
            }
            definition.groups.values.forEach { group ->
                add(owner.groupById(group.key.id).observe(::onDescendantChanged))
            }
        }
    }

    override val metadata: GroupMetadata
        get() = definition.metadata

    override var validation: ValidationState = ValidationState()
        private set

    override val isValid: Boolean
        get() =
            definition.fields.keys.all {
                !owner.fieldById(it).isEnabled || owner.fieldById(it).validation.isValid
            } &&
                definition.lists.keys.all { owner.listById(it).isValid } &&
                definition.groupLists.keys.all { owner.groupListById(it).isValid } &&
                definition.groups.values.all { owner.groupById(it.key.id).isValid } &&
                validation.isValid

    override val isPending: Boolean
        get() =
            validation.isPending ||
                definition.fields.keys.any {
                    owner.fieldById(it).isEnabled && owner.fieldById(it).validation.isPending
                } ||
                definition.lists.keys.any { owner.listById(it).isPending } ||
                definition.groupLists.keys.any { owner.groupListById(it).isPending } ||
                definition.groups.values.any { owner.groupById(it.key.id).isPending }

    override val isDirty: Boolean
        get() =
            definition.fields.keys.any { owner.fieldById(it).isDirty } ||
                definition.lists.keys.any { owner.listById(it).isDirty } ||
                definition.groupLists.keys.any { owner.groupListById(it).isDirty } ||
                definition.groups.values.any { owner.groupById(it.key.id).isDirty }

    override fun <T> get(key: FormKey<T>): FieldState<T> {
        require(definition.containsField(key)) {
            "Field '${key.id}' is not part of nested group '${definition.key.id}'."
        }
        @Suppress("UNCHECKED_CAST")
        return owner.fieldById(key.id) as FieldState<T>
    }

    override fun <T> get(key: ListKey<T>): ListState<T> {
        require(definition.containsList(key)) {
            "List '${key.id}' is not part of nested group '${definition.key.id}'."
        }
        @Suppress("UNCHECKED_CAST")
        return owner.listById(key.id) as ListState<T>
    }

    override fun get(key: GroupListKey): GroupListState {
        require(definition.containsGroupList(key)) {
            "Group list '${key.id}' is not part of nested group '${definition.key.id}'."
        }
        return owner.groupListById(key.id)
    }

    override fun get(key: GroupKey): GroupListItemGroupState {
        require(definition.containsGroup(key)) {
            "Group '${key.id}' is not nested in '${definition.key.id}'."
        }
        return owner.groupById(key.id)
    }

    override fun validate() {
        validate(ValidationTrigger.Manual)
    }

    override fun setServerErrors(vararg errors: ValidationError) {
        serverErrors =
            errors.mapIndexed { index, error -> "${error.code}#server$index" to error }.toMap()
        publishValidation(validation.isPending)
        notifyObservers()
    }

    override fun clearServerErrors() {
        if (serverErrors.isEmpty()) return
        serverErrors = emptyMap()
        publishValidation(validation.isPending)
        notifyObservers()
    }

    override fun observe(observer: () -> Unit): FormSubscription {
        observers += observer
        return FormSubscription { observers -= observer }
    }

    fun validateForSubmit() = validate(ValidationTrigger.Submit, force = true)

    fun validateInitial() {
        val syncErrors =
            definition.validators
                .mapIndexedNotNull { index, validator ->
                    validationErrorOrFailure { validator.validate(validationScope()) }
                        ?.let {
                            "${it.code}#$index" to it
                        }
                }
                .toMap()
        localErrors = syncErrors
        publishValidation(isPending = false)
    }

    fun validateManually() = validate(ValidationTrigger.Manual)

    fun currentAsyncJob(): Job? = asyncValidationJob

    fun resetValidation() {
        validationVersion += 1
        asyncValidationJob?.cancel()
        localErrors = emptyMap()
        serverErrors = emptyMap()
        publishValidation(isPending = false)
        notifyObservers()
    }

    fun close() {
        asyncValidationJob?.cancel()
        descendantSubscriptions.forEach { it.close() }
        observers.clear()
    }

    private fun onDescendantChanged() {
        if (ValidationTrigger.Change in definition.validationTriggers) {
            validate(ValidationTrigger.Change)
        } else if (
            ValidationTrigger.Blur in definition.validationTriggers &&
                definition.allFields.keys.any { owner.fieldById(it).isTouched }
        ) {
            validate(ValidationTrigger.Blur)
        } else {
            invalidateValidation()
            notifyObservers()
        }
    }

    private fun validate(trigger: ValidationTrigger, force: Boolean = false) {
        if (!force && trigger !in definition.validationTriggers) return
        validationVersion += 1
        asyncValidationJob?.cancel()
        // Share one immutable snapshot between synchronous and asynchronous group validators.
        val capturedScope = validationScope()
        val syncErrors =
            definition.validators
                .mapIndexedNotNull { index, validator ->
                    validationErrorOrFailure { validator.validate(capturedScope) }
                        ?.let {
                            "${it.code}#$index" to it
                        }
                }
                .toMap()
        localErrors = syncErrors
        if (definition.asyncValidators.isEmpty()) {
            publishValidation(isPending = false)
            notifyObservers()
            return
        }

        val currentVersion = validationVersion
        publishValidation(isPending = true)
        notifyObservers()
        asyncValidationJob = scope.launch {
            val asyncErrors =
                definition.asyncValidators
                    .mapIndexedNotNull { index, validator ->
                        try {
                            validator.validate(capturedScope)?.let {
                                "${it.code}#async$index" to it
                            }
                        } catch (error: kotlinx.coroutines.CancellationException) {
                            throw error
                        } catch (_: Throwable) {
                            "asyncValidationFailed#async$index" to
                                ValidationError("asyncValidationFailed")
                        }
                    }
                    .toMap()
            if (validationVersion == currentVersion) {
                localErrors = syncErrors + asyncErrors
                publishValidation(isPending = false)
                notifyObservers()
            }
        }
    }

    private fun publishValidation(isPending: Boolean) {
        validation = ValidationState(errors = localErrors + serverErrors, isPending = isPending)
    }

    private fun validationScope(): GroupValidationScope =
        CapturedGroupValidationScope(
            fields =
                definition.allFields.values.associate { field ->
                    field.key to CapturedValidationField(owner.fieldById(field.key.id).value)
                },
            lists =
                definition.allLists.values.associate { list ->
                    list.key to
                        CapturedValidationList(
                            owner
                                .listById(list.key.id)
                                .items
                                .filter { it.isEnabled }
                                .map { it.value }
                        )
                },
            groupLists =
                definition.allGroupLists.values.associate { list ->
                    list.key to
                        CapturedValidationGroupList(owner.groupListById(list.key.id).items.size)
                },
        )

    private fun invalidateValidation() {
        validationVersion += 1
        asyncValidationJob?.cancel()
        localErrors = emptyMap()
        publishValidation(isPending = false)
    }

    private fun notifyObservers() {
        observers.toList().forEach { observer -> runCatching(observer::invoke) }
    }
}
