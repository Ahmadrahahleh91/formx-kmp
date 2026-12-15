package io.github.ahmadrahahleh91.formx.testing

import io.github.ahmadrahahleh91.formx.ValidationError
import io.github.ahmadrahahleh91.formx.formDefinition
import io.github.ahmadrahahleh91.formx.formKey
import kotlin.test.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

class TestAsyncValidatorTest {
    @Test
    @OptIn(ExperimentalCoroutinesApi::class)
    fun `completes requests deterministically`() = runTest {
        val validator = TestAsyncValidator<String>()
        val result = async { validator.validate("ahmad") }
        runCurrent()

        validator.completeNext(ValidationError("taken"))

        assertEquals("taken", result.await()?.code)
    }

    @Test
    @OptIn(ExperimentalCoroutinesApi::class)
    fun `group validator exposes its captured group scope`() = runTest {
        val email = formKey<String>("email")
        val account = io.github.ahmadrahahleh91.formx.groupKey("account")
        val validator = TestAsyncGroupValidator()
        val form =
            io.github.ahmadrahahleh91.formx.FormState(
                formDefinition {
                    group(account) {
                        field(email, initial = "person@example.com")
                        asyncValidators(validator)
                    }
                },
                scope = this,
            )
        form[email].update("updated@example.com")
        runCurrent()

        assertEquals("updated@example.com", validator.requests.single().values[email].value)
        validator.completeNext()
        form.awaitValidation()
        form.close()
    }
}
