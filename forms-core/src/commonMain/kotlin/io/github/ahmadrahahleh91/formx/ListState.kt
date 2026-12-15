package io.github.ahmadrahahleh91.formx

import kotlin.jvm.JvmInline
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Stable identity of an item in a [ListState]. */
@JvmInline public value class ListItemId(public val value: String)

/** Mutable runtime state of a dynamic list of scalar values. */
public interface ListState<T> {
    /** Presentation-neutral descriptive text from the list definition. */
    public val metadata: ListMetadata

    /** Current items in display order. */
    public val items: List<ListItemState<T>>

    /** True when every current item is valid. */
    public val isValid: Boolean

    /** True when the current values or ordering differ from the initial list. */
    public val isDirty: Boolean

    /** True while any item has asynchronous validation in progress. */
    public val isPending: Boolean

    /** Failures produced by rules that evaluate this complete collection. */
    public val validation: ValidationState

    /** Adds [value] at the end and returns its stable item state. */
    public fun add(value: T): ListItemState<T>

    /** Removes the item with [id]. Returns false when no item has that id. */
    public fun remove(id: ListItemId): Boolean

    /** Moves an item while preserving its [ListItemId]. */
    public fun move(fromIndex: Int, toIndex: Int)

    /** Restores the original items, ordering, and interaction state. */
    public fun reset()

    /** Registers a change observer for platform integration layers. */
    public fun observe(observer: () -> Unit): FormSubscription
}

/** A typed list item that participates in normal field validation and interaction state. */
public interface ListItemState<T> : FieldState<T> {
    /** Stable identity, suitable for `LazyColumn` keys. */
    public val id: ListItemId
}

internal class MutableListState<T>(
    private val definition: ListDefinition<T>,
    private val scope: CoroutineScope,
    private val store: FormStore,
) : ListState<T> {
    private val observerLock: FormLock = FormLock()
    private val observers: MutableSet<() -> Unit> = linkedSetOf()
    private val itemSubscriptions: MutableMap<ListItemId, FormSubscription> = linkedMapOf()
    private var nextItemNumber: Long = definition.initialItems.size.toLong()
    private val resetItemIds: List<ListItemId> = definition.initialItems.indices.map(::itemId)
    private val resetValues: List<T> = definition.initialItems.toList()
    private var comparisonItemIds: List<ListItemId> = resetItemIds
    private var comparisonValues: List<T> = resetValues
    private val mutableItems: MutableList<MutableListItemState<T>> = mutableListOf()
    private var listErrors: Map<String, ValidationError> = emptyMap()

    override var validation: ValidationState = ValidationState()
        private set

    override val metadata: ListMetadata = definition.metadata

    init {
        definition.initialItems.forEachIndexed { index, value ->
            addItem(
                MutableListItemState(
                    id = itemId(index),
                    definition = definition,
                    initialValue = value,
                    scope = scope,
                )
            )
        }
        validateInitial()
    }

    override val items: List<ListItemState<T>>
        get() = mutableItems.toList()

    override val isValid: Boolean
        get() = validation.isValid && mutableItems.all { !it.isEnabled || it.validation.isValid }

    override val isDirty: Boolean
        get() =
            mutableItems.map { it.id } != comparisonItemIds ||
                mutableItems.map { it.value } != comparisonValues ||
                mutableItems.any { it.isDirty }

    override val isPending: Boolean
        get() = mutableItems.any { it.isEnabled && it.validation.isPending }

    override fun add(value: T): ListItemState<T> =
        store.dispatch(FormAction.ListItemAdded(this, value))

    internal fun reduceAdd(value: T): ListItemState<T> {
        val item =
            MutableListItemState(
                id = itemId(nextItemNumber++),
                definition = definition,
                initialValue = value,
                scope = scope,
            )
        addItem(item)
        validateList(ValidationTrigger.Change)
        notifyObservers()
        return item
    }

    override fun remove(id: ListItemId): Boolean =
        store.dispatch(FormAction.ListItemRemoved(this, id))

    internal fun reduceRemove(id: ListItemId): Boolean {
        val index = mutableItems.indexOfFirst { it.id == id }
        if (index < 0) return false
        mutableItems.removeAt(index).cancelValidation()
        itemSubscriptions.remove(id)?.close()
        validateList(ValidationTrigger.Change)
        notifyObservers()
        return true
    }

    override fun move(fromIndex: Int, toIndex: Int) {
        store.dispatch(FormAction.ListItemsMoved(this, fromIndex, toIndex))
    }

    internal fun reduceMove(fromIndex: Int, toIndex: Int) {
        require(fromIndex in mutableItems.indices) { "fromIndex $fromIndex is outside the list." }
        require(toIndex in mutableItems.indices) { "toIndex $toIndex is outside the list." }
        if (fromIndex != toIndex) {
            mutableItems.add(toIndex, mutableItems.removeAt(fromIndex))
            validateList(ValidationTrigger.Change)
            notifyObservers()
        }
    }

    override fun reset() {
        store.dispatch(FormAction.ListReset(this))
    }

    override fun observe(observer: () -> Unit): FormSubscription {
        observerLock.withLock { observers += observer }
        return FormSubscription { observerLock.withLock { observers -= observer } }
    }

    fun validateForSubmit() {
        mutableItems.forEach { it.validateForSubmit() }
        validateList(ValidationTrigger.Submit, force = true)
        notifyObservers()
    }

    fun validateInitial() {
        mutableItems.forEach { it.validateInitial() }
        validateList(ValidationTrigger.Change, force = true)
    }

    fun validateManually() {
        mutableItems.forEach { it.validateManually() }
        validateList(ValidationTrigger.Manual)
    }

    fun currentAsyncJobs(): List<Job> = mutableItems.mapNotNull { it.currentAsyncJob() }

    fun cancelValidation() {
        mutableItems.forEach { it.cancelValidation() }
    }

    fun snapshot(): ListSnapshot = ListSnapshot(mutableItems.map { it.snapshot() }, isDirty)

    fun restore(snapshot: ListSnapshot) {
        mutableItems.forEach { it.cancelValidation() }
        itemSubscriptions.values.forEach { it.close() }
        itemSubscriptions.clear()
        mutableItems.clear()
        snapshot.items.forEach { itemSnapshot ->
            @Suppress("UNCHECKED_CAST")
            val item =
                MutableListItemState(
                    id = itemSnapshot.id,
                    definition = definition,
                    initialValue = itemSnapshot.value as T,
                    scope = scope,
                )
            item.restore(itemSnapshot)
            addItem(item)
        }
        nextItemNumber = snapshot.items.maxOfOrNull { itemNumber(it.id) }?.plus(1) ?: 0
        if (snapshot.isDirty) {
            comparisonItemIds = resetItemIds
            comparisonValues = resetValues
        } else {
            comparisonItemIds = mutableItems.map { it.id }
            comparisonValues = mutableItems.map { it.value }
        }
        validateList(ValidationTrigger.Change, force = true)
        notifyObservers()
    }

    fun resetToInitial() {
        mutableItems.forEach { it.cancelValidation() }
        itemSubscriptions.values.forEach { it.close() }
        itemSubscriptions.clear()
        mutableItems.clear()
        definition.initialItems.forEachIndexed { index, value ->
            addItem(
                MutableListItemState(
                    id = resetItemIds[index],
                    definition = definition,
                    initialValue = value,
                    scope = scope,
                )
            )
        }
        nextItemNumber = definition.initialItems.size.toLong()
        comparisonItemIds = resetItemIds
        comparisonValues = resetValues
        validateList(ValidationTrigger.Change, force = true)
        notifyObservers()
    }

    internal fun reduceReset() = resetToInitial()

    private fun itemId(number: Int): ListItemId = itemId(number.toLong())

    private fun itemId(number: Long): ListItemId = ListItemId("${definition.key.id}:$number")

    private fun itemNumber(id: ListItemId): Long =
        id.value.substringAfterLast(':').toLongOrNull() ?: -1

    private fun addItem(item: MutableListItemState<T>) {
        mutableItems += item
        itemSubscriptions[item.id] = item.observe {
            validateList(ValidationTrigger.Change)
            notifyObservers()
        }
    }

    private fun validateList(trigger: ValidationTrigger, force: Boolean = false) {
        if (!force && trigger !in definition.validationTriggers) return
        listErrors =
            definition.listValidators
                .mapIndexedNotNull { index, validator ->
                    validationErrorOrFailure {
                        validator.validate(mutableItems.filter { it.isEnabled }.map { it.value })
                    }
                        ?.let {
                            "${it.code}#$index" to it
                        }
                }
                .toMap()
        validation = ValidationState(errors = listErrors)
    }

    private fun notifyObservers() {
        val currentObservers = observerLock.withLock { observers.toList() }
        currentObservers.forEach { observer -> runCatching(observer::invoke) }
    }
}

private class MutableListItemState<T>(
    override val id: ListItemId,
    private val definition: ListDefinition<T>,
    override val initialValue: T,
    private val scope: CoroutineScope,
) : ListItemState<T> {
    private val observerLock: FormLock = FormLock()
    private val observers: MutableSet<() -> Unit> = linkedSetOf()
    private var localErrors: Map<String, ValidationError> = emptyMap()
    private var serverErrors: Map<String, ValidationError> = emptyMap()
    private var inputErrors: Map<String, ValidationError> = emptyMap()
    private var validationVersion: Long = 0
    private var asyncValidationJob: Job? = null
    private var isValidationPending: Boolean = false
    private var wasFocused: Boolean = false
    override val metadata: FieldMetadata = FieldMetadata()
    override var value: T = initialValue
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
        observerLock.withLock { isTouched = true }
        notifyObservers()
    }

    override fun markDirty() {
        observerLock.withLock { isDirty = true }
        notifyObservers()
    }

    override fun setEnabled(enabled: Boolean) {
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

    override fun validate() = validateManually()

    override fun setServerErrors(vararg errors: ValidationError) {
        observerLock.withLock {
            serverErrors =
                errors.mapIndexed { index, error -> "${error.code}#server$index" to error }.toMap()
            publishValidation()
        }
        notifyObservers()
    }

    override fun clearServerErrors() {
        observerLock.withLock {
            serverErrors = emptyMap()
            publishValidation()
        }
        notifyObservers()
    }

    override fun setInputErrors(vararg errors: ValidationError) {
        observerLock.withLock {
            validationVersion += 1
            asyncValidationJob?.cancel()
            isValidationPending = false
            inputErrors =
                errors.mapIndexed { index, error -> "${error.code}#input$index" to error }.toMap()
            publishValidation()
        }
        notifyObservers()
    }

    override fun clearInputErrors() {
        observerLock.withLock {
            if (inputErrors.isEmpty()) return
            inputErrors = emptyMap()
            publishValidation()
        }
        notifyObservers()
    }

    override fun reset() {
        observerLock.withLock {
            value = initialValue
            isDirty = false
            isTouched = false
            isEnabled = true
            wasFocused = false
            localErrors = emptyMap()
            serverErrors = emptyMap()
            inputErrors = emptyMap()
            validationVersion += 1
            asyncValidationJob?.cancel()
            isValidationPending = false
            publishValidation()
        }
        notifyObservers()
    }

    override fun observe(observer: () -> Unit): FormSubscription {
        observerLock.withLock { observers += observer }
        return FormSubscription { observerLock.withLock { observers -= observer } }
    }

    fun validateForSubmit() {
        observerLock.withLock {
            if (isEnabled) isTouched = true
            validate(ValidationTrigger.Submit, force = true)
        }
        notifyObservers()
    }

    fun validateManually() {
        observerLock.withLock { validate(ValidationTrigger.Manual) }
        notifyObservers()
    }

    fun snapshot(): ListItemSnapshot =
        ListItemSnapshot(
            id = id,
            value = value,
            isDirty = isDirty,
            isTouched = isTouched,
            isEnabled = isEnabled,
        )

    @Suppress("UNCHECKED_CAST")
    fun restore(snapshot: ListItemSnapshot) {
        observerLock.withLock {
            value = snapshot.value as T
            isDirty = snapshot.isDirty
            isTouched = snapshot.isTouched
            isEnabled = snapshot.isEnabled
            wasFocused = false
            localErrors = emptyMap()
            serverErrors = emptyMap()
            inputErrors = emptyMap()
            validationVersion += 1
            asyncValidationJob?.cancel()
            isValidationPending = false
            publishValidation()
        }
        notifyObservers()
    }

    private fun validate(trigger: ValidationTrigger, force: Boolean = false) {
        if ((!force && trigger !in definition.validationTriggers) || !isEnabled) return
        val syncErrors = synchronousErrors()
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

    fun validateInitial() {
        observerLock.withLock {
            localErrors = synchronousErrors()
            isValidationPending = false
            publishValidation()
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

    private fun publishValidation() {
        validation =
            ValidationState(
                errors = localErrors + serverErrors + inputErrors,
                isPending = isValidationPending,
            )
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

    private fun invalidateValidation() {
        validationVersion += 1
        asyncValidationJob?.cancel()
        localErrors = emptyMap()
        isValidationPending = false
        publishValidation()
    }

    private fun notifyObservers() {
        val currentObservers = observerLock.withLock { observers.toList() }
        currentObservers.forEach { observer -> runCatching(observer::invoke) }
    }
}
