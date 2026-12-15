package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.LayoutDirection
import io.github.ahmadrahahleh91.formx.ValidationError

private data class FormXLanguage(val locale: String?, val resolver: FormErrorMessageResolver?)
private val LocalFormXLanguage = staticCompositionLocalOf { FormXLanguage(null, null) }

/** Scope language and error overrides to a form or the entire app. Does not change global OS settings. */
@Composable
public fun FormXProvider(
    locale: String? = null,
    errorMessageResolver: FormErrorMessageResolver? = null,
    content: @Composable () -> Unit,
) {
    val parent = LocalFormXLanguage.current
    val effective = locale ?: parent.locale
    val direction = if (effective == null) LocalLayoutDirection.current else
        if (FormXLocalization.isRightToLeft(effective)) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(
        LocalFormXLanguage provides FormXLanguage(effective, errorMessageResolver ?: parent.resolver),
        LocalLayoutDirection provides direction,
        content = content,
    )
}

@Composable
public fun formXString(key: String): String =
    FormXLocalization.text(key, LocalFormXLanguage.current.locale ?: Locale.current.toLanguageTag())

@Composable
public fun formXErrorMessage(error: ValidationError): String {
    val config = LocalFormXLanguage.current
    return FormXLocalization.errorMessage(error, config.locale ?: Locale.current.toLanguageTag(), config.resolver)
}
