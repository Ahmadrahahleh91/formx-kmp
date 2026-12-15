@file:JvmName("FormPickersKt")
@file:JvmMultifileClass

package io.github.ahmadrahahleh91.formx.material3

import java.text.DateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private const val MINUTES_PER_DAY: Int = 24 * 60
private const val MINUTES_PER_HOUR: Int = 60

/** Formats an epoch-millis date selected by [FormDatePickerField] for display in a text field. */
public fun formatFormDate(epochMillis: Long, locale: Locale = Locale.getDefault()): String =
    DateFormat.getDateInstance(DateFormat.MEDIUM, locale)
        .apply { timeZone = TimeZone.getTimeZone("UTC") }
        .format(Date(epochMillis))

/** Formats a minutes-since-midnight value selected by [FormTimePickerField] for display. */
public fun formatFormTime(minutesSinceMidnight: Int, locale: Locale = Locale.getDefault()): String {
    require(minutesSinceMidnight in 0 until MINUTES_PER_DAY) {
        "minutesSinceMidnight must be between 0 and ${MINUTES_PER_DAY - 1}."
    }
    val hour = minutesSinceMidnight / MINUTES_PER_HOUR
    val minute = minutesSinceMidnight % MINUTES_PER_HOUR
    return java.text.DateFormat.getTimeInstance(DateFormat.SHORT, locale)
        .format(
            java.util.Calendar.getInstance()
                .apply {
                    set(java.util.Calendar.HOUR_OF_DAY, hour)
                    set(java.util.Calendar.MINUTE, minute)
                    set(java.util.Calendar.SECOND, 0)
                    set(java.util.Calendar.MILLISECOND, 0)
                }
                .time
        )
}


internal actual fun platformFormatFormDate(epochMillis: Long): String = formatFormDate(epochMillis)
internal actual fun platformFormatFormTime(minutesSinceMidnight: Int): String = formatFormTime(minutesSinceMidnight)
