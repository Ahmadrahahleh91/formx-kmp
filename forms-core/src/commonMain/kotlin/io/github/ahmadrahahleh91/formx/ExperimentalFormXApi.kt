package io.github.ahmadrahahleh91.formx

/** Marks APIs whose source and binary contract may evolve before the 1.0 release. */
@RequiresOptIn(
    message = "This FormX Compose API is experimental and may change without a migration path.",
    level = RequiresOptIn.Level.WARNING,
)
@Target(
    AnnotationTarget.CLASS,
    AnnotationTarget.FUNCTION,
    AnnotationTarget.PROPERTY,
    AnnotationTarget.CONSTRUCTOR,
    AnnotationTarget.TYPEALIAS,
)
@Retention(AnnotationRetention.BINARY)
public annotation class ExperimentalFormXApi
