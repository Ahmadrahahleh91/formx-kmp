@file:JvmName("FormDateRangePickerFieldKt")
@file:JvmMultifileClass

package io.github.ahmadrahahleh91.formx.material3

import java.util.Locale

/** Formats a [FormDateRange] for display in [FormDateRangePickerField]. */
public fun formatFormDateRange(range: FormDateRange, locale: Locale = Locale.getDefault()): String =
    "${formatFormDate(range.startEpochMillis, locale)} – ${formatFormDate(range.endEpochMillis, locale)}"


internal actual fun platformFormatFormDateRange(range: FormDateRange): String = formatFormDateRange(range)
