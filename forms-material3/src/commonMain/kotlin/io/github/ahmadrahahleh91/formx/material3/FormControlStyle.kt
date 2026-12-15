package io.github.ahmadrahahleh91.formx.material3

/** Rendering policy for controls that have meaningful platform-specific affordances.
 * [Material] retains the pre-existing FormX UI on all platforms.
 * [Platform] renders genuine UIKit controls on iOS and Material controls on Android/JVM.
 */
public enum class FormControlStyle { Material, Platform }

/** All four Apple UIDatePicker presentation styles; relevant when [FormControlStyle.Platform] is used. */
public enum class FormAppleDatePickerStyle { Automatic, Compact, Inline, Wheels }
