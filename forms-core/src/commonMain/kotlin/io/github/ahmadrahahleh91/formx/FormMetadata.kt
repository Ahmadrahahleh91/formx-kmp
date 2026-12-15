package io.github.ahmadrahahleh91.formx

/** Presentation-neutral descriptive text for a form field. */
public data class FieldMetadata(
    public val label: String? = null,
    public val description: String? = null,
    public val placeholder: String? = null,
)

/** Presentation-neutral descriptive text for a logical field group. */
public data class GroupMetadata(
    public val title: String? = null,
    public val description: String? = null,
)

/** Presentation-neutral descriptive text for a dynamic scalar or group list. */
public data class ListMetadata(
    public val label: String? = null,
    public val description: String? = null,
)
