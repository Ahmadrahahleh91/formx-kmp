package io.github.ahmadrahahleh91.formx.material3

import platform.Foundation.*

// Difference between 1970-01-01 and 2001-01-01 (the NSDate reference epoch).
private const val UNIX_TO_APPLE_EPOCH_SECONDS = 978307200.0

/** UTC date selected by Material 3, using the current iOS locale. */
public fun formatFormDate(epochMillis: Long): String {
    val formatter = NSDateFormatter().apply {
        dateStyle = NSDateFormatterMediumStyle
        timeStyle = NSDateFormatterNoStyle
        timeZone = NSTimeZone.timeZoneWithName("UTC") ?: error("UTC time zone unavailable")
    }
    return formatter.stringFromDate(NSDate(timeIntervalSinceReferenceDate = epochMillis / 1000.0 - UNIX_TO_APPLE_EPOCH_SECONDS))
}

/** Localized time represented by minutes since midnight. */
public fun formatFormTime(minutesSinceMidnight: Int): String {
    require(minutesSinceMidnight in 0 until 1440)
    val formatter = NSDateFormatter().apply {
        dateStyle = NSDateFormatterNoStyle
        timeStyle = NSDateFormatterShortStyle
        timeZone = NSTimeZone.timeZoneWithName("UTC") ?: error("UTC time zone unavailable")
    }
    return formatter.stringFromDate(NSDate(timeIntervalSinceReferenceDate = minutesSinceMidnight * 60.0 - UNIX_TO_APPLE_EPOCH_SECONDS))
}

internal actual fun platformFormatFormDate(epochMillis: Long): String = formatFormDate(epochMillis)
internal actual fun platformFormatFormTime(minutesSinceMidnight: Int): String = formatFormTime(minutesSinceMidnight)
