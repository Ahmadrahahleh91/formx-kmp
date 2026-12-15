package io.github.ahmadrahahleh91.formx.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.github.ahmadrahahleh91.formx.FormState
import kotlinx.coroutines.sync.Mutex

/** Compose state for one submit attempt. Networking remains owned by the application. */
@Stable
public class FormSubmissionState internal constructor(private val form: FormState) {
    private val submissionMutex: Mutex = Mutex()
    public var isSubmitting: Boolean by mutableStateOf(false)
        private set

    /**
     * Validates the whole form, prevents duplicate submits, then invokes [action] only if valid.
     */
    public suspend fun submit(action: suspend (Map<String, Any?>) -> Unit): Boolean {
        if (!submissionMutex.tryLock()) return false
        try {
            isSubmitting = true
            val result = form.validateForSubmitAndAwait()
            if (!result.isValid) return false
            action(form.values())
            return true
        } finally {
            isSubmitting = false
            submissionMutex.unlock()
        }
    }
}

/** Returns submission state scoped to [form]. */
@Composable
public fun rememberFormSubmissionState(form: FormState): FormSubmissionState =
    remember(form) { FormSubmissionState(form) }
