@file:OptIn(
    kotlinx.cinterop.ExperimentalForeignApi::class,
    kotlinx.cinterop.BetaInteropApi::class,
    androidx.compose.ui.ExperimentalComposeUiApi::class,
)

package io.github.ahmadrahahleh91.formx.material3

import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCAction
import kotlinx.cinterop.useContents
import platform.CoreGraphics.CGRectMake
import platform.Foundation.*
import platform.UIKit.*

// Offset from the Unix epoch to the NSDate reference date.
private const val APPLE_REFERENCE_UNIX_SECONDS = 978307200.0

// Match the Compose theme when it differs from the iOS appearance.
private fun UIView.useComposeAppearance(dark: Boolean) {
    backgroundColor = UIColor.clearColor
    opaque = false
    overrideUserInterfaceStyle = if (dark) {
        UIUserInterfaceStyle.UIUserInterfaceStyleDark
    } else {
        UIUserInterfaceStyle.UIUserInterfaceStyleLight
    }
}

// Keep transparent UIKit controls above the Compose canvas to avoid a black background.
private val nativeOverlay = UIKitInteropProperties(placedAsOverlay = true)

private fun NSDate.toUnixMilliseconds(): Long =
    ((timeIntervalSinceReferenceDate + APPLE_REFERENCE_UNIX_SECONDS) * 1000.0).toLong()

private fun unixMillisecondsAsNSDate(milliseconds: Long): NSDate =
    NSDate(timeIntervalSinceReferenceDate = milliseconds / 1000.0 - APPLE_REFERENCE_UNIX_SECONDS)

private class NativeToggle : UISwitch(frame = CGRectMake(0.0, 0.0, 0.0, 0.0)) {
    var changed: (Boolean) -> Unit = {}
    @ObjCAction fun valueDidChange() { changed(on) }
    init {
        addTarget(this, NSSelectorFromString("valueDidChange"), UIControlEventValueChanged)
    }
}

/** Keep the switch at its actual UIKit intrinsic size instead of stretching or cropping it. */
private class NativeSwitchHost : UIView(frame = CGRectMake(0.0, 0.0, 0.0, 0.0)) {
    val toggle = NativeToggle()
    init { addSubview(toggle) }

    override fun layoutSubviews() {
        super.layoutSubviews()
        val (width, height) = toggle.intrinsicContentSize.useContents { width to height }
        val (hostWidth, hostHeight) = bounds.useContents { size.width to size.height }
        toggle.setFrame(
            CGRectMake(
                (hostWidth - width) / 2.0, (hostHeight - height) / 2.0,
                width, height,
            ),
        )
    }
}

/** iOS doesn't offer a system checkbox; use an accessible native button with SF Symbols. */
private class NativeCheckButton : UIButton(frame = CGRectMake(0.0, 0.0, 0.0, 0.0)) {
    var changed: (Boolean) -> Unit = {}
    var checkedLabel = "Checked"
    var uncheckedLabel = "Unchecked"
    var checked: Boolean = false
        set(value) {
            field = value
            val symbol = if (value) "checkmark.square.fill" else "square"
            setImage(UIImage.systemImageNamed(symbol), forState = UIControlStateNormal)
            accessibilityValue = if (value) checkedLabel else uncheckedLabel
        }
    @ObjCAction fun didTap() { changed(!checked) }
    init {
        addTarget(this, NSSelectorFromString("didTap"), UIControlEventTouchUpInside)
        isAccessibilityElement = true
        accessibilityLabel = "Checkbox"
        checked = false
    }
}

@OptIn(ExperimentalForeignApi::class)
@Composable
internal actual fun FormPlatformBoolean(
    checked: Boolean, onCheckedChange: (Boolean) -> Unit, enabled: Boolean,
    checkbox: Boolean, accessibilityLabel: String?, modifier: Modifier,
) {
    val callback = rememberUpdatedState(onCheckedChange)
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val checkboxLabel = formXString("checkbox")
    val switchLabel = formXString("switch")
    val checkedLabel = formXString("checked")
    val uncheckedLabel = formXString("unchecked")
    if (checkbox) {
        UIKitView(
            factory = { NativeCheckButton() },
            modifier = modifier.size(36.dp),
            update = { view ->
                view.useComposeAppearance(dark)
                view.checkedLabel = checkedLabel
                view.uncheckedLabel = uncheckedLabel
                view.checked = checked
                view.accessibilityLabel = accessibilityLabel ?: checkboxLabel
                view.enabled = enabled
                view.changed = { callback.value(it) }
            },
            properties = nativeOverlay,
        )
    } else {
        val host = remember { NativeSwitchHost() }
        val (width, height) = host.toggle.intrinsicContentSize.useContents { width to height }
        UIKitView(
            factory = { host },
            modifier = modifier.size(
                width = maxOf(72.0, width + 12.0).dp,
                height = maxOf(44.0, height + 8.0).dp,
            ),
            update = { view ->
                view.useComposeAppearance(dark)
                view.toggle.useComposeAppearance(dark)
                val toggle = view.toggle
                if (toggle.on != checked) toggle.setOn(checked, animated = false)
                toggle.accessibilityLabel = accessibilityLabel ?: switchLabel
                toggle.enabled = enabled
                toggle.changed = { callback.value(it) }
                view.setNeedsLayout()
            },
            properties = nativeOverlay,
        )
    }
}

private fun FormAppleDatePickerStyle.nativeStyle(): UIDatePickerStyle = when (this) {
    FormAppleDatePickerStyle.Automatic -> UIDatePickerStyle.UIDatePickerStyleAutomatic
    FormAppleDatePickerStyle.Compact -> UIDatePickerStyle.UIDatePickerStyleCompact
    FormAppleDatePickerStyle.Inline -> UIDatePickerStyle.UIDatePickerStyleInline
    FormAppleDatePickerStyle.Wheels -> UIDatePickerStyle.UIDatePickerStyleWheels
}

private fun UIDatePicker.resolvedFormStyle(): FormAppleDatePickerStyle = when (datePickerStyle) {
    UIDatePickerStyle.UIDatePickerStyleInline -> FormAppleDatePickerStyle.Inline
    UIDatePickerStyle.UIDatePickerStyleWheels -> FormAppleDatePickerStyle.Wheels
    UIDatePickerStyle.UIDatePickerStyleCompact -> FormAppleDatePickerStyle.Compact
    else -> FormAppleDatePickerStyle.Compact
}

private class NativeDateControl : UIDatePicker(frame = CGRectMake(0.0, 0.0, 0.0, 0.0)) {
    var changed: (Long) -> Unit = {}
    @ObjCAction fun dateDidChange() {
        val millis = date.toUnixMilliseconds()
        // Date-only values always match the Material picker's midnight UTC contract.
        val day = 86_400_000L
        changed(millis - ((millis % day + day) % day))
    }
    init {
        addTarget(this, NSSelectorFromString("dateDidChange"), UIControlEventValueChanged)
    }
}

/** UTC is intentional: FormDatePickerField stores midnight UTC, like Material DatePicker. */
@OptIn(ExperimentalForeignApi::class)
@Composable
internal actual fun FormPlatformDatePicker(
    valueMillis: Long?, style: FormAppleDatePickerStyle,
    onValueChange: (Long) -> Unit, modifier: Modifier,
    enabled: Boolean, onResolvedStyle: (FormAppleDatePickerStyle) -> Unit,
) {
    val callback = rememberUpdatedState(onValueChange)
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    UIKitView(
        factory = {
            NativeDateControl().apply {
                datePickerMode = UIDatePickerMode.UIDatePickerModeDate
                timeZone = NSTimeZone.timeZoneWithName("UTC")
                preferredDatePickerStyle = style.nativeStyle()
            }
        },
        modifier = modifier,
        update = { picker ->
            picker.useComposeAppearance(dark)
            if (picker.preferredDatePickerStyle != style.nativeStyle()) {
                picker.preferredDatePickerStyle = style.nativeStyle()
            }
            picker.enabled = enabled
            onResolvedStyle(picker.resolvedFormStyle())
            picker.changed = { callback.value(it) }
            if (valueMillis != null) {
                val current = picker.date.toUnixMilliseconds()
                if (kotlin.math.abs(current - valueMillis) >= 1000L) {
                    picker.setDate(unixMillisecondsAsNSDate(valueMillis), animated = false)
                }
            }
        },
        properties = nativeOverlay,
    )
}

private class NativeTimeControl : UIDatePicker(frame = CGRectMake(0.0, 0.0, 0.0, 0.0)) {
    var changed: (Int) -> Unit = {}
    @ObjCAction fun timeDidChange() {
        val millis = date.toUnixMilliseconds()
        // Represent as minutes since midnight in UTC (0..1439).
        val minutes = (((millis / 60000L) % 1440L + 1440L) % 1440L).toInt()
        changed(minutes)
    }
    init {
        addTarget(this, NSSelectorFromString("timeDidChange"), UIControlEventValueChanged)
    }
}

@OptIn(ExperimentalForeignApi::class)
@Composable
internal actual fun FormPlatformTimePicker(
    minutes: Int, style: FormAppleDatePickerStyle, is24Hour: Boolean,
    onValueChange: (Int) -> Unit, modifier: Modifier,
    enabled: Boolean, onResolvedStyle: (FormAppleDatePickerStyle) -> Unit,
) {
    val callback = rememberUpdatedState(onValueChange)
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    UIKitView(
        factory = {
            NativeTimeControl().apply {
                datePickerMode = UIDatePickerMode.UIDatePickerModeTime
                timeZone = NSTimeZone.timeZoneWithName("UTC")
                preferredDatePickerStyle = style.nativeStyle()
                locale = NSLocale(localeIdentifier = if (is24Hour) "en_GB" else "en_US")
            }
        },
        modifier = modifier,
        update = { picker ->
            picker.useComposeAppearance(dark)
            if (picker.preferredDatePickerStyle != style.nativeStyle()) {
                picker.preferredDatePickerStyle = style.nativeStyle()
            }
            picker.enabled = enabled
            val localeIdentifier = if (is24Hour) "en_GB" else "en_US"
            if (picker.locale?.localeIdentifier != localeIdentifier) {
                picker.locale = NSLocale(localeIdentifier = localeIdentifier)
            }
            onResolvedStyle(picker.resolvedFormStyle())
            picker.changed = { callback.value(it) }
            val current = (((picker.date.toUnixMilliseconds() / 60000.0).toLong() % 1440L + 1440L) % 1440L).toInt()
            if (current != minutes) {
                picker.setDate(unixMillisecondsAsNSDate(minutes.toLong() * 60_000L), animated = false)
            }
        },
        properties = nativeOverlay,
    )
}

private class NativeSlider : UISlider(frame = CGRectMake(0.0, 0.0, 0.0, 0.0)) {
    var changed: (Float) -> Unit = {}
    var finished: () -> Unit = {}
    @ObjCAction fun sliderDidChange() { changed(value) }
    @ObjCAction fun sliderDidFinish() { finished() }
    init {
        addTarget(this, NSSelectorFromString("sliderDidChange"), UIControlEventValueChanged)
        addTarget(this, NSSelectorFromString("sliderDidFinish"), UIControlEventTouchUpInside)
        addTarget(this, NSSelectorFromString("sliderDidFinish"), UIControlEventTouchUpOutside)
    }
}

@OptIn(ExperimentalForeignApi::class)
@Composable
internal actual fun FormPlatformSlider(
    value: Float, range: ClosedFloatingPointRange<Float>, steps: Int,
    enabled: Boolean, onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit, modifier: Modifier,
) {
    val currentChange = rememberUpdatedState(onValueChange)
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val currentFinish = rememberUpdatedState(onValueChangeFinished)
    UIKitView(
        factory = { NativeSlider() },
        modifier = modifier.height(44.dp),
        update = { slider ->
            slider.useComposeAppearance(dark)
            slider.minimumValue = range.start
            slider.maximumValue = range.endInclusive
            slider.enabled = enabled
            slider.value = value
            slider.changed = { raw ->
                val next = if (steps == 0) raw else {
                    val segments = steps + 1
                    val fraction = (raw - range.start) / (range.endInclusive - range.start)
                    range.start + ((fraction * segments + 0.5f).toInt() / segments.toFloat()) * (range.endInclusive - range.start)
                }
                currentChange.value(next.coerceIn(range.start, range.endInclusive))
            }
            slider.finished = { currentFinish.value() }
        },
        properties = nativeOverlay,
    )
}

private class NativeSegments : UISegmentedControl(frame = CGRectMake(0.0, 0.0, 0.0, 0.0)) {
    var changed: (Int) -> Unit = {}
    @ObjCAction fun segmentDidChange() { changed(selectedSegmentIndex.toInt()) }
    init {
        addTarget(this, NSSelectorFromString("segmentDidChange"), UIControlEventValueChanged)
    }
}

@OptIn(ExperimentalForeignApi::class)
@Composable
internal actual fun FormPlatformSegmented(
    labels: List<String>, selectedIndex: Int, enabled: List<Boolean>,
    onSelected: (Int) -> Unit, modifier: Modifier,
) {
    val callback = rememberUpdatedState(onSelected)
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    UIKitView(
        factory = { NativeSegments() },
        modifier = modifier.height(40.dp),
        update = { segments ->
            segments.useComposeAppearance(dark)
            // Recreate only when option labels/count changed, preserve user's selection otherwise.
            val oldLabels = (0 until segments.numberOfSegments.toInt()).map { index ->
                segments.titleForSegmentAtIndex(index.toULong())
            }
            if (oldLabels != labels) {
                segments.removeAllSegments()
                labels.forEachIndexed { index, label ->
                    segments.insertSegmentWithTitle(label, atIndex = index.toULong(), animated = false)
                }
            }
            segments.selectedSegmentIndex = selectedIndex.toLong()
            labels.indices.forEach { index ->
                segments.setEnabled(enabled.getOrElse(index) { false }, forSegmentAtIndex = index.toULong())
            }
            segments.changed = { callback.value(it) }
        },
        properties = nativeOverlay,
    )
}

private class NativeStepper : UIStepper(frame = CGRectMake(0.0, 0.0, 0.0, 0.0)) {
    var changed: (Int) -> Unit = {}
    @ObjCAction fun stepDidChange() { changed(value.toInt()) }
    init {
        addTarget(this, NSSelectorFromString("stepDidChange"), UIControlEventValueChanged)
    }
}

@OptIn(ExperimentalForeignApi::class)
@Composable
internal actual fun FormPlatformStepper(
    value: Int, minimum: Int, maximum: Int, step: Int, enabled: Boolean,
    onValueChange: (Int) -> Unit, modifier: Modifier,
) {
    val callback = rememberUpdatedState(onValueChange)
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    UIKitView(
        factory = { NativeStepper() },
        modifier = modifier.size(width = 110.dp, height = 44.dp),
        update = { stepper ->
            stepper.useComposeAppearance(dark)
            stepper.minimumValue = minimum.toDouble()
            stepper.maximumValue = maximum.toDouble()
            stepper.stepValue = step.toDouble()
            stepper.wraps = false
            stepper.value = value.toDouble()
            stepper.enabled = enabled
            stepper.changed = { callback.value(it.coerceIn(minimum, maximum)) }
        },
        properties = nativeOverlay,
    )
}

internal actual fun formSupportsAppleNativePicker(): Boolean = true
