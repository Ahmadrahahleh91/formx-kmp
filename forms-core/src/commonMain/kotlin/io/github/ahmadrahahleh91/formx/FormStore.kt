package io.github.ahmadrahahleh91.formx

/** Internal intent stream for deterministic scalar-field state transitions. */
internal sealed interface FormAction<out T> {
    fun reduce(): T

    class ValueChanged<T>(private val field: MutableFieldState<T>, private val value: T) :
        FormAction<Unit> {
        override fun reduce() = field.reduceValueChanged(value)
    }

    class FocusChanged<T>(private val field: MutableFieldState<T>, private val focused: Boolean) :
        FormAction<Unit> {
        override fun reduce() = field.reduceFocusChanged(focused)
    }

    class Touched<T>(private val field: MutableFieldState<T>) : FormAction<Unit> {
        override fun reduce() = field.reduceTouched()
    }

    class Dirty<T>(private val field: MutableFieldState<T>) : FormAction<Unit> {
        override fun reduce() = field.reduceDirty()
    }

    class EnabledChanged<T>(private val field: MutableFieldState<T>, private val enabled: Boolean) :
        FormAction<Unit> {
        override fun reduce() = field.reduceEnabledChanged(enabled)
    }

    class ServerErrorsChanged<T>(
        private val field: MutableFieldState<T>,
        private val errors: Array<out ValidationError>,
    ) : FormAction<Unit> {
        override fun reduce() = field.reduceServerErrorsChanged(errors)
    }

    class ServerErrorsCleared<T>(private val field: MutableFieldState<T>) : FormAction<Unit> {
        override fun reduce() = field.reduceServerErrorsCleared()
    }

    class InputErrorsChanged<T>(
        private val field: MutableFieldState<T>,
        private val errors: Array<out ValidationError>,
    ) : FormAction<Unit> {
        override fun reduce() = field.reduceInputErrorsChanged(errors)
    }

    class InputErrorsCleared<T>(private val field: MutableFieldState<T>) : FormAction<Unit> {
        override fun reduce() = field.reduceInputErrorsCleared()
    }

    class Reset<T>(private val field: MutableFieldState<T>) : FormAction<Unit> {
        override fun reduce() = field.reduceReset()
    }

    class ManualValidation<T>(private val field: MutableFieldState<T>) : FormAction<Unit> {
        override fun reduce() = field.reduceManualValidation()
    }

    class ListItemAdded<T>(private val list: MutableListState<T>, private val value: T) :
        FormAction<ListItemState<T>> {
        override fun reduce(): ListItemState<T> = list.reduceAdd(value)
    }

    class ListItemRemoved<T>(private val list: MutableListState<T>, private val id: ListItemId) :
        FormAction<Boolean> {
        override fun reduce(): Boolean = list.reduceRemove(id)
    }

    class ListItemsMoved<T>(
        private val list: MutableListState<T>,
        private val fromIndex: Int,
        private val toIndex: Int,
    ) : FormAction<Unit> {
        override fun reduce() = list.reduceMove(fromIndex, toIndex)
    }

    class ListReset<T>(private val list: MutableListState<T>) : FormAction<Unit> {
        override fun reduce() = list.reduceReset()
    }

    class GroupListItemAdded(private val list: MutableGroupListState) :
        FormAction<GroupListItemState> {
        override fun reduce(): GroupListItemState = list.reduceAdd()
    }

    class GroupListItemRemoved(
        private val list: MutableGroupListState,
        private val id: GroupListItemId,
    ) : FormAction<Boolean> {
        override fun reduce(): Boolean = list.reduceRemove(id)
    }

    class GroupListItemsMoved(
        private val list: MutableGroupListState,
        private val fromIndex: Int,
        private val toIndex: Int,
    ) : FormAction<Unit> {
        override fun reduce() = list.reduceMove(fromIndex, toIndex)
    }

    class GroupListReset(private val list: MutableGroupListState) : FormAction<Unit> {
        override fun reduce() = list.reduceReset()
    }
}

/** Pure routing layer; asynchronous work remains owned by the field state and form scope. */
internal object FormReducer {
    fun <T> reduce(action: FormAction<T>): T = action.reduce()
}

/** Serializes internal actions so field transitions are ordered across one form runtime. */
internal class FormStore {
    private val lock: FormLock = FormLock()

    fun <T> dispatch(action: FormAction<T>): T = lock.withLock { FormReducer.reduce(action) }
}
