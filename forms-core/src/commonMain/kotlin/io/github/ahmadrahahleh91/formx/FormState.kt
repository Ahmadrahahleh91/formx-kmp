package io.github.ahmadrahahleh91.formx

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch

/**
 * Mutable runtime state created from a [FormDefinition].
 *
 * The type is independent from Compose and can be tested on the JVM. Compose observation and
 * save/restore are supplied by the `formx-compose` artifact.
 */
public class FormState(
    public val definition: FormDefinition,
    scope: CoroutineScope = CoroutineScope(Dispatchers.Default),
) : AutoCloseable {
    private val formJob: Job = SupervisorJob(scope.coroutineContext[Job])
    private val validationScope: CoroutineScope = CoroutineScope(scope.coroutineContext + formJob)
    private val store: FormStore = FormStore()
    private val fields: Map<String, MutableFieldState<*>> =
        definition.fields.mapValues { (_, definition) ->
            createFieldState(definition)
        }
    private val lists: Map<String, MutableListState<*>> =
        definition.lists.mapValues { (_, definition) ->
            createListState(definition)
        }
    private val groupLists: Map<String, MutableGroupListState> =
        definition.groupLists.mapValues { (_, definition) ->
            MutableGroupListState(definition, validationScope, store)
        }
    private val groups: Map<String, GroupState> =
        definition.groups.mapValues { (_, definition) ->
            GroupState(form = this, definition = definition, scope = validationScope)
        }
    private val groupSubscriptions: List<FormSubscription> =
        groups.values.flatMap { it.observeDescendants() }
    private val observers: MutableSet<() -> Unit> = linkedSetOf()
    private var serverErrors: Map<String, ValidationError> = emptyMap()

    init {
        fields.values.forEach { it.validateInitial() }
        lists.values.forEach { it.validateInitial() }
        groups.values.forEach { it.validateInitial() }
    }

    /**
     * Form-wide errors supplied by the application, commonly from a submit response.
     *
     * They are intentionally separate from field and group rules: the core does not know how a
     * backend represents an error response. Call [setServerErrors] after mapping that response,
     * then clear or replace the errors when the application considers them resolved.
     */
    public var validation: ValidationState = ValidationState()
        private set

    /** True when every registered node is currently valid. */
    public val isValid: Boolean
        get() =
            validation.isValid &&
                definition.rootFields.keys.all {
                    !fields.getValue(it).isEnabled || fields.getValue(it).validation.isValid
                } &&
                definition.rootLists.keys.all { lists.getValue(it).isValid } &&
                definition.rootGroupLists.keys.all { groupLists.getValue(it).isValid } &&
                definition.rootGroups.keys.all { groups.getValue(it).isValid }

    /** True while any scalar or group validator has asynchronous work in progress. */
    public val isPending: Boolean
        get() =
            definition.rootFields.keys.any {
                fields.getValue(it).isEnabled && fields.getValue(it).validation.isPending
            } ||
                definition.rootLists.keys.any { lists.getValue(it).isPending } ||
                definition.rootGroupLists.keys.any { groupLists.getValue(it).isPending } ||
                definition.rootGroups.keys.any { groups.getValue(it).isPending }

    /** True when any registered node differs from its initial value or structure. */
    public val isDirty: Boolean
        get() =
            definition.rootFields.keys.any { fields.getValue(it).isDirty } ||
                definition.rootLists.keys.any { lists.getValue(it).isDirty } ||
                definition.rootGroupLists.keys.any { groupLists.getValue(it).isDirty } ||
                definition.rootGroups.keys.any { groups.getValue(it).isDirty }

    /** Returns a typed mutable field facade for [key]. */
    public operator fun <T> get(key: FormKey<T>): FieldState<T> {
        val field = fields[key.id] ?: error("No field is registered for key '${key.id}'.")
        require(definition.fields.getValue(key.id).key === key) {
            "Field key '${key.id}' belongs to a different definition or has a different value type."
        }
        @Suppress("UNCHECKED_CAST")
        return field as MutableFieldState<T>
    }

    /** Returns the state view for a declared logical group. */
    public operator fun get(key: GroupKey): GroupState {
        require(definition.groups[key.id]?.key === key) {
            "Group key '${key.id}' belongs to a different definition."
        }
        return groups.getValue(key.id)
    }

    /** Returns the mutable state of a declared dynamic list. */
    public operator fun <T> get(key: ListKey<T>): ListState<T> {
        val list = lists[key.id] ?: error("No list is registered for key '${key.id}'.")
        require(definition.lists.getValue(key.id).key === key) {
            "List key '${key.id}' belongs to a different definition or has a different item type."
        }
        @Suppress("UNCHECKED_CAST")
        return list as ListState<T>
    }

    /** Returns the mutable state of a declared dynamic list of groups. */
    public operator fun get(key: GroupListKey): GroupListState {
        require(definition.groupLists[key.id]?.key === key) {
            "Group-list key '${key.id}' belongs to a different definition."
        }
        return groupLists.getValue(key.id)
    }

    /** Resets every field to its definition's initial value and pristine interaction state. */
    public fun reset() {
        fields.values.forEach { it.resetToInitial() }
        lists.values.forEach { it.reset() }
        groupLists.values.forEach { it.reset() }
        groups.values.forEach { it.resetValidation() }
        clearServerErrors()
    }

    /** Evaluates all fields for [ValidationTrigger.Submit] and marks them touched. */
    public fun validateForSubmit(): FormValidationResult {
        fields.values.forEach { it.validateForSubmit() }
        lists.values.forEach { it.validateForSubmit() }
        groupLists.values.forEach { it.validateForSubmit() }
        groups.values.forEach { it.validateForSubmit() }
        return FormValidationResult(isValid = isValid)
    }

    /**
     * Marks submit-visible nodes touched, starts their submit validation, and waits for current
     * asynchronous validation to settle.
     *
     * This remains validation only: applications retain ownership of networking, persistence, and
     * navigation after inspecting the returned result.
     */
    public suspend fun validateForSubmitAndAwait(): FormValidationResult {
        validateForSubmit()
        return awaitValidation()
    }

    /**
     * Evaluates every node configured for [ValidationTrigger.Manual] without changing touched
     * state.
     */
    public fun validate(): FormValidationResult {
        fields.values.forEach { it.validateManually() }
        lists.values.forEach { it.validateManually() }
        groupLists.values.forEach { it.validateManually() }
        groups.values.forEach { it.validateManually() }
        return FormValidationResult(isValid = isValid)
    }

    /**
     * Returns values intended for submission, omitting disabled fields and disabled list items.
     *
     * Scalar fields are keyed by their [FormKey.id]. Scalar lists are represented as `List` and
     * group lists as a `List` of field-id maps. Use [rawValues] when disabled values are needed.
     */
    public fun values(): Map<String, Any?> = captureValues(includeDisabled = false)

    /** Returns every current value, including disabled fields and disabled list items. */
    public fun rawValues(): Map<String, Any?> = captureValues(includeDisabled = true)

    /**
     * Observes aggregate form changes for non-Compose integrations.
     *
     * Compose callers should prefer a field/list/group binding when possible; use this only for UI
     * that deliberately reads aggregate form status.
     */
    public fun observe(observer: () -> Unit): FormSubscription {
        observers += observer
        val subscriptions = buildList {
            definition.rootFields.keys.forEach { id -> add(fields.getValue(id).observe(observer)) }
            definition.rootLists.keys.forEach { id -> add(lists.getValue(id).observe(observer)) }
            definition.rootGroupLists.keys.forEach { id ->
                add(groupLists.getValue(id).observe(observer))
            }
            definition.rootGroups.values.forEach { group ->
                add(groups.getValue(group.key.id).observe(observer))
            }
        }
        return FormSubscription {
            observers -= observer
            subscriptions.forEach { it.close() }
        }
    }

    /** Replaces form-wide errors supplied by a server without changing local validation errors. */
    public fun setServerErrors(vararg errors: ValidationError) {
        serverErrors = errors.associateByIndexedKey("server")
        validation = ValidationState(errors = serverErrors)
        notifyObservers()
    }

    /** Removes form-wide errors previously supplied through [setServerErrors]. */
    public fun clearServerErrors() {
        if (serverErrors.isEmpty()) return
        serverErrors = emptyMap()
        validation = ValidationState()
        notifyObservers()
    }

    /** Waits until asynchronous validation started by current operations has settled. */
    public suspend fun awaitValidation(): FormValidationResult {
        while (true) {
            (fields.values.mapNotNull { it.currentAsyncJob() } +
                    lists.values.flatMap { it.currentAsyncJobs() } +
                    groupLists.values.flatMap { it.currentAsyncJobs() } +
                    groups.values.mapNotNull { it.currentAsyncJob() })
                .joinAll()
            if (!isPending) return FormValidationResult(isValid = isValid)
        }
    }

    /** Captures scalar values and interaction state without serializing form configuration. */
    public fun snapshot(): FormSnapshot =
        FormSnapshot(
            fields = fields.mapValues { (_, field) -> field.snapshot() },
            lists = lists.mapValues { (_, list) -> list.snapshot() },
            groupLists = groupLists.mapValues { (_, list) -> list.snapshot() },
        )

    /**
     * Restores a compatible [snapshot]. Unknown keys are ignored; fields absent from the snapshot
     * retain their definition's initial state. Validation errors and pending work are discarded.
     */
    public fun restore(snapshot: FormSnapshot) {
        snapshot.fields.forEach { (id, fieldSnapshot) ->
            fields[id]?.restore(fieldSnapshot)
        }
        snapshot.lists.forEach { (id, listSnapshot) ->
            lists[id]?.restore(listSnapshot)
        }
        snapshot.groupLists.forEach { (id, listSnapshot) ->
            groupLists[id]?.restore(listSnapshot)
        }
        groups.values.forEach { it.resetValidation() }
        clearServerErrors()
    }

    /**
     * Replaces scalar and list values received from an edit/load use case with pristine state.
     *
     * This is a concise alternative to manually constructing [FormSnapshot] when applications
     * already have a server DTO mapped by field id. Values absent from the maps retain their
     * current values, while every hydrated node becomes clean and untouched.
     */
    public fun hydrate(
        values: Map<String, Any?> = emptyMap(),
        lists: Map<String, List<Any?>> = emptyMap(),
    ) {
        val current = snapshot()
        val hydratedFields =
            current.fields.mapValues { (id, field) ->
                FieldSnapshot(
                    value = if (id in values) values[id] else field.value,
                    isDirty = false,
                    isTouched = false,
                    isEnabled = field.isEnabled,
                )
            }
        val hydratedLists =
            current.lists.mapValues { (id, list) ->
                val listValues = lists[id]
                if (listValues == null) list
                else
                    ListSnapshot(
                        listValues.mapIndexed { index, value ->
                            ListItemSnapshot(
                                id = ListItemId("hydrated-$id-$index"),
                                value = value,
                                isDirty = false,
                                isTouched = false,
                                isEnabled = true,
                            )
                        },
                        isDirty = false,
                    )
            }
        restore(
            FormSnapshot(
                fields = hydratedFields,
                lists = hydratedLists,
                groupLists = current.groupLists,
            )
        )
    }

    /** Cancels outstanding asynchronous validation owned by this form. */
    override fun close() {
        groupSubscriptions.forEach { it.close() }
        fields.values.forEach { it.cancelValidation() }
        lists.values.forEach { it.cancelValidation() }
        groupLists.values.forEach { it.cancelValidation() }
        groups.values.forEach { it.resetValidation() }
        formJob.cancel()
    }

    private fun <T> createFieldState(definition: FieldDefinition<T>): MutableFieldState<T> =
        MutableFieldState(definition, validationScope, store)

    private fun <T> createListState(definition: ListDefinition<T>): MutableListState<T> =
        MutableListState(definition, validationScope, store)

    @Suppress("UNCHECKED_CAST")
    internal fun fieldById(id: String): FieldState<Any?> = fields.getValue(id) as FieldState<Any?>

    @Suppress("UNCHECKED_CAST")
    internal fun listById(id: String): ListState<Any?> = lists.getValue(id) as ListState<Any?>

    internal fun groupListById(id: String): GroupListState = groupLists.getValue(id)

    private fun captureValues(includeDisabled: Boolean): Map<String, Any?> = buildMap {
        fields.forEach { (id, field) ->
            if (includeDisabled || field.isEnabled) put(id, field.value)
        }
        lists.forEach { (id, list) ->
            put(id, list.items.filter { includeDisabled || it.isEnabled }.map { it.value })
        }
        groupLists.forEach { (id, list) ->
            put(id, list.submissionValues(includeDisabled))
        }
    }

    private fun notifyObservers() {
        observers.toList().forEach { observer -> runCatching(observer::invoke) }
    }
}

/** The result of a form-level validation request. */
public data class FormValidationResult(public val isValid: Boolean)

/** Read-only aggregate view of a logical group. */
public class GroupState
internal constructor(
    private val form: FormState,
    private val definition: GroupDefinition,
    private val scope: CoroutineScope,
) {
    /** Presentation-neutral descriptive text from the group's definition. */
    public val metadata: GroupMetadata
        get() = definition.metadata

    /** Validation failures produced by this group's cross-field validators. */
    public var validation: ValidationState = ValidationState()
        private set

    private var validationVersion: Long = 0
    private var asyncValidationJob: Job? = null
    private val observers: MutableSet<() -> Unit> = linkedSetOf()
    private var localErrors: Map<String, ValidationError> = emptyMap()
    private var serverErrors: Map<String, ValidationError> = emptyMap()

    /** True when every descendant field is currently valid. */
    public val isValid: Boolean
        get() =
            definition.fields.keys.all {
                !form.fieldById(it).isEnabled || form.fieldById(it).validation.isValid
            } &&
                definition.lists.keys.all { form.listById(it).isValid } &&
                definition.groupLists.keys.all { form.groupListById(it).isValid } &&
                definition.groups.values.all { form[it.key].isValid } &&
                validation.isValid

    /** True while this group or any descendant has asynchronous validation in progress. */
    public val isPending: Boolean
        get() =
            validation.isPending ||
                definition.fields.keys.any {
                    form.fieldById(it).isEnabled && form.fieldById(it).validation.isPending
                } ||
                definition.lists.keys.any { form.listById(it).isPending } ||
                definition.groupLists.keys.any { form.groupListById(it).isPending } ||
                definition.groups.values.any { form[it.key].isPending }

    /** True when at least one descendant field has changed from its initial value. */
    public val isDirty: Boolean
        get() =
            definition.fields.keys.any { form.fieldById(it).isDirty } ||
                definition.lists.keys.any { form.listById(it).isDirty } ||
                definition.groupLists.keys.any { form.groupListById(it).isDirty } ||
                definition.groups.values.any { form[it.key].isDirty }

    /** Returns a descendant field, rejecting fields outside this group. */
    public operator fun <T> get(key: FormKey<T>): FieldState<T> {
        require(definition.containsField(key)) {
            "Field '${key.id}' is not part of group '${definition.key.id}'."
        }
        return form[key]
    }

    /** Returns a nested group, rejecting groups outside this group. */
    public operator fun get(key: GroupKey): GroupState {
        require(definition.containsGroup(key)) {
            "Group '${key.id}' is not nested in '${definition.key.id}'."
        }
        return form[key]
    }

    /** Returns a descendant list, rejecting lists outside this group. */
    public operator fun <T> get(key: ListKey<T>): ListState<T> {
        require(definition.containsList(key)) {
            "List '${key.id}' is not part of group '${definition.key.id}'."
        }
        return form[key]
    }

    /** Returns a descendant group list, rejecting lists outside this group. */
    public operator fun get(key: GroupListKey): GroupListState {
        require(definition.containsGroupList(key)) {
            "Group list '${key.id}' is not part of group '${definition.key.id}'."
        }
        return form[key]
    }

    /** Observes this group's own aggregate validation changes. */
    public fun observe(observer: () -> Unit): FormSubscription {
        observers += observer
        return FormSubscription {
            observers -= observer
        }
    }

    internal fun validateForSubmit() {
        validate(ValidationTrigger.Submit, force = true)
    }

    internal fun validateInitial() {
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
        updateValidation(isPending = false)
    }

    /** Evaluates this group's rules when they include [ValidationTrigger.Manual]. */
    public fun validate() {
        validate(ValidationTrigger.Manual)
    }

    /** Replaces server-originated errors without removing this group's local validation errors. */
    public fun setServerErrors(vararg errors: ValidationError) {
        serverErrors = errors.associateByIndexedKey("server")
        updateValidation(isPending = validation.isPending)
        notifyObservers()
    }

    /** Removes errors previously supplied through [setServerErrors]. */
    public fun clearServerErrors() {
        if (serverErrors.isEmpty()) return
        serverErrors = emptyMap()
        updateValidation(isPending = validation.isPending)
        notifyObservers()
    }

    internal fun validateManually() {
        validate(ValidationTrigger.Manual)
    }

    internal fun resetValidation() {
        validationVersion += 1
        asyncValidationJob?.cancel()
        localErrors = emptyMap()
        serverErrors = emptyMap()
        updateValidation(isPending = false)
        notifyObservers()
    }

    internal fun observeDescendants(): List<FormSubscription> = buildList {
        definition.fields.keys.forEach { id ->
            add(form.fieldById(id).observe(::onDescendantChanged))
        }
        definition.lists.keys.forEach { id ->
            add(form.listById(id).observe(::onDescendantChanged))
        }
        definition.groupLists.keys.forEach { id ->
            add(form.groupListById(id).observe(::onDescendantChanged))
        }
        definition.groups.values.forEach { group ->
            add(form[group.key].observe(::onDescendantChanged))
        }
    }

    internal fun currentAsyncJob(): Job? = asyncValidationJob

    private fun onDescendantChanged() {
        if (ValidationTrigger.Change in definition.validationTriggers) {
            validate(ValidationTrigger.Change)
        } else if (
            ValidationTrigger.Blur in definition.validationTriggers &&
                definition.allFields.keys.any { form.fieldById(it).isTouched }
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
        // A validation run must see one coherent form snapshot. In particular, an async validator
        // must not read values after a later edit has started a new validation generation.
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
        if (definition.asyncValidators.isEmpty()) {
            localErrors = syncErrors
            updateValidation(isPending = false)
            notifyObservers()
            return
        }

        val currentVersion = validationVersion
        localErrors = syncErrors
        updateValidation(isPending = true)
        notifyObservers()
        asyncValidationJob = scope.launch {
            val asyncErrors =
                definition.asyncValidators
                    .mapIndexedNotNull { index, validator ->
                        try {
                            validator.validate(capturedScope)?.let {
                                "${it.code}#async$index" to it
                            }
                        } catch (error: CancellationException) {
                            throw error
                        } catch (_: Throwable) {
                            "asyncValidationFailed#async$index" to
                                ValidationError("asyncValidationFailed")
                        }
                    }
                    .toMap()
            if (validationVersion == currentVersion) {
                localErrors = syncErrors + asyncErrors
                updateValidation(isPending = false)
                notifyObservers()
            }
        }
    }

    private fun updateValidation(isPending: Boolean) {
        validation = ValidationState(errors = localErrors + serverErrors, isPending = isPending)
    }

    private fun validationScope(): GroupValidationScope =
        CapturedGroupValidationScope(
            fields =
                definition.allFields.values.associate { field ->
                    field.key to CapturedValidationField(form.fieldById(field.key.id).value)
                },
            lists =
                definition.allLists.values.associate { list ->
                    list.key to
                        CapturedValidationList(
                            form
                                .listById(list.key.id)
                                .items
                                .filter { it.isEnabled }
                                .map { it.value }
                        )
                },
            groupLists =
                definition.allGroupLists.values.associate { list ->
                    list.key to
                        CapturedValidationGroupList(form.groupListById(list.key.id).items.size)
                },
        )

    private fun invalidateValidation() {
        validationVersion += 1
        asyncValidationJob?.cancel()
        localErrors = emptyMap()
        updateValidation(isPending = false)
    }

    private fun notifyObservers() {
        observers.toList().forEach { observer -> runCatching(observer::invoke) }
    }
}

private fun Array<out ValidationError>.associateByIndexedKey(
    source: String
): Map<String, ValidationError> = mapIndexed { index, error ->
    "${error.code}#$source$index" to error
}
    .toMap()

/** Read/write state of a single scalar form field. */
public interface FieldState<T> {
    /** Presentation-neutral descriptive text from the field definition. */
    public val metadata: FieldMetadata
    public val initialValue: T
    public val value: T
    public val isDirty: Boolean
    public val isTouched: Boolean
    public val isEnabled: Boolean
    public val validation: ValidationState

    /** Changes the field value and evaluates change-triggered validators. */
    public fun update(value: T)

    /** Marks the field as touched. A focus loss evaluates blur-triggered validators. */
    public fun setFocused(focused: Boolean)

    /** Marks this field as touched. */
    public fun markTouched()

    /** Marks this field as dirty without changing its value. */
    public fun markDirty()

    /** Enables or disables edits and default value inclusion. */
    public fun setEnabled(enabled: Boolean)

    /** Evaluates validators configured for [ValidationTrigger.Manual]. */
    public fun validate()

    /** Replaces server-originated errors without removing local validation failures. */
    public fun setServerErrors(vararg errors: ValidationError)

    /** Removes errors previously supplied through [setServerErrors]. */
    public fun clearServerErrors()

    /**
     * Replaces local input-conversion failures without treating them as server failures.
     *
     * Custom controls use this when editable presentation state cannot be represented by [T]. A
     * subsequent [update], [reset], or [clearInputErrors] removes these errors.
     */
    public fun setInputErrors(vararg errors: ValidationError)

    /** Removes errors previously supplied through [setInputErrors]. */
    public fun clearInputErrors()

    /** Restores [initialValue] and clears interaction state. */
    public fun reset()

    /**
     * Registers a lightweight change observer for platform integration layers.
     *
     * Compose users normally consume this through `formx-compose`; application code should not use
     * this as a replacement for ordinary Compose state observation.
     */
    public fun observe(observer: () -> Unit): FormSubscription
}

/** Cancels a [FieldState.observe] registration. */
public fun interface FormSubscription {
    /** Stops receiving changes. Calling this method more than once is safe. */
    public fun close()
}

internal class MutableFieldState<T>(
    private val definition: FieldDefinition<T>,
    private val scope: CoroutineScope,
    private val store: FormStore,
) : FieldState<T> {
    private val observerLock: FormLock = FormLock()
    private val observers: MutableSet<() -> Unit> = linkedSetOf()
    private var validationVersion: Long = 0
    private var asyncValidationJob: Job? = null
    private var localErrors: Map<String, ValidationError> = emptyMap()
    private var serverErrors: Map<String, ValidationError> = emptyMap()
    private var inputErrors: Map<String, ValidationError> = emptyMap()
    private var isValidationPending: Boolean = false
    private var wasFocused: Boolean = false
    override val metadata: FieldMetadata = definition.metadata
    override val initialValue: T = definition.initialValue
    override var value: T = definition.initialValue
        private set

    override var isDirty: Boolean = false
        private set

    override var isTouched: Boolean = false
        private set

    override var isEnabled: Boolean = true
        private set

    override var validation: ValidationState = ValidationState()
        private set

    override fun update(value: T) {
        store.dispatch(FormAction.ValueChanged(this, value))
    }

    internal fun reduceValueChanged(value: T) {
        observerLock.withLock {
            this.value = value
            isDirty = isDirty || value != initialValue
            serverErrors = emptyMap()
            inputErrors = emptyMap()
            invalidateValidation()
            validate(ValidationTrigger.Change)
        }
        notifyObservers()
    }

    override fun setFocused(focused: Boolean) {
        store.dispatch(FormAction.FocusChanged(this, focused))
    }

    internal fun reduceFocusChanged(focused: Boolean) {
        if (focused) {
            observerLock.withLock { wasFocused = true }
        } else if (wasFocused) {
            observerLock.withLock {
                wasFocused = false
                isTouched = true
                validate(ValidationTrigger.Blur)
            }
            notifyObservers()
        }
    }

    override fun markTouched() {
        store.dispatch(FormAction.Touched(this))
    }

    internal fun reduceTouched() {
        observerLock.withLock { isTouched = true }
        notifyObservers()
    }

    override fun markDirty() {
        store.dispatch(FormAction.Dirty(this))
    }

    internal fun reduceDirty() {
        observerLock.withLock { isDirty = true }
        notifyObservers()
    }

    override fun setEnabled(enabled: Boolean) {
        store.dispatch(FormAction.EnabledChanged(this, enabled))
    }

    internal fun reduceEnabledChanged(enabled: Boolean) {
        observerLock.withLock {
            isEnabled = enabled
            if (!enabled) {
                validationVersion += 1
                asyncValidationJob?.cancel()
                isValidationPending = false
                publishValidation()
            } else {
                validate(ValidationTrigger.Change)
            }
        }
        notifyObservers()
    }

    override fun validate() = store.dispatch(FormAction.ManualValidation(this))

    override fun setServerErrors(vararg errors: ValidationError) {
        store.dispatch(FormAction.ServerErrorsChanged(this, errors))
    }

    internal fun reduceServerErrorsChanged(errors: Array<out ValidationError>) {
        observerLock.withLock {
            serverErrors =
                errors.mapIndexed { index, error -> "${error.code}#server$index" to error }.toMap()
            publishValidation()
        }
        notifyObservers()
    }

    override fun clearServerErrors() {
        store.dispatch(FormAction.ServerErrorsCleared(this))
    }

    internal fun reduceServerErrorsCleared() {
        observerLock.withLock {
            serverErrors = emptyMap()
            publishValidation()
        }
        notifyObservers()
    }

    override fun setInputErrors(vararg errors: ValidationError) {
        store.dispatch(FormAction.InputErrorsChanged(this, errors))
    }

    internal fun reduceInputErrorsChanged(errors: Array<out ValidationError>) {
        observerLock.withLock {
            validationVersion += 1
            asyncValidationJob?.cancel()
            isValidationPending = false
            inputErrors = errors.associateByIndexedKey("input")
            publishValidation()
        }
        notifyObservers()
    }

    override fun clearInputErrors() {
        store.dispatch(FormAction.InputErrorsCleared(this))
    }

    internal fun reduceInputErrorsCleared() {
        observerLock.withLock {
            if (inputErrors.isEmpty()) return
            inputErrors = emptyMap()
            publishValidation()
        }
        notifyObservers()
    }

    override fun reset() = resetToInitial()

    override fun observe(observer: () -> Unit): FormSubscription {
        observerLock.withLock { observers += observer }
        return FormSubscription { observerLock.withLock { observers -= observer } }
    }

    fun resetToInitial() {
        store.dispatch(FormAction.Reset(this))
    }

    internal fun reduceReset() {
        observerLock.withLock {
            validationVersion += 1
            asyncValidationJob?.cancel()
            value = initialValue
            isDirty = false
            isTouched = false
            isEnabled = true
            wasFocused = false
            localErrors = emptyMap()
            serverErrors = emptyMap()
            inputErrors = emptyMap()
            isValidationPending = false
            publishValidation()
        }
        notifyObservers()
    }

    fun validate(trigger: ValidationTrigger, force: Boolean = false) {
        if ((!force && trigger !in definition.validationTriggers) || !isEnabled) return
        val errors = synchronousErrors()
        startAsyncValidation(trigger, errors)
    }

    fun validateInitial() {
        observerLock.withLock {
            localErrors = synchronousErrors()
            isValidationPending = false
            publishValidation()
        }
    }

    fun validateForSubmit() {
        observerLock.withLock {
            if (isEnabled) isTouched = true
            validate(ValidationTrigger.Submit, force = true)
        }
        notifyObservers()
    }

    fun validateManually() {
        store.dispatch(FormAction.ManualValidation(this))
    }

    internal fun reduceManualValidation() {
        observerLock.withLock { validate(ValidationTrigger.Manual) }
        notifyObservers()
    }

    fun currentAsyncJob(): Job? = asyncValidationJob

    fun cancelValidation() {
        observerLock.withLock {
            validationVersion += 1
            asyncValidationJob?.cancel()
            isValidationPending = false
            publishValidation()
        }
        notifyObservers()
    }

    fun snapshot(): FieldSnapshot =
        FieldSnapshot(
            value = value,
            isDirty = isDirty,
            isTouched = isTouched,
            isEnabled = isEnabled,
        )

    @Suppress("UNCHECKED_CAST")
    fun restore(snapshot: FieldSnapshot) {
        observerLock.withLock {
            validationVersion += 1
            asyncValidationJob?.cancel()
            value = snapshot.value as T
            isDirty = snapshot.isDirty
            isTouched = snapshot.isTouched
            isEnabled = snapshot.isEnabled
            wasFocused = false
            localErrors = emptyMap()
            serverErrors = emptyMap()
            inputErrors = emptyMap()
            isValidationPending = false
            publishValidation()
        }
        notifyObservers()
    }

    private fun startAsyncValidation(
        trigger: ValidationTrigger,
        syncErrors: Map<String, ValidationError>,
    ) {
        validationVersion += 1
        asyncValidationJob?.cancel()
        if (definition.asyncValidators.isEmpty()) {
            localErrors = syncErrors
            isValidationPending = false
            publishValidation()
            return
        }

        val currentVersion = validationVersion
        val valueAtStart = value
        localErrors = syncErrors
        isValidationPending = true
        publishValidation()
        asyncValidationJob = scope.launch {
            val asyncErrors =
                definition.asyncValidators
                    .mapIndexedNotNull { index, validator ->
                        try {
                            validator.validate(valueAtStart)?.let { "${it.code}#async$index" to it }
                        } catch (error: CancellationException) {
                            throw error
                        } catch (_: Throwable) {
                            "asyncValidationFailed#async$index" to
                                ValidationError("asyncValidationFailed")
                        }
                    }
                    .toMap()
            observerLock.withLock {
                if (validationVersion == currentVersion) {
                    localErrors = syncErrors + asyncErrors
                    isValidationPending = false
                    publishValidation()
                }
            }
            if (validationVersion == currentVersion) notifyObservers()
        }
    }

    private fun synchronousErrors(): Map<String, ValidationError> =
        definition.validators
            .mapIndexedNotNull { index, validator ->
                validationErrorOrFailure { validator.validate(value) }
                    ?.let {
                        "${it.code}#$index" to it
                    }
            }
            .toMap()

    private fun invalidateValidation() {
        validationVersion += 1
        asyncValidationJob?.cancel()
        localErrors = emptyMap()
        inputErrors = emptyMap()
        isValidationPending = false
        publishValidation()
    }

    private fun publishValidation() {
        validation =
            ValidationState(
                errors = localErrors + serverErrors + inputErrors,
                isPending = isValidationPending,
            )
    }

    private fun notifyObservers() {
        val currentObservers = observerLock.withLock { observers.toList() }
        currentObservers.forEach { observer -> runCatching(observer::invoke) }
    }
}
