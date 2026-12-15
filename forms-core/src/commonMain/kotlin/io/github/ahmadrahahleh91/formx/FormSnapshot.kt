package io.github.ahmadrahahleh91.formx

/**
 * Serializable-by-the-caller runtime snapshot of scalar fields and dynamic scalar lists in a
 * [FormState].
 *
 * The snapshot deliberately excludes validators, asynchronous work, errors, and form definitions.
 * Applications and platform adapters decide how values are encoded.
 */
public data class FormSnapshot(
    public val fields: Map<String, FieldSnapshot>,
    public val lists: Map<String, ListSnapshot> = emptyMap(),
    public val groupLists: Map<String, GroupListSnapshot> = emptyMap(),
)

/** Saved value and meaningful interaction state for one scalar field. */
public data class FieldSnapshot(
    public val value: Any?,
    public val isDirty: Boolean,
    public val isTouched: Boolean,
    public val isEnabled: Boolean,
)

/** Saved order, item state, and structural dirty state for a dynamic scalar list. */
public data class ListSnapshot(
    public val items: List<ListItemSnapshot>,
    /** Whether this list differed from its reset baseline when the snapshot was captured. */
    public val isDirty: Boolean = false,
)

/** Saved value and interaction state for one dynamic scalar-list item. */
public data class ListItemSnapshot(
    public val id: ListItemId,
    public val value: Any?,
    public val isDirty: Boolean,
    public val isTouched: Boolean,
    public val isEnabled: Boolean,
)

/** Saved order and item state for a dynamic list of logical groups. */
public data class GroupListSnapshot(public val items: List<GroupListItemSnapshot>)

/** Saved identity and descendants for one item in a dynamic list of logical groups. */
public data class GroupListItemSnapshot(
    public val id: GroupListItemId,
    public val fields: Map<String, FieldSnapshot>,
    public val lists: Map<String, ListSnapshot> = emptyMap(),
    public val groupLists: Map<String, GroupListSnapshot> = emptyMap(),
)
