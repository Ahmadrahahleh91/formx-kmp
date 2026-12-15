package io.github.ahmadrahahleh91.formx.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import io.github.ahmadrahahleh91.formx.FormState

/** A small, SDK-neutral analytics signal emitted when aggregate form status changes. */
public data class FormAnalyticsEvent(
    public val isDirty: Boolean,
    public val isValid: Boolean,
    public val isPending: Boolean,
)

/** Observes aggregate form status without coupling FormX Compose to a specific analytics SDK. */
@Composable
public fun FormAnalytics(
    form: FormState,
    onEvent: (FormAnalyticsEvent) -> Unit,
) {
    val status = form.rememberFormStatus()
    LaunchedEffect(status.isDirty, status.isValid, status.isPending) {
        onEvent(FormAnalyticsEvent(status.isDirty, status.isValid, status.isPending))
    }
}
