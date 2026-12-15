package io.github.ahmadrahahleh91.formx.material3

import io.github.ahmadrahahleh91.formx.ValidationError
import io.github.ahmadrahahleh91.formx.material3.localization.translationCatalog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FormXLocalizationTest {
    @Test fun completeTranslationCatalog() {
        assertEquals(40, FormXLocalization.supportedLocales.size)
        val keys = translationCatalog.getValue("en").keys
        translationCatalog.forEach { (locale, messages) ->
            assertEquals(keys, messages.keys, locale)
            assertTrue(messages.values.none(String::isBlank), locale)
            assertTrue(FormXLocalization.errorMessage(ValidationError("required"), locale) != "required", locale)
        }
    }

    @Test fun localeFallbackAndDirection() {
        assertEquals("ar", FormXLocalization.languageFor("ar-JO"))
        assertEquals("zh-hant", FormXLocalization.languageFor("zh_TW"))
        assertEquals("zh-hans", FormXLocalization.languageFor("zh-CN"))
        assertEquals("he", FormXLocalization.languageFor("iw-IL"))
        assertEquals("en", FormXLocalization.languageFor("xx-XX"))
        assertTrue(FormXLocalization.isRightToLeft("ur-PK"))
        assertFalse(FormXLocalization.isRightToLeft("fr-CA"))
    }

    @Test fun defaultMessagesKeepArgumentsAndNeverLeakUnknownCodes() {
        val bounds = listOf("min", "max", "minLength", "maxLength", "minItems", "maxItems", "minAmount", "maxAmount", "attachmentTooLarge")
        val argumentValues = mapOf("minimum" to 17, "maximum" to 17, "maximumBytes" to 17)
        FormXLocalization.supportedLocales.forEach { locale ->
            bounds.forEach { code ->
                assertTrue(FormXLocalization.errorMessage(ValidationError(code, argumentValues), locale).contains("17"), "$locale $code")
                assertFalse(FormXLocalization.errorMessage(ValidationError(code), locale).contains("{"))
            }
            val unknown = ValidationError("BACKEND_INTERNAL_ERROR", mapOf("message" to "sensitive details"))
            assertEquals(FormXLocalization.text("invalid", locale), FormXLocalization.errorMessage(unknown, locale))
        }
    }

    @Test fun customMessagesTakePriorityAndCanUseNamedArguments() {
        val resolver = FormErrorMessageResolver { error, locale ->
            if (locale == "en" && error.code == "accountLocked") "Try again in {minutes} minutes." else null
        }
        val error = ValidationError("accountLocked", mapOf("minutes" to 5))
        assertEquals("Try again in 5 minutes.", FormXLocalization.errorMessage(error, "en", resolver))
        assertEquals(FormXLocalization.text("invalid", "ar"), FormXLocalization.errorMessage(error, "ar", resolver))
        assertEquals(FormXLocalization.text("invalid", "en"), FormXLocalization.errorMessage(ValidationError("accountLocked"), "en", resolver))
        assertEquals("This field is required.", FormXLocalization.errorMessage(ValidationError("required"), "en", resolver))
    }
}
