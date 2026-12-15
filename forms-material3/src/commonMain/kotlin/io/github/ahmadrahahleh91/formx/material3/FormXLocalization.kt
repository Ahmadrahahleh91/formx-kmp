package io.github.ahmadrahahleh91.formx.material3

import io.github.ahmadrahahleh91.formx.ValidationError
import io.github.ahmadrahahleh91.formx.material3.localization.translationCatalog

/** Return a user-facing message (optionally containing {argumentName}), or null for the default. */
public fun interface FormErrorMessageResolver {
    public fun resolve(error: ValidationError, locale: String): String?
}

/** Pure, UI-independent lookup for FormX-owned strings and validation messages. */
public object FormXLocalization {
    public val supportedLocales: Set<String> get() = translationCatalog.keys.toSet()

    public fun languageFor(locale: String): String {
        val tag = locale.trim().replace('_', '-').lowercase()
        val language = tag.substringBefore('-')
        val normalized = when (language) {
            "zh" -> if (tag.split('-').any { it in setOf("hant", "tw", "hk", "mo") }) "zh-hant" else "zh-hans"
            "iw" -> "he"
            "in" -> "id"
            "no", "nn" -> "nb"
            "tl" -> "fil"
            else -> language
        }
        return normalized.takeIf(translationCatalog::containsKey) ?: "en"
    }

    public fun isRightToLeft(locale: String): Boolean = languageFor(locale) in setOf("ar", "fa", "he", "ur")

    public fun text(key: String, locale: String): String =
        translationCatalog[languageFor(locale)]?.get(key)
            ?: translationCatalog.getValue("en")[key]
            ?: translationCatalog.getValue(languageFor(locale)).getValue("invalid")

    /** Unknown server codes never reach the screen. Only an application resolver may expose server text. */
    public fun errorMessage(error: ValidationError, locale: String, resolver: FormErrorMessageResolver? = null): String {
        val custom = resolver?.resolve(error, locale)?.takeIf { it.isNotBlank() }
        if (custom != null) {
            val interpolated = argumentPattern.replace(custom) { match ->
                error.arguments[match.groupValues[1]]?.toString() ?: match.value
            }
            if (!argumentPattern.containsMatchIn(interpolated)) return interpolated
        }
        val key = when (error.code) {
            "asyncValidationFailed", "attachmentImportFailed" -> "validationFailed"
            "minAmount" -> "min"
            "maxAmount" -> "max"
            "termsRequired" -> "consentRequired"
            "emailAlreadyRegistered", "usernameTaken", "displayNameUnavailable", "alreadyRegistered" -> "alreadyUsed"
            "requiredOrInvalid", "amountOutOfRange" -> "invalid"
            else -> error.code.takeIf { it in errorKeys } ?: "invalid"
        }
        val argument = when (key) {
            "min", "minLength", "minItems" -> "minimum"
            "max", "maxLength", "maxItems" -> "maximum"
            "attachmentTooLarge" -> "maximumBytes"
            else -> null
        }
        if (argument != null) {
            val value = error.arguments[argument] ?: return text("invalid", locale)
            // Directional isolation keeps a number or currency value readable in RTL messages.
            return "${text(key, locale)}: \u2068$value\u2069"
        }
        return text(key, locale)
    }

    private val argumentPattern: Regex = Regex("\\{([A-Za-z][A-Za-z0-9_]*)}")
    private val errorKeys: Set<String> = setOf(
        "required", "email", "pattern", "invalidNumber", "invalidPhoneNumber", "invalidAmount",
        "min", "max", "minLength", "maxLength", "minItems", "maxItems", "duplicateItem",
        "attachmentTypeNotAllowed", "attachmentTooLarge", "validationFailed", "invalid",
        "consentRequired", "passwordMismatch", "alreadyUsed", "attachmentRequired", "invalidOtp", "endMustBeAfterStart",
    )
}
