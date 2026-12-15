package io.github.ahmadrahahleh91.formx.material3

/** Formats a shared date range using iOS regional settings. */
public fun formatFormDateRange(range: FormDateRange): String =
    "${formatFormDate(range.startEpochMillis)} – ${formatFormDate(range.endEpochMillis)}"

internal actual fun platformFormatFormDateRange(range: FormDateRange): String = formatFormDateRange(range)
