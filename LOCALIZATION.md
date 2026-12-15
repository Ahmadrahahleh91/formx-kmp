# Localize FormX messages

The Material 3 adapters include validation messages and picker and attachment labels in Kotlin translation dictionaries. Review translations for your product and locale before release.

## Choose a locale

`FormOutlinedTextField(field)` and the other default adapters resolve errors from the device locale automatically. Wrap your application or form to specify the language or custom messages:

```kotlin
FormXProvider(locale = "ar-JO") {
    RegistrationForm()
}
```

Pass a locale from application state to switch languages during runtime. Arabic, Persian, Hebrew and Urdu use RTL when explicitly selected. Without an override, Compose's current locale and host layout direction are used. Regional language tags, legacy `iw`/`in`, Norwegian aliases and Chinese script/region tags are normalized. Unsupported locales fall back to English.

## Custom messages and backend errors

```kotlin
val resolver = FormErrorMessageResolver { error, locale ->
    when (error.code) {
        "accountLocked" -> if (FormXLocalization.languageFor(locale) == "ar")
            "حسابك مقفل. حاول مجددًا بعد {minutes} دقيقة."
        else "Your account is locked. Try again in {minutes} minutes."
        else -> null // use FormX defaults
    }
}

FormXProvider(locale = "en", errorMessageResolver = resolver) {
    RegistrationForm()
}
```

For instance, `field.setServerErrors(ValidationError("accountLocked", mapOf("minutes" to 5)))` retains the code/arguments for application logic and resolves the display message. Only known argument names in the template are substituted; a missing argument falls back to the default message. Unknown backend codes are rendered as a localized generic invalid-value message, not raw identifiers or untrusted backend text. Map backend codes to reviewed user-facing strings. The built-in min/max, lengths, list counts, file size, numeric and amount bounds include arguments. Built-in label-style bounds avoid grammar-sensitive plural construction, and isolate values for RTL display.

`formXErrorMessage(error)` and `formXString(key)` are public composable helpers. For a custom non-Compose consumer, use `FormXLocalization.errorMessage(error, locale, resolver)` and `FormXLocalization.text(key, locale)`. Existing custom `FormErrorText` and `FormErrorSummary` callbacks continue to receive the original code. Checkbox/switch/radio adapters now include default inline error presentation; remove redundant standalone `FormErrorText` calls if using these adapters. The catalog's State Inspector intentionally still displays codes.

The dictionaries cover built-in validation failures, generic fallback, common application example errors, common picker/selection/attachment actions, dialog labels and accessibility strings. The Catalog language menu switches FormX messages and layout direction, not the English example-specific titles, metadata, and explanatory content. Material's own internal strings and native Apple system UI remain governed by the platform/Compose locale; the override does not modify the global OS language. Application-specific labels and options belong to the consuming app. Native-speaker review, device RTL testing and regional number/date formatting review are recommended before publication.
